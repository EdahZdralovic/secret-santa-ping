ALTER TABLE users
    ADD COLUMN is_email_verified BOOLEAN NOT NULL DEFAULT FALSE;

ALTER TABLE secret_santa_draw
    ADD COLUMN finished_at TIMESTAMPTZ;

ALTER TABLE secret_santa_draw
    ADD CONSTRAINT chk_draw_finished
        CHECK (finished_at IS NULL OR generated_at IS NOT NULL);

ALTER TABLE secret_santa_participant
    ADD COLUMN name VARCHAR(201),
    ADD COLUMN email VARCHAR(150);

UPDATE secret_santa_participant p
SET name = CONCAT(u.first_name, ' ', u.last_name),
    email = LOWER(TRIM(u.email))
    FROM users u
WHERE p.user_id = u.id;

ALTER TABLE secret_santa_participant
    ALTER COLUMN user_id DROP NOT NULL,
ALTER COLUMN name SET NOT NULL,
    ALTER COLUMN email SET NOT NULL;

ALTER TABLE secret_santa_participant
    ADD CONSTRAINT uq_draw_participant_email
        UNIQUE (draw_id, email),

    ADD CONSTRAINT uq_draw_participant_id
        UNIQUE (draw_id, id);

ALTER TABLE secret_santa_pair
    ADD COLUMN giver_participant_id BIGINT,
    ADD COLUMN receiver_participant_id BIGINT;

UPDATE secret_santa_pair pair
SET giver_participant_id = giver.id,
    receiver_participant_id = receiver.id
    FROM secret_santa_participant giver,
     secret_santa_participant receiver
WHERE giver.draw_id = pair.draw_id
  AND receiver.draw_id = pair.draw_id
  AND giver.user_id = pair.giver_employee_id
  AND receiver.user_id = pair.receiver_employee_id;

ALTER TABLE secret_santa_pair
DROP COLUMN giver_employee_id,
    DROP COLUMN receiver_employee_id;

ALTER TABLE secret_santa_pair
    ALTER COLUMN giver_participant_id SET NOT NULL,
ALTER COLUMN receiver_participant_id SET NOT NULL;

ALTER TABLE secret_santa_pair
    ADD CONSTRAINT fk_pair_giver_participant
        FOREIGN KEY (draw_id, giver_participant_id)
            REFERENCES secret_santa_participant(draw_id, id),

    ADD CONSTRAINT fk_pair_receiver_participant
        FOREIGN KEY (draw_id, receiver_participant_id)
        REFERENCES secret_santa_participant(draw_id, id),

    ADD CONSTRAINT uq_draw_giver
        UNIQUE (draw_id, giver_participant_id),

    ADD CONSTRAINT uq_draw_receiver
        UNIQUE (draw_id, receiver_participant_id),

    ADD CONSTRAINT chk_no_self_pairing
        CHECK (giver_participant_id <> receiver_participant_id);

UPDATE secret_santa_participant
SET user_id = NULL;

ALTER TABLE secret_santa_draw
ALTER COLUMN budget TYPE REAL;
