-- Reference schema for an optional Supabase deployment.
-- The shipped app runs fully without this schema. Do not expose service_role keys.
--
-- The current Android build only exercises the verify-developer-role Edge Function,
-- and only when SUPABASE_URL / SUPABASE_ANON_KEY are configured.

create table if not exists public.profiles (
    id uuid primary key references auth.users (id) on delete cascade,
    app_user_id text unique,
    public_id text not null,
    username text not null,
    role text not null default 'LEARNER' check (role in ('LEARNER', 'DEVELOPER')),
    total_xp integer not null default 0,
    total_score integer not null default 0,
    updated_at timestamptz not null default now()
);

alter table public.profiles enable row level security;

-- Public leaderboard-safe projection: no email, password hash, or private identifiers.
create or replace view public.leaderboard
with (security_invoker = true) as
select
    public_id,
    username,
    total_xp,
    total_score
from public.profiles;

grant select on public.leaderboard to anon, authenticated;

-- Optional example RPC contract. The shipped app does not call this yet.
create or replace function public.sync_progress(payload jsonb)
returns jsonb
language plpgsql
security definer
set search_path = public
as $$
begin
    -- Validate auth.uid(), ownership, and payload shape before writing.
    -- Keep all privileged writes here, never in the Android client.
    return jsonb_build_object('accepted', false, 'reason', 'not_deployed');
end;
$$;

revoke all on function public.sync_progress(jsonb) from public;
grant execute on function public.sync_progress(jsonb) to authenticated;

-- The Edge Function `verify-developer-role` must use the service-role key server-side:
--
-- export async function handler(req: Request): Promise<Response> {
--   const { userId } = await req.json()
--   const { data, error } = await adminClient
--     .from('profiles')
--     .select('role')
--     .eq('app_user_id', userId)
--     .maybeSingle()
--   if (error) return new Response(JSON.stringify({ developer: false }), { status: 500 })
--   return Response.json({ developer: data?.role === 'DEVELOPER' })
-- }
