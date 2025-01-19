/*!999999\- enable the sandbox mode */ 
-- MariaDB dump 10.19  Distrib 10.11.8-MariaDB, for debian-linux-gnu (x86_64)
--
-- Host: localhost    Database: v1
-- ------------------------------------------------------
-- Server version	10.11.8-MariaDB-0ubuntu0.24.04.1

/*!40101 SET @OLD_CHARACTER_SET_CLIENT=@@CHARACTER_SET_CLIENT */;
/*!40101 SET @OLD_CHARACTER_SET_RESULTS=@@CHARACTER_SET_RESULTS */;
/*!40101 SET @OLD_COLLATION_CONNECTION=@@COLLATION_CONNECTION */;
/*!40101 SET NAMES utf8mb4 */;
/*!40103 SET @OLD_TIME_ZONE=@@TIME_ZONE */;
/*!40103 SET TIME_ZONE='+00:00' */;
/*!40014 SET @OLD_UNIQUE_CHECKS=@@UNIQUE_CHECKS, UNIQUE_CHECKS=0 */;
/*!40014 SET @OLD_FOREIGN_KEY_CHECKS=@@FOREIGN_KEY_CHECKS, FOREIGN_KEY_CHECKS=0 */;
/*!40101 SET @OLD_SQL_MODE=@@SQL_MODE, SQL_MODE='NO_AUTO_VALUE_ON_ZERO' */;
/*!40111 SET @OLD_SQL_NOTES=@@SQL_NOTES, SQL_NOTES=0 */;

--
-- Table structure for table `brands`
--

DROP TABLE IF EXISTS `brands`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!40101 SET character_set_client = utf8 */;
CREATE TABLE `brands` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `name` varchar(255) NOT NULL,
  `description` text DEFAULT NULL,
  `is_deleted` tinyint(1) NOT NULL DEFAULT 0,
  `created_at` datetime NOT NULL,
  `updated_at` datetime NOT NULL,
  PRIMARY KEY (`id`)
) ENGINE=InnoDB AUTO_INCREMENT=3 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `brands`
--

LOCK TABLES `brands` WRITE;
/*!40000 ALTER TABLE `brands` DISABLE KEYS */;
INSERT INTO `brands` VALUES
(1,'Adil','test',0,'2024-12-16 17:34:21','2024-12-30 17:09:07');
/*!40000 ALTER TABLE `brands` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `categories`
--

DROP TABLE IF EXISTS `categories`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!40101 SET character_set_client = utf8 */;
CREATE TABLE `categories` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `name` varchar(255) NOT NULL,
  `description` text DEFAULT NULL,
  `is_deleted` tinyint(1) NOT NULL DEFAULT 0,
  `created_at` datetime NOT NULL,
  `updated_at` datetime NOT NULL,
  PRIMARY KEY (`id`)
) ENGINE=InnoDB AUTO_INCREMENT=12 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `categories`
--

LOCK TABLES `categories` WRITE;
/*!40000 ALTER TABLE `categories` DISABLE KEYS */;
INSERT INTO `categories` VALUES
(5,'test',NULL,0,'2024-12-15 17:34:32','2024-12-15 17:34:32'),
(10,'Electronics',NULL,0,'2024-12-30 17:22:21','2024-12-30 17:22:21'),
(11,'Food & Beverage',NULL,0,'2025-01-03 17:26:53','2025-01-03 17:26:53');
/*!40000 ALTER TABLE `categories` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `currencies`
--

DROP TABLE IF EXISTS `currencies`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!40101 SET character_set_client = utf8 */;
CREATE TABLE `currencies` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `code` varchar(3) NOT NULL,
  `name` varchar(70) NOT NULL,
  `symbol` varchar(10) NOT NULL,
  `is_deleted` tinyint(1) NOT NULL DEFAULT 0,
  `created_at` datetime NOT NULL,
  `updated_at` datetime NOT NULL,
  PRIMARY KEY (`id`),
  UNIQUE KEY `code` (`code`),
  UNIQUE KEY `name` (`name`),
  UNIQUE KEY `symbol` (`symbol`)
) ENGINE=InnoDB AUTO_INCREMENT=4 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `currencies`
--

LOCK TABLES `currencies` WRITE;
/*!40000 ALTER TABLE `currencies` DISABLE KEYS */;
INSERT INTO `currencies` VALUES
(1,'LAK','Lao Kip','₭',0,'2024-10-12 15:20:56','2024-10-12 15:26:31'),
(2,'THB','Thai Baht','฿',0,'2024-10-12 15:22:25','2024-10-12 15:22:25'),
(3,'USD','US Dollar','$',0,'2024-10-12 15:22:25','2024-10-12 15:22:25');
/*!40000 ALTER TABLE `currencies` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `galleries`
--

DROP TABLE IF EXISTS `galleries`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!40101 SET character_set_client = utf8 */;
CREATE TABLE `galleries` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `related_id` bigint(20) NOT NULL,
  `title` varchar(255) NOT NULL,
  `description` text DEFAULT NULL,
  `image_path` varchar(255) NOT NULL,
  `created_at` datetime NOT NULL,
  `updated_at` datetime NOT NULL,
  PRIMARY KEY (`id`),
  UNIQUE KEY `image_path` (`image_path`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `galleries`
--

LOCK TABLES `galleries` WRITE;
/*!40000 ALTER TABLE `galleries` DISABLE KEYS */;
/*!40000 ALTER TABLE `galleries` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `menus`
--

DROP TABLE IF EXISTS `menus`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!40101 SET character_set_client = utf8 */;
CREATE TABLE `menus` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `icon` varchar(255) DEFAULT NULL,
  `order_number` int(11) NOT NULL,
  `title` varchar(255) NOT NULL,
  `url` varchar(255) DEFAULT NULL,
  `parent_id` bigint(20) DEFAULT NULL,
  `role_id` bigint(20) DEFAULT NULL,
  `is_deleted` tinyint(1) NOT NULL DEFAULT 0,
  `created_at` datetime NOT NULL,
  `updated_at` datetime NOT NULL,
  PRIMARY KEY (`id`),
  UNIQUE KEY `icon` (`icon`),
  UNIQUE KEY `url` (`url`),
  KEY `parent_id` (`parent_id`),
  KEY `role_id` (`role_id`),
  CONSTRAINT `menus_ibfk_1` FOREIGN KEY (`parent_id`) REFERENCES `menus` (`id`) ON DELETE SET NULL,
  CONSTRAINT `menus_ibfk_2` FOREIGN KEY (`role_id`) REFERENCES `roles` (`id`) ON DELETE SET NULL
) ENGINE=InnoDB AUTO_INCREMENT=46 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `menus`
--

LOCK TABLES `menus` WRITE;
/*!40000 ALTER TABLE `menus` DISABLE KEYS */;
INSERT INTO `menus` VALUES
(7,'ph:sidebar-fill',989,'Menus','/management/menus',NULL,1,0,'2024-10-15 02:57:53','2024-12-29 04:05:15'),
(12,'mingcute:user-4-fill',999,'Users','/management/users',NULL,NULL,0,'2024-10-15 03:13:33','2024-12-29 04:05:00'),
(27,'oui:app-users-roles',989,'Roles','/management/roles',NULL,3,0,'2024-11-04 14:48:25','2024-12-29 03:46:55'),
(33,'basil:bag-solid',979,'Brands','/management/brands',NULL,NULL,0,'2024-12-29 03:44:16','2024-12-29 03:47:16'),
(34,'bi:boxes',969,'Categories','/management/categories',NULL,NULL,0,'2024-12-29 03:46:34','2024-12-29 03:47:23'),
(35,'fluent:box-multiple-20-regular',959,'Types','/management/types',NULL,NULL,0,'2024-12-29 03:49:32','2024-12-29 03:49:32'),
(36,'icon-park-outline:weight',949,'Sizes','/management/sizes',NULL,NULL,0,'2024-12-29 03:51:55','2024-12-29 03:51:55'),
(39,'solar:shop-bold',988,'Shops','/management/shops',NULL,NULL,0,'2024-12-29 03:52:57','2024-12-29 03:52:57'),
(40,'ri:product-hunt-fill',939,'Product-group','',NULL,NULL,0,'2024-12-29 03:56:32','2024-12-29 03:57:57'),
(41,'fluent-mdl2:product-variant',99,'Products','/management/products',40,NULL,0,'2024-12-29 03:58:27','2024-12-29 03:58:27'),
(42,'system-uicons:box-open',89,'Stocks','/management/stocks',40,NULL,0,'2024-12-29 03:59:53','2024-12-29 03:59:53'),
(43,'lsicon:order-filled',1099,'Orders','/orders',NULL,NULL,0,'2025-01-03 16:24:58','2025-01-03 16:24:58'),
(44,'ic:round-dashboard',1199,'Dashboard','/dashboard',NULL,NULL,0,'2025-01-11 19:29:47','2025-01-11 19:29:47'),
(45,'mingcute:list-search-fill',1098,'Order details','/management/order-details',NULL,NULL,0,'2025-01-18 12:26:31','2025-01-18 12:26:31');
/*!40000 ALTER TABLE `menus` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `order_details`
--

DROP TABLE IF EXISTS `order_details`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!40101 SET character_set_client = utf8 */;
CREATE TABLE `order_details` (
  `order_id` bigint(20) NOT NULL,
  `product_stock_id` bigint(20) NOT NULL,
  `quantity` int(11) NOT NULL,
  `latest_stock` int(11) NOT NULL,
  `price` decimal(15,2) NOT NULL,
  PRIMARY KEY (`order_id`,`product_stock_id`),
  KEY `product_stock_id` (`product_stock_id`),
  CONSTRAINT `order_details_ibfk_1` FOREIGN KEY (`order_id`) REFERENCES `orders` (`id`) ON DELETE CASCADE,
  CONSTRAINT `order_details_ibfk_2` FOREIGN KEY (`product_stock_id`) REFERENCES `product_stocks` (`id`) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `order_details`
--

LOCK TABLES `order_details` WRITE;
/*!40000 ALTER TABLE `order_details` DISABLE KEYS */;
INSERT INTO `order_details` VALUES
(8,1,3,97,150000.00),
(9,1,3,94,150000.00),
(10,1,3,91,150000.00),
(11,4,2,1000,45000.00),
(11,5,2,1000,45000.00),
(11,8,1,1000,48000.00),
(11,10,10,1000,35000.00),
(12,3,5,1000,50000.00),
(12,5,1,998,45000.00),
(12,8,5,999,48000.00),
(12,10,1,990,35000.00),
(13,3,1,995,50000.00),
(13,7,10,1000,55000.00),
(13,10,4,989,35000.00),
(13,11,1,1000,170000.00),
(14,3,1,994,50000.00),
(14,6,1,1000,45000.00),
(14,9,6,1000,150000.00),
(14,11,1,999,170000.00),
(15,3,1,993,50000.00),
(15,4,9,998,45000.00),
(15,6,1,999,45000.00),
(16,4,1,989,45000.00),
(16,5,3,997,45000.00),
(16,6,1,998,45000.00),
(17,3,1,992,50000.00),
(17,5,3,994,45000.00),
(17,7,1,990,55000.00),
(17,9,1,994,150000.00),
(17,11,1,998,170000.00),
(18,6,1,997,45000.00),
(19,9,2,993,150000.00),
(19,10,3,985,35000.00),
(20,4,1,988,45000.00),
(20,10,100,982,35000.00),
(21,4,2,987,45000.00),
(21,12,3,1000,150000.00),
(22,12,3,997,150000.00),
(23,3,3,991,50000.00),
(23,7,4,989,55000.00),
(24,6,1,996,45000.00),
(24,10,1,882,35000.00),
(24,11,1,997,170000.00),
(24,12,1,994,150000.00),
(25,5,1,991,45000.00),
(26,3,1,988,50000.00),
(27,10,1,881,35000.00),
(28,3,1,987,50000.00),
(28,4,1,985,45000.00),
(28,6,1,995,45000.00),
(29,4,3,984,45000.00),
(30,3,1,986,50000.00),
(30,4,1,981,45000.00),
(30,5,1,990,45000.00),
(31,8,1,994,48000.00),
(31,11,1,996,170000.00),
(32,6,1,994,45000.00),
(32,9,1,991,150000.00);
/*!40000 ALTER TABLE `order_details` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `orders`
--

DROP TABLE IF EXISTS `orders`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!40101 SET character_set_client = utf8 */;
CREATE TABLE `orders` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `order_ref` varchar(255) NOT NULL,
  `total_price` decimal(15,2) NOT NULL,
  `description` text DEFAULT NULL,
  `status` enum('PENDING','SUCCESS','FAILED','DEFERRED') NOT NULL,
  `payment_type` enum('CASH','CREDIT_CARD','BANK_TRANSFER') DEFAULT NULL,
  `received_amount` decimal(15,2) DEFAULT NULL,
  `operated_at` datetime DEFAULT NULL,
  `is_deleted` tinyint(1) NOT NULL DEFAULT 0,
  `operated_id` bigint(20) DEFAULT NULL,
  `customer_id` bigint(20) DEFAULT NULL,
  `vat_id` bigint(20) DEFAULT NULL,
  `created_at` datetime NOT NULL,
  `updated_at` datetime NOT NULL,
  `total_price_with_vat` decimal(15,2) DEFAULT NULL,
  PRIMARY KEY (`id`),
  UNIQUE KEY `order_ref` (`order_ref`),
  KEY `operated_id` (`operated_id`),
  KEY `customer_id` (`customer_id`),
  KEY `vat_id` (`vat_id`),
  CONSTRAINT `orders_ibfk_1` FOREIGN KEY (`operated_id`) REFERENCES `users` (`id`),
  CONSTRAINT `orders_ibfk_2` FOREIGN KEY (`customer_id`) REFERENCES `users` (`id`),
  CONSTRAINT `orders_ibfk_3` FOREIGN KEY (`vat_id`) REFERENCES `vats` (`id`)
) ENGINE=InnoDB AUTO_INCREMENT=33 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `orders`
--

LOCK TABLES `orders` WRITE;
/*!40000 ALTER TABLE `orders` DISABLE KEYS */;
INSERT INTO `orders` VALUES
(8,'Pinpype-20241219155158-UZl45Z0001-006',450000.00,NULL,'SUCCESS','CASH',0.00,'2024-12-19 15:51:00',0,1,NULL,NULL,'2024-12-19 15:51:58','2024-12-19 15:51:58',NULL),
(9,'Pinpype-20241219155422-ymCxvy0001-007',450000.00,NULL,'SUCCESS','CASH',500000.00,'2024-12-19 15:54:00',0,1,NULL,NULL,'2024-12-19 15:54:22','2024-12-19 15:54:22',NULL),
(10,'Pinpype-20241219155511-3xzyDE0002-008',450000.00,NULL,'SUCCESS','CASH',500000.00,'2024-12-19 15:55:00',0,1,NULL,NULL,'2024-12-19 15:55:11','2024-12-19 15:55:11',NULL),
(11,'Pinpype-20250107171409-aAsiNu0001-004',578000.00,'test','SUCCESS','CASH',600000.00,'2025-01-07 17:14:00',0,1,NULL,NULL,'2025-01-07 17:14:09','2025-01-07 17:14:09',618460.00),
(12,'Pinpype-20250107175214-rW09VL0002-005',570000.00,'hello, order 2','SUCCESS','BANK_TRANSFER',600000.00,'2025-01-07 17:52:00',0,1,NULL,NULL,'2025-01-07 17:52:14','2025-01-07 17:52:14',609900.00),
(13,'Pinpype-20250107175853-CndOun0003-006',910000.00,'order 3','SUCCESS','CASH',912000.00,'2025-01-07 17:58:00',0,1,NULL,NULL,'2025-01-07 17:58:53','2025-01-07 17:58:53',973700.00),
(14,'PP|0901251736356933304|kudxb',1165000.00,NULL,'SUCCESS','BANK_TRANSFER',1200000.00,'2025-01-08 17:23:00',0,1,NULL,NULL,'2025-01-08 17:23:16','2025-01-08 17:23:16',1246550.00),
(15,'PP|0901251736358031746|wdvla',500000.00,NULL,'SUCCESS','CASH',1200000.00,'2025-01-08 17:42:00',0,1,NULL,NULL,'2025-01-08 17:42:13','2025-01-08 17:42:13',535000.00),
(16,'PP|1301251736704937480|lr10n',225000.00,NULL,'SUCCESS','CASH',300000.00,'2025-01-12 18:04:00',0,1,NULL,NULL,'2025-01-12 18:04:30','2025-01-12 18:04:30',240750.00),
(17,'PP|1301251736766690431|oqx7i',560000.00,NULL,'SUCCESS','CASH',700000.00,'2025-01-13 11:21:00',0,1,NULL,NULL,'2025-01-13 11:21:47','2025-01-13 11:21:47',599200.00),
(18,'PP|1301251736768373939|z3zzb',45000.00,NULL,'SUCCESS','CASH',100000.00,'2025-01-13 11:40:00',0,1,NULL,NULL,'2025-01-13 11:40:03','2025-01-13 11:40:03',48150.00),
(19,'PP|1401251736857582429|2h1tt',405000.00,NULL,'SUCCESS','CASH',500000.00,'2025-01-14 12:27:00',0,1,NULL,NULL,'2025-01-14 12:27:06','2025-01-14 12:27:06',433350.00),
(20,'PP|1401251736857699696|b7rdk',3545000.00,'THIS IS A SHIT ORDER','SUCCESS','CASH',5100000.00,'2025-01-14 12:29:00',0,1,NULL,NULL,'2025-01-14 12:29:21','2025-01-14 12:29:21',3793150.00),
(21,'PP|1501251736878085829|ryd9b',540000.00,NULL,'SUCCESS','CASH',600000.00,'2025-01-14 18:08:00',0,1,NULL,NULL,'2025-01-14 18:08:27','2025-01-14 18:08:27',577800.00),
(22,'PP|1501251736878461471|pjafd',450000.00,NULL,'SUCCESS','CASH',500000.00,'2025-01-14 18:14:00',0,1,NULL,NULL,'2025-01-14 18:14:39','2025-01-14 18:14:39',481500.00),
(23,'PP|1501251736878493269|9umi7',370000.00,NULL,'SUCCESS','CASH',410000.00,'2025-01-14 18:15:00',0,1,NULL,NULL,'2025-01-14 18:15:24','2025-01-14 18:15:24',395900.00),
(24,'PP|1501251736878957658|tjhqc',400000.00,NULL,'SUCCESS','CASH',500000.00,'2025-01-14 18:23:00',0,1,NULL,NULL,'2025-01-14 18:23:04','2025-01-14 18:23:04',428000.00),
(25,'PP|1601251736960711640|9di9v',45000.00,NULL,'FAILED','CASH',100000.00,'2025-01-15 17:05:00',0,1,NULL,NULL,'2025-01-15 17:05:30','2025-01-15 17:05:30',48150.00),
(26,'PP|1601251736964392303|lheh1',50000.00,NULL,'DEFERRED','CASH',100000.00,'2025-01-15 18:06:00',0,1,NULL,NULL,'2025-01-15 18:06:44','2025-01-15 18:06:44',53500.00),
(27,'PP|1701251737049516275|57m4x',35000.00,NULL,'PENDING','CASH',50000.00,'2025-01-16 17:45:00',0,1,NULL,NULL,'2025-01-16 17:45:37','2025-01-16 17:45:37',37450.00),
(28,'PP|1701251737049553533|w2a37',140000.00,'test','SUCCESS','CASH',200000.00,'2025-01-16 17:46:00',0,1,NULL,NULL,'2025-01-16 17:46:13','2025-01-16 17:46:13',149800.00),
(29,'PP|1701251737130764430|68c77',135000.00,NULL,'SUCCESS','CASH',200000.00,'2025-01-17 16:19:00',0,1,NULL,NULL,'2025-01-17 16:19:39','2025-01-17 16:19:39',144450.00),
(30,'PP|1801251737206244554|uecz0',140000.00,'18/01/2025','SUCCESS','CASH',160000.00,'2025-01-18 13:17:00',0,1,NULL,NULL,'2025-01-18 13:17:58','2025-01-18 13:17:58',149800.00),
(31,'PP|1901251737221780029|ldd1l',218000.00,'test','SUCCESS','CASH',240000.00,'2025-01-18 17:39:00',0,1,NULL,NULL,'2025-01-18 17:39:34','2025-01-18 17:39:34',233260.00),
(32,'PP|1901251737223319871|9ub3t',195000.00,NULL,'SUCCESS','CASH',215000.00,'2025-01-18 18:02:00',0,1,NULL,NULL,'2025-01-18 18:02:23','2025-01-18 18:02:23',208650.00);
/*!40000 ALTER TABLE `orders` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `product_stocks`
--

DROP TABLE IF EXISTS `product_stocks`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!40101 SET character_set_client = utf8 */;
CREATE TABLE `product_stocks` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `price` decimal(15,2) NOT NULL DEFAULT 0.00,
  `quantity` int(11) NOT NULL DEFAULT 0,
  `description` text DEFAULT NULL,
  `product_id` bigint(20) NOT NULL,
  `size_id` bigint(20) NOT NULL,
  `is_deleted` tinyint(1) NOT NULL DEFAULT 0,
  `created_at` datetime NOT NULL,
  `updated_at` datetime NOT NULL,
  `shop_id` bigint(20) NOT NULL,
  PRIMARY KEY (`id`),
  KEY `product_id` (`product_id`),
  KEY `size_id` (`size_id`),
  KEY `product_stocks_shops_FK` (`shop_id`),
  CONSTRAINT `product_stocks_ibfk_1` FOREIGN KEY (`product_id`) REFERENCES `products` (`id`),
  CONSTRAINT `product_stocks_ibfk_3` FOREIGN KEY (`size_id`) REFERENCES `sizes` (`id`),
  CONSTRAINT `product_stocks_shops_FK` FOREIGN KEY (`shop_id`) REFERENCES `shops` (`id`)
) ENGINE=InnoDB AUTO_INCREMENT=13 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `product_stocks`
--

LOCK TABLES `product_stocks` WRITE;
/*!40000 ALTER TABLE `product_stocks` DISABLE KEYS */;
INSERT INTO `product_stocks` VALUES
(1,150000.00,1000,NULL,1,1,0,'2024-12-17 16:56:55','2025-01-03 17:59:41',6),
(3,50000.00,985,NULL,5,2,0,'2025-01-03 17:42:09','2025-01-18 13:17:58',6),
(4,45000.00,980,NULL,4,2,0,'2025-01-03 17:43:45','2025-01-18 13:17:58',6),
(5,45000.00,989,NULL,3,2,0,'2025-01-03 17:57:11','2025-01-18 13:17:58',6),
(6,45000.00,993,NULL,6,2,0,'2025-01-03 18:05:07','2025-01-18 18:02:23',6),
(7,55000.00,985,NULL,7,2,0,'2025-01-03 18:05:20','2025-01-14 18:15:24',6),
(8,48000.00,993,NULL,8,2,0,'2025-01-03 18:05:36','2025-01-18 17:39:34',6),
(9,150000.00,990,NULL,9,4,0,'2025-01-04 08:57:54','2025-01-18 18:02:23',6),
(10,35000.00,880,NULL,9,3,0,'2025-01-04 08:58:21','2025-01-16 17:45:37',6),
(11,170000.00,995,NULL,10,4,0,'2025-01-04 08:58:35','2025-01-18 17:39:34',6),
(12,150000.00,993,NULL,11,4,0,'2025-01-04 08:58:49','2025-01-14 18:23:04',6);
/*!40000 ALTER TABLE `product_stocks` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `products`
--

DROP TABLE IF EXISTS `products`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!40101 SET character_set_client = utf8 */;
CREATE TABLE `products` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `name` varchar(255) NOT NULL,
  `original_main_image_file_name` varchar(255) DEFAULT NULL,
  `main_image_path` varchar(255) DEFAULT NULL,
  `description` text DEFAULT NULL,
  `category_id` bigint(20) NOT NULL,
  `type_id` bigint(20) NOT NULL,
  `brand_id` bigint(20) DEFAULT NULL,
  `is_deleted` tinyint(1) NOT NULL DEFAULT 0,
  `created_at` datetime NOT NULL,
  `updated_at` datetime NOT NULL,
  PRIMARY KEY (`id`),
  UNIQUE KEY `main_image_path` (`main_image_path`),
  KEY `category_id` (`category_id`),
  KEY `type_id` (`type_id`),
  KEY `brand_id` (`brand_id`),
  CONSTRAINT `products_ibfk_1` FOREIGN KEY (`category_id`) REFERENCES `categories` (`id`),
  CONSTRAINT `products_ibfk_2` FOREIGN KEY (`type_id`) REFERENCES `types` (`id`),
  CONSTRAINT `products_ibfk_3` FOREIGN KEY (`brand_id`) REFERENCES `brands` (`id`)
) ENGINE=InnoDB AUTO_INCREMENT=12 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `products`
--

LOCK TABLES `products` WRITE;
/*!40000 ALTER TABLE `products` DISABLE KEYS */;
INSERT INTO `products` VALUES
(1,'Big-dong',NULL,NULL,'test',5,1,1,0,'2024-12-17 16:30:21','2025-01-09 15:24:53'),
(2,'Big-dong22','broken-vintage-television-stockcake.jpg','broken-vintage-television-stockcake_20250103_163406_fcf335c9f4af4045b3aaac53efe9bd5a.jpg','Broken tv',5,1,1,0,'2024-12-17 16:32:39','2025-01-03 16:35:25'),
(3,'Pad Thai (pork)',NULL,NULL,NULL,11,2,NULL,0,'2025-01-03 17:39:12','2025-01-03 17:39:12'),
(4,'Pad Thai (chicken)',NULL,NULL,NULL,11,2,NULL,0,'2025-01-03 17:39:35','2025-01-03 17:39:35'),
(5,'Pad Thai (beef)',NULL,NULL,NULL,11,2,NULL,0,'2025-01-03 17:40:23','2025-01-03 17:40:23'),
(6,'Fried rice (pork)',NULL,NULL,NULL,11,2,NULL,0,'2025-01-03 18:04:07','2025-01-03 18:04:07'),
(7,'Fried rice (beef)',NULL,NULL,NULL,11,2,NULL,0,'2025-01-03 18:04:26','2025-01-03 18:04:26'),
(8,'Fried rice (chicken)',NULL,NULL,NULL,11,2,NULL,0,'2025-01-03 18:04:44','2025-01-03 18:04:44'),
(9,'Margherita Magnifica','04_A.png','04_A_20250105_163458_30b289ca2a8f405b92ee8234a666d57c.png',NULL,11,10,NULL,0,'2025-01-04 08:18:01','2025-01-05 16:34:58'),
(10,'Lobster Luxe',NULL,NULL,NULL,11,10,NULL,0,'2025-01-04 08:19:37','2025-01-04 08:19:37'),
(11,'Pepperoni Paradise',NULL,NULL,NULL,11,10,NULL,0,'2025-01-04 08:20:01','2025-01-04 08:20:01');
/*!40000 ALTER TABLE `products` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `roles`
--

DROP TABLE IF EXISTS `roles`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!40101 SET character_set_client = utf8 */;
CREATE TABLE `roles` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `name` varchar(50) NOT NULL,
  `description` text DEFAULT NULL,
  `is_deleted` tinyint(1) NOT NULL DEFAULT 0,
  `created_at` datetime NOT NULL,
  `updated_at` datetime NOT NULL,
  PRIMARY KEY (`id`),
  UNIQUE KEY `name` (`name`)
) ENGINE=InnoDB AUTO_INCREMENT=7 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `roles`
--

LOCK TABLES `roles` WRITE;
/*!40000 ALTER TABLE `roles` DISABLE KEYS */;
INSERT INTO `roles` VALUES
(1,'superadmin',NULL,0,'2024-11-16 19:01:41','2024-11-16 19:01:41'),
(3,'committee','true',1,'2024-11-16 19:04:06','2024-11-17 07:01:57'),
(4,'non-committee',NULL,0,'2024-11-16 19:04:13','2024-11-16 19:04:13'),
(6,'creator',NULL,0,'2024-11-28 15:08:53','2024-11-28 15:08:53');
/*!40000 ALTER TABLE `roles` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `sessions`
--

DROP TABLE IF EXISTS `sessions`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!40101 SET character_set_client = utf8 */;
CREATE TABLE `sessions` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `auth_token` varchar(255) NOT NULL,
  `auth_token_expiry` datetime NOT NULL,
  `refresh_token` varchar(255) NOT NULL,
  `refresh_token_expiry` datetime NOT NULL,
  `is_deleted` tinyint(1) NOT NULL DEFAULT 0,
  `user_agent` varchar(255) NOT NULL,
  `ip_address` varchar(70) NOT NULL,
  `user_id` bigint(20) NOT NULL,
  `created_at` datetime NOT NULL,
  `updated_at` datetime NOT NULL,
  PRIMARY KEY (`id`),
  UNIQUE KEY `auth_token` (`auth_token`),
  UNIQUE KEY `refresh_token` (`refresh_token`),
  UNIQUE KEY `ip_address` (`ip_address`,`user_agent`,`user_id`),
  KEY `user_id` (`user_id`),
  CONSTRAINT `sessions_ibfk_1` FOREIGN KEY (`user_id`) REFERENCES `users` (`id`) ON DELETE CASCADE
) ENGINE=InnoDB AUTO_INCREMENT=20 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `sessions`
--

LOCK TABLES `sessions` WRITE;
/*!40000 ALTER TABLE `sessions` DISABLE KEYS */;
INSERT INTO `sessions` VALUES
(2,'Pinpype_EWp0Y-R8lipoQWHopWpcFAz9XBEt6xtbhd-6B_qBUhs','2024-12-11 16:09:00','Pinpype_Je0hf8DWy6Rbx9pwZ-aq9pNjoWFVypdVqb6DJSSO-kk','2025-01-09 16:09:00',0,'PostmanRuntime/7.42.0','0:0:0:0:0:0:0:1',1,'2024-11-17 15:02:05','2024-12-10 16:09:40'),
(4,'Pinpype_d9vHJzKXx6eHxeqQIroycwVrTjSgyDcQd_kIKqrds7g','2024-11-24 09:15:00','Pinpype_fWuHgbMH40sti8udgAS-b8QQwCDanJGyXyUILZagqcg','2024-12-23 09:15:00',0,'PostmanRuntime/7.42.0','0:0:0:0:0:0:0:1',3,'2024-11-19 15:44:05','2024-11-23 09:15:37'),
(6,'Pinpype_L2VbX8jNcw8ofeVRQIk7cyg7e6qdXxTy4abs-bOfBVQ','2024-12-14 17:11:00','Pinpype_V0x8DtqCKMGt65Fqa-9zd8wMIBF_7hh1puGiV_3vF1k','2025-01-12 17:11:00',0,'0:0:0:0:0:0:0:1','PostmanRuntime/7.43.0',1,'2024-12-13 17:11:10','2024-12-13 17:11:10'),
(9,'Pinpype_UQWvegK5ve3BjOmeAnXDuyQBO1KPhhDfF-11K3WtzRg','2025-01-13 15:25:00','Pinpype_gvFFHcskvWt6NOEERKemZwCrLAJJ32ZFWqdrjDAmP54','2025-02-11 15:25:00',0,'PostmanRuntime/7.43.0','0:0:0:0:0:0:0:1',1,'2024-12-14 18:18:23','2025-01-12 15:25:35'),
(17,'Pinpype_O9w2-I1qQugz-PP3GidJi7-VmDvvA4mNoHeGf-d3C2A','2025-01-15 14:31:00','Pinpype_T6bSxnbSDcMrlNczRnB1-X1KhZq9koiUx4t6ML-sas8','2025-02-13 13:49:00',0,'Mozilla/5.0 (X11; Ubuntu; Linux x86_64; rv:133.0) Gecko/20100101 Firefox/133.0','127.0.0.1',1,'2024-12-28 09:28:12','2025-01-14 14:31:08'),
(19,'Pinpype_zDY-TerRWGF9ncEKqrvMUE055rit7Xuay_-pxhvp5Uk','2025-01-20 16:21:00','Pinpype_PAfQu2fFUtUTqiuPevxlCT1huQ26LfQEMnL-bTxM6iw','2025-02-13 15:27:00',0,'Mozilla/5.0 (X11; Ubuntu; Linux x86_64; rv:133.0) Gecko/20100101 Firefox/133.0','192.168.100.9',1,'2025-01-14 15:27:18','2025-01-19 16:21:28');
/*!40000 ALTER TABLE `sessions` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `shop_brands`
--

DROP TABLE IF EXISTS `shop_brands`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!40101 SET character_set_client = utf8 */;
CREATE TABLE `shop_brands` (
  `brand_id` bigint(20) NOT NULL,
  `shop_id` bigint(20) NOT NULL,
  PRIMARY KEY (`brand_id`,`shop_id`),
  KEY `shop_id` (`shop_id`),
  CONSTRAINT `shop_brands_ibfk_1` FOREIGN KEY (`brand_id`) REFERENCES `brands` (`id`) ON DELETE CASCADE,
  CONSTRAINT `shop_brands_ibfk_2` FOREIGN KEY (`shop_id`) REFERENCES `shops` (`id`) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `shop_brands`
--

LOCK TABLES `shop_brands` WRITE;
/*!40000 ALTER TABLE `shop_brands` DISABLE KEYS */;
INSERT INTO `shop_brands` VALUES
(1,6);
/*!40000 ALTER TABLE `shop_brands` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `shop_categories`
--

DROP TABLE IF EXISTS `shop_categories`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!40101 SET character_set_client = utf8 */;
CREATE TABLE `shop_categories` (
  `category_id` bigint(20) NOT NULL,
  `shop_id` bigint(20) NOT NULL,
  PRIMARY KEY (`category_id`,`shop_id`),
  KEY `shop_id` (`shop_id`),
  CONSTRAINT `shop_categories_ibfk_1` FOREIGN KEY (`category_id`) REFERENCES `categories` (`id`) ON DELETE CASCADE,
  CONSTRAINT `shop_categories_ibfk_2` FOREIGN KEY (`shop_id`) REFERENCES `shops` (`id`) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `shop_categories`
--

LOCK TABLES `shop_categories` WRITE;
/*!40000 ALTER TABLE `shop_categories` DISABLE KEYS */;
INSERT INTO `shop_categories` VALUES
(5,6),
(10,6),
(11,6);
/*!40000 ALTER TABLE `shop_categories` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `shop_products`
--

DROP TABLE IF EXISTS `shop_products`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!40101 SET character_set_client = utf8 */;
CREATE TABLE `shop_products` (
  `product_id` bigint(20) NOT NULL,
  `shop_id` bigint(20) NOT NULL,
  PRIMARY KEY (`product_id`,`shop_id`),
  KEY `shop_id` (`shop_id`),
  CONSTRAINT `shop_products_ibfk_1` FOREIGN KEY (`product_id`) REFERENCES `products` (`id`) ON DELETE CASCADE,
  CONSTRAINT `shop_products_ibfk_2` FOREIGN KEY (`shop_id`) REFERENCES `shops` (`id`) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `shop_products`
--

LOCK TABLES `shop_products` WRITE;
/*!40000 ALTER TABLE `shop_products` DISABLE KEYS */;
INSERT INTO `shop_products` VALUES
(1,6),
(2,6),
(3,6),
(4,6),
(5,6),
(6,6),
(7,6),
(8,6),
(9,6),
(10,6),
(11,6);
/*!40000 ALTER TABLE `shop_products` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `shop_sizes`
--

DROP TABLE IF EXISTS `shop_sizes`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!40101 SET character_set_client = utf8 */;
CREATE TABLE `shop_sizes` (
  `size_id` bigint(20) NOT NULL,
  `shop_id` bigint(20) NOT NULL,
  PRIMARY KEY (`size_id`,`shop_id`),
  KEY `shop_id` (`shop_id`),
  CONSTRAINT `shop_sizes_ibfk_1` FOREIGN KEY (`size_id`) REFERENCES `sizes` (`id`) ON DELETE CASCADE,
  CONSTRAINT `shop_sizes_ibfk_2` FOREIGN KEY (`shop_id`) REFERENCES `shops` (`id`) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `shop_sizes`
--

LOCK TABLES `shop_sizes` WRITE;
/*!40000 ALTER TABLE `shop_sizes` DISABLE KEYS */;
INSERT INTO `shop_sizes` VALUES
(1,6),
(2,6),
(3,6),
(4,6);
/*!40000 ALTER TABLE `shop_sizes` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `shop_types`
--

DROP TABLE IF EXISTS `shop_types`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!40101 SET character_set_client = utf8 */;
CREATE TABLE `shop_types` (
  `type_id` bigint(20) NOT NULL,
  `shop_id` bigint(20) NOT NULL,
  PRIMARY KEY (`type_id`,`shop_id`),
  KEY `shop_id` (`shop_id`),
  CONSTRAINT `shop_types_ibfk_1` FOREIGN KEY (`type_id`) REFERENCES `types` (`id`) ON DELETE CASCADE,
  CONSTRAINT `shop_types_ibfk_2` FOREIGN KEY (`shop_id`) REFERENCES `shops` (`id`) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `shop_types`
--

LOCK TABLES `shop_types` WRITE;
/*!40000 ALTER TABLE `shop_types` DISABLE KEYS */;
INSERT INTO `shop_types` VALUES
(1,6),
(2,6),
(3,6),
(4,6),
(5,6),
(6,6),
(7,6),
(8,6),
(9,6),
(10,6);
/*!40000 ALTER TABLE `shop_types` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `shops`
--

DROP TABLE IF EXISTS `shops`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!40101 SET character_set_client = utf8 */;
CREATE TABLE `shops` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `subscription_tracking_id` bigint(20) NOT NULL,
  `name` varchar(255) NOT NULL,
  `description` text DEFAULT NULL,
  `address` varchar(255) DEFAULT NULL,
  `phone` varchar(255) DEFAULT NULL,
  `email` varchar(255) DEFAULT NULL,
  `website` varchar(255) DEFAULT NULL,
  `logo_image_path` varchar(255) DEFAULT NULL,
  `is_active` tinyint(1) NOT NULL DEFAULT 0,
  `created_at` datetime NOT NULL,
  `updated_at` datetime NOT NULL,
  PRIMARY KEY (`id`),
  UNIQUE KEY `logo_image_path` (`logo_image_path`),
  KEY `subscription_tracking_id` (`subscription_tracking_id`),
  CONSTRAINT `shops_ibfk_1` FOREIGN KEY (`subscription_tracking_id`) REFERENCES `subscription_trackings` (`id`)
) ENGINE=InnoDB AUTO_INCREMENT=7 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `shops`
--

LOCK TABLES `shops` WRITE;
/*!40000 ALTER TABLE `shops` DISABLE KEYS */;
INSERT INTO `shops` VALUES
(6,1,'Pinpype-shop',NULL,NULL,NULL,NULL,NULL,'Screenshot from 2024-09-20 22-16-58_20241229_171232_8907c21c2d9e490683d090980954ea8f.png',1,'2024-12-15 17:06:38','2024-12-29 17:12:32');
/*!40000 ALTER TABLE `shops` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `sizes`
--

DROP TABLE IF EXISTS `sizes`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!40101 SET character_set_client = utf8 */;
CREATE TABLE `sizes` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `name` varchar(255) NOT NULL,
  `description` text DEFAULT NULL,
  `is_deleted` tinyint(1) NOT NULL DEFAULT 0,
  `created_at` datetime NOT NULL,
  `updated_at` datetime NOT NULL,
  PRIMARY KEY (`id`)
) ENGINE=InnoDB AUTO_INCREMENT=5 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `sizes`
--

LOCK TABLES `sizes` WRITE;
/*!40000 ALTER TABLE `sizes` DISABLE KEYS */;
INSERT INTO `sizes` VALUES
(1,'piece',NULL,0,'2024-12-16 17:35:16','2024-12-16 17:35:16'),
(2,'Plate',NULL,0,'2025-01-03 17:41:13','2025-01-03 17:41:13'),
(3,'Slice',NULL,0,'2025-01-04 08:56:37','2025-01-04 08:56:37'),
(4,'Box',NULL,0,'2025-01-04 08:57:31','2025-01-04 08:57:31');
/*!40000 ALTER TABLE `sizes` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `subscription_payments`
--

DROP TABLE IF EXISTS `subscription_payments`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!40101 SET character_set_client = utf8 */;
CREATE TABLE `subscription_payments` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `user_id` bigint(20) NOT NULL,
  `subscription_plan_id` bigint(20) NOT NULL,
  `amount_paid` decimal(15,2) NOT NULL DEFAULT 0.00 CHECK (`amount_paid` >= 0),
  `status` enum('UPGRADE','DOWNGRADE','NORMAL','RENEW','CANCEL') NOT NULL,
  `description` text DEFAULT NULL,
  `created_at` datetime NOT NULL,
  `updated_at` datetime NOT NULL,
  PRIMARY KEY (`id`),
  KEY `user_id` (`user_id`),
  KEY `subscription_plan_id` (`subscription_plan_id`),
  CONSTRAINT `subscription_payments_ibfk_1` FOREIGN KEY (`user_id`) REFERENCES `users` (`id`),
  CONSTRAINT `subscription_payments_ibfk_2` FOREIGN KEY (`subscription_plan_id`) REFERENCES `subscription_plans` (`id`)
) ENGINE=InnoDB AUTO_INCREMENT=20 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `subscription_payments`
--

LOCK TABLES `subscription_payments` WRITE;
/*!40000 ALTER TABLE `subscription_payments` DISABLE KEYS */;
INSERT INTO `subscription_payments` VALUES
(2,61,1,300.00,'NORMAL','Paid a plan','2024-11-12 17:45:27','2024-11-12 17:45:27'),
(3,1,1,300.00,'NORMAL','Paid a plan||renew','2024-12-28 16:59:37','2024-12-28 16:59:37'),
(4,1,1,300.00,'NORMAL','Paid a plan||renew','2024-12-28 17:14:03','2024-12-28 17:14:03'),
(5,1,1,300.00,'NORMAL','Paid a plan||renew','2024-12-28 17:19:05','2024-12-28 17:19:05'),
(6,1,1,300.00,'NORMAL','Paid a plan||renew','2024-12-28 17:20:38','2024-12-28 17:20:38'),
(7,1,1,300.00,'NORMAL','Paid a plan||renew','2024-12-28 17:26:00','2024-12-28 17:26:00'),
(8,1,1,300.00,'NORMAL','Paid a plan||renew','2024-12-28 17:48:18','2024-12-28 17:48:18'),
(9,1,1,300.00,'NORMAL','Paid a plan||renew','2024-12-28 17:51:08','2024-12-28 17:51:08'),
(10,1,1,300.00,'NORMAL','Paid a plan||renew','2024-12-28 17:53:28','2024-12-28 17:53:28'),
(11,1,1,300.00,'NORMAL','Paid a plan||renew','2024-12-28 17:54:30','2024-12-28 17:54:30'),
(12,1,1,300.00,'NORMAL','Paid a plan||renew','2024-12-28 17:56:07','2024-12-28 17:56:07'),
(13,1,1,300.00,'NORMAL','Paid a plan||renew','2024-12-28 17:59:31','2024-12-28 17:59:31'),
(14,1,1,300.00,'NORMAL','Paid a plan||renew','2024-12-28 18:04:08','2024-12-28 18:04:08'),
(19,1,5,7140.00,'NORMAL','Paid a plan||renew','2024-12-28 18:10:11','2024-12-28 18:10:11');
/*!40000 ALTER TABLE `subscription_payments` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `subscription_plans`
--

DROP TABLE IF EXISTS `subscription_plans`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!40101 SET character_set_client = utf8 */;
CREATE TABLE `subscription_plans` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `name` varchar(50) NOT NULL,
  `price` decimal(15,2) NOT NULL CHECK (`price` >= 0),
  `description` text DEFAULT NULL,
  `duration_in_days` int(11) NOT NULL,
  `created_at` datetime NOT NULL,
  `updated_at` datetime NOT NULL,
  `shop_limit` int(11) NOT NULL,
  `user_limit` int(11) NOT NULL DEFAULT 0,
  PRIMARY KEY (`id`),
  UNIQUE KEY `name` (`name`,`duration_in_days`),
  CONSTRAINT `shop_limit` CHECK (`shop_limit` >= 1),
  CONSTRAINT `subscription_plans_check` CHECK (`user_limit` >= 1)
) ENGINE=InnoDB AUTO_INCREMENT=7 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `subscription_plans`
--

LOCK TABLES `subscription_plans` WRITE;
/*!40000 ALTER TABLE `subscription_plans` DISABLE KEYS */;
INSERT INTO `subscription_plans` VALUES
(1,'basic',300.00,NULL,31,'2024-11-10 15:28:19','2024-11-10 15:28:19',3,20),
(2,'standard',700.00,NULL,31,'2024-11-10 15:28:19','2024-11-10 15:28:19',10,50),
(3,'pro',850.00,NULL,31,'2024-11-10 15:28:19','2024-11-10 15:28:19',15,100),
(4,'basic',3060.00,NULL,365,'2024-11-10 15:28:19','2024-11-10 15:28:19',3,20),
(5,'standard',7140.00,NULL,365,'2024-11-10 15:28:19','2024-11-10 15:28:19',10,50),
(6,'pro',8670.00,NULL,365,'2024-11-10 15:28:19','2024-11-10 15:28:19',15,100);
/*!40000 ALTER TABLE `subscription_plans` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `subscription_trackings`
--

DROP TABLE IF EXISTS `subscription_trackings`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!40101 SET character_set_client = utf8 */;
CREATE TABLE `subscription_trackings` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `user_id` bigint(20) NOT NULL,
  `subscription_payment_id` bigint(20) NOT NULL,
  `amount_paid` decimal(15,2) NOT NULL DEFAULT 0.00 CHECK (`amount_paid` >= 0),
  `description` text DEFAULT NULL,
  `status` enum('ACTIVE','EXPIRED','CANCALED','PAUSED') NOT NULL,
  `auto_renew` tinyint(1) NOT NULL,
  `start_date` datetime NOT NULL,
  `shop_limit` int(11) NOT NULL,
  `end_date` datetime NOT NULL,
  `created_at` datetime NOT NULL,
  `updated_at` datetime NOT NULL,
  `current_shop_count` int(11) NOT NULL,
  `user_limit` int(11) NOT NULL DEFAULT 0,
  `current_user_count` int(11) NOT NULL DEFAULT 0,
  PRIMARY KEY (`id`),
  KEY `user_id` (`user_id`),
  KEY `subscription_payment_id` (`subscription_payment_id`),
  CONSTRAINT `subscription_trackings_ibfk_1` FOREIGN KEY (`user_id`) REFERENCES `users` (`id`),
  CONSTRAINT `subscription_trackings_ibfk_2` FOREIGN KEY (`subscription_payment_id`) REFERENCES `subscription_payments` (`id`),
  CONSTRAINT `sbop_limit` CHECK (`shop_limit` >= 1),
  CONSTRAINT `current_shop_count` CHECK (`current_shop_count` >= 0),
  CONSTRAINT `subscription_trackings_check` CHECK (`user_limit` >= 1)
) ENGINE=InnoDB AUTO_INCREMENT=2 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `subscription_trackings`
--

LOCK TABLES `subscription_trackings` WRITE;
/*!40000 ALTER TABLE `subscription_trackings` DISABLE KEYS */;
INSERT INTO `subscription_trackings` VALUES
(1,1,19,7140.00,'Renew a plan','ACTIVE',0,'2024-12-28 18:10:00',3,'2025-12-28 18:10:00','2024-11-12 17:45:27','2024-12-28 18:10:11',1,20,0);
/*!40000 ALTER TABLE `subscription_trackings` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `types`
--

DROP TABLE IF EXISTS `types`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!40101 SET character_set_client = utf8 */;
CREATE TABLE `types` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `name` varchar(255) NOT NULL,
  `description` text DEFAULT NULL,
  `is_deleted` tinyint(1) NOT NULL DEFAULT 0,
  `created_at` datetime NOT NULL,
  `updated_at` datetime NOT NULL,
  PRIMARY KEY (`id`)
) ENGINE=InnoDB AUTO_INCREMENT=11 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `types`
--

LOCK TABLES `types` WRITE;
/*!40000 ALTER TABLE `types` DISABLE KEYS */;
INSERT INTO `types` VALUES
(1,'Televisions','ewfwePGJWRPGOJ',0,'2024-12-17 16:30:04','2024-12-30 17:46:08'),
(2,'Asia',NULL,0,'2025-01-03 17:33:21','2025-01-03 17:33:21'),
(3,'European',NULL,0,'2025-01-03 17:33:35','2025-01-03 17:33:35'),
(4,'Breakfast',NULL,0,'2025-01-03 17:33:59','2025-01-03 17:33:59'),
(5,'Lunch',NULL,0,'2025-01-03 17:34:09','2025-01-03 17:34:09'),
(6,'Dinner',NULL,0,'2025-01-03 17:34:21','2025-01-03 17:34:21'),
(7,'Smoothies',NULL,0,'2025-01-03 17:34:36','2025-01-03 17:34:36'),
(8,'Desserts',NULL,0,'2025-01-03 17:34:45','2025-01-03 17:34:45'),
(9,'Snacks',NULL,0,'2025-01-03 17:35:00','2025-01-03 17:35:00'),
(10,'Pizza',NULL,0,'2025-01-04 08:19:12','2025-01-04 08:19:12');
/*!40000 ALTER TABLE `types` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `user_roles`
--

DROP TABLE IF EXISTS `user_roles`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!40101 SET character_set_client = utf8 */;
CREATE TABLE `user_roles` (
  `user_id` bigint(20) NOT NULL,
  `role_id` bigint(20) NOT NULL,
  PRIMARY KEY (`user_id`,`role_id`),
  KEY `role_id` (`role_id`),
  CONSTRAINT `user_roles_ibfk_1` FOREIGN KEY (`user_id`) REFERENCES `users` (`id`) ON DELETE CASCADE,
  CONSTRAINT `user_roles_ibfk_2` FOREIGN KEY (`role_id`) REFERENCES `roles` (`id`) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `user_roles`
--

LOCK TABLES `user_roles` WRITE;
/*!40000 ALTER TABLE `user_roles` DISABLE KEYS */;
INSERT INTO `user_roles` VALUES
(1,6);
/*!40000 ALTER TABLE `user_roles` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `users`
--

DROP TABLE IF EXISTS `users`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!40101 SET character_set_client = utf8 */;
CREATE TABLE `users` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `username` varchar(70) NOT NULL,
  `fullname` varchar(70) DEFAULT NULL,
  `email` varchar(255) DEFAULT NULL,
  `password` varchar(255) NOT NULL,
  `is_active` tinyint(1) NOT NULL DEFAULT 0,
  `is_deleted` tinyint(1) NOT NULL DEFAULT 0,
  `last_login` datetime DEFAULT NULL,
  `created_at` datetime NOT NULL,
  `updated_at` datetime NOT NULL,
  `profile_image_path` varchar(255) DEFAULT NULL,
  `subscription_tracking_id` bigint(20) DEFAULT NULL,
  PRIMARY KEY (`id`),
  UNIQUE KEY `username` (`username`),
  UNIQUE KEY `email` (`email`),
  UNIQUE KEY `profile_image_path_unique` (`profile_image_path`),
  KEY `users_subscription_trackings_FK` (`subscription_tracking_id`),
  CONSTRAINT `users_subscription_trackings_FK` FOREIGN KEY (`subscription_tracking_id`) REFERENCES `subscription_trackings` (`id`)
) ENGINE=InnoDB AUTO_INCREMENT=4 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `users`
--

LOCK TABLES `users` WRITE;
/*!40000 ALTER TABLE `users` DISABLE KEYS */;
INSERT INTO `users` VALUES
(1,'pth',NULL,'pvongnorkeo@gmail.com','$argon2id$v=19$m=8,t=2,p=4$nDSczAKWkCzM3iEsvd1rrQ$Rn1TbZR1JoNILTxjpiLsffoPWbWT+JACmKCWmvR9AYU',1,0,'2025-01-14 15:27:00','2024-11-16 16:16:14','2025-01-14 15:27:18',NULL,1),
(3,'02541','ທ.  ປະສິດ ວົງໜໍ່ແກ້ວ',NULL,'$argon2id$v=19$m=8,t=2,p=4$j76xFU4yFQfksR2yX7ciZg$Aht4kPSKJMNbbe8t2dsgIT+E/UrS7G7hCo7orFyHCRM',1,0,'2024-11-23 09:15:00','2024-11-19 15:44:05','2024-11-23 09:15:37',NULL,NULL);
/*!40000 ALTER TABLE `users` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `vats`
--

DROP TABLE IF EXISTS `vats`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!40101 SET character_set_client = utf8 */;
CREATE TABLE `vats` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `name` varchar(255) NOT NULL,
  `rate` decimal(5,2) NOT NULL,
  `description` text DEFAULT NULL,
  `is_deleted` tinyint(1) NOT NULL DEFAULT 0,
  `created_at` datetime NOT NULL,
  `updated_at` datetime NOT NULL,
  PRIMARY KEY (`id`),
  UNIQUE KEY `name` (`name`)
) ENGINE=InnoDB AUTO_INCREMENT=2 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `vats`
--

LOCK TABLES `vats` WRITE;
/*!40000 ALTER TABLE `vats` DISABLE KEYS */;
INSERT INTO `vats` VALUES
(1,'lao-vat',0.10,NULL,0,'2024-12-21 05:51:53','2024-12-21 05:51:53');
/*!40000 ALTER TABLE `vats` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `wallet_transactions`
--

DROP TABLE IF EXISTS `wallet_transactions`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!40101 SET character_set_client = utf8 */;
CREATE TABLE `wallet_transactions` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `wallet_id` bigint(20) NOT NULL,
  `transaction_type` enum('DEPOSIT','WITHDRAWAL','DEDUCT','TRANSFER') NOT NULL,
  `amount` decimal(15,2) NOT NULL DEFAULT 0.00 CHECK (`amount` >= 0),
  `description` text DEFAULT NULL,
  `created_at` datetime NOT NULL,
  `updated_at` datetime NOT NULL,
  PRIMARY KEY (`id`),
  KEY `wallet_id` (`wallet_id`),
  CONSTRAINT `wallet_transactions_ibfk_1` FOREIGN KEY (`wallet_id`) REFERENCES `wallets` (`id`)
) ENGINE=InnoDB AUTO_INCREMENT=44 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `wallet_transactions`
--

LOCK TABLES `wallet_transactions` WRITE;
/*!40000 ALTER TABLE `wallet_transactions` DISABLE KEYS */;
INSERT INTO `wallet_transactions` VALUES
(1,1,'DEPOSIT',50000.00,'test by Pth','2024-11-10 10:22:41','2024-11-10 10:22:41'),
(2,1,'DEPOSIT',50000.00,'test by Pth','2024-11-10 10:34:57','2024-11-10 10:34:57'),
(3,1,'DEPOSIT',50000.00,'test by Pth','2024-11-10 10:35:00','2024-11-10 10:35:00'),
(4,1,'DEPOSIT',50000.00,'test by Pth','2024-11-10 10:35:01','2024-11-10 10:35:01'),
(5,1,'DEPOSIT',50000.00,'test by Pth','2024-11-10 10:35:02','2024-11-10 10:35:02'),
(6,1,'DEPOSIT',50000.00,'test by Pth','2024-11-10 10:38:38','2024-11-10 10:38:38'),
(7,1,'DEPOSIT',50000.00,'test by Pth','2024-11-10 10:38:39','2024-11-10 10:38:39'),
(8,1,'DEPOSIT',50000.00,'test by Pth','2024-11-10 10:38:40','2024-11-10 10:38:40'),
(9,1,'DEPOSIT',50000.00,'test by Pth','2024-11-10 10:38:41','2024-11-10 10:38:41'),
(10,1,'DEPOSIT',50000.00,'test by Pth','2024-11-10 10:38:41','2024-11-10 10:38:41'),
(11,1,'DEPOSIT',50000.00,'test by Pth','2024-11-10 10:38:43','2024-11-10 10:38:43'),
(12,1,'DEPOSIT',50000.00,'test by Pth','2024-11-10 10:38:43','2024-11-10 10:38:43'),
(13,1,'WITHDRAWAL',200000.00,'test by Pth','2024-11-10 10:39:01','2024-11-10 10:39:01'),
(14,1,'WITHDRAWAL',200000.00,'test by Pth','2024-11-10 10:39:02','2024-11-10 10:39:02'),
(15,1,'WITHDRAWAL',200000.00,'test by Pth','2024-11-10 10:39:03','2024-11-10 10:39:03'),
(16,1,'WITHDRAWAL',200000.00,'test by Pth','2024-11-10 10:39:06','2024-11-10 10:39:06'),
(17,1,'WITHDRAWAL',200000.00,'test by Pth','2024-11-10 10:39:07','2024-11-10 10:39:07'),
(18,1,'WITHDRAWAL',200000.00,'test by Pth','2024-11-10 10:40:35','2024-11-10 10:40:35'),
(19,1,'WITHDRAWAL',200000.00,'test by Pth','2024-11-10 10:40:36','2024-11-10 10:40:36'),
(20,1,'WITHDRAWAL',200000.00,'test by Pth','2024-11-10 10:40:37','2024-11-10 10:40:37'),
(21,1,'WITHDRAWAL',200000.00,'test by Pth','2024-11-10 10:49:56','2024-11-10 10:49:56'),
(22,1,'WITHDRAWAL',200000.00,'test by Pth','2024-11-10 10:50:00','2024-11-10 10:50:00'),
(23,1,'DEPOSIT',450000.00,'test by Pth','2024-11-10 10:50:13','2024-11-10 10:50:13'),
(24,1,'DEPOSIT',450000.00,'test by Pth','2024-11-10 10:55:46','2024-11-10 10:55:46'),
(25,1,'DEPOSIT',450000.00,'test by Pth','2024-11-10 10:57:06','2024-11-10 10:57:06'),
(26,1,'DEPOSIT',450000.00,'test by Pth','2024-11-10 10:57:36','2024-11-10 10:57:36'),
(27,1,'DEPOSIT',1.00,'test by Pth','2024-11-10 10:58:29','2024-11-10 10:58:29'),
(28,1,'DEPOSIT',1.00,'test by Pth','2024-11-10 10:59:44','2024-11-10 10:59:44'),
(29,1,'DEPOSIT',1.00,'test by Pth','2024-11-10 11:01:45','2024-11-10 11:01:45'),
(30,1,'DEDUCT',300.00,'Paid a plan','2024-11-12 17:45:27','2024-11-12 17:45:27'),
(31,6,'DEDUCT',300.00,'Paid a plan','2024-12-28 16:59:37','2024-12-28 16:59:37'),
(32,6,'DEDUCT',300.00,'Paid a plan','2024-12-28 17:14:03','2024-12-28 17:14:03'),
(33,6,'DEDUCT',300.00,'Paid a plan','2024-12-28 17:19:05','2024-12-28 17:19:05'),
(34,6,'DEDUCT',300.00,'Paid a plan','2024-12-28 17:20:38','2024-12-28 17:20:38'),
(35,6,'DEDUCT',300.00,'Paid a plan','2024-12-28 17:26:00','2024-12-28 17:26:00'),
(36,6,'DEDUCT',300.00,'Paid a plan','2024-12-28 17:48:18','2024-12-28 17:48:18'),
(37,6,'DEDUCT',300.00,'Paid a plan','2024-12-28 17:51:08','2024-12-28 17:51:08'),
(38,6,'DEDUCT',300.00,'Paid a plan','2024-12-28 17:53:28','2024-12-28 17:53:28'),
(39,6,'DEDUCT',300.00,'Paid a plan','2024-12-28 17:54:30','2024-12-28 17:54:30'),
(40,6,'DEDUCT',300.00,'Paid a plan','2024-12-28 17:56:07','2024-12-28 17:56:07'),
(41,6,'DEDUCT',300.00,'Paid a plan','2024-12-28 17:59:31','2024-12-28 17:59:31'),
(42,6,'DEDUCT',300.00,'Paid a plan','2024-12-28 18:04:08','2024-12-28 18:04:08'),
(43,6,'DEDUCT',7140.00,'Paid a plan','2024-12-28 18:10:11','2024-12-28 18:10:11');
/*!40000 ALTER TABLE `wallet_transactions` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `wallets`
--

DROP TABLE IF EXISTS `wallets`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!40101 SET character_set_client = utf8 */;
CREATE TABLE `wallets` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `name` varchar(255) NOT NULL,
  `ref_number` varchar(255) NOT NULL,
  `user_id` bigint(20) NOT NULL,
  `created_at` datetime NOT NULL,
  `updated_at` datetime NOT NULL,
  `is_active` tinyint(1) NOT NULL DEFAULT 0,
  `is_deleted` tinyint(1) NOT NULL DEFAULT 0,
  `amount` decimal(15,2) NOT NULL DEFAULT 0.00,
  PRIMARY KEY (`id`),
  UNIQUE KEY `ref_number` (`ref_number`),
  UNIQUE KEY `name` (`name`,`user_id`),
  KEY `user_id` (`user_id`),
  CONSTRAINT `wallets_ibfk_1` FOREIGN KEY (`user_id`) REFERENCES `users` (`id`) ON DELETE CASCADE
) ENGINE=InnoDB AUTO_INCREMENT=7 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `wallets`
--

LOCK TABLES `wallets` WRITE;
/*!40000 ALTER TABLE `wallets` DISABLE KEYS */;
INSERT INTO `wallets` VALUES
(1,'default','default-0000001-20241110085338-0A44065F',61,'2024-11-10 08:53:38','2024-11-13 14:13:27',1,0,1399703.00),
(3,'default','default-0000002-20241124151806-332A7797',67,'2024-11-24 15:18:06','2024-11-24 15:18:06',1,0,0.00),
(5,'default','default-0000002-20241210161451-5FB710EB',1,'2024-12-10 16:14:51','2024-12-10 16:14:51',1,0,0.00),
(6,'vip','vip-0000001-20241110085338-0A44065F',1,'2024-11-10 08:53:38','2024-12-28 18:10:11',1,0,1388963.00);
/*!40000 ALTER TABLE `wallets` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Dumping routines for database 'v1'
--
/*!50003 SET @saved_sql_mode       = @@sql_mode */ ;
/*!50003 SET sql_mode              = 'IGNORE_SPACE,STRICT_TRANS_TABLES,ERROR_FOR_DIVISION_BY_ZERO,NO_AUTO_CREATE_USER,NO_ENGINE_SUBSTITUTION' */ ;
/*!50003 DROP PROCEDURE IF EXISTS `create_brand` */;
/*!50003 SET @saved_cs_client      = @@character_set_client */ ;
/*!50003 SET @saved_cs_results     = @@character_set_results */ ;
/*!50003 SET @saved_col_connection = @@collation_connection */ ;
/*!50003 SET character_set_client  = utf8mb4 */ ;
/*!50003 SET character_set_results = utf8mb4 */ ;
/*!50003 SET collation_connection  = utf8mb4_general_ci */ ;
DELIMITER ;;
CREATE DEFINER=`pth`@`localhost` PROCEDURE `create_brand`(
    IN p_name VARCHAR(255),
    IN p_description TEXT,
    IN p_is_deleted TINYINT(1),
    IN p_shop_ids VARCHAR(255),
    out new_brand_id bigint
    
)
BEGIN
    DECLARE shop_id bigint default NULL;
    DECLARE shop_exists INT DEFAULT 0;
    DECLARE shop_id_x INT DEFAULT 1;
    DECLARE shop_id_exists INT DEFAULT 0;

   	DECLARE error_code VARCHAR(255) default NULL;
    DECLARE error_message VARCHAR(255) default NULL;
   
   	DECLARE EXIT HANDLER FOR SQLEXCEPTION, sqlwarning
   	BEGIN
	   	GET DIAGNOSTICS CONDITION 1
	   		error_message = MESSAGE_TEXT;
	   	
	   	SELECT error_message as error_message;
   		
	END;

    	INSERT INTO brands (name, description, is_deleted, created_at, updated_at)
    	VALUES (p_name, p_description, p_is_deleted, NOW(), NOW());
   
       SET new_brand_id = LAST_INSERT_ID();
   
       IF p_shop_ids IS NOT NULL THEN
       
           	SET shop_id_exists = LENGTH(p_shop_ids) - LENGTH(REPLACE(p_shop_ids, ',', '')) + 1;
       
        	SELECT COUNT(*) INTO shop_exists
        	FROM shops
        	WHERE FIND_IN_SET(id, REGEXP_REPLACE(p_shop_ids, '\\s+', '')) > 0;
    
        	IF shop_exists = shop_id_exists THEN
            	WHILE shop_id_x <= shop_exists DO
                	SET shop_id = TRIM(SUBSTRING_INDEX(SUBSTRING_INDEX(p_shop_ids, ',', shop_id_x), ',', -1));
        
                	INSERT INTO shop_brands (brand_id, shop_id) VALUES (new_brand_id, shop_id);
        
                	SET shop_id_x = shop_id_x + 1;
            	END WHILE;
           ELSE
               SET error_message = CONCAT('Some of your given shop_ids ', '[', REGEXP_REPLACE(p_shop_ids, '\\s+', ''), ']', ' not found');
              
               SIGNAL SQLSTATE '45000' SET MESSAGE_TEXT = error_message;
           END IF;
       
       END IF;    

END ;;
DELIMITER ;
/*!50003 SET sql_mode              = @saved_sql_mode */ ;
/*!50003 SET character_set_client  = @saved_cs_client */ ;
/*!50003 SET character_set_results = @saved_cs_results */ ;
/*!50003 SET collation_connection  = @saved_col_connection */ ;
/*!50003 SET @saved_sql_mode       = @@sql_mode */ ;
/*!50003 SET sql_mode              = 'IGNORE_SPACE,STRICT_TRANS_TABLES,ERROR_FOR_DIVISION_BY_ZERO,NO_AUTO_CREATE_USER,NO_ENGINE_SUBSTITUTION' */ ;
/*!50003 DROP PROCEDURE IF EXISTS `create_category` */;
/*!50003 SET @saved_cs_client      = @@character_set_client */ ;
/*!50003 SET @saved_cs_results     = @@character_set_results */ ;
/*!50003 SET @saved_col_connection = @@collation_connection */ ;
/*!50003 SET character_set_client  = utf8mb4 */ ;
/*!50003 SET character_set_results = utf8mb4 */ ;
/*!50003 SET collation_connection  = utf8mb4_general_ci */ ;
DELIMITER ;;
CREATE DEFINER=`pth`@`localhost` PROCEDURE `create_category`(
    IN p_name VARCHAR(255),
    IN p_description TEXT,
    IN p_is_deleted TINYINT(1),
    IN p_shop_ids VARCHAR(255),
    out new_category_id bigint
    
)
BEGIN
    DECLARE shop_id bigint default NULL;
    DECLARE shop_exists INT DEFAULT 0;
    DECLARE shop_id_x INT DEFAULT 1;
    DECLARE shop_id_exists INT DEFAULT 0;

   	DECLARE error_code VARCHAR(255) default NULL;
    DECLARE error_message VARCHAR(255) default NULL;
   
   	DECLARE EXIT HANDLER FOR SQLEXCEPTION, sqlwarning
   	BEGIN
	   	GET DIAGNOSTICS CONDITION 1
	   		error_message = MESSAGE_TEXT;
	   	
	   	SELECT error_message as error_message;
   		
	END;

    	INSERT INTO categories (name, description, is_deleted, created_at, updated_at)
    	VALUES (p_name, p_description, p_is_deleted, NOW(), NOW());
   
       SET new_category_id = LAST_INSERT_ID();
   
       IF p_shop_ids IS NOT NULL THEN
       
           	SET shop_id_exists = LENGTH(p_shop_ids) - LENGTH(REPLACE(p_shop_ids, ',', '')) + 1;
       
        	SELECT COUNT(*) INTO shop_exists
        	FROM shops
        	WHERE FIND_IN_SET(id, REGEXP_REPLACE(p_shop_ids, '\\s+', '')) > 0;
    
        	IF shop_exists = shop_id_exists THEN
            	WHILE shop_id_x <= shop_exists DO
                	SET shop_id = TRIM(SUBSTRING_INDEX(SUBSTRING_INDEX(p_shop_ids, ',', shop_id_x), ',', -1));
        
                	INSERT INTO shop_categories (category_id, shop_id) VALUES (new_category_id, shop_id);
        
                	SET shop_id_x = shop_id_x + 1;
            	END WHILE;
           ELSE
               SET error_message = CONCAT('Some of your given shop_ids ', '[', REGEXP_REPLACE(p_shop_ids, '\\s+', ''), ']', ' not found');
              
               SIGNAL SQLSTATE '45000' SET MESSAGE_TEXT = error_message;
           END IF;
       
       END IF;    

END ;;
DELIMITER ;
/*!50003 SET sql_mode              = @saved_sql_mode */ ;
/*!50003 SET character_set_client  = @saved_cs_client */ ;
/*!50003 SET character_set_results = @saved_cs_results */ ;
/*!50003 SET collation_connection  = @saved_col_connection */ ;
/*!50003 SET @saved_sql_mode       = @@sql_mode */ ;
/*!50003 SET sql_mode              = 'IGNORE_SPACE,STRICT_TRANS_TABLES,ERROR_FOR_DIVISION_BY_ZERO,NO_AUTO_CREATE_USER,NO_ENGINE_SUBSTITUTION' */ ;
/*!50003 DROP PROCEDURE IF EXISTS `create_currency` */;
/*!50003 SET @saved_cs_client      = @@character_set_client */ ;
/*!50003 SET @saved_cs_results     = @@character_set_results */ ;
/*!50003 SET @saved_col_connection = @@collation_connection */ ;
/*!50003 SET character_set_client  = utf8mb4 */ ;
/*!50003 SET character_set_results = utf8mb4 */ ;
/*!50003 SET collation_connection  = utf8mb4_general_ci */ ;
DELIMITER ;;
CREATE DEFINER=`pth`@`localhost` PROCEDURE `create_currency`(
    IN p_code VARCHAR(3),
    IN p_name VARCHAR(70),
    IN p_symbol VARCHAR(10),
    IN p_is_deleted TEXT,
    out new_currency_id bigint
    
)
BEGIN

   	DECLARE error_code VARCHAR(255) default NULL;
    DECLARE error_message VARCHAR(255) default NULL;
   
   	DECLARE EXIT HANDLER FOR SQLEXCEPTION, sqlwarning
   	BEGIN
	   	GET DIAGNOSTICS CONDITION 1
	   		error_message = MESSAGE_TEXT;
	   	
	   	SELECT error_message as error_message;
   		
	END;

    	INSERT INTO currencies (code, name, symbol, is_deleted, created_at, updated_at)
    	VALUES (p_code, p_name, p_symbol, p_is_deleted, NOW(), NOW());
   
       SET new_currency_id = LAST_INSERT_ID();  

END ;;
DELIMITER ;
/*!50003 SET sql_mode              = @saved_sql_mode */ ;
/*!50003 SET character_set_client  = @saved_cs_client */ ;
/*!50003 SET character_set_results = @saved_cs_results */ ;
/*!50003 SET collation_connection  = @saved_col_connection */ ;
/*!50003 SET @saved_sql_mode       = @@sql_mode */ ;
/*!50003 SET sql_mode              = 'IGNORE_SPACE,STRICT_TRANS_TABLES,ERROR_FOR_DIVISION_BY_ZERO,NO_AUTO_CREATE_USER,NO_ENGINE_SUBSTITUTION' */ ;
/*!50003 DROP PROCEDURE IF EXISTS `create_gallery` */;
/*!50003 SET @saved_cs_client      = @@character_set_client */ ;
/*!50003 SET @saved_cs_results     = @@character_set_results */ ;
/*!50003 SET @saved_col_connection = @@collation_connection */ ;
/*!50003 SET character_set_client  = utf8mb4 */ ;
/*!50003 SET character_set_results = utf8mb4 */ ;
/*!50003 SET collation_connection  = utf8mb4_general_ci */ ;
DELIMITER ;;
CREATE DEFINER=`pth`@`localhost` PROCEDURE `create_gallery`(
    IN p_related_id BIGINT,
    IN p_title VARCHAR(255),
    IN p_description TEXT,
    IN p_image_path VARCHAR(255),
    out new_gallery_id bigint
    
)
BEGIN
	DECLARE error_message VARCHAR(255) DEFAULT NULL;
	
   	DECLARE EXIT HANDLER FOR SQLEXCEPTION, sqlwarning
   	BEGIN
	   	GET DIAGNOSTICS CONDITION 1
	   		error_message = MESSAGE_TEXT;
	   	
	   	SELECT error_message as error_message;
   		
	END;

    	INSERT INTO roles (related_id, title, description, image_path, created_at, updated_at)
    	VALUES (p_related_id, p_title, p_description, p_image_path , NOW(), NOW());
   
       SET new_gallery_id = LAST_INSERT_ID();    

END ;;
DELIMITER ;
/*!50003 SET sql_mode              = @saved_sql_mode */ ;
/*!50003 SET character_set_client  = @saved_cs_client */ ;
/*!50003 SET character_set_results = @saved_cs_results */ ;
/*!50003 SET collation_connection  = @saved_col_connection */ ;
/*!50003 SET @saved_sql_mode       = @@sql_mode */ ;
/*!50003 SET sql_mode              = 'IGNORE_SPACE,STRICT_TRANS_TABLES,ERROR_FOR_DIVISION_BY_ZERO,NO_AUTO_CREATE_USER,NO_ENGINE_SUBSTITUTION' */ ;
/*!50003 DROP PROCEDURE IF EXISTS `create_menu` */;
/*!50003 SET @saved_cs_client      = @@character_set_client */ ;
/*!50003 SET @saved_cs_results     = @@character_set_results */ ;
/*!50003 SET @saved_col_connection = @@collation_connection */ ;
/*!50003 SET character_set_client  = utf8mb4 */ ;
/*!50003 SET character_set_results = utf8mb4 */ ;
/*!50003 SET collation_connection  = utf8mb4_general_ci */ ;
DELIMITER ;;
CREATE DEFINER=`pth`@`localhost` PROCEDURE `create_menu`(
    IN p_title VARCHAR(255),
    IN p_icon VARCHAR(255),
    IN p_url VARCHAR(255),
    IN p_order_number INT,
    IN p_parent_id bigint,
    IN p_role_id bigint,
    IN p_is_deleted TINYINT(1),
    out new_menu_id bigint

    
)
BEGIN

   	DECLARE error_code VARCHAR(255) default NULL;
    DECLARE error_message VARCHAR(255) default NULL;
   
   	DECLARE EXIT HANDLER FOR SQLEXCEPTION, sqlwarning
   	BEGIN
	   	GET DIAGNOSTICS CONDITION 1
	   		error_message = MESSAGE_TEXT;
	   	
	   	SELECT error_message as error_message;
   		
	END;

    	INSERT INTO menus (title, icon, url, order_number, parent_id, role_id, is_deleted, created_at, updated_at)
    	VALUES (p_title, p_icon, p_url, p_order_number, p_parent_id, p_role_id, p_is_deleted, NOW(), NOW());
   
       SET new_menu_id = LAST_INSERT_ID();  

END ;;
DELIMITER ;
/*!50003 SET sql_mode              = @saved_sql_mode */ ;
/*!50003 SET character_set_client  = @saved_cs_client */ ;
/*!50003 SET character_set_results = @saved_cs_results */ ;
/*!50003 SET collation_connection  = @saved_col_connection */ ;
/*!50003 SET @saved_sql_mode       = @@sql_mode */ ;
/*!50003 SET sql_mode              = 'IGNORE_SPACE,STRICT_TRANS_TABLES,ERROR_FOR_DIVISION_BY_ZERO,NO_AUTO_CREATE_USER,NO_ENGINE_SUBSTITUTION' */ ;
/*!50003 DROP PROCEDURE IF EXISTS `create_order` */;
/*!50003 SET @saved_cs_client      = @@character_set_client */ ;
/*!50003 SET @saved_cs_results     = @@character_set_results */ ;
/*!50003 SET @saved_col_connection = @@collation_connection */ ;
/*!50003 SET character_set_client  = utf8mb4 */ ;
/*!50003 SET character_set_results = utf8mb4 */ ;
/*!50003 SET collation_connection  = utf8mb4_general_ci */ ;
DELIMITER ;;
CREATE DEFINER=`pth`@`localhost` PROCEDURE `create_order`(
    IN p_order_ref VARCHAR(255),
    IN p_total_price DECIMAL(15,2),
    IN p_description TEXT,
    IN p_status ENUM('PENDING', 'SUCCESS', 'FAILED', 'DEFERRED'),
    IN p_payment_type ENUM('CASH', 'CREDIT_CARD', 'BANK_TRANSFER'),
    IN p_received_amount DECIMAL(15,2),
    IN p_operated_at DATETIME,
    IN p_operated_id BIGINT,
    IN p_customer_id BIGINT,
    IN p_vat_id BIGINT,
    IN p_is_deleted TINYINT(1),
    IN p_order_details JSON,
    IN p_total_price_with_vat DECIMAL(15,2),
    out new_order_id bigint
    
)
BEGIN

   	DECLARE error_code VARCHAR(255) default NULL;
    DECLARE error_message VARCHAR(255) default NULL;
   
    DECLARE cur_index INT DEFAULT 0;
    DECLARE details_count INT DEFAULT JSON_LENGTH(p_order_details);
	DECLARE product_stock_id INT;
	DECLARE quantity INT;
	DECLARE latest_stock INT;
	DECLARE price DECIMAL(15, 2);
   
   	DECLARE EXIT HANDLER FOR SQLEXCEPTION, sqlwarning
   	BEGIN
	   	GET DIAGNOSTICS CONDITION 1
	   		error_message = MESSAGE_TEXT;
	   	
	   	SELECT error_message as error_message;
   		
	END;

    	INSERT INTO orders (order_ref, total_price, total_price_with_vat, description, status, payment_type, received_amount, operated_at,
    	operated_id, customer_id, vat_id, is_deleted, created_at, updated_at)
    	VALUES (p_order_ref, p_total_price, p_total_price_with_vat, p_description, p_status, p_payment_type, p_received_amount, p_operated_at,
    	p_operated_id, p_customer_id, p_vat_id, p_is_deleted, NOW(), NOW());
   
       SET new_order_id = LAST_INSERT_ID();  
      
    WHILE cur_index < details_count DO
        SET product_stock_id = JSON_EXTRACT(p_order_details, CONCAT('$[', cur_index, '].product_stock_id'));
        SET quantity = JSON_EXTRACT(p_order_details, CONCAT('$[', cur_index, '].quantity'));
        SET latest_stock = JSON_EXTRACT(p_order_details, CONCAT('$[', cur_index, '].latest_stock'));
        SET price = JSON_EXTRACT(p_order_details, CONCAT('$[', cur_index, '].price'));

        INSERT INTO order_details (order_id, product_stock_id, quantity, latest_stock, price)
        VALUES (new_order_id, product_stock_id, quantity, latest_stock, price);

        SET cur_index = cur_index + 1;
       
    END WHILE;      

END ;;
DELIMITER ;
/*!50003 SET sql_mode              = @saved_sql_mode */ ;
/*!50003 SET character_set_client  = @saved_cs_client */ ;
/*!50003 SET character_set_results = @saved_cs_results */ ;
/*!50003 SET collation_connection  = @saved_col_connection */ ;
/*!50003 SET @saved_sql_mode       = @@sql_mode */ ;
/*!50003 SET sql_mode              = 'IGNORE_SPACE,STRICT_TRANS_TABLES,ERROR_FOR_DIVISION_BY_ZERO,NO_AUTO_CREATE_USER,NO_ENGINE_SUBSTITUTION' */ ;
/*!50003 DROP PROCEDURE IF EXISTS `create_product` */;
/*!50003 SET @saved_cs_client      = @@character_set_client */ ;
/*!50003 SET @saved_cs_results     = @@character_set_results */ ;
/*!50003 SET @saved_col_connection = @@collation_connection */ ;
/*!50003 SET character_set_client  = utf8mb4 */ ;
/*!50003 SET character_set_results = utf8mb4 */ ;
/*!50003 SET collation_connection  = utf8mb4_general_ci */ ;
DELIMITER ;;
CREATE DEFINER=`pth`@`localhost` PROCEDURE `create_product`(
    IN p_name VARCHAR(255),
    IN p_original_main_image_file_name VARCHAR(255),
    IN p_main_image_path VARCHAR(255),
    IN p_category_id BIGINT,
    IN p_type_id BIGINT,
	IN p_brand_id BIGINT,
    IN p_description TEXT,
    IN p_is_deleted TINYINT(1),
    IN p_shop_ids VARCHAR(255),
    out new_product_id bigint
    
)
BEGIN
    DECLARE shop_id bigint default NULL;
    DECLARE shop_exists INT DEFAULT 0;
    DECLARE shop_id_x INT DEFAULT 1;
    DECLARE shop_id_exists INT DEFAULT 0;

   	DECLARE error_code VARCHAR(255) default NULL;
    DECLARE error_message VARCHAR(255) default NULL;
   
   	DECLARE EXIT HANDLER FOR SQLEXCEPTION, sqlwarning
   	BEGIN
	   	GET DIAGNOSTICS CONDITION 1
	   		error_message = MESSAGE_TEXT;
	   	
	   	SELECT error_message as error_message;
   		
	END;

    	INSERT INTO products (name, original_main_image_file_name, main_image_path, category_id, type_id, brand_id, description, is_deleted, created_at, updated_at)
    	VALUES (p_name, p_original_main_image_file_name, p_main_image_path, p_category_id, p_type_id, p_brand_id, p_description, p_is_deleted, NOW(), NOW());
   
       SET new_product_id = LAST_INSERT_ID();
   
       IF p_shop_ids IS NOT NULL THEN
       
           	SET shop_id_exists = LENGTH(p_shop_ids) - LENGTH(REPLACE(p_shop_ids, ',', '')) + 1;
       
        	SELECT COUNT(*) INTO shop_exists
        	FROM shops
        	WHERE FIND_IN_SET(id, REGEXP_REPLACE(p_shop_ids, '\\s+', '')) > 0;
    
        	IF shop_exists = shop_id_exists THEN
            	WHILE shop_id_x <= shop_exists DO
                	SET shop_id = TRIM(SUBSTRING_INDEX(SUBSTRING_INDEX(p_shop_ids, ',', shop_id_x), ',', -1));
        
                	INSERT INTO shop_products (product_id, shop_id) VALUES (new_product_id, shop_id);
        
                	SET shop_id_x = shop_id_x + 1;
            	END WHILE;
           ELSE
               SET error_message = CONCAT('Some of your given shop_ids ', '[', REGEXP_REPLACE(p_shop_ids, '\\s+', ''), ']', ' not found');
              
               SIGNAL SQLSTATE '45000' SET MESSAGE_TEXT = error_message;
           END IF;
       
       END IF;    

END ;;
DELIMITER ;
/*!50003 SET sql_mode              = @saved_sql_mode */ ;
/*!50003 SET character_set_client  = @saved_cs_client */ ;
/*!50003 SET character_set_results = @saved_cs_results */ ;
/*!50003 SET collation_connection  = @saved_col_connection */ ;
/*!50003 SET @saved_sql_mode       = @@sql_mode */ ;
/*!50003 SET sql_mode              = 'IGNORE_SPACE,STRICT_TRANS_TABLES,ERROR_FOR_DIVISION_BY_ZERO,NO_AUTO_CREATE_USER,NO_ENGINE_SUBSTITUTION' */ ;
/*!50003 DROP PROCEDURE IF EXISTS `create_product_stock` */;
/*!50003 SET @saved_cs_client      = @@character_set_client */ ;
/*!50003 SET @saved_cs_results     = @@character_set_results */ ;
/*!50003 SET @saved_col_connection = @@collation_connection */ ;
/*!50003 SET character_set_client  = utf8mb4 */ ;
/*!50003 SET character_set_results = utf8mb4 */ ;
/*!50003 SET collation_connection  = utf8mb4_general_ci */ ;
DELIMITER ;;
CREATE DEFINER=`pth`@`localhost` PROCEDURE `create_product_stock`(
    IN p_price DECIMAL(15,2),
    IN p_quantity INT(11),
    IN p_product_id BIGINT,
    IN p_size_id BIGINT,
    IN p_description TEXT,
    IN p_is_deleted TINYINT(1),
    IN p_shop_id BIGINT,
    out new_product_stock_id bigint
    
)
BEGIN

   	DECLARE error_code VARCHAR(255) default NULL;
    DECLARE error_message VARCHAR(255) default NULL;
   
   	DECLARE EXIT HANDLER FOR SQLEXCEPTION, sqlwarning
   	BEGIN
	   	GET DIAGNOSTICS CONDITION 1
	   		error_message = MESSAGE_TEXT;
	   	
	   	SELECT error_message as error_message;
   		
	END;

    	INSERT INTO product_stocks (price, quantity, product_id, size_id, description, is_deleted, shop_id, created_at, updated_at)
    	VALUES (p_price, p_quantity, p_product_id, p_size_id, p_description, p_is_deleted, p_shop_id, NOW(), NOW());
   
       SET new_product_stock_id = LAST_INSERT_ID();  

END ;;
DELIMITER ;
/*!50003 SET sql_mode              = @saved_sql_mode */ ;
/*!50003 SET character_set_client  = @saved_cs_client */ ;
/*!50003 SET character_set_results = @saved_cs_results */ ;
/*!50003 SET collation_connection  = @saved_col_connection */ ;
/*!50003 SET @saved_sql_mode       = @@sql_mode */ ;
/*!50003 SET sql_mode              = 'IGNORE_SPACE,STRICT_TRANS_TABLES,ERROR_FOR_DIVISION_BY_ZERO,NO_AUTO_CREATE_USER,NO_ENGINE_SUBSTITUTION' */ ;
/*!50003 DROP PROCEDURE IF EXISTS `create_role` */;
/*!50003 SET @saved_cs_client      = @@character_set_client */ ;
/*!50003 SET @saved_cs_results     = @@character_set_results */ ;
/*!50003 SET @saved_col_connection = @@collation_connection */ ;
/*!50003 SET character_set_client  = utf8mb4 */ ;
/*!50003 SET character_set_results = utf8mb4 */ ;
/*!50003 SET collation_connection  = utf8mb4_general_ci */ ;
DELIMITER ;;
CREATE DEFINER=`pth`@`localhost` PROCEDURE `create_role`(
    IN p_name VARCHAR(50),
    IN p_description TEXT,
    IN p_is_deleted TINYINT(1),
    out new_role_id bigint
    
)
BEGIN

   	DECLARE error_code VARCHAR(255) default NULL;
    DECLARE error_message VARCHAR(255) default NULL;
   
   	DECLARE EXIT HANDLER FOR SQLEXCEPTION, sqlwarning
   	BEGIN
	   	GET DIAGNOSTICS CONDITION 1
	   		error_message = MESSAGE_TEXT;
	   	
	   	SELECT error_message as error_message;
   		
	END;

    	INSERT INTO roles (name, description, is_deleted, created_at, updated_at)
    	VALUES (p_name, p_description, p_is_deleted, NOW(), NOW());
   
       SET new_role_id = LAST_INSERT_ID();  

END ;;
DELIMITER ;
/*!50003 SET sql_mode              = @saved_sql_mode */ ;
/*!50003 SET character_set_client  = @saved_cs_client */ ;
/*!50003 SET character_set_results = @saved_cs_results */ ;
/*!50003 SET collation_connection  = @saved_col_connection */ ;
/*!50003 SET @saved_sql_mode       = @@sql_mode */ ;
/*!50003 SET sql_mode              = 'IGNORE_SPACE,STRICT_TRANS_TABLES,ERROR_FOR_DIVISION_BY_ZERO,NO_AUTO_CREATE_USER,NO_ENGINE_SUBSTITUTION' */ ;
/*!50003 DROP PROCEDURE IF EXISTS `create_session` */;
/*!50003 SET @saved_cs_client      = @@character_set_client */ ;
/*!50003 SET @saved_cs_results     = @@character_set_results */ ;
/*!50003 SET @saved_col_connection = @@collation_connection */ ;
/*!50003 SET character_set_client  = utf8mb4 */ ;
/*!50003 SET character_set_results = utf8mb4 */ ;
/*!50003 SET collation_connection  = utf8mb4_general_ci */ ;
DELIMITER ;;
CREATE DEFINER=`pth`@`localhost` PROCEDURE `create_session`(
    IN p_auth_token VARCHAR(255),
    IN p_auth_token_expiry DATETIME,
    IN p_refresh_token VARCHAR(255),
    IN p_refresh_token_expiry DATETIME,
    IN p_user_agent VARCHAR(255),
    IN p_ip_address VARCHAR(255),
    IN p_user_id BIGINT,
    IN p_is_deleted TINYINT(1),
    out new_session_id bigint
    
)
BEGIN

   	DECLARE error_code VARCHAR(255) default NULL;
    DECLARE error_message VARCHAR(255) default NULL;
   
   	DECLARE EXIT HANDLER FOR SQLEXCEPTION, sqlwarning
   	BEGIN
	   	GET DIAGNOSTICS CONDITION 1
	   		error_message = MESSAGE_TEXT;
	   	
	   	SELECT error_message as error_message;
   		
	END;

    	INSERT INTO sessions (auth_token, auth_token_expiry, refresh_token, refresh_token_expiry, user_agent, ip_address, user_id, is_deleted, created_at, updated_at)
    	VALUES (p_auth_token, p_auth_token_expiry, p_refresh_token, p_refresh_token_expiry, p_user_agent, p_ip_address, p_user_id, p_is_deleted, NOW(), NOW());
   
       SET new_session_id = LAST_INSERT_ID();  

END ;;
DELIMITER ;
/*!50003 SET sql_mode              = @saved_sql_mode */ ;
/*!50003 SET character_set_client  = @saved_cs_client */ ;
/*!50003 SET character_set_results = @saved_cs_results */ ;
/*!50003 SET collation_connection  = @saved_col_connection */ ;
/*!50003 SET @saved_sql_mode       = @@sql_mode */ ;
/*!50003 SET sql_mode              = 'IGNORE_SPACE,STRICT_TRANS_TABLES,ERROR_FOR_DIVISION_BY_ZERO,NO_AUTO_CREATE_USER,NO_ENGINE_SUBSTITUTION' */ ;
/*!50003 DROP PROCEDURE IF EXISTS `create_shop` */;
/*!50003 SET @saved_cs_client      = @@character_set_client */ ;
/*!50003 SET @saved_cs_results     = @@character_set_results */ ;
/*!50003 SET @saved_col_connection = @@collation_connection */ ;
/*!50003 SET character_set_client  = utf8mb4 */ ;
/*!50003 SET character_set_results = utf8mb4 */ ;
/*!50003 SET collation_connection  = utf8mb4_general_ci */ ;
DELIMITER ;;
CREATE DEFINER=`pth`@`localhost` PROCEDURE `create_shop`(
    IN p_subscription_tracking_id BIGINT,
    IN p_name VARCHAR(255),
    IN p_description TEXT,
    IN p_address VARCHAR(255),
    IN p_phone VARCHAR(255),
    IN p_email VARCHAR(255),
    IN p_website VARCHAR(255),
    IN p_logo_image_path VARCHAR(255),
    IN p_is_active TINYINT(1),
    out new_subscription_tracking_id bigint
    
)
BEGIN
	DECLARE error_message VARCHAR(255) DEFAULT NULL;
	
   	DECLARE EXIT HANDLER FOR SQLEXCEPTION, sqlwarning
   	BEGIN
	   	GET DIAGNOSTICS CONDITION 1
	   		error_message = MESSAGE_TEXT;
	   	
	   	SELECT error_message as error_message;
   		
	END;

    	INSERT INTO shops (subscription_tracking_id , name , description , address , phone, email, website, logo_image_path, is_active, created_at, updated_at)
    	VALUES (p_subscription_tracking_id , p_name , p_description , p_address , p_phone, p_email, p_website, p_logo_image_path, p_is_active, NOW(), NOW());
   
       SET new_subscription_tracking_id = LAST_INSERT_ID();    

END ;;
DELIMITER ;
/*!50003 SET sql_mode              = @saved_sql_mode */ ;
/*!50003 SET character_set_client  = @saved_cs_client */ ;
/*!50003 SET character_set_results = @saved_cs_results */ ;
/*!50003 SET collation_connection  = @saved_col_connection */ ;
/*!50003 SET @saved_sql_mode       = @@sql_mode */ ;
/*!50003 SET sql_mode              = 'IGNORE_SPACE,STRICT_TRANS_TABLES,ERROR_FOR_DIVISION_BY_ZERO,NO_AUTO_CREATE_USER,NO_ENGINE_SUBSTITUTION' */ ;
/*!50003 DROP PROCEDURE IF EXISTS `create_size` */;
/*!50003 SET @saved_cs_client      = @@character_set_client */ ;
/*!50003 SET @saved_cs_results     = @@character_set_results */ ;
/*!50003 SET @saved_col_connection = @@collation_connection */ ;
/*!50003 SET character_set_client  = utf8mb4 */ ;
/*!50003 SET character_set_results = utf8mb4 */ ;
/*!50003 SET collation_connection  = utf8mb4_general_ci */ ;
DELIMITER ;;
CREATE DEFINER=`pth`@`localhost` PROCEDURE `create_size`(
    IN p_name VARCHAR(255),
    IN p_description TEXT,
    IN p_is_deleted TINYINT(1),
    IN p_shop_ids VARCHAR(255),
    out new_size_id bigint
    
)
BEGIN
    DECLARE shop_id bigint default NULL;
    DECLARE shop_exists INT DEFAULT 0;
    DECLARE shop_id_x INT DEFAULT 1;
    DECLARE shop_id_exists INT DEFAULT 0;

   	DECLARE error_code VARCHAR(255) default NULL;
    DECLARE error_message VARCHAR(255) default NULL;
   
   	DECLARE EXIT HANDLER FOR SQLEXCEPTION, sqlwarning
   	BEGIN
	   	GET DIAGNOSTICS CONDITION 1
	   		error_message = MESSAGE_TEXT;
	   	
	   	SELECT error_message as error_message;
   		
	END;

    	INSERT INTO sizes (name, description, is_deleted, created_at, updated_at)
    	VALUES (p_name, p_description, p_is_deleted, NOW(), NOW());
   
       SET new_size_id = LAST_INSERT_ID();
   
       IF p_shop_ids IS NOT NULL THEN
       
           	SET shop_id_exists = LENGTH(p_shop_ids) - LENGTH(REPLACE(p_shop_ids, ',', '')) + 1;
       
        	SELECT COUNT(*) INTO shop_exists
        	FROM shops
        	WHERE FIND_IN_SET(id, REGEXP_REPLACE(p_shop_ids, '\\s+', '')) > 0;
    
        	IF shop_exists = shop_id_exists THEN
            	WHILE shop_id_x <= shop_exists DO
                	SET shop_id = TRIM(SUBSTRING_INDEX(SUBSTRING_INDEX(p_shop_ids, ',', shop_id_x), ',', -1));
        
                	INSERT INTO shop_sizes (size_id, shop_id) VALUES (new_size_id, shop_id);
        
                	SET shop_id_x = shop_id_x + 1;
            	END WHILE;
           ELSE
               SET error_message = CONCAT('Some of your given shop_ids ', '[', REGEXP_REPLACE(p_shop_ids, '\\s+', ''), ']', ' not found');
              
               SIGNAL SQLSTATE '45000' SET MESSAGE_TEXT = error_message;
           END IF;
       
       END IF;    

END ;;
DELIMITER ;
/*!50003 SET sql_mode              = @saved_sql_mode */ ;
/*!50003 SET character_set_client  = @saved_cs_client */ ;
/*!50003 SET character_set_results = @saved_cs_results */ ;
/*!50003 SET collation_connection  = @saved_col_connection */ ;
/*!50003 SET @saved_sql_mode       = @@sql_mode */ ;
/*!50003 SET sql_mode              = 'IGNORE_SPACE,STRICT_TRANS_TABLES,ERROR_FOR_DIVISION_BY_ZERO,NO_AUTO_CREATE_USER,NO_ENGINE_SUBSTITUTION' */ ;
/*!50003 DROP PROCEDURE IF EXISTS `create_subscription_payment` */;
/*!50003 SET @saved_cs_client      = @@character_set_client */ ;
/*!50003 SET @saved_cs_results     = @@character_set_results */ ;
/*!50003 SET @saved_col_connection = @@collation_connection */ ;
/*!50003 SET character_set_client  = utf8mb4 */ ;
/*!50003 SET character_set_results = utf8mb4 */ ;
/*!50003 SET collation_connection  = utf8mb4_general_ci */ ;
DELIMITER ;;
CREATE DEFINER=`pth`@`localhost` PROCEDURE `create_subscription_payment`(
    IN p_user_id BIGINT,
    IN p_subscription_plan_id BIGINT,
    IN p_amount_paid DECIMAL(15,2),
    IN p_status ENUM('UPGRADE', 'DOWNGRADE', 'NORMAL', 'RENEW', 'CANCEL'),
    IN p_description TEXT,
    out new_subscription_payment_id bigint
    
)
BEGIN
	DECLARE error_message VARCHAR(255) DEFAULT NULL;
	
   	DECLARE EXIT HANDLER FOR SQLEXCEPTION, sqlwarning
   	BEGIN
	   	GET DIAGNOSTICS CONDITION 1
	   		error_message = MESSAGE_TEXT;
	   	
	   	SELECT error_message as error_message;
   		
	END;

    	INSERT INTO subscription_payments (user_id, subscription_plan_id , amount_paid, status, description, created_at, updated_at)
    	VALUES (p_user_id, p_subscription_plan_id , p_amount_paid, p_status, p_description , NOW(), NOW());
   
       SET new_subscription_payment_id = LAST_INSERT_ID();    
    

END ;;
DELIMITER ;
/*!50003 SET sql_mode              = @saved_sql_mode */ ;
/*!50003 SET character_set_client  = @saved_cs_client */ ;
/*!50003 SET character_set_results = @saved_cs_results */ ;
/*!50003 SET collation_connection  = @saved_col_connection */ ;
/*!50003 SET @saved_sql_mode       = @@sql_mode */ ;
/*!50003 SET sql_mode              = 'IGNORE_SPACE,STRICT_TRANS_TABLES,ERROR_FOR_DIVISION_BY_ZERO,NO_AUTO_CREATE_USER,NO_ENGINE_SUBSTITUTION' */ ;
/*!50003 DROP PROCEDURE IF EXISTS `create_subscription_plan` */;
/*!50003 SET @saved_cs_client      = @@character_set_client */ ;
/*!50003 SET @saved_cs_results     = @@character_set_results */ ;
/*!50003 SET @saved_col_connection = @@collation_connection */ ;
/*!50003 SET character_set_client  = utf8mb4 */ ;
/*!50003 SET character_set_results = utf8mb4 */ ;
/*!50003 SET collation_connection  = utf8mb4_general_ci */ ;
DELIMITER ;;
CREATE DEFINER=`pth`@`localhost` PROCEDURE `create_subscription_plan`(
    IN p_name VARCHAR(50),
    IN p_price DECIMAL(15,2),
    IN p_description TEXT,
    IN p_duration_in_days INT,
    IN p_shop_limit INT,
    IN p_user_limit INT,
    out new_subscription_plan_id bigint
    
)
BEGIN
	DECLARE error_message VARCHAR(255) DEFAULT NULL;
	
   	DECLARE EXIT HANDLER FOR SQLEXCEPTION, sqlwarning
   	BEGIN
	   	GET DIAGNOSTICS CONDITION 1
	   		error_message = MESSAGE_TEXT;
	   	
	   	SELECT error_message as error_message;
   		
	END;


    	INSERT INTO subscription_plans (name, price , description, duration_in_days, shop_limit, user_limit, created_at, updated_at)
    	VALUES (p_name, p_price, p_description , p_duration_in_days, p_shop_limit, p_user_limit, NOW(), NOW());
   
       SET new_subscription_plan_id = LAST_INSERT_ID();    

END ;;
DELIMITER ;
/*!50003 SET sql_mode              = @saved_sql_mode */ ;
/*!50003 SET character_set_client  = @saved_cs_client */ ;
/*!50003 SET character_set_results = @saved_cs_results */ ;
/*!50003 SET collation_connection  = @saved_col_connection */ ;
/*!50003 SET @saved_sql_mode       = @@sql_mode */ ;
/*!50003 SET sql_mode              = 'IGNORE_SPACE,STRICT_TRANS_TABLES,ERROR_FOR_DIVISION_BY_ZERO,NO_AUTO_CREATE_USER,NO_ENGINE_SUBSTITUTION' */ ;
/*!50003 DROP PROCEDURE IF EXISTS `create_subscription_tracking` */;
/*!50003 SET @saved_cs_client      = @@character_set_client */ ;
/*!50003 SET @saved_cs_results     = @@character_set_results */ ;
/*!50003 SET @saved_col_connection = @@collation_connection */ ;
/*!50003 SET character_set_client  = utf8mb4 */ ;
/*!50003 SET character_set_results = utf8mb4 */ ;
/*!50003 SET collation_connection  = utf8mb4_general_ci */ ;
DELIMITER ;;
CREATE DEFINER=`pth`@`localhost` PROCEDURE `create_subscription_tracking`(
    IN p_user_id BIGINT,
    IN p_subscription_payment_id BIGINT,
    IN p_amount_paid DECIMAL(15,2),
    IN p_description TEXT,
    IN p_status ENUM('ACTIVE', 'EXPIRED', 'CANCALED', 'PAUSED'),
    IN p_auto_renew TINYINT(1),
    IN p_start_date DATETIME,
    IN p_end_date DATETIME,
    IN p_shop_limit INT,
    IN p_user_limit INT,
    IN p_current_shop_count INT,
    IN p_current_user_count INT,
    out new_subscription_tracking_id bigint
    
)
BEGIN
	DECLARE error_message VARCHAR(255) DEFAULT NULL;
	
   	DECLARE EXIT HANDLER FOR SQLEXCEPTION, sqlwarning
   	BEGIN
	   	GET DIAGNOSTICS CONDITION 1
	   		error_message = MESSAGE_TEXT;
	   	
	   	SELECT error_message as error_message;
   		
	END;

    	INSERT INTO subscription_trackings (user_id, subscription_payment_id , amount_paid, description, status, auto_renew, start_date, end_date, shop_limit, user_limit, current_shop_limit, current_user_limit, created_at, updated_at)
    	VALUES (p_user_id, p_subscription_payment_id , p_amount_paid, p_description, p_status, p_auto_renew, p_start_date, p_end_date , p_shop_limit, p_user_limit, p_current_shop_limit, p_current_user_limit, NOW(), NOW());
   
       SET new_subscription_tracking_id = LAST_INSERT_ID();    
    

END ;;
DELIMITER ;
/*!50003 SET sql_mode              = @saved_sql_mode */ ;
/*!50003 SET character_set_client  = @saved_cs_client */ ;
/*!50003 SET character_set_results = @saved_cs_results */ ;
/*!50003 SET collation_connection  = @saved_col_connection */ ;
/*!50003 SET @saved_sql_mode       = @@sql_mode */ ;
/*!50003 SET sql_mode              = 'IGNORE_SPACE,STRICT_TRANS_TABLES,ERROR_FOR_DIVISION_BY_ZERO,NO_AUTO_CREATE_USER,NO_ENGINE_SUBSTITUTION' */ ;
/*!50003 DROP PROCEDURE IF EXISTS `create_the_next_step_from_current_approved_loan_approval` */;
/*!50003 SET @saved_cs_client      = @@character_set_client */ ;
/*!50003 SET @saved_cs_results     = @@character_set_results */ ;
/*!50003 SET @saved_col_connection = @@collation_connection */ ;
/*!50003 SET character_set_client  = utf8mb4 */ ;
/*!50003 SET character_set_results = utf8mb4 */ ;
/*!50003 SET collation_connection  = utf8mb4_general_ci */ ;
DELIMITER ;;
CREATE DEFINER=`pth`@`localhost` PROCEDURE `create_the_next_step_from_current_approved_loan_approval`(
IN p_approved_id BIGINT,
IN p_approved_loan_approval_id BIGINT,
OUT new_loan_approval_id BIGINT
)
BEGIN
	
	DECLARE error_code VARCHAR(255) default NULL;
    DECLARE error_message VARCHAR(255) default NULL;
   	DECLARE is_result TINYINT(1) default NULL;
   	DECLARE active_loan_id BIGINT default NULL;
   	DECLARE current_loan_progress_type_id BIGINT default NULL;
   	DECLARE next_loan_progress_type_id BIGINT default NULL;
   
   
   	DECLARE EXIT HANDLER FOR SQLEXCEPTION, sqlwarning
   	BEGIN
	   	GET DIAGNOSTICS CONDITION 1
	   		error_message = MESSAGE_TEXT;
	   	
	   	SELECT error_message as error_message;
	END;
   		
	 SELECT lpt.is_result, lpt.id, la.loan_id INTO is_result, current_loan_progress_type_id, active_loan_id FROM loan_approvals la
	LEFT JOIN loan_progress_types lpt ON lpt.id = la.loan_progress_type_id WHERE la.id = p_approved_loan_approval_id;

	
	IF is_result IS NOT NULL THEN
	
		SELECT lpt.id INTO next_loan_progress_type_id FROM loan_progress_types lpt WHERE lpt.order_number
	> (
		SELECT order_number FROM loan_progress_types lpt WHERE lpt.id = current_loan_progress_type_id
	) AND lpt.is_result IS NOT TRUE ORDER BY order_number ASC LIMIT 1;

	IF next_loan_progress_type_id IS NOT NULL THEN
		INSERT INTO loan_approvals (approve_completed_date, comment, file_path, status, loan_id, loan_progress_type_id,
approved_by_id, sent_by_id, is_deleted, created_at, updated_at)
    	VALUES (NULL, NULL, p_file_path, "PENDING", active_loan_id, next_loan_progress_type_id,
    p_approved_id, NULL, 0, NOW(), NOW());
   	SET new_loan_approval_id = LAST_INSERT_ID();  
   	ELSE
   		SET error_message = 'The next loan progress type not found';
              
        SIGNAL SQLSTATE '45000' SET MESSAGE_TEXT = error_message;
	END IF;

	ELSE
		SET error_message = 'Loan approval not found';
              
        SIGNAL SQLSTATE '45000' SET MESSAGE_TEXT = error_message;
	
	END IF;
	
END ;;
DELIMITER ;
/*!50003 SET sql_mode              = @saved_sql_mode */ ;
/*!50003 SET character_set_client  = @saved_cs_client */ ;
/*!50003 SET character_set_results = @saved_cs_results */ ;
/*!50003 SET collation_connection  = @saved_col_connection */ ;
/*!50003 SET @saved_sql_mode       = @@sql_mode */ ;
/*!50003 SET sql_mode              = 'IGNORE_SPACE,STRICT_TRANS_TABLES,ERROR_FOR_DIVISION_BY_ZERO,NO_AUTO_CREATE_USER,NO_ENGINE_SUBSTITUTION' */ ;
/*!50003 DROP PROCEDURE IF EXISTS `create_type` */;
/*!50003 SET @saved_cs_client      = @@character_set_client */ ;
/*!50003 SET @saved_cs_results     = @@character_set_results */ ;
/*!50003 SET @saved_col_connection = @@collation_connection */ ;
/*!50003 SET character_set_client  = utf8mb4 */ ;
/*!50003 SET character_set_results = utf8mb4 */ ;
/*!50003 SET collation_connection  = utf8mb4_general_ci */ ;
DELIMITER ;;
CREATE DEFINER=`pth`@`localhost` PROCEDURE `create_type`(
    IN p_name VARCHAR(255),
    IN p_description TEXT,
    IN p_is_deleted TINYINT(1),
    IN p_shop_ids VARCHAR(255),
    out new_type_id bigint
    
)
BEGIN
    DECLARE shop_id bigint default NULL;
    DECLARE shop_exists INT DEFAULT 0;
    DECLARE shop_id_x INT DEFAULT 1;
    DECLARE shop_id_exists INT DEFAULT 0;

   	DECLARE error_code VARCHAR(255) default NULL;
    DECLARE error_message VARCHAR(255) default NULL;
   
   	DECLARE EXIT HANDLER FOR SQLEXCEPTION, sqlwarning
   	BEGIN
	   	GET DIAGNOSTICS CONDITION 1
	   		error_message = MESSAGE_TEXT;
	   	
	   	SELECT error_message as error_message;
   		
	END;

    	INSERT INTO types (name, description, is_deleted, created_at, updated_at)
    	VALUES (p_name, p_description, p_is_deleted, NOW(), NOW());
   
       SET new_type_id = LAST_INSERT_ID();
   
       IF p_shop_ids IS NOT NULL THEN
       
           	SET shop_id_exists = LENGTH(p_shop_ids) - LENGTH(REPLACE(p_shop_ids, ',', '')) + 1;
       
        	SELECT COUNT(*) INTO shop_exists
        	FROM shops
        	WHERE FIND_IN_SET(id, REGEXP_REPLACE(p_shop_ids, '\\s+', '')) > 0;
    
        	IF shop_exists = shop_id_exists THEN
            	WHILE shop_id_x <= shop_exists DO
                	SET shop_id = TRIM(SUBSTRING_INDEX(SUBSTRING_INDEX(p_shop_ids, ',', shop_id_x), ',', -1));
        
                	INSERT INTO shop_types (type_id, shop_id) VALUES (new_type_id, shop_id);
        
                	SET shop_id_x = shop_id_x + 1;
            	END WHILE;
           ELSE
               SET error_message = CONCAT('Some of your given shop_ids ', '[', REGEXP_REPLACE(p_shop_ids, '\\s+', ''), ']', ' not found');
              
               SIGNAL SQLSTATE '45000' SET MESSAGE_TEXT = error_message;
           END IF;
       
       END IF;    
END ;;
DELIMITER ;
/*!50003 SET sql_mode              = @saved_sql_mode */ ;
/*!50003 SET character_set_client  = @saved_cs_client */ ;
/*!50003 SET character_set_results = @saved_cs_results */ ;
/*!50003 SET collation_connection  = @saved_col_connection */ ;
/*!50003 SET @saved_sql_mode       = @@sql_mode */ ;
/*!50003 SET sql_mode              = 'IGNORE_SPACE,STRICT_TRANS_TABLES,ERROR_FOR_DIVISION_BY_ZERO,NO_AUTO_CREATE_USER,NO_ENGINE_SUBSTITUTION' */ ;
/*!50003 DROP PROCEDURE IF EXISTS `create_user` */;
/*!50003 SET @saved_cs_client      = @@character_set_client */ ;
/*!50003 SET @saved_cs_results     = @@character_set_results */ ;
/*!50003 SET @saved_col_connection = @@collation_connection */ ;
/*!50003 SET character_set_client  = utf8mb4 */ ;
/*!50003 SET character_set_results = utf8mb4 */ ;
/*!50003 SET collation_connection  = utf8mb4_general_ci */ ;
DELIMITER ;;
CREATE DEFINER=`pth`@`localhost` PROCEDURE `create_user`(
    IN p_fullname VARCHAR(70),
    IN p_username VARCHAR(70),
    IN p_email VARCHAR(255),
    IN p_password VARCHAR(255),
    IN p_is_active TINYINT(1),
    IN p_is_deleted TINYINT(1),
    IN p_role_ids VARCHAR(255),
    IN p_profile_image_path VARCHAR(255),
    IN p_last_login DATETIME,
    IN p_subscription_tracking_id BIGINT,
    out new_user_id bigint
    
)
BEGIN
    DECLARE role_id bigint default NULL;
    DECLARE role_exists INT DEFAULT 0;
    DECLARE role_id_x INT DEFAULT 1;
    DECLARE role_id_exists INT DEFAULT 0;

   	DECLARE error_code VARCHAR(255) default NULL;
    DECLARE error_message VARCHAR(255) default NULL;
   
   	DECLARE EXIT HANDLER FOR SQLEXCEPTION, sqlwarning
   	BEGIN
	   	GET DIAGNOSTICS CONDITION 1
	   		error_message = MESSAGE_TEXT;
	   	
	   	SELECT error_message as error_message;
   		
	END;

    	INSERT INTO users (fullname, profile_image_path, last_login, username, email, password, is_active, is_deleted, subscription_tracking_id, created_at, updated_at)
    	VALUES (p_fullname, p_profile_image_path, p_last_login, p_username, p_email, p_password, p_is_active, p_is_deleted, p_subscription_tracking_id, NOW(), NOW());
   
       SET new_user_id = LAST_INSERT_ID();
   
       IF p_role_ids IS NOT NULL THEN
       
           	SET role_id_exists = LENGTH(p_role_ids) - LENGTH(REPLACE(p_role_ids, ',', '')) + 1;
       
        	SELECT COUNT(*) INTO role_exists
        	FROM roles
        	WHERE FIND_IN_SET(id, REGEXP_REPLACE(p_role_ids, '\\s+', '')) > 0;
    
        	IF role_exists = role_id_exists THEN
            	WHILE role_id_x <= role_exists DO
                	SET role_id = TRIM(SUBSTRING_INDEX(SUBSTRING_INDEX(p_role_ids, ',', role_id_x), ',', -1));
        
                	INSERT INTO user_roles (user_id, role_id) VALUES (new_user_id, role_id);
        
                	SET role_id_x = role_id_x + 1;
            	END WHILE;
           ELSE
               SET error_message = CONCAT('Some of your given role_ids ', '[', REGEXP_REPLACE(p_role_ids, '\\s+', ''), ']', ' not found');
              
               SIGNAL SQLSTATE '45000' SET MESSAGE_TEXT = error_message;
           END IF;
       
       END IF;    

END ;;
DELIMITER ;
/*!50003 SET sql_mode              = @saved_sql_mode */ ;
/*!50003 SET character_set_client  = @saved_cs_client */ ;
/*!50003 SET character_set_results = @saved_cs_results */ ;
/*!50003 SET collation_connection  = @saved_col_connection */ ;
/*!50003 SET @saved_sql_mode       = @@sql_mode */ ;
/*!50003 SET sql_mode              = 'IGNORE_SPACE,STRICT_TRANS_TABLES,ERROR_FOR_DIVISION_BY_ZERO,NO_AUTO_CREATE_USER,NO_ENGINE_SUBSTITUTION' */ ;
/*!50003 DROP PROCEDURE IF EXISTS `create_vat` */;
/*!50003 SET @saved_cs_client      = @@character_set_client */ ;
/*!50003 SET @saved_cs_results     = @@character_set_results */ ;
/*!50003 SET @saved_col_connection = @@collation_connection */ ;
/*!50003 SET character_set_client  = utf8mb4 */ ;
/*!50003 SET character_set_results = utf8mb4 */ ;
/*!50003 SET collation_connection  = utf8mb4_general_ci */ ;
DELIMITER ;;
CREATE DEFINER=`pth`@`localhost` PROCEDURE `create_vat`(
    IN p_name VARCHAR(50),
    IN p_rate DECIMAL(5,2),
    IN p_description TEXT,
    IN p_is_deleted TINYINT(1),
    out new_vat_id bigint
    
)
BEGIN

   	DECLARE error_code VARCHAR(255) default NULL;
    DECLARE error_message VARCHAR(255) default NULL;
   
   	DECLARE EXIT HANDLER FOR SQLEXCEPTION, sqlwarning
   	BEGIN
	   	GET DIAGNOSTICS CONDITION 1
	   		error_message = MESSAGE_TEXT;
	   	
	   	SELECT error_message as error_message;
   		
	END;

    	INSERT INTO vats (name, rate, description, is_deleted, created_at, updated_at)
    	VALUES (p_name, p_rate, p_description, p_is_deleted, NOW(), NOW());
   
       SET new_vat_id = LAST_INSERT_ID();  

END ;;
DELIMITER ;
/*!50003 SET sql_mode              = @saved_sql_mode */ ;
/*!50003 SET character_set_client  = @saved_cs_client */ ;
/*!50003 SET character_set_results = @saved_cs_results */ ;
/*!50003 SET collation_connection  = @saved_col_connection */ ;
/*!50003 SET @saved_sql_mode       = @@sql_mode */ ;
/*!50003 SET sql_mode              = 'IGNORE_SPACE,STRICT_TRANS_TABLES,ERROR_FOR_DIVISION_BY_ZERO,NO_AUTO_CREATE_USER,NO_ENGINE_SUBSTITUTION' */ ;
/*!50003 DROP PROCEDURE IF EXISTS `create_wallet` */;
/*!50003 SET @saved_cs_client      = @@character_set_client */ ;
/*!50003 SET @saved_cs_results     = @@character_set_results */ ;
/*!50003 SET @saved_col_connection = @@collation_connection */ ;
/*!50003 SET character_set_client  = utf8mb4 */ ;
/*!50003 SET character_set_results = utf8mb4 */ ;
/*!50003 SET collation_connection  = utf8mb4_general_ci */ ;
DELIMITER ;;
CREATE DEFINER=`pth`@`localhost` PROCEDURE `create_wallet`(
    IN p_name VARCHAR(255),
    IN p_ref_number VARCHAR(255),
    IN p_amount DECIMAL(15,2),
    IN p_user_id BIGINT,
    IN p_is_active TINYINT(1),
    IN p_is_deleted TINYINT(1),
    out new_wallet_id bigint
    
)
BEGIN
	DECLARE error_message VARCHAR(255) DEFAULT NULL;
	
   	DECLARE EXIT HANDLER FOR SQLEXCEPTION, sqlwarning
   	BEGIN
	   	GET DIAGNOSTICS CONDITION 1
	   		error_message = MESSAGE_TEXT;
	   	
	   	SELECT error_message as error_message;
   		
	END;

    	INSERT INTO wallets (name, ref_number , amount, is_active, is_deleted, user_id, created_at, updated_at)
    	VALUES (p_name, p_ref_number , p_amount, p_is_active, p_is_deleted, p_user_id, NOW(), NOW());
   
       SET new_wallet_id = LAST_INSERT_ID();    

END ;;
DELIMITER ;
/*!50003 SET sql_mode              = @saved_sql_mode */ ;
/*!50003 SET character_set_client  = @saved_cs_client */ ;
/*!50003 SET character_set_results = @saved_cs_results */ ;
/*!50003 SET collation_connection  = @saved_col_connection */ ;
/*!50003 SET @saved_sql_mode       = @@sql_mode */ ;
/*!50003 SET sql_mode              = 'IGNORE_SPACE,STRICT_TRANS_TABLES,ERROR_FOR_DIVISION_BY_ZERO,NO_AUTO_CREATE_USER,NO_ENGINE_SUBSTITUTION' */ ;
/*!50003 DROP PROCEDURE IF EXISTS `create_wallet_transaction` */;
/*!50003 SET @saved_cs_client      = @@character_set_client */ ;
/*!50003 SET @saved_cs_results     = @@character_set_results */ ;
/*!50003 SET @saved_col_connection = @@collation_connection */ ;
/*!50003 SET character_set_client  = utf8mb4 */ ;
/*!50003 SET character_set_results = utf8mb4 */ ;
/*!50003 SET collation_connection  = utf8mb4_general_ci */ ;
DELIMITER ;;
CREATE DEFINER=`pth`@`localhost` PROCEDURE `create_wallet_transaction`(
    IN p_wallet_id VARCHAR(255),
    IN p_transaction_type enum('DEPOSIT','WITHDRAWAL','DEDUCT','TRANSFER'),
    IN p_amount DECIMAL(15,2),
    IN p_description TEXT,
    out new_wallet_transaction_id bigint
    
)
BEGIN
	DECLARE error_message VARCHAR(255) DEFAULT NULL;
	
   	DECLARE EXIT HANDLER FOR SQLEXCEPTION, sqlwarning
   	BEGIN
	   	GET DIAGNOSTICS CONDITION 1
	   		error_message = MESSAGE_TEXT;
	   	
	   	SELECT error_message as error_message;
   		
	END;

    	INSERT INTO wallet_transactions (wallet_id, transaction_type, amount, description, created_at, updated_at)
    	VALUES (p_wallet_id, p_transaction_type , p_amount, p_description, NOW(), NOW());
   
       SET new_wallet_transaction_id = LAST_INSERT_ID();    

END ;;
DELIMITER ;
/*!50003 SET sql_mode              = @saved_sql_mode */ ;
/*!50003 SET character_set_client  = @saved_cs_client */ ;
/*!50003 SET character_set_results = @saved_cs_results */ ;
/*!50003 SET collation_connection  = @saved_col_connection */ ;
/*!50003 SET @saved_sql_mode       = @@sql_mode */ ;
/*!50003 SET sql_mode              = 'IGNORE_SPACE,STRICT_TRANS_TABLES,ERROR_FOR_DIVISION_BY_ZERO,NO_AUTO_CREATE_USER,NO_ENGINE_SUBSTITUTION' */ ;
/*!50003 DROP PROCEDURE IF EXISTS `update_brand` */;
/*!50003 SET @saved_cs_client      = @@character_set_client */ ;
/*!50003 SET @saved_cs_results     = @@character_set_results */ ;
/*!50003 SET @saved_col_connection = @@collation_connection */ ;
/*!50003 SET character_set_client  = utf8mb4 */ ;
/*!50003 SET character_set_results = utf8mb4 */ ;
/*!50003 SET collation_connection  = utf8mb4_general_ci */ ;
DELIMITER ;;
CREATE DEFINER=`pth`@`localhost` PROCEDURE `update_brand`(
    IN p_brand_id BIGINT,
    IN p_name VARCHAR(255),
    IN p_description TEXT,
    IN p_is_deleted TINYINT(1),
    IN p_shop_ids VARCHAR(255),
    IN p_clear_shops TINYINT(1),
    IN p_clear_description TINYINT(1),
    out new_brand_id bigint
    
)
BEGIN
	DECLARE shop_id bigint default NULL;
    DECLARE shop_exists INT DEFAULT 0;
    DECLARE shop_id_x INT DEFAULT 1;
    DECLARE shop_id_exists INT DEFAULT 0;
   	DECLARE shop_brand_exists INT DEFAULT 0;
   
    DECLARE error_code VARCHAR(255) default NULL;
    DECLARE error_message VARCHAR(255) default NULL;
   
   	DECLARE EXIT HANDLER FOR SQLEXCEPTION, sqlwarning
   	BEGIN
	   	GET DIAGNOSTICS CONDITION 1
	   		error_message = MESSAGE_TEXT;
	   	
	   	SELECT error_message as error_message;
   		
	END;

   		UPDATE brands
    	SET
        name = COALESCE(p_name, name),
        is_deleted = COALESCE(p_is_deleted, is_deleted),
        description = CASE 
	        WHEN p_clear_description IS TRUE THEN NULL ELSE COALESCE(p_description, description) END,
        updated_at = NOW()
    	WHERE id = p_brand_id;
    
    	IF p_clear_shops IS TRUE THEN
    		SELECT COUNT(*) INTO shop_brand_exists
        	FROM shop_brands WHERE brand_id = p_brand_id;
        	IF shop_brand_exists > 0 THEN
        		DELETE FROM shop_brands WHERE brand_id = p_brand_id;
        	END IF;
    	ELSE
    		IF p_shop_ids IS NOT NULL THEN
    			SELECT COUNT(*) INTO shop_brand_exists
        		FROM shop_brands WHERE brand_id = p_brand_id;
        		IF shop_brand_exists > 0 THEN
        			DELETE FROM shop_brands WHERE brand_id = p_brand_id;
        		END IF;
           		SET shop_id_exists = LENGTH(p_shop_ids) - LENGTH(REPLACE(p_shop_ids, ',', '')) + 1;
       
        		SELECT COUNT(*) INTO shop_exists
        		FROM shops
        		WHERE FIND_IN_SET(id, REGEXP_REPLACE(p_shop_ids, '\\s+', '')) > 0;
    
        		IF shop_exists = shop_id_exists THEN
            		WHILE shop_id_x <= shop_exists DO
                		SET shop_id = TRIM(SUBSTRING_INDEX(SUBSTRING_INDEX(p_shop_ids, ',', shop_id_x), ',', -1));
        
            			INSERT INTO shop_brands (brand_id, shop_id) VALUES (p_brand_id, shop_id);
        
                		SET shop_id_x = shop_id_x + 1;
            		END WHILE;
           		ELSE
               		SET error_message = CONCAT('Some of your given shop_ids ', '[', REGEXP_REPLACE(p_shop_ids, '\\s+', ''), ']', ' not found');
              
               		SIGNAL SQLSTATE '45000' SET MESSAGE_TEXT = error_message;
           		END IF;
       
       		END IF;   
    	END IF;
   
   		SET new_brand_id = p_brand_id;
  
END ;;
DELIMITER ;
/*!50003 SET sql_mode              = @saved_sql_mode */ ;
/*!50003 SET character_set_client  = @saved_cs_client */ ;
/*!50003 SET character_set_results = @saved_cs_results */ ;
/*!50003 SET collation_connection  = @saved_col_connection */ ;
/*!50003 SET @saved_sql_mode       = @@sql_mode */ ;
/*!50003 SET sql_mode              = 'IGNORE_SPACE,STRICT_TRANS_TABLES,ERROR_FOR_DIVISION_BY_ZERO,NO_AUTO_CREATE_USER,NO_ENGINE_SUBSTITUTION' */ ;
/*!50003 DROP PROCEDURE IF EXISTS `update_category` */;
/*!50003 SET @saved_cs_client      = @@character_set_client */ ;
/*!50003 SET @saved_cs_results     = @@character_set_results */ ;
/*!50003 SET @saved_col_connection = @@collation_connection */ ;
/*!50003 SET character_set_client  = utf8mb4 */ ;
/*!50003 SET character_set_results = utf8mb4 */ ;
/*!50003 SET collation_connection  = utf8mb4_general_ci */ ;
DELIMITER ;;
CREATE DEFINER=`pth`@`localhost` PROCEDURE `update_category`(
    IN p_category_id BIGINT,
    IN p_name VARCHAR(255),
    IN p_description TEXT,
    IN p_is_deleted TINYINT(1),
    IN p_shop_ids VARCHAR(255),
    IN p_clear_shops TINYINT(1),
    IN p_clear_description TINYINT(1),
    out new_category_id bigint
    
)
BEGIN
	DECLARE shop_id bigint default NULL;
    DECLARE shop_exists INT DEFAULT 0;
    DECLARE shop_id_x INT DEFAULT 1;
    DECLARE shop_id_exists INT DEFAULT 0;
   	DECLARE shop_category_exists INT DEFAULT 0;
   
    DECLARE error_code VARCHAR(255) default NULL;
    DECLARE error_message VARCHAR(255) default NULL;
   
   	DECLARE EXIT HANDLER FOR SQLEXCEPTION, sqlwarning
   	BEGIN
	   	GET DIAGNOSTICS CONDITION 1
	   		error_message = MESSAGE_TEXT;
	   	
	   	SELECT error_message as error_message;
   		
	END;

   		UPDATE categories
    	SET
        name = COALESCE(p_name, name),
        is_deleted = COALESCE(p_is_deleted, is_deleted),
        description = CASE 
	        WHEN p_clear_description IS TRUE THEN NULL ELSE COALESCE(p_description, description) END,
        updated_at = NOW()
    	WHERE id = p_category_id;
    
    	IF p_clear_shops IS TRUE THEN
    		SELECT COUNT(*) INTO shop_category_exists
        	FROM shop_categories WHERE category_id = p_category_id;
        	IF shop_category_exists > 0 THEN
        		DELETE FROM shop_categories WHERE category_id = p_category_id;
        	END IF;
    	ELSE
    		IF p_shop_ids IS NOT NULL THEN
    			SELECT COUNT(*) INTO shop_category_exists
        		FROM shop_categories WHERE category_id = p_category_id;
        		IF shop_category_exists > 0 THEN
        			DELETE FROM shop_categories WHERE category_id = p_category_id;
        		END IF;
           		SET shop_id_exists = LENGTH(p_shop_ids) - LENGTH(REPLACE(p_shop_ids, ',', '')) + 1;
       
        		SELECT COUNT(*) INTO shop_exists
        		FROM shops
        		WHERE FIND_IN_SET(id, REGEXP_REPLACE(p_shop_ids, '\\s+', '')) > 0;
    
        		IF shop_exists = shop_id_exists THEN
            		WHILE shop_id_x <= shop_exists DO
                		SET shop_id = TRIM(SUBSTRING_INDEX(SUBSTRING_INDEX(p_shop_ids, ',', shop_id_x), ',', -1));
        
            			INSERT INTO shop_categories (category_id, shop_id) VALUES (p_category_id, shop_id);
        
                		SET shop_id_x = shop_id_x + 1;
            		END WHILE;
           		ELSE
               		SET error_message = CONCAT('Some of your given shop_ids ', '[', REGEXP_REPLACE(p_shop_ids, '\\s+', ''), ']', ' not found');
              
               		SIGNAL SQLSTATE '45000' SET MESSAGE_TEXT = error_message;
           		END IF;
       
       		END IF;   
    	END IF;
   
   		SET new_category_id = p_category_id;
  
END ;;
DELIMITER ;
/*!50003 SET sql_mode              = @saved_sql_mode */ ;
/*!50003 SET character_set_client  = @saved_cs_client */ ;
/*!50003 SET character_set_results = @saved_cs_results */ ;
/*!50003 SET collation_connection  = @saved_col_connection */ ;
/*!50003 SET @saved_sql_mode       = @@sql_mode */ ;
/*!50003 SET sql_mode              = 'IGNORE_SPACE,STRICT_TRANS_TABLES,ERROR_FOR_DIVISION_BY_ZERO,NO_AUTO_CREATE_USER,NO_ENGINE_SUBSTITUTION' */ ;
/*!50003 DROP PROCEDURE IF EXISTS `update_currency` */;
/*!50003 SET @saved_cs_client      = @@character_set_client */ ;
/*!50003 SET @saved_cs_results     = @@character_set_results */ ;
/*!50003 SET @saved_col_connection = @@collation_connection */ ;
/*!50003 SET character_set_client  = utf8mb4 */ ;
/*!50003 SET character_set_results = utf8mb4 */ ;
/*!50003 SET collation_connection  = utf8mb4_general_ci */ ;
DELIMITER ;;
CREATE DEFINER=`pth`@`localhost` PROCEDURE `update_currency`(
    IN p_currency_id BIGINT,
    IN p_code VARCHAR(3),
    IN p_name VARCHAR(70),
    IN p_symbol VARCHAR(10),
    IN p_is_deleted TEXT,
    out new_currency_id bigint
    
)
BEGIN
   
    DECLARE error_code VARCHAR(255) default NULL;
    DECLARE error_message VARCHAR(255) default NULL;
   
   	DECLARE EXIT HANDLER FOR SQLEXCEPTION, sqlwarning
   	BEGIN
	   	GET DIAGNOSTICS CONDITION 1
	   		error_message = MESSAGE_TEXT;
	   	
	   	SELECT error_message as error_message;
   		
	END;

   		UPDATE currencies
    	SET
        code = COALESCE(p_name, code),
        name = COALESCE(p_name, name),
        symbol = COALESCE(p_symbol, symbol),
        is_deleted = COALESCE(p_is_deleted, is_deleted),
        updated_at = NOW()
    	WHERE id = p_currency_id;
   
   		SET new_currency_id = p_currency_id;
  
END ;;
DELIMITER ;
/*!50003 SET sql_mode              = @saved_sql_mode */ ;
/*!50003 SET character_set_client  = @saved_cs_client */ ;
/*!50003 SET character_set_results = @saved_cs_results */ ;
/*!50003 SET collation_connection  = @saved_col_connection */ ;
/*!50003 SET @saved_sql_mode       = @@sql_mode */ ;
/*!50003 SET sql_mode              = 'IGNORE_SPACE,STRICT_TRANS_TABLES,ERROR_FOR_DIVISION_BY_ZERO,NO_AUTO_CREATE_USER,NO_ENGINE_SUBSTITUTION' */ ;
/*!50003 DROP PROCEDURE IF EXISTS `update_gallery` */;
/*!50003 SET @saved_cs_client      = @@character_set_client */ ;
/*!50003 SET @saved_cs_results     = @@character_set_results */ ;
/*!50003 SET @saved_col_connection = @@collation_connection */ ;
/*!50003 SET character_set_client  = utf8mb4 */ ;
/*!50003 SET character_set_results = utf8mb4 */ ;
/*!50003 SET collation_connection  = utf8mb4_general_ci */ ;
DELIMITER ;;
CREATE DEFINER=`pth`@`localhost` PROCEDURE `update_gallery`(
    IN p_gallery_id BIGINT,
    IN p_related_id BIGINT,
    IN p_title VARCHAR(255),
    IN p_description TEXT,
    IN p_image_path VARCHAR(255),
    IN p_clear_description TINYINT(1),
    out new_gallery_id bigint
    
)
BEGIN
	DECLARE error_message VARCHAR(255) DEFAULT NULL;
	
   	DECLARE EXIT HANDLER FOR SQLEXCEPTION, sqlwarning
   	BEGIN
	   	GET DIAGNOSTICS CONDITION 1
	   		error_message = MESSAGE_TEXT;
	   	
	   	SELECT error_message as error_message;
   		
	END;

    START TRANSACTION;
       
   		UPDATE galleries
    	SET
        title = COALESCE(p_title, title),
        related_id = COALESCE(p_related_id, related_id),
        description = COALESCE(p_description, description),
        image_path = COALESCE(p_image_path, image_path),
        description = CASE 
	        WHEN p_clear_description IS TRUE THEN NULL ELSE COALESCE(p_description, description) END,
        updated_at = NOW()
    	WHERE id = p_gallery_id;
   
   		SET new_gallery_id = p_gallery_id;
  
   COMMIT;

END ;;
DELIMITER ;
/*!50003 SET sql_mode              = @saved_sql_mode */ ;
/*!50003 SET character_set_client  = @saved_cs_client */ ;
/*!50003 SET character_set_results = @saved_cs_results */ ;
/*!50003 SET collation_connection  = @saved_col_connection */ ;
/*!50003 SET @saved_sql_mode       = @@sql_mode */ ;
/*!50003 SET sql_mode              = 'IGNORE_SPACE,STRICT_TRANS_TABLES,ERROR_FOR_DIVISION_BY_ZERO,NO_AUTO_CREATE_USER,NO_ENGINE_SUBSTITUTION' */ ;
/*!50003 DROP PROCEDURE IF EXISTS `update_menu` */;
/*!50003 SET @saved_cs_client      = @@character_set_client */ ;
/*!50003 SET @saved_cs_results     = @@character_set_results */ ;
/*!50003 SET @saved_col_connection = @@collation_connection */ ;
/*!50003 SET character_set_client  = utf8mb4 */ ;
/*!50003 SET character_set_results = utf8mb4 */ ;
/*!50003 SET collation_connection  = utf8mb4_general_ci */ ;
DELIMITER ;;
CREATE DEFINER=`pth`@`localhost` PROCEDURE `update_menu`(
    IN p_menu_id BIGINT,
    IN p_title VARCHAR(255),
    IN p_icon VARCHAR(255),
    IN p_url VARCHAR(255),
    IN p_order_number INT,
    IN p_parent_id bigint,
    IN p_role_id bigint,
    IN p_is_deleted TINYINT(1),
    IN p_clear_icon TINYINT(1),
    IN p_clear_url TINYINT(1),
    IN p_clear_parent TINYINT(1),
    IN p_clear_role TINYINT(1),
    out new_menu_id bigint
    
)
BEGIN
   
    DECLARE error_code VARCHAR(255) default NULL;
    DECLARE error_message VARCHAR(255) default NULL;
   
   	DECLARE EXIT HANDLER FOR SQLEXCEPTION, sqlwarning
   	BEGIN
	   	GET DIAGNOSTICS CONDITION 1
	   		error_message = MESSAGE_TEXT;
	   	
	   	SELECT error_message as error_message;
   		
	END;

   		UPDATE menus
    	SET
        title = COALESCE(p_title, title),
        icon = CASE 
	        WHEN p_clear_icon IS TRUE THEN NULL ELSE COALESCE(p_icon, icon) END,
        url = CASE 
	        WHEN p_clear_url IS TRUE THEN NULL ELSE COALESCE(p_url, url) END,
	    parent_id = CASE 
	        WHEN p_clear_parent IS TRUE THEN NULL ELSE COALESCE(p_parent_id, parent_id) END,
    	role_id = CASE 
	        WHEN p_clear_role IS TRUE THEN NULL ELSE COALESCE(p_role_id, role_id) END,
        order_number = COALESCE(p_order_number, order_number),
        is_deleted = COALESCE(p_is_deleted, is_deleted),
        updated_at = NOW()
    	WHERE id = p_menu_id;
   
   		SET new_menu_id = p_menu_id;
  
END ;;
DELIMITER ;
/*!50003 SET sql_mode              = @saved_sql_mode */ ;
/*!50003 SET character_set_client  = @saved_cs_client */ ;
/*!50003 SET character_set_results = @saved_cs_results */ ;
/*!50003 SET collation_connection  = @saved_col_connection */ ;
/*!50003 SET @saved_sql_mode       = @@sql_mode */ ;
/*!50003 SET sql_mode              = 'IGNORE_SPACE,STRICT_TRANS_TABLES,ERROR_FOR_DIVISION_BY_ZERO,NO_AUTO_CREATE_USER,NO_ENGINE_SUBSTITUTION' */ ;
/*!50003 DROP PROCEDURE IF EXISTS `update_order` */;
/*!50003 SET @saved_cs_client      = @@character_set_client */ ;
/*!50003 SET @saved_cs_results     = @@character_set_results */ ;
/*!50003 SET @saved_col_connection = @@collation_connection */ ;
/*!50003 SET character_set_client  = utf8mb4 */ ;
/*!50003 SET character_set_results = utf8mb4 */ ;
/*!50003 SET collation_connection  = utf8mb4_general_ci */ ;
DELIMITER ;;
CREATE DEFINER=`pth`@`localhost` PROCEDURE `update_order`(
    IN p_order_id BIGINT,
    IN p_name VARCHAR(50),
    IN p_order_ref VARCHAR(255),
    IN p_total_price DECIMAL(15,2),
    IN p_description TEXT,
    IN p_status ENUM('PENDING', 'SUCCESS', 'FAILED', 'DEFERRED'),
    IN p_payment_type ENUM('CASH', 'CREDIT_CARD', 'BANK_TRANSFER'),
    IN p_received_amount DECIMAL(15,2),
    IN p_operated_at DATETIME,
    IN p_operated_id BIGINT,
    IN p_customer_id BIGINT,
    IN p_vat_id BIGINT,
    IN p_is_deleted TINYINT(1),
    IN p_clear_description TINYINT(1),
    IN p_clear_payment_type TINYINT(1),
    IN p_clear_received_amount TINYINT(1),
    IN p_clear_operated_at TINYINT(1),
    IN p_clear_operated TINYINT(1),
    IN p_clear_customer TINYINT(1),
    IN p_clear_vat TINYINT(1),
    IN p_total_price_with_vat DECIMAL(15,2),
    IN p_clear_total_price_with_vat TINYINT(1),   
    IN p_order_details JSON,
    out new_order_id bigint
    
)
BEGIN
   
    DECLARE error_code VARCHAR(255) default NULL;
    DECLARE error_message VARCHAR(255) default NULL;
   
    DECLARE cur_index INT DEFAULT 0;
    DECLARE details_count INT DEFAULT JSON_LENGTH(p_order_details);
	DECLARE product_stock_id INT;
	DECLARE quantity INT;
	DECLARE latest_stock INT;
	DECLARE price DECIMAL(15, 2);

    DECLARE done INT DEFAULT 0;
    DECLARE existingProductStockId INT;
    DECLARE existingQuantity INT;

    DECLARE cur CURSOR FOR
            SELECT product_stock_id, quantity 
            FROM order_details 
            WHERE order_id = p_order_id;

    DECLARE CONTINUE HANDLER FOR NOT FOUND SET done = 1;
   
   	DECLARE EXIT HANDLER FOR SQLEXCEPTION, sqlwarning
   	BEGIN
	   	GET DIAGNOSTICS CONDITION 1
	   		error_message = MESSAGE_TEXT;
	   	
	   	SELECT error_message as error_message;
   		
	END;

		IF details_count > 0 THEN
		
			OPEN cur;

        read_existing: LOOP
            FETCH cur INTO existingProductStockId, existingQuantity;

            IF done THEN
                LEAVE read_existing;
            END IF;


            UPDATE product_stocks 
            SET quantity = quantity + existingQuantity 
            WHERE id = existingProductStockId;
        END LOOP;

        CLOSE cur;


        DELETE FROM order_details WHERE order_id = p_order_id;
		
		
		    WHILE cur_index < details_count DO
        	SET product_stock_id = JSON_EXTRACT(p_order_details, CONCAT('$[', cur_index, '].product_stock_id'));
        	SET quantity = JSON_EXTRACT(p_order_details, CONCAT('$[', cur_index, '].quantity'));
        	SET latest_stock = JSON_EXTRACT(p_order_details, CONCAT('$[', cur_index, '].latest_stock'));
        	SET price = JSON_EXTRACT(p_order_details, CONCAT('$[', cur_index, '].price'));

        	SET cur_index = cur_index + 1;
       
    		END WHILE;  
		END IF;

   		UPDATE orders
    	SET
        name = COALESCE(p_name, name),
        order_ref = COALESCE(p_order_ref, order_ref),
        total_price = COALESCE(p_total_price, total_price),
        total_price_with_vat = COALESCE(p_total_price_with_vat, total_price_with_vat),
        status = COALESCE(p_status, status),
        payment_type = CASE 
	        WHEN p_clear_payment_type IS TRUE THEN NULL ELSE COALESCE(p_payment_type, payment_type) END,
        received_amount = CASE 
	        WHEN p_clear_received_amount IS TRUE THEN NULL ELSE COALESCE(p_received_amount, received_amount) END,
        operated_at = CASE 
	        WHEN p_clear_operated_at IS TRUE THEN NULL ELSE COALESCE(p_operated_at, operated_at) END,
        operated_id = CASE 
	        WHEN p_clear_operated IS TRUE THEN NULL ELSE COALESCE(p_operated_id, operated_id) END,
        customer_id = CASE 
	        WHEN p_clear_customer IS TRUE THEN NULL ELSE COALESCE(p_customer_id, customer_id) END,
        vat_id = CASE 
	        WHEN p_clear_vat IS TRUE THEN NULL ELSE COALESCE(p_vat_id, vat_id) END,
        is_deleted = COALESCE(p_is_deleted, is_deleted),
        description = CASE 
	        WHEN p_clear_description IS TRUE THEN NULL ELSE COALESCE(p_description, description) END,
        updated_at = NOW()
    	WHERE id = p_order_id;
   
   		SET new_order_id = p_order_id;
  
END ;;
DELIMITER ;
/*!50003 SET sql_mode              = @saved_sql_mode */ ;
/*!50003 SET character_set_client  = @saved_cs_client */ ;
/*!50003 SET character_set_results = @saved_cs_results */ ;
/*!50003 SET collation_connection  = @saved_col_connection */ ;
/*!50003 SET @saved_sql_mode       = @@sql_mode */ ;
/*!50003 SET sql_mode              = 'IGNORE_SPACE,STRICT_TRANS_TABLES,ERROR_FOR_DIVISION_BY_ZERO,NO_AUTO_CREATE_USER,NO_ENGINE_SUBSTITUTION' */ ;
/*!50003 DROP PROCEDURE IF EXISTS `update_product` */;
/*!50003 SET @saved_cs_client      = @@character_set_client */ ;
/*!50003 SET @saved_cs_results     = @@character_set_results */ ;
/*!50003 SET @saved_col_connection = @@collation_connection */ ;
/*!50003 SET character_set_client  = utf8mb4 */ ;
/*!50003 SET character_set_results = utf8mb4 */ ;
/*!50003 SET collation_connection  = utf8mb4_general_ci */ ;
DELIMITER ;;
CREATE DEFINER=`pth`@`localhost` PROCEDURE `update_product`(
    IN p_product_id BIGINT,
    IN p_name VARCHAR(255),
    IN p_original_main_image_file_name VARCHAR(255),
    IN p_main_image_path VARCHAR(255),
    IN p_category_id BIGINT,
    IN p_type_id BIGINT,
	IN p_brand_id BIGINT,
    IN p_description TEXT,
    IN p_is_deleted TINYINT(1),
    IN p_shop_ids VARCHAR(255),
    IN p_clear_shops TINYINT(1),
    IN p_clear_description TINYINT(1),
	IN p_clear_original_main_image_file_name TINYINT(1),
	IN p_clear_main_image_path TINYINT(1),
	IN p_clear_brand TINYINT(1),
    out new_product_id bigint
    
)
BEGIN
	DECLARE shop_id bigint default NULL;
    DECLARE shop_exists INT DEFAULT 0;
    DECLARE shop_id_x INT DEFAULT 1;
    DECLARE shop_id_exists INT DEFAULT 0;
   	DECLARE shop_product_exists INT DEFAULT 0;
   
    DECLARE error_code VARCHAR(255) default NULL;
    DECLARE error_message VARCHAR(255) default NULL;
   
   	DECLARE EXIT HANDLER FOR SQLEXCEPTION, sqlwarning
   	BEGIN
	   	GET DIAGNOSTICS CONDITION 1
	   		error_message = MESSAGE_TEXT;
	   	
	   	SELECT error_message as error_message;
   		
	END;

   		UPDATE products
    	SET
        name = COALESCE(p_name, name),
        original_main_image_file_name = CASE 
	        WHEN p_clear_original_main_image_file_name IS TRUE THEN NULL ELSE COALESCE(p_original_main_image_file_name, original_main_image_file_name) END,
        main_image_path = CASE 
	        WHEN p_clear_main_image_path IS TRUE THEN NULL ELSE COALESCE(p_main_image_path, main_image_path) END,
		category_id = COALESCE(p_category_id, category_id),
		type_id = COALESCE(p_type_id, type_id),
        brand_id = CASE 
	        WHEN p_clear_brand IS TRUE THEN NULL ELSE COALESCE(p_brand_id, brand_id) END,
        is_deleted = COALESCE(p_is_deleted, is_deleted),
        description = CASE 
	        WHEN p_clear_description IS TRUE THEN NULL ELSE COALESCE(p_description, description) END,
        updated_at = NOW()
    	WHERE id = p_product_id;
    
    	IF p_clear_shops IS TRUE THEN
    		SELECT COUNT(*) INTO shop_product_exists
        	FROM shop_products WHERE product_id = p_product_id;
        	IF shop_product_exists > 0 THEN
        		DELETE FROM shop_products WHERE product_id = p_product_id;
        	END IF;
    	ELSE
    		IF p_shop_ids IS NOT NULL THEN
    			SELECT COUNT(*) INTO shop_product_exists
        		FROM shop_products WHERE product_id = p_product_id;
        		IF shop_product_exists > 0 THEN
        			DELETE FROM shop_products WHERE product_id = p_product_id;
        		END IF;
           		SET shop_id_exists = LENGTH(p_shop_ids) - LENGTH(REPLACE(p_shop_ids, ',', '')) + 1;
       
        		SELECT COUNT(*) INTO shop_exists
        		FROM shops
        		WHERE FIND_IN_SET(id, REGEXP_REPLACE(p_shop_ids, '\\s+', '')) > 0;
    
        		IF shop_exists = shop_id_exists THEN
            		WHILE shop_id_x <= shop_exists DO
                		SET shop_id = TRIM(SUBSTRING_INDEX(SUBSTRING_INDEX(p_shop_ids, ',', shop_id_x), ',', -1));
        
            			INSERT INTO shop_products (product_id, shop_id) VALUES (p_product_id, shop_id);
        
                		SET shop_id_x = shop_id_x + 1;
            		END WHILE;
           		ELSE
               		SET error_message = CONCAT('Some of your given shop_ids ', '[', REGEXP_REPLACE(p_shop_ids, '\\s+', ''), ']', ' not found');
              
               		SIGNAL SQLSTATE '45000' SET MESSAGE_TEXT = error_message;
           		END IF;
       
       		END IF;   
    	END IF;
   
   		SET new_product_id = p_product_id;
  
END ;;
DELIMITER ;
/*!50003 SET sql_mode              = @saved_sql_mode */ ;
/*!50003 SET character_set_client  = @saved_cs_client */ ;
/*!50003 SET character_set_results = @saved_cs_results */ ;
/*!50003 SET collation_connection  = @saved_col_connection */ ;
/*!50003 SET @saved_sql_mode       = @@sql_mode */ ;
/*!50003 SET sql_mode              = 'IGNORE_SPACE,STRICT_TRANS_TABLES,ERROR_FOR_DIVISION_BY_ZERO,NO_AUTO_CREATE_USER,NO_ENGINE_SUBSTITUTION' */ ;
/*!50003 DROP PROCEDURE IF EXISTS `update_product_stock` */;
/*!50003 SET @saved_cs_client      = @@character_set_client */ ;
/*!50003 SET @saved_cs_results     = @@character_set_results */ ;
/*!50003 SET @saved_col_connection = @@collation_connection */ ;
/*!50003 SET character_set_client  = utf8mb4 */ ;
/*!50003 SET character_set_results = utf8mb4 */ ;
/*!50003 SET collation_connection  = utf8mb4_general_ci */ ;
DELIMITER ;;
CREATE DEFINER=`pth`@`localhost` PROCEDURE `update_product_stock`(
    IN p_product_stock_id BIGINT,
    IN p_price DECIMAL(15,2),
    IN p_quantity INT(11),
    IN p_product_id BIGINT,
    IN p_size_id BIGINT,
    IN p_description TEXT,
    IN p_is_deleted TINYINT(1),
    IN p_clear_description TINYINT(1),
    IN p_action VARCHAR(50),
    In p_shop_id BIGINT,
    out new_product_stock_id bigint
    
)
BEGIN
   
    DECLARE error_code VARCHAR(255) default NULL;
    DECLARE error_message VARCHAR(255) default NULL;
   
   	DECLARE EXIT HANDLER FOR SQLEXCEPTION, sqlwarning
   	BEGIN
	   	GET DIAGNOSTICS CONDITION 1
	   		error_message = MESSAGE_TEXT;
	   	
	   	SELECT error_message as error_message;
   		
	END;

   		UPDATE product_stocks
    	SET
        price = COALESCE(p_price, price),
        shop_id = COALESCE(p_shop_id, shop_id),
        quantity = CASE
            WHEN p_action = 'INCREASE' THEN quantity + p_quantity
            WHEN p_action = 'DECREASE' THEN quantity - p_quantity
            ELSE COALESCE(p_quantity, quantity)
        END,
        product_id = COALESCE(p_product_id, product_id),
        size_id = COALESCE(p_size_id, size_id),
        is_deleted = COALESCE(p_is_deleted, is_deleted),
        description = CASE 
	        WHEN p_clear_description IS TRUE THEN NULL ELSE COALESCE(p_description, description) END,
        updated_at = NOW()
    	WHERE id = p_product_stock_id;
   
   		SET new_product_stock_id = p_product_stock_id;
  
END ;;
DELIMITER ;
/*!50003 SET sql_mode              = @saved_sql_mode */ ;
/*!50003 SET character_set_client  = @saved_cs_client */ ;
/*!50003 SET character_set_results = @saved_cs_results */ ;
/*!50003 SET collation_connection  = @saved_col_connection */ ;
/*!50003 SET @saved_sql_mode       = @@sql_mode */ ;
/*!50003 SET sql_mode              = 'IGNORE_SPACE,STRICT_TRANS_TABLES,ERROR_FOR_DIVISION_BY_ZERO,NO_AUTO_CREATE_USER,NO_ENGINE_SUBSTITUTION' */ ;
/*!50003 DROP PROCEDURE IF EXISTS `update_role` */;
/*!50003 SET @saved_cs_client      = @@character_set_client */ ;
/*!50003 SET @saved_cs_results     = @@character_set_results */ ;
/*!50003 SET @saved_col_connection = @@collation_connection */ ;
/*!50003 SET character_set_client  = utf8mb4 */ ;
/*!50003 SET character_set_results = utf8mb4 */ ;
/*!50003 SET collation_connection  = utf8mb4_general_ci */ ;
DELIMITER ;;
CREATE DEFINER=`pth`@`localhost` PROCEDURE `update_role`(
    IN p_role_id BIGINT,
    IN p_name VARCHAR(50),
    IN p_description TEXT,
    IN p_is_deleted TINYINT(1),
    IN p_clear_description TINYINT(1),
    out new_role_id bigint
    
)
BEGIN
   
    DECLARE error_code VARCHAR(255) default NULL;
    DECLARE error_message VARCHAR(255) default NULL;
   
   	DECLARE EXIT HANDLER FOR SQLEXCEPTION, sqlwarning
   	BEGIN
	   	GET DIAGNOSTICS CONDITION 1
	   		error_message = MESSAGE_TEXT;
	   	
	   	SELECT error_message as error_message;
   		
	END;

   		UPDATE roles
    	SET
        name = COALESCE(p_name, name),
        is_deleted = COALESCE(p_is_deleted, is_deleted),
        description = CASE 
	        WHEN p_clear_description IS TRUE THEN NULL ELSE COALESCE(p_description, description) END,
        updated_at = NOW()
    	WHERE id = p_role_id;
   
   		SET new_role_id = p_role_id;
  
END ;;
DELIMITER ;
/*!50003 SET sql_mode              = @saved_sql_mode */ ;
/*!50003 SET character_set_client  = @saved_cs_client */ ;
/*!50003 SET character_set_results = @saved_cs_results */ ;
/*!50003 SET collation_connection  = @saved_col_connection */ ;
/*!50003 SET @saved_sql_mode       = @@sql_mode */ ;
/*!50003 SET sql_mode              = 'IGNORE_SPACE,STRICT_TRANS_TABLES,ERROR_FOR_DIVISION_BY_ZERO,NO_AUTO_CREATE_USER,NO_ENGINE_SUBSTITUTION' */ ;
/*!50003 DROP PROCEDURE IF EXISTS `update_session` */;
/*!50003 SET @saved_cs_client      = @@character_set_client */ ;
/*!50003 SET @saved_cs_results     = @@character_set_results */ ;
/*!50003 SET @saved_col_connection = @@collation_connection */ ;
/*!50003 SET character_set_client  = utf8mb4 */ ;
/*!50003 SET character_set_results = utf8mb4 */ ;
/*!50003 SET collation_connection  = utf8mb4_general_ci */ ;
DELIMITER ;;
CREATE DEFINER=`pth`@`localhost` PROCEDURE `update_session`(
    IN p_session_id BIGINT,
    IN p_auth_token VARCHAR(255),
    IN p_auth_token_expiry DATETIME,
    IN p_refresh_token VARCHAR(255),
    IN p_refresh_token_expiry DATETIME,
    IN p_user_agent VARCHAR(255),
    IN p_ip_address VARCHAR(255),
    IN p_user_id BIGINT,
    IN p_is_deleted TINYINT(1),
    out new_session_id bigint
    
)
BEGIN
   
    DECLARE error_code VARCHAR(255) default NULL;
    DECLARE error_message VARCHAR(255) default NULL;
   
   	DECLARE EXIT HANDLER FOR SQLEXCEPTION, sqlwarning
   	BEGIN
	   	GET DIAGNOSTICS CONDITION 1
	   		error_message = MESSAGE_TEXT;
	   	
	   	SELECT error_message as error_message;
   		
	END;
	

   		UPDATE sessions
    	SET
		auth_token = COALESCE(p_auth_token, auth_token),
		auth_token_expiry = COALESCE(p_auth_token_expiry, auth_token_expiry),
		refresh_token = COALESCE(p_refresh_token, refresh_token),
		refresh_token_expiry = COALESCE(p_refresh_token_expiry, refresh_token_expiry),
		user_agent = COALESCE(p_user_agent, user_agent),
		ip_address = COALESCE(p_ip_address, ip_address),
		user_id = COALESCE(p_user_id, user_id),
		is_deleted = COALESCE(p_is_deleted, is_deleted),
        updated_at = NOW()
    	WHERE id = p_session_id;
   
   		SET new_session_id = p_session_id;

END ;;
DELIMITER ;
/*!50003 SET sql_mode              = @saved_sql_mode */ ;
/*!50003 SET character_set_client  = @saved_cs_client */ ;
/*!50003 SET character_set_results = @saved_cs_results */ ;
/*!50003 SET collation_connection  = @saved_col_connection */ ;
/*!50003 SET @saved_sql_mode       = @@sql_mode */ ;
/*!50003 SET sql_mode              = 'IGNORE_SPACE,STRICT_TRANS_TABLES,ERROR_FOR_DIVISION_BY_ZERO,NO_AUTO_CREATE_USER,NO_ENGINE_SUBSTITUTION' */ ;
/*!50003 DROP PROCEDURE IF EXISTS `update_shop` */;
/*!50003 SET @saved_cs_client      = @@character_set_client */ ;
/*!50003 SET @saved_cs_results     = @@character_set_results */ ;
/*!50003 SET @saved_col_connection = @@collation_connection */ ;
/*!50003 SET character_set_client  = utf8mb4 */ ;
/*!50003 SET character_set_results = utf8mb4 */ ;
/*!50003 SET collation_connection  = utf8mb4_general_ci */ ;
DELIMITER ;;
CREATE DEFINER=`pth`@`localhost` PROCEDURE `update_shop`(
    IN p_shop_id BIGINT,
    IN p_subscription_tracking_id BIGINT,
    IN p_name VARCHAR(255),
    IN p_description TEXT,
    IN p_address VARCHAR(255),
    IN p_phone VARCHAR(255),
    IN p_email VARCHAR(255),
    IN p_website VARCHAR(255),
    IN p_logo_image_path VARCHAR(255),
    IN p_is_active TINYINT(1),
    IN p_clear_description TINYINT(1),
    IN p_clear_address TINYINT(1),
    IN p_clear_phone TINYINT(1),
    IN p_clear_email TINYINT(1),
    IN p_clear_website TINYINT(1),
    IN p_clear_logo_image_path TINYINT(1),
    out new_shop_id bigint
    
)
BEGIN
	DECLARE error_message VARCHAR(255) DEFAULT NULL;
	
   	DECLARE EXIT HANDLER FOR SQLEXCEPTION, sqlwarning
   	BEGIN
	   	GET DIAGNOSTICS CONDITION 1
	   		error_message = MESSAGE_TEXT;
	   	
	   	SELECT error_message as error_message;
   		
	END;

    START TRANSACTION;
       
   		UPDATE shops
    	SET
        subscription_tracking_id = COALESCE(p_subscription_tracking_id, subscription_tracking_id),
        name = COALESCE(p_name, name),
        address = CASE 
	        WHEN p_clear_address IS TRUE THEN NULL ELSE COALESCE(p_address, address) END,
        phone = CASE 
	        WHEN p_clear_phone IS TRUE THEN NULL ELSE COALESCE(p_phone, phone) END,
        email = CASE 
	        WHEN p_clear_email IS TRUE THEN NULL ELSE COALESCE(p_email, email) END,
        website = CASE 
	        WHEN p_clear_website IS TRUE THEN NULL ELSE COALESCE(p_website, website) END,
        description = CASE 
	        WHEN p_clear_description IS TRUE THEN NULL ELSE COALESCE(p_description, description) END,
        logo_image_path = CASE 
	        WHEN p_clear_logo_image_path IS TRUE THEN NULL ELSE COALESCE(p_logo_image_path, logo_image_path) END,
        is_active = COALESCE(p_is_active, is_active),
        updated_at = NOW()
    	WHERE id = p_shop_id;
   
   		SET new_shop_id = p_shop_id;
  
   COMMIT;

END ;;
DELIMITER ;
/*!50003 SET sql_mode              = @saved_sql_mode */ ;
/*!50003 SET character_set_client  = @saved_cs_client */ ;
/*!50003 SET character_set_results = @saved_cs_results */ ;
/*!50003 SET collation_connection  = @saved_col_connection */ ;
/*!50003 SET @saved_sql_mode       = @@sql_mode */ ;
/*!50003 SET sql_mode              = 'IGNORE_SPACE,STRICT_TRANS_TABLES,ERROR_FOR_DIVISION_BY_ZERO,NO_AUTO_CREATE_USER,NO_ENGINE_SUBSTITUTION' */ ;
/*!50003 DROP PROCEDURE IF EXISTS `update_size` */;
/*!50003 SET @saved_cs_client      = @@character_set_client */ ;
/*!50003 SET @saved_cs_results     = @@character_set_results */ ;
/*!50003 SET @saved_col_connection = @@collation_connection */ ;
/*!50003 SET character_set_client  = utf8mb4 */ ;
/*!50003 SET character_set_results = utf8mb4 */ ;
/*!50003 SET collation_connection  = utf8mb4_general_ci */ ;
DELIMITER ;;
CREATE DEFINER=`pth`@`localhost` PROCEDURE `update_size`(
    IN p_size_id BIGINT,
    IN p_name VARCHAR(255),
    IN p_description TEXT,
    IN p_is_deleted TINYINT(1),
    IN p_shop_ids VARCHAR(255),
    IN p_clear_shops TINYINT(1),
    IN p_clear_description TINYINT(1),
    out new_size_id bigint
    
)
BEGIN
	DECLARE shop_id bigint default NULL;
    DECLARE shop_exists INT DEFAULT 0;
    DECLARE shop_id_x INT DEFAULT 1;
    DECLARE shop_id_exists INT DEFAULT 0;
   	DECLARE shop_size_exists INT DEFAULT 0;
   
    DECLARE error_code VARCHAR(255) default NULL;
    DECLARE error_message VARCHAR(255) default NULL;
   
   	DECLARE EXIT HANDLER FOR SQLEXCEPTION, sqlwarning
   	BEGIN
	   	GET DIAGNOSTICS CONDITION 1
	   		error_message = MESSAGE_TEXT;
	   	
	   	SELECT error_message as error_message;
   		
	END;

   		UPDATE sizes
    	SET
        name = COALESCE(p_name, name),
        is_deleted = COALESCE(p_is_deleted, is_deleted),
        description = CASE 
	        WHEN p_clear_description IS TRUE THEN NULL ELSE COALESCE(p_description, description) END,
        updated_at = NOW()
    	WHERE id = p_size_id;
    
    	IF p_clear_shops IS TRUE THEN
    		SELECT COUNT(*) INTO shop_size_exists
        	FROM shop_sizes WHERE size_id = p_size_id;
        	IF shop_size_exists > 0 THEN
        		DELETE FROM shop_sizes WHERE size_id = p_size_id;
        	END IF;
    	ELSE
    		IF p_shop_ids IS NOT NULL THEN
    			SELECT COUNT(*) INTO shop_size_exists
        		FROM shop_sizes WHERE size_id = p_size_id;
        		IF shop_size_exists > 0 THEN
        			DELETE FROM shop_sizes WHERE size_id = p_size_id;
        		END IF;
           		SET shop_id_exists = LENGTH(p_shop_ids) - LENGTH(REPLACE(p_shop_ids, ',', '')) + 1;
       
        		SELECT COUNT(*) INTO shop_exists
        		FROM shops
        		WHERE FIND_IN_SET(id, REGEXP_REPLACE(p_shop_ids, '\\s+', '')) > 0;
    
        		IF shop_exists = shop_id_exists THEN
            		WHILE shop_id_x <= shop_exists DO
                		SET shop_id = TRIM(SUBSTRING_INDEX(SUBSTRING_INDEX(p_shop_ids, ',', shop_id_x), ',', -1));
        
            			INSERT INTO shop_sizes (size_id, shop_id) VALUES (p_size_id, shop_id);
        
                		SET shop_id_x = shop_id_x + 1;
            		END WHILE;
           		ELSE
               		SET error_message = CONCAT('Some of your given shop_ids ', '[', REGEXP_REPLACE(p_shop_ids, '\\s+', ''), ']', ' not found');
              
               		SIGNAL SQLSTATE '45000' SET MESSAGE_TEXT = error_message;
           		END IF;
       
       		END IF;   
    	END IF;
   
   		SET new_size_id = p_size_id;
  
END ;;
DELIMITER ;
/*!50003 SET sql_mode              = @saved_sql_mode */ ;
/*!50003 SET character_set_client  = @saved_cs_client */ ;
/*!50003 SET character_set_results = @saved_cs_results */ ;
/*!50003 SET collation_connection  = @saved_col_connection */ ;
/*!50003 SET @saved_sql_mode       = @@sql_mode */ ;
/*!50003 SET sql_mode              = 'IGNORE_SPACE,STRICT_TRANS_TABLES,ERROR_FOR_DIVISION_BY_ZERO,NO_AUTO_CREATE_USER,NO_ENGINE_SUBSTITUTION' */ ;
/*!50003 DROP PROCEDURE IF EXISTS `update_subscription_payment` */;
/*!50003 SET @saved_cs_client      = @@character_set_client */ ;
/*!50003 SET @saved_cs_results     = @@character_set_results */ ;
/*!50003 SET @saved_col_connection = @@collation_connection */ ;
/*!50003 SET character_set_client  = utf8mb4 */ ;
/*!50003 SET character_set_results = utf8mb4 */ ;
/*!50003 SET collation_connection  = utf8mb4_general_ci */ ;
DELIMITER ;;
CREATE DEFINER=`pth`@`localhost` PROCEDURE `update_subscription_payment`(
    IN p_subscription_payment_id BIGINT,
    IN p_user_id BIGINT,
    IN p_subscription_plan_id BIGINT,
    IN p_amount_paid DECIMAL(15,2),
    IN p_status ENUM('UPGRADE', 'DOWNGRADE', 'NORMAL', 'RENEW', 'CANCEL'),
    IN p_description TEXT,
    IN p_clear_description TINYINT(1),
    out new_subscription_payment_id bigint
    
)
BEGIN
	DECLARE error_message VARCHAR(255) DEFAULT NULL;
	
   	DECLARE EXIT HANDLER FOR SQLEXCEPTION, sqlwarning
   	BEGIN
	   	GET DIAGNOSTICS CONDITION 1
	   		error_message = MESSAGE_TEXT;
	   	
	   	SELECT error_message as error_message;
   		
	END;
       
   		UPDATE subscription_payments
    	SET
        user_id = COALESCE(p_user_id, user_id),
        subscription_plan_id = COALESCE(p_subscription_plan_id, subscription_plan_id),
        amount_paid = COALESCE(p_amount_paid, amount_paid),
        status = COALESCE(p_status, status),
        description = CASE 
	        WHEN p_clear_description IS TRUE THEN NULL ELSE COALESCE(p_description, description) END,
        updated_at = NOW()
    	WHERE id = p_subscription_payment_id;
   
   		SET new_subscription_payment_id = p_subscription_payment_id;

END ;;
DELIMITER ;
/*!50003 SET sql_mode              = @saved_sql_mode */ ;
/*!50003 SET character_set_client  = @saved_cs_client */ ;
/*!50003 SET character_set_results = @saved_cs_results */ ;
/*!50003 SET collation_connection  = @saved_col_connection */ ;
/*!50003 SET @saved_sql_mode       = @@sql_mode */ ;
/*!50003 SET sql_mode              = 'IGNORE_SPACE,STRICT_TRANS_TABLES,ERROR_FOR_DIVISION_BY_ZERO,NO_AUTO_CREATE_USER,NO_ENGINE_SUBSTITUTION' */ ;
/*!50003 DROP PROCEDURE IF EXISTS `update_subscription_plan` */;
/*!50003 SET @saved_cs_client      = @@character_set_client */ ;
/*!50003 SET @saved_cs_results     = @@character_set_results */ ;
/*!50003 SET @saved_col_connection = @@collation_connection */ ;
/*!50003 SET character_set_client  = utf8mb4 */ ;
/*!50003 SET character_set_results = utf8mb4 */ ;
/*!50003 SET collation_connection  = utf8mb4_general_ci */ ;
DELIMITER ;;
CREATE DEFINER=`pth`@`localhost` PROCEDURE `update_subscription_plan`(
    IN p_subscription_plan_id BIGINT,
    IN p_name VARCHAR(50),
    IN p_price DECIMAL(15,2),
    IN p_description TEXT,
    IN p_duration_in_days INT,
    IN p_shop_limit INT,
    IN p_user_limit INT,
    IN p_clear_description TINYINT(1),
    out new_subscription_plan_id bigint
    
)
BEGIN
	DECLARE error_message VARCHAR(255) DEFAULT NULL;
	
   	DECLARE EXIT HANDLER FOR SQLEXCEPTION, sqlwarning
   	BEGIN
	   	GET DIAGNOSTICS CONDITION 1
	   		error_message = MESSAGE_TEXT;
	   	
	   	SELECT error_message as error_message;
   		
	END;
       
   		UPDATE subscription_plans
    	SET
        name = COALESCE(p_name, name),
        price = COALESCE(p_price, price),
        duration_in_days = COALESCE(p_duration_in_days, duration_in_days),
        shop_limit = COALESCE(p_shop_limit, shop_limit),
        user_limit = COALESCE(p_user_limit, user_limit),
        description = CASE 
	        WHEN p_clear_description IS TRUE THEN NULL ELSE COALESCE(p_description, description) END,
        updated_at = NOW()
    	WHERE id = p_subscription_plan_id;
   
   		SET new_subscription_plan_id = p_subscription_plan_id;

END ;;
DELIMITER ;
/*!50003 SET sql_mode              = @saved_sql_mode */ ;
/*!50003 SET character_set_client  = @saved_cs_client */ ;
/*!50003 SET character_set_results = @saved_cs_results */ ;
/*!50003 SET collation_connection  = @saved_col_connection */ ;
/*!50003 SET @saved_sql_mode       = @@sql_mode */ ;
/*!50003 SET sql_mode              = 'IGNORE_SPACE,STRICT_TRANS_TABLES,ERROR_FOR_DIVISION_BY_ZERO,NO_AUTO_CREATE_USER,NO_ENGINE_SUBSTITUTION' */ ;
/*!50003 DROP PROCEDURE IF EXISTS `update_subscription_tracking` */;
/*!50003 SET @saved_cs_client      = @@character_set_client */ ;
/*!50003 SET @saved_cs_results     = @@character_set_results */ ;
/*!50003 SET @saved_col_connection = @@collation_connection */ ;
/*!50003 SET character_set_client  = utf8mb4 */ ;
/*!50003 SET character_set_results = utf8mb4 */ ;
/*!50003 SET collation_connection  = utf8mb4_general_ci */ ;
DELIMITER ;;
CREATE DEFINER=`pth`@`localhost` PROCEDURE `update_subscription_tracking`(
    IN p_subscription_tracking_id BIGINT,
    IN p_user_id BIGINT,
    IN p_subscription_payment_id BIGINT,
    IN p_amount_paid DECIMAL(15,2),
    IN p_description TEXT,
    IN p_status ENUM('ACTIVE', 'EXPIRED', 'CANCALED', 'PAUSED'),
    IN p_auto_renew TINYINT(1),
    IN p_start_date DATETIME,
    IN p_end_date DATETIME,
    IN p_shop_limit INT,
    IN p_shop_limit_action VARCHAR(50),
    IN p_user_limit INT,
    IN p_user_limit_action VARCHAR(50),
    IN p_current_shop_count INT,
    IN p_current_shop_count_action VARCHAR(50),
	IN p_current_user_count INT,
    IN p_current_user_count_action VARCHAR(50),
    IN p_clear_description TINYINT(1),
    out new_subscription_tracking_id bigint
    
)
BEGIN
	DECLARE error_message VARCHAR(255) DEFAULT NULL;
	
   	DECLARE EXIT HANDLER FOR SQLEXCEPTION, sqlwarning
   	BEGIN
	   	GET DIAGNOSTICS CONDITION 1
	   		error_message = MESSAGE_TEXT;
	   	
	   	SELECT error_message as error_message;
   		
	END;
       
   		UPDATE subscription_trackings
    	SET
        user_id = COALESCE(p_user_id, user_id),
        subscription_payment_id = COALESCE(p_subscription_payment_id, subscription_payment_id),
        amount_paid = COALESCE(p_amount_paid, amount_paid),
        status = COALESCE(p_status, status),
        description = CASE 
	        WHEN p_clear_description IS TRUE THEN NULL ELSE COALESCE(p_description, description) END,
	    auto_renew = COALESCE(p_auto_renew, auto_renew),
	    start_date = COALESCE(p_start_date, start_date),
	    end_date = COALESCE(p_end_date, end_date),
	   	start_date = COALESCE(p_start_date, start_date),
	    end_date = COALESCE(p_end_date, end_date),
	    shop_limit = CASE
            WHEN p_shop_limit_action = 'INCREASE' THEN shop_limit + p_shop_limit
            WHEN p_shop_limit_action = 'DECREASE' THEN shop_limit - p_shop_limit
            ELSE COALESCE(p_shop_limit, shop_limit)
        END,
        user_limit = CASE
            WHEN p_user_limit_action = 'INCREASE' THEN user_limit + p_user_limit
            WHEN p_user_limit_action = 'DECREASE' THEN user_limit - p_user_limit
            ELSE COALESCE(p_user_limit, user_limit)
        END,
        current_shop_count = CASE
            WHEN p_current_shop_count_action = 'INCREASE' THEN current_shop_count + p_current_shop_count
            WHEN p_current_shop_count_action = 'DECREASE' THEN current_shop_count - p_current_shop_count
            ELSE COALESCE(p_current_shop_count, current_shop_count)
        END,
        current_user_count = CASE
            WHEN p_current_user_count_action = 'INCREASE' THEN current_user_count + p_current_user_count
            WHEN p_current_user_count_action = 'DECREASE' THEN current_user_count - p_current_user_count
            ELSE COALESCE(p_current_user_count, current_user_count)
        END,
        updated_at = NOW()
    	WHERE id = p_subscription_tracking_id;
   
   		SET new_subscription_tracking_id = p_subscription_tracking_id;

END ;;
DELIMITER ;
/*!50003 SET sql_mode              = @saved_sql_mode */ ;
/*!50003 SET character_set_client  = @saved_cs_client */ ;
/*!50003 SET character_set_results = @saved_cs_results */ ;
/*!50003 SET collation_connection  = @saved_col_connection */ ;
/*!50003 SET @saved_sql_mode       = @@sql_mode */ ;
/*!50003 SET sql_mode              = 'IGNORE_SPACE,STRICT_TRANS_TABLES,ERROR_FOR_DIVISION_BY_ZERO,NO_AUTO_CREATE_USER,NO_ENGINE_SUBSTITUTION' */ ;
/*!50003 DROP PROCEDURE IF EXISTS `update_type` */;
/*!50003 SET @saved_cs_client      = @@character_set_client */ ;
/*!50003 SET @saved_cs_results     = @@character_set_results */ ;
/*!50003 SET @saved_col_connection = @@collation_connection */ ;
/*!50003 SET character_set_client  = utf8mb4 */ ;
/*!50003 SET character_set_results = utf8mb4 */ ;
/*!50003 SET collation_connection  = utf8mb4_general_ci */ ;
DELIMITER ;;
CREATE DEFINER=`pth`@`localhost` PROCEDURE `update_type`(
    IN p_type_id BIGINT,
    IN p_name VARCHAR(255),
    IN p_description TEXT,
    IN p_is_deleted TINYINT(1),
    IN p_shop_ids VARCHAR(255),
    IN p_clear_shops TINYINT(1),
    IN p_clear_description TINYINT(1),
    out new_type_id bigint
    
)
BEGIN
	DECLARE shop_id bigint default NULL;
    DECLARE shop_exists INT DEFAULT 0;
    DECLARE shop_id_x INT DEFAULT 1;
    DECLARE shop_id_exists INT DEFAULT 0;
   	DECLARE shop_type_exists INT DEFAULT 0;
   
    DECLARE error_code VARCHAR(255) default NULL;
    DECLARE error_message VARCHAR(255) default NULL;
   
   	DECLARE EXIT HANDLER FOR SQLEXCEPTION, sqlwarning
   	BEGIN
	   	GET DIAGNOSTICS CONDITION 1
	   		error_message = MESSAGE_TEXT;
	   	
	   	SELECT error_message as error_message;
   		
	END;

   		UPDATE types
    	SET
        name = COALESCE(p_name, name),
        is_deleted = COALESCE(p_is_deleted, is_deleted),
        description = CASE 
	        WHEN p_clear_description IS TRUE THEN NULL ELSE COALESCE(p_description, description) END,
        updated_at = NOW()
    	WHERE id = p_type_id;
    
    	IF p_clear_shops IS TRUE THEN
    		SELECT COUNT(*) INTO shop_type_exists
        	FROM shop_types WHERE type_id = p_type_id;
        	IF shop_type_exists > 0 THEN
        		DELETE FROM shop_types WHERE type_id = p_type_id;
        	END IF;
    	ELSE
    		IF p_shop_ids IS NOT NULL THEN
    			SELECT COUNT(*) INTO shop_type_exists
        		FROM shop_types WHERE type_id = p_type_id;
        		IF shop_type_exists > 0 THEN
        			DELETE FROM shop_types WHERE type_id = p_type_id;
        		END IF;
           		SET shop_id_exists = LENGTH(p_shop_ids) - LENGTH(REPLACE(p_shop_ids, ',', '')) + 1;
       
        		SELECT COUNT(*) INTO shop_exists
        		FROM shops
        		WHERE FIND_IN_SET(id, REGEXP_REPLACE(p_shop_ids, '\\s+', '')) > 0;
    
        		IF shop_exists = shop_id_exists THEN
            		WHILE shop_id_x <= shop_exists DO
                		SET shop_id = TRIM(SUBSTRING_INDEX(SUBSTRING_INDEX(p_shop_ids, ',', shop_id_x), ',', -1));
        
            			INSERT INTO shop_types (type_id, shop_id) VALUES (p_type_id, shop_id);
        
                		SET shop_id_x = shop_id_x + 1;
            		END WHILE;
           		ELSE
               		SET error_message = CONCAT('Some of your given shop_ids ', '[', REGEXP_REPLACE(p_shop_ids, '\\s+', ''), ']', ' not found');
              
               		SIGNAL SQLSTATE '45000' SET MESSAGE_TEXT = error_message;
           		END IF;
       
       		END IF;   
    	END IF;
   
   		SET new_type_id = p_type_id;
  
END ;;
DELIMITER ;
/*!50003 SET sql_mode              = @saved_sql_mode */ ;
/*!50003 SET character_set_client  = @saved_cs_client */ ;
/*!50003 SET character_set_results = @saved_cs_results */ ;
/*!50003 SET collation_connection  = @saved_col_connection */ ;
/*!50003 SET @saved_sql_mode       = @@sql_mode */ ;
/*!50003 SET sql_mode              = 'IGNORE_SPACE,STRICT_TRANS_TABLES,ERROR_FOR_DIVISION_BY_ZERO,NO_AUTO_CREATE_USER,NO_ENGINE_SUBSTITUTION' */ ;
/*!50003 DROP PROCEDURE IF EXISTS `update_user` */;
/*!50003 SET @saved_cs_client      = @@character_set_client */ ;
/*!50003 SET @saved_cs_results     = @@character_set_results */ ;
/*!50003 SET @saved_col_connection = @@collation_connection */ ;
/*!50003 SET character_set_client  = utf8mb4 */ ;
/*!50003 SET character_set_results = utf8mb4 */ ;
/*!50003 SET collation_connection  = utf8mb4_general_ci */ ;
DELIMITER ;;
CREATE DEFINER=`pth`@`localhost` PROCEDURE `update_user`(
    IN p_user_id BIGINT,
    IN p_fullname VARCHAR(70),
    IN p_username VARCHAR(70),
    IN p_email VARCHAR(255),
    IN p_password VARCHAR(255),
    IN p_is_active TINYINT(1),
    IN p_is_deleted TINYINT(1),
    IN p_role_ids VARCHAR(255),
    IN p_last_login DATETIME,
    IN p_profile_image_path VARCHAR(255),
    IN p_clear_roles TINYINT(1),
    IN p_clear_profile_image_path TINYINT(1),
    IN p_clear_fullname TINYINT(1),
    IN p_clear_email TINYINT(1),
    IN p_clear_last_login TINYINT(1),
    IN p_subscription_tracking_id BIGINT,
    IN p_clear_subscription_tracking TINYINT(1),
    out new_user_id bigint
    
)
BEGIN
	DECLARE role_id bigint default NULL;
    DECLARE role_exists INT DEFAULT 0;
    DECLARE role_id_x INT DEFAULT 1;
    DECLARE role_id_exists INT DEFAULT 0;
   	DECLARE user_role_exists INT DEFAULT 0;
   
    DECLARE error_code VARCHAR(255) default NULL;
    DECLARE error_message VARCHAR(255) default NULL;
   
   	DECLARE EXIT HANDLER FOR SQLEXCEPTION, sqlwarning
   	BEGIN
	   	GET DIAGNOSTICS CONDITION 1
	   		error_message = MESSAGE_TEXT;
	   	
	   	SELECT error_message as error_message;
   		
	END;

   		UPDATE users
    	SET
        fullname = CASE 
	        WHEN p_clear_fullname IS TRUE THEN NULL ELSE COALESCE(p_fullname, fullname) END,
	    email = CASE 
	        WHEN p_clear_email IS TRUE THEN NULL ELSE COALESCE(p_email, email) END,
        username = COALESCE(p_username, username),
        password = COALESCE(p_password, password),
        is_active = COALESCE(p_is_active, is_active),
        is_deleted = COALESCE(p_is_deleted, is_deleted),
        subscription_tracking_id = CASE 
	        WHEN p_clear_subscription_tracking IS TRUE THEN NULL ELSE COALESCE(p_subscription_tracking_id, subscription_tracking_id) END,
        last_login = CASE 
	        WHEN p_clear_last_login IS TRUE THEN NULL ELSE COALESCE(p_last_login, last_login) END,
        profile_image_path = CASE 
	        WHEN p_clear_profile_image_path IS TRUE THEN NULL ELSE COALESCE(p_profile_image_path, profile_image_path) END,
        updated_at = NOW()
    	WHERE id = p_user_id;
    
    	IF p_clear_roles IS TRUE THEN
    		SELECT COUNT(*) INTO user_role_exists
        	FROM user_roles WHERE user_id = p_user_id;
        	IF user_role_exists > 0 THEN
        		DELETE FROM user_roles WHERE user_id = p_user_id;
        	END IF;
    	ELSE
    		IF p_role_ids IS NOT NULL THEN
    			SELECT COUNT(*) INTO user_role_exists
        		FROM user_roles WHERE user_id = p_user_id;
        		IF user_role_exists > 0 THEN
        			DELETE FROM user_roles WHERE user_id = p_user_id;
        		END IF;
           		SET role_id_exists = LENGTH(p_role_ids) - LENGTH(REPLACE(p_role_ids, ',', '')) + 1;
       
        		SELECT COUNT(*) INTO role_exists
        		FROM roles
        		WHERE FIND_IN_SET(id, REGEXP_REPLACE(p_role_ids, '\\s+', '')) > 0;
    
        		IF role_exists = role_id_exists THEN
            		WHILE role_id_x <= role_exists DO
                		SET role_id = TRIM(SUBSTRING_INDEX(SUBSTRING_INDEX(p_role_ids, ',', role_id_x), ',', -1));
        
            			INSERT INTO user_roles (user_id, role_id) VALUES (p_user_id, role_id);
        
                		SET role_id_x = role_id_x + 1;
            		END WHILE;
           		ELSE
               		SET error_message = CONCAT('Some of your given role_ids ', '[', REGEXP_REPLACE(p_role_ids, '\\s+', ''), ']', ' not found');
              
               		SIGNAL SQLSTATE '45000' SET MESSAGE_TEXT = error_message;
           		END IF;
       
       		END IF;   
    	END IF;
   
   		SET new_user_id = p_user_id;
  
END ;;
DELIMITER ;
/*!50003 SET sql_mode              = @saved_sql_mode */ ;
/*!50003 SET character_set_client  = @saved_cs_client */ ;
/*!50003 SET character_set_results = @saved_cs_results */ ;
/*!50003 SET collation_connection  = @saved_col_connection */ ;
/*!50003 SET @saved_sql_mode       = @@sql_mode */ ;
/*!50003 SET sql_mode              = 'IGNORE_SPACE,STRICT_TRANS_TABLES,ERROR_FOR_DIVISION_BY_ZERO,NO_AUTO_CREATE_USER,NO_ENGINE_SUBSTITUTION' */ ;
/*!50003 DROP PROCEDURE IF EXISTS `update_vat` */;
/*!50003 SET @saved_cs_client      = @@character_set_client */ ;
/*!50003 SET @saved_cs_results     = @@character_set_results */ ;
/*!50003 SET @saved_col_connection = @@collation_connection */ ;
/*!50003 SET character_set_client  = utf8mb4 */ ;
/*!50003 SET character_set_results = utf8mb4 */ ;
/*!50003 SET collation_connection  = utf8mb4_general_ci */ ;
DELIMITER ;;
CREATE DEFINER=`pth`@`localhost` PROCEDURE `update_vat`(
    IN p_vat_id BIGINT,
    IN p_name VARCHAR(50),
    IN p_rate DECIMAL(5,2),
    IN p_description TEXT,
    IN p_is_deleted TINYINT(1),
    IN p_clear_description TINYINT(1),
    out new_vat_id bigint
    
)
BEGIN
   
    DECLARE error_code VARCHAR(255) default NULL;
    DECLARE error_message VARCHAR(255) default NULL;
   
   	DECLARE EXIT HANDLER FOR SQLEXCEPTION, sqlwarning
   	BEGIN
	   	GET DIAGNOSTICS CONDITION 1
	   		error_message = MESSAGE_TEXT;
	   	
	   	SELECT error_message as error_message;
   		
	END;

   		UPDATE vats
    	SET
        name = COALESCE(p_name, name),
        rate = COALESCE(p_rate, rate),
        is_deleted = COALESCE(p_is_deleted, is_deleted),
        description = CASE 
	        WHEN p_clear_description IS TRUE THEN NULL ELSE COALESCE(p_description, description) END,
        updated_at = NOW()
    	WHERE id = p_vat_id;
   
   		SET new_vat_id = p_vat_id;
  
END ;;
DELIMITER ;
/*!50003 SET sql_mode              = @saved_sql_mode */ ;
/*!50003 SET character_set_client  = @saved_cs_client */ ;
/*!50003 SET character_set_results = @saved_cs_results */ ;
/*!50003 SET collation_connection  = @saved_col_connection */ ;
/*!50003 SET @saved_sql_mode       = @@sql_mode */ ;
/*!50003 SET sql_mode              = 'IGNORE_SPACE,STRICT_TRANS_TABLES,ERROR_FOR_DIVISION_BY_ZERO,NO_AUTO_CREATE_USER,NO_ENGINE_SUBSTITUTION' */ ;
/*!50003 DROP PROCEDURE IF EXISTS `update_wallet` */;
/*!50003 SET @saved_cs_client      = @@character_set_client */ ;
/*!50003 SET @saved_cs_results     = @@character_set_results */ ;
/*!50003 SET @saved_col_connection = @@collation_connection */ ;
/*!50003 SET character_set_client  = utf8mb4 */ ;
/*!50003 SET character_set_results = utf8mb4 */ ;
/*!50003 SET collation_connection  = utf8mb4_general_ci */ ;
DELIMITER ;;
CREATE DEFINER=`pth`@`localhost` PROCEDURE `update_wallet`(
	IN p_wallet_id BIGINT,
    IN p_name VARCHAR(255),
    IN p_ref_number VARCHAR(255),
    IN p_amount DECIMAL(15,2),
    IN p_user_id BIGINT,
    IN p_is_active TINYINT(1),
    IN p_is_deleted TINYINT(1),
    IN p_action VARCHAR(50),
    out new_wallet_id bigint
    
)
BEGIN
	DECLARE error_message VARCHAR(255) DEFAULT NULL;
	
   	DECLARE EXIT HANDLER FOR SQLEXCEPTION, sqlwarning
   	BEGIN
	   	GET DIAGNOSTICS CONDITION 1
	   		error_message = MESSAGE_TEXT;
	   	
	   	SELECT error_message as error_message;
   		
	END;
       
   		UPDATE wallets
    	SET
        name = COALESCE(p_name, name),
        ref_number = COALESCE(p_ref_number, ref_number),
        amount = CASE
            WHEN p_action = 'DEPOSIT' THEN amount + p_amount
            WHEN p_action = 'WITHDRAWAL' THEN amount - p_amount
            WHEN p_action = 'DEDUCT' THEN amount - p_amount
            ELSE COALESCE(p_amount, amount)
        END,
        user_id = COALESCE(p_user_id, user_id),
        is_active = COALESCE(p_is_active, is_active),
        is_deleted = COALESCE(p_is_deleted, is_deleted),
        updated_at = NOW()
    	WHERE id = p_wallet_id;
   
   		SET new_wallet_id = p_wallet_id;

END ;;
DELIMITER ;
/*!50003 SET sql_mode              = @saved_sql_mode */ ;
/*!50003 SET character_set_client  = @saved_cs_client */ ;
/*!50003 SET character_set_results = @saved_cs_results */ ;
/*!50003 SET collation_connection  = @saved_col_connection */ ;
/*!50003 SET @saved_sql_mode       = @@sql_mode */ ;
/*!50003 SET sql_mode              = 'IGNORE_SPACE,STRICT_TRANS_TABLES,ERROR_FOR_DIVISION_BY_ZERO,NO_AUTO_CREATE_USER,NO_ENGINE_SUBSTITUTION' */ ;
/*!50003 DROP PROCEDURE IF EXISTS `update_wallet_transaction` */;
/*!50003 SET @saved_cs_client      = @@character_set_client */ ;
/*!50003 SET @saved_cs_results     = @@character_set_results */ ;
/*!50003 SET @saved_col_connection = @@collation_connection */ ;
/*!50003 SET character_set_client  = utf8mb4 */ ;
/*!50003 SET character_set_results = utf8mb4 */ ;
/*!50003 SET collation_connection  = utf8mb4_general_ci */ ;
DELIMITER ;;
CREATE DEFINER=`pth`@`localhost` PROCEDURE `update_wallet_transaction`(
	IN p_wallet_transaction_id BIGINT,
    IN p_wallet_id VARCHAR(255),
    IN p_transaction_type enum('DEPOSIT','WITHDRAWAL','DEDUCT','TRANSFER'),
    IN p_amount DECIMAL(15,2),
    IN p_description TEXT,
    out new_wallet_transaction_id bigint
    
)
BEGIN
	DECLARE error_message VARCHAR(255) DEFAULT NULL;
	
   	DECLARE EXIT HANDLER FOR SQLEXCEPTION, sqlwarning
   	BEGIN
	   	GET DIAGNOSTICS CONDITION 1
	   		error_message = MESSAGE_TEXT;
	   	
	   	SELECT error_message as error_message;
   		
	END;
       
   		UPDATE wallet_transactions
    	SET
        wallet_id = COALESCE(p_wallet_id, wallet_id),
        transaction_type = COALESCE(p_transaction_type, transaction_type),
        amount = COALESCE(p_amount, amount),
        description = COALESCE(p_description, description),
        updated_at = NOW()
    	WHERE id = p_wallet_transaction_id;
   
   		SET new_wallet_transaction_id = p_wallet_transaction_id;

END ;;
DELIMITER ;
/*!50003 SET sql_mode              = @saved_sql_mode */ ;
/*!50003 SET character_set_client  = @saved_cs_client */ ;
/*!50003 SET character_set_results = @saved_cs_results */ ;
/*!50003 SET collation_connection  = @saved_col_connection */ ;
/*!40103 SET TIME_ZONE=@OLD_TIME_ZONE */;

/*!40101 SET SQL_MODE=@OLD_SQL_MODE */;
/*!40014 SET FOREIGN_KEY_CHECKS=@OLD_FOREIGN_KEY_CHECKS */;
/*!40014 SET UNIQUE_CHECKS=@OLD_UNIQUE_CHECKS */;
/*!40101 SET CHARACTER_SET_CLIENT=@OLD_CHARACTER_SET_CLIENT */;
/*!40101 SET CHARACTER_SET_RESULTS=@OLD_CHARACTER_SET_RESULTS */;
/*!40101 SET COLLATION_CONNECTION=@OLD_COLLATION_CONNECTION */;
/*!40111 SET SQL_NOTES=@OLD_SQL_NOTES */;

-- Dump completed on 2025-01-20  0:54:32
