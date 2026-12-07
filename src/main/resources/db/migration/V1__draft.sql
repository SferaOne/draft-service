create table draft(
    draft_id uuid primary key,
    document jsonb not null,
    created_at timestamptz not null default now()
);
