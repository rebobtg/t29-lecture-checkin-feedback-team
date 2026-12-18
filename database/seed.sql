SET NAMES utf8mb4;
START TRANSACTION;
-- 全部时间共用同一个北京时间基准，避免容器默认时区不同导致演示窗口偏移。
SET @demo_now = UTC_TIMESTAMP() + INTERVAL 8 HOUR;
-- 以下均为模拟账号，公开教学口令 T29Demo!2026 仅用于本地演示。
INSERT INTO sys_user(id,username,password_hash,display_name,role) VALUES (1,'admin_demo','$2b$12$kClRV.AWGvZ85nztRFS74.DcoPNUTjLz0fWYi2r7nqvhRrd907RMi','模拟管理员01','ADMIN');
INSERT INTO sys_user(id,username,password_hash,display_name,role) VALUES (2,'organizer_demo','$2b$12$kClRV.AWGvZ85nztRFS74.DcoPNUTjLz0fWYi2r7nqvhRrd907RMi','模拟主办方02','ORGANIZER');
INSERT INTO sys_user(id,username,password_hash,display_name,role) VALUES (3,'organizer_b','$2b$12$kClRV.AWGvZ85nztRFS74.DcoPNUTjLz0fWYi2r7nqvhRrd907RMi','模拟主办方03','ORGANIZER');
INSERT INTO sys_user(id,username,password_hash,display_name,role) VALUES (4,'student_01','$2b$12$kClRV.AWGvZ85nztRFS74.DcoPNUTjLz0fWYi2r7nqvhRrd907RMi','模拟学生04','STUDENT');
INSERT INTO sys_user(id,username,password_hash,display_name,role) VALUES (5,'student_02','$2b$12$kClRV.AWGvZ85nztRFS74.DcoPNUTjLz0fWYi2r7nqvhRrd907RMi','模拟学生05','STUDENT');
INSERT INTO sys_user(id,username,password_hash,display_name,role) VALUES (6,'student_03','$2b$12$kClRV.AWGvZ85nztRFS74.DcoPNUTjLz0fWYi2r7nqvhRrd907RMi','模拟学生06','STUDENT');
INSERT INTO sys_user(id,username,password_hash,display_name,role) VALUES (7,'student_04','$2b$12$kClRV.AWGvZ85nztRFS74.DcoPNUTjLz0fWYi2r7nqvhRrd907RMi','模拟学生07','STUDENT');
INSERT INTO sys_user(id,username,password_hash,display_name,role) VALUES (8,'student_05','$2b$12$kClRV.AWGvZ85nztRFS74.DcoPNUTjLz0fWYi2r7nqvhRrd907RMi','模拟学生08','STUDENT');
INSERT INTO sys_user(id,username,password_hash,display_name,role) VALUES (9,'student_06','$2b$12$kClRV.AWGvZ85nztRFS74.DcoPNUTjLz0fWYi2r7nqvhRrd907RMi','模拟学生09','STUDENT');
INSERT INTO sys_user(id,username,password_hash,display_name,role) VALUES (10,'student_07','$2b$12$kClRV.AWGvZ85nztRFS74.DcoPNUTjLz0fWYi2r7nqvhRrd907RMi','模拟学生10','STUDENT');
INSERT INTO sys_user(id,username,password_hash,display_name,role) VALUES (11,'student_08','$2b$12$kClRV.AWGvZ85nztRFS74.DcoPNUTjLz0fWYi2r7nqvhRrd907RMi','模拟学生11','STUDENT');
INSERT INTO sys_user(id,username,password_hash,display_name,role) VALUES (12,'student_09','$2b$12$kClRV.AWGvZ85nztRFS74.DcoPNUTjLz0fWYi2r7nqvhRrd907RMi','模拟学生12','STUDENT');
INSERT INTO sys_user(id,username,password_hash,display_name,role) VALUES (13,'student_10','$2b$12$kClRV.AWGvZ85nztRFS74.DcoPNUTjLz0fWYi2r7nqvhRrd907RMi','模拟学生13','STUDENT');
INSERT INTO sys_user(id,username,password_hash,display_name,role) VALUES (14,'student_11','$2b$12$kClRV.AWGvZ85nztRFS74.DcoPNUTjLz0fWYi2r7nqvhRrd907RMi','模拟学生14','STUDENT');
INSERT INTO sys_user(id,username,password_hash,display_name,role) VALUES (15,'student_12','$2b$12$kClRV.AWGvZ85nztRFS74.DcoPNUTjLz0fWYi2r7nqvhRrd907RMi','模拟学生15','STUDENT');
INSERT INTO venue(id,name,location,capacity) VALUES(1,'知行报告厅','模拟校区 · 第1教学楼', 120);
INSERT INTO venue(id,name,location,capacity) VALUES(2,'图书馆学术厅','模拟校区 · 第2教学楼', 140);
INSERT INTO venue(id,name,location,capacity) VALUES(3,'创新工坊','模拟校区 · 第3教学楼', 160);
INSERT INTO venue(id,name,location,capacity) VALUES(4,'人文交流厅','模拟校区 · 第4教学楼', 180);
INSERT INTO venue(id,name,location,capacity) VALUES(5,'智慧阶梯教室','模拟校区 · 第5教学楼', 200);
INSERT INTO venue(id,name,location,capacity) VALUES(6,'未来实验室','模拟校区 · 第6教学楼', 220);
INSERT INTO venue(id,name,location,capacity) VALUES(7,'星河会议室','模拟校区 · 第7教学楼', 240);
INSERT INTO venue(id,name,location,capacity) VALUES(8,'艺术沙龙厅','模拟校区 · 第8教学楼', 260);
INSERT INTO venue(id,name,location,capacity) VALUES(9,'研学报告厅','模拟校区 · 第9教学楼', 280);
INSERT INTO venue(id,name,location,capacity) VALUES(10,'开放讨论室','模拟校区 · 第10教学楼', 300);
INSERT INTO lecture(id,title,summary,speaker,category,organizer_id,venue_id,capacity,status,registration_deadline,checkin_open_at,start_at,end_at,feedback_deadline) VALUES(1,'与人工智能共同思考','这是一场面向校园学习者的专题讲座。通过案例分享、方法讲解与现场讨论，连接课堂知识与真实问题。所有讲者、场地及活动信息均为教学模拟数据。','模拟讲者01','科技前沿',2,1,80,'REG_OPEN',DATE_ADD(@demo_now,INTERVAL 2 DAY),DATE_ADD(@demo_now,INTERVAL 3 DAY),DATE_ADD(DATE_ADD(@demo_now,INTERVAL 3 DAY),INTERVAL 30 MINUTE),DATE_ADD(DATE_ADD(@demo_now,INTERVAL 3 DAY),INTERVAL 150 MINUTE),DATE_ADD(@demo_now,INTERVAL 6 DAY));
INSERT INTO lecture(id,title,summary,speaker,category,organizer_id,venue_id,capacity,status,registration_deadline,checkin_open_at,start_at,end_at,feedback_deadline) VALUES(2,'从校园走向职业世界','这是一场面向校园学习者的专题讲座。通过案例分享、方法讲解与现场讨论，连接课堂知识与真实问题。所有讲者、场地及活动信息均为教学模拟数据。','模拟讲者02','职业成长',3,2,80,'REG_OPEN',DATE_ADD(@demo_now,INTERVAL 3 DAY),DATE_ADD(@demo_now,INTERVAL 4 DAY),DATE_ADD(DATE_ADD(@demo_now,INTERVAL 4 DAY),INTERVAL 30 MINUTE),DATE_ADD(DATE_ADD(@demo_now,INTERVAL 4 DAY),INTERVAL 150 MINUTE),DATE_ADD(@demo_now,INTERVAL 7 DAY));
INSERT INTO lecture(id,title,summary,speaker,category,organizer_id,venue_id,capacity,status,registration_deadline,checkin_open_at,start_at,end_at,feedback_deadline) VALUES(3,'在城市里发现建筑之美','这是一场面向校园学习者的专题讲座。通过案例分享、方法讲解与现场讨论，连接课堂知识与真实问题。所有讲者、场地及活动信息均为教学模拟数据。','模拟讲者03','人文艺术',2,3,80,'DRAFT',DATE_ADD(@demo_now,INTERVAL 4 DAY),DATE_ADD(@demo_now,INTERVAL 5 DAY),DATE_ADD(DATE_ADD(@demo_now,INTERVAL 5 DAY),INTERVAL 30 MINUTE),DATE_ADD(DATE_ADD(@demo_now,INTERVAL 5 DAY),INTERVAL 150 MINUTE),DATE_ADD(@demo_now,INTERVAL 8 DAY));
INSERT INTO lecture(id,title,summary,speaker,category,organizer_id,venue_id,capacity,status,registration_deadline,checkin_open_at,start_at,end_at,feedback_deadline) VALUES(4,'数据背后的科学方法','这是一场面向校园学习者的专题讲座。通过案例分享、方法讲解与现场讨论，连接课堂知识与真实问题。所有讲者、场地及活动信息均为教学模拟数据。','模拟讲者04','学术研究',2,4,80,'DRAFT',DATE_ADD(@demo_now,INTERVAL 5 DAY),DATE_ADD(@demo_now,INTERVAL 6 DAY),DATE_ADD(DATE_ADD(@demo_now,INTERVAL 6 DAY),INTERVAL 30 MINUTE),DATE_ADD(DATE_ADD(@demo_now,INTERVAL 6 DAY),INTERVAL 150 MINUTE),DATE_ADD(@demo_now,INTERVAL 9 DAY));
INSERT INTO lecture(id,title,summary,speaker,category,organizer_id,venue_id,capacity,status,registration_deadline,checkin_open_at,start_at,end_at,feedback_deadline) VALUES(5,'开源世界的第一步','这是一场面向校园学习者的专题讲座。通过案例分享、方法讲解与现场讨论，连接课堂知识与真实问题。所有讲者、场地及活动信息均为教学模拟数据。','模拟讲者05','科技前沿',2,5,80,'CHECKIN_OPEN',DATE_SUB(@demo_now,INTERVAL 2 HOUR),DATE_SUB(@demo_now,INTERVAL 1 HOUR),DATE_ADD(@demo_now,INTERVAL 1 HOUR),DATE_ADD(@demo_now,INTERVAL 2 HOUR),DATE_ADD(@demo_now,INTERVAL 3 DAY));
INSERT INTO lecture(id,title,summary,speaker,category,organizer_id,venue_id,capacity,status,registration_deadline,checkin_open_at,start_at,end_at,feedback_deadline) VALUES(6,'阅读一座城市的记忆','这是一场面向校园学习者的专题讲座。通过案例分享、方法讲解与现场讨论，连接课堂知识与真实问题。所有讲者、场地及活动信息均为教学模拟数据。','模拟讲者06','职业成长',3,6,80,'CHECKIN_OPEN',DATE_SUB(@demo_now,INTERVAL 2 HOUR),DATE_SUB(@demo_now,INTERVAL 1 HOUR),DATE_SUB(@demo_now,INTERVAL 10 MINUTE),DATE_ADD(@demo_now,INTERVAL 2 HOUR),DATE_ADD(@demo_now,INTERVAL 3 DAY));
INSERT INTO lecture(id,title,summary,speaker,category,organizer_id,venue_id,capacity,status,registration_deadline,checkin_open_at,start_at,end_at,feedback_deadline) VALUES(7,'让想法成为可用的产品','这是一场面向校园学习者的专题讲座。通过案例分享、方法讲解与现场讨论，连接课堂知识与真实问题。所有讲者、场地及活动信息均为教学模拟数据。','模拟讲者07','人文艺术',2,7,80,'IN_PROGRESS',DATE_SUB(@demo_now,INTERVAL 5 HOUR),DATE_SUB(@demo_now,INTERVAL 4 HOUR),DATE_SUB(@demo_now,INTERVAL 3 HOUR),DATE_ADD(@demo_now,INTERVAL 1 HOUR),DATE_ADD(@demo_now,INTERVAL 3 DAY));
INSERT INTO lecture(id,title,summary,speaker,category,organizer_id,venue_id,capacity,status,registration_deadline,checkin_open_at,start_at,end_at,feedback_deadline) VALUES(8,'青年研究者的学术表达','这是一场面向校园学习者的专题讲座。通过案例分享、方法讲解与现场讨论，连接课堂知识与真实问题。所有讲者、场地及活动信息均为教学模拟数据。','模拟讲者08','学术研究',2,8,80,'IN_PROGRESS',DATE_SUB(@demo_now,INTERVAL 5 HOUR),DATE_SUB(@demo_now,INTERVAL 4 HOUR),DATE_SUB(@demo_now,INTERVAL 3 HOUR),DATE_SUB(@demo_now,INTERVAL 1 HOUR),DATE_ADD(@demo_now,INTERVAL 3 DAY));
INSERT INTO lecture(id,title,summary,speaker,category,organizer_id,venue_id,capacity,status,registration_deadline,checkin_open_at,start_at,end_at,feedback_deadline) VALUES(9,'可持续设计与日常生活','这是一场面向校园学习者的专题讲座。通过案例分享、方法讲解与现场讨论，连接课堂知识与真实问题。所有讲者、场地及活动信息均为教学模拟数据。','模拟讲者09','科技前沿',2,9,80,'FEEDBACK_OPEN',DATE_SUB(@demo_now,INTERVAL 5 DAY),DATE_SUB(@demo_now,INTERVAL 4 DAY),DATE_ADD(DATE_SUB(@demo_now,INTERVAL 4 DAY),INTERVAL 30 MINUTE),DATE_SUB(@demo_now,INTERVAL 3 DAY),DATE_ADD(@demo_now,INTERVAL 3 DAY));
INSERT INTO lecture(id,title,summary,speaker,category,organizer_id,venue_id,capacity,status,registration_deadline,checkin_open_at,start_at,end_at,feedback_deadline) VALUES(10,'走进计算机视觉','这是一场面向校园学习者的专题讲座。通过案例分享、方法讲解与现场讨论，连接课堂知识与真实问题。所有讲者、场地及活动信息均为教学模拟数据。','模拟讲者10','职业成长',3,10,80,'FEEDBACK_OPEN',DATE_SUB(@demo_now,INTERVAL 5 DAY),DATE_SUB(@demo_now,INTERVAL 4 DAY),DATE_ADD(DATE_SUB(@demo_now,INTERVAL 4 DAY),INTERVAL 30 MINUTE),DATE_SUB(@demo_now,INTERVAL 3 DAY),DATE_SUB(@demo_now,INTERVAL 1 DAY));
INSERT INTO lecture(id,title,summary,speaker,category,organizer_id,venue_id,capacity,status,registration_deadline,checkin_open_at,start_at,end_at,feedback_deadline) VALUES(11,'从零构建你的知识体系','这是一场面向校园学习者的专题讲座。通过案例分享、方法讲解与现场讨论，连接课堂知识与真实问题。所有讲者、场地及活动信息均为教学模拟数据。','模拟讲者11','人文艺术',2,1,80,'CLOSED',DATE_SUB(@demo_now,INTERVAL 5 DAY),DATE_SUB(@demo_now,INTERVAL 4 DAY),DATE_ADD(DATE_SUB(@demo_now,INTERVAL 4 DAY),INTERVAL 30 MINUTE),DATE_SUB(@demo_now,INTERVAL 3 DAY),DATE_SUB(@demo_now,INTERVAL 1 DAY));
INSERT INTO lecture(id,title,summary,speaker,category,organizer_id,venue_id,capacity,status,registration_deadline,checkin_open_at,start_at,end_at,feedback_deadline) VALUES(12,'科技与人文的交汇点','这是一场面向校园学习者的专题讲座。通过案例分享、方法讲解与现场讨论，连接课堂知识与真实问题。所有讲者、场地及活动信息均为教学模拟数据。','模拟讲者12','学术研究',2,2,80,'CLOSED',DATE_SUB(@demo_now,INTERVAL 5 DAY),DATE_SUB(@demo_now,INTERVAL 4 DAY),DATE_ADD(DATE_SUB(@demo_now,INTERVAL 4 DAY),INTERVAL 30 MINUTE),DATE_SUB(@demo_now,INTERVAL 3 DAY),DATE_SUB(@demo_now,INTERVAL 1 DAY));
INSERT INTO lecture_registration(id,lecture_id,student_id,status,eligible_at_cutoff,created_at) VALUES(1,12,4,'ATTENDED',1,DATE_SUB(@demo_now,INTERVAL 6 DAY));
INSERT INTO lecture_checkin(registration_id,checked_at) VALUES(1,DATE_SUB(@demo_now,INTERVAL 4 DAY));
INSERT INTO lecture_feedback(id,registration_id,score,content,created_at) VALUES(1,1,4,'模拟评价：课程内容清晰，希望增加案例交流。',DATE_SUB(@demo_now,INTERVAL 2 DAY));
INSERT INTO feedback_reply(feedback_id,actor_id,content,created_at) VALUES(1,2,'模拟回复：感谢建议，将完善后续讲座安排。',DATE_SUB(@demo_now,INTERVAL 1 DAY));
INSERT INTO lecture_registration(id,lecture_id,student_id,status,eligible_at_cutoff,created_at) VALUES(2,12,5,'ATTENDED',1,DATE_SUB(@demo_now,INTERVAL 6 DAY));
INSERT INTO lecture_checkin(registration_id,checked_at) VALUES(2,DATE_SUB(@demo_now,INTERVAL 4 DAY));
INSERT INTO lecture_feedback(id,registration_id,score,content,created_at) VALUES(2,2,5,'模拟评价：课程内容清晰，希望增加案例交流。',DATE_SUB(@demo_now,INTERVAL 2 DAY));
INSERT INTO feedback_reply(feedback_id,actor_id,content,created_at) VALUES(2,2,'模拟回复：感谢建议，将完善后续讲座安排。',DATE_SUB(@demo_now,INTERVAL 1 DAY));
INSERT INTO lecture_registration(id,lecture_id,student_id,status,eligible_at_cutoff,created_at) VALUES(3,12,6,'ATTENDED',1,DATE_SUB(@demo_now,INTERVAL 6 DAY));
INSERT INTO lecture_checkin(registration_id,checked_at) VALUES(3,DATE_SUB(@demo_now,INTERVAL 4 DAY));
INSERT INTO lecture_feedback(id,registration_id,score,content,created_at) VALUES(3,3,3,'模拟评价：课程内容清晰，希望增加案例交流。',DATE_SUB(@demo_now,INTERVAL 2 DAY));
INSERT INTO feedback_reply(feedback_id,actor_id,content,created_at) VALUES(3,2,'模拟回复：感谢建议，将完善后续讲座安排。',DATE_SUB(@demo_now,INTERVAL 1 DAY));
INSERT INTO lecture_registration(id,lecture_id,student_id,status,eligible_at_cutoff,created_at) VALUES(4,12,7,'ATTENDED',1,DATE_SUB(@demo_now,INTERVAL 6 DAY));
INSERT INTO lecture_checkin(registration_id,checked_at) VALUES(4,DATE_SUB(@demo_now,INTERVAL 4 DAY));
INSERT INTO lecture_feedback(id,registration_id,score,content,created_at) VALUES(4,4,4,'模拟评价：课程内容清晰，希望增加案例交流。',DATE_SUB(@demo_now,INTERVAL 2 DAY));
INSERT INTO feedback_reply(feedback_id,actor_id,content,created_at) VALUES(4,2,'模拟回复：感谢建议，将完善后续讲座安排。',DATE_SUB(@demo_now,INTERVAL 1 DAY));
INSERT INTO lecture_registration(id,lecture_id,student_id,status,eligible_at_cutoff,created_at) VALUES(5,12,8,'ATTENDED',1,DATE_SUB(@demo_now,INTERVAL 6 DAY));
INSERT INTO lecture_checkin(registration_id,checked_at) VALUES(5,DATE_SUB(@demo_now,INTERVAL 4 DAY));
INSERT INTO lecture_feedback(id,registration_id,score,content,created_at) VALUES(5,5,5,'模拟评价：课程内容清晰，希望增加案例交流。',DATE_SUB(@demo_now,INTERVAL 2 DAY));
INSERT INTO feedback_reply(feedback_id,actor_id,content,created_at) VALUES(5,2,'模拟回复：感谢建议，将完善后续讲座安排。',DATE_SUB(@demo_now,INTERVAL 1 DAY));
INSERT INTO lecture_registration(id,lecture_id,student_id,status,eligible_at_cutoff,created_at) VALUES(6,12,9,'ATTENDED',1,DATE_SUB(@demo_now,INTERVAL 6 DAY));
INSERT INTO lecture_checkin(registration_id,checked_at) VALUES(6,DATE_SUB(@demo_now,INTERVAL 4 DAY));
INSERT INTO lecture_feedback(id,registration_id,score,content,created_at) VALUES(6,6,3,'模拟评价：课程内容清晰，希望增加案例交流。',DATE_SUB(@demo_now,INTERVAL 2 DAY));
INSERT INTO feedback_reply(feedback_id,actor_id,content,created_at) VALUES(6,2,'模拟回复：感谢建议，将完善后续讲座安排。',DATE_SUB(@demo_now,INTERVAL 1 DAY));
INSERT INTO lecture_registration(id,lecture_id,student_id,status,eligible_at_cutoff,created_at) VALUES(7,12,10,'ATTENDED',1,DATE_SUB(@demo_now,INTERVAL 6 DAY));
INSERT INTO lecture_checkin(registration_id,checked_at) VALUES(7,DATE_SUB(@demo_now,INTERVAL 4 DAY));
INSERT INTO lecture_feedback(id,registration_id,score,content,created_at) VALUES(7,7,4,'模拟评价：课程内容清晰，希望增加案例交流。',DATE_SUB(@demo_now,INTERVAL 2 DAY));
INSERT INTO feedback_reply(feedback_id,actor_id,content,created_at) VALUES(7,2,'模拟回复：感谢建议，将完善后续讲座安排。',DATE_SUB(@demo_now,INTERVAL 1 DAY));
INSERT INTO lecture_registration(id,lecture_id,student_id,status,eligible_at_cutoff,created_at) VALUES(8,12,11,'ATTENDED',1,DATE_SUB(@demo_now,INTERVAL 6 DAY));
INSERT INTO lecture_checkin(registration_id,checked_at) VALUES(8,DATE_SUB(@demo_now,INTERVAL 4 DAY));
INSERT INTO lecture_feedback(id,registration_id,score,content,created_at) VALUES(8,8,5,'模拟评价：课程内容清晰，希望增加案例交流。',DATE_SUB(@demo_now,INTERVAL 2 DAY));
INSERT INTO feedback_reply(feedback_id,actor_id,content,created_at) VALUES(8,2,'模拟回复：感谢建议，将完善后续讲座安排。',DATE_SUB(@demo_now,INTERVAL 1 DAY));
INSERT INTO lecture_registration(id,lecture_id,student_id,status,eligible_at_cutoff,created_at) VALUES(9,12,12,'ATTENDED',1,DATE_SUB(@demo_now,INTERVAL 6 DAY));
INSERT INTO lecture_checkin(registration_id,checked_at) VALUES(9,DATE_SUB(@demo_now,INTERVAL 4 DAY));
INSERT INTO lecture_feedback(id,registration_id,score,content,created_at) VALUES(9,9,3,'模拟评价：课程内容清晰，希望增加案例交流。',DATE_SUB(@demo_now,INTERVAL 2 DAY));
INSERT INTO feedback_reply(feedback_id,actor_id,content,created_at) VALUES(9,2,'模拟回复：感谢建议，将完善后续讲座安排。',DATE_SUB(@demo_now,INTERVAL 1 DAY));
INSERT INTO lecture_registration(id,lecture_id,student_id,status,eligible_at_cutoff,created_at) VALUES(10,12,13,'ATTENDED',1,DATE_SUB(@demo_now,INTERVAL 6 DAY));
INSERT INTO lecture_checkin(registration_id,checked_at) VALUES(10,DATE_SUB(@demo_now,INTERVAL 4 DAY));
INSERT INTO lecture_feedback(id,registration_id,score,content,created_at) VALUES(10,10,4,'模拟评价：课程内容清晰，希望增加案例交流。',DATE_SUB(@demo_now,INTERVAL 2 DAY));
INSERT INTO feedback_reply(feedback_id,actor_id,content,created_at) VALUES(10,2,'模拟回复：感谢建议，将完善后续讲座安排。',DATE_SUB(@demo_now,INTERVAL 1 DAY));

-- 5 号场次供学生签到，6 号供主办方开讲，8 号可结束，9 号可评价，10 号可关闭。
INSERT INTO lecture_registration(id,lecture_id,student_id,status,eligible_at_cutoff,created_at) VALUES
  (11,5,4,'REGISTERED',0,@demo_now - INTERVAL 3 HOUR),
  (12,6,5,'CHECKED_IN',1,@demo_now - INTERVAL 3 HOUR),
  (13,6,6,'REGISTERED',0,@demo_now - INTERVAL 3 HOUR),
  (14,9,4,'ATTENDED',1,@demo_now - INTERVAL 6 DAY),
  (15,9,5,'NO_SHOW',1,@demo_now - INTERVAL 6 DAY);
INSERT INTO lecture_checkin(registration_id,checked_at) VALUES
  (12,@demo_now - INTERVAL 30 MINUTE),
  (14,@demo_now - INTERVAL 4 DAY + INTERVAL 10 MINUTE);

-- 以下为模拟业务历史，不是实测记录。阶段序号同时用作讲座版本号。
UPDATE lecture SET
  created_at=@demo_now - INTERVAL 8 DAY,
  version=FIELD(status,'DRAFT','REG_OPEN','CHECKIN_OPEN','IN_PROGRESS','FEEDBACK_OPEN','CLOSED')-1
WHERE id BETWEEN 1 AND 12;
INSERT INTO business_status_log(lecture_id,business_type,from_status,to_status,actor_id,remark,created_at)
SELECT l.id,'LECTURE',s.previous_status,s.next_status,l.organizer_id,s.note,
       CASE s.step
         WHEN 0 THEN l.created_at
         WHEN 1 THEN l.created_at + INTERVAL 1 DAY
         WHEN 2 THEN l.checkin_open_at
         WHEN 3 THEN l.start_at
         WHEN 4 THEN l.end_at
         WHEN 5 THEN l.feedback_deadline
       END
FROM lecture l JOIN (
  SELECT 0 step, NULL previous_status, 'DRAFT' next_status, '模拟创建草稿' note
  UNION ALL SELECT 1,'DRAFT','REG_OPEN','模拟发布讲座'
  UNION ALL SELECT 2,'REG_OPEN','CHECKIN_OPEN','模拟开放签到'
  UNION ALL SELECT 3,'CHECKIN_OPEN','IN_PROGRESS','模拟开始讲座'
  UNION ALL SELECT 4,'IN_PROGRESS','FEEDBACK_OPEN','模拟开放反馈'
  UNION ALL SELECT 5,'FEEDBACK_OPEN','CLOSED','模拟关闭讲座'
) s ON s.step<=l.version
ORDER BY l.id,s.step;

INSERT INTO participation_process_record(registration_id,actor_id,action,remark,created_at)
SELECT id,student_id,'REGISTER','模拟报名',created_at FROM lecture_registration;
INSERT INTO participation_process_record(registration_id,actor_id,action,remark,created_at)
SELECT r.id,r.student_id,'CHECK_IN','模拟签到',c.checked_at
FROM lecture_registration r JOIN lecture_checkin c ON c.registration_id=r.id;
INSERT INTO participation_process_record(registration_id,actor_id,action,remark,created_at)
SELECT r.id,l.organizer_id,IF(r.status='ATTENDED','ATTEND','NO_SHOW'),
       IF(r.status='ATTENDED','模拟确认到场','模拟标记缺席'),l.start_at
FROM lecture_registration r JOIN lecture l ON l.id=r.lecture_id
WHERE r.status IN ('ATTENDED','NO_SHOW');

INSERT INTO business_status_log(lecture_id,registration_id,business_type,from_status,to_status,actor_id,remark,created_at)
SELECT r.lecture_id,r.id,'REGISTRATION',
       CASE p.action WHEN 'REGISTER' THEN NULL WHEN 'ATTEND' THEN 'CHECKED_IN' ELSE 'REGISTERED' END,
       CASE p.action WHEN 'REGISTER' THEN 'REGISTERED' WHEN 'CHECK_IN' THEN 'CHECKED_IN'
                     WHEN 'ATTEND' THEN 'ATTENDED' WHEN 'NO_SHOW' THEN 'NO_SHOW' END,
       p.actor_id,p.remark,p.created_at
FROM participation_process_record p JOIN lecture_registration r ON r.id=p.registration_id
ORDER BY p.created_at,p.id;
UPDATE lecture_registration SET version=CASE status WHEN 'ATTENDED' THEN 2 WHEN 'REGISTERED' THEN 0 ELSE 1 END
WHERE id BETWEEN 1 AND 15;
COMMIT;
