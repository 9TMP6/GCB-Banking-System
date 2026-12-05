CREATE TABLE IF NOT EXISTS history_transaction
(
    id VARCHAR(36) NOT NULL,
    source VARCHAR(36) NOT NULL,
    target VARCHAR(36) NOT NULL,
    amount DOUBLE NOT NULL,
    time TIMESTAMP(6) NOT NULL,
    content VARCHAR(100) NOT NULL,
    card_id VARCHAR(36) NOT NULL,
    account_id VARCHAR(36) NOT NULL,
    CONSTRAINT pk_history_transaction PRIMARY KEY (id),
    CONSTRAINT fk_history_transaction_card FOREIGN KEY (card_id) REFERENCES card(id),
    CONSTRAINT fk_history_transaction_account FOREIGN KEY (account_id) REFERENCES account(id)

);