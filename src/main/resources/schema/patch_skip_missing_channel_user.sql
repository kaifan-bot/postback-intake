-- 没有 channel_user 的记录无法判断是否属于 TikTok 推广，从发送失败改成跳过。
UPDATE involve_conversion
SET sync_status = 'skipped',
    sync_error = 'not_required',
    sync_skip_reason = 'missing_channel_user',
    sync_fail_reason = NULL,
    sync_fail_detail = NULL
WHERE sync_status = 'failed'
  AND sync_fail_reason = 'missing_channel_user';
