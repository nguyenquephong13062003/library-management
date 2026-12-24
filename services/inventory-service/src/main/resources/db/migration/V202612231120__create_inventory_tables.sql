create table book_copies (
    id          uuid         not null,
    book_id     uuid         not null,
    barcode     varchar(50)  not null,
    status      varchar(20)  not null,
    created_at  timestamptz  not null,
    updated_at  timestamptz  not null,
    version     bigint       not null,
    constraint book_copies_pkey primary key (id),
    constraint book_copies_barcode_key unique (barcode),
    constraint book_copies_status_check check (status in ('AVAILABLE', 'ON_LOAN', 'DAMAGED', 'LOST'))
);

create index book_copies_book_id_status_idx on book_copies (book_id, status);

create table copy_reservations (
    id            uuid         not null,
    loan_id       uuid         not null,
    book_copy_id  uuid         not null,
    status        varchar(20)  not null,
    released_at   timestamptz,
    created_at    timestamptz  not null,
    updated_at    timestamptz  not null,
    version       bigint       not null,
    constraint copy_reservations_pkey primary key (id),
    constraint copy_reservations_loan_id_key unique (loan_id),
    constraint copy_reservations_book_copy_id_fkey foreign key (book_copy_id) references book_copies (id),
    constraint copy_reservations_status_check check (status in ('HELD', 'RELEASED')),
    constraint copy_reservations_released_at_check check ((status = 'RELEASED') = (released_at is not null))
);

-- Last line of defence against giving one copy to two readers.
create unique index copy_reservations_held_copy_key on copy_reservations (book_copy_id) where status = 'HELD';
create index copy_reservations_book_copy_id_idx on copy_reservations (book_copy_id);

create table processed_messages (
    message_id    uuid         not null,
    processed_at  timestamptz  not null,
    constraint processed_messages_pkey primary key (message_id)
);
