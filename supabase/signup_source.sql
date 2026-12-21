-- Adds the optional "how did you hear about us" answer captured at the end of
-- the registration wizard. Run this once in the Supabase SQL Editor. Existing
-- "Users can update own profile" RLS policy (auth.uid() = id) already covers
-- this column, no policy change needed.

ALTER TABLE profiles
  ADD COLUMN IF NOT EXISTS signup_source TEXT;
