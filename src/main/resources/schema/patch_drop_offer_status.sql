-- Involve 回传不再提供 offer_status，已有库删除该列。
ALTER TABLE involve_conversion
    DROP COLUMN offer_status;
