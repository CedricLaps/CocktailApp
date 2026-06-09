alter table recipes
add column if not exists is_global boolean not null default false;
