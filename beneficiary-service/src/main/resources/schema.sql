create table if not exists beneficiaries (
    id uuid primary key,
    nom varchar(100) not null,
    prenom varchar(100) not null,
    rib varchar(24) not null,
    type varchar(16) not null
);
