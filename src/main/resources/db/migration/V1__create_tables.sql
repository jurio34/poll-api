CREATE TABLE polls (
                 poll_id uuid PRIMARY KEY DEFAULT gen_random_uuid(),
                 question VARCHAR(100) NOT NULL,
                 created_at   TIMESTAMP     NOT NULL DEFAULT now(),
                 closes_at  TIMESTAMP NOT NULL
             );
CREATE TABLE options(
    options_id uuid PRIMARY KEY DEFAULT gen_random_uuid(),
    poll_id uuid NOT NULL,
    label VARCHAR(50) NOT NULL,
    CONSTRAINT fk_poll_option
        FOREIGN KEY (poll_id)
        REFERENCES polls(poll_id)
    );
CREATE TABLE votes(
    vote_id uuid PRIMARY KEY DEFAULT gen_random_uuid(),
    poll_id uuid NOT NULL,
    options_id uuid NOT NULL,
    email VARCHAR(254) NOT NULL,
    CONSTRAINT fk_vote_options
        FOREIGN KEY (options_id)
        REFERENCES options (options_id),
    CONSTRAINT fk_vote_poll
        FOREIGN KEY (poll_id)
        REFERENCES polls(poll_id),
    CONSTRAINT uq_vote_poll_email UNIQUE (poll_id, email)
);