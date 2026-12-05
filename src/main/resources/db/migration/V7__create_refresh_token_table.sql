CREATE TABLE IF NOT EXISTS refresh_token
(
    id VARCHAR(36) NOT NULL,
    token VARCHAR(36) NOT NULL,
    expired TIMESTAMP(6) NOT NULL,
    revoked BOOLEAN NOT NULL DEFAULT FALSE,
    account_id VARCHAR(36) NOT NULL,
    CONSTRAINT pk_refresh_token PRIMARY KEY (id),
    CONSTRAINT fk_refresh_token_account FOREIGN KEY (account_id) REFERENCES account(id)
)