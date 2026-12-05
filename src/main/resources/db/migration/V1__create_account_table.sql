CREATE TABLE IF NOT EXISTS account
(
    id VARCHAR(36) NOT NULL,
    number_account VARCHAR(255) NOT NULL,
    role VARCHAR(50) NOT NULL,
    password_account VARCHAR(255) NOT NULL,
    name_owner VARCHAR(255) NOT NULL,
    birthday DATE NOT NULL,
    gender VARCHAR(255) NOT NULL,
    email VARCHAR(255) NOT NULL,
    number_phone VARCHAR(255) NOT NULL,
    create_at TIMESTAMP(6) NOT NULL,
    delete_at TIMESTAMP(6) NULL,
    default_card_id VARCHAR(255) NULL,
    blocked BIT(1) NOT NULL,
    authenticated BIT(1) NOT NULL,
    CONSTRAINT pk_account PRIMARY KEY (id)
);