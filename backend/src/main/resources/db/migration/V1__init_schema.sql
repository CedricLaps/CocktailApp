create extension if not exists "pgcrypto";

create table users (
    id uuid primary key default gen_random_uuid(),
    username varchar(255) not null unique,
    email varchar(255) not null unique,
    password varchar(255) not null
);

create table user_roles (
    user_id uuid not null references users(id) on delete cascade,
    role varchar(50) not null,
    primary key (user_id, role)
);

create table ingredients (
    id uuid primary key default gen_random_uuid(),
    name varchar(255) not null unique
);

create table recipes (
    id uuid primary key default gen_random_uuid(),
    name varchar(255) not null,
    description varchar(2000) not null,
    instructions varchar(4000) not null,
    created_by uuid not null references users(id),
    created_at timestamp with time zone not null default now(),
    updated_at timestamp with time zone not null default now()
);

create table recipe_categories (
    recipe_id uuid not null references recipes(id) on delete cascade,
    category varchar(50) not null,
    primary key (recipe_id, category)
);

create table recipe_ingredients (
    id uuid primary key default gen_random_uuid(),
    recipe_id uuid not null references recipes(id) on delete cascade,
    ingredient_id uuid not null references ingredients(id),
    amount numeric(10, 2) not null,
    unit varchar(50) not null
);

create table favorites (
    id uuid primary key default gen_random_uuid(),
    user_id uuid not null references users(id) on delete cascade,
    recipe_id uuid not null references recipes(id) on delete cascade,
    unique (user_id, recipe_id)
);

create table ratings (
    id uuid primary key default gen_random_uuid(),
    user_id uuid not null references users(id) on delete cascade,
    recipe_id uuid not null references recipes(id) on delete cascade,
    stars integer not null check (stars between 1 and 5),
    comment varchar(1000),
    unique (user_id, recipe_id)
);
