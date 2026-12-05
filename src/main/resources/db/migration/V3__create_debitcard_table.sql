CREATE TABLE IF NOT EXISTS debit_card (
    card_id VARCHAR(36) NOT NULL,
    min_limit_balance DOUBLE NOT NULL,
    CONSTRAINT pk_debit_card PRIMARY KEY (card_id),
    CONSTRAINT fk_debit_card_card FOREIGN KEY (card_id) REFERENCES card(id)
);