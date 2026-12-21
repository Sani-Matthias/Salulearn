-- Adds state for the custom push-notification opt-in flow (OneSignal Web Push).
-- Run this once in the Supabase SQL Editor. Existing "Users can update own profile"
-- RLS policy (auth.uid() = id) already covers these new columns, no policy change needed.

ALTER TABLE profiles
  ADD COLUMN IF NOT EXISTS push_permission_status TEXT DEFAULT 'unasked'
    CHECK (push_permission_status IN ('unasked', 'granted', 'dismissed', 'later')),
  ADD COLUMN IF NOT EXISTS push_prompt_lesson_count INTEGER DEFAULT 0;
