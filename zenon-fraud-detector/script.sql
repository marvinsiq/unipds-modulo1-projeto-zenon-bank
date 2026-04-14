use transactions;

create table transactions
(
    id               BIGINT PRIMARY KEY AUTO_INCREMENT,
    step             BIGINT NOT NULL,
    type             ENUM('CASH_IN', 'CASH_OUT', 'DEBIT', 'PAYMENT', 'TRANSFER') NOT NULL,
    amount           DECIMAL(17, 2)  NOT NULL,
    name_orig        VARCHAR(30) NOT NULL,
    old_balance_orig DECIMAL(17, 2) NOT NULL,
    new_balance_orig DECIMAL(17, 2) NOT NULL,
    name_Dest        VARCHAR(30) NOT NULL,
    old_balance_dest DECIMAL(17, 2) NOT NULL,
    new_balance_dest DECIMAL(17, 2) NOT NULL,
    is_fraud         BIT NOT NULL,
    is_flagged_fraud BIT NOT NULL
);