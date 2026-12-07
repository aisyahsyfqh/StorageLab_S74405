CREATE TABLE IF NOT EXISTS courses (
    code TEXT PRIMARY KEY,
    title TEXT NOT NULL,
    credit INTEGER
);

INSERT OR REPLACE INTO courses (code, title, credit)
VALUES ('MOB101', 'Mobile Programming', 3);

INSERT OR REPLACE INTO courses (code, title, credit)
VALUES ('WEB101', 'Web Programming', 3);

INSERT OR REPLACE INTO courses (code, title, credit)
VALUES ('PRJ401', 'Final Year Project', 6);

CREATE TABLE IF NOT EXISTS lecturers (
    lecturer_id INTEGER PRIMARY KEY,
    lecturer_name TEXT NOT NULL
);

INSERT OR REPLACE INTO lecturers (lecturer_id, lecturer_name)
VALUES (1, 'Mr Adam');

INSERT OR REPLACE INTO lecturers (lecturer_id, lecturer_name)
VALUES (2, 'Ms Sarah');