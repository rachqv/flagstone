create table projects (
    id         bigint generated always as identity primary key,
    owner_id   bigint       not null references users on delete cascade,
    name       varchar(100) not null,
    created_at timestamptz  not null,
    constraint projects_owner_name_unique unique (owner_id, name)
);

create table flags (
    id         bigint generated always as identity primary key,
    project_id bigint       not null references projects on delete cascade,
    name       varchar(100) not null,
    enabled    boolean      not null,
    created_at timestamptz  not null,
    constraint flags_project_name_unique unique (project_id, name)
);
