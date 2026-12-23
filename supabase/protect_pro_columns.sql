-- Protects the Pro / Stripe columns on `profiles` from being changed by users.
-- Run this once in the Supabase SQL Editor (after shop_and_pro_system.sql).
--
-- Problem: the RLS policy "Users can update own profile" (auth.uid() = id) lets a logged-in
-- user update EVERY column of their own row through the public Supabase API, including
-- is_pro / pro_expires_at / stripe_*. So anyone could run
--   supabase.from('profiles').update({ is_pro: true }).eq('id', myId)
-- and get Pro for free. The same applied to INSERT ("Users can insert own profile").
--
-- Fix: a BEFORE INSERT/UPDATE trigger. Requests coming in as the API roles `authenticated`
-- or `anon` may not set or change these columns. The Stripe webhook and api/*.ts use the
-- service_role key (role `service_role`) and the SQL editor runs as `postgres`, so they
-- are not affected.

CREATE OR REPLACE FUNCTION protect_pro_columns()
RETURNS trigger
LANGUAGE plpgsql
AS $$
BEGIN
  -- Only restrict requests made with the anon key / a user JWT
  IF current_user NOT IN ('authenticated', 'anon') THEN
    RETURN NEW;
  END IF;

  IF TG_OP = 'INSERT' THEN
    -- New profiles created by the client always start without Pro
    NEW.is_pro := false;
    NEW.pro_expires_at := NULL;
    NEW.stripe_customer_id := NULL;
    NEW.stripe_subscription_id := NULL;
    RETURN NEW;
  END IF;

  IF NEW.is_pro IS DISTINCT FROM OLD.is_pro
     OR NEW.pro_expires_at IS DISTINCT FROM OLD.pro_expires_at
     OR NEW.stripe_customer_id IS DISTINCT FROM OLD.stripe_customer_id
     OR NEW.stripe_subscription_id IS DISTINCT FROM OLD.stripe_subscription_id THEN
    RAISE EXCEPTION 'Pro-/Stripe-Felder dürfen nur vom Server geändert werden'
      USING ERRCODE = '42501'; -- insufficient_privilege
  END IF;

  RETURN NEW;
END;
$$;

DROP TRIGGER IF EXISTS trg_protect_pro_columns ON profiles;
CREATE TRIGGER trg_protect_pro_columns
  BEFORE INSERT OR UPDATE ON profiles
  FOR EACH ROW
  EXECUTE FUNCTION protect_pro_columns();

-- ============================================
-- user_progress (coins, points, inventory, weekly_xp)
-- ============================================
-- NOT protected on purpose, documented here: progress is calculated on the client
-- (offline-first, localStorage + saveCloudProgress()), so the client must be able to write
-- these columns. A user who knows the API could give themselves coins/XP or shop items.
-- Impact: cosmetic items + leaderboard position, no money involved. Pro-only shop items are
-- checked against profiles.is_pro, which is protected above.
-- If the leaderboard becomes important (prizes), move XP/coin changes into SECURITY DEFINER
-- RPCs with server-side validation.

-- ============================================
-- TEST (run in the browser console while logged in, or with the anon key + user token):
--   await supabase.from('profiles').update({ is_pro: true }).eq('id', (await supabase.auth.getUser()).data.user.id)
--   → must return an error "Pro-/Stripe-Felder dürfen nur vom Server geändert werden"
--   Changing e.g. display_name must still work.
-- ============================================
