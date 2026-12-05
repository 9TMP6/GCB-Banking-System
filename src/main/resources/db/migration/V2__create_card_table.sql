CREATE TABLE IF NOT EXISTS card (
    id VARCHAR(36) NOT NULL,
    type_card VARCHAR(50) NULL,
    grade_card VARCHAR(50) NULL,
    balance DOUBLE NOT NULL,
    pin VARCHAR(255) NOT NULL,
    number_card VARCHAR(255) NOT NULL,
    max_limit_trans DOUBLE NOT NULL,
    min_limit_trans DOUBLE NOT NULL,
    create_at TIMESTAMP(6) NOT NULL,
    delete_at TIMESTAMP(6) NULL,
    blocked BIT(1) NOT NULL,
    effectiveness_time INT NOT NULL,
    fee_trans DOUBLE NOT NULL,
    account_id VARCHAR(36) NULL,
    CONSTRAINT pk_card PRIMARY KEY (id),
    CONSTRAINT fk_card_account FOREIGN KEY (account_id) REFERENCES account(id)
);