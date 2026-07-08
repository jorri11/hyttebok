CREATE TABLE events (
    id           INTEGER PRIMARY KEY,
    site_id      TEXT NOT NULL REFERENCES sites(id),
    path         TEXT NOT NULL,         -- e.g. "/recipes/pasta"
    referrer     TEXT,                  -- nullable; direct visits have none
    visitor_hash TEXT NOT NULL,         -- hash(ip + ua + site + salt + date)
    ts           INTEGER NOT NULL       -- unix epoch seconds
);

CREATE INDEX idx_site_ts ON events(site_id, ts);