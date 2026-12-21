-- 会員・管理者（テスト用データ）
-- パスワード：会員1〜7は password1 ／ 会員8 test@example.com と管理者 admin は屋成さんのデモ用のまま ／ 管理者 tanaka は admin1234

-- 会員
-- 1：hanako@example.com … 普通の会員（投票券あり・発送済みの注文あり・カートに商品あり）
-- 2：taro@example.com … 普通の会員（発送準備中・キャンセルの注文あり）
-- 3：ichiro@example.com … 投票券0枚（投票できないことの確認）
-- 4：reset@example.com … パスワード再設定のテスト用
-- 5：withdraw@example.com … 退会のテスト用（発送前の注文なし）
-- 6：pending@example.com … 発送前の注文あり（退会できないことの確認）
-- 7：withdrawn@example.com … 退会済み（ログインできない・同じメールで再登録できない・投票はランキングに残る）
-- 8：test@example.com … 屋成さんのデモ用会員（パスワードは屋成さんが決めたもの）
INSERT INTO users (user_id, name, email, phone_number, postal_code, address, voting_tickets, password_hash, status, created_at, withdrawn_at) VALUES
(1, '山田 花子', 'hanako@example.com', '09012345678', '1000001', '東京都千代田区千代田1-1', 5, '$2a$10$aNSMinI6mtAAxE6FpGT3LOLjbCMXDVIxAPuFfulRPwa6xUlBG3Gsa', '有効', '2026-11-02 10:00:00', NULL),
(2, '佐藤 太郎', 'taro@example.com', '08023456789', '5300001', '大阪府大阪市北区梅田1-1-1', 3, '$2a$10$aNSMinI6mtAAxE6FpGT3LOLjbCMXDVIxAPuFfulRPwa6xUlBG3Gsa', '有効', '2026-11-03 10:00:00', NULL),
(3, '鈴木 一郎', 'ichiro@example.com', NULL, '8100001', '福岡県福岡市中央区天神1-1-1', 0, '$2a$10$aNSMinI6mtAAxE6FpGT3LOLjbCMXDVIxAPuFfulRPwa6xUlBG3Gsa', '有効', '2026-11-04 10:00:00', NULL),
(4, '高橋 美咲', 'reset@example.com', '07034567890', '0600001', '北海道札幌市中央区北1条西1-1', 0, '$2a$10$aNSMinI6mtAAxE6FpGT3LOLjbCMXDVIxAPuFfulRPwa6xUlBG3Gsa', '有効', '2026-11-05 10:00:00', NULL),
(5, '田中 健', 'withdraw@example.com', '09045678901', '4600001', '愛知県名古屋市中区三の丸1-1-1', 2, '$2a$10$aNSMinI6mtAAxE6FpGT3LOLjbCMXDVIxAPuFfulRPwa6xUlBG3Gsa', '有効', '2026-11-06 10:00:00', NULL),
(6, '伊藤 さくら', 'pending@example.com', '09056789012', '9800001', '宮城県仙台市青葉区中央1-1-1', 0, '$2a$10$aNSMinI6mtAAxE6FpGT3LOLjbCMXDVIxAPuFfulRPwa6xUlBG3Gsa', '有効', '2026-11-07 10:00:00', NULL),
(7, '渡辺 退会', 'withdrawn@example.com', '09067890123', '7300001', '広島県広島市中区基町1-1', 0, '$2a$10$aNSMinI6mtAAxE6FpGT3LOLjbCMXDVIxAPuFfulRPwa6xUlBG3Gsa', '退会済み', '2026-11-08 10:00:00', '2026-12-10 15:00:00'),
(8, 'テスト会員', 'test@example.com', '09012345678', '8120011', '福岡県福岡市博多区博多駅前1-1-1', 0, '$2a$10$D955Db6OjYS7PKlmzpp7VuJmFnHGkFhJaHZ.JvSihlsIGdWtVynqO', '有効', '2026-11-09 10:00:00', NULL);

-- 管理者（2人：「最後の管理者は削除できない」「ログイン中の自分は削除できない」の確認用）
INSERT INTO admins (admin_id, username, password_hash) VALUES
(1, 'admin', '$2a$10$Hu.b85I3nOoiXQxY3BR9rujJTtOVcZUUPVv04CfJtP3fmJHAIloty'),
(2, 'tanaka', '$2a$10$eU162m/TF48Utet4cKp7f.wb6hG5aes8QK82D5cr6WRo..yuHeb6S');
