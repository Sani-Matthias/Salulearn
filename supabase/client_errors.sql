-- Lightweight error monitoring: the app writes uncaught JS errors here.
-- Run this once in the Supabase SQL Editor.

CREATE TABLE IF NOT EXISTS client_errors (
  id BIGSERIAL PRIMARY KEY,
  created_at TIMESTAMPTZ NOT NULL DEFAULT NOW(),
  user_id UUID,            -- no FK on purpose: errors before/after signup are kept too
  message TEXT NOT NULL,
  stack TEXT,
  source TEXT,             -- 'error' | 'unhandledrejection' | 'react'
  page TEXT,
  user_agent TEXT,
  app_version TEXT
);

ALTER TABLE client_errors ENABLE ROW LEVEL SECURITY;

-- Anyone (also logged-out visitors) may INSERT, nobody may read via the API.
-- Read the errors in the Supabase dashboard (Table editor / SQL editor).
DROP POLICY IF EXISTS "Anyone can report errors" ON client_errors;
CREATE POLICY "Anyone can report errors" ON client_errors
  FOR INSERT TO anon, authenticated
  WITH CHECK (
    char_length(message) <= 1000
    AND (stack IS NULL OR char_length(stack) <= 4000)
    AND (user_id IS NULL OR user_id = auth.uid())
  );

CREATE INDEX IF NOT EXISTS idx_client_errors_created_at ON client_errors(created_at DESC);

-- Delete entries older than 90 days (as stated in the privacy policy).
-- Option A: run manually now and then:
--   DELETE FROM client_errors WHERE created_at < NOW() - INTERVAL '90 days';
-- Option B: automatically every night with pg_cron (Database → Extensions → enable pg_cron), then:
--   SELECT cron.schedule('cleanup-client-errors', '0 3 * * *',
--     $$DELETE FROM client_errors WHERE created_at < NOW() - INTERVAL '90 days'$$);

-- Useful query: most frequent errors of the last 7 days
--   SELECT message, count(*), max(created_at) AS zuletzt
--   FROM client_errors WHERE created_at > NOW() - INTERVAL '7 days'
--   GROUP BY message ORDER BY 2 DESC LIMIT 30;
