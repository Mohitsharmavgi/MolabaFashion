-- ============================================================================
-- Suvastra E-Commerce Platform — Seed Data
-- Run AFTER schema.sql
-- ============================================================================
-- NOTE: All brand names, product copy, and CMS content below are original
-- placeholder content written for this project — none of it is copied from
-- any third-party retailer. Seed users' password for ALL accounts is
-- "password" (BCrypt-hashed) — change immediately outside of local/dev use.
-- ============================================================================

USE suvastra_ecommerce;
SET FOREIGN_KEY_CHECKS = 0;

-- ----------------------------------------------------------------------------
-- Roles & Permissions
-- ----------------------------------------------------------------------------
INSERT INTO `roles` (`id`, `name`, `description`) VALUES
    (1, 'ADMIN',    'Full system access'),
    (2, 'CUSTOMER', 'Storefront shopper'),
    (3, 'EMPLOYEE', 'Limited back-office access (orders, inventory)'),
    (4, 'SELLER',   'Manages own catalog, inventory, and orders');

INSERT INTO `permissions` (`id`, `name`, `module`, `description`) VALUES
    (1,  'PRODUCT_VIEW',        'PRODUCT',      'View products'),
    (2,  'PRODUCT_CREATE',      'PRODUCT',      'Create products'),
    (3,  'PRODUCT_UPDATE',      'PRODUCT',      'Update products'),
    (4,  'PRODUCT_DELETE',      'PRODUCT',      'Delete products'),
    (5,  'CATEGORY_MANAGE',     'CATEGORY',     'Manage categories & subcategories'),
    (6,  'BRAND_MANAGE',        'BRAND',        'Manage brands'),
    (7,  'INVENTORY_MANAGE',    'INVENTORY',    'Manage stock levels'),
    (8,  'ORDER_VIEW',          'ORDER',        'View orders'),
    (9,  'ORDER_UPDATE',        'ORDER',        'Update order status'),
    (10, 'CUSTOMER_MANAGE',     'CUSTOMER',     'Manage customer accounts'),
    (11, 'COUPON_MANAGE',       'COUPON',       'Manage coupons'),
    (12, 'BANNER_MANAGE',       'BANNER',       'Manage homepage banners'),
    (13, 'REVIEW_MODERATE',     'REVIEW',       'Moderate customer reviews'),
    (14, 'REPORT_VIEW',         'REPORT',       'View sales & analytics reports'),
    (15, 'ROLE_MANAGE',         'SECURITY',     'Manage roles & permissions'),
    (16, 'USER_MANAGE',         'SECURITY',     'Manage admin/employee users'),
    (17, 'CMS_MANAGE',          'CMS',          'Manage CMS pages'),
    (18, 'EMAIL_TEMPLATE_MANAGE','CMS',         'Manage email templates'),
    (19, 'SETTINGS_MANAGE',     'SETTINGS',     'Manage system settings'),
    (20, 'NOTIFICATION_MANAGE', 'NOTIFICATION', 'Send/manage notifications');

INSERT INTO `role_permissions` (`role_id`, `permission_id`)
SELECT 1, `id` FROM `permissions`;

INSERT INTO `role_permissions` (`role_id`, `permission_id`) VALUES
    (3, 1), (3, 7), (3, 8), (3, 9), (3, 14);

INSERT INTO `role_permissions` (`role_id`, `permission_id`) VALUES
    (4, 1), (4, 2), (4, 3), (4, 4), (4, 7), (4, 8), (4, 9), (4, 14);

-- ----------------------------------------------------------------------------
-- Users  (all seed passwords = "password")
-- ----------------------------------------------------------------------------
INSERT INTO `users`
    (`id`, `first_name`, `last_name`, `email`, `phone`, `password_hash`, `role_id`, `gender`, `is_active`, `is_email_verified`, `is_phone_verified`)
VALUES
    (1, 'Admin',   'User',   'admin@suvastra.local',    '9000000001', '$2a$10$dXJ3SW6G7P50lGmMkkmwe.20cQQubK3.HZWzG3YB1tlRy.fqvM/BG', 1, 'UNDISCLOSED', 1, 1, 1),
    (2, 'Ops',     'Employee','employee@suvastra.local','9000000002', '$2a$10$dXJ3SW6G7P50lGmMkkmwe.20cQQubK3.HZWzG3YB1tlRy.fqvM/BG', 3, 'UNDISCLOSED', 1, 1, 1),
    (3, 'Anjali',  'Sharma', 'anjali.sharma@example.com','9800000001','$2a$10$dXJ3SW6G7P50lGmMkkmwe.20cQQubK3.HZWzG3YB1tlRy.fqvM/BG', 2, 'FEMALE', 1, 1, 1),
    (4, 'Rohan',   'Verma',  'rohan.verma@example.com', '9800000002', '$2a$10$dXJ3SW6G7P50lGmMkkmwe.20cQQubK3.HZWzG3YB1tlRy.fqvM/BG', 2, 'MALE', 1, 1, 0),
    (5, 'Priya',   'Nair',   'priya.nair@example.com',  '9800000003', '$2a$10$dXJ3SW6G7P50lGmMkkmwe.20cQQubK3.HZWzG3YB1tlRy.fqvM/BG', 2, 'FEMALE', 1, 0, 0);

INSERT INTO `addresses`
    (`id`, `user_id`, `full_name`, `phone`, `address_line1`, `address_line2`, `landmark`, `city`, `state`, `postal_code`, `country`, `address_type`, `is_default`)
VALUES
    (1, 3, 'Anjali Sharma', '9800000001', '221B, Lotus Residency', 'MG Road', 'Near City Mall', 'Pune', 'Maharashtra', '411001', 'India', 'BOTH', 1),
    (2, 4, 'Rohan Verma',   '9800000002', '14, Sunrise Apartments', 'Sector 21', 'Opp. Central Park', 'Gurugram', 'Haryana', '122001', 'India', 'BOTH', 1),
    (3, 5, 'Priya Nair',    '9800000003', '5/A, Palm Grove Society', NULL, 'Near Metro Station', 'Bengaluru', 'Karnataka', '560001', 'India', 'BOTH', 1);

-- ----------------------------------------------------------------------------
-- Brands (original placeholder brand names)
-- ----------------------------------------------------------------------------
INSERT INTO `brands` (`id`, `name`, `slug`, `logo_url`, `description`, `is_active`) VALUES
    (1, 'Aranya Loom',     'aranya-loom',     'https://picsum.photos/seed/suvastra-brand-1/300/300', 'Handcrafted ethnic weaves inspired by heritage textile traditions.', 1),
    (2, 'Chandani Threads','chandani-threads','https://picsum.photos/seed/suvastra-brand-2/300/300', 'Contemporary silhouettes with a festive edge.', 1),
    (3, 'Kesariya Weaves', 'kesariya-weaves', 'https://picsum.photos/seed/suvastra-brand-3/300/300', 'Premium fabrics with intricate embroidery work.', 1),
    (4, 'Panchhi Ethnic',  'panchhi-ethnic',  'https://picsum.photos/seed/suvastra-brand-4/300/300', 'Everyday ethnic wear for the modern wardrobe.', 1),
    (5, 'Rangrez Studio',  'rangrez-studio',  'https://picsum.photos/seed/suvastra-brand-5/300/300', 'Bold prints and colours for the festive season.', 1);

-- ----------------------------------------------------------------------------
-- Categories & Subcategories
-- ----------------------------------------------------------------------------
INSERT INTO `categories` (`id`, `name`, `slug`, `description`, `image_url`, `icon`, `display_order`, `is_active`) VALUES
    (1, 'Women', 'women', 'Ethnic wear for women', 'https://picsum.photos/seed/suvastra-category-women/600/600', 'woman', 1, 1),
    (2, 'Men',   'men',   'Ethnic wear for men', 'https://picsum.photos/seed/suvastra-category-men/600/600', 'man', 2, 1),
    (3, 'Kids',  'kids',  'Ethnic wear for kids', 'https://picsum.photos/seed/suvastra-category-kids/600/600', 'child_care', 3, 1);

INSERT INTO `subcategories` (`id`, `category_id`, `name`, `slug`, `description`, `image_url`, `display_order`, `is_active`) VALUES
    (1, 1, 'Kurtas',      'women-kurtas',      'Everyday and festive kurtas', 'https://picsum.photos/seed/suvastra-subcategory-1/600/600', 1, 1),
    (2, 1, 'Kurta Sets',  'women-kurta-sets',  'Coordinated kurta + bottom sets', 'https://picsum.photos/seed/suvastra-subcategory-2/600/600', 2, 1),
    (3, 1, 'Sarees',      'women-sarees',      'Traditional and contemporary sarees', 'https://picsum.photos/seed/suvastra-subcategory-3/600/600', 3, 1),
    (4, 1, 'Suits',       'women-suits',       'Salwar & churidar suit sets', 'https://picsum.photos/seed/suvastra-subcategory-4/600/600', 4, 1),
    (5, 1, 'Dresses',     'women-dresses',     'Indo-western fusion dresses', 'https://picsum.photos/seed/suvastra-subcategory-5/600/600', 5, 1),
    (6, 2, 'Kurtas',        'men-kurtas',        'Casual and festive kurtas', 'https://picsum.photos/seed/suvastra-subcategory-6/600/600', 1, 1),
    (7, 2, 'Nehru Jackets', 'men-nehru-jackets', 'Layering jackets for festive occasions', 'https://picsum.photos/seed/suvastra-subcategory-7/600/600', 2, 1),
    (8, 2, 'Sherwanis',     'men-sherwanis',     'Wedding & celebration sherwanis', 'https://picsum.photos/seed/suvastra-subcategory-8/600/600', 3, 1),
    (9, 2, 'Ethnic Sets',   'men-ethnic-sets',   'Kurta-pyjama coordinated sets', 'https://picsum.photos/seed/suvastra-subcategory-9/600/600', 4, 1),
    (10, 3, 'Girls Ethnic', 'kids-girls-ethnic', 'Ethnic wear for girls', 'https://picsum.photos/seed/suvastra-subcategory-10/600/600', 1, 1),
    (11, 3, 'Boys Ethnic',  'kids-boys-ethnic',  'Ethnic wear for boys', 'https://picsum.photos/seed/suvastra-subcategory-11/600/600', 2, 1);

-- ----------------------------------------------------------------------------
-- Products
-- ----------------------------------------------------------------------------
INSERT INTO `products`
    (`id`, `name`, `slug`, `description`, `short_description`, `category_id`, `subcategory_id`, `brand_id`, `gender`,
     `base_price`, `discount_percentage`, `gst_rate`, `sku`, `material`, `care_instructions`,
     `is_featured`, `is_trending`, `is_new_arrival`, `is_best_seller`, `is_festival_special`, `is_active`,
     `avg_rating`, `review_count`, `total_sold`, `meta_title`, `meta_description`)
VALUES
    (1, 'Saffron Bloom Embroidered Kurta', 'saffron-bloom-embroidered-kurta',
        'A hand-embroidered straight-cut kurta in breathable cotton blend, featuring floral thread work along the yoke and sleeves. Pairs beautifully with churidars or palazzos.',
        'Hand-embroidered straight-cut cotton kurta', 1, 1, 1, 'WOMEN',
        2499.00, 10.00, 5.00, 'SUV-WK-0001', 'Cotton Blend', 'Dry clean only',
        1, 1, 1, 0, 0, 1, 5.00, 1, 18, 'Saffron Bloom Embroidered Kurta | Suvastra', 'Hand-embroidered cotton kurta for women'),
    (2, 'Ivory Zari Border Saree', 'ivory-zari-border-saree',
        'A handloom-inspired saree in ivory with a woven zari border and a matching unstitched blouse piece. Ideal for festive and celebratory occasions.',
        'Handloom-inspired saree with zari border', 1, 3, 3, 'WOMEN',
        5999.00, 15.00, 5.00, 'SUV-WS-0002', 'Silk Blend', 'Dry clean only',
        1, 0, 0, 1, 1, 1, 4.00, 1, 26, 'Ivory Zari Border Saree | Suvastra', 'Festive handloom-inspired saree'),
    (3, 'Rani Pink Anarkali Kurta Set', 'rani-pink-anarkali-kurta-set',
        'A flared Anarkali-style kurta set in rani pink with delicate sequin detailing, paired with matching churidar and dupatta.',
        'Flared Anarkali kurta set with dupatta', 1, 2, 2, 'WOMEN',
        4299.00, 20.00, 5.00, 'SUV-WKS-0003', 'Georgette', 'Dry clean recommended',
        0, 1, 1, 0, 1, 1, 4.00, 1, 12, 'Rani Pink Anarkali Kurta Set | Suvastra', 'Festive Anarkali kurta set'),
    (4, 'Mint Green Chikankari Suit', 'mint-green-chikankari-suit',
        'A three-piece suit set featuring traditional chikankari hand embroidery on soft cotton fabric, complete with matching dupatta.',
        'Chikankari embroidered cotton suit set', 1, 4, 1, 'WOMEN',
        3499.00, 0.00, 5.00, 'SUV-WSU-0004', 'Cotton', 'Hand wash separately',
        0, 0, 1, 0, 0, 1, 0.00, 0, 3, 'Mint Green Chikankari Suit | Suvastra', 'Chikankari embroidered suit set'),
    (5, 'Indigo Fusion Wrap Dress', 'indigo-fusion-wrap-dress',
        'An indo-western wrap dress in indigo block-print fabric, designed for a relaxed silhouette with a modern twist on traditional prints.',
        'Indo-western block-print wrap dress', 1, 5, 4, 'WOMEN',
        2799.00, 5.00, 5.00, 'SUV-WD-0005', 'Rayon', 'Machine wash cold',
        1, 0, 0, 1, 0, 1, 4.00, 1, 21, 'Indigo Fusion Wrap Dress | Suvastra', 'Block-print indo-western wrap dress'),
    (6, 'Charcoal Grey Nehru Jacket', 'charcoal-grey-nehru-jacket',
        'A tailored Nehru jacket in charcoal grey with subtle self-textured fabric — a versatile layering piece for festive and formal occasions.',
        'Tailored self-textured Nehru jacket', 2, 7, 4, 'MEN',
        2199.00, 10.00, 5.00, 'SUV-MNJ-0006', 'Polyester Blend', 'Dry clean only',
        1, 1, 0, 0, 0, 1, 4.00, 1, 15, 'Charcoal Grey Nehru Jacket | Suvastra', 'Tailored Nehru jacket for men'),
    (7, 'Royal Blue Silk Kurta', 'royal-blue-silk-kurta',
        'A classic straight-fit kurta in royal blue silk-blend fabric with a mandarin collar, perfect for festive gatherings.',
        'Silk-blend straight-fit kurta', 2, 6, 3, 'MEN',
        1899.00, 0.00, 5.00, 'SUV-MK-0007', 'Silk Blend', 'Dry clean only',
        0, 1, 1, 0, 1, 1, 0.00, 0, 9, 'Royal Blue Silk Kurta | Suvastra', 'Festive silk-blend kurta for men'),
    (8, 'Maroon Wedding Sherwani', 'maroon-wedding-sherwani',
        'An opulent sherwani in maroon with gold thread embroidery, tailored for a regal fit — designed for weddings and grand celebrations.',
        'Embroidered wedding sherwani', 2, 8, 5, 'MEN',
        8999.00, 12.00, 5.00, 'SUV-MSH-0008', 'Jacquard Silk', 'Dry clean only',
        1, 0, 0, 1, 1, 1, 5.00, 1, 7, 'Maroon Wedding Sherwani | Suvastra', 'Premium embroidered wedding sherwani'),
    (9, 'Beige Kurta-Pyjama Set', 'beige-kurta-pyjama-set',
        'A comfortable everyday kurta-pyjama set in beige cotton, featuring minimal detailing for a clean, versatile look.',
        'Cotton kurta-pyjama co-ord set', 2, 9, 4, 'MEN',
        1699.00, 8.00, 5.00, 'SUV-MES-0009', 'Cotton', 'Machine wash cold',
        0, 0, 1, 1, 0, 1, 4.00, 1, 30, 'Beige Kurta-Pyjama Set | Suvastra', 'Everyday cotton kurta-pyjama set'),
    (10, 'Sunshine Yellow Girls Lehenga', 'sunshine-yellow-girls-lehenga',
        'A festive lehenga choli set for girls in sunshine yellow with mirror-work detailing on the blouse and flared skirt.',
        'Mirror-work lehenga choli for girls', 3, 10, 2, 'KIDS',
        1999.00, 10.00, 5.00, 'SUV-KG-0010', 'Silk Blend', 'Dry clean only',
        1, 1, 1, 0, 1, 1, 5.00, 1, 11, 'Sunshine Yellow Girls Lehenga | Suvastra', 'Festive lehenga for girls'),
    (11, 'Powder Blue Boys Kurta Set', 'powder-blue-boys-kurta-set',
        'A dapper kurta-pyjama set for boys in powder blue cotton silk, finished with delicate button detailing.',
        'Cotton silk kurta set for boys', 3, 11, 1, 'KIDS',
        1499.00, 0.00, 5.00, 'SUV-KB-0011', 'Cotton Silk', 'Dry clean recommended',
        0, 0, 1, 0, 0, 1, 0.00, 0, 5, 'Powder Blue Boys Kurta Set | Suvastra', 'Festive kurta set for boys'),
    (12, 'Coral Printed Georgette Kurti', 'coral-printed-georgette-kurti',
        'A lightweight A-line kurti in coral georgette with an all-over floral print, designed for everyday festive wear.',
        'A-line printed georgette kurti', 1, 1, 5, 'WOMEN',
        1299.00, 25.00, 5.00, 'SUV-WK-0012', 'Georgette', 'Dry clean only',
        0, 1, 0, 1, 0, 1, 4.00, 1, 34, 'Coral Printed Georgette Kurti | Suvastra', 'Printed georgette kurti for women');

INSERT INTO `product_tags` (`product_id`, `tag`) VALUES
    (1, 'embroidered'), (1, 'cotton'), (1, 'festive'),
    (2, 'saree'), (2, 'handloom'), (2, 'festive'),
    (3, 'anarkali'), (3, 'sequin'),
    (5, 'indo-western'), (5, 'block-print'),
    (8, 'wedding'), (8, 'premium'),
    (10, 'kids'), (10, 'mirror-work');

-- ----------------------------------------------------------------------------
-- Product Variants + Inventory + Images
-- ----------------------------------------------------------------------------
INSERT INTO `product_variants` (`id`, `product_id`, `color`, `color_hex`, `size`, `sku`, `is_active`) VALUES
    (1, 1, 'Saffron', '#F4A522', 'S', 'SUV-WK-0001-SAF-S', 1),
    (2, 1, 'Saffron', '#F4A522', 'M', 'SUV-WK-0001-SAF-M', 1),
    (3, 1, 'Saffron', '#F4A522', 'L', 'SUV-WK-0001-SAF-L', 1),
    (4, 2, 'Ivory', '#F5F0E6', 'Free Size', 'SUV-WS-0002-IVR-FS', 1),
    (5, 3, 'Rani Pink', '#D6336C', 'S', 'SUV-WKS-0003-RNP-S', 1),
    (6, 3, 'Rani Pink', '#D6336C', 'M', 'SUV-WKS-0003-RNP-M', 1),
    (7, 4, 'Mint Green', '#A8D5BA', 'M', 'SUV-WSU-0004-MNT-M', 1),
    (8, 4, 'Mint Green', '#A8D5BA', 'L', 'SUV-WSU-0004-MNT-L', 1),
    (9, 5, 'Indigo', '#3B4C99', 'S', 'SUV-WD-0005-IND-S', 1),
    (10, 5, 'Indigo', '#3B4C99', 'M', 'SUV-WD-0005-IND-M', 1),
    (11, 6, 'Charcoal Grey', '#3A3A3A', 'M', 'SUV-MNJ-0006-CHR-M', 1),
    (12, 6, 'Charcoal Grey', '#3A3A3A', 'L', 'SUV-MNJ-0006-CHR-L', 1),
    (13, 7, 'Royal Blue', '#1E3A8A', 'M', 'SUV-MK-0007-RYB-M', 1),
    (14, 7, 'Royal Blue', '#1E3A8A', 'L', 'SUV-MK-0007-RYB-L', 1),
    (15, 8, 'Maroon', '#7A1F2B', 'M', 'SUV-MSH-0008-MRN-M', 1),
    (16, 8, 'Maroon', '#7A1F2B', 'L', 'SUV-MSH-0008-MRN-L', 1),
    (17, 9, 'Beige', '#E8DCC8', 'M', 'SUV-MES-0009-BEI-M', 1),
    (18, 9, 'Beige', '#E8DCC8', 'L', 'SUV-MES-0009-BEI-L', 1),
    (19, 10, 'Sunshine Yellow', '#F6C90E', '6-7Y', 'SUV-KG-0010-SUN-6Y', 1),
    (20, 10, 'Sunshine Yellow', '#F6C90E', '8-9Y', 'SUV-KG-0010-SUN-8Y', 1),
    (21, 11, 'Powder Blue', '#A9C6E8', '4-5Y', 'SUV-KB-0011-PWB-4Y', 1),
    (22, 11, 'Powder Blue', '#A9C6E8', '6-7Y', 'SUV-KB-0011-PWB-6Y', 1),
    (23, 12, 'Coral', '#FF6F61', 'S', 'SUV-WK-0012-COR-S', 1),
    (24, 12, 'Coral', '#FF6F61', 'M', 'SUV-WK-0012-COR-M', 1);

INSERT INTO `inventory` (`product_variant_id`, `quantity`, `reserved_quantity`, `reorder_level`, `warehouse_location`) VALUES
    (1, 25, 0, 5, 'WH-PUNE-A1'), (2, 30, 0, 5, 'WH-PUNE-A1'), (3, 18, 0, 5, 'WH-PUNE-A1'),
    (4, 12, 0, 3, 'WH-PUNE-A2'),
    (5, 20, 0, 5, 'WH-PUNE-A1'), (6, 15, 0, 5, 'WH-PUNE-A1'),
    (7, 22, 0, 5, 'WH-PUNE-A2'), (8, 4, 0, 5, 'WH-PUNE-A2'),
    (9, 28, 0, 5, 'WH-PUNE-A2'), (10, 26, 0, 5, 'WH-PUNE-A2'),
    (11, 16, 0, 5, 'WH-DELHI-B1'), (12, 14, 0, 5, 'WH-DELHI-B1'),
    (13, 20, 0, 5, 'WH-DELHI-B1'), (14, 19, 0, 5, 'WH-DELHI-B1'),
    (15, 8, 0, 2, 'WH-DELHI-B2'), (16, 6, 0, 2, 'WH-DELHI-B2'),
    (17, 35, 0, 8, 'WH-DELHI-B2'), (18, 30, 0, 8, 'WH-DELHI-B2'),
    (19, 17, 0, 4, 'WH-PUNE-A3'), (20, 14, 0, 4, 'WH-PUNE-A3'),
    (21, 20, 0, 4, 'WH-PUNE-A3'), (22, 3, 0, 4, 'WH-PUNE-A3'),
    (23, 40, 0, 10, 'WH-PUNE-A1'), (24, 32, 0, 10, 'WH-PUNE-A1');

INSERT INTO `product_images` (`product_id`, `image_url`, `alt_text`, `display_order`, `is_primary`) VALUES
    (1, 'https://picsum.photos/seed/suvastra-product-1/700/900', 'Saffron Bloom Embroidered Kurta front view', 1, 1),
    (1, 'https://picsum.photos/seed/suvastra-product-1-alt/700/900', 'Saffron Bloom Embroidered Kurta back view', 2, 0),
    (2, 'https://picsum.photos/seed/suvastra-product-2/700/900', 'Ivory Zari Border Saree draped view', 1, 1),
    (3, 'https://picsum.photos/seed/suvastra-product-3/700/900', 'Rani Pink Anarkali Kurta Set', 1, 1),
    (4, 'https://picsum.photos/seed/suvastra-product-4/700/900', 'Mint Green Chikankari Suit', 1, 1),
    (5, 'https://picsum.photos/seed/suvastra-product-5/700/900', 'Indigo Fusion Wrap Dress', 1, 1),
    (6, 'https://picsum.photos/seed/suvastra-product-6/700/900', 'Charcoal Grey Nehru Jacket', 1, 1),
    (7, 'https://picsum.photos/seed/suvastra-product-7/700/900', 'Royal Blue Silk Kurta', 1, 1),
    (8, 'https://picsum.photos/seed/suvastra-product-8/700/900', 'Maroon Wedding Sherwani', 1, 1),
    (9, 'https://picsum.photos/seed/suvastra-product-9/700/900', 'Beige Kurta-Pyjama Set', 1, 1),
    (10, 'https://picsum.photos/seed/suvastra-product-10/700/900', 'Sunshine Yellow Girls Lehenga', 1, 1),
    (11, 'https://picsum.photos/seed/suvastra-product-11/700/900', 'Powder Blue Boys Kurta Set', 1, 1),
    (12, 'https://picsum.photos/seed/suvastra-product-12/700/900', 'Coral Printed Georgette Kurti', 1, 1);

-- ----------------------------------------------------------------------------
-- Coupons
-- ----------------------------------------------------------------------------
INSERT INTO `coupons`
    (`id`, `code`, `description`, `discount_type`, `discount_value`, `min_order_amount`, `max_discount_amount`, `usage_limit`, `per_user_limit`, `valid_from`, `valid_to`, `is_active`)
VALUES
    (1, 'WELCOME10', 'Flat 10% off on your first order', 'PERCENTAGE', 10.00, 999.00, 500.00, 1000, 1, '2026-01-01 00:00:00', '2026-12-31 23:59:59', 1),
    (2, 'FEST500',   'Flat ₹500 off on orders above ₹2999 — festive special', 'FLAT', 500.00, 2999.00, NULL, 500, 2, '2026-01-01 00:00:00', '2026-12-31 23:59:59', 1);

-- ----------------------------------------------------------------------------
-- CMS Pages (original content)
-- ----------------------------------------------------------------------------
INSERT INTO `cms_pages` (`slug`, `title`, `content`, `is_published`) VALUES
    ('about-us', 'About Suvastra',
     '<h2>Our Story</h2><p>Suvastra was founded with a simple idea: ethnic fashion should feel both rooted in tradition and effortless to wear every day. We work with weaving clusters and small-batch ateliers to bring hand-embroidered kurtas, sarees, and festive sets to your wardrobe.</p><p>Every piece on Suvastra is quality-checked and curated for comfort, durability, and craftsmanship.</p>', 1),
    ('faq', 'Frequently Asked Questions',
     '<h3>How do I track my order?</h3><p>Visit the Track Order page and enter your order number and registered mobile number.</p><h3>What is your return window?</h3><p>Most items can be returned within 7 days of delivery, unused and with original tags.</p><h3>Do you offer Cash on Delivery?</h3><p>Yes, COD is available for most pin codes across India.</p>', 1),
    ('privacy-policy', 'Privacy Policy',
     '<p>Suvastra respects your privacy. We collect only the information necessary to process your orders, personalize your shopping experience, and communicate order updates. We do not sell your personal data to third parties. Payment information is processed securely through PCI-DSS compliant gateways and is never stored on our servers.</p>', 1),
    ('terms-conditions', 'Terms & Conditions',
     '<p>By using the Suvastra website, you agree to purchase products for personal, non-commercial use. Prices and availability are subject to change without notice. All content, including product photography and descriptions, is the property of Suvastra unless otherwise noted.</p>', 1),
    ('return-policy', 'Return & Exchange Policy',
     '<p>Items may be returned within 7 days of delivery if unused, unwashed, and with original tags and packaging intact. Refunds are processed to the original payment method within 5-7 business days of the returned item passing quality check. Exchanges are subject to stock availability.</p>', 1);

-- ----------------------------------------------------------------------------
-- Email Templates
-- ----------------------------------------------------------------------------
INSERT INTO `email_templates` (`code`, `subject`, `body_html`, `is_active`) VALUES
    ('WELCOME_EMAIL', 'Welcome to Suvastra!',
     '<p>Hi {{firstName}},</p><p>Welcome to Suvastra — we are thrilled to have you. Explore our latest ethnic collections curated just for you.</p>', 1),
    ('OTP_VERIFICATION', 'Your Suvastra verification code',
     '<p>Your one-time verification code is <strong>{{otp}}</strong>. It expires in 10 minutes. Do not share this code with anyone.</p>', 1),
    ('ORDER_CONFIRMATION', 'Your Suvastra order #{{orderNumber}} is confirmed',
     '<p>Hi {{firstName}},</p><p>Thank you for your order <strong>#{{orderNumber}}</strong>. Your total is ₹{{grandTotal}}. We will notify you once it ships.</p>', 1),
    ('ORDER_SHIPPED', 'Your Suvastra order #{{orderNumber}} has shipped',
     '<p>Hi {{firstName}},</p><p>Your order <strong>#{{orderNumber}}</strong> has shipped via {{courierName}}. Tracking number: {{trackingNumber}}.</p>', 1),
    ('PASSWORD_RESET', 'Reset your Suvastra password',
     '<p>Hi {{firstName}},</p><p>Use the code <strong>{{otp}}</strong> to reset your password. If you did not request this, please ignore this email.</p>', 1);

-- ----------------------------------------------------------------------------
-- Settings
-- ----------------------------------------------------------------------------
INSERT INTO `settings` (`setting_key`, `setting_value`, `description`) VALUES
    ('SITE_NAME', 'Suvastra', 'Public brand/site name'),
    ('SUPPORT_EMAIL', 'support@suvastra.local', 'Customer support email'),
    ('SUPPORT_PHONE', '+91-1800-123-4567', 'Customer support phone number'),
    ('DEFAULT_GST_RATE', '5.00', 'Fallback GST percentage when a product does not define one'),
    ('FREE_SHIPPING_THRESHOLD', '1999.00', 'Minimum order subtotal for free shipping'),
    ('DEFAULT_SHIPPING_CHARGE', '99.00', 'Flat shipping charge below the free-shipping threshold'),
    ('CURRENCY', 'INR', 'Store currency code');

-- ----------------------------------------------------------------------------
-- Banners
-- ----------------------------------------------------------------------------
INSERT INTO `banners` (`title`, `subtitle`, `image_url`, `link_url`, `position`, `display_order`, `is_active`) VALUES
    ('The Festive Edit', 'Hand-embroidered pieces for the celebration season', 'https://picsum.photos/seed/suvastra-banner-1/1600/600', '/collections/festive', 'HERO_SLIDER', 1, 1),
    ('New Season, New Weaves', 'Fresh arrivals across kurtas, sarees & sets', 'https://picsum.photos/seed/suvastra-banner-2/1600/600', '/new-arrivals', 'HERO_SLIDER', 2, 1),
    ('Everyday Ethnic', 'Comfortable co-ords for daily wear', 'https://picsum.photos/seed/suvastra-banner-3/1600/600', '/shop', 'HERO_SLIDER', 3, 1),
    ('Wedding Season Specials', 'Curated sherwanis & lehengas', 'https://picsum.photos/seed/suvastra-banner-4/1600/600', '/collections/wedding', 'FESTIVAL_COLLECTION', 1, 1);

-- ----------------------------------------------------------------------------
-- Carts & Wishlist samples
-- ----------------------------------------------------------------------------
INSERT INTO `carts` (`id`, `user_id`) VALUES (1, 3), (2, 4), (3, 5);

INSERT INTO `cart_items` (`cart_id`, `product_variant_id`, `quantity`) VALUES
    (1, 2, 1),
    (2, 13, 2);

INSERT INTO `wishlists` (`user_id`, `product_id`) VALUES
    (3, 2), (3, 5), (4, 8), (5, 10);

-- ----------------------------------------------------------------------------
-- Sample Order + Payment + Review
-- ----------------------------------------------------------------------------
INSERT INTO `orders`
    (`id`, `order_number`, `user_id`, `shipping_address_id`, `billing_address_id`, `coupon_id`,
     `subtotal`, `discount_amount`, `shipping_charge`, `gst_amount`, `grand_total`,
     `payment_method`, `payment_status`, `order_status`, `tracking_number`, `courier_name`, `placed_at`, `delivered_at`)
VALUES
    (1, 'SUV20260115000001', 3, 1, 1, 1,
     2499.00, 249.90, 0.00, 112.46, 2361.56,
     'UPI', 'PAID', 'DELIVERED', 'TRK1234567890', 'BlueDart', '2026-01-15 10:30:00', '2026-01-19 16:45:00');

INSERT INTO `order_items`
    (`id`, `order_id`, `product_id`, `product_variant_id`, `product_name_snapshot`, `sku_snapshot`, `color`, `size`,
     `unit_price`, `quantity`, `gst_rate`, `gst_amount`, `line_total`, `item_status`)
VALUES
    (1, 1, 1, 2, 'Saffron Bloom Embroidered Kurta', 'SUV-WK-0001-SAF-M', 'Saffron', 'M',
     2499.00, 1, 5.00, 112.46, 2361.56, 'ACTIVE');

INSERT INTO `order_status_history` (`order_id`, `status`, `remarks`) VALUES
    (1, 'PLACED', 'Order placed by customer'),
    (1, 'CONFIRMED', 'Payment received'),
    (1, 'SHIPPED', 'Handed over to courier partner'),
    (1, 'DELIVERED', 'Delivered to customer');

INSERT INTO `payments`
    (`order_id`, `payment_gateway`, `gateway_order_id`, `gateway_payment_id`, `gateway_signature`, `amount`, `currency`, `status`, `payment_method`, `paid_at`)
VALUES
    (1, 'RAZORPAY', 'order_sandbox_0001', 'pay_sandbox_0001', 'sandbox_signature_0001', 2361.56, 'INR', 'SUCCESS', 'UPI', '2026-01-15 10:32:00');

INSERT INTO `coupon_usages` (`coupon_id`, `user_id`, `order_id`) VALUES (1, 3, 1);

INSERT INTO `reviews` (`product_id`, `user_id`, `order_item_id`, `rating`, `title`, `comment`, `is_verified_purchase`, `like_count`) VALUES
    (1, 3, 1, 5, 'Beautiful embroidery', 'The fabric quality and embroidery work exceeded my expectations. Fits true to size.', 1, 3),
    (2, 4, NULL, 4, 'Elegant saree', 'Lovely drape and the zari border looks premium in person.', 0, 1),
    (3, 5, NULL, 4, 'Great for festive occasions', 'Wore this for a family function, got a lot of compliments.', 0, 0),
    (5, 3, NULL, 4, 'Comfortable fusion wear', 'Good quality fabric, true to size, colour is vibrant.', 0, 1),
    (6, 4, NULL, 4, 'Sharp fit', 'Fits well and the fabric texture looks premium.', 0, 0),
    (8, 5, NULL, 5, 'Perfect for my wedding function', 'The embroidery and fit were exactly as shown. Highly recommend.', 0, 2),
    (9, 3, NULL, 4, 'Comfortable daily wear', 'Good for everyday festive use, soft cotton fabric.', 0, 0),
    (10, 4, NULL, 5, 'My daughter loved it', 'Mirror work is gorgeous and true to the pictures.', 0, 1),
    (12, 5, NULL, 4, 'Good value', 'Lightweight and comfortable for the price point.', 0, 0);

-- ----------------------------------------------------------------------------
-- Notifications
-- ----------------------------------------------------------------------------
INSERT INTO `notifications` (`user_id`, `title`, `message`, `type`, `channel`, `is_read`, `reference_type`, `reference_id`) VALUES
    (3, 'Order Delivered', 'Your order #SUV20260115000001 has been delivered.', 'ORDER', 'IN_APP', 0, 'ORDER', 1),
    (3, 'Welcome to Suvastra', 'Thanks for joining Suvastra! Enjoy 10% off your first order with WELCOME10.', 'ACCOUNT', 'IN_APP', 1, NULL, NULL),
    (4, 'Item back in stock', 'Maroon Wedding Sherwani is back in stock in your size.', 'WISHLIST', 'IN_APP', 0, 'PRODUCT', 8),
    (5, 'Festive Sale Live Now', 'Up to 25% off on the Festive Edit collection.', 'OFFER', 'IN_APP', 0, NULL, NULL);

SET FOREIGN_KEY_CHECKS = 1;
