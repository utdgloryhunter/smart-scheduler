CREATE TABLE users (
  id BIGSERIAL PRIMARY KEY,
  full_name VARCHAR(120) NOT NULL,
  email VARCHAR(160) NOT NULL UNIQUE,
  password_hash TEXT NOT NULL,
  avatar_color VARCHAR(7) NOT NULL,
  currency_preference VARCHAR(8) NOT NULL,
  timezone VARCHAR(64) NOT NULL,
  created_at TIMESTAMP NOT NULL,
  updated_at TIMESTAMP NOT NULL
);

CREATE TABLE expense_groups (
  id BIGSERIAL PRIMARY KEY,
  name VARCHAR(120) NOT NULL,
  description VARCHAR(320),
  default_currency VARCHAR(8) NOT NULL,
  invite_code VARCHAR(24) NOT NULL UNIQUE,
  created_by_id BIGINT NOT NULL REFERENCES users(id),
  created_at TIMESTAMP NOT NULL,
  updated_at TIMESTAMP NOT NULL
);

CREATE TABLE group_members (
  id BIGSERIAL PRIMARY KEY,
  group_id BIGINT NOT NULL REFERENCES expense_groups(id),
  user_id BIGINT NOT NULL REFERENCES users(id),
  role VARCHAR(24) NOT NULL,
  joined_at TIMESTAMP NOT NULL,
  UNIQUE (group_id, user_id)
);

CREATE TABLE expenses (
  id BIGSERIAL PRIMARY KEY,
  group_id BIGINT NOT NULL REFERENCES expense_groups(id),
  paid_by_user_id BIGINT NOT NULL REFERENCES users(id),
  created_by_id BIGINT NOT NULL REFERENCES users(id),
  title VARCHAR(120) NOT NULL,
  notes VARCHAR(500),
  category VARCHAR(32) NOT NULL,
  split_type VARCHAR(32) NOT NULL,
  total_amount NUMERIC(12,2) NOT NULL,
  expense_date DATE NOT NULL,
  recurring BOOLEAN NOT NULL,
  recurring_frequency VARCHAR(16) NOT NULL,
  created_at TIMESTAMP NOT NULL,
  updated_at TIMESTAMP NOT NULL
);

CREATE TABLE expense_splits (
  id BIGSERIAL PRIMARY KEY,
  expense_id BIGINT NOT NULL REFERENCES expenses(id),
  user_id BIGINT NOT NULL REFERENCES users(id),
  amount_owed NUMERIC(12,2) NOT NULL,
  percentage NUMERIC(6,2)
);

CREATE TABLE settlements (
  id BIGSERIAL PRIMARY KEY,
  group_id BIGINT NOT NULL REFERENCES expense_groups(id),
  from_user_id BIGINT NOT NULL REFERENCES users(id),
  to_user_id BIGINT NOT NULL REFERENCES users(id),
  amount NUMERIC(12,2) NOT NULL,
  note VARCHAR(320),
  settled_at TIMESTAMP NOT NULL
);

CREATE TABLE notifications (
  id BIGSERIAL PRIMARY KEY,
  user_id BIGINT NOT NULL REFERENCES users(id),
  type VARCHAR(24) NOT NULL,
  title VARCHAR(120) NOT NULL,
  body VARCHAR(320) NOT NULL,
  is_read BOOLEAN NOT NULL,
  link VARCHAR(320),
  created_at TIMESTAMP NOT NULL
);

CREATE TABLE activity_events (
  id BIGSERIAL PRIMARY KEY,
  group_id BIGINT REFERENCES expense_groups(id),
  actor_id BIGINT NOT NULL REFERENCES users(id),
  event_type VARCHAR(32) NOT NULL,
  title VARCHAR(120) NOT NULL,
  description VARCHAR(320) NOT NULL,
  created_at TIMESTAMP NOT NULL
);

