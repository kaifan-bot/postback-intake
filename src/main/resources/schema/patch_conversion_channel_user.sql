-- 给已有 involve_conversion 补上公共 channel_user，并从 aff_sub 回填。
ALTER TABLE involve_conversion
    ADD COLUMN channel_user VARCHAR(128) DEFAULT NULL AFTER conversion_currency,
    ADD KEY idx_involve_conversion_channel_user (channel_user);

UPDATE involve_conversion
SET channel_user = affiliate_sub1
WHERE (channel_user IS NULL OR channel_user = '')
  AND affiliate_sub1 IS NOT NULL
  AND affiliate_sub1 <> '';
