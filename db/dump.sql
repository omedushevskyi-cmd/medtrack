DROP TABLE IF EXISTS visits;
DROP TABLE IF EXISTS patients;
DROP TABLE IF EXISTS doctors;

CREATE TABLE doctors
(
    id         BIGINT AUTO_INCREMENT PRIMARY KEY,
    first_name VARCHAR(255) NOT NULL,
    last_name  VARCHAR(255) NOT NULL,
    timezone   VARCHAR(255) NOT NULL
);

CREATE TABLE patients
(
    id         BIGINT AUTO_INCREMENT PRIMARY KEY,
    first_name VARCHAR(255) NOT NULL,
    last_name  VARCHAR(255) NOT NULL,
    INDEX idx_patient_name (first_name, last_name)
);

CREATE TABLE visits
(
    id         BIGINT AUTO_INCREMENT PRIMARY KEY,
    start_utc  TIMESTAMP NOT NULL,
    end_utc    TIMESTAMP NOT NULL,
    patient_id BIGINT    NOT NULL,
    doctor_id  BIGINT    NOT NULL,
    FOREIGN KEY (patient_id) REFERENCES patients (id) ON DELETE CASCADE,
    FOREIGN KEY (doctor_id) REFERENCES doctors (id) ON DELETE CASCADE,
    INDEX idx_visit_doctor_time (doctor_id, start_utc, end_utc),
    INDEX idx_visit_patient_doctor_time (patient_id, doctor_id, start_utc)
);





-- Лікарі
INSERT INTO doctors (first_name, last_name, timezone)
VALUES ('Olena', 'Shevchenko', 'Europe/Kiev'),
       ('Ivan', 'Koval', 'Europe/London'),
       ('Maria', 'Petrenko', 'America/New_York');

-- Пацієнти
INSERT INTO patients (first_name, last_name)
VALUES ('Andriy', 'Ivanov'),
       ('Oksana', 'Petrova'),
       ('Sergiy', 'Bondarenko'),
       ('Kateryna', 'Shevchuk');

-- Візити (UTC)
-- Olena Shevchenko (Europe/Kiev, UTC+3)
INSERT INTO visits (start_utc, end_utc, patient_id, doctor_id)
VALUES ('2025-09-18 08:00:00', '2025-09-18 08:30:00', 1, 1),
       ('2025-09-19 10:00:00', '2025-09-19 10:30:00', 2, 1),
       ('2025-09-20 09:00:00', '2025-09-20 09:30:00', 3, 1);

-- Ivan Koval (Europe/London, UTC+1)
INSERT INTO visits (start_utc, end_utc, patient_id, doctor_id)
VALUES ('2025-09-18 09:00:00', '2025-09-18 09:30:00', 1, 2),
       ('2025-09-19 11:00:00', '2025-09-19 11:30:00', 4, 2);

-- Maria Petrenko (America/New_York, UTC-4)
INSERT INTO visits (start_utc, end_utc, patient_id, doctor_id)
VALUES ('2025-09-18 14:00:00', '2025-09-18 14:30:00', 2, 3),
       ('2025-09-19 15:00:00', '2025-09-19 15:30:00', 3, 3),
       ('2025-09-20 16:00:00', '2025-09-20 16:30:00', 4, 3);
