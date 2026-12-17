
-- ========== デモ用ログイン情報 ==========

-- 管理者
INSERT INTO admins (
    username,
    password_hash
) VALUES (
    'admin',
    '$2a$10$Hu.b85I3nOoiXQxY3BR9rujJTtOVcZUUPVv04CfJtP3fmJHAIloty'
);

-- 有効会員
INSERT INTO users (
    name,
    email,
    password_hash,
    phone_number,
    postal_code,
    address,
    voting_tickets,
    status,
    withdrawn_at
) VALUES (
    'テスト会員',
    'test@example.com',
    '$2a$10$D955Db6OjYS7PKlmzpp7VuJmFnHGkFhJaHZ.JvSihlsIGdWtVynqO',
    '09012345678',
    '8120011',
    '福岡県福岡市博多区博多駅前1-1-1',
    0,
    '有効',
    NULL
);
