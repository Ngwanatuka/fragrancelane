-- MySQL dump 10.13  Distrib 8.0.45, for Linux (x86_64)
--
-- Host: localhost    Database: perfume_db
-- ------------------------------------------------------
-- Server version	8.0.45

/*!40101 SET @OLD_CHARACTER_SET_CLIENT=@@CHARACTER_SET_CLIENT */;
/*!40101 SET @OLD_CHARACTER_SET_RESULTS=@@CHARACTER_SET_RESULTS */;
/*!40101 SET @OLD_COLLATION_CONNECTION=@@COLLATION_CONNECTION */;
/*!50503 SET NAMES utf8mb4 */;
/*!40103 SET @OLD_TIME_ZONE=@@TIME_ZONE */;
/*!40103 SET TIME_ZONE='+00:00' */;
/*!40014 SET @OLD_UNIQUE_CHECKS=@@UNIQUE_CHECKS, UNIQUE_CHECKS=0 */;
/*!40014 SET @OLD_FOREIGN_KEY_CHECKS=@@FOREIGN_KEY_CHECKS, FOREIGN_KEY_CHECKS=0 */;
/*!40101 SET @OLD_SQL_MODE=@@SQL_MODE, SQL_MODE='NO_AUTO_VALUE_ON_ZERO' */;
/*!40111 SET @OLD_SQL_NOTES=@@SQL_NOTES, SQL_NOTES=0 */;

--
-- Table structure for table `cart_items`
--

DROP TABLE IF EXISTS `cart_items`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `cart_items` (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `cart_id` bigint DEFAULT NULL,
  `product_id` bigint DEFAULT NULL,
  `quantity` int DEFAULT NULL,
  PRIMARY KEY (`id`),
  KEY `cart_id` (`cart_id`),
  KEY `product_id` (`product_id`),
  CONSTRAINT `cart_items_ibfk_1` FOREIGN KEY (`cart_id`) REFERENCES `carts` (`id`),
  CONSTRAINT `cart_items_ibfk_2` FOREIGN KEY (`product_id`) REFERENCES `products` (`id`)
) ENGINE=InnoDB AUTO_INCREMENT=60 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `cart_items`
--

LOCK TABLES `cart_items` WRITE;
/*!40000 ALTER TABLE `cart_items` DISABLE KEYS */;
INSERT INTO `cart_items` VALUES (55,11,117,1),(56,11,110,1),(57,11,106,2),(59,8,108,1);
/*!40000 ALTER TABLE `cart_items` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `carts`
--

DROP TABLE IF EXISTS `carts`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `carts` (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `user_id` bigint DEFAULT NULL,
  PRIMARY KEY (`id`),
  KEY `user_id` (`user_id`),
  CONSTRAINT `carts_ibfk_1` FOREIGN KEY (`user_id`) REFERENCES `users` (`id`)
) ENGINE=InnoDB AUTO_INCREMENT=13 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `carts`
--

LOCK TABLES `carts` WRITE;
/*!40000 ALTER TABLE `carts` DISABLE KEYS */;
INSERT INTO `carts` VALUES (4,4),(5,5),(6,7),(7,8),(8,9),(9,10),(10,11),(11,12),(12,13);
/*!40000 ALTER TABLE `carts` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `categories`
--

DROP TABLE IF EXISTS `categories`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `categories` (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `name` varchar(255) NOT NULL,
  `description` varchar(255) DEFAULT NULL,
  PRIMARY KEY (`id`),
  UNIQUE KEY `name` (`name`)
) ENGINE=InnoDB AUTO_INCREMENT=8 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `categories`
--

LOCK TABLES `categories` WRITE;
/*!40000 ALTER TABLE `categories` DISABLE KEYS */;
INSERT INTO `categories` VALUES (4,'Women','Fragrances for women'),(5,'Men','Fragrances for men'),(6,'Unisex','Fragrances for everyone'),(7,'Exclusive Test','Special products for live testing');
/*!40000 ALTER TABLE `categories` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `flyway_schema_history`
--

DROP TABLE IF EXISTS `flyway_schema_history`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `flyway_schema_history` (
  `installed_rank` int NOT NULL,
  `version` varchar(50) DEFAULT NULL,
  `description` varchar(200) NOT NULL,
  `type` varchar(20) NOT NULL,
  `script` varchar(1000) NOT NULL,
  `checksum` int DEFAULT NULL,
  `installed_by` varchar(100) NOT NULL,
  `installed_on` timestamp NOT NULL DEFAULT CURRENT_TIMESTAMP,
  `execution_time` int NOT NULL,
  `success` tinyint(1) NOT NULL,
  PRIMARY KEY (`installed_rank`),
  KEY `flyway_schema_history_s_idx` (`success`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `flyway_schema_history`
--

LOCK TABLES `flyway_schema_history` WRITE;
/*!40000 ALTER TABLE `flyway_schema_history` DISABLE KEYS */;
INSERT INTO `flyway_schema_history` VALUES (1,'1','Init','SQL','V1__Init.sql',1168860949,'perfume_user','2025-12-17 20:56:28',448,1),(2,'2','Add Seasonal Flags','SQL','V2__Add_Seasonal_Flags.sql',-1068124890,'perfume_user','2025-12-17 22:18:53',314,1),(3,'3','Add Season Column','SQL','V3__Add_Season_Column.sql',-1764495641,'perfume_user','2026-01-15 17:40:01',134,1),(4,'4','Add TimeOfDay Column','SQL','V4__Add_TimeOfDay_Column.sql',-829718678,'perfume_user','2026-01-15 17:51:15',52,1),(5,'5','Add Product Details','SQL','V5__Add_Product_Details.sql',1826054985,'perfume_user','2026-01-15 18:10:30',335,1),(6,'6','Add Fragrance Type','SQL','V6__Add_Fragrance_Type.sql',-1459841077,'perfume_user','2026-01-15 19:16:40',119,1),(7,'7','Add Payment Fields','SQL','V7__Add_Payment_Fields.sql',-1459448937,'perfume_user','2026-01-16 08:48:19',391,1),(8,'8','Add Reset Password Fields','SQL','V8__Add_Reset_Password_Fields.sql',944563008,'perfume_user','2026-01-22 10:59:38',169,1),(9,'9','Add Shipping Address','SQL','V9__Add_Shipping_Address.sql',621095075,'perfume_user','2026-01-23 09:13:28',249,1),(10,'10','Add Cognito Sub','SQL','V10__Add_Cognito_Sub.sql',-2025655166,'root','2026-01-30 13:57:03',314,1),(11,'11','Add Live Test Product','SQL','V11__Add_Live_Test_Product.sql',1614822872,'root','2026-02-03 08:31:36',25,1),(12,'12','Fix Live Test Product','SQL','V12__Fix_Live_Test_Product.sql',1419317044,'root','2026-02-03 08:54:45',18,1),(13,'13','Fix Enum Usage','SQL','V13__Fix_Enum_Usage.sql',-1388637480,'root','2026-02-03 09:04:49',30,1),(14,'14','Remove Live Test Product','SQL','V14__Remove_Live_Test_Product.sql',-1758425986,'root','2026-02-06 08:18:14',24,1),(15,'15','Restore Live Test Product','SQL','V15__Restore_Live_Test_Product.sql',1371373820,'root','2026-02-06 08:18:14',13,1),(16,'16','Add Promo Columns','SQL','V16__Add_Promo_Columns.sql',-439474209,'root','2026-02-11 16:31:18',70,1),(17,'17','Deduplicate Products','SQL','V17__Deduplicate_Products.sql',251197554,'root','2026-02-18 10:52:05',110,1),(18,'18','Add Receipt Email Sent','SQL','V18__Add_Receipt_Email_Sent.sql',-1786849566,'root','2026-02-23 20:35:40',66,1),(19,'19','Update Webp To Jpg','SQL','V19__Update_Webp_To_Jpg.sql',1801530562,'root','2026-02-24 14:51:22',33,1);
/*!40000 ALTER TABLE `flyway_schema_history` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `order_items`
--

DROP TABLE IF EXISTS `order_items`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `order_items` (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `order_id` bigint DEFAULT NULL,
  `product_id` bigint DEFAULT NULL,
  `quantity` int DEFAULT NULL,
  `price_at_purchase` decimal(10,2) DEFAULT NULL,
  PRIMARY KEY (`id`),
  KEY `order_id` (`order_id`),
  KEY `product_id` (`product_id`),
  CONSTRAINT `order_items_ibfk_1` FOREIGN KEY (`order_id`) REFERENCES `orders` (`id`),
  CONSTRAINT `order_items_ibfk_2` FOREIGN KEY (`product_id`) REFERENCES `products` (`id`)
) ENGINE=InnoDB AUTO_INCREMENT=8 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `order_items`
--

LOCK TABLES `order_items` WRITE;
/*!40000 ALTER TABLE `order_items` DISABLE KEYS */;
INSERT INTO `order_items` VALUES (1,1,103,1,320.00),(2,2,98,1,320.00),(3,3,98,1,320.00),(4,4,107,1,370.00),(5,5,104,1,350.00),(6,5,108,1,370.00),(7,6,104,1,525.00);
/*!40000 ALTER TABLE `order_items` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `orders`
--

DROP TABLE IF EXISTS `orders`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `orders` (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `user_id` bigint DEFAULT NULL,
  `total_amount` decimal(10,2) DEFAULT NULL,
  `status` varchar(50) DEFAULT NULL,
  `created_date` timestamp NULL DEFAULT NULL,
  `payment_id` varchar(255) DEFAULT NULL,
  `payment_method` varchar(50) DEFAULT NULL,
  `payment_status` varchar(50) DEFAULT 'PENDING',
  `recipient_name` varchar(255) DEFAULT NULL,
  `shipping_address` varchar(255) DEFAULT NULL,
  `city` varchar(100) DEFAULT NULL,
  `state` varchar(100) DEFAULT NULL,
  `zip_code` varchar(20) DEFAULT NULL,
  `country` varchar(100) DEFAULT NULL,
  `promo_code` varchar(255) DEFAULT NULL,
  `discount_amount` decimal(19,2) DEFAULT NULL,
  `receipt_email_sent` tinyint(1) DEFAULT '0',
  PRIMARY KEY (`id`),
  KEY `user_id` (`user_id`),
  CONSTRAINT `orders_ibfk_1` FOREIGN KEY (`user_id`) REFERENCES `users` (`id`)
) ENGINE=InnoDB AUTO_INCREMENT=7 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `orders`
--

LOCK TABLES `orders` WRITE;
/*!40000 ALTER TABLE `orders` DISABLE KEYS */;
INSERT INTO `orders` VALUES (1,7,370.00,'DELIVERED','2026-02-07 11:03:17','ch_XEwOJWJ9dD5FbRFXNbc302EK','YOCO_CHECKOUT','PAID','James Molepo','45 Candican Rd, Barbeque Downs, Midrand, 1684, 45 Candican Rd','Midrand ','Midrand ','1684','South Africa',NULL,NULL,0),(2,5,370.00,'CANCELLED','2026-02-07 18:29:04','ch_0Ll16OXjVGPfldptw73I7AmE','YOCO_CHECKOUT','PENDING','Ngwanatuka Molepo','132 Jan Smuts Avenue','Gauteng','Gauteng','1685','South Africa',NULL,NULL,1),(3,9,370.00,'DELIVERED','2026-02-10 07:20:03','ch_ngop7dMXreKCJZWSXGDS9rxB','YOCO_CHECKOUT','PAID','William Molepo ','Unit 901 Prelude Apartments, 54 Mozart lane, sagewood, midrand','Midrand','Midrand','1685','South Africa',NULL,NULL,0),(4,5,368.20,'CANCELLED','2026-02-11 16:33:25','ch_agJk0APrXvwcpbpi3ATrNAx2','YOCO_CHECKOUT','PENDING','Moses','442 Mzilikazi Rd, Umfayaneni, Tembisa, 1632','Ekurleni','Ekurleni','1632','South Africa','LOVE14',51.80,1),(5,11,669.20,'DELIVERED','2026-02-11 16:35:14','ch_DLzA0lVvVrdTpe3Ie7ujpyxa','YOCO_CHECKOUT','PAID','Motibane KP ','Unit 108','Vanderbijlpark ','Vanderbijlpark ','1911','South Africa','LOVE14',100.80,0),(6,13,575.00,'PENDING','2026-02-23 15:18:09','ch_PEPbp0KKza0FKGPsXVphMe0x','YOCO_CHECKOUT','PAID','Edwin','28 bronco drive','Gauteng','Gauteng','2066','South Africa',NULL,NULL,1);
/*!40000 ALTER TABLE `orders` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `products`
--

DROP TABLE IF EXISTS `products`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `products` (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `name` varchar(255) NOT NULL,
  `brand` varchar(255) DEFAULT NULL,
  `price` decimal(10,2) NOT NULL,
  `description` text,
  `image_url` varchar(255) DEFAULT NULL,
  `scent_notes` text,
  `stock_quantity` int DEFAULT NULL,
  `category_id` bigint DEFAULT NULL,
  `active` tinyint(1) DEFAULT '1',
  `seasonal` tinyint(1) DEFAULT '0',
  `season` varchar(20) DEFAULT NULL,
  `time_of_day` varchar(20) DEFAULT NULL,
  `longevity` varchar(50) DEFAULT NULL,
  `sillage` varchar(50) DEFAULT NULL,
  `main_accords` text,
  `best_occasions` text,
  `why_you_love_it` text,
  `tags` text,
  `fragrance_type` varchar(50) DEFAULT NULL,
  PRIMARY KEY (`id`),
  UNIQUE KEY `unique_product_name_brand` (`name`,`brand`),
  KEY `category_id` (`category_id`),
  CONSTRAINT `products_ibfk_1` FOREIGN KEY (`category_id`) REFERENCES `categories` (`id`)
) ENGINE=InnoDB AUTO_INCREMENT=125 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `products`
--

LOCK TABLES `products` WRITE;
/*!40000 ALTER TABLE `products` DISABLE KEYS */;
INSERT INTO `products` VALUES (97,'BADE\'E AL OUD HONOR & GLORY LATTAFA PERFUMES 100ML','Lattafa',750.00,'BADEE AL OUD HONOR & GLORY is crafted as a statement fragrance—bold, charismatic, and luxurious without the designer price tag. It’s designed for those who want to command attention and leave a lasting impression. Inspired by niche scents like Nishane Ani, it blends exotic spices with creamy sweetness, creating a complex and unforgettable olfactory journey.','https://fragrancelane.online/uploads/9f90b099-a71f-4961-a780-a92cfaceb8cd.jpg','{\"top\":[\"Pineapple\",\"Creme\",\"Brulee\"],\"heart\":[\"Cinnamon\",\"Turmeric\",\"Black Pepper\",\"Benzoin\"],\"base\":[\"Vanilla\",\"Sandalwood\",\"Cashmeran\",\"Moss\"]}',100,6,1,1,'WINTER',NULL,NULL,NULL,NULL,NULL,NULL,NULL,NULL),(98,'Enchantment Eternal Blue 100ML','Pandora Scents',375.00,'Inspiration & Character\nEnchantment Eternal Blue is a fragrance inspired by Dolce & Gabbana Light Blue Intense, one of the most iconic fresh perfumes. It captures the same breezy Mediterranean vibe but at a more accessible price point. Think of it as a crisp, invigorating scent that balances citrus brightness with sensual depth.','https://fragrancelane.online/uploads/d5851d1f-3111-400f-9c60-9b1ca45070df.jpg','{\"top\":[\"Lemon\",\"Granny Smith Apple\"],\"heart\":[\"Jasmine\",\"Marigold\"],\"base\":[\"Musk\",\"Amberwood\"]}',100,5,1,1,'SPRING','DAYTIME',NULL,NULL,'Citrus, Fruity, Floral, Aquatic, Fresh, Woody','Summer days, Beach Outings, Office wear, Afternoon strolls, Casual gatherings','* A budget-friendly alternative to Light Blue Intense.\n\n* Fresh and uplifting, ideal for everyday use.\n\n* Versatile—works for both men and women who enjoy citrusy-aquatic scents.\n\n* A compliment-getter thanks to its clean, vibrant aura.','Fresh, Citrus, Aquatic, Fruity, Floral, Clean, Everyday Wear',NULL),(99,'Badee Al Oud for Glory 100ML','Lattafa',750.00,'Badee Al Oud for Glory is a luxurious oriental woody fragrance often compared to Initio Oud for Greatness. It’s bold, warm, and deeply aromatic, built around rich oud and spices. Designed as a unisex scent, it’s powerful, long-lasting, and perfect for those who want a commanding fragrance presence. ','https://fragrancelane.online/uploads/3e08d0bd-795c-4043-be53-6bd99d380dc1.jpg','{\"top\":[\"Saffron\",\"Nutmeg\",\"Lavender\"],\"heart\":[\"Agarwood (Oud)\",\"Patchouli\"],\"base\":[\"Agarwood (Oud)\",\"Patchouli\",\"Musk\"]}',100,6,1,1,'WINTER','EVENING','12+ hours','Strong','Oud, Warm Spice, Fresh Spicy, Patchoul, Metallic, Musky, Woody, Lavender','Winter holidays, Date nights, Anniversaries, Formal events, Theater/Opera, Clubbing, Dinner parties, Cocktail parties','* A budget-friendly alternative to niche oud perfumes.\n\n* Intense projection and longevity make it unforgettable.\n\n* Works beautifully in colder seasons.\n\n* A compliment magnet for lovers of rich oud and spice.','Spicy',NULL),(100,'Barakkat Rouge 540','Fragrance World',319.00,'Barakkat Rouge 540 is a luxurious oriental floral fragrance inspired by Maison Francis Kurkdjian Baccarat Rouge 540. It’s known for its airy sweetness, radiant amber, and crystalline sophistication. The scent is both delicate and powerful, leaving a luminous trail that feels elegant and modern.','https://fragrancelane.online/uploads/5557e513-1b11-4b66-a669-64ada5ace94c.jpg','{\"top\":[\"Saffron\",\"Jasmine\"],\"heart\":[\"Amberwood\",\"Ambergris\"],\"base\":[\"Fir Resin\",\"Cedar\"]}',100,6,1,1,NULL,'EVENING',NULL,NULL,'🌼 Floral, 🍬 Woody, 🌞 Amber, 🌿 Fresh Spicy, 🌳 Resinous','🌙 Evening wear 🎩 Formal events 💕 Romantic occasions 🎉 Celebrations 🏙 Upscale gatherings','* A prestige-inspired fragrance at a more accessible price.\n\n* Elegant and versatile, suitable for both men and women.\n\n* Long-lasting performance ensures it stays with you all day or night.\n\n* A compliment magnet thanks to its unique blend of saffron, amber, and cedar.',NULL,NULL),(101,'Proud of You Absolute','Fragrance World',375.00,'Proud of You Absolute is a bold, warm, spicy‑amber fragrance by Fragrance World, inspired by Emporio Armani Stronger with You Absolutely. It blends boozy rum, rich vanilla, and smoky cedarwood into a confident, long‑lasting scent designed for men but appealing to anyone who loves deep, resinous perfumes','https://fragrancelane.online/uploads/7143cf18-c5b0-4ec7-af79-643476ea69ee.jpg','{\"top\":[\"Bergamot\",\"Rum\",\"Elemi\",\"Pear\",\"Pink Pepper\"],\"heart\":[\"Tuberose\",\"Orange Blossom\",\"Saffron\",\"Iris\"],\"base\":[\"Madagascan Vanilla Absolute\",\"Benzoin\",\"Amber\",\"Sandalwood\",\"Musk\",\"Cedar\"]}',100,5,1,1,'WINTER','EVENING','8-12 hours','Strong','Oud, Warm Spice, Fresh Spicy, Patchoul, Metallic, Musky, Woody, Lavender','🌶️ Warm Spicy , 🍬 Sweet Gourmand,  🌲 Woody,  🌞 Amber,  🌿 Resinous,  🦌 Musky','* Affordable alternative to Armani Stronger With You Absolutely\n\n* Rich, boozy opening with rum and spices\n\n* Smooth transition into creamy vanilla and amber warmth\n\n* Strong projection and longevity — a compliment magnet\n\n* Perfect for colder weather and confident personalities','Spicy',NULL),(102,'Proud of You Tobacco','Fragrance World',375.00,'Proud of You Tobacco by Fragrance World is a bold, masculine Eau de Parfum (100ml) inspired by Emporio Armani Stronger With You Tobacco. It combines spicy warmth with rich tobacco and sweet vanilla, creating a long‑lasting, confident scent perfect for evening wear.','https://fragrancelane.online/uploads/d50b295e-c182-4857-b5ba-e3956f42e23b.jpg','{\"top\":[\"Cinnamon\",\"Ginger\",\"Cardamom\",\"Elemi\",\"Black Pepper\",\"Pink Pepper\",\"Sage\"],\"heart\":[\"Tobacco Leaf\",\"Chili Pepper\",\"Cinnamon Leaves\",\"Chestnut\",\"Vanilla\",\"Dried Fruits\"],\"base\":[\"Tonka Bean\",\"Amber\",\"Benzoin\",\"Bourbon Vanilla\",\"Guaiac Wood\",\"Woody Accords\"]}',100,5,1,1,'WINTER','EVENING','8-12 hours','Strong','🌶️ Warm Spicy,  🍂 Tobacco,  🍬 Sweet Gourmand,  🌲 Woody,  🌞 Amber,  🌰 Nutty','🌙 Evening wear,  🎩 Formal events,  💕 Romantic dates,  🍸 Cocktail parties,  ❄️ Autumn/Winter seasons','* Affordable alternative to Armani’s Stronger With You Tobacco.\n\n* Rich, spicy opening with cinnamon and ginger.\n\n* Smooth transition into smoky tobacco and sweet vanilla.\n\n* Strong projection and longevity — a compliment magnet.\n\n* Perfect for colder weather and confident personalities.','Warm Spicy, Tobacco, Amber, Woody, Long‑lasting, Inspired by Armani','Parfum'),(103,'Barakkat Aqua Stellar','Fragrance World',319.00,'Barakkat Aqua Stellar is inspired by Maison Francis Kurkdjian Aqua Celestia. It’s a fresh, musky-citrus fragrance that captures the serenity of sky and sea. Designed as a unisex scent, it blends fruity brightness with floral softness, creating a refreshing yet elegant aura.','https://fragrancelane.online/uploads/e563c1ef-af34-4ae9-ba9e-8ad8992383f6.jpg','{\"top\":[\"Bergamot\",\"Blackcurrant\"],\"heart\":[\"Mimosa\",\"Jasmine\"],\"base\":[\"Musk\"]}',100,6,1,1,'SPRING','ALL_DAY','12+ hours','Enormous','🍋 Citrus,  🍊 Fruity,  🌸 Floral (white & yellow),  🦌 Musky,  💨 Powdery,  🌶️ Fresh Spicy','🌸 Spring & Summer,  🧖 Spa days,  🥐 Brunch,  ✈️ Travel,  🛍️ Shopping,  🍼 Baby showers,  🏖️ Beach vacations','* Affordable alternative to MFK Aqua Celestia.\n\n* Bright citrus opening balanced with soft florals.\n\n* Long-lasting and room-filling projection.\n\n* Perfect for warm weather and casual elegance.\n\n* Works beautifully as a daily signature scent.','Fresh, Citrus, Fruity, Floral, Musky, Long-lasting, Inspired by MFK','Parfum'),(104,'Aqua Pura 70ML','Fragrance World',525.00,'Aqua Pura by Fragrance World is a unisex Eau de Parfum inspired by Megamare by Orto Parisi. It’s a bold aquatic fragrance that captures the raw power of the ocean with salty, citrus, and woody notes.','https://fragrancelane.online/uploads/56a3edbd-1393-4572-ab2a-570aaf391248.jpg','{\"top\":[\"Bergamot\",\"Lemon\"],\"heart\":[\"Seaweed\",\"Calone\",\"Hedione\"],\"base\":[\"Ambroxan\",\"Musk\",\"Cedar\"]}',100,6,1,1,'SUMMER','DAYTIME','12+ hours','Enormous','🍋 Citrus,  🌊 Marine / Aquatic,  🦌 Musky , 🌿 Fresh,  🌿 Aromatic,  💨 Ozonic,  🟡 Amber,  🌲 Woody','🌸 Spring & Summer wear,  🏖️ Beach vacations,  ✈️ Travel adventures,  🧖 Spa days,  🥂 Casual gatherings,  🌇 Daytime wear for freshness','* Affordable alternative to niche aquatic perfumes like Megamare.\n\n* Unique salty‑sweet blend with seaweed and iodine notes.\n\n* Long‑lasting and powerful projection.\n\n* Perfect for adventurous personalities who love oceanic freshness.\n\n* Works as a signature scent for warm climates.',' Aquatic, Marine, Citrus, Fresh, Musky, Amber, Long-lasting, Inspired by Megamare','Eau de Parfum'),(105,'Launo Blue 100ML','Fragrance World',389.00,'Launo Blue is Fragrance World’s inspired version of Dolce & Gabbana Light Blue Eau Intense Pour Homme. It’s a fresh, citrus‑aquatic fragrance designed for men, perfect for summer and daytime wear. It captures the Mediterranean vibe with crisp citrus, marine notes, and a musky‑amber base.','https://fragrancelane.online/uploads/2d2109c3-b37a-405c-9717-b137aef42290.jpg','{\"top\":[\"Mandarin Orange\",\"Grapefruit\"],\"heart\":[\"Sea Water\",\"Juniper\"],\"base\":[\"Musk\",\"Amberwood\"]}',100,5,1,1,'SUMMER','DAYTIME','8-12 hours','Enormous','🍋 Citrus,  🌊 Marine / Aquatic,  🌿 Aromatic,  🦌 Musky,  🌲 Woody,  🌶️ Fresh Spicy,  💨 Powdery,  🟡 Amber','🏖️ Beach vacations,  ☀️ Summer leisure,  🍖 Barbecues,  ☕ Everyday casual wear,  ⚽ Sports activities,  🥐 Brunch,  ✈️ Travel,  🧖 Spa days','* Affordable alternative to Dolce & Gabbana Light Blue Intense.\n\n* Bright citrus opening with refreshing marine heart.\n\n* Strong longevity and projection for a fresh fragrance.\n\n* Perfect for warm weather and active lifestyles.\n\n* A versatile daily scent that doubles as a holiday fragrance.','Fresh, Citrus, Aquatic, Aromatic, Musky, Amber, Long-lasting, Inspired by D&G ','Eau de Parfum'),(106,'Brown Orchid Rose','Fragrance World',319.00,'Brown Orchid Rose is a luxurious floral‑oriental fragrance inspired by Tom Ford Rose Prick. It blends rich rose notes with spicy and woody undertones, creating a bold yet elegant scent. Designed as a unisex perfume, it’s sensual, long‑lasting, and perfect for evening sophistication.','https://fragrancelane.online/uploads/47a7de44-9fbc-4c70-86a9-10b5c2eebd66.jpg','{\"top\":[\"Rose\",\"Sichuan Pepper\",\"Turmeric\"],\"heart\":[\"Bulgarian Rose\",\"Turkish Rose\",\"May Rose\"],\"base\":[\"Patchouli\",\"Tonka Bean\"]}',100,4,1,1,'WINTER','EVENING','8-12 hours','Strong','🌹 Rose / Floral,  🌶️ Spicy,  🌲 Woody,  🍬 Sweet,  🌞 Amber,  🦌 Musky','🌙 Evening wear,  🎩 Formal events,  💕 Romantic dates,  🎉 Celebrations,  ❄️ Autumn/Winter seasons','* Affordable alternative to Tom Ford’s Rose Prick.\n\n* Rich rose bouquet balanced with spicy warmth.\n\n* Strong projection and longevity.\n\n* Perfect for elegant personalities who love floral‑oriental blends.\n\n* Works beautifully as a signature scent for special occasions.','Rose, Floral, Spicy, Woody, Amber, Long-lasting, Inspired by Tom Ford','Eau de Parfum'),(107,'Hayaati Rose','Fragrance World',369.00,'Hayaati Rose is a luxurious floral‑oriental fragrance that highlights the richness of rose blended with warm spices and woods. It’s crafted as a unisex scent, balancing elegance with depth, making it suitable for both men and women who appreciate bold floral compositions.','https://fragrancelane.online/uploads/c7b92290-3e82-4a2c-9860-fa11b45fb25d.jpg','{\"top\":[\"Rose\",\"Pink Pepper\",\"Bergamot\"],\"heart\":[\"Turkish Rose\",\"Jasmine\",\"Geranium\"],\"base\":[\"Musk\",\"Amber\",\"Patchouli\",\"Vanilla\"]}',100,4,1,1,'WINTER','EVENING','8-12 hours','Strong','🌹 Rose / Floral,  🌶️ Spicy,  🌲 Woody,  🌞 Amber,  🍬 Sweet,  🦌 Musky','🌙 Evening wear,  🎩 Formal events,  💕 Romantic dates,  🎉 Celebrations,  ❄️ Autumn/Winter seasons','* A luxury rose fragrance at an accessible price.\n\n* Rich rose bouquet balanced with spicy warmth and amber sweetness.\n\n* Strong projection and longevity.\n\n* Perfect for elegant personalities who love floral‑oriental blends.\n\n* Works beautifully as a signature scent for special occasions.',' Rose, Floral, Spicy, Woody, Amber, Musky, Long-lasting, Lattafa','Eau de Parfum'),(108,'Champ de Rose Jacques Yves','Fragrance World',369.00,'Champ de Rose Jacques Yves Eau de Parfum (100ml) by Fragrance World is a floral‑woody fragrance inspired by Louis Vuitton Rose des Vents. It combines fresh citrus and fruity notes with a rich rose heart and a warm woody‑amber base, designed as a versatile unisex scent.','https://fragrancelane.online/uploads/02567558-51b0-4aa7-957d-2514b6ae46ed.jpg','{\"top\":[\"Rose\",\"Pink Pepper\",\"Bergamot\"],\"heart\":[\"Turkish Rose\",\"Jasmine\",\"Geranium\"],\"base\":[\"Musk\",\"Amber\",\"Patchouli\",\"Vanilla\"]}',100,4,1,1,'SUMMER','DAYTIME','8-12 hours','Strong','🌹 Rose / Floral,  🍋 Citrus & Fruity,  🌲 Woody,  🥥 Coconut,  🌞 Amber,  🦌 Musky,  💨 Fresh Green','🌙 Evening wear,  🎩 Formal events,  💕 Romantic dates,  🎉 Celebrations,  ❄️ Autumn/Winter seasons','* A luxury rose fragrance at an accessible price.\n\n* Rich rose bouquet balanced with spicy warmth and amber sweetness.\n\n* Strong projection and longevity.\n\n* Perfect for elegant personalities who love floral‑oriental blends.\n\n* Works beautifully as a signature scent for special occasions.',' Rose, Floral, Spicy, Woody, Amber, Musky, Long-lasting','Eau de Parfum'),(109,'Criki absolute','Fragrance World',349.00,'Criki Absolute is Fragrance World’s inspired version of Armani Stronger With You Absolutely. It’s a warm, gourmand, woody fragrance with a boozy rum opening, creamy vanilla heart, and smoky cedarwood base. Designed for men but appealing to anyone who enjoys rich, sweet‑spicy scents, it’s bold, long‑lasting, and perfect for colder seasons.','https://fragrancelane.online/uploads/744f5b81-8fb9-490c-94c1-242c78fa0361.jpg','{\"top\":[\"Rum\",\"Bergamot\",\"Elemi\"],\"heart\":[\"Lavender\",\"Chestnut\",\"Vanilla\"],\"base\":[\"Cedarwood\",\"Patchouli\",\"Amber\",\"Musk\"]}',100,6,0,1,'SUMMER','DAYTIME','8-12 hours','Strong','🌶️ Warm Spicy,  🍬 Sweet Gourmand,  🌲 Woody,  🌞 Amber,  🦌 Musky,  🌰 Nutty','🌙 Evening wear,  🎩 Formal events,  💕 Romantic dates,  🍸 Cocktail parties,  ❄️ Autumn/Winter seasons','* Affordable alternative to Armani Stronger With You Absolutely.\n\n* Rich rum and chestnut opening balanced with creamy vanilla.\n\n* Strong projection and longevity — a compliment magnet.\n\n* Perfect for colder weather and confident personalities.\n\n* Works beautifully as a signature scent for evening sophistication.','Warm Spicy, Gourmand, Woody, Amber, Musky, Long-lasting, Inspired by Armani','Eau de Parfum'),(110,'Club de Nuit','Armaf',900.00,'The Club de Nuit series is known for offering luxury‑inspired scents at accessible prices. The most famous is Club de Nuit Intense Man, often compared to Creed Aventus. It’s a woody, citrus‑smoky fragrance with strong projection and longevity, designed for men but appreciated by many fragrance lovers worldwide.','https://fragrancelane.online/uploads/499cdf25-40d1-4a7d-b842-efffaf4de37c.png','{\"top\":[\"Lemon\",\"Blackcurrant\",\"Apple\",\"Bergamot\",\"Pineapple\"],\"heart\":[\"Rose\",\"Jasmine\",\"Birch\"],\"base\":[\"Musk\",\"Ambergris\",\"Patchouli\",\"Vanilla\"]}',100,5,1,1,'ALL_SEASONS','ALL_DAY','8-12 hours','Strong','🍋 Citrus,  🌲 Woody,  🌞 Smoky,  🌹 Floral,  🦌 Musky,  🍬 Sweet','🌙 Evening wear,  🎩 Formal events,  💕 Romantic dates,  🎉 Celebrations','* Affordable alternative to Creed Aventus.\n\n* Bold citrus opening with smoky birch and musky base.\n\n* Strong projection and longevity — a compliment magnet.\n\n* Perfect for confident personalities who want a statement fragrance.\n\n* Works beautifully as a signature scent for men.','Citrus, Woody, Smoky, Musky, Long-lasting, Inspired by Creed Aventus, Armaf','Eau de Parfum'),(111,'Oud Wonder','Fragrance World',300.00,'Oud Wonder is Fragrance World’s inspired version of Tom Ford Oud Wood. It’s a luxurious woody‑oriental fragrance that highlights the exotic richness of oud, blended with spices and smooth woods. Designed as a unisex scent, it’s elegant, refined, and perfect for evening sophistication.','https://fragrancelane.online/uploads/9e5928b0-3677-45c9-8d8a-e782fee00680.jpg','{\"top\":[\"Oud\",\"Rosewood\",\"Cardamom\"],\"heart\":[\"Sandalwood\",\"Vetiver\",\"Tonka Bean\"],\"base\":[\"Amber\",\"Vanilla\"]}',100,5,1,1,'WINTER','EVENING','8-12 hours','Moderate','🌲 Woody,  🌶️ Spicy,  🌞 Amber,  🟡 Vanilla Sweetness,  🦌 Musky,  🌿 Aromatic','🌙 Evening wear,  🎩 Formal events,  💕 Romantic dates,  ❄️ Autumn/Winter seasons,  🥂 Celebrations','* Affordable alternative to Tom Ford Oud Wood.\n\n* Exotic oud balanced with creamy sandalwood and amber warmth.\n\n* Strong projection and longevity without being overpowering.\n\n* Perfect for elegant personalities who love refined oriental‑woody blends.\n\n* Works beautifully as a signature scent for special occasions.','Oud, Woody, Spicy, Amber, Vanilla, Long-lasting, Inspired by Tom Ford',NULL),(112,'Live Test Product (Archived)','Tester Brand',10.00,'A cheap product for testing live payments.','https://placehold.co/600x400/png?text=Test+Product','{\"top\": [\"Test Note\"], \"heart\": [\"Test Note\"], \"base\": [\"Test Note\"]}',100,7,0,0,'ALL_SEASONS','ALL_DAY','Moderate','Moderate','Fresh, Clean','Testing','Perfect for verifying payment gateways.','test, live, cheap','Eau de Test'),(114,'Victorious Elixir 100ML','Invicto',375.00,'Invicto Victorious is a bold, energetic fragrance that captures the spirit of triumph. Opening with fresh grapefruit and marine notes, it evolves into a heart of aromatic bay leaf and jasmine, before settling into a powerful woody base. Designed for men who embrace victory in every moment.','http://fragrancelane.online/uploads/717bdae0-9606-4d4c-a517-d5a01c00108e.jpg','{\"top\":[\"Grapefruit\",\"Marine Accord\"],\"heart\":[\"Bay Leaf\",\"Jasmine\"],\"base\":[\"Notes: Guaiac Wood\",\"Oakmoss\",\"Patchouli\",\"Ambergris\"]}',100,5,1,1,'SUMMER','DAYTIME','8-12 hours','Strong','🍋 Citrus Fresh,  🌶️ Spicy,  🍬 Sweet Gourmand,  🌲 Woody, 🌞 Amber,  🦌 Musky','☀️ Daytime wear,  🏋️ Sports & casual outings,  🎉 Parties & celebrations,  💕 Romantic dates,  🌸 Spring & Summer seasons','* Affordable alternative to Paco Rabanne Invictus Victory.\n\n* Bright citrus opening balanced with warm vanilla sweetness.\n\n* Strong projection and longevity — a compliment magnet.\n\n* Perfect for youthful, energetic personalities.\n\n* Works beautifully as a signature scent for casual and sporty lifestyles.',' Citrus, Sweet, Spicy, Woody, Amber, Long-lasting, Inspired by Paco Rabanne','Eau de Parfum'),(115,'Invicto Legend 100ML','Invicto',375.00,'Invicto Legend is a powerful, fresh‑spicy fragrance that combines sea notes, grapefruit, and bay leaf with a warm amber and guaiac wood base. It’s designed for men who want a bold, energetic scent with strong projection and longevity.','http://fragrancelane.online/uploads/5eb78fcb-4720-449f-b361-6fc86a315e77.jpg','{\"top\":[\"Sea Notes\",\"Grapefruit\"],\"heart\":[\"Bay Leaf\",\"Spices\"],\"base\":[\"Amber\",\"Guaiac Wood\",\"Red Amber\"]}',100,5,1,1,'SUMMER','DAYTIME','8-12 hours','Enormous','🌊 Marine / Aquatic,  🍋 Citrus Fresh,  🌶️ Spicy,  🌲 Woody,  🌞 Amber,  🦌 Musky','☀️ Daytime wear,  🏋️ Sports & casual outings,  🎉 Parties & celebrations,  💕 Romantic dates,  🌸 Spring & Summer seasons','* A bold, energetic fragrance with a marine‑spicy twist.\n\n* Affordable inspired versions available from Fragrance World (Invicto Legend).\n\n* Strong projection and longevity — a compliment magnet.\n\n* Perfect for youthful, confident personalities.\n\n* Works beautifully as a signature scent for casual and sporty lifestyles.',' Marine, Citrus, Spicy, Woody, Amber, Long-lasting, Inspired by Paco Rabanne ',NULL),(116,'Invicto Intense 100ML','Invicto',375.00,'Invicto Intense is Fragrance World’s inspired version of Paco Rabanne Invictus Intense. It’s a deep, spicy‑amber fragrance that builds on the freshness of the original Invictus line but adds darker, warmer notes for a more mature and powerful vibe. Designed for men, it’s bold, long‑lasting, and perfect for evening sophistication.','http://fragrancelane.online/uploads/d9c89e70-3612-49df-87b9-e198058ece2b.jpg','{\"top\":[\"Orange Blossom\",\"Black Pepper\"],\"heart\":[\"Whiskey Accord\",\"Laurel\",\"Spices\"],\"base\":[\"Amber\",\"Tonka Bean\",\"Salt\",\"Leather\"]}',100,5,1,1,'WINTER','EVENING','8-12 hours','Strong','🌶️ Spicy,  🌞 Amber,  🍬 Sweet Gourmand,  🥃 Boozy (Whiskey),  🌲 Woody,  🦌 Musky','🌙 Evening wear,  🎩 Formal events,  💕 Romantic dates,  🍸 Cocktail parties,  ❄️ Autumn/Winter seasons','* Affordable alternative to Paco Rabanne Invictus Intense.\n\n* Rich whiskey and spice opening balanced with amber sweetness.\n\n* Strong projection and longevity — a compliment magnet.\n\n* Perfect for confident personalities who want a darker, more mature Invictus vibe.\n\n* Works beautifully as a signature scent for evening sophistication.','Spicy, Amber, Boozy, Woody, Sweet, Long-lasting, Inspired by Paco ','Eau de Parfum'),(117,'Intimation','Fragrance World',450.00,'Inspired by: Louis Vuitton Imagination Character: A vibrant, soapy, and ultra-fresh citrus fragrance. It is famous for its \"expensive hotel spa\" or \"clean laundry\" vibe.','http://fragrancelane.online/uploads/456ba590-a010-4dbf-bceb-a5904890b214.jpg','{\"top\":[\"Citron\",\"Calabrian Bergamot\",\"Sicilian Orange (Very bright citrus)\"],\"heart\":[\"Nigerian Ginger\",\"Tunisian Neroli\",\"Ceylon Cinnamon (Fresh & Spicy)\"],\"base\":[\"Chinese Black Tea\",\"Ambroxan\",\"Guaiac Wood\",\"Olibanum (Smooth & Airy)\"]}',100,6,1,1,'SUMMER','EVENING','8-12 hours','Moderate','🌸 Floral (Iris),  💨 Powdery,  🌲 Woody,  🌞 Amber,  🦌 Musky,  🍐 Fruity nuance','🌙 Evening wear,  🎩 Formal events,  💕 Romantic dates,  🍸 Cocktail parties,  ❄️ Autumn/Winter seasons','* Affordable alternative to Dior Homme Intense.\n\n* Elegant iris heart balanced with warm amber and vetiver.\n\n* Strong projection and longevity with refined character.\n\n* Perfect for confident, sophisticated personalities.\n\n* Works beautifully as a signature scent for evening sophistication.','Floral, Powdery, Woody, Amber, Musky, Long-lasting, Inspired by Dior Homme Intense','Eau de Parfum'),(118,'Odyssey Mandarin Sky','Armaf',675.00,'A vibrant, citrus-amber knockout that brings incredible energy. It opens with a bright, juicy blast of citrus and settles into a warm, creamy caramel sweetness that is completely addictive.','http://fragrancelane.online/uploads/d8a3f2e5-d420-4166-b692-74a96f88200c.png','{\"top\":[\"Mandarin Orange\",\"Orange\",\"Saffron\",\"and Sage 🍊\"],\"heart\":[\"Caramel\",\"Tonka Bean\",\"and Tagetes (Marigold) 🍮\"],\"base\":[\"Ambroxan\",\"Cedar\",\"and Vetiver 🪵\"]}',100,5,1,1,'FALL',NULL,NULL,NULL,'Citrus, Sweet, Caramel, Amber, and Aromatic','Date Nights, Clubbing/Night Out','* It’s the perfect balance of fresh and sweet. It smells incredibly expensive, performs like a beast, and is a massive compliment-getter. It’s smooth, playful, and bold all at once! 😍🙌','Sweet, Spicy','Eau de Parfum'),(119,'Hayaati Gold Elixir','Lattafa',375.00,'This distinctive fragrance is an enchanting fusion of fresh citrus and warm, sophisticated layers. It is widely recognized as a refined blend that marries the boldness of Paco Rabanne 1 Million with the deep elegance of Armani Code.','http://fragrancelane.online/uploads/e21aa1f3-6bbd-410f-bd13-d713e1733f46.jpg','{\"top\":[\"Bergamot\",\"Grapefruit\",\"Cassis\"],\"heart\":[\"Leather\",\"Peach\",\"Saffron\"],\"base\":[\"Vanilla\",\"Amber\",\"Musk\",\"and Vetiver\"]}',100,6,1,1,'FALL',NULL,'6-8 hours','Moderate','Leathery, Fruity, Warm Spicy, Animalic.','Ideal for special occasions, cool-weather outings in fall and winter, and formal events where you want to leave an impression.','You will love Hayaati Gold Elixir because it offers a \"liquid gold\" luxury experience at an unbeatable price. It captures the nostalgic feel of a high-end department store perfume counter—sophisticated, smooth, and alluring. The unique contrast between juicy peach and smoky leather creates a magnetic evolution that is both cozy and bold. 😍✨',NULL,'Eau de Parfum'),(120,'Habik For Men','Lattafa',630.00,'Habik for Men is a bold, charismatic scent that masterfully blends Eastern richness with a modern masculine polish. It starts with an energizing spicy-citrus burst and settles into a smooth, creamy, and sophisticated woody signature.','http://fragrancelane.online/uploads/d6dc0e35-9920-4e42-894b-d80a075dea3a.jpg','{\"top\":[\"Cardamom\",\"Pepper\",\"Bergamot\",\"and Artemisia\"],\"heart\":[\"Lavender\",\"Cinnamon\",\"and Sage\"],\"base\":[\"Tonka Bean\",\"Sandalwood\",\"Musk\",\"Patchouli\",\"and Amberwood\"]}',100,5,1,0,'FALL','ALL_DAY','8-12 hours','Moderate','Warm Spicy, Aromatic, Woody, and Oriental.','Business meetings, formal parties, date nights, or any event where you want to lead with quiet confidence.','You will love Habik because it offers the high-end, complex feel of a luxury designer fragrance for a fraction of the price. It balances soothing lavender with the inviting heat of cinnamon and tonka, making it irresistible and highly versatile for the modern man. It’s a true compliment-getter that feels both powerful and refined. 😍🔥',NULL,'Eau de Parfum'),(121,'Habik For Women','Lattafa',630.00,'Habik for Women is a radiant and luxurious scent that opens with a refreshing citrus sparkle before revealing a rich, velvety heart of rose and exotic litchi. It dries down into a warm, sensual base that feels timeless and incredibly high-end','http://fragrancelane.online/uploads/0d7a5dcb-f3dc-4ad0-934d-31836ecd6f10.png','{\"top\":[\"Bergamot\",\"Grapefruit\",\"and Orange\"],\"heart\":[\"Rose\",\"Jasmine\",\"Litchi\",\"and Geranium\"],\"base\":[\"Vanilla\",\"Musk\",\"Vetiver\",\"and Patchouli\"]}',100,4,1,0,'FALL','EVENING','6-8 hours','Moderate','Citrus, Floral, Rose, and Sweet.','Perfect for the office, brunch dates, weddings, or formal evening events.','You will love Habik for Women because it perfectly captures the essence of \"quiet luxury\". It is incredibly smooth and well-blended, offering a scent profile similar to iconic designer favorites like Chanel Coco Mademoiselle but with a unique, creamy twist. It’s the ultimate \"clean and expensive\" smell that makes you feel put-together and confident all day long! 🎀✨',NULL,'Eau de Parfum'),(122,'Intense Wayfarer','Pendora Scents',490.00,'Unleash the modern tempter. Intense Wayfarer is a bold, magnetic fragrance designed for the man who isn\'t afraid to stand out. It opens with a spicy kick of Cardamom that immediately intrigues the senses, leading into a heart of rich, creamy Toffee that adds an addictive sweetness. The dry-down is a powerful blend of Amberwood and Tonka Bean, creating a warm, sophisticated finish that lingers long after you’ve left the room. It is the ultimate \"signature scent\" for the night.','http://fragrancelane.online/uploads/e1286647-df62-4bb4-b295-e8964561af22.png','{\"top\":[\"Cardamom\",\"Pink Pepper\",\"Ginger\"],\"heart\":[\"Toffee (Caramel)\",\"Lavender\",\"Juniper Berries\"],\"base\":[\"Amberwood\",\"Tonka Bean\",\"Vetiver\"]}',100,5,1,1,'FALL','ALL_DAY','6-8 hours','Strong','Warm Spicy, Sweet, Amber, Aromatic, Woody','Date nights, clubbing, evening events, or any time you want to command attention','* The Ultimate Complement Magnet: This scent profile is legendary for being one of the most liked fragrances by women.\n\n* Luxury Performance at a Fraction of the Price: It captures the exact \"niche-style\" DNA of expensive designers like Azzaro, giving your customers that high-end feeling without the high-end price tag.\n\n* Versatile Boldness: While it’s perfect for nights out, its refined sweetness makes it elegant enough for formal winter events.','Sweet, Spicy, Luxury, Long-lasting, Date Night, Winter Scent, Bold, Masculine','Eau de Parfum'),(123,'Wayfarer Infusion','Pendora Scents',630.00,'Sophistication in a bottle. Wayfarer Infusion is the refined evolution of the Wayfarer series. It strikes a masterclass balance between fiery freshness and woody warmth. Opening with a crisp, spicy burst of Ginger, it quickly settles into a heart of sophisticated woods. The true star is the dry-down: a rich, high-quality Bourbon Vanilla that provides a creamy, masculine sweetness without being \"cloying.\" It is a scent for the man who wants to exude confidence and effortless class.','http://fragrancelane.online/uploads/5071eb95-b458-49a8-a461-56768591624b.avif','{\"top\":[\"Fresh Ginger\",\"Aldehydes.\"],\"heart\":[\"Intense Wood Accords\",\"Clary Sage.\"],\"base\":[\"Bourbon Vanilla\",\"Vetiver\",\"Amberwood.\"]}',100,5,1,1,'FALL','NIGHT','8-12 hours','Strong','Warm Spicy, Woody, Amber, Vanilla, Balsamic.','Signature daily wear, office (in cooler weather), dinner dates, and formal gatherings.','* Perfectly Balanced: It isn\'t as loud as the \"Intense\" version, making it much more wearable for professional settings while still being incredibly attractive.\n\n* High-End Feel: The Bourbon Vanilla note gives it a \"niche\" quality that smells far more expensive than its price tag.\n\n* The \"All-Rounder\": If a customer wants one perfume that works for both a morning meeting and a late-night cocktail, this is the one.','Sophisticated, Warm, Vanilla, Woody, Long-lasting, Versatile, Masculine, Elegant','Eau de Parfum'),(124,'9pm','Afnan',532.00,'Own the night. 9 PM by Afnan is an electrifying fragrance designed for the man who thrives after dark. It opens with a vibrant, juicy blast of Apple and Cinnamon, creating an immediate sense of energy and playfulness. As it settles, a seductive heart of Lavender and Orange Blossom emerges, leading into a deep, creamy base of Vanilla and Amber. It is a loud, sweet, and incredibly masculine scent that radiates confidence and charisma.','http://fragrancelane.online/uploads/cc9d6f39-4714-4e9b-9f6e-d3f98d1dbab8.jpg','{\"top\":[\"Apple\",\"Cinnamon\",\"Wild Lavender\",\"Bergamot.\"],\"heart\":[\"Orange Blossom\",\"Lily-of-the-Valley.\"],\"base\":[\"Vanilla\",\"Tonka Bean\",\"Amber\",\"Patchouli.\"]}',100,5,1,1,'FALL','EVENING','8-12 hours','Strong','Vanilla, Fruity, Sweet, Fresh Spicy, Amber.','Clubbing, parties, late-night dates, and any high-energy evening events.','* Unbeatable Performance: In the world of affordable fragrances, 9 PM is famous for its \"beast mode\" longevity and projection.\n\n* The Ultimate Party Scent: It is specifically engineered to cut through the air in crowded, loud environments like clubs or lounges.\n\n* Incredible Value: It offers the same playful, seductive DNA as premium designer scents but at a price point that makes it accessible for daily luxury.','Sweet, Fruity, Vanilla, Beast Mode, Clubbing, Sexy, Long-lasting, Nightlife','Eau de Parfum');
/*!40000 ALTER TABLE `products` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `reviews`
--

DROP TABLE IF EXISTS `reviews`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `reviews` (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `user_id` bigint DEFAULT NULL,
  `product_id` bigint DEFAULT NULL,
  `rating` int DEFAULT NULL,
  `comment` text,
  `created_date` timestamp NULL DEFAULT NULL,
  PRIMARY KEY (`id`),
  KEY `user_id` (`user_id`),
  KEY `product_id` (`product_id`),
  CONSTRAINT `reviews_ibfk_1` FOREIGN KEY (`user_id`) REFERENCES `users` (`id`),
  CONSTRAINT `reviews_ibfk_2` FOREIGN KEY (`product_id`) REFERENCES `products` (`id`)
) ENGINE=InnoDB AUTO_INCREMENT=5 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `reviews`
--

LOCK TABLES `reviews` WRITE;
/*!40000 ALTER TABLE `reviews` DISABLE KEYS */;
INSERT INTO `reviews` VALUES (3,5,99,5,'I Loved this fragrance , I wore it a lot for special occasions ','2026-02-11 10:23:43'),(4,13,104,5,'I want this on my table now!!','2026-02-23 15:16:51');
/*!40000 ALTER TABLE `reviews` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `users`
--

DROP TABLE IF EXISTS `users`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `users` (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `username` varchar(255) NOT NULL,
  `email` varchar(255) NOT NULL,
  `password` varchar(255) DEFAULT NULL,
  `role` varchar(50) NOT NULL,
  `reset_password_token` varchar(255) DEFAULT NULL,
  `reset_password_token_expiry` datetime(6) DEFAULT NULL,
  `cognito_sub` varchar(255) DEFAULT NULL,
  PRIMARY KEY (`id`),
  UNIQUE KEY `username` (`username`),
  UNIQUE KEY `email` (`email`),
  UNIQUE KEY `cognito_sub` (`cognito_sub`)
) ENGINE=InnoDB AUTO_INCREMENT=14 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `users`
--

LOCK TABLES `users` WRITE;
/*!40000 ALTER TABLE `users` DISABLE KEYS */;
INSERT INTO `users` VALUES (1,'moses','mosesn.molepo@gmail.com','$2a$10$FmjlZV9xmsMR9DwPyunaiORTKIgi/hWBqaCiV8Ja5rCN54ZfpHpZ2','USER','faa84783-15cf-4676-930c-1728c15ecc0d','2026-01-24 10:17:35.614546',NULL),(2,'admin','admin@example.com','$2a$10$cF7ded5jBCTefD9gt9be1umcJdgW.7HUMOYmZyTUZ2McjuTEO5G02','USER',NULL,NULL,NULL),(3,'testuser','test@example.com','$2a$10$qXIZNUFaYplR/rf9a4ovq.ajJPu7mwZJo/pQsskxPtjLV4b3ZAbdK','USER','0ccd0029-470f-4d13-a339-ccf05e9835ba','2026-01-24 10:04:24.987528',NULL),(4,'testadmin','testadmin@example.com','$2a$10$zx/bL8eJKxarZBv8lAVXtun35AHoGkEZ0OtSjuZVTOyb1rudUkn1W','USER',NULL,NULL,NULL),(5,'Ngwanatuka','ngwanatuka@gmail.com',NULL,'ADMIN',NULL,NULL,'44f89408-80a1-70b8-20aa-09ed417cc66e'),(7,'Akim','akimjmolepo@gmail.com',NULL,'USER',NULL,NULL,'b47884e8-e0e1-7013-05b8-09871a350a78'),(8,'Tshepo','tshepomothopela303@gmail.com',NULL,'USER',NULL,NULL,'04e8f408-0011-7071-8fe1-ff9a326cd409'),(9,'Khomotšo','molepo85@gmail.com',NULL,'USER',NULL,NULL,'24b824d8-a0c1-708f-dfa6-ac8e5aba700a'),(10,'Botshelo','botshelodiphoko02@gmail.com',NULL,'USER',NULL,NULL,'34e80498-6031-7076-74cc-7cf04d4119f9'),(11,'motibanep@gmail.com','motibanep@gmail.com',NULL,'USER',NULL,NULL,'b41864f8-e051-7081-07fb-dfe94741b34b'),(12,'Hlogi97','Labram484@gmail.com',NULL,'USER',NULL,NULL,'449834a8-f041-70ef-9d3e-42e49d38b9f3'),(13,'edwinmkm','edwinmkm@gmail.com',NULL,'USER',NULL,NULL,'548854d8-f021-7061-3d90-c31d77efe837');
/*!40000 ALTER TABLE `users` ENABLE KEYS */;
UNLOCK TABLES;
/*!40103 SET TIME_ZONE=@OLD_TIME_ZONE */;

/*!40101 SET SQL_MODE=@OLD_SQL_MODE */;
/*!40014 SET FOREIGN_KEY_CHECKS=@OLD_FOREIGN_KEY_CHECKS */;
/*!40014 SET UNIQUE_CHECKS=@OLD_UNIQUE_CHECKS */;
/*!40101 SET CHARACTER_SET_CLIENT=@OLD_CHARACTER_SET_CLIENT */;
/*!40101 SET CHARACTER_SET_RESULTS=@OLD_CHARACTER_SET_RESULTS */;
/*!40101 SET COLLATION_CONNECTION=@OLD_COLLATION_CONNECTION */;
/*!40111 SET SQL_NOTES=@OLD_SQL_NOTES */;

-- Dump completed on 2026-03-09 15:03:38
