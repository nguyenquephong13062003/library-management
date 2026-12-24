create table notifications (
    id          uuid          not null,
    member_id   uuid          not null,
    user_id     uuid          not null,
    type        varchar(20)   not null,
    loan_id     uuid          not null,
    book_title  varchar(300)  not null,
    due_on      date          not null,
    read_at     timestamptz,
    created_at  timestamptz   not null,
    updated_at  timestamptz   not null,
    version     bigint        not null,
    constraint notifications_pkey primary key (id),
    constraint notifications_type_check check (type in ('DUE_SOON', 'OVERDUE')),
    constraint notifications_loan_id_type_due_on_key unique (loan_id, type, due_on)
);

create index notifications_user_id_created_at_idx on notifications (user_id, created_at);

create table processed_messages (
    message_id    uuid         not null,
    processed_at  timestamptz  not null,
    constraint processed_messages_pkey primary key (message_id)
);
