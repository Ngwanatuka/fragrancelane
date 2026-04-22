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
) ENGINE=InnoDB AUTO_INCREMENT=28 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `cart_items`
--

LOCK TABLES `cart_items` WRITE;
/*!40000 ALTER TABLE `cart_items` DISABLE KEYS */;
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
) ENGINE=InnoDB AUTO_INCREMENT=7 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `carts`
--

LOCK TABLES `carts` WRITE;
/*!40000 ALTER TABLE `carts` DISABLE KEYS */;
INSERT INTO `carts` VALUES (1,2),(2,3),(3,4),(6,6);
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
INSERT INTO `flyway_schema_history` VALUES (1,'1','Init','SQL','V1__Init.sql',1168860949,'perfume_user','2026-03-24 10:01:47',368,1),(2,'2','Add Seasonal Flags','SQL','V2__Add_Seasonal_Flags.sql',-1068124890,'perfume_user','2026-03-24 10:01:47',176,1),(3,'3','Add Season Column','SQL','V3__Add_Season_Column.sql',-1764495641,'perfume_user','2026-03-24 10:01:47',75,1),(4,'4','Add TimeOfDay Column','SQL','V4__Add_TimeOfDay_Column.sql',-829718678,'perfume_user','2026-03-24 10:01:47',69,1),(5,'5','Add Product Details','SQL','V5__Add_Product_Details.sql',1826054985,'perfume_user','2026-03-24 10:01:48',481,1),(6,'6','Add Fragrance Type','SQL','V6__Add_Fragrance_Type.sql',-1459841077,'perfume_user','2026-03-24 10:01:48',94,1),(7,'7','Add Payment Fields','SQL','V7__Add_Payment_Fields.sql',-1459448937,'perfume_user','2026-03-24 10:01:48',308,1),(8,'8','Add Reset Password Fields','SQL','V8__Add_Reset_Password_Fields.sql',944563008,'perfume_user','2026-03-24 10:01:48',226,1),(9,'9','Add Shipping Address','SQL','V9__Add_Shipping_Address.sql',621095075,'perfume_user','2026-03-24 10:01:49',580,1),(10,'10','Add Cognito Sub','SQL','V10__Add_Cognito_Sub.sql',-2025655166,'perfume_user','2026-03-24 10:01:49',238,1),(11,'16','Add Promo Columns','SQL','V16__Add_Promo_Columns.sql',-439474209,'perfume_user','2026-03-24 10:01:49',102,1),(12,'18','Add Receipt Email Sent','SQL','V18__Add_Receipt_Email_Sent.sql',-1786849566,'perfume_user','2026-03-24 10:01:50',107,1),(13,'19','Update Webp To Jpg','SQL','V19__Update_Webp_To_Jpg.sql',1801530562,'perfume_user','2026-03-24 10:01:50',5,1),(14,'20','Add date of birth to users','SQL','V20__Add_date_of_birth_to_users.sql',-2090360777,'perfume_user','2026-03-24 10:01:50',118,1),(15,'21','Restore Product Catalog','SQL','V21__Restore_Product_Catalog.sql',-966510907,'perfume_user','2026-03-24 10:28:47',132,1),(16,'22','Restore Additional Products','SQL','V22__Restore_Additional_Products.sql',-738423096,'perfume_user','2026-03-25 12:08:00',41,1),(17,'23','Fix Enum Column Types','SQL','V23__Fix_Order_Status_Enum.sql',-372577079,'perfume_user','2026-03-30 17:04:47',240,1);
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
) ENGINE=InnoDB AUTO_INCREMENT=7 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `order_items`
--

LOCK TABLES `order_items` WRITE;
/*!40000 ALTER TABLE `order_items` DISABLE KEYS */;
INSERT INTO `order_items` VALUES (1,1,125,1,675.00),(2,1,127,1,900.00),(3,1,129,1,450.00),(4,2,129,1,450.00),(5,2,135,1,350.00),(6,2,102,1,350.00);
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
  `status` enum('PENDING','SHIPPED','DELIVERED','COMPLETED','CANCELLED') NOT NULL,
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
) ENGINE=InnoDB AUTO_INCREMENT=3 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `orders`
--

LOCK TABLES `orders` WRITE;
/*!40000 ALTER TABLE `orders` DISABLE KEYS */;
INSERT INTO `orders` VALUES (1,2,1721.25,'CANCELLED','2026-03-25 08:15:37','ch_4xbqr2r916nClpwUoZqc4d6g','YOCO_CHECKOUT','PENDING','Moses','442 Mzilikazi Rd, Umfayaneni, Tembisa, 1632','Ekurleni','Ekurleni','1632','South Africa','BUNDLE15',303.75,NULL),(2,4,1027.50,'PENDING','2026-03-25 12:45:24','ch_yL8YmM6vZKaI2ret1eNc47RE','YOCO_CHECKOUT','PAID','THEMBA MKHABELA','Munyaka South ','Waterfall City','Waterfall City','2090','South Africa','BUNDLE15',172.50,1);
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
  `season` enum('SPRING','SUMMER','AUTUMN','FALL','WINTER','ALL_SEASONS') DEFAULT NULL,
  `time_of_day` enum('MORNING','DAY','DAYTIME','EVENING','NIGHT','ALL_DAY') DEFAULT NULL,
  `longevity` varchar(50) DEFAULT NULL,
  `sillage` varchar(50) DEFAULT NULL,
  `main_accords` text,
  `best_occasions` text,
  `why_you_love_it` text,
  `tags` text,
  `fragrance_type` varchar(50) DEFAULT NULL,
  PRIMARY KEY (`id`),
  KEY `category_id` (`category_id`),
  CONSTRAINT `products_ibfk_1` FOREIGN KEY (`category_id`) REFERENCES `categories` (`id`)
) ENGINE=InnoDB AUTO_INCREMENT=143 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `products`
--

LOCK TABLES `products` WRITE;
/*!40000 ALTER TABLE `products` DISABLE KEYS */;
INSERT INTO `products` VALUES (97,'BADE\'E AL OUD HONOR & GLORY LATTAFA PERFUMES 100ML','Lattafa',675.00,'BADEE AL OUD HONOR & GLORY is crafted as a statement fragrance—bold, charismatic, and luxurious without the designer price tag. It’s designed for those who want to command attention and leave a lasting impression. Inspired by niche scents like Nishane Ani, it blends exotic spices with creamy sweetness, creating a complex and unforgettable olfactory journey.','https://fragrancelane.online/uploads/9f90b099-a71f-4961-a780-a92cfaceb8cd.webp','{\"top\":[\"Pineapple\",\"Creme\",\"Brulee\"],\"heart\":[\"Cinnamon\",\"Turmeric\",\"Black Pepper\",\"Benzoin\"],\"base\":[\"Vanilla\",\"Sandalwood\",\"Cashmeran\",\"Moss\"]}',100,6,1,1,'WINTER',NULL,NULL,NULL,NULL,NULL,NULL,NULL,NULL),(98,'Enchantment Eternal Blue','Pandora Scents',340.00,'Inspiration & Character\nEnchantment Eternal Blue is a fragrance inspired by Dolce & Gabbana Light Blue Intense, one of the most iconic fresh perfumes. It captures the same breezy Mediterranean vibe but at a more accessible price point. Think of it as a crisp, invigorating scent that balances citrus brightness with sensual depth.','https://fragrancelane.online/uploads/d5851d1f-3111-400f-9c60-9b1ca45070df.webp','{\"top\":[\"Lemon\",\"Granny Smith Apple\"],\"heart\":[\"Jasmine\",\"Marigold\"],\"base\":[\"Musk\",\"Amberwood\"]}',100,5,1,1,'SPRING','DAYTIME',NULL,NULL,'Citrus, Fruity, Floral, Aquatic, Fresh, Woody','Summer days, Beach Outings, Office wear, Afternoon strolls, Casual gatherings','* A budget-friendly alternative to Light Blue Intense.\n\n* Fresh and uplifting, ideal for everyday use.\n\n* Versatile—works for both men and women who enjoy citrusy-aquatic scents.\n\n* A compliment-getter thanks to its clean, vibrant aura.','Fresh, Citrus, Aquatic, Fruity, Floral, Clean, Everyday Wear',NULL),(99,'Badee Al Oud for Glory','Lattafa',675.00,'Badee Al Oud for Glory is a luxurious oriental woody fragrance often compared to Initio Oud for Greatness. It’s bold, warm, and deeply aromatic, built around rich oud and spices. Designed as a unisex scent, it’s powerful, long-lasting, and perfect for those who want a commanding fragrance presence. ','https://fragrancelane.online/uploads/3e08d0bd-795c-4043-be53-6bd99d380dc1.webp','{\"top\":[\"Saffron\",\"Nutmeg\",\"Lavender\"],\"heart\":[\"Agarwood (Oud)\",\"Patchouli\"],\"base\":[\"Agarwood (Oud)\",\"Patchouli\",\"Musk\"]}',100,6,1,1,'WINTER','EVENING','12+ hours','Strong','Oud, Warm Spice, Fresh Spicy, Patchoul, Metallic, Musky, Woody, Lavender','Winter holidays, Date nights, Anniversaries, Formal events, Theater/Opera, Clubbing, Dinner parties, Cocktail parties','* A budget-friendly alternative to niche oud perfumes.\n\n* Intense projection and longevity make it unforgettable.\n\n* Works beautifully in colder seasons.\n\n* A compliment magnet for lovers of rich oud and spice.','Spicy',NULL),(100,'Barakkat Rouge 540','Fragrance World',340.00,'Barakkat Rouge 540 is a luxurious oriental floral fragrance inspired by Maison Francis Kurkdjian Baccarat Rouge 540. It’s known for its airy sweetness, radiant amber, and crystalline sophistication. The scent is both delicate and powerful, leaving a luminous trail that feels elegant and modern.','https://fragrancelane.online/uploads/5557e513-1b11-4b66-a669-64ada5ace94c.jpg','{\"top\":[\"Saffron\",\"Jasmine\"],\"heart\":[\"Amberwood\",\"Ambergris\"],\"base\":[\"Fir Resin\",\"Cedar\"]}',100,6,1,1,NULL,'EVENING',NULL,NULL,'🌼 Floral, 🍬 Woody, 🌞 Amber, 🌿 Fresh Spicy, 🌳 Resinous','🌙 Evening wear 🎩 Formal events 💕 Romantic occasions 🎉 Celebrations 🏙 Upscale gatherings','* A prestige-inspired fragrance at a more accessible price.\n\n* Elegant and versatile, suitable for both men and women.\n\n* Long-lasting performance ensures it stays with you all day or night.\n\n* A compliment magnet thanks to its unique blend of saffron, amber, and cedar.',NULL,NULL),(101,'Proud of You Absolute','Fragrance World',340.00,'Proud of You Absolute is a bold, warm, spicy‑amber fragrance by Fragrance World, inspired by Emporio Armani Stronger with You Absolutely. It blends boozy rum, rich vanilla, and smoky cedarwood into a confident, long‑lasting scent designed for men but appealing to anyone who loves deep, resinous perfumes','https://fragrancelane.online/uploads/7143cf18-c5b0-4ec7-af79-643476ea69ee.webp','{\"top\":[\"Bergamot\",\"Rum\",\"Elemi\",\"Pear\",\"Pink Pepper\"],\"heart\":[\"Tuberose\",\"Orange Blossom\",\"Saffron\",\"Iris\"],\"base\":[\"Madagascan Vanilla Absolute\",\"Benzoin\",\"Amber\",\"Sandalwood\",\"Musk\",\"Cedar\"]}',100,5,1,1,'WINTER','EVENING','8-12 hours','Strong','Oud, Warm Spice, Fresh Spicy, Patchoul, Metallic, Musky, Woody, Lavender','🌶️ Warm Spicy , 🍬 Sweet Gourmand,  🌲 Woody,  🌞 Amber,  🌿 Resinous,  🦌 Musky','* Affordable alternative to Armani Stronger With You Absolutely\n\n* Rich, boozy opening with rum and spices\n\n* Smooth transition into creamy vanilla and amber warmth\n\n* Strong projection and longevity — a compliment magnet\n\n* Perfect for colder weather and confident personalities','Spicy',NULL),(102,'Proud of You Tobacco','Fragrance World',340.00,'Proud of You Tobacco by Fragrance World is a bold, masculine Eau de Parfum (100ml) inspired by Emporio Armani Stronger With You Tobacco. It combines spicy warmth with rich tobacco and sweet vanilla, creating a long‑lasting, confident scent perfect for evening wear.','https://fragrancelane.online/uploads/d50b295e-c182-4857-b5ba-e3956f42e23b.webp','{\"top\":[\"Cinnamon\",\"Ginger\",\"Cardamom\",\"Elemi\",\"Black Pepper\",\"Pink Pepper\",\"Sage\"],\"heart\":[\"Tobacco Leaf\",\"Chili Pepper\",\"Cinnamon Leaves\",\"Chestnut\",\"Vanilla\",\"Dried Fruits\"],\"base\":[\"Tonka Bean\",\"Amber\",\"Benzoin\",\"Bourbon Vanilla\",\"Guaiac Wood\",\"Woody Accords\"]}',100,5,1,1,'WINTER','EVENING','8-12 hours','Strong','🌶️ Warm Spicy,  🍂 Tobacco,  🍬 Sweet Gourmand,  🌲 Woody,  🌞 Amber,  🌰 Nutty','🌙 Evening wear,  🎩 Formal events,  💕 Romantic dates,  🍸 Cocktail parties,  ❄️ Autumn/Winter seasons','* Affordable alternative to Armani’s Stronger With You Tobacco.\n\n* Rich, spicy opening with cinnamon and ginger.\n\n* Smooth transition into smoky tobacco and sweet vanilla.\n\n* Strong projection and longevity — a compliment magnet.\n\n* Perfect for colder weather and confident personalities.','Warm Spicy, Tobacco, Amber, Woody, Long‑lasting, Inspired by Armani','Parfum'),(103,'Barakkat Aqua Stellar','Fragrance World',340.00,'Barakkat Aqua Stellar is inspired by Maison Francis Kurkdjian Aqua Celestia. It’s a fresh, musky-citrus fragrance that captures the serenity of sky and sea. Designed as a unisex scent, it blends fruity brightness with floral softness, creating a refreshing yet elegant aura.','https://fragrancelane.online/uploads/e563c1ef-af34-4ae9-ba9e-8ad8992383f6.webp','{\"top\":[\"Bergamot\",\"Blackcurrant\"],\"heart\":[\"Mimosa\",\"Jasmine\"],\"base\":[\"Musk\"]}',100,6,1,1,'SPRING','ALL_DAY','12+ hours','Enormous','🍋 Citrus,  🍊 Fruity,  🌸 Floral (white & yellow),  🦌 Musky,  💨 Powdery,  🌶️ Fresh Spicy','🌸 Spring & Summer,  🧖 Spa days,  🥐 Brunch,  ✈️ Travel,  🛍️ Shopping,  🍼 Baby showers,  🏖️ Beach vacations','* Affordable alternative to MFK Aqua Celestia.\n\n* Bright citrus opening balanced with soft florals.\n\n* Long-lasting and room-filling projection.\n\n* Perfect for warm weather and casual elegance.\n\n* Works beautifully as a daily signature scent.','Fresh, Citrus, Fruity, Floral, Musky, Long-lasting, Inspired by MFK','Parfum'),(104,'Aqua Pura','Fragrance World',525.00,'Aqua Pura by Fragrance World is a unisex Eau de Parfum inspired by Megamare by Orto Parisi. It’s a bold aquatic fragrance that captures the raw power of the ocean with salty, citrus, and woody notes.','https://fragrancelane.online/uploads/56a3edbd-1393-4572-ab2a-570aaf391248.webp','{\"top\":[\"Bergamot\",\"Lemon\"],\"heart\":[\"Seaweed\",\"Calone\",\"Hedione\"],\"base\":[\"Ambroxan\",\"Musk\",\"Cedar\"]}',100,6,1,1,'SUMMER','DAYTIME','12+ hours','Enormous','🍋 Citrus,  🌊 Marine / Aquatic,  🦌 Musky , 🌿 Fresh,  🌿 Aromatic,  💨 Ozonic,  🟡 Amber,  🌲 Woody','🌸 Spring & Summer wear,  🏖️ Beach vacations,  ✈️ Travel adventures,  🧖 Spa days,  🥂 Casual gatherings,  🌇 Daytime wear for freshness','* Affordable alternative to niche aquatic perfumes like Megamare.\n\n* Unique salty‑sweet blend with seaweed and iodine notes.\n\n* Long‑lasting and powerful projection.\n\n* Perfect for adventurous personalities who love oceanic freshness.\n\n* Works as a signature scent for warm climates.',' Aquatic, Marine, Citrus, Fresh, Musky, Amber, Long-lasting, Inspired by Megamare','Eau de Parfum'),(105,'Launo Blue','Fragrance World',340.00,'Launo Blue is Fragrance World’s inspired version of Dolce & Gabbana Light Blue Eau Intense Pour Homme. It’s a fresh, citrus‑aquatic fragrance designed for men, perfect for summer and daytime wear. It captures the Mediterranean vibe with crisp citrus, marine notes, and a musky‑amber base.','https://fragrancelane.online/uploads/2d2109c3-b37a-405c-9717-b137aef42290.webp','{\"top\":[\"Mandarin Orange\",\"Grapefruit\"],\"heart\":[\"Sea Water\",\"Juniper\"],\"base\":[\"Musk\",\"Amberwood\"]}',100,5,1,1,'SUMMER','DAYTIME','8-12 hours','Enormous','🍋 Citrus,  🌊 Marine / Aquatic,  🌿 Aromatic,  🦌 Musky,  🌲 Woody,  🌶️ Fresh Spicy,  💨 Powdery,  🟡 Amber','🏖️ Beach vacations,  ☀️ Summer leisure,  🍖 Barbecues,  ☕ Everyday casual wear,  ⚽ Sports activities,  🥐 Brunch,  ✈️ Travel,  🧖 Spa days','* Affordable alternative to Dolce & Gabbana Light Blue Intense.\n\n* Bright citrus opening with refreshing marine heart.\n\n* Strong longevity and projection for a fresh fragrance.\n\n* Perfect for warm weather and active lifestyles.\n\n* A versatile daily scent that doubles as a holiday fragrance.','Fresh, Citrus, Aquatic, Aromatic, Musky, Amber, Long-lasting, Inspired by D&G ','Eau de Parfum'),(106,'Brown Orchid Rose','Fragrance World',340.00,'Brown Orchid Rose is a luxurious floral‑oriental fragrance inspired by Tom Ford Rose Prick. It blends rich rose notes with spicy and woody undertones, creating a bold yet elegant scent. Designed as a unisex perfume, it’s sensual, long‑lasting, and perfect for evening sophistication.','https://fragrancelane.online/uploads/47a7de44-9fbc-4c70-86a9-10b5c2eebd66.webp','{\"top\":[\"Rose\",\"Sichuan Pepper\",\"Turmeric\"],\"heart\":[\"Bulgarian Rose\",\"Turkish Rose\",\"May Rose\"],\"base\":[\"Patchouli\",\"Tonka Bean\"]}',100,4,1,1,'WINTER','EVENING','8-12 hours','Strong','🌹 Rose / Floral,  🌶️ Spicy,  🌲 Woody,  🍬 Sweet,  🌞 Amber,  🦌 Musky','🌙 Evening wear,  🎩 Formal events,  💕 Romantic dates,  🎉 Celebrations,  ❄️ Autumn/Winter seasons','* Affordable alternative to Tom Ford’s Rose Prick.\n\n* Rich rose bouquet balanced with spicy warmth.\n\n* Strong projection and longevity.\n\n* Perfect for elegant personalities who love floral‑oriental blends.\n\n* Works beautifully as a signature scent for special occasions.','Rose, Floral, Spicy, Woody, Amber, Long-lasting, Inspired by Tom Ford','Eau de Parfum'),(107,'Hayaati Rose','Fragrance World',370.00,'Hayaati Rose is a luxurious floral‑oriental fragrance that highlights the richness of rose blended with warm spices and woods. It’s crafted as a unisex scent, balancing elegance with depth, making it suitable for both men and women who appreciate bold floral compositions.','https://fragrancelane.online/uploads/c7b92290-3e82-4a2c-9860-fa11b45fb25d.webp','{\"top\":[\"Rose\",\"Pink Pepper\",\"Bergamot\"],\"heart\":[\"Turkish Rose\",\"Jasmine\",\"Geranium\"],\"base\":[\"Musk\",\"Amber\",\"Patchouli\",\"Vanilla\"]}',100,4,1,1,'WINTER','EVENING','8-12 hours','Strong','🌹 Rose / Floral,  🌶️ Spicy,  🌲 Woody,  🌞 Amber,  🍬 Sweet,  🦌 Musky','🌙 Evening wear,  🎩 Formal events,  💕 Romantic dates,  🎉 Celebrations,  ❄️ Autumn/Winter seasons','* A luxury rose fragrance at an accessible price.\n\n* Rich rose bouquet balanced with spicy warmth and amber sweetness.\n\n* Strong projection and longevity.\n\n* Perfect for elegant personalities who love floral‑oriental blends.\n\n* Works beautifully as a signature scent for special occasions.',' Rose, Floral, Spicy, Woody, Amber, Musky, Long-lasting, Lattafa','Eau de Parfum'),(108,'Champ de Rose Jacques Yves','Fragrance World',370.00,'Champ de Rose Jacques Yves Eau de Parfum (100ml) by Fragrance World is a floral‑woody fragrance inspired by Louis Vuitton Rose des Vents. It combines fresh citrus and fruity notes with a rich rose heart and a warm woody‑amber base, designed as a versatile unisex scent.','https://fragrancelane.online/uploads/02567558-51b0-4aa7-957d-2514b6ae46ed.webp','{\"top\":[\"Rose\",\"Pink Pepper\",\"Bergamot\"],\"heart\":[\"Turkish Rose\",\"Jasmine\",\"Geranium\"],\"base\":[\"Musk\",\"Amber\",\"Patchouli\",\"Vanilla\"]}',100,4,1,1,'SUMMER','DAYTIME','8-12 hours','Strong','🌹 Rose / Floral,  🍋 Citrus & Fruity,  🌲 Woody,  🥥 Coconut,  🌞 Amber,  🦌 Musky,  💨 Fresh Green','🌙 Evening wear,  🎩 Formal events,  💕 Romantic dates,  🎉 Celebrations,  ❄️ Autumn/Winter seasons','* A luxury rose fragrance at an accessible price.\n\n* Rich rose bouquet balanced with spicy warmth and amber sweetness.\n\n* Strong projection and longevity.\n\n* Perfect for elegant personalities who love floral‑oriental blends.\n\n* Works beautifully as a signature scent for special occasions.',' Rose, Floral, Spicy, Woody, Amber, Musky, Long-lasting','Eau de Parfum'),(109,'Criki absolute','Fragrance World',350.00,'Criki Absolute is Fragrance World’s inspired version of Armani Stronger With You Absolutely. It’s a warm, gourmand, woody fragrance with a boozy rum opening, creamy vanilla heart, and smoky cedarwood base. Designed for men but appealing to anyone who enjoys rich, sweet‑spicy scents, it’s bold, long‑lasting, and perfect for colder seasons.','https://fragrancelane.online/uploads/744f5b81-8fb9-490c-94c1-242c78fa0361.jpg','{\"top\":[\"Rum\",\"Bergamot\",\"Elemi\"],\"heart\":[\"Lavender\",\"Chestnut\",\"Vanilla\"],\"base\":[\"Cedarwood\",\"Patchouli\",\"Amber\",\"Musk\"]}',100,6,0,1,'SUMMER','DAYTIME','8-12 hours','Strong','🌶️ Warm Spicy,  🍬 Sweet Gourmand,  🌲 Woody,  🌞 Amber,  🦌 Musky,  🌰 Nutty','🌙 Evening wear,  🎩 Formal events,  💕 Romantic dates,  🍸 Cocktail parties,  ❄️ Autumn/Winter seasons','* Affordable alternative to Armani Stronger With You Absolutely.\n\n* Rich rum and chestnut opening balanced with creamy vanilla.\n\n* Strong projection and longevity — a compliment magnet.\n\n* Perfect for colder weather and confident personalities.\n\n* Works beautifully as a signature scent for evening sophistication.','Warm Spicy, Gourmand, Woody, Amber, Musky, Long-lasting, Inspired by Armani','Eau de Parfum'),(110,'Club de Nuit','Armaf',900.00,'The Club de Nuit series is known for offering luxury‑inspired scents at accessible prices. The most famous is Club de Nuit Intense Man, often compared to Creed Aventus. It’s a woody, citrus‑smoky fragrance with strong projection and longevity, designed for men but appreciated by many fragrance lovers worldwide.','https://fragrancelane.online/uploads/499cdf25-40d1-4a7d-b842-efffaf4de37c.png','{\"top\":[\"Lemon\",\"Blackcurrant\",\"Apple\",\"Bergamot\",\"Pineapple\"],\"heart\":[\"Rose\",\"Jasmine\",\"Birch\"],\"base\":[\"Musk\",\"Ambergris\",\"Patchouli\",\"Vanilla\"]}',100,5,1,1,'ALL_SEASONS','ALL_DAY','8-12 hours','Strong','🍋 Citrus,  🌲 Woody,  🌞 Smoky,  🌹 Floral,  🦌 Musky,  🍬 Sweet','🌙 Evening wear,  🎩 Formal events,  💕 Romantic dates,  🎉 Celebrations','* Affordable alternative to Creed Aventus.\n\n* Bold citrus opening with smoky birch and musky base.\n\n* Strong projection and longevity — a compliment magnet.\n\n* Perfect for confident personalities who want a statement fragrance.\n\n* Works beautifully as a signature scent for men.','Citrus, Woody, Smoky, Musky, Long-lasting, Inspired by Creed Aventus, Armaf','Eau de Parfum'),(111,'Oud Wonder','Fragrance World',340.00,'Oud Wonder is Fragrance World’s inspired version of Tom Ford Oud Wood. It’s a luxurious woody‑oriental fragrance that highlights the exotic richness of oud, blended with spices and smooth woods. Designed as a unisex scent, it’s elegant, refined, and perfect for evening sophistication.','https://fragrancelane.online/uploads/9e5928b0-3677-45c9-8d8a-e782fee00680.webp','{\"top\":[\"Oud\",\"Rosewood\",\"Cardamom\"],\"heart\":[\"Sandalwood\",\"Vetiver\",\"Tonka Bean\"],\"base\":[\"Amber\",\"Vanilla\"]}',100,5,1,1,'WINTER','EVENING','8-12 hours','Moderate','🌲 Woody,  🌶️ Spicy,  🌞 Amber,  🟡 Vanilla Sweetness,  🦌 Musky,  🌿 Aromatic','🌙 Evening wear,  🎩 Formal events,  💕 Romantic dates,  ❄️ Autumn/Winter seasons,  🥂 Celebrations','* Affordable alternative to Tom Ford Oud Wood.\n\n* Exotic oud balanced with creamy sandalwood and amber warmth.\n\n* Strong projection and longevity without being overpowering.\n\n* Perfect for elegant personalities who love refined oriental‑woody blends.\n\n* Works beautifully as a signature scent for special occasions.','Oud, Woody, Spicy, Amber, Vanilla, Long-lasting, Inspired by Tom Ford',NULL),(113,'Victorious Elixir 100ML','Invicto',375.00,'Invicto Victorious is a bold, energetic fragrance that captures the spirit of triumph. Opening with fresh grapefruit and marine notes, it evolves into a heart of aromatic bay leaf and jasmine, before settling into a powerful woody base.','http://fragrancelane.online/uploads/717bdae0-9606-4d4c-a517-d5a01c00108e.jpg','{\"top\":[\"Grapefruit\",\"Marine Accord\"],\"heart\":[\"Bay Leaf\",\"Jasmine\"],\"base\":[\"Guaiac Wood\",\"Oakmoss\",\"Patchouli\",\"Ambergris\"]}',100,5,1,1,'SUMMER','DAYTIME','8-12 hours','Strong','🍋 Citrus, 🌊 Marine, 🌿 Aromatic, 🌲 Woody','☀️ Daytime wear, 🏋️ Sports & casual outings, 🎉 Parties',NULL,NULL,'Eau de Parfum'),(114,'Invicto LEGEND 100ML','Invicto',375.00,'Invicto Aqua is Fragrance World\'s inspired version of Paco Rabanne Invictus Aqua. It\'s a fresh, aquatic, and citrus fragrance designed for men who want a clean, energetic scent.','http://fragrancelane.online/uploads/e2fabbce-0759-4c0d-8fc5-160c5d0f0302.png','{\"top\":[\"Grapefruit\",\"Yuzu\",\"Marine\"],\"heart\":[\"Bay Leaf\",\"Jasmine\",\"Sea Salt\"],\"base\":[\"Ambergris\",\"Guaiac Wood\"]}',100,5,1,1,'SUMMER','DAYTIME','6-8 hours','Strong','🌊 Marine, 🍋 Citrus, 🌿 Aromatic, 🌲 Woody','☀️ Summer leisure, 🏖️ Beach vacations, ⚽ Sports activities',NULL,' Citrus, Sweet, Spicy, Woody, Amber, Long-lasting, Inspired by Paco Rabanne','Eau de Parfum'),(116,'Invicto Intense 100ML','Invicto',375.00,'Invicto Intense is a deep, spicy-amber fragrance that adds darker, warmer notes for a more mature and powerful vibe.','http://fragrancelane.online/uploads/d9c89e70-3612-49df-87b9-e198058ece2b.jpg','{\"top\":[\"Orange Blossom\",\"Black Pepper\"],\"heart\":[\"Whiskey Accord\",\"Laurel\",\"Spices\"],\"base\":[\"Amber\",\"Tonka Bean\",\"Salt\",\"Leather\"]}',100,5,1,1,'WINTER','EVENING','8-12 hours','Strong','🌶️ Spicy, 🌞 Amber, 🍬 Sweet Gourmand, 🥃 Boozy (Whiskey), 🌲 Woody','🌙 Evening wear, 🎩 Formal events, 💕 Romantic dates, ❄️ Autumn/Winter seasons','* Affordable alternative to Paco Rabanne Invictus Intense.\n\n* Rich whiskey and spice opening with amber sweetness.','Spicy, Amber, Boozy, Woody, Sweet, Long-lasting, Inspired by Paco','Eau de Parfum'),(118,'Odyssey Mandarin Sky','Armaf',675.00,'A vibrant, citrus-amber knockout that brings incredible energy. Opens with a bright blast of citrus and settles into a warm, creamy caramel sweetness.','http://fragrancelane.online/uploads/d8a3f2e5-d420-4166-b692-74a96f88200c.png','{\"top\":[\"Mandarin Orange\",\"Orange\",\"Saffron\",\"Sage\"],\"heart\":[\"Caramel\",\"Tonka Bean\",\"Tagetes\"],\"base\":[\"Ambroxan\",\"Cedar\",\"Vetiver\"]}',100,5,1,1,'FALL',NULL,NULL,NULL,'Citrus, Sweet, Caramel, Amber, and Aromatic','Date Nights, Clubbing/Night Out','* Perfect balance of fresh and sweet. Performs like a beast. Massive compliment-getter.','Sweet, Spicy','Eau de Parfum'),(119,'Hayaati Gold Elixir','Lattafa',375.00,'An enchanting fusion of fresh citrus and warm, sophisticated layers. Widely recognized as a refined blend marrying Paco Rabanne 1 Million with the deep elegance of Armani Code.','http://fragrancelane.online/uploads/e21aa1f3-6bbd-410f-bd13-d713e1733f46.jpg','{\"top\":[\"Bergamot\",\"Grapefruit\",\"Cassis\"],\"heart\":[\"Leather\",\"Peach\",\"Saffron\"],\"base\":[\"Vanilla\",\"Amber\",\"Musk\",\"Vetiver\"]}',100,6,1,1,'FALL',NULL,'6-8 hours','Moderate','Leathery, Fruity, Warm Spicy, Animalic','Ideal for special occasions, cool-weather outings, and formal events.',NULL,NULL,'Eau de Parfum'),(120,'Habik For Men','Lattafa',630.00,'Habik for Men is a bold, charismatic scent blending Eastern richness with modern masculine polish. Starts with spicy-citrus and settles into smooth, creamy woody signature.','http://fragrancelane.online/uploads/d6dc0e35-9920-4e42-894b-d80a075dea3a.jpg','{\"top\":[\"Cardamom\",\"Pepper\",\"Bergamot\",\"Artemisia\"],\"heart\":[\"Lavender\",\"Cinnamon\",\"Sage\"],\"base\":[\"Tonka Bean\",\"Sandalwood\",\"Musk\",\"Patchouli\",\"Amberwood\"]}',100,5,1,0,'FALL','ALL_DAY','8-12 hours','Moderate','Warm Spicy, Aromatic, Woody, and Oriental','Business meetings, formal parties, date nights',NULL,NULL,'Eau de Parfum'),(121,'Habik For Women','Lattafa',630.00,'Habik for Women is a radiant, luxurious scent opening with citrus sparkle before revealing a rich velvety heart of rose and exotic litchi.','http://fragrancelane.online/uploads/4b259852-891f-438e-b162-45cefbc86c91.avif','{\"top\":[\"Bergamot\",\"Grapefruit\",\"Orange\"],\"heart\":[\"Rose\",\"Jasmine\",\"Litchi\",\"Geranium\"],\"base\":[\"Vanilla\",\"Musk\",\"Vetiver\",\"Patchouli\"]}',100,4,1,0,'FALL','EVENING','6-8 hours','Moderate','Citrus, Floral, Rose, and Sweet','Perfect for the office, brunch dates, weddings, or formal evening events.',NULL,NULL,'Eau de Parfum'),(122,'Intense Wayfarer','Pendora Scents',490.00,'A bold, magnetic fragrance designed for the man who isn\'t afraid to stand out. Opens with Cardamom, heart of Toffee, dry-down of Amberwood and Tonka Bean.','http://fragrancelane.online/uploads/717bdae0-9606-4d4c-a517-d5a01c00108e.jpg','{\"top\":[\"Cardamom\",\"Black Pepper\"],\"heart\":[\"Toffee\",\"Vanilla\"],\"base\":[\"Amberwood\",\"Tonka Bean\",\"Musk\"]}',100,5,1,1,'FALL','EVENING','8-12 hours','Strong','Warm Spicy, Sweet, Amber, Woody','Nights out, formal winter events, clubbing.','* Bold magnetism. Addictive sweetness with powerful projection.\n\n* Perfect for nights out and formal winter events.','Sweet, Spicy, Luxury, Long-lasting, Date Night, Winter Scent, Bold, Masculine','Eau de Parfum'),(123,'Wayfarer Infusion','Pendora Scents',630.00,'Sophisticated evolution of the Wayfarer series. Fiery freshness and woody warmth with Bourbon Vanilla dry-down.','http://fragrancelane.online/uploads/5071eb95-b458-49a8-a461-56768591624b.avif','{\"top\":[\"Fresh Ginger\",\"Aldehydes\"],\"heart\":[\"Intense Wood Accords\",\"Clary Sage\"],\"base\":[\"Bourbon Vanilla\",\"Vetiver\",\"Amberwood\"]}',100,5,1,1,'FALL','NIGHT','8-12 hours','Strong','Warm Spicy, Woody, Amber, Vanilla, Balsamic','Signature daily wear, office (cooler weather), dinner dates, formal gatherings.','* High-End Feel: Bourbon Vanilla gives it a \"niche\" quality.\n\n* The \"All-Rounder\": works for morning meetings and late-night cocktails.','Sophisticated, Warm, Vanilla, Woody, Long-lasting, Versatile, Masculine, Elegant','Eau de Parfum'),(125,'Khamrah','Lattafa',675.00,'A symphony of warmth and indulgence. Khamrah by Lattafa is a luxurious aromatic-spicy fragrance that captures the essence of opulence. It opens with the velvety warmth of cinnamon and nutmeg, quickly evolving into a heart of rich, syrupy dates and creamy praline. The dry-down is deep and sensual, featuring a blend of smoky myrrh, resinous benzoin, and a comforting vanilla-amber base. Housed in a heavy, crystal-style bottle, it is as much a statement piece for the vanity as it is for the wearer.','http://fragrancelane.online/uploads/95a11a06-bcf9-4392-b518-b2e5f99ad24b.webp','{\"top\":[\"Cinnamon\",\"Nutmeg\",\"Bergamot.\"],\"heart\":[\"Dates\",\"Praline\",\"Tuberose\",\"Mahonial.\"],\"base\":[\"Vanilla\",\"Tonka Bean\",\"Amberwood\",\"Myrrh\",\"Benzoin\",\"Akigalawood.\"]}',100,6,1,1,'FALL','EVENING','8-12 hours','Strong','Sweet, Warm Spicy, Vanilla, Amber, Cinnamon, Woody.','Festive gatherings, formal events, romantic date nights, and evening wear.','* Niche Luxury at an Affordable Price: It offers the complexity and performance of a R5000 fragrance for a fraction of the cost.\n\n* Unique \"Date\" Note: The inclusion of dates provides a sophisticated, non-cloying sweetness that sets it apart from typical vanilla perfumes.\n\n* Compliment Magnet: Its powerful projection and inviting, \"bakery-like\" warmth are legendary for attracting positive attention.','Sweet, Spicy, Luxury, Gourmand, Unisex, Beast Mode, Winter Staple, Oriental','Eau de Parfum'),(126,'Proud of You Intense','Fragrance World',340.00,'The scent of modern romance. Proud of You Intense is a captivating blend of spicy warmth and gourmand sweetness. It opens with an energizing burst of Pink Pepper before revealing a heart of rich, buttery Toffee and aromatic Cinnamon. The base is a sophisticated foundation of Vanilla and Suede, giving it a creamy, leathery finish that feels both comforting and seductive. It is a fragrance that speaks of confidence, warmth, and intimacy.','http://fragrancelane.online/uploads/11ec7849-3a76-45d8-9f85-f8d4747c591b.jpg','{\"top\":[\"Pink Pepper\",\"Juniper\",\"Violet Leaf.\"],\"heart\":[\"Toffee\",\"Cinnamon\",\"Lavender\",\"Sage.\"],\"base\":[\"Vanilla\",\"Amber\",\"Tonka Bean\",\"Suede.\"]}',100,5,1,1,'FALL','EVENING','8-12 hours','Strong','Warm Spicy, Vanilla, Amber, Sweet, Woody.','Romantic dates, winter evenings, formal events, and cozy nights out.','* Gourmand Perfection: The Toffee and Vanilla notes make this incredibly addictive and pleasant to those around the wearer.\n\n* High Performance: This is a \"powerhouse\" fragrance that stays on clothes for days and ensures the wearer is noticed.\n\n* Opulent Branding: The deep orange juice and sleek bottle design perfectly match a luxury lifestyle vibe.','Warm, Sweet, Vanilla, Spicy, Long-lasting, Date Night, Winter Must-Have, Seductive','Eau de Parfum'),(127,'9pm','Afnan',900.00,'Own the night. 9 PM by Afnan is an electrifying fragrance designed for the man who thrives after dark. It opens with a vibrant, juicy blast of Apple and Cinnamon, creating an immediate sense of energy and playfulness. As it settles, a seductive heart of Lavender and Orange Blossom emerges, leading into a deep, creamy base of Vanilla and Amber. It is a loud, sweet, and incredibly masculine scent that radiates confidence and charisma.','http://fragrancelane.online/uploads/19dc9656-f317-49c7-8acd-c6749ad39cdd.jpg','{\"top\":[\"Apple\",\"Cinnamon\",\"Wild Lavender\",\"Bergamot.\"],\"heart\":[\"Orange Blossom\",\"Lily-of-the-Valley.\"],\"base\":[\"Vanilla\",\"Tonka Bean\",\"Amber\",\"Patchouli.\"]}',100,5,1,1,'FALL','EVENING',NULL,NULL,'Vanilla, Fruity, Sweet, Fresh Spicy, Amber.',NULL,'* Unbeatable Performance: In the world of affordable fragrances, 9 PM is famous for its \"beast mode\" longevity and projection.\n\n* The Ultimate Party Scent: It is specifically engineered to cut through the air in crowded, loud environments like clubs or lounges.\n\n* Incredible Value: It offers the same playful, seductive DNA as premium designer scents but at a price point that makes it accessible for daily luxury.','Sweet, Fruity, Vanilla, Beast Mode, Clubbing, Sexy, Long-lasting, Nightlife','Eau de Parfum'),(128,'Wayfarer Infusion','Pandora Scents',525.00,'Sophistication in a bottle. Wayfarer Infusion is the refined evolution of the Wayfarer series. It strikes a masterclass balance between fiery freshness and woody warmth. Opening with a crisp, spicy burst of Ginger, it quickly settles into a heart of sophisticated woods. The true star is the dry-down: a rich, high-quality Bourbon Vanilla that provides a creamy, masculine sweetness without being \"cloying.\" It is a scent for the man who wants to exude confidence and effortless class.','http://fragrancelane.online/uploads/e00340dd-ba54-4e44-a027-096adbe0785f.avif','{\"top\":[\"Fresh Ginger\",\"Aldehydes.\"],\"heart\":[\"Intense Wood Accords\",\"Clary Sage.\"],\"base\":[\"Bourbon Vanilla\",\"Vetiver\",\"Amberwood.\"]}',100,5,1,1,'FALL','EVENING','8-12 hours','Strong','Warm Spicy, Woody, Amber, Vanilla, Balsamic.','Signature daily wear, office (in cooler weather), dinner dates, and formal gatherings.','* Perfectly Balanced: It isn\'t as loud as the \"Intense\" version, making it much more wearable for professional settings while still being incredibly attractive.\n\n* High-End Feel: The Bourbon Vanilla note gives it a \"niche\" quality that smells far more expensive than its price tag.\n\n* The \"All-Rounder\": If a customer wants one perfume that works for both a morning meeting and a late-night cocktail, this is the one.','Sophisticated, Warm, Vanilla, Woody, Long-lasting, Versatile, Masculine, Elegant','Eau de Parfum'),(129,'Intense Wayfarer','Pandora Scents',450.00,'Unleash the modern tempter. Intense Wayfarer is a bold, magnetic fragrance designed for the man who isn\'t afraid to stand out. It opens with a spicy kick of Cardamom that immediately intrigues the senses, leading into a heart of rich, creamy Toffee that adds an addictive sweetness. The dry-down is a powerful blend of Amberwood and Tonka Bean, creating a warm, sophisticated finish that lingers long after you’ve left the room. It is the ultimate \"signature scent\" for the night.','http://fragrancelane.online/uploads/43260cb2-0241-4b25-b132-cd0c394a762e.png','{\"top\":[\"Cardamom\",\"Pink Pepper\",\"Ginger.\"],\"heart\":[\"Toffee (Caramel)\",\"Lavender\",\"Juniper Berries.\"],\"base\":[\"Amberwood\",\"Tonka Bean\",\"Vetiver.\"]}',100,5,1,1,'FALL','EVENING',NULL,NULL,'Warm Spicy, Sweet, Amber, Aromatic, Woody.','Sweet, Spicy, Luxury, Long-lasting, Date Night, Winter Scent, Bold, Masculine','* The Ultimate Complement Magnet: This scent profile is legendary for being one of the most liked fragrances by women.\n\n* Luxury Performance at a Fraction of the Price: It captures the exact \"niche-style\" DNA of expensive designers like Azzaro, giving your customers that high-end feeling without the high-end price tag.\n\n* Versatile Boldness: While it’s perfect for nights out, its refined sweetness makes it elegant enough for formal winter events.','Sweet, Spicy, Luxury, Long-lasting, Date Night, Winter Scent, Bold, Masculine','Eau de Parfum'),(130,'Nebras','Lattaffa',675.00,'A luxurious embrace of chocolate and vanilla. Nebras is a sophisticated gourmand fragrance that opens with a bright, playful burst of red berries and mandarin. This quickly settles into its heart—a rich, creamy blend of cacao and vanilla that smells like high-end confectionery. The dry-down is warm and velvety, anchored by amber and musk, leaving a lasting impression of sweetness and grace.','http://fragrancelane.online/uploads/6c144868-2a8a-4fb9-bb47-53663001bf76.jpg','{\"top\":[\"Red Berries\",\"Mandarin Orange.\"],\"heart\":[\"Vanilla\",\"Cacao\",\"Rose.\"],\"base\":[\"Sugar\",\"Tonka Bean\",\"Amber\",\"Musk.\"]}',100,6,1,1,NULL,'EVENING','6-8 hours','Moderate','Vanilla, Cacao, Sweet, Warm Spicy, Amber, Fruity.','Date nights, cozy evenings in, casual daily wear in winter, or any time you want to feel comforted and sweet.','* The Perfect Gourmand: If they love smelling like \"warm cookies\" or luxury chocolate, this is their dream scent.\n\n* Elite Presentation: The bottle is heavy, gold-trimmed, and looks incredibly expensive on any vanity.\n\n* Exceptional Value: It delivers a niche-quality experience and performance that rivals perfumes four times its price.','Gourmand, Vanilla, Chocolate, Luxury, Sweet, Long-lasting, Cozy, Unisex','Eau de Parfum'),(131,'Lady Presidente','Emper',280.00,'A tropical escape in a bottle. Lady Presidente is an uplifting fragrance designed for the woman who radiates optimism and charm. It opens with a delicious, juicy explosion of mango and blood orange that immediately transports you to a seaside paradise. The heart is uniquely aquatic and floral, featuring exotic star apple and delicate water lily. As it dries down, a creamy base of coconut and sandalwood provides a smooth, sun-kissed finish that is both comforting and sophisticated.','http://fragrancelane.online/uploads/8ede7fa4-b50d-4747-b29f-3db93ea54be8.jpg','{\"top\":[\"Mango\",\"Nectarine\",\"Blood Orange.\"],\"heart\":[\"Raspberry\",\"Star Apple\",\"Lotus\",\"Water Lily.\"],\"base\":[\"Coconut\",\"Musk\",\"Sandalwood.\"]}',100,4,1,0,'SUMMER','DAYTIME','4-6 hours','Moderate','Tropical, Fruity, Sweet, Fresh, Floral.',NULL,'* The Perfect Summer Signature: It is light, refreshing, and ideal for those who prefer \"delicious\" scents over heavy orientals.\n\n* High-End Presentation: The striking red faux-leather bottle with gold accents looks incredibly regal on a vanity.\n\n* Instant Compliment Magnet: Its fruity sweetness is widely loved and often described as smelling \"delicious\" and \"un-ethereal\".','Tropical, Fruity, Summer Scent, Mango, Sweet, Feminine, Everyday Luxury','Eau de Parfum'),(132,'Hawas Tropica','Rasasi',1540.00,'Escape to paradise. Hawas Tropical is a vibrant, green-aromatic masterpiece that captures the essence of a private island retreat. It opens with a dazzling splash of coconut water and crisp fig leaf, energized by a zesty kick of ginger. The heart reveals a creamy, delectable blend of succulent fig and cooling mint, providing a refreshing sweetness that never feels cloying. As it dries down, the scent settles into a sophisticated, smooth base of milky sandalwood and warm tonka bean.','http://fragrancelane.online/uploads/70696096-9506-4339-9671-a1e51396fb11.webp','{\"top\":[\"Coconut Water\",\"Fig Leaf\",\"Ginger.\"],\"heart\":[\"Fresh Coconut\",\"Fig\",\"Mint.\"],\"base\":[\"Sandalwood\",\"Tonka Bean\",\"Musk.\"]}',100,5,1,0,'SUMMER','DAYTIME','6-8 hours','Strong','Tropical, Coconut, Sweet, Green, Fresh Spicy, Woody.','Beach parties, daytime summer events, vacations, and casual outdoor outings.','* The \"Summer Beast\": It solves the #1 problem with summer perfumes by offering incredible longevity even in the hottest weather.\n\n* Unique Green Sweetness: The combination of fig and mint gives it a \"lush garden\" vibe that is far more sophisticated than standard citrus colognes.\n\n* High-End DNA: It perfectly mirrors the DNA of expensive, sought-after niche tropical scents at a much more accessible price point.','Tropical, Coconut, Summer Fresh, Beast Mode, Holiday Scent, Fresh Spicy, Masculine','Eau de Parfum'),(133,'Art Of Universe','Lattafa',845.00,'A cosmic journey of elegance. Art of Universe is a radiant, skin-scent-style fragrance that feels both ethereal and grounded. It opens with the magnetic sweetness of Blood Orange and Star Jasmine, creating a bright, stellar first impression. As the fragrance settles, a heart of Golden Amber adds a warm, sun-kissed glow. The dry-down is a soft, sophisticated blend of Vanilla Musk and woody Cedar, making it feel like a luxurious, second-skin embrace.','http://fragrancelane.online/uploads/8eed011c-16bf-4e5f-b194-d2ca0498c696.webp','{\"top\":[\"Star Jasmine\",\"Blood Orange.\"],\"heart\":[\"Golden Amber\",\"Red Peony.\"],\"base\":[\"Vanilla Musk\",\"Cedarwood.\"]}',100,6,1,1,'SUMMER','DAYTIME','6-8 hours','Moderate','Amber, Floral, Sweet, Powdery, Woody.','Signature daily wear, brunch, office, or elegant evening gatherings.','* The \"Clean Girl\" Aesthetic: It’s the perfect fragrance for customers who want to smell expensive, clean, and effortlessly put-together.\n\n* Premium Presentation: The bottle design is a literal work of art, featuring a celestial earth and moon motif that makes it a stunning gift or collector\'s item.\n\n* Unique Floral-Amber Blend: Unlike many heavy orientals, this offers a \"weightless\" luxury that is incredibly easy to wear every day.','Celestial, Amber, Elegant, Daily Luxury, Clean Scent','Eau de Parfum'),(134,'Liquid Brun','French Avenue',910.00,'The gold standard of vanilla. Liquid Brun is a rich, creamy, and sophisticated masterpiece that redefines what a masculine vanilla scent can be. It opens with a fiery yet smooth blend of Cinnamon and Cardamom, immediately establishing an aura of luxury. The heart features an authentic, high-quality Bourbon Vanilla that feels velvety and \"expensive,\" while the base of Praline and Guaiac Wood adds a smoky, woody depth. It is a fragrance for the man who wants to exude power, warmth, and undeniable class.','http://fragrancelane.online/uploads/4058534c-3500-425a-971b-be87fd363d57.webp','{\"top\":[\"Cinnamon\",\"Cardamom\",\"Orange Blossom\",\"Bergamot.\"],\"heart\":[\"Bourbon Vanilla\",\"Elemi resin.\"],\"base\":[\"Praline\",\"Musk\",\"Ambroxan\",\"Guaiac Wood.\"]}',100,6,1,1,'FALL','EVENING','8-12 hours','Strong','Vanilla, Warm Spicy, Balsamic, Woody, Musky.','Evening wear, formal events, date nights, and high-end social gatherings.','* Niche Quality: This belongs to French Avenue’s high-end line, offering a level of refinement and \"smoothness\" usually only found in R5000+ niche perfumes.\n\n* The Ultimate \"Cozy\" Scent: The Bourbon Vanilla note is incredibly realistic and comforting, making it a favorite for both the wearer and those around them.\n\n* Status in a Bottle: The heavy, bronze-toned bottle and luxurious packaging make it a standout centerpiece for any collection.','Vanilla, Warm Spicy, Elite, Luxury, Winter Beast, Gourmand, Sophisticated, Marly-Inspired','Eau de Parfum'),(135,'Intimation','Paris Corner',425.00,'The scent of modern success. Intimation is a masterclass in citrus and tea. It opens with a sparkling, ultra-realistic blast of Mediterranean citruses, quickly followed by the sharp, zesty energy of Nigerian Ginger. What makes this scent truly special is the \"expensive soap\" vibe it develops, thanks to a heart of Tunisian Neroli and a calming base of Black Tea. It is bright, airy, and undeniably luxurious—the perfect choice for the man who leads with quiet confidence.','http://fragrancelane.online/uploads/7fcb85cc-73be-4fcf-ab62-e6c77000f69e.png','{\"top\":[\"Citron\",\"Calabrian Bergamot\",\"and Sicilian Orange.\"],\"heart\":[\"Nigerian Ginger\",\"Tunisian Neroli\",\"and Ceylon Cinnamon.\"],\"base\":[\"Chinese Black Tea\",\"Ambroxan\",\"Olibanum (Frankincense)\",\"and Guaiac Wood.\"]}',100,6,1,0,'SUMMER','ALL_DAY','6-8 hours','Strong','Citrus, Fresh Spicy, Amber, Green, Soapy.','Professional office settings, high-end summer events, brunch, or as a signature daily scent.','* The \"Luxury Soap\" Effect: It smells incredibly clean and high-end, like the grooming routine of a billionaire.\n\n* High Versatility: It is one of the few fragrances that is just as appropriate for a board meeting as it is for a casual beach day.\n\n* Niche DNA: Your customers get the elite, sophisticated profile of a R5000+ Louis Vuitton scent at a fraction of the cost.','Clean, Citrus, Fresh, Luxury, Office Safe, Summer Signature, Sophisticated','Eau de Parfum'),(136,'Khamrah','Lattafa',675.00,'A warm, indulgent oriental fragrance by Lattafa. Khamrah is rich and boozy, opening with a sweet hit of Honey Wine before revealing a heart of Jasmine and Rose, grounded in a warm amber and oud base. It is captivating and long-lasting.','http://fragrancelane.online/uploads/ff6450d8-5028-4b09-9080-20e20048d00e.webp','{\"top\":[\"Honey\",\"Saffron\",\"Bergamot\"],\"heart\":[\"Jasmine\",\"Rose\",\"Oud\"],\"base\":[\"Amber\",\"Musk\",\"Vanilla\"]}',100,5,1,0,'WINTER','EVENING','12+ hours','Strong','🍯 Honey, 🌹 Floral, 🌲 Oud & Woody, 🌞 Amber, 🍬 Sweet Oriental','🌙 Evening wear, 🎩 Formal events, 💕 Romantic dates, ❄️ Cold weather, 🎉 Celebrations','* Rich oriental with a uniquely boozy, honeyed opening.\n\n* Exceptional longevity — lasts all day and into the night.\n\n* Perfect signature scent for cool weather and special occasions.','Oriental, Honey, Oud, Amber, Sweet, Long-lasting, Lattafa','Eau de Parfum'),(138,'Megara','Maison Alhambra',750.00,'The power of the deep ocean. Megara is not your typical \"blue\" fragrance; it is a raw, metallic, and salty masterpiece that captures the untamed essence of the sea. It opens with a sharp, ozonic blast of sea water and citrus before diving into a dark, mysterious heart of seaweed and minerals. The dry-down is dominated by a heavy dose of Ambroxan and woods, creating a cold, shimmering longevity that feels otherworldly. It is a scent for the bold who want to project strength and mystery.','http://fragrancelane.online/uploads/66cefef0-4732-4b60-b7e5-38b8471a8b7f.webp','{\"top\":[\"Sea Water\",\"Bergamot\",\"Lemon.\"],\"heart\":[\"Seaweed\",\"Calone\",\"Hedione.\"],\"base\":[\"Ambroxan\",\"Cedar\",\"Musk.\"]}',100,6,1,0,'SPRING','DAYTIME','12+ hours','Enormous','Marine, Aromatic, Salty, Amber, Metallic, Balsamic.','Outdoor events, beach days, boat parties, or whenever you want to be the most noticed person in the room.','* The Ultimate Performer: Most aquatic perfumes fade quickly, but Megara is famous for its \"nuclear\" performance that lasts all day and night.\n\n* Niche Sophistication: It offers the daring, artistic DNA of high-end niche perfumery at an incredible value.\n\n* Unique Identity: Unlike mass-market freshies, this smells like a salty, oceanic breeze—fresh yet deep and intimidatingly sophisticated.','Aquatic, Marine, Salty, Beast Mode, Unisex, Summer Powerhouse, Long-lasting, Niche Style','Eau de Parfum'),(139,'Asad Elixir','Lattafa',650.00,'Intensity redefined. Asad Elixir is a darker, richer, and more mysterious evolution of the original Asad. It opens with a bold, wake-up call of dark Coffee and Black Pepper, immediately signaling its strength. The heart is a sophisticated blend of aromatic Lavender and Patchouli, which provides a clean yet earthy balance. The dry-down is where the \"Elixir\" truly shines—a heavy, resinous base of Benzoin and Amberwood that feels warm, golden, and incredibly expensive. It is a fragrance for the man who wants to command respect without saying a word.','http://fragrancelane.online/uploads/7c8d80d1-1c28-47d2-99d6-bd10d1f17370.png','{\"top\":[\"Black Pepper\",\"Cardamom\",\"Coffee.\"],\"heart\":[\"Patchouli\",\"Lavender\",\"Sage.\"],\"base\":[\"Benzoin\",\"Vanilla\",\"Amberwood.\"]}',100,5,1,1,'FALL','EVENING',NULL,NULL,'Warm Spicy, Woody, Amber, Balsamic, Aromatic.','Formal evening events, outdoor gatherings, or any time you want to project power and maturity','* Nuclear Performance: For customers who complain that \"perfumes don\'t last on me,\" this is the solution.\n\n* Elite Craftsmanship: It captures the exact spicy, licorice-like density of the world’s most expensive \"Elixir\" colognes.\n\n* The Ultimate Signature: The sleek black-on-black bottle matches the serious, high-end nature of the scent itself.','Warm Spicy, Beast Mode, Long-lasting, Mature, Winter Essential, Elite, Bold','Eau de Parfum'),(140,'New York: The City of Dreams','Lattafa',845.00,'The scent of ambition and neon lights. New York: The City of Dreams is a vibrant, multi-faceted fragrance that captures the electric soul of NYC. It opens with a sophisticated floral shimmer of Gardenia and Jasmine, sparked by a touch of Pink Pepper. The heart is uniquely addictive, featuring a smooth Caramel note that provides a gourmand warmth without being overly sweet. As it dries down, the scent settles into a refined, woody base of Sandalwood and Vetiver, leaving a trail that is both cosmopolitan and timeless.','http://fragrancelane.online/uploads/e65768b3-8131-44bf-8814-390a02e5a881.jpg','{\"top\":[\"Pink Pepper\",\"Gardenia\",\"Jasmine.\"],\"heart\":[\"Caramel\",\"Patchouli.\"],\"base\":[\"Vanilla\",\"Vetiver\",\"Sandalwood.\"]}',100,6,1,1,'ALL_SEASONS','EVENING','6-8 hours','Moderate','Warm Spicy, Woody, Floral, Amber, Powdery.','Night outings, rooftop drinks, dinners, or as a sophisticated signature scent for someone with a fast-paced lifestyle.','* A True Conversation Starter: The blend of caramel and patchouli is unique and often draws curiosity and compliments.\n\n* Premium Pride Craftsmanship: As part of the Lattafa Pride line, the juice quality and bottle presentation are top-tier, making it feel like a niche luxury purchase.\n\n* The Spirit of Adventure: It’s a bold choice for customers who want a fragrance that feels modern, energetic, and high-end.','Unisex, Woody, Caramel, Luxury, Lattafa Pride, Cosmopolitan, Night Out, Sophisticated','Eau de Parfum'),(141,'London: The City of Contrast','Lattafa',845.00,'A journey through history and mystery. London: The City of Contrast is a bold, artistic fragrance that captures the essence of heritage and modern luxury. It opens with a fresh, green brightness from Cypress and Artemisia, which quickly transitions into a heart of rich, dark Rose and spicy Cardamom. The base is where the \"contrast\" truly shines, featuring a deep, smoky blend of Oud and Leather balanced by creamy Sandalwood. It is a complex, multi-layered scent for the person who wants their fragrance to tell a story of power and elegance.','http://fragrancelane.online/uploads/992ef49e-2ee5-45e8-b91b-dd15086d02c6.webp','{\"top\":[\"Grapefruit\",\"Artemisia\",\"Cypress.\"],\"heart\":[\"Lavender\",\"Cardamom\",\"Rose.\"],\"base\":[\"Oud\",\"Leather\",\"Sandalwood\",\"Amber.\"]}',100,6,1,1,'FALL','EVENING','6-8 hours','Strong','Warm Spicy, Woody, Rose, Aromatic, Leather.','Formal dinners, business meetings, evening events, or as a signature scent for someone who loves dark, complex florals.','* The \"Niche\" Experience: This is a very high-quality alternative to ultra-expensive British niche perfumes, offering that same royal, sophisticated vibe.\n\n* Exceptional Presentation: Like the rest of the Pride line, the wooden-style box and detailed bottle design make it a stunning luxury gift.\n\n* Unique Floral-Oud Balance: It isn\'t a \"heavy\" Oud; the Rose and Cypress keep it refined and wearable for those who want to try Middle Eastern-inspired luxury for the first time.','Unisex, Spicy Rose, Oud, Leather, Luxury, Pride Collection, Mysterious, Sophisticated','Eau de Parfum'),(142,'Love in Paris','Lattafa',845.00,'A love letter to the city of light. Love in Paris is a luminous and joyful fragrance that captures the essence of a romantic stroll along the Seine. It opens with a crisp, juicy burst of Red Apple and Pear, immediately creating a sense of playful charm. The heart is a lush bouquet of Rose and Jasmine, providing a timeless feminine elegance. As it dries down, a warm base of creamy Vanilla and soft Musk leaves a delicate, sweet trail that feels like a warm embrace.','http://fragrancelane.online/uploads/3d7f0cc0-daba-4c44-9dc9-7a36f4d3da9c.jpg','{\"top\":[\"Red Apple\",\"Pear\",\"Mandarin Orange.\"],\"heart\":[\"Rose\",\"Jasmine\",\"Gardenia.\"],\"base\":[\"Vanilla\",\"Musk\",\"Sandalwood.\"]}',100,4,1,0,'SUMMER','DAYTIME','6-8 hours','Moderate','Floral, Fruity, Sweet, Vanilla, Powdery.','Daytime dates, garden parties, weddings, or whenever you want to feel elegant and romantic.','* The Perfect Romantic Gift: The stunning bottle featuring the Eiffel Tower and hot air balloons makes it an easy bestseller for birthdays and anniversaries.\n\n* Crowd-Pleasing DNA: It is a very safe \"blind buy\" because of its balanced sweetness and classic floral heart.\n\n* Elite Presentation: Like the rest of the Pride line, the luxurious wooden-style casing adds significant value and shelf appeal to your store.','Feminine, Floral, Romantic, Sweet, Pride Collection, Spring Scent, Elegant, Gourmand','Eau de Parfum');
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
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `reviews`
--

LOCK TABLES `reviews` WRITE;
/*!40000 ALTER TABLE `reviews` DISABLE KEYS */;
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
  `role` enum('USER','ADMIN') NOT NULL DEFAULT 'USER',
  `reset_password_token` varchar(255) DEFAULT NULL,
  `reset_password_token_expiry` datetime(6) DEFAULT NULL,
  `cognito_sub` varchar(255) DEFAULT NULL,
  `date_of_birth` date DEFAULT NULL,
  PRIMARY KEY (`id`),
  UNIQUE KEY `username` (`username`),
  UNIQUE KEY `email` (`email`),
  UNIQUE KEY `cognito_sub` (`cognito_sub`)
) ENGINE=InnoDB AUTO_INCREMENT=7 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `users`
--

LOCK TABLES `users` WRITE;
/*!40000 ALTER TABLE `users` DISABLE KEYS */;
INSERT INTO `users` VALUES (2,'Moses','ngwanatuka@fragrancelane.online',NULL,'ADMIN',NULL,NULL,'b4c8c438-8021-7028-8828-04ca36d8e5f0',NULL),(3,'Ngwanatuka','ngwanatuka@gmail.com',NULL,'ADMIN',NULL,NULL,'44f89408-80a1-70b8-20aa-09ed417cc66e',NULL),(4,'10bar','themba.mkhabela@tuks.co.za',NULL,'USER',NULL,NULL,'74586428-f091-70b2-f3ab-ff2d48c1a98f',NULL),(6,'phutibaloyi5@gmail.com','phutibaloyi5@gmail.com',NULL,'USER',NULL,NULL,'d4584408-4071-7013-41c7-07cf865fe6de',NULL);
/*!40000 ALTER TABLE `users` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `wishlist_items`
--

DROP TABLE IF EXISTS `wishlist_items`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `wishlist_items` (
  `wishlist_id` bigint NOT NULL,
  `product_id` bigint NOT NULL,
  PRIMARY KEY (`wishlist_id`,`product_id`),
  KEY `fk_wi_product` (`product_id`),
  CONSTRAINT `fk_wi_product` FOREIGN KEY (`product_id`) REFERENCES `products` (`id`),
  CONSTRAINT `fk_wi_wishlist` FOREIGN KEY (`wishlist_id`) REFERENCES `wishlists` (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `wishlist_items`
--

LOCK TABLES `wishlist_items` WRITE;
/*!40000 ALTER TABLE `wishlist_items` DISABLE KEYS */;
/*!40000 ALTER TABLE `wishlist_items` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `wishlists`
--

DROP TABLE IF EXISTS `wishlists`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `wishlists` (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `user_id` bigint DEFAULT NULL,
  PRIMARY KEY (`id`),
  KEY `fk_wishlist_user` (`user_id`),
  CONSTRAINT `fk_wishlist_user` FOREIGN KEY (`user_id`) REFERENCES `users` (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `wishlists`
--

LOCK TABLES `wishlists` WRITE;
/*!40000 ALTER TABLE `wishlists` DISABLE KEYS */;
/*!40000 ALTER TABLE `wishlists` ENABLE KEYS */;
UNLOCK TABLES;
/*!40103 SET TIME_ZONE=@OLD_TIME_ZONE */;

/*!40101 SET SQL_MODE=@OLD_SQL_MODE */;
/*!40014 SET FOREIGN_KEY_CHECKS=@OLD_FOREIGN_KEY_CHECKS */;
/*!40014 SET UNIQUE_CHECKS=@OLD_UNIQUE_CHECKS */;
/*!40101 SET CHARACTER_SET_CLIENT=@OLD_CHARACTER_SET_CLIENT */;
/*!40101 SET CHARACTER_SET_RESULTS=@OLD_CHARACTER_SET_RESULTS */;
/*!40101 SET COLLATION_CONNECTION=@OLD_COLLATION_CONNECTION */;
/*!40111 SET SQL_NOTES=@OLD_SQL_NOTES */;

-- Dump completed on 2026-04-22 12:20:09
