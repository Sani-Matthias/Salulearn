-- Stores where a user came from (UTM parameters / QR "ref" code) at signup.
-- Run this once in the Supabase SQL Editor. The existing "Users can update own profile"
-- policy covers these columns (they are written once by the client right after signup).

ALTER TABLE profiles
  ADD COLUMN IF NOT EXISTS utm_source TEXT,
  ADD COLUMN IF NOT EXISTS utm_medium TEXT,
  ADD COLUMN IF NOT EXISTS utm_campaign TEXT,
  ADD COLUMN IF NOT EXISTS ref_code TEXT,
  ADD COLUMN IF NOT EXISTS landing_page TEXT;

CREATE INDEX IF NOT EXISTS idx_profiles_utm_source ON profiles(utm_source);
CREATE INDEX IF NOT EXISTS idx_profiles_ref_code ON profiles(ref_code);

-- Handy queries:
--   Anmeldungen pro Kanal:
--     SELECT utm_source, utm_campaign, count(*) FROM profiles GROUP BY 1, 2 ORDER BY 3 DESC;
--   Anmeldungen pro Fahrschule:
--     SELECT ref_code, count(*) FROM profiles WHERE ref_code IS NOT NULL GROUP BY 1 ORDER BY 2 DESC;
--   Zahlende pro Kanal:
--     SELECT utm_source, count(*) FILTER (WHERE is_pro) AS pro, count(*) AS gesamt FROM profiles GROUP BY 1;
