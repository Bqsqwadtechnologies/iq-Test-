# Optional: online community comments (Supabase)

Without configuration, comments are saved on the device. To share comments between all users:

1. Create a free project at https://supabase.com.
2. Run this SQL in the SQL editor:
```sql
create table public.comments (
  id text primary key,
  author text not null check (char_length(author) <= 40),
  text text not null check (char_length(text) between 1 and 500),
  rating int not null check (rating between 1 and 5),
  test_id text not null,
  score_text text,
  ts bigint not null,
  created_at timestamptz default now()
);
alter table public.comments enable row level security;
create policy "read comments" on public.comments for select using (true);
create policy "post comments" on public.comments for insert with check (true);
```
3. Build with your project URL and anon (public) key:
```bash
./gradlew bundleRelease -PBQIQ_SUPABASE_URL=https://xxxx.supabase.co -PBQIQ_SUPABASE_ANON_KEY=eyJ...
```
or set GitHub secrets `BQIQ_SUPABASE_URL` and `BQIQ_SUPABASE_ANON_KEY`.

Moderate comments from the Supabase table editor.
