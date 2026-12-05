CREATE TABLE IF NOT EXISTS spending
(
    id VARCHAR(36) NOT NULL,
    date_spending TIMESTAMP(6) NOT NULL,
    amount DOUBLE NOT NULL,
    credit_id VARCHAR(36) NOT NULL,
    delete_at TIMESTAMP(6) NULL,
    CONSTRAINT pk_spending PRIMARY KEY (id),
    CONSTRAINT uq_spending_date_spending UNIQUE (date_spending),
    CONSTRAINT fk_spending_credit FOREIGN KEY (credit_id) REFERENCES credit_card(card_id)
);