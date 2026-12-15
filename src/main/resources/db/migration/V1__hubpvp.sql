-- Two tables, because the two things they hold have nothing in common.
--
-- {prefix}stats is a record. It grows for as long as a player plays, and it is read by a leaderboard that
-- has to include players who are offline.
--
-- {prefix}inventory is a rescue. A row exists only while a player is holding the kit, and every normal
-- exit deletes it. A row that survives a restart means the server died mid-fight, and it is the only way
-- that player's own items come back.
CREATE TABLE IF NOT EXISTS {prefix}stats (
    player_id   VARCHAR(36) NOT NULL,
    kills       INTEGER     NOT NULL,
    deaths      INTEGER     NOT NULL,
    streak      INTEGER     NOT NULL,
    best_streak INTEGER     NOT NULL,
    PRIMARY KEY (player_id)
);

-- The leaderboard orders by kills and reads the first few rows. Without this it reads every row of the
-- table and sorts them, on a table that only ever grows.
CREATE INDEX {prefix}stats_kills ON {prefix}stats (kills DESC);

CREATE TABLE IF NOT EXISTS {prefix}inventory (
    player_id VARCHAR(36) NOT NULL,
    items     TEXT        NOT NULL,
    held_slot INTEGER     NOT NULL,
    stored_at BIGINT      NOT NULL,
    PRIMARY KEY (player_id)
);
