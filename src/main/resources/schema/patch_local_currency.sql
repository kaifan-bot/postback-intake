-- 给仍只存美元金额的已有库执行。
ALTER TABLE involve_conversion
    MODIFY COLUMN usd_payout DECIMAL(18, 6) DEFAULT NULL,
    ADD COLUMN payout_local DECIMAL(18, 6) DEFAULT NULL AFTER usd_sale_amount,
    ADD COLUMN sale_amount_local DECIMAL(18, 6) DEFAULT NULL AFTER payout_local,
    ADD COLUMN conversion_currency VARCHAR(8) DEFAULT NULL AFTER sale_amount_local;
