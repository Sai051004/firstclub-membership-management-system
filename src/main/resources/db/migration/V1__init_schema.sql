CREATE EXTENSION IF NOT EXISTS pgcrypto;

CREATE TABLE permissions (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    version BIGINT NOT NULL DEFAULT 0,
    name VARCHAR(100) NOT NULL,
    description VARCHAR(255),
    CONSTRAINT uk_permissions_name UNIQUE (name)
);

CREATE TABLE roles (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    version BIGINT NOT NULL DEFAULT 0,
    name VARCHAR(50) NOT NULL,
    description VARCHAR(255),
    CONSTRAINT uk_roles_name UNIQUE (name)
);

CREATE TABLE role_permissions (
    role_id UUID NOT NULL REFERENCES roles(id) ON DELETE CASCADE,
    permission_id UUID NOT NULL REFERENCES permissions(id) ON DELETE CASCADE,
    PRIMARY KEY (role_id, permission_id)
);

CREATE TABLE users (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    version BIGINT NOT NULL DEFAULT 0,
    email VARCHAR(255) NOT NULL,
    password_hash VARCHAR(255) NOT NULL,
    full_name VARCHAR(160) NOT NULL,
    status VARCHAR(30) NOT NULL,
    created_at TIMESTAMPTZ NOT NULL DEFAULT now(),
    updated_at TIMESTAMPTZ NOT NULL DEFAULT now(),
    CONSTRAINT uk_users_email UNIQUE (email)
);

CREATE TABLE user_roles (
    user_id UUID NOT NULL REFERENCES users(id) ON DELETE CASCADE,
    role_id UUID NOT NULL REFERENCES roles(id) ON DELETE CASCADE,
    PRIMARY KEY (user_id, role_id)
);

CREATE TABLE membership_plans (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    version BIGINT NOT NULL DEFAULT 0,
    name VARCHAR(100) NOT NULL,
    duration VARCHAR(30) NOT NULL,
    price_amount NUMERIC(19, 2) NOT NULL,
    price_currency VARCHAR(3) NOT NULL,
    description VARCHAR(500),
    status VARCHAR(30) NOT NULL,
    created_at TIMESTAMPTZ NOT NULL DEFAULT now(),
    updated_at TIMESTAMPTZ NOT NULL DEFAULT now(),
    CONSTRAINT uk_membership_plans_name UNIQUE (name),
    CONSTRAINT ck_membership_plans_price_non_negative CHECK (price_amount >= 0)
);

CREATE TABLE membership_tiers (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    version BIGINT NOT NULL DEFAULT 0,
    name VARCHAR(80) NOT NULL,
    level INT NOT NULL,
    description VARCHAR(500),
    status VARCHAR(30) NOT NULL,
    created_at TIMESTAMPTZ NOT NULL DEFAULT now(),
    updated_at TIMESTAMPTZ NOT NULL DEFAULT now(),
    CONSTRAINT uk_membership_tiers_name UNIQUE (name),
    CONSTRAINT uk_membership_tiers_level UNIQUE (level)
);

CREATE TABLE benefits (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    version BIGINT NOT NULL DEFAULT 0,
    type VARCHAR(80) NOT NULL,
    benefit_value VARCHAR(255),
    configuration_json TEXT,
    status VARCHAR(30) NOT NULL,
    created_at TIMESTAMPTZ NOT NULL DEFAULT now(),
    updated_at TIMESTAMPTZ NOT NULL DEFAULT now()
);

CREATE TABLE tier_benefits (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    version BIGINT NOT NULL DEFAULT 0,
    tier_id UUID NOT NULL REFERENCES membership_tiers(id) ON DELETE CASCADE,
    benefit_id UUID NOT NULL REFERENCES benefits(id) ON DELETE CASCADE,
    created_at TIMESTAMPTZ NOT NULL DEFAULT now(),
    CONSTRAINT uk_tier_benefits_tier_benefit UNIQUE (tier_id, benefit_id)
);

CREATE TABLE tier_rules (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    version BIGINT NOT NULL DEFAULT 0,
    tier_id UUID NOT NULL REFERENCES membership_tiers(id) ON DELETE CASCADE,
    criterion VARCHAR(80) NOT NULL,
    operator VARCHAR(30) NOT NULL,
    rule_value VARCHAR(255) NOT NULL,
    status VARCHAR(30) NOT NULL,
    priority INT NOT NULL DEFAULT 0,
    created_at TIMESTAMPTZ NOT NULL DEFAULT now(),
    updated_at TIMESTAMPTZ NOT NULL DEFAULT now()
);

CREATE TABLE subscriptions (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    version BIGINT NOT NULL DEFAULT 0,
    user_id UUID NOT NULL REFERENCES users(id),
    plan_id UUID NOT NULL REFERENCES membership_plans(id),
    tier_id UUID NOT NULL REFERENCES membership_tiers(id),
    start_date TIMESTAMPTZ NOT NULL,
    end_date TIMESTAMPTZ NOT NULL,
    status VARCHAR(30) NOT NULL,
    idempotency_key VARCHAR(120),
    created_at TIMESTAMPTZ NOT NULL DEFAULT now(),
    updated_at TIMESTAMPTZ NOT NULL DEFAULT now(),
    CONSTRAINT ck_subscriptions_period CHECK (end_date > start_date),
    CONSTRAINT uk_subscriptions_idempotency UNIQUE (idempotency_key)
);

CREATE TABLE membership_history (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    version BIGINT NOT NULL DEFAULT 0,
    subscription_id UUID NOT NULL REFERENCES subscriptions(id) ON DELETE CASCADE,
    user_id UUID NOT NULL REFERENCES users(id),
    action VARCHAR(50) NOT NULL,
    old_tier_id UUID REFERENCES membership_tiers(id),
    new_tier_id UUID REFERENCES membership_tiers(id),
    action_at TIMESTAMPTZ NOT NULL DEFAULT now(),
    metadata_json TEXT
);

CREATE TABLE user_metrics (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    version BIGINT NOT NULL DEFAULT 0,
    user_id UUID NOT NULL REFERENCES users(id) ON DELETE CASCADE,
    total_orders INT NOT NULL DEFAULT 0,
    monthly_spend_amount NUMERIC(19, 2) NOT NULL DEFAULT 0,
    monthly_spend_currency VARCHAR(3) NOT NULL DEFAULT 'INR',
    cohort VARCHAR(100),
    region VARCHAR(100),
    loyalty_points INT NOT NULL DEFAULT 0,
    purchase_categories VARCHAR(1000),
    membership_age_days INT NOT NULL DEFAULT 0,
    updated_at TIMESTAMPTZ NOT NULL DEFAULT now(),
    CONSTRAINT uk_user_metrics_user UNIQUE (user_id),
    CONSTRAINT ck_user_metrics_orders_non_negative CHECK (total_orders >= 0),
    CONSTRAINT ck_user_metrics_spend_non_negative CHECK (monthly_spend_amount >= 0)
);

CREATE TABLE idempotency_records (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    version BIGINT NOT NULL DEFAULT 0,
    request_key VARCHAR(120) NOT NULL,
    user_id UUID NOT NULL,
    operation VARCHAR(80) NOT NULL,
    resource_id UUID NOT NULL,
    created_at TIMESTAMPTZ NOT NULL DEFAULT now(),
    CONSTRAINT uk_idempotency_user_operation_key UNIQUE (user_id, operation, request_key)
);

CREATE INDEX idx_plans_status ON membership_plans(status);
CREATE INDEX idx_tiers_status_level ON membership_tiers(status, level DESC);
CREATE INDEX idx_benefits_type_status ON benefits(type, status);
CREATE INDEX idx_tier_rules_tier_status ON tier_rules(tier_id, status);
CREATE INDEX idx_subscriptions_user_status ON subscriptions(user_id, status);
CREATE INDEX idx_history_user_action_at ON membership_history(user_id, action_at DESC);
CREATE INDEX idx_user_metrics_user ON user_metrics(user_id);

INSERT INTO roles (name, description) VALUES
('USER', 'Customer role'),
('ADMIN', 'Administrative role');

INSERT INTO permissions (name, description) VALUES
('PLAN_READ', 'Read membership plans'),
('PLAN_WRITE', 'Manage membership plans'),
('TIER_READ', 'Read membership tiers'),
('TIER_WRITE', 'Manage membership tiers'),
('BENEFIT_WRITE', 'Manage benefits'),
('MEMBERSHIP_WRITE', 'Manage own membership'),
('METRICS_WRITE', 'Update user metrics'),
('TIER_EVALUATE', 'Evaluate tier eligibility');

INSERT INTO role_permissions (role_id, permission_id)
SELECT r.id, p.id
FROM roles r
JOIN permissions p ON p.name IN ('PLAN_READ', 'TIER_READ', 'MEMBERSHIP_WRITE')
WHERE r.name = 'USER';

INSERT INTO role_permissions (role_id, permission_id)
SELECT r.id, p.id
FROM roles r
CROSS JOIN permissions p
WHERE r.name = 'ADMIN';

INSERT INTO membership_plans (name, duration, price_amount, price_currency, description, status) VALUES
('Monthly Plan', 'MONTHLY', 299.00, 'INR', 'Monthly FirstClub membership access.', 'ACTIVE'),
('Quarterly Plan', 'QUARTERLY', 799.00, 'INR', 'Quarterly FirstClub membership access.', 'ACTIVE'),
('Yearly Plan', 'YEARLY', 2499.00, 'INR', 'Annual FirstClub membership access.', 'ACTIVE');

INSERT INTO membership_tiers (name, level, description, status) VALUES
('Silver', 1, 'Entry tier for every FirstClub member.', 'ACTIVE'),
('Gold', 2, 'Growth tier for frequent shoppers.', 'ACTIVE'),
('Platinum', 3, 'Premium tier for highest-value shoppers.', 'ACTIVE');

INSERT INTO benefits (type, benefit_value, configuration_json, status) VALUES
('FREE_DELIVERY', 'true', '{"maxOrdersPerMonth": 20}', 'ACTIVE'),
('EXTRA_DISCOUNT_PERCENT', '5', '{"maxDiscountAmount": 500}', 'ACTIVE'),
('PRIORITY_SUPPORT', 'true', '{"slaHours": 4}', 'ACTIVE'),
('EARLY_ACCESS_SALE', 'true', '{"hoursBeforePublic": 24}', 'ACTIVE'),
('EXCLUSIVE_DEALS', 'true', '{"dealGroup": "platinum"}', 'ACTIVE');

INSERT INTO tier_benefits (tier_id, benefit_id)
SELECT t.id, b.id FROM membership_tiers t, benefits b
WHERE (t.name = 'Silver' AND b.type = 'FREE_DELIVERY')
   OR (t.name = 'Gold' AND b.type IN ('FREE_DELIVERY', 'EXTRA_DISCOUNT_PERCENT', 'PRIORITY_SUPPORT'))
   OR (t.name = 'Platinum' AND b.type IN ('FREE_DELIVERY', 'EXTRA_DISCOUNT_PERCENT', 'PRIORITY_SUPPORT', 'EARLY_ACCESS_SALE', 'EXCLUSIVE_DEALS'));

INSERT INTO tier_rules (tier_id, criterion, operator, rule_value, status, priority)
SELECT id, 'TOTAL_ORDERS', 'GTE', '0', 'ACTIVE', 1 FROM membership_tiers WHERE name = 'Silver';

INSERT INTO tier_rules (tier_id, criterion, operator, rule_value, status, priority)
SELECT id, 'TOTAL_ORDERS', 'GTE', '10', 'ACTIVE', 1 FROM membership_tiers WHERE name = 'Gold';
INSERT INTO tier_rules (tier_id, criterion, operator, rule_value, status, priority)
SELECT id, 'MONTHLY_SPEND', 'GTE', '5000', 'ACTIVE', 2 FROM membership_tiers WHERE name = 'Gold';

INSERT INTO tier_rules (tier_id, criterion, operator, rule_value, status, priority)
SELECT id, 'TOTAL_ORDERS', 'GTE', '25', 'ACTIVE', 1 FROM membership_tiers WHERE name = 'Platinum';
INSERT INTO tier_rules (tier_id, criterion, operator, rule_value, status, priority)
SELECT id, 'MONTHLY_SPEND', 'GTE', '15000', 'ACTIVE', 2 FROM membership_tiers WHERE name = 'Platinum';
