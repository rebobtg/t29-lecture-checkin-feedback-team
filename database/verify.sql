-- 在建表和导入教学数据后执行，仅查询，不修改数据。
SELECT 'sys_user' table_name, COUNT(*) row_count FROM sys_user
UNION ALL SELECT 'venue',COUNT(*) FROM venue
UNION ALL SELECT 'lecture',COUNT(*) FROM lecture
UNION ALL SELECT 'lecture_registration',COUNT(*) FROM lecture_registration
UNION ALL SELECT 'lecture_checkin',COUNT(*) FROM lecture_checkin
UNION ALL SELECT 'participation_process_record',COUNT(*) FROM participation_process_record
UNION ALL SELECT 'lecture_feedback',COUNT(*) FROM lecture_feedback
UNION ALL SELECT 'feedback_reply',COUNT(*) FROM feedback_reply
UNION ALL SELECT 'business_status_log',COUNT(*) FROM business_status_log;
SELECT l.id,l.title,l.status,v.name venue_name,u.display_name organizer_name
FROM lecture l JOIN venue v ON v.id=l.venue_id JOIN sys_user u ON u.id=l.organizer_id ORDER BY l.id;
SELECT status,COUNT(*) FROM lecture GROUP BY status;
SELECT COUNT(*) feedback_count,SUM(score) score_sum,AVG(score) average_score FROM lecture_feedback;

-- 刚导入时，模拟学生 01 应能分别体验签到和反馈，且历史记录与状态相符。
SELECT COUNT(*) AS ready_to_check_in
FROM lecture l JOIN lecture_registration r ON r.lecture_id=l.id
WHERE r.student_id=4 AND r.status='REGISTERED' AND l.status='CHECKIN_OPEN'
  AND (UTC_TIMESTAMP() + INTERVAL 8 HOUR)>=l.checkin_open_at AND (UTC_TIMESTAMP() + INTERVAL 8 HOUR)<l.start_at;
SELECT COUNT(*) AS ready_to_review
FROM lecture l JOIN lecture_registration r ON r.lecture_id=l.id
JOIN lecture_checkin c ON c.registration_id=r.id
LEFT JOIN lecture_feedback f ON f.registration_id=r.id
WHERE r.student_id=4 AND r.status='ATTENDED' AND l.status='FEEDBACK_OPEN'
  AND (UTC_TIMESTAMP() + INTERVAL 8 HOUR)>=l.end_at AND (UTC_TIMESTAMP() + INTERVAL 8 HOUR)<l.feedback_deadline AND f.id IS NULL;
-- 以下两项应为零。
SELECT COUNT(*) AS missing_registration_logs
FROM lecture_registration r WHERE NOT EXISTS (
    SELECT 1 FROM business_status_log b
    WHERE b.registration_id=r.id AND b.lecture_id=r.lecture_id AND b.to_status=r.status
);
SELECT COUNT(*) AS invalid_checkin_times
FROM lecture_checkin c JOIN lecture_registration r ON r.id=c.registration_id
JOIN lecture l ON l.id=r.lecture_id
WHERE c.checked_at<l.checkin_open_at OR c.checked_at>=l.start_at;
