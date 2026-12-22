create table users (
    id            bigint generated always as identity primary key,
    email         varchar(254) not null,
    password_hash varchar(255) not null,
    created_at    timestamptz  not null,
    constraint users_email_unique unique (email),
    constraint users_email_lowercase check (email = lower(email))
);
