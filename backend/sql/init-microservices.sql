-- Init all microservice databases (MySQL docker entrypoint)
CREATE DATABASE IF NOT EXISTS fitness_auth DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci;
CREATE DATABASE IF NOT EXISTS fitness_exercise DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci;
CREATE DATABASE IF NOT EXISTS fitness_workout DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci;

SET NAMES utf8mb4;

-- ========== auth ==========
USE fitness_auth;

DROP TABLE IF EXISTS sys_user;
CREATE TABLE sys_user
(
    id         BIGINT PRIMARY KEY AUTO_INCREMENT,
    username   VARCHAR(64)  NOT NULL UNIQUE,
    password   VARCHAR(100) NOT NULL,
    nickname   VARCHAR(64)  NULL,
    created_at DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP
);

-- demo user is seeded by auth-service on startup (demo / demo123)
-- INSERT omitted intentionally so password hash stays in sync with BCrypt encoder

-- ========== exercise ==========
USE fitness_exercise;

DROP TABLE IF EXISTS workout_template_item;
DROP TABLE IF EXISTS workout_template;
DROP TABLE IF EXISTS exercise_preset;
DROP TABLE IF EXISTS body_part;

CREATE TABLE body_part
(
    id    BIGINT PRIMARY KEY AUTO_INCREMENT,
    code  VARCHAR(50)  NOT NULL UNIQUE,
    name  VARCHAR(100) NOT NULL,
    sort  INT          NOT NULL DEFAULT 0
);

INSERT INTO body_part (code, name, sort)
VALUES ('chest', '胸部', 1),
       ('shoulder', '肩部', 2),
       ('back', '背部', 3),
       ('legs', '腿部', 4),
       ('abs', '腹部', 5),
       ('biceps', '肱二头', 6),
       ('triceps', '肱三头', 7);

CREATE TABLE exercise_preset
(
    id             BIGINT PRIMARY KEY AUTO_INCREMENT,
    body_part_code VARCHAR(50)  NOT NULL,
    action_name    VARCHAR(100) NOT NULL,
    sort           INT          NOT NULL DEFAULT 0,
    is_builtin     TINYINT      NOT NULL DEFAULT 0,
    UNIQUE KEY uk_body_part_action (body_part_code, action_name)
);

INSERT INTO exercise_preset (body_part_code, action_name, sort, is_builtin)
VALUES ('chest', '杠铃卧推', 1, 1),
       ('chest', '哑铃卧推', 2, 1),
       ('chest', '上斜哑铃卧推', 3, 1),
       ('chest', '绳索夹胸', 4, 1),
       ('chest', '双杠臂屈伸', 5, 1),
       ('shoulder', '实力推', 1, 1),
       ('shoulder', '哑铃肩推', 2, 1),
       ('shoulder', '哑铃侧平举', 3, 1),
       ('shoulder', '俯身后束飞鸟', 4, 1),
       ('shoulder', '面拉', 5, 1),
       ('back', '引体向上', 1, 1),
       ('back', '高位下拉', 2, 1),
       ('back', '杠铃划船', 3, 1),
       ('back', '坐姿划船', 4, 1),
       ('back', '罗马尼亚硬拉', 5, 1),
       ('legs', '深蹲', 1, 1),
       ('legs', '腿屈伸', 2, 1),
       ('legs', '箭步蹲', 3, 1),
       ('legs', '腿弯举', 4, 1),
       ('abs', '仰卧卷腹', 1, 1),
       ('abs', '悬垂举腿', 2, 1),
       ('abs', '绳索卷腹', 3, 1),
       ('biceps', '杠铃弯举', 1, 1),
       ('biceps', '哑铃弯举', 2, 1),
       ('biceps', '锤式弯举', 3, 1),
       ('biceps', '牧师椅弯举', 4, 1),
       ('biceps', '龙门架绳索弯举', 5, 1),
       ('triceps', '直臂下压', 1, 1),
       ('triceps', '仰卧臂屈伸', 2, 1),
       ('triceps', '脑后臂屈伸', 3, 1),
       ('triceps', '窄距卧推', 4, 1),
       ('triceps', '双马尾下压', 5, 1);

CREATE TABLE workout_template
(
    id   BIGINT PRIMARY KEY AUTO_INCREMENT,
    code VARCHAR(50)  NOT NULL UNIQUE,
    name VARCHAR(100) NOT NULL,
    sort INT          NOT NULL DEFAULT 0
);

CREATE TABLE workout_template_item
(
    id             BIGINT PRIMARY KEY AUTO_INCREMENT,
    template_id    BIGINT       NOT NULL,
    body_part_code VARCHAR(50)  NOT NULL,
    action_name    VARCHAR(100) NOT NULL,
    set_details    JSON         NOT NULL,
    sort           INT          NOT NULL DEFAULT 0,
    CONSTRAINT fk_template_id FOREIGN KEY (template_id) REFERENCES workout_template (id) ON DELETE CASCADE
);

INSERT INTO workout_template (code, name, sort)
VALUES ('push', '推日', 1),
       ('pull', '拉日', 2),
       ('legs', '腿日', 3);

INSERT INTO workout_template_item (template_id, body_part_code, action_name, set_details, sort)
VALUES
    (1, 'chest', '杠铃卧推', '[{"reps":12,"weight":60,"restSeconds":90},{"reps":10,"weight":70,"restSeconds":120},{"reps":8,"weight":75,"restSeconds":120}]', 1),
    (1, 'chest', '哑铃卧推', '[{"reps":12,"weight":24,"restSeconds":90},{"reps":10,"weight":28,"restSeconds":90}]', 2),
    (1, 'shoulder', '哑铃肩推', '[{"reps":12,"weight":20,"restSeconds":90},{"reps":10,"weight":22,"restSeconds":90}]', 3),
    (1, 'triceps', '直臂下压', '[{"reps":15,"weight":25,"restSeconds":60},{"reps":12,"weight":30,"restSeconds":60}]', 4),
    (2, 'back', '引体向上', '[{"reps":8,"weight":0,"restSeconds":120},{"reps":8,"weight":0,"restSeconds":120}]', 1),
    (2, 'back', '杠铃划船', '[{"reps":12,"weight":50,"restSeconds":90},{"reps":10,"weight":60,"restSeconds":90}]', 2),
    (2, 'biceps', '杠铃弯举', '[{"reps":12,"weight":25,"restSeconds":60},{"reps":10,"weight":30,"restSeconds":60}]', 3),
    (3, 'legs', '深蹲', '[{"reps":12,"weight":80,"restSeconds":120},{"reps":10,"weight":90,"restSeconds":120},{"reps":8,"weight":100,"restSeconds":120}]', 1),
    (3, 'legs', '腿弯举', '[{"reps":12,"weight":35,"restSeconds":90},{"reps":12,"weight":40,"restSeconds":90}]', 2),
    (3, 'abs', '仰卧卷腹', '[{"reps":20,"weight":0,"restSeconds":45},{"reps":20,"weight":0,"restSeconds":45}]', 3);

-- ========== workout ==========
USE fitness_workout;

DROP TABLE IF EXISTS workout_item;
DROP TABLE IF EXISTS workout_record;

CREATE TABLE workout_record
(
    id         BIGINT PRIMARY KEY AUTO_INCREMENT,
    user_id    BIGINT       NOT NULL,
    name       VARCHAR(100) NOT NULL,
    date       DATE         NOT NULL,
    created_at DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP,
    KEY idx_user_date (user_id, date)
);

CREATE TABLE workout_item
(
    id             BIGINT PRIMARY KEY AUTO_INCREMENT,
    record_id      BIGINT       NOT NULL,
    body_part_code VARCHAR(50)  NOT NULL,
    action_name    VARCHAR(100) NOT NULL,
    set_details    JSON         NOT NULL,
    CONSTRAINT fk_record_id FOREIGN KEY (record_id) REFERENCES workout_record (id) ON DELETE CASCADE
);
