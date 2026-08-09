-- ============================================================================
-- Suvastra E-Commerce Platform — MySQL 8 Schema
-- ============================================================================
-- Engine: InnoDB, Charset: utf8mb4
-- Run order: schema.sql -> seed.sql
-- ============================================================================
DROP DATABASE IF EXISTS suvastra_ecommerce;

CREATE DATABASE suvastra_ecommerce
    CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;

USE suvastra_ecommerce;

SET NAMES utf8mb4;
SET FOREIGN_KEY_CHECKS = 0;

-- ============================================================================
-- 1. AUTH & USER MANAGEMENT
-- ============================================================================

DROP TABLE IF EXISTS `role_permissions`;
DROP TABLE IF EXISTS `permissions`;
DROP TABLE IF EXISTS `roles`;
DROP TABLE IF EXISTS `refresh_tokens`;
DROP TABLE IF EXISTS `otp_verifications`;
DROP TABLE IF EXISTS `users`;

CREATE TABLE `roles` (
    `id`          BIGINT UNSIGNED AUTO_INCREMENT PRIMARY KEY,
    `name`        VARCHAR(50)  NOT NULL,
    `description` VARCHAR(255) NULL,
    `created_at`  DATETIME(6)  NOT NULL DEFAULT CURRENT_TIMESTAMP(6),
    `updated_at`  DATETIME(6)  NOT NULL DEFAULT CURRENT_TIMESTAMP(6) ON UPDATE CURRENT_TIMESTAMP(6),
    UNIQUE KEY `uk_roles_name` (`name`)
) ENGINE=InnoDB;

CREATE TABLE `permissions` (
    `id`          BIGINT UNSIGNED AUTO_INCREMENT PRIMARY KEY,
    `name`        VARCHAR(100) NOT NULL,
    `module`      VARCHAR(50)  NOT NULL,
    `description` VARCHAR(255) NULL,
    `created_at`  DATETIME(6)  NOT NULL DEFAULT CURRENT_TIMESTAMP(6),
    UNIQUE KEY `uk_permissions_name` (`name`),
    KEY `idx_permissions_module` (`module`)
) ENGINE=InnoDB;

CREATE TABLE `role_permissions` (
    `role_id`       BIGINT UNSIGNED NOT NULL,
    `permission_id` BIGINT UNSIGNED NOT NULL,
    PRIMARY KEY (`role_id`, `permission_id`),
    CONSTRAINT `fk_role_permissions_role` FOREIGN KEY (`role_id`) REFERENCES `roles` (`id`) ON DELETE CASCADE,
    CONSTRAINT `fk_role_permissions_permission` FOREIGN KEY (`permission_id`) REFERENCES `permissions` (`id`) ON DELETE CASCADE
) ENGINE=InnoDB;

CREATE TABLE `users` (
    `id`                 BIGINT UNSIGNED AUTO_INCREMENT PRIMARY KEY,
    `first_name`         VARCHAR(100) NOT NULL,
    `last_name`          VARCHAR(100) NULL,
    `email`              VARCHAR(150) NOT NULL,
    `phone`              VARCHAR(20)  NULL,
    `password_hash`      VARCHAR(255) NOT NULL,
    `role_id`            BIGINT UNSIGNED NOT NULL,
    `gender`             ENUM('MALE','FEMALE','OTHER','UNDISCLOSED') NOT NULL DEFAULT 'UNDISCLOSED',
    `date_of_birth`      DATE NULL,
    `profile_image_url`  VARCHAR(500) NULL,
    `is_active`          TINYINT(1)  NOT NULL DEFAULT 1,
    `is_email_verified`  TINYINT(1)  NOT NULL DEFAULT 0,
    `is_phone_verified`  TINYINT(1)  NOT NULL DEFAULT 0,
    `failed_login_attempts` INT NOT NULL DEFAULT 0,
    `locked_until`       DATETIME(6) NULL,
    `last_login_at`      DATETIME(6) NULL,
    `created_at`         DATETIME(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6),
    `updated_at`         DATETIME(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6) ON UPDATE CURRENT_TIMESTAMP(6),
    UNIQUE KEY `uk_users_email` (`email`),
    KEY `idx_users_role` (`role_id`),
    KEY `idx_users_phone` (`phone`),
    CONSTRAINT `fk_users_role` FOREIGN KEY (`role_id`) REFERENCES `roles` (`id`)
) ENGINE=InnoDB;

CREATE TABLE `refresh_tokens` (
    `id`          BIGINT UNSIGNED AUTO_INCREMENT PRIMARY KEY,
    `user_id`     BIGINT UNSIGNED NOT NULL,
    `token`       VARCHAR(500) NOT NULL,
    `expiry_date` DATETIME(6)  NOT NULL,
    `is_revoked`  TINYINT(1)   NOT NULL DEFAULT 0,
    `created_at`  DATETIME(6)  NOT NULL DEFAULT CURRENT_TIMESTAMP(6),
    UNIQUE KEY `uk_refresh_tokens_token` (`token`(255)),
    KEY `idx_refresh_tokens_user` (`user_id`),
    CONSTRAINT `fk_refresh_tokens_user` FOREIGN KEY (`user_id`) REFERENCES `users` (`id`) ON DELETE CASCADE
) ENGINE=InnoDB;

CREATE TABLE `otp_verifications` (
    `id`          BIGINT UNSIGNED AUTO_INCREMENT PRIMARY KEY,
    `user_id`     BIGINT UNSIGNED NULL,
    `otp_code`    VARCHAR(10)  NOT NULL,
    `otp_type`    ENUM('EMAIL_VERIFICATION','PHONE_VERIFICATION','PASSWORD_RESET','LOGIN_2FA') NOT NULL,
    `target`      VARCHAR(150) NOT NULL COMMENT 'email or phone the OTP was sent to',
    `is_used`     TINYINT(1)   NOT NULL DEFAULT 0,
    `attempts`    INT          NOT NULL DEFAULT 0,
    `expires_at`  DATETIME(6)  NOT NULL,
    `created_at`  DATETIME(6)  NOT NULL DEFAULT CURRENT_TIMESTAMP(6),
    KEY `idx_otp_user` (`user_id`),
    KEY `idx_otp_target_type` (`target`, `otp_type`),
    CONSTRAINT `fk_otp_user` FOREIGN KEY (`user_id`) REFERENCES `users` (`id`) ON DELETE CASCADE
) ENGINE=InnoDB;

-- ============================================================================
-- 2. ADDRESSES
-- ============================================================================

DROP TABLE IF EXISTS `addresses`;

CREATE TABLE `addresses` (
    `id`             BIGINT UNSIGNED AUTO_INCREMENT PRIMARY KEY,
    `user_id`        BIGINT UNSIGNED NOT NULL,
    `full_name`      VARCHAR(150) NOT NULL,
    `phone`          VARCHAR(20)  NOT NULL,
    `address_line1`  VARCHAR(255) NOT NULL,
    `address_line2`  VARCHAR(255) NULL,
    `landmark`       VARCHAR(150) NULL,
    `city`           VARCHAR(100) NOT NULL,
    `state`          VARCHAR(100) NOT NULL,
    `postal_code`    VARCHAR(20)  NOT NULL,
    `country`        VARCHAR(100) NOT NULL DEFAULT 'India',
    `address_type`   ENUM('SHIPPING','BILLING','BOTH') NOT NULL DEFAULT 'BOTH',
    `is_default`     TINYINT(1)   NOT NULL DEFAULT 0,
    `created_at`     DATETIME(6)  NOT NULL DEFAULT CURRENT_TIMESTAMP(6),
    `updated_at`     DATETIME(6)  NOT NULL DEFAULT CURRENT_TIMESTAMP(6) ON UPDATE CURRENT_TIMESTAMP(6),
    KEY `idx_addresses_user` (`user_id`),
    CONSTRAINT `fk_addresses_user` FOREIGN KEY (`user_id`) REFERENCES `users` (`id`) ON DELETE CASCADE
) ENGINE=InnoDB;

-- ============================================================================
-- 3. CATALOG: BRANDS, CATEGORIES, SUBCATEGORIES, PRODUCTS
-- ============================================================================

DROP TABLE IF EXISTS `product_tags`;
DROP TABLE IF EXISTS `product_images`;
DROP TABLE IF EXISTS `inventory_logs`;
DROP TABLE IF EXISTS `inventory`;
DROP TABLE IF EXISTS `product_variants`;
DROP TABLE IF EXISTS `products`;
DROP TABLE IF EXISTS `subcategories`;
DROP TABLE IF EXISTS `categories`;
DROP TABLE IF EXISTS `brands`;

CREATE TABLE `brands` (
    `id`          BIGINT UNSIGNED AUTO_INCREMENT PRIMARY KEY,
    `name`        VARCHAR(150) NOT NULL,
    `slug`        VARCHAR(170) NOT NULL,
    `logo_url`    VARCHAR(500) NULL,
    `description` LONGTEXT NULL,
    `is_active`   TINYINT(1)   NOT NULL DEFAULT 1,
    `created_at`  DATETIME(6)  NOT NULL DEFAULT CURRENT_TIMESTAMP(6),
    `updated_at`  DATETIME(6)  NOT NULL DEFAULT CURRENT_TIMESTAMP(6) ON UPDATE CURRENT_TIMESTAMP(6),
    UNIQUE KEY `uk_brands_slug` (`slug`)
) ENGINE=InnoDB;

CREATE TABLE `categories` (
    `id`             BIGINT UNSIGNED AUTO_INCREMENT PRIMARY KEY,
    `name`           VARCHAR(100) NOT NULL,
    `slug`           VARCHAR(120) NOT NULL,
    `description`    VARCHAR(500) NULL,
    `image_url`      VARCHAR(500) NULL,
    `icon`           VARCHAR(100) NULL,
    `display_order`  INT NOT NULL DEFAULT 0,
    `is_active`      TINYINT(1)  NOT NULL DEFAULT 1,
    `created_at`     DATETIME(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6),
    `updated_at`     DATETIME(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6) ON UPDATE CURRENT_TIMESTAMP(6),
    UNIQUE KEY `uk_categories_slug` (`slug`)
) ENGINE=InnoDB;

CREATE TABLE `subcategories` (
    `id`             BIGINT UNSIGNED AUTO_INCREMENT PRIMARY KEY,
    `category_id`    BIGINT UNSIGNED NOT NULL,
    `name`           VARCHAR(100) NOT NULL,
    `slug`           VARCHAR(120) NOT NULL,
    `description`    VARCHAR(500) NULL,
    `image_url`      VARCHAR(500) NULL,
    `display_order`  INT NOT NULL DEFAULT 0,
    `is_active`      TINYINT(1)  NOT NULL DEFAULT 1,
    `created_at`     DATETIME(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6),
    `updated_at`     DATETIME(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6) ON UPDATE CURRENT_TIMESTAMP(6),
    UNIQUE KEY `uk_subcategories_slug` (`slug`),
    KEY `idx_subcategories_category` (`category_id`),
    CONSTRAINT `fk_subcategories_category` FOREIGN KEY (`category_id`) REFERENCES `categories` (`id`) ON DELETE CASCADE
) ENGINE=InnoDB;

CREATE TABLE `products` (
    `id`                  BIGINT UNSIGNED AUTO_INCREMENT PRIMARY KEY,
    `name`                VARCHAR(200) NOT NULL,
    `slug`                VARCHAR(230) NOT NULL,
    `description`         LONGTEXT NULL,
    `short_description`   VARCHAR(500) NULL,
    `category_id`         BIGINT UNSIGNED NOT NULL,
    `subcategory_id`      BIGINT UNSIGNED NULL,
    `brand_id`            BIGINT UNSIGNED NULL,
    `gender`               ENUM('MEN','WOMEN','KIDS','UNISEX') NOT NULL DEFAULT 'UNISEX',
    `base_price`           DECIMAL(10,2) NOT NULL,
    `discount_percentage`  DECIMAL(5,2)  NOT NULL DEFAULT 0.00,
    `gst_rate`             DECIMAL(5,2)  NOT NULL DEFAULT 5.00,
    `sku`                  VARCHAR(60)   NOT NULL,
    `barcode`              VARCHAR(60)   NULL,
    `material`             VARCHAR(150)  NULL,
    `care_instructions`    VARCHAR(500)  NULL,
    `is_featured`          TINYINT(1) NOT NULL DEFAULT 0,
    `is_trending`          TINYINT(1) NOT NULL DEFAULT 0,
    `is_new_arrival`       TINYINT(1) NOT NULL DEFAULT 0,
    `is_best_seller`       TINYINT(1) NOT NULL DEFAULT 0,
    `is_festival_special`  TINYINT(1) NOT NULL DEFAULT 0,
    `is_active`            TINYINT(1) NOT NULL DEFAULT 1,
    `avg_rating`           DECIMAL(3,2) NOT NULL DEFAULT 0.00,
    `review_count`         INT NOT NULL DEFAULT 0,
    `total_sold`           INT NOT NULL DEFAULT 0,
    `meta_title`           VARCHAR(200) NULL,
    `meta_description`     VARCHAR(300) NULL,
    `meta_keywords`        VARCHAR(300) NULL,
    `created_at`           DATETIME(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6),
    `updated_at`           DATETIME(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6) ON UPDATE CURRENT_TIMESTAMP(6),
    UNIQUE KEY `uk_products_slug` (`slug`),
    UNIQUE KEY `uk_products_sku` (`sku`),
    KEY `idx_products_category` (`category_id`),
    KEY `idx_products_subcategory` (`subcategory_id`),
    KEY `idx_products_brand` (`brand_id`),
    KEY `idx_products_gender` (`gender`),
    KEY `idx_products_flags` (`is_featured`, `is_trending`, `is_new_arrival`, `is_best_seller`, `is_active`),
    FULLTEXT KEY `ftx_products_name_desc` (`name`, `description`),
    CONSTRAINT `fk_products_category` FOREIGN KEY (`category_id`) REFERENCES `categories` (`id`),
    CONSTRAINT `fk_products_subcategory` FOREIGN KEY (`subcategory_id`) REFERENCES `subcategories` (`id`),
    CONSTRAINT `fk_products_brand` FOREIGN KEY (`brand_id`) REFERENCES `brands` (`id`)
) ENGINE=InnoDB;

CREATE TABLE `product_variants` (
    `id`              BIGINT UNSIGNED AUTO_INCREMENT PRIMARY KEY,
    `product_id`      BIGINT UNSIGNED NOT NULL,
    `color`           VARCHAR(50) NOT NULL,
    `color_hex`       VARCHAR(7)  NULL,
    `size`            VARCHAR(20) NOT NULL,
    `sku`             VARCHAR(70) NOT NULL,
    `barcode`         VARCHAR(70) NULL,
    `price_override`  DECIMAL(10,2) NULL COMMENT 'overrides product.base_price when set',
    `is_active`       TINYINT(1) NOT NULL DEFAULT 1,
    `created_at`      DATETIME(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6),
    `updated_at`      DATETIME(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6) ON UPDATE CURRENT_TIMESTAMP(6),
    UNIQUE KEY `uk_product_variants_sku` (`sku`),
    UNIQUE KEY `uk_product_variants_combo` (`product_id`, `color`, `size`),
    KEY `idx_product_variants_product` (`product_id`),
    CONSTRAINT `fk_product_variants_product` FOREIGN KEY (`product_id`) REFERENCES `products` (`id`) ON DELETE CASCADE
) ENGINE=InnoDB;

CREATE TABLE `inventory` (
    `id`                  BIGINT UNSIGNED AUTO_INCREMENT PRIMARY KEY,
    `product_variant_id`  BIGINT UNSIGNED NOT NULL,
    `quantity`            INT NOT NULL DEFAULT 0,
    `reserved_quantity`   INT NOT NULL DEFAULT 0,
    `reorder_level`       INT NOT NULL DEFAULT 5,
    `warehouse_location`  VARCHAR(150) NULL,
    `last_restocked_at`   DATETIME(6) NULL,
    `updated_at`          DATETIME(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6) ON UPDATE CURRENT_TIMESTAMP(6),
    UNIQUE KEY `uk_inventory_variant` (`product_variant_id`),
    CONSTRAINT `fk_inventory_variant` FOREIGN KEY (`product_variant_id`) REFERENCES `product_variants` (`id`) ON DELETE CASCADE,
    CONSTRAINT `chk_inventory_qty` CHECK (`quantity` >= 0 AND `reserved_quantity` >= 0)
) ENGINE=InnoDB;

CREATE TABLE `inventory_logs` (
    `id`                  BIGINT UNSIGNED AUTO_INCREMENT PRIMARY KEY,
    `product_variant_id`  BIGINT UNSIGNED NOT NULL,
    `change_type`         ENUM('RESTOCK','SALE','RETURN','ADJUSTMENT','RESERVATION','RELEASE') NOT NULL,
    `quantity_change`     INT NOT NULL,
    `reference_type`      VARCHAR(50) NULL,
    `reference_id`        BIGINT UNSIGNED NULL,
    `remarks`             VARCHAR(255) NULL,
    `created_at`          DATETIME(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6),
    KEY `idx_inventory_logs_variant` (`product_variant_id`),
    CONSTRAINT `fk_inventory_logs_variant` FOREIGN KEY (`product_variant_id`) REFERENCES `product_variants` (`id`) ON DELETE CASCADE
) ENGINE=InnoDB;

CREATE TABLE `product_images` (
    `id`             BIGINT UNSIGNED AUTO_INCREMENT PRIMARY KEY,
    `product_id`     BIGINT UNSIGNED NOT NULL,
    `product_variant_id` BIGINT UNSIGNED NULL,
    `image_url`      VARCHAR(500) NOT NULL,
    `alt_text`       VARCHAR(200) NULL,
    `display_order`  INT NOT NULL DEFAULT 0,
    `is_primary`     TINYINT(1) NOT NULL DEFAULT 0,
    `created_at`     DATETIME(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6),
    KEY `idx_product_images_product` (`product_id`),
    KEY `idx_product_images_variant` (`product_variant_id`),
    CONSTRAINT `fk_product_images_product` FOREIGN KEY (`product_id`) REFERENCES `products` (`id`) ON DELETE CASCADE,
    CONSTRAINT `fk_product_images_variant` FOREIGN KEY (`product_variant_id`) REFERENCES `product_variants` (`id`) ON DELETE CASCADE
) ENGINE=InnoDB;

CREATE TABLE `product_tags` (
    `id`          BIGINT UNSIGNED AUTO_INCREMENT PRIMARY KEY,
    `product_id`  BIGINT UNSIGNED NOT NULL,
    `tag`         VARCHAR(60) NOT NULL,
    UNIQUE KEY `uk_product_tags` (`product_id`, `tag`),
    KEY `idx_product_tags_tag` (`tag`),
    CONSTRAINT `fk_product_tags_product` FOREIGN KEY (`product_id`) REFERENCES `products` (`id`) ON DELETE CASCADE
) ENGINE=InnoDB;

-- ============================================================================
-- 4. CART & WISHLIST
-- ============================================================================

DROP TABLE IF EXISTS `wishlists`;
DROP TABLE IF EXISTS `cart_items`;
DROP TABLE IF EXISTS `carts`;

CREATE TABLE `carts` (
    `id`         BIGINT UNSIGNED AUTO_INCREMENT PRIMARY KEY,
    `user_id`    BIGINT UNSIGNED NOT NULL,
    `created_at` DATETIME(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6),
    `updated_at` DATETIME(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6) ON UPDATE CURRENT_TIMESTAMP(6),
    UNIQUE KEY `uk_carts_user` (`user_id`),
    CONSTRAINT `fk_carts_user` FOREIGN KEY (`user_id`) REFERENCES `users` (`id`) ON DELETE CASCADE
) ENGINE=InnoDB;

CREATE TABLE `cart_items` (
    `id`                  BIGINT UNSIGNED AUTO_INCREMENT PRIMARY KEY,
    `cart_id`             BIGINT UNSIGNED NOT NULL,
    `product_variant_id`  BIGINT UNSIGNED NOT NULL,
    `quantity`            INT NOT NULL DEFAULT 1,
    `saved_for_later`     TINYINT(1) NOT NULL DEFAULT 0,
    `created_at`          DATETIME(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6),
    `updated_at`          DATETIME(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6) ON UPDATE CURRENT_TIMESTAMP(6),
    UNIQUE KEY `uk_cart_items_combo` (`cart_id`, `product_variant_id`),
    KEY `idx_cart_items_variant` (`product_variant_id`),
    CONSTRAINT `fk_cart_items_cart` FOREIGN KEY (`cart_id`) REFERENCES `carts` (`id`) ON DELETE CASCADE,
    CONSTRAINT `fk_cart_items_variant` FOREIGN KEY (`product_variant_id`) REFERENCES `product_variants` (`id`) ON DELETE CASCADE,
    CONSTRAINT `chk_cart_items_qty` CHECK (`quantity` > 0)
) ENGINE=InnoDB;

CREATE TABLE `wishlists` (
    `id`          BIGINT UNSIGNED AUTO_INCREMENT PRIMARY KEY,
    `user_id`     BIGINT UNSIGNED NOT NULL,
    `product_id`  BIGINT UNSIGNED NOT NULL,
    `created_at`  DATETIME(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6),
    UNIQUE KEY `uk_wishlists_combo` (`user_id`, `product_id`),
    KEY `idx_wishlists_product` (`product_id`),
    CONSTRAINT `fk_wishlists_user` FOREIGN KEY (`user_id`) REFERENCES `users` (`id`) ON DELETE CASCADE,
    CONSTRAINT `fk_wishlists_product` FOREIGN KEY (`product_id`) REFERENCES `products` (`id`) ON DELETE CASCADE
) ENGINE=InnoDB;

-- ============================================================================
-- 5. COUPONS
-- ============================================================================

DROP TABLE IF EXISTS `coupon_usages`;
DROP TABLE IF EXISTS `coupons`;

CREATE TABLE `coupons` (
    `id`                  BIGINT UNSIGNED AUTO_INCREMENT PRIMARY KEY,
    `code`                VARCHAR(40) NOT NULL,
    `description`         VARCHAR(255) NULL,
    `discount_type`       ENUM('PERCENTAGE','FLAT') NOT NULL,
    `discount_value`      DECIMAL(10,2) NOT NULL,
    `min_order_amount`    DECIMAL(10,2) NOT NULL DEFAULT 0.00,
    `max_discount_amount` DECIMAL(10,2) NULL,
    `usage_limit`         INT NULL COMMENT 'total redemptions allowed, NULL = unlimited',
    `used_count`          INT NOT NULL DEFAULT 0,
    `per_user_limit`      INT NOT NULL DEFAULT 1,
    `valid_from`          DATETIME(6) NOT NULL,
    `valid_to`            DATETIME(6) NOT NULL,
    `is_active`           TINYINT(1) NOT NULL DEFAULT 1,
    `created_at`          DATETIME(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6),
    `updated_at`          DATETIME(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6) ON UPDATE CURRENT_TIMESTAMP(6),
    UNIQUE KEY `uk_coupons_code` (`code`)
) ENGINE=InnoDB;

CREATE TABLE `coupon_usages` (
    `id`         BIGINT UNSIGNED AUTO_INCREMENT PRIMARY KEY,
    `coupon_id`  BIGINT UNSIGNED NOT NULL,
    `user_id`    BIGINT UNSIGNED NOT NULL,
    `order_id`   BIGINT UNSIGNED NULL,
    `used_at`    DATETIME(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6),
    KEY `idx_coupon_usages_coupon` (`coupon_id`),
    KEY `idx_coupon_usages_user` (`user_id`),
    CONSTRAINT `fk_coupon_usages_coupon` FOREIGN KEY (`coupon_id`) REFERENCES `coupons` (`id`) ON DELETE CASCADE,
    CONSTRAINT `fk_coupon_usages_user` FOREIGN KEY (`user_id`) REFERENCES `users` (`id`) ON DELETE CASCADE
) ENGINE=InnoDB;

-- ============================================================================
-- 6. ORDERS, PAYMENTS, RETURNS
-- ============================================================================

DROP TABLE IF EXISTS `order_return_requests`;
DROP TABLE IF EXISTS `payments`;
DROP TABLE IF EXISTS `order_status_history`;
DROP TABLE IF EXISTS `order_items`;
DROP TABLE IF EXISTS `orders`;

CREATE TABLE `orders` (
    `id`                   BIGINT UNSIGNED AUTO_INCREMENT PRIMARY KEY,
    `order_number`         VARCHAR(30) NOT NULL,
    `user_id`              BIGINT UNSIGNED NOT NULL,
    `shipping_address_id`  BIGINT UNSIGNED NOT NULL,
    `billing_address_id`   BIGINT UNSIGNED NOT NULL,
    `coupon_id`            BIGINT UNSIGNED NULL,
    `subtotal`             DECIMAL(10,2) NOT NULL,
    `discount_amount`      DECIMAL(10,2) NOT NULL DEFAULT 0.00,
    `shipping_charge`      DECIMAL(10,2) NOT NULL DEFAULT 0.00,
    `gst_amount`           DECIMAL(10,2) NOT NULL DEFAULT 0.00,
    `grand_total`          DECIMAL(10,2) NOT NULL,
    `payment_method`       ENUM('COD','UPI','CREDIT_CARD','DEBIT_CARD','NET_BANKING','WALLET') NOT NULL,
    `payment_status`       ENUM('PENDING','PAID','FAILED','REFUNDED','PARTIALLY_REFUNDED') NOT NULL DEFAULT 'PENDING',
    `order_status`         ENUM('PLACED','CONFIRMED','PROCESSING','SHIPPED','OUT_FOR_DELIVERY','DELIVERED','CANCELLED','RETURNED','EXCHANGED') NOT NULL DEFAULT 'PLACED',
    `tracking_number`      VARCHAR(100) NULL,
    `courier_name`         VARCHAR(100) NULL,
    `cancellation_reason`  VARCHAR(255) NULL,
    `customer_notes`       VARCHAR(500) NULL,
    `placed_at`            DATETIME(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6),
    `delivered_at`         DATETIME(6) NULL,
    `cancelled_at`         DATETIME(6) NULL,
    `created_at`           DATETIME(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6),
    `updated_at`           DATETIME(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6) ON UPDATE CURRENT_TIMESTAMP(6),
    UNIQUE KEY `uk_orders_number` (`order_number`),
    KEY `idx_orders_user` (`user_id`),
    KEY `idx_orders_status` (`order_status`),
    KEY `idx_orders_placed_at` (`placed_at`),
    CONSTRAINT `fk_orders_user` FOREIGN KEY (`user_id`) REFERENCES `users` (`id`),
    CONSTRAINT `fk_orders_shipping_address` FOREIGN KEY (`shipping_address_id`) REFERENCES `addresses` (`id`),
    CONSTRAINT `fk_orders_billing_address` FOREIGN KEY (`billing_address_id`) REFERENCES `addresses` (`id`),
    CONSTRAINT `fk_orders_coupon` FOREIGN KEY (`coupon_id`) REFERENCES `coupons` (`id`)
) ENGINE=InnoDB;

CREATE TABLE `order_items` (
    `id`                    BIGINT UNSIGNED AUTO_INCREMENT PRIMARY KEY,
    `order_id`              BIGINT UNSIGNED NOT NULL,
    `product_id`            BIGINT UNSIGNED NOT NULL,
    `product_variant_id`    BIGINT UNSIGNED NOT NULL,
    `product_name_snapshot` VARCHAR(200) NOT NULL,
    `sku_snapshot`          VARCHAR(70) NOT NULL,
    `color`                 VARCHAR(50) NOT NULL,
    `size`                  VARCHAR(20) NOT NULL,
    `unit_price`            DECIMAL(10,2) NOT NULL,
    `quantity`              INT NOT NULL,
    `gst_rate`              DECIMAL(5,2) NOT NULL DEFAULT 5.00,
    `gst_amount`            DECIMAL(10,2) NOT NULL DEFAULT 0.00,
    `line_total`            DECIMAL(10,2) NOT NULL,
    `item_status`           ENUM('ACTIVE','CANCELLED','RETURNED','EXCHANGED') NOT NULL DEFAULT 'ACTIVE',
    `created_at`            DATETIME(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6),
    KEY `idx_order_items_order` (`order_id`),
    KEY `idx_order_items_product` (`product_id`),
    KEY `idx_order_items_variant` (`product_variant_id`),
    CONSTRAINT `fk_order_items_order` FOREIGN KEY (`order_id`) REFERENCES `orders` (`id`) ON DELETE CASCADE,
    CONSTRAINT `fk_order_items_product` FOREIGN KEY (`product_id`) REFERENCES `products` (`id`),
    CONSTRAINT `fk_order_items_variant` FOREIGN KEY (`product_variant_id`) REFERENCES `product_variants` (`id`),
    CONSTRAINT `chk_order_items_qty` CHECK (`quantity` > 0)
) ENGINE=InnoDB;

CREATE TABLE `order_status_history` (
    `id`          BIGINT UNSIGNED AUTO_INCREMENT PRIMARY KEY,
    `order_id`    BIGINT UNSIGNED NOT NULL,
    `status`      VARCHAR(40) NOT NULL,
    `remarks`     VARCHAR(255) NULL,
    `changed_at`  DATETIME(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6),
    KEY `idx_order_status_history_order` (`order_id`),
    CONSTRAINT `fk_order_status_history_order` FOREIGN KEY (`order_id`) REFERENCES `orders` (`id`) ON DELETE CASCADE
) ENGINE=InnoDB;

CREATE TABLE `payments` (
    `id`                  BIGINT UNSIGNED AUTO_INCREMENT PRIMARY KEY,
    `order_id`            BIGINT UNSIGNED NOT NULL,
    `payment_gateway`     VARCHAR(40) NOT NULL DEFAULT 'RAZORPAY',
    `gateway_order_id`    VARCHAR(150) NULL,
    `gateway_payment_id`  VARCHAR(150) NULL,
    `gateway_signature`   VARCHAR(255) NULL,
    `amount`              DECIMAL(10,2) NOT NULL,
    `currency`            VARCHAR(10) NOT NULL DEFAULT 'INR',
    `status`              ENUM('INITIATED','SUCCESS','FAILED','REFUNDED') NOT NULL DEFAULT 'INITIATED',
    `payment_method`      VARCHAR(40) NULL,
    `paid_at`             DATETIME(6) NULL,
    `created_at`          DATETIME(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6),
    `updated_at`          DATETIME(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6) ON UPDATE CURRENT_TIMESTAMP(6),
    KEY `idx_payments_order` (`order_id`),
    CONSTRAINT `fk_payments_order` FOREIGN KEY (`order_id`) REFERENCES `orders` (`id`) ON DELETE CASCADE
) ENGINE=InnoDB;

CREATE TABLE `order_return_requests` (
    `id`              BIGINT UNSIGNED AUTO_INCREMENT PRIMARY KEY,
    `order_id`        BIGINT UNSIGNED NOT NULL,
    `order_item_id`   BIGINT UNSIGNED NOT NULL,
    `request_type`    ENUM('RETURN','EXCHANGE') NOT NULL,
    `reason`          VARCHAR(255) NOT NULL,
    `comments`        VARCHAR(500) NULL,
    `status`          ENUM('REQUESTED','APPROVED','REJECTED','PICKED_UP','REFUNDED','COMPLETED') NOT NULL DEFAULT 'REQUESTED',
    `refund_amount`   DECIMAL(10,2) NULL,
    `exchange_variant_id` BIGINT UNSIGNED NULL,
    `requested_at`    DATETIME(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6),
    `resolved_at`     DATETIME(6) NULL,
    KEY `idx_return_requests_order` (`order_id`),
    KEY `idx_return_requests_item` (`order_item_id`),
    CONSTRAINT `fk_return_requests_order` FOREIGN KEY (`order_id`) REFERENCES `orders` (`id`) ON DELETE CASCADE,
    CONSTRAINT `fk_return_requests_item` FOREIGN KEY (`order_item_id`) REFERENCES `order_items` (`id`) ON DELETE CASCADE,
    CONSTRAINT `fk_return_requests_exchange_variant` FOREIGN KEY (`exchange_variant_id`) REFERENCES `product_variants` (`id`)
) ENGINE=InnoDB;

-- ============================================================================
-- 7. REVIEWS
-- ============================================================================

DROP TABLE IF EXISTS `review_reports`;
DROP TABLE IF EXISTS `review_likes`;
DROP TABLE IF EXISTS `review_images`;
DROP TABLE IF EXISTS `reviews`;

CREATE TABLE `reviews` (
    `id`                    BIGINT UNSIGNED AUTO_INCREMENT PRIMARY KEY,
    `product_id`            BIGINT UNSIGNED NOT NULL,
    `user_id`               BIGINT UNSIGNED NOT NULL,
    `order_item_id`         BIGINT UNSIGNED NULL,
    `rating`                INT NOT NULL,
    `title`                 VARCHAR(150) NULL,
    `comment`               VARCHAR(2000) NULL,
    `is_verified_purchase`  TINYINT(1) NOT NULL DEFAULT 0,
    `like_count`            INT NOT NULL DEFAULT 0,
    `is_approved`           TINYINT(1) NOT NULL DEFAULT 1,
    `created_at`            DATETIME(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6),
    `updated_at`            DATETIME(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6) ON UPDATE CURRENT_TIMESTAMP(6),
    UNIQUE KEY `uk_reviews_user_product` (`user_id`, `product_id`),
    KEY `idx_reviews_product` (`product_id`),
    CONSTRAINT `fk_reviews_product` FOREIGN KEY (`product_id`) REFERENCES `products` (`id`) ON DELETE CASCADE,
    CONSTRAINT `fk_reviews_user` FOREIGN KEY (`user_id`) REFERENCES `users` (`id`) ON DELETE CASCADE,
    CONSTRAINT `fk_reviews_order_item` FOREIGN KEY (`order_item_id`) REFERENCES `order_items` (`id`),
    CONSTRAINT `chk_reviews_rating` CHECK (`rating` BETWEEN 1 AND 5)
) ENGINE=InnoDB;

CREATE TABLE `review_images` (
    `id`          BIGINT UNSIGNED AUTO_INCREMENT PRIMARY KEY,
    `review_id`   BIGINT UNSIGNED NOT NULL,
    `image_url`   VARCHAR(500) NOT NULL,
    `created_at`  DATETIME(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6),
    KEY `idx_review_images_review` (`review_id`),
    CONSTRAINT `fk_review_images_review` FOREIGN KEY (`review_id`) REFERENCES `reviews` (`id`) ON DELETE CASCADE
) ENGINE=InnoDB;

CREATE TABLE `review_likes` (
    `id`          BIGINT UNSIGNED AUTO_INCREMENT PRIMARY KEY,
    `review_id`   BIGINT UNSIGNED NOT NULL,
    `user_id`     BIGINT UNSIGNED NOT NULL,
    `created_at`  DATETIME(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6),
    UNIQUE KEY `uk_review_likes` (`review_id`, `user_id`),
    CONSTRAINT `fk_review_likes_review` FOREIGN KEY (`review_id`) REFERENCES `reviews` (`id`) ON DELETE CASCADE,
    CONSTRAINT `fk_review_likes_user` FOREIGN KEY (`user_id`) REFERENCES `users` (`id`) ON DELETE CASCADE
) ENGINE=InnoDB;

CREATE TABLE `review_reports` (
    `id`          BIGINT UNSIGNED AUTO_INCREMENT PRIMARY KEY,
    `review_id`   BIGINT UNSIGNED NOT NULL,
    `user_id`     BIGINT UNSIGNED NOT NULL,
    `reason`      VARCHAR(255) NOT NULL,
    `created_at`  DATETIME(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6),
    UNIQUE KEY `uk_review_reports` (`review_id`, `user_id`),
    CONSTRAINT `fk_review_reports_review` FOREIGN KEY (`review_id`) REFERENCES `reviews` (`id`) ON DELETE CASCADE,
    CONSTRAINT `fk_review_reports_user` FOREIGN KEY (`user_id`) REFERENCES `users` (`id`) ON DELETE CASCADE
) ENGINE=InnoDB;

-- ============================================================================
-- 8. NOTIFICATIONS
-- ============================================================================

DROP TABLE IF EXISTS `notifications`;

CREATE TABLE `notifications` (
    `id`              BIGINT UNSIGNED AUTO_INCREMENT PRIMARY KEY,
    `user_id`         BIGINT UNSIGNED NOT NULL,
    `title`           VARCHAR(200) NOT NULL,
    `message`         VARCHAR(1000) NOT NULL,
    `type`            ENUM('ORDER','OFFER','WISHLIST','SYSTEM','ACCOUNT') NOT NULL DEFAULT 'SYSTEM',
    `channel`         ENUM('IN_APP','EMAIL','SMS') NOT NULL DEFAULT 'IN_APP',
    `is_read`         TINYINT(1) NOT NULL DEFAULT 0,
    `reference_type`  VARCHAR(50) NULL,
    `reference_id`    BIGINT UNSIGNED NULL,
    `created_at`      DATETIME(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6),
    KEY `idx_notifications_user` (`user_id`, `is_read`),
    CONSTRAINT `fk_notifications_user` FOREIGN KEY (`user_id`) REFERENCES `users` (`id`) ON DELETE CASCADE
) ENGINE=InnoDB;

-- ============================================================================
-- 9. CMS / MARKETING / SETTINGS
-- ============================================================================

DROP TABLE IF EXISTS `banners`;
DROP TABLE IF EXISTS `cms_pages`;
DROP TABLE IF EXISTS `email_templates`;
DROP TABLE IF EXISTS `settings`;

CREATE TABLE `banners` (
    `id`             BIGINT UNSIGNED AUTO_INCREMENT PRIMARY KEY,
    `title`          VARCHAR(200) NOT NULL,
    `subtitle`       VARCHAR(300) NULL,
    `image_url`      VARCHAR(500) NOT NULL,
    `link_url`       VARCHAR(500) NULL,
    `position`       ENUM('HERO_SLIDER','CATEGORY_STRIP','OFFER_SECTION','FESTIVAL_COLLECTION') NOT NULL DEFAULT 'HERO_SLIDER',
    `display_order`  INT NOT NULL DEFAULT 0,
    `is_active`      TINYINT(1) NOT NULL DEFAULT 1,
    `start_date`     DATETIME(6) NULL,
    `end_date`       DATETIME(6) NULL,
    `created_at`     DATETIME(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6),
    `updated_at`     DATETIME(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6) ON UPDATE CURRENT_TIMESTAMP(6),
    KEY `idx_banners_position` (`position`, `is_active`)
) ENGINE=InnoDB;

CREATE TABLE `cms_pages` (
    `id`                BIGINT UNSIGNED AUTO_INCREMENT PRIMARY KEY,
    `slug`              VARCHAR(120) NOT NULL,
    `title`             VARCHAR(200) NOT NULL,
    `content`           LONGTEXT NOT NULL,
    `meta_title`        VARCHAR(200) NULL,
    `meta_description`  VARCHAR(300) NULL,
    `is_published`      TINYINT(1) NOT NULL DEFAULT 1,
    `created_at`        DATETIME(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6),
    `updated_at`        DATETIME(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6) ON UPDATE CURRENT_TIMESTAMP(6),
    UNIQUE KEY `uk_cms_pages_slug` (`slug`)
) ENGINE=InnoDB;

CREATE TABLE `email_templates` (
    `id`          BIGINT UNSIGNED AUTO_INCREMENT PRIMARY KEY,
    `code`        VARCHAR(80) NOT NULL,
    `subject`     VARCHAR(255) NOT NULL,
    `body_html`   LONGTEXT NOT NULL,
    `is_active`   TINYINT(1) NOT NULL DEFAULT 1,
    `created_at`  DATETIME(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6),
    `updated_at`  DATETIME(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6) ON UPDATE CURRENT_TIMESTAMP(6),
    UNIQUE KEY `uk_email_templates_code` (`code`)
) ENGINE=InnoDB;

CREATE TABLE `settings` (
    `id`            BIGINT UNSIGNED AUTO_INCREMENT PRIMARY KEY,
    `setting_key`   VARCHAR(100) NOT NULL,
    `setting_value` VARCHAR(1000) NULL,
    `description`   VARCHAR(255) NULL,
    `updated_at`    DATETIME(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6) ON UPDATE CURRENT_TIMESTAMP(6),
    UNIQUE KEY `uk_settings_key` (`setting_key`)
) ENGINE=InnoDB;

-- ============================================================================
-- 10. AUDIT
-- ============================================================================

DROP TABLE IF EXISTS `audit_logs`;

CREATE TABLE `audit_logs` (
    `id`           BIGINT UNSIGNED AUTO_INCREMENT PRIMARY KEY,
    `user_id`      BIGINT UNSIGNED NULL,
    `action`       VARCHAR(100) NOT NULL,
    `entity_type`  VARCHAR(100) NOT NULL,
    `entity_id`    BIGINT UNSIGNED NULL,
    `old_value`    JSON NULL,
    `new_value`    JSON NULL,
    `ip_address`   VARCHAR(45) NULL,
    `created_at`   DATETIME(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6),
    KEY `idx_audit_logs_entity` (`entity_type`, `entity_id`),
    KEY `idx_audit_logs_user` (`user_id`),
    CONSTRAINT `fk_audit_logs_user` FOREIGN KEY (`user_id`) REFERENCES `users` (`id`) ON DELETE SET NULL
) ENGINE=InnoDB;

SET FOREIGN_KEY_CHECKS = 1;
