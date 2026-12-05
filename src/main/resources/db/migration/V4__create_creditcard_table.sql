CREATE TABLE IF NOT EXISTS credit_card (
    card_id VARCHAR(36) NOT NULL,
    debt DOUBLE NOT NULL,
    debt_limit DOUBLE NOT NULL,
    term INT NOT NULL,
    fee_debt_for_year DOUBLE NOT NULL,
    CONSTRAINT pk_credit_card PRIMARY KEY (card_id),
    CONSTRAINT fk_credit_card_card FOREIGN KEY (card_id) REFERENCES card(id)
);