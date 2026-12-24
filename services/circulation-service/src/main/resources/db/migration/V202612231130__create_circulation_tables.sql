create table loans (
    id                    uuid         not null,
    member_id             uuid         not null,
    member_user_id        uuid         not null,
    book_id               uuid         not null,
    book_title            varchar(300) not null,
    book_copy_id          uuid,
    copy_barcode          varchar(50),
    status                varchar(20)  not null,
    rejection_reason      varchar(50),
    borrowed_at           timestamptz,
    due_on                date,
    returned_at           timestamptz,
    renewal_count         integer      not null default 0,
    due_soon_notified_on  date,
    overdue_notified_on   date,
    created_at            timestamptz  not null,
    updated_at            timestamptz  not null,
    version               bigint       not null,
    constraint loans_pkey primary key (id),
    constraint loans_status_check check (status in ('PENDING', 'BORROWED', 'RETURNED', 'REJECTED')),
    constraint loans_renewal_count_check check (renewal_count >= 0),
    constraint loans_due_on_check check (
        status not in ('BORROWED', 'RETURNED')
        or (due_on is not null and borrowed_at is not null and book_copy_id is not null)
    ),
    constraint loans_returned_at_check check ((status = 'RETURNED') = (returned_at is not null))
);

create index loans_member_id_status_idx on loans (member_id, status);
create index loans_member_user_id_idx on loans (member_user_id);
create index loans_status_due_on_idx on loans (status, due_on);

create table loan_renewals (
    id               uuid         not null,
    loan_id          uuid         not null,
    renewal_number   integer      not null,
    previous_due_on  date         not null,
    new_due_on       date         not null,
    renewed_by       uuid         not null,
    created_at       timestamptz  not null,
    updated_at       timestamptz  not null,
    version          bigint       not null,
    constraint loan_renewals_pkey primary key (id),
    constraint loan_renewals_loan_id_fkey foreign key (loan_id) references loans (id),
    constraint loan_renewals_loan_id_renewal_number_key unique (loan_id, renewal_number),
    constraint loan_renewals_new_due_on_check check (new_due_on > previous_due_on)
);

create table idempotency_keys (
    id               uuid          not null,
    user_id          uuid          not null,
    idempotency_key  varchar(100)  not null,
    request_hash     varchar(64)   not null,
    loan_id          uuid          not null,
    created_at       timestamptz   not null,
    updated_at       timestamptz   not null,
    version          bigint        not null,
    constraint idempotency_keys_pkey primary key (id),
    constraint idempotency_keys_loan_id_fkey foreign key (loan_id) references loans (id),
    constraint idempotency_keys_user_id_idempotency_key_key unique (user_id, idempotency_key)
);

create index idempotency_keys_loan_id_idx on idempotency_keys (loan_id);

create table outbox_events (
    id            uuid          not null,
    topic         varchar(200)  not null,
    message_key   varchar(100)  not null,
    payload       jsonb         not null,
    published_at  timestamptz,
    created_at    timestamptz   not null,
    updated_at    timestamptz   not null,
    version       bigint        not null,
    constraint outbox_events_pkey primary key (id)
);

create index outbox_events_waiting_idx on outbox_events (id) where published_at is null;
