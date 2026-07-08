CREATE TABLE sites (
    id           TEXT PRIMARY KEY,      -- short random token, e.g. "a3f9k2"
    domain       TEXT NOT NULL,         -- for your own reference / display
    display_name TEXT NOT NULL,         -- "Recipe App", shown in the dashboard
    created_at   INTEGER NOT NULL       -- unix epoch seconds
);