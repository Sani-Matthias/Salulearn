import { createClient, type SupabaseClient, type User } from '@supabase/supabase-js'

// Shared helpers for the serverless functions. Files starting with "_" are not
// deployed as their own endpoints by Vercel.

export function getAdminClient(): SupabaseClient | null {
  const { SUPABASE_URL, SUPABASE_SERVICE_ROLE_KEY } = process.env
  if (!SUPABASE_URL || !SUPABASE_SERVICE_ROLE_KEY) return null
  return createClient(SUPABASE_URL, SUPABASE_SERVICE_ROLE_KEY, { auth: { persistSession: false } })
}

// Verifies the Supabase access token from the "Authorization: Bearer <jwt>" header and
// returns the user. Never trust a userId sent in the request body.
export async function getUserFromRequest(
  admin: SupabaseClient,
  authHeader: string | string[] | undefined | null
): Promise<User | null> {
  const header = Array.isArray(authHeader) ? authHeader[0] : authHeader
  const token = header?.startsWith('Bearer ') ? header.slice(7).trim() : null
  if (!token) return null
  const { data, error } = await admin.auth.getUser(token)
  if (error || !data.user) return null
  return data.user
}

export function getOrigin(headers: Record<string, string | string[] | undefined>): string {
  const allowed = (process.env.PUBLIC_SITE_URL || '').replace(/\/$/, '')
  if (allowed) return allowed
  const origin = headers.origin
  if (typeof origin === 'string' && origin) return origin
  return `https://${headers.host}`
}
