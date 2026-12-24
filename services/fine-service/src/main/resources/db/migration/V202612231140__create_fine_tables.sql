create table fine_policies (
    id          uuid            not null,
    daily_rate  numeric(19, 2)  not null,
    valid_from  date            not null,
    valid_to    date,
    created_at  timestamptz     not null,
    updated_at  timestamptz     not null,
    version     bigint          not null,
    constraint fine_policies_pkey primary key (id),
    constraint fine_policies_daily_rate_check check (daily_rate > 0),
    constraint fine_policies_valid_to_check check (valid_to > valid_from),
    -- One rate per day: periods are [valid_from, valid_to) and may not overlap.
    constraint fine_policies_period_excl exclude using gist (daterange(valid_from, valid_to) with &&)
);

create table fines (
    id              uuid            not null,
    loan_id         uuid            not null,
    member_id       uuid            not null,
    member_user_id  uuid            not null,
    book_title      varchar(300)    not null,
    due_on          date            not null,
    returned_on     date            not null,
    days_late       integer         not null,
    fine_policy_id  uuid            not null,
    daily_rate      numeric(19, 2)  not null,
    amount          numeric(19, 2)  not null,
    created_at      timestamptz     not null,
    updated_at      timestamptz     not null,
    version         bigint          not null,
    constraint fines_pkey primary key (id),
    constraint fines_loan_id_key unique (loan_id),
    constraint fines_fine_policy_id_fkey foreign key (fine_policy_id) references fine_policies (id),
    constraint fines_days_late_check check (days_late > 0 and days_late = returned_on - due_on),
    constraint fines_amount_check check (amount = days_late * daily_rate)
);

create index fines_member_id_idx on fines (member_id);
create index fines_member_user_id_idx on fines (member_user_id);
create index fines_fine_policy_id_idx on fines (fine_policy_id);

create table processed_messages (
    message_id    uuid         not null,
    processed_at  timestamptz  not null,
    constraint processed_messages_pkey primary key (message_id)
);

-- The first rate, approved by the project owner on 2026-12-23.
insert into fine_policies (id, daily_rate, valid_from, created_at, updated_at, version)
values ('019b7000-0000-7000-8000-000000000001', 5000, '2026-01-01', now(), now(), 0);
