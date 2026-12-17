-- Read-only verification, run after schema.sql and seed.sql in the selected database.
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
