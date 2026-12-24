-- Search ignores Vietnamese accents. unaccent is a trusted extension, so no superuser is needed.
create extension if not exists unaccent;

create table members (
    id               uuid         not null,
    user_id          uuid         not null,
    card_number      varchar(20)  not null,
    full_name        varchar(200) not null,
    email            varchar(254) not null,
    phone            varchar(20),
    card_status      varchar(20)  not null,
    card_expires_on  date         not null,
    created_at       timestamptz  not null,
    updated_at       timestamptz  not null,
    version          bigint       not null,
    constraint members_pkey primary key (id),
    constraint members_user_id_key unique (user_id),
    constraint members_card_number_key unique (card_number),
    constraint members_email_key unique (email),
    constraint members_card_status_check check (card_status in ('ACTIVE', 'SUSPENDED', 'CLOSED'))
);

create index members_full_name_idx on members (full_name);
