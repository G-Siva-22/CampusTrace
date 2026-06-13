INSERT IGNORE INTO users (id, name, email, password, role, karma_points, created_at) VALUES
(1, 'Asha Student', 'student1@college.edu', '$2a$10$1dkQa4Hj7H0yV2Sq5gJgiudvRngNHYZKFEW9d21j82HJvx8VXFszC', 'STUDENT', 0, NOW()),
(2, 'Ravi Student', 'student2@college.edu', '$2a$10$1dkQa4Hj7H0yV2Sq5gJgiudvRngNHYZKFEW9d21j82HJvx8VXFszC', 'STUDENT', 0, NOW()),
(3, 'Meera Staff', 'staff@college.edu', '$2a$10$1dkQa4Hj7H0yV2Sq5gJgiudvRngNHYZKFEW9d21j82HJvx8VXFszC', 'STAFF', 0, NOW()),
(4, 'Campus Admin', 'admin@college.edu', '$2a$10$1dkQa4Hj7H0yV2Sq5gJgiudvRngNHYZKFEW9d21j82HJvx8VXFszC', 'ADMIN', 0, NOW()),
(5, 'Nisha Helper', 'helper@college.edu', '$2a$10$1dkQa4Hj7H0yV2Sq5gJgiudvRngNHYZKFEW9d21j82HJvx8VXFszC', 'STUDENT', 25, NOW());

INSERT IGNORE INTO item_report (id, user_id, type, title, description, category, location_name, item_time, status, held_by_security, created_at, expires_at) VALUES
(1, 1, 'LOST', 'Blue leather wallet', 'Blue leather wallet with student id and metro card inside', 'WALLET', 'Library second floor', '2026-06-01 10:00:00', 'RESOLVED', false, '2026-06-01 10:30:00', '2026-07-01 10:30:00'),
(2, 5, 'FOUND', 'Blue wallet found', 'Found a blue leather wallet with college id and metro card', 'WALLET', 'Library second floor', '2026-06-01 12:00:00', 'RESOLVED', true, '2026-06-01 12:15:00', '2026-07-01 12:15:00'),
(3, 2, 'LOST', 'Black Dell laptop bag', 'Black laptop bag with Dell charger notebooks and USB cable', 'BAG', 'Computer lab block A', '2026-06-02 14:00:00', 'MATCHED', false, '2026-06-02 14:20:00', '2026-07-02 14:20:00'),
(4, 3, 'FOUND', 'Laptop bag near lab', 'Black Dell laptop bag found with charger and notebooks', 'BAG', 'Computer lab block A', '2026-06-02 16:00:00', 'MATCHED', true, '2026-06-02 16:10:00', '2026-07-02 16:10:00'),
(5, 1, 'LOST', 'ID card missing', 'College id card with blue lanyard lost near canteen', 'ID_CARD', 'Main canteen', '2026-06-03 09:00:00', 'MATCHED', false, '2026-06-03 09:30:00', '2026-07-03 09:30:00'),
(6, 2, 'FOUND', 'Student ID card', 'Found college id card with blue lanyard around canteen entrance', 'ID_CARD', 'Canteen entrance', '2026-06-03 10:00:00', 'MATCHED', true, '2026-06-03 10:05:00', '2026-07-03 10:05:00'),
(7, 5, 'LOST', 'Keys with red tag', 'Small set of keys with red tag', 'KEYS', 'Auditorium', '2026-06-04 18:00:00', 'OPEN', false, '2026-06-04 18:20:00', '2026-07-04 18:20:00'),
(8, 3, 'FOUND', 'Wireless earbuds', 'White wireless earbuds found in charging case', 'ELECTRONICS', 'Sports complex', '2026-06-05 11:00:00', 'OPEN', true, '2026-06-05 11:15:00', '2026-07-05 11:15:00'),
(9, 2, 'LOST', 'Grey hoodie', 'Grey hoodie left after evening practice', 'CLOTHING', 'Sports complex', '2026-06-05 19:00:00', 'OPEN', false, '2026-06-05 19:30:00', '2026-07-05 19:30:00'),
(10, 1, 'FOUND', 'Calculator found', 'Scientific calculator found on classroom desk', 'ELECTRONICS', 'Room 204', '2026-06-06 13:00:00', 'OPEN', false, '2026-06-06 13:10:00', '2026-07-06 13:10:00');

INSERT IGNORE INTO match_suggestion (id, lost_report_id, found_report_id, score, category_score, description_score, location_score, time_score, status, created_at) VALUES
(1, 1, 2, 88.00, 30.00, 18.00, 25.00, 15.00, 'RESOLVED', '2026-06-01 12:20:00'),
(2, 3, 4, 90.00, 30.00, 20.00, 25.00, 15.00, 'PENDING', '2026-06-02 16:20:00'),
(3, 5, 6, 72.00, 30.00, 12.00, 15.00, 15.00, 'PENDING', '2026-06-03 10:10:00');

INSERT IGNORE INTO handoff (id, match_id, claimer_id, agreed_location, agreed_time, status, resolved_at, created_at) VALUES
(1, 1, 1, 'Library security desk', '2026-06-01 17:00:00', 'COMPLETED', '2026-06-01 17:10:00', '2026-06-01 12:30:00');
