-- =====================================================================
--  Hostel-Mess : MySQL schema (reference)
--  The Spring Boot app creates/updates these tables automatically
--  (spring.jpa.hibernate.ddl-auto=update). Use this file to create the
--  database by hand or to explain the design in the project report.
-- =====================================================================
CREATE DATABASE IF NOT EXISTS hostel_mess;
USE hostel_mess;

CREATE TABLE users (
  id            BIGINT AUTO_INCREMENT PRIMARY KEY,
  name          VARCHAR(100) NOT NULL,
  username      VARCHAR(50)  NOT NULL UNIQUE,
  email         VARCHAR(120),
  password_hash VARCHAR(255) NOT NULL,            -- BCrypt hash, never plain text
  role          VARCHAR(10)  NOT NULL,            -- STUDENT | KITCHEN | ADMIN
  room_number   VARCHAR(10),
  active        BOOLEAN      NOT NULL DEFAULT TRUE,
  created_at    TIMESTAMP(6) NOT NULL
);

CREATE TABLE menus (
  id          BIGINT AUTO_INCREMENT PRIMARY KEY,
  menu_date   DATE         NOT NULL,
  meal_type   VARCHAR(10)  NOT NULL,              -- BREAKFAST | LUNCH | DINNER
  items       VARCHAR(500) NOT NULL,
  updated_by  VARCHAR(100),
  updated_at  TIMESTAMP(6),
  CONSTRAINT uk_menu_date_meal UNIQUE (menu_date, meal_type)
);

-- One row per student per meal per day. ORDER and SKIP share this table
-- (response column) so a student can never both order and skip a meal.
CREATE TABLE meal_orders (
  id          BIGINT AUTO_INCREMENT PRIMARY KEY,
  user_id     BIGINT      NOT NULL,
  order_date  DATE        NOT NULL,
  meal_type   VARCHAR(10) NOT NULL,
  response    VARCHAR(10) NOT NULL,               -- ORDER | SKIP
  status      VARCHAR(10) NOT NULL,               -- PENDING | COOKING | READY | SERVED | SKIPPED
  created_at  TIMESTAMP(6) NOT NULL,
  updated_at  TIMESTAMP(6),
  CONSTRAINT fk_order_user FOREIGN KEY (user_id) REFERENCES users(id),
  CONSTRAINT uk_order_user_date_meal UNIQUE (user_id, order_date, meal_type),
  INDEX idx_order_date (order_date)
);

CREATE TABLE feedback (
  id          BIGINT AUTO_INCREMENT PRIMARY KEY,
  user_id     BIGINT      NOT NULL,
  meal_date   DATE        NOT NULL,
  meal_type   VARCHAR(10) NOT NULL,
  rating      INT         NOT NULL,               -- 1..5
  comment     VARCHAR(500),
  created_at  TIMESTAMP(6) NOT NULL,
  CONSTRAINT fk_feedback_user FOREIGN KEY (user_id) REFERENCES users(id),
  CONSTRAINT uk_feedback_user_date_meal UNIQUE (user_id, meal_date, meal_type)
);

CREATE TABLE notices (
  id          BIGINT AUTO_INCREMENT PRIMARY KEY,
  title       VARCHAR(120)  NOT NULL,
  message     VARCHAR(1000) NOT NULL,
  important   BOOLEAN       NOT NULL,
  created_by  VARCHAR(100),
  created_at  TIMESTAMP(6)  NOT NULL
);
