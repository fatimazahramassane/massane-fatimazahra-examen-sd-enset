create table if not exists transfers (
    id uuid primary key,
    beneficiary_id uuid not null,
    rib_source varchar(24) not null,
    montant decimal(18, 2) not null,
    description varchar(500) not null,
    created_at timestamp with time zone not null,
    type varchar(16) not null,
    statut varchar(16) not null
);
