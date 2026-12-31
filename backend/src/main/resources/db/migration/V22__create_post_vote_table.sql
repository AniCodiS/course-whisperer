-- Voters were a comma-separated string of at most 255 characters. Now each vote is a row.
CREATE TABLE post_vote
(
    id       BIGINT PRIMARY KEY GENERATED ALWAYS AS IDENTITY,
    post_id  BIGINT       NOT NULL REFERENCES post (id) ON DELETE CASCADE,
    username VARCHAR(255) NOT NULL,
    vote     VARCHAR(20)  NOT NULL,
    CONSTRAINT uq_post_vote UNIQUE (post_id, username)
);

INSERT INTO post_vote (post_id, username, vote)
SELECT id, voter, 'UPVOTE'
FROM post, unnest(string_to_array(up_voters, ',')) AS voter
WHERE voter <> ''
ON CONFLICT DO NOTHING;

INSERT INTO post_vote (post_id, username, vote)
SELECT id, voter, 'DOWNVOTE'
FROM post, unnest(string_to_array(down_voters, ',')) AS voter
WHERE voter <> ''
ON CONFLICT DO NOTHING;

-- The old counters could be wrong, so count again
UPDATE post
SET up_vote   = (SELECT count(*) FROM post_vote v WHERE v.post_id = post.id AND v.vote = 'UPVOTE'),
    down_vote = (SELECT count(*) FROM post_vote v WHERE v.post_id = post.id AND v.vote = 'DOWNVOTE');

ALTER TABLE post
    DROP COLUMN up_voters,
    DROP COLUMN down_voters;

CREATE INDEX idx_comment_post_id ON comment (post_id);

-- Users without a row were missing from the leaderboard and their votes were lost
INSERT INTO user_scores (username, score)
SELECT username, 0
FROM "user" u
WHERE NOT EXISTS (SELECT 1 FROM user_scores s WHERE s.username = u.username);
