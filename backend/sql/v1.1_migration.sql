USE fitness;

SET NAMES utf8mb4;

-- 若列已存在会报错，可忽略后继续执行后续语句
ALTER TABLE exercise_preset ADD COLUMN is_builtin TINYINT NOT NULL DEFAULT 0 AFTER sort;
UPDATE exercise_preset SET is_builtin = 1;

CREATE TABLE IF NOT EXISTS workout_template
(
    id   BIGINT PRIMARY KEY AUTO_INCREMENT,
    code VARCHAR(50)  NOT NULL UNIQUE,
    name VARCHAR(100) NOT NULL,
    sort INT          NOT NULL DEFAULT 0
);

CREATE TABLE IF NOT EXISTS workout_template_item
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
       ('legs', '腿日', 3)
ON DUPLICATE KEY UPDATE name = VALUES(name), sort = VALUES(sort);

DELETE ti FROM workout_template_item ti
INNER JOIN workout_template t ON ti.template_id = t.id
WHERE t.code IN ('push', 'pull', 'legs');

INSERT INTO workout_template_item (template_id, body_part_code, action_name, set_details, sort)
SELECT t.id, v.body_part_code, v.action_name, v.set_details, v.sort
FROM workout_template t
         JOIN (
    SELECT 'push' AS code, 'chest' AS body_part_code, '杠铃卧推' AS action_name,
           '[{"reps":12,"weight":60,"restSeconds":90},{"reps":10,"weight":70,"restSeconds":120},{"reps":8,"weight":75,"restSeconds":120}]' AS set_details, 1 AS sort
    UNION ALL SELECT 'push', 'chest', '哑铃卧推', '[{"reps":12,"weight":24,"restSeconds":90},{"reps":10,"weight":28,"restSeconds":90}]', 2
    UNION ALL SELECT 'push', 'shoulder', '哑铃肩推', '[{"reps":12,"weight":20,"restSeconds":90},{"reps":10,"weight":22,"restSeconds":90}]', 3
    UNION ALL SELECT 'push', 'triceps', '直臂下压', '[{"reps":15,"weight":25,"restSeconds":60},{"reps":12,"weight":30,"restSeconds":60}]', 4
    UNION ALL SELECT 'pull', 'back', '引体向上', '[{"reps":8,"weight":0,"restSeconds":120},{"reps":8,"weight":0,"restSeconds":120}]', 1
    UNION ALL SELECT 'pull', 'back', '杠铃划船', '[{"reps":12,"weight":50,"restSeconds":90},{"reps":10,"weight":60,"restSeconds":90}]', 2
    UNION ALL SELECT 'pull', 'biceps', '杠铃弯举', '[{"reps":12,"weight":25,"restSeconds":60},{"reps":10,"weight":30,"restSeconds":60}]', 3
    UNION ALL SELECT 'legs', 'legs', '深蹲', '[{"reps":12,"weight":80,"restSeconds":120},{"reps":10,"weight":90,"restSeconds":120},{"reps":8,"weight":100,"restSeconds":120}]', 1
    UNION ALL SELECT 'legs', 'legs', '腿弯举', '[{"reps":12,"weight":35,"restSeconds":90},{"reps":12,"weight":40,"restSeconds":90}]', 2
    UNION ALL SELECT 'legs', 'abs', '仰卧卷腹', '[{"reps":20,"weight":0,"restSeconds":45},{"reps":20,"weight":0,"restSeconds":45}]', 3
) v ON t.code = v.code;
