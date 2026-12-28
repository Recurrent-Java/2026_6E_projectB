SET FOREIGN_KEY_CHECKS = 0;
DROP TABLE IF EXISTS inquiry_memos, inquiries, password_reset_tokens, votes, order_details, orders, carts,
  product_allergens, products, admins, users, allergens, categories, prefectures, regions;
SET FOREIGN_KEY_CHECKS = 1;

-- ========== マスタ ==========

-- 地方
CREATE TABLE regions (
  region_id  INT          NOT NULL AUTO_INCREMENT,
  name       VARCHAR(50)  NOT NULL,
  PRIMARY KEY (region_id)
);

-- 都道府県
CREATE TABLE prefectures (
  prefecture_id  INT          NOT NULL,
  region_id      INT          NOT NULL,
  name           VARCHAR(20)  NOT NULL,
  PRIMARY KEY (prefecture_id),
  FOREIGN KEY (region_id) REFERENCES regions (region_id) ON DELETE RESTRICT
);

-- カテゴリ
CREATE TABLE categories (
  category_id  INT           NOT NULL AUTO_INCREMENT,
  name         VARCHAR(100)  NOT NULL,
  PRIMARY KEY (category_id)
);

-- アレルギー品目
CREATE TABLE allergens (
  allergen_id    INT          NOT NULL AUTO_INCREMENT,
  name           VARCHAR(50)  NOT NULL,
  code           VARCHAR(50)  NOT NULL,
  allergen_type  INT          NOT NULL,
  PRIMARY KEY (allergen_id),
  UNIQUE (code),
  CHECK (allergen_type IN (1, 2))
);

-- ========== 会員・管理者 ==========

-- 会員
CREATE TABLE users (
  user_id         INT           NOT NULL AUTO_INCREMENT,
  name            VARCHAR(100)  NOT NULL,
  email           VARCHAR(255)  NOT NULL,
  phone_number    VARCHAR(20)   NULL,
  postal_code     VARCHAR(10)   NOT NULL,
  address         VARCHAR(255)  NOT NULL,
  voting_tickets  INT           NOT NULL DEFAULT 0,
  password_hash   VARCHAR(255)  NOT NULL,
  status          VARCHAR(20)   NOT NULL DEFAULT '有効',
  created_at      DATETIME      NOT NULL DEFAULT CURRENT_TIMESTAMP,
  updated_at      DATETIME      NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  withdrawn_at    DATETIME      NULL,
  PRIMARY KEY (user_id),
  UNIQUE (email),
  CHECK (voting_tickets >= 0),
  CHECK (status IN ('有効', '退会済み'))
);

-- 管理者
CREATE TABLE admins (
  admin_id       INT           NOT NULL AUTO_INCREMENT,
  username       VARCHAR(20)   NOT NULL,
  password_hash  VARCHAR(255)  NOT NULL,
  created_at     DATETIME      NOT NULL DEFAULT CURRENT_TIMESTAMP,
  updated_at     DATETIME      NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (admin_id),
  UNIQUE (username)
);

-- パスワード再設定
CREATE TABLE password_reset_tokens (
  token_id    INT           NOT NULL AUTO_INCREMENT,
  user_id     INT           NOT NULL,
  token_hash  VARCHAR(255)  NOT NULL,
  expires_at  DATETIME      NOT NULL,
  used_at     DATETIME      NULL,
  created_at  DATETIME      NOT NULL DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (token_id),
  UNIQUE (token_hash),
  FOREIGN KEY (user_id) REFERENCES users (user_id) ON DELETE CASCADE
);

-- ========== 商品 ==========

-- 商品
CREATE TABLE products (
  product_id         INT           NOT NULL AUTO_INCREMENT,
  category_id        INT           NOT NULL,
  prefecture_id      INT           NOT NULL,
  name               VARCHAR(200)  NOT NULL,
  image_url          VARCHAR(500)  NULL,
  price              INT           NOT NULL,
  description        TEXT          NULL,
  ingredients        TEXT          NOT NULL,
  sales_status       VARCHAR(20)   NOT NULL DEFAULT '販売中',
  created_at         DATETIME      NOT NULL DEFAULT CURRENT_TIMESTAMP,
  updated_at         DATETIME      NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  allergy_status     VARCHAR(20)   NOT NULL DEFAULT '未確認',
  is_recommended     BOOLEAN       NOT NULL DEFAULT FALSE,
  content            VARCHAR(50)   NULL,
  storage            VARCHAR(255)  NULL,
  shelf_life         VARCHAR(50)   NULL,
  delivery_estimate  VARCHAR(50)   NOT NULL,
  shipping_method    VARCHAR(50)   NOT NULL,
  sommelier_comment  TEXT          NULL,
  facility_notice    TEXT          NULL,
  PRIMARY KEY (product_id),
  FOREIGN KEY (category_id) REFERENCES categories (category_id) ON DELETE RESTRICT,
  FOREIGN KEY (prefecture_id) REFERENCES prefectures (prefecture_id) ON DELETE RESTRICT,
  CHECK (price > 0),
  CHECK (sales_status IN ('販売中', '販売停止', '削除済み')),
  CHECK (allergy_status IN ('未確認', '確認済み'))
);

-- 商品・アレルギー中間
CREATE TABLE product_allergens (
  product_id   INT  NOT NULL,
  allergen_id  INT  NOT NULL,
  PRIMARY KEY (product_id, allergen_id),
  FOREIGN KEY (product_id) REFERENCES products (product_id) ON DELETE CASCADE,
  FOREIGN KEY (allergen_id) REFERENCES allergens (allergen_id) ON DELETE CASCADE
);

-- ========== カート・注文 ==========

-- カート
CREATE TABLE carts (
  cart_id     INT  NOT NULL AUTO_INCREMENT,
  user_id     INT  NOT NULL,
  product_id  INT  NOT NULL,
  quantity    INT  NOT NULL,
  PRIMARY KEY (cart_id),
  UNIQUE (user_id, product_id),
  FOREIGN KEY (user_id) REFERENCES users (user_id) ON DELETE CASCADE,
  FOREIGN KEY (product_id) REFERENCES products (product_id) ON DELETE CASCADE,
  CHECK (quantity BETWEEN 1 AND 50)
);

-- 注文
CREATE TABLE orders (
  order_id               INT           NOT NULL AUTO_INCREMENT,
  user_id                INT           NOT NULL,
  ordered_at             DATETIME      NOT NULL DEFAULT CURRENT_TIMESTAMP,
  shipped_at             DATETIME      NULL,
  shipping_status        VARCHAR(20)   NOT NULL DEFAULT '注文受付',
  total_amount           INT           NOT NULL,
  shipping_name          VARCHAR(100)  NOT NULL,
  shipping_postal_code   VARCHAR(10)   NOT NULL,
  shipping_address       VARCHAR(255)  NOT NULL,
  shipping_phone_number  VARCHAR(20)   NOT NULL,
  cancelled_at           DATETIME      NULL,
  payment_method         VARCHAR(20)   NOT NULL,
  PRIMARY KEY (order_id),
  FOREIGN KEY (user_id) REFERENCES users (user_id) ON DELETE RESTRICT,
  CHECK (shipping_status IN ('注文受付', '発送準備中', '発送済み', 'キャンセル')),
  CHECK (total_amount > 0),
  CHECK (payment_method IN ('クレジットカード', '代金引換', 'コンビニ後払い'))
);

-- 注文明細
CREATE TABLE order_details (
  order_detail_id  INT           NOT NULL AUTO_INCREMENT,
  order_id         INT           NOT NULL,
  product_id       INT           NOT NULL,
  quantity         INT           NOT NULL,
  unit_price       INT           NOT NULL,
  product_name     VARCHAR(200)  NOT NULL,
  PRIMARY KEY (order_detail_id),
  FOREIGN KEY (order_id) REFERENCES orders (order_id) ON DELETE CASCADE,
  FOREIGN KEY (product_id) REFERENCES products (product_id) ON DELETE RESTRICT,
  CHECK (quantity > 0),
  CHECK (unit_price > 0)
);

-- ========== 投票 ==========

-- 投票履歴
CREATE TABLE votes (
  vote_id     INT       NOT NULL AUTO_INCREMENT,
  user_id     INT       NOT NULL,
  product_id  INT       NOT NULL,
  voted_at    DATETIME  NOT NULL DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (vote_id),
  FOREIGN KEY (user_id) REFERENCES users (user_id) ON DELETE RESTRICT,
  FOREIGN KEY (product_id) REFERENCES products (product_id) ON DELETE RESTRICT
);

-- ========== お問い合わせ ==========

-- お問い合わせ
CREATE TABLE inquiries (
  inquiry_id   INT           NOT NULL AUTO_INCREMENT,
  user_id      INT           NOT NULL,
  inquired_at  DATETIME      NOT NULL DEFAULT CURRENT_TIMESTAMP,
  content      TEXT          NOT NULL,
  status       VARCHAR(20)   NOT NULL DEFAULT '未対応',
  updated_at   DATETIME      NOT NULL DEFAULT CURRENT_TIMESTAMP,
  admin_id     INT           NULL,
  name         VARCHAR(100)  NOT NULL,
  email        VARCHAR(255)  NOT NULL,
  tel          VARCHAR(20)   NULL,
  type         VARCHAR(30)   NOT NULL,
  order_id     INT           NULL,
  PRIMARY KEY (inquiry_id),
  FOREIGN KEY (user_id) REFERENCES users (user_id) ON DELETE RESTRICT,
  FOREIGN KEY (admin_id) REFERENCES admins (admin_id) ON DELETE SET NULL,
  FOREIGN KEY (order_id) REFERENCES orders (order_id) ON DELETE RESTRICT,
  CHECK (status IN ('未対応', '対応中', '対応済み'))
);

-- 対応メモ
CREATE TABLE inquiry_memos (
  memo_id         INT          NOT NULL AUTO_INCREMENT,
  inquiry_id      INT          NOT NULL,
  admin_id        INT          NULL,
  admin_username  VARCHAR(20)  NOT NULL,
  content         TEXT         NOT NULL,
  created_at      DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP,
  is_system       BOOLEAN      NOT NULL DEFAULT FALSE,
  PRIMARY KEY (memo_id),
  FOREIGN KEY (inquiry_id) REFERENCES inquiries (inquiry_id) ON DELETE RESTRICT,
  FOREIGN KEY (admin_id) REFERENCES admins (admin_id) ON DELETE SET NULL
);