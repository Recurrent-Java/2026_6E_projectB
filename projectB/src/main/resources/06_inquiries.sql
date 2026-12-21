-- お問い合わせ・対応メモ
-- ========== お問い合わせ動作確認用データ ==========

START TRANSACTION;

-- テスト会員ID取得
SET @user_id = (
    SELECT user_id FROM users
    WHERE email = 'test@example.com'
);

-- 管理者ID取得
SET @admin_id = (
    SELECT admin_id FROM admins
    WHERE username = 'admin'
);

-- ========== 注文・注文明細 ==========

-- 注文1：注文受付
INSERT INTO orders (
    user_id, ordered_at, shipping_status,
    total_amount, shipping_name,
    shipping_postal_code, shipping_address,
    shipping_phone_number, payment_method
) VALUES (
    @user_id, NOW(), '注文受付',
    2990, 'テスト会員',
    '8120011', '福岡県福岡市博多区博多駅前1-1-1',
    '09012345678', 'クレジットカード'
);

SET @order1 = LAST_INSERT_ID();

INSERT INTO order_details (
    order_id, product_id, quantity,
    unit_price, product_name
) VALUES (
    @order1, 1, 1,
    2990, '北海道ミルクバターサンド'
);

-- 注文2：発送準備中
INSERT INTO orders (
    user_id, ordered_at, shipping_status,
    total_amount, shipping_name,
    shipping_postal_code, shipping_address,
    shipping_phone_number, payment_method
) VALUES (
    @user_id, NOW() - INTERVAL 3 DAY, '発送準備中',
    4000, 'テスト会員',
    '8120011', '福岡県福岡市博多区博多駅前1-1-1',
    '09012345678', '代金引換'
);

SET @order2 = LAST_INSERT_ID();

INSERT INTO order_details (
    order_id, product_id, quantity,
    unit_price, product_name
) VALUES (
    @order2, 26, 1,
    4000, '宇治抹茶の生チーズケーキ'
);

-- 注文3：発送済み
INSERT INTO orders (
    user_id, ordered_at, shipped_at,
    shipping_status, total_amount,
    shipping_name, shipping_postal_code,
    shipping_address, shipping_phone_number,
    payment_method
) VALUES (
    @user_id, NOW() - INTERVAL 7 DAY,
    NOW() - INTERVAL 4 DAY,
    '発送済み', 5560,
    'テスト会員', '8120011',
    '福岡県福岡市博多区博多駅前1-1-1',
    '09012345678', 'コンビニ後払い'
);

SET @order3 = LAST_INSERT_ID();

INSERT INTO order_details (
    order_id, product_id, quantity,
    unit_price, product_name
) VALUES (
    @order3, 40, 2,
    2780, 'あまおう苺のバターサンド'
);

-- ========== お問い合わせ ==========

-- お問い合わせ1：商品について・未対応
INSERT INTO inquiries (
    user_id, inquired_at, content, status,
    updated_at, admin_id, name, email,
    tel, type, order_id
) VALUES (
    @user_id, NOW(),
    '北海道ミルクバターサンドの賞味期限について教えてください。',
    '未対応', NOW(), NULL,
    'テスト会員', 'test@example.com',
    '09012345678', '商品について', NULL
);

SET @inquiry1 = LAST_INSERT_ID();

-- お問い合わせ2：注文・配送について・対応中
INSERT INTO inquiries (
    user_id, inquired_at, content, status,
    updated_at, admin_id, name, email,
    tel, type, order_id
) VALUES (
    @user_id, NOW() - INTERVAL 1 DAY,
    '注文した宇治抹茶の生チーズケーキはいつ頃発送されますか。',
    '対応中', NOW(), @admin_id,
    'テスト会員', 'test@example.com',
    '09012345678', 'ご注文・配送について', @order2
);

SET @inquiry2 = LAST_INSERT_ID();

-- お問い合わせ3：会員登録・ログインについて・対応済み
INSERT INTO inquiries (
    user_id, inquired_at, content, status,
    updated_at, admin_id, name, email,
    tel, type, order_id
) VALUES (
    @user_id, NOW() - INTERVAL 3 DAY,
    '登録しているメールアドレスの変更方法を教えてください。',
    '対応済み', NOW() - INTERVAL 1 DAY, @admin_id,
    'テスト会員', 'test@example.com',
    NULL, '会員登録・ログインについて', NULL
);

SET @inquiry3 = LAST_INSERT_ID();

-- お問い合わせ4：投票・ランキングについて・未対応
INSERT INTO inquiries (
    user_id, inquired_at, content, status,
    updated_at, admin_id, name, email,
    tel, type, order_id
) VALUES (
    @user_id, NOW() - INTERVAL 2 DAY,
    '投票券の獲得方法と有効期限について教えてください。',
    '未対応', NOW() - INTERVAL 2 DAY, NULL,
    'テスト会員', 'test@example.com',
    '09012345678', '投票・ランキングについて', NULL
);

SET @inquiry4 = LAST_INSERT_ID();

-- お問い合わせ5：その他・対応済み
INSERT INTO inquiries (
    user_id, inquired_at, content, status,
    updated_at, admin_id, name, email,
    tel, type, order_id
) VALUES (
    @user_id, NOW() - INTERVAL 5 DAY,
    '贈り物として利用したいのですが、ギフト包装は可能でしょうか。',
    '対応済み', NOW() - INTERVAL 3 DAY, @admin_id,
    'テスト会員', 'test@example.com',
    NULL, 'その他', NULL
);

SET @inquiry5 = LAST_INSERT_ID();

-- ========== お問い合わせ対応メモ ==========

INSERT INTO inquiry_memos (
    inquiry_id, admin_id, admin_username,
    content, created_at, is_system
) VALUES

-- お問い合わせ2
(
    @inquiry2, @admin_id, 'admin',
    'ステータスを未対応から対応中に変更しました。',
    NOW() - INTERVAL 2 HOUR, TRUE
),
(
    @inquiry2, @admin_id, 'admin',
    '発送予定日について担当部署へ確認中。',
    NOW() - INTERVAL 1 HOUR, FALSE
),

-- お問い合わせ3
(
    @inquiry3, @admin_id, 'admin',
    'ステータスを未対応から対応中に変更しました。',
    NOW() - INTERVAL 2 DAY, TRUE
),
(
    @inquiry3, @admin_id, 'admin',
    'メールアドレスの変更手順をご案内しました。',
    NOW() - INTERVAL 1 DAY - INTERVAL 1 HOUR, FALSE
),
(
    @inquiry3, @admin_id, 'admin',
    'ステータスを対応中から対応済みに変更しました。',
    NOW() - INTERVAL 1 DAY, TRUE
),

-- お問い合わせ5
(
    @inquiry5, @admin_id, 'admin',
    'ギフト包装の対応可否についてご案内しました。',
    NOW() - INTERVAL 3 DAY, FALSE
);

COMMIT;