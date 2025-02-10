-- Löschen vorhandener Daten
TRUNCATE TABLE users, roles, user_roles, classes, courses, lessons, rooms CASCADE;

-- Rollen einfügen
INSERT INTO roles (name) VALUES 
('ADMIN'),
('TEACHER'),
('STUDENTS');

-- Räume einfügen
INSERT INTO rooms (location) VALUES
('R101'),
('R102'),
('R103'),
('R104'),
('R105');

-- Benutzer einfügen
INSERT INTO users (email, encrypted_password, name, lastname, created_at) VALUES
('admin@bbs2.de', '$2a$10$YEgJE8nJ5CJ2g4YsX5OQR.1QF8H2RUgHHHmWj0k0h5XqsyZHVQyPe', 'Admin', 'User', CURRENT_TIMESTAMP),
('lehrer1@bbs2.de', '$2a$10$YEgJE8nJ5CJ2g4YsX5OQR.1QF8H2RUgHHHmWj0k0h5XqsyZHVQyPe', 'Max', 'Mustermann', CURRENT_TIMESTAMP),
('lehrer2@bbs2.de', '$2a$10$YEgJE8nJ5CJ2g4YsX5OQR.1QF8H2RUgHHHmWj0k0h5XqsyZHVQyPe', 'Anna', 'Schmidt', CURRENT_TIMESTAMP),
('student1@bbs2.de', '$2a$10$YEgJE8nJ5CJ2g4YsX5OQR.1QF8H2RUgHHHmWj0k0h5XqsyZHVQyPe', 'Lisa', 'Müller', CURRENT_TIMESTAMP),
('student2@bbs2.de', '$2a$10$YEgJE8nJ5CJ2g4YsX5OQR.1QF8H2RUgHHHmWj0k0h5XqsyZHVQyPe', 'Tom', 'Weber', CURRENT_TIMESTAMP),
('student3@bbs2.de', '$2a$10$YEgJE8nJ5CJ2g4YsX5OQR.1QF8H2RUgHHHmWj0k0h5XqsyZHVQyPe', 'Sarah', 'Fischer', CURRENT_TIMESTAMP);

-- Benutzerrollen zuweisen
INSERT INTO user_roles (user_id, role_id) 
SELECT u.id, r.id FROM users u, roles r WHERE u.email = 'admin@bbs2.de' AND r.name = 'ADMIN';

INSERT INTO user_roles (user_id, role_id) 
SELECT u.id, r.id FROM users u, roles r WHERE u.email LIKE 'lehrer%' AND r.name = 'TEACHER';

INSERT INTO user_roles (user_id, role_id) 
SELECT u.id, r.id FROM users u, roles r WHERE u.email LIKE 'student%' AND r.name = 'STUDENTS';

-- Klassen einfügen
INSERT INTO classes (name) VALUES
('FI21A'),
('FI21B'),
('FI22A'),
('FI22B');

-- Kurse einfügen
INSERT INTO courses (name) VALUES
('Mathematik'),
('Informatik'),
('Deutsch'),
('Englisch'),
('Wirtschaft'),
('Sport');

-- Lehrer den Kursen zuweisen
INSERT INTO course_teachers (course_id, teacher_id)
SELECT DISTINCT c.id, u.id 
FROM courses c 
CROSS JOIN users u 
WHERE u.email = 'lehrer1@bbs2.de' 
AND c.name IN ('Mathematik', 'Informatik');

INSERT INTO course_teachers (course_id, teacher_id)
SELECT DISTINCT c.id, u.id 
FROM courses c 
CROSS JOIN users u 
WHERE u.email = 'lehrer2@bbs2.de' 
AND c.name IN ('Deutsch', 'Englisch');

-- Schüler den Kursen zuweisen
INSERT INTO course_students (course_id, student_id)
SELECT DISTINCT c.id, u.id 
FROM courses c 
CROSS JOIN users u 
WHERE u.email LIKE 'student%' 
AND c.name IN ('Mathematik', 'Informatik', 'Deutsch', 'Englisch');

-- Lektionen einfügen
INSERT INTO lessons (course_id, room_id, name, startzeit, endzeit, is_cancelled)
SELECT DISTINCT
    c.id,
    r.id,
    c.name,
    CURRENT_DATE + INTERVAL '8 hours',
    CURRENT_DATE + INTERVAL '9 hours 30 minutes',
    false
FROM courses c 
CROSS JOIN rooms r
WHERE c.name = 'Mathematik' AND r.location = 'R101';

INSERT INTO lessons (course_id, room_id, name, startzeit, endzeit, is_cancelled)
SELECT DISTINCT
    c.id,
    r.id,
    c.name,
    CURRENT_DATE + INTERVAL '10 hours',
    CURRENT_DATE + INTERVAL '11 hours 30 minutes',
    false
FROM courses c 
CROSS JOIN rooms r
WHERE c.name = 'Informatik' AND r.location = 'R102';

INSERT INTO lessons (course_id, room_id, name, startzeit, endzeit, is_cancelled)
SELECT DISTINCT
    c.id,
    r.id,
    c.name,
    CURRENT_DATE + INTERVAL '13 hours',
    CURRENT_DATE + INTERVAL '14 hours 30 minutes',
    false
FROM courses c 
CROSS JOIN rooms r
WHERE c.name = 'Deutsch' AND r.location = 'R103'; 