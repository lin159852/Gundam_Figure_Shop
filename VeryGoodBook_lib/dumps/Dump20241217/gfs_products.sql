-- MySQL dump 10.13  Distrib 8.0.40, for Win64 (x86_64)
--
-- Host: localhost    Database: gfs
-- ------------------------------------------------------
-- Server version	8.0.40

/*!40101 SET @OLD_CHARACTER_SET_CLIENT=@@CHARACTER_SET_CLIENT */;
/*!40101 SET @OLD_CHARACTER_SET_RESULTS=@@CHARACTER_SET_RESULTS */;
/*!40101 SET @OLD_COLLATION_CONNECTION=@@COLLATION_CONNECTION */;
/*!50503 SET NAMES utf8 */;
/*!40103 SET @OLD_TIME_ZONE=@@TIME_ZONE */;
/*!40103 SET TIME_ZONE='+00:00' */;
/*!40014 SET @OLD_UNIQUE_CHECKS=@@UNIQUE_CHECKS, UNIQUE_CHECKS=0 */;
/*!40014 SET @OLD_FOREIGN_KEY_CHECKS=@@FOREIGN_KEY_CHECKS, FOREIGN_KEY_CHECKS=0 */;
/*!40101 SET @OLD_SQL_MODE=@@SQL_MODE, SQL_MODE='NO_AUTO_VALUE_ON_ZERO' */;
/*!40111 SET @OLD_SQL_NOTES=@@SQL_NOTES, SQL_NOTES=0 */;

--
-- Table structure for table `products`
--

DROP TABLE IF EXISTS `products`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `products` (
  `id` int NOT NULL AUTO_INCREMENT,
  `name` varchar(60) NOT NULL,
  `unit_price` double unsigned NOT NULL,
  `stock` int NOT NULL,
  `photo_url` varchar(250) DEFAULT NULL,
  `category` varchar(10) NOT NULL,
  `description` varchar(300) NOT NULL DEFAULT '',
  `release_date` date NOT NULL DEFAULT (curdate()),
  `discount` int NOT NULL DEFAULT '0',
  PRIMARY KEY (`id`),
  UNIQUE KEY `name_UNIQUE` (`name`)
) ENGINE=InnoDB AUTO_INCREMENT=7 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `products`
--

LOCK TABLES `products` WRITE;
/*!40000 ALTER TABLE `products` DISABLE KEYS */;
INSERT INTO `products` VALUES (1,'BANDAI 組裝模型 PG 1/60 機動戰士鋼彈SEED Destiny ZGMF-X20A 攻擊自由鋼彈 豪華版',10000,9,'https://www.amuzinc.com/Uploads/Product/20151130002454/637745869886646346.jpg','精品','◆PG版1/60超大比例 豪華究極版 ◆全展高度可達50公分 ◆附多樣武器配件和展示支架 ◆精美塗裝，不論是拍照、收藏、展示、送禮都非常合適喔！','2024-12-17',60),(2,'BANDAI 組裝模型 MG 1/100 機動戰士鋼彈SEED Destiny ZGMF-X20A 攻擊自由鋼彈',1920,19,'https://www.amuzinc.com/Uploads/Product/p060023506915.jpg','景品','','2024-12-17',60),(3,'BANDAI 組裝模型 RG 1/144 機動戰士鋼彈SEED ZGMF-X10A 自由鋼彈',1000,50,'https://www.amuzinc.com/Uploads/Product/p060021996032.jpg','景品','','2024-12-17',57),(4,'BANDAI 組裝模型 MG 1/100 機動戰士鋼彈SEED Destiny ZGMF-X19A 無限正義鋼彈',1920,18,'https://www.amuzinc.com/Uploads/Product/201706270008/637774336790259387.jpg','景品','','2024-12-17',57),(5,'BANDAI 組裝模型 MG 1/144 機動戰士鋼彈SEED Destiny ZGMF-X19A 無限正義鋼彈',2000,20,'https://www.amuzinc.com/Uploads/Product/202301090018/638089712528292578.jpg','景品','','2024-12-17',60),(6,'BANDAI 組裝模型 RG 1/144 機動戰士鋼彈SEED ZGMF-X09A 正義鋼彈',1000,50,'https://www.amuzinc.com/Uploads/Product/p060021995999.jpg','景品','','2024-12-17',57);
/*!40000 ALTER TABLE `products` ENABLE KEYS */;
UNLOCK TABLES;
/*!40103 SET TIME_ZONE=@OLD_TIME_ZONE */;

/*!40101 SET SQL_MODE=@OLD_SQL_MODE */;
/*!40014 SET FOREIGN_KEY_CHECKS=@OLD_FOREIGN_KEY_CHECKS */;
/*!40014 SET UNIQUE_CHECKS=@OLD_UNIQUE_CHECKS */;
/*!40101 SET CHARACTER_SET_CLIENT=@OLD_CHARACTER_SET_CLIENT */;
/*!40101 SET CHARACTER_SET_RESULTS=@OLD_CHARACTER_SET_RESULTS */;
/*!40101 SET COLLATION_CONNECTION=@OLD_COLLATION_CONNECTION */;
/*!40111 SET SQL_NOTES=@OLD_SQL_NOTES */;

-- Dump completed on 2024-12-17 20:33:29
