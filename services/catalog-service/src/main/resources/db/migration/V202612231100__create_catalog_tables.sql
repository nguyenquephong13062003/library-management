-- Search ignores Vietnamese accents. unaccent is a trusted extension, so no superuser is needed.
create extension if not exists unaccent;

create table authors (
    id          uuid         not null,
    full_name   varchar(200) not null,
    created_at  timestamptz  not null,
    updated_at  timestamptz  not null,
    version     bigint       not null,
    constraint authors_pkey primary key (id)
);

create table categories (
    id          uuid         not null,
    code        varchar(50)  not null,
    name        varchar(100) not null,
    sort_order  integer      not null default 0,
    is_active   boolean      not null default true,
    created_at  timestamptz  not null,
    updated_at  timestamptz  not null,
    version     bigint       not null,
    constraint categories_pkey primary key (id),
    constraint categories_code_key unique (code),
    constraint categories_sort_order_check check (sort_order >= 0)
);

create table books (
    id              uuid         not null,
    title           varchar(300) not null,
    isbn            varchar(13),
    publisher       varchar(200),
    published_year  integer,
    description     text,
    is_active       boolean      not null default true,
    created_at      timestamptz  not null,
    updated_at      timestamptz  not null,
    version         bigint       not null,
    constraint books_pkey primary key (id),
    constraint books_isbn_key unique (isbn),
    constraint books_isbn_check check (isbn ~ '^[0-9]{13}$'),
    constraint books_published_year_check check (published_year between 1000 and 9999)
);

create index books_title_idx on books (title);

create table books_authors (
    book_id    uuid not null,
    author_id  uuid not null,
    constraint books_authors_pkey primary key (book_id, author_id),
    constraint books_authors_book_id_fkey foreign key (book_id) references books (id),
    constraint books_authors_author_id_fkey foreign key (author_id) references authors (id)
);

create index books_authors_author_id_idx on books_authors (author_id);

create table books_categories (
    book_id      uuid not null,
    category_id  uuid not null,
    constraint books_categories_pkey primary key (book_id, category_id),
    constraint books_categories_book_id_fkey foreign key (book_id) references books (id),
    constraint books_categories_category_id_fkey foreign key (category_id) references categories (id)
);

create index books_categories_category_id_idx on books_categories (category_id);
