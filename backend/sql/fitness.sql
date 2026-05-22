CREATE DATABASE IF NOT EXISTS fitness DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci;
USE fitness;

DROP TABLE IF EXISTS workout_item;
DROP TABLE IF EXISTS workout_record;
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
    UNIQUE KEY uk_body_part_action (body_part_code, action_name)
);

INSERT INTO exercise_preset (body_part_code, action_name, sort)
VALUES ('chest', '杠铃卧推', 1),
       ('chest', '哑铃卧推', 2),
       ('chest', '上斜哑铃卧推', 3),
       ('chest', '绳索夹胸', 4),
       ('chest', '双杠臂屈伸', 5),
       ('shoulder', '实力推', 1),
       ('shoulder', '哑铃肩推', 2),
       ('shoulder', '哑铃侧平举', 3),
       ('shoulder', '俯身后束飞鸟', 4),
       ('shoulder', '面拉', 5),
       ('back', '引体向上', 1),
       ('back', '高位下拉', 2),
       ('back', '杠铃划船', 3),
       ('back', '坐姿划船', 4),
       ('back', '罗马尼亚硬拉', 5),
       ('legs', '深蹲', 1),
       ('legs', '腿屈伸', 2),
       ('legs', '箭步蹲', 3),
       ('legs', '腿弯举', 5),
       ('abs', '仰卧卷腹', 1),
       ('abs', '悬垂举腿', 2),
       ('abs', '绳索卷腹', 3),
       ('biceps', '杠铃弯举', 1),
       ('biceps', '哑铃弯举', 2),
       ('biceps', '锤式弯举', 3),
       ('biceps', '牧师椅弯举', 4),
       ('biceps', '龙门架绳索弯举', 5),
       ('triceps', '直臂下压', 1),
       ('triceps', '仰卧臂屈伸', 2),
       ('triceps', '脑后臂屈伸', 3),
       ('triceps', '窄距卧推', 4);
       ('triceps', '双马尾下压', 5);


CREATE TABLE workout_record
(
    id         BIGINT PRIMARY KEY AUTO_INCREMENT,
    name       VARCHAR(100) NOT NULL,
    date       DATE         NOT NULL,
    created_at DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP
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
