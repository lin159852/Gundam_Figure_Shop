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
) ENGINE=InnoDB AUTO_INCREMENT=13 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `products`
--

LOCK TABLES `products` WRITE;
/*!40000 ALTER TABLE `products` DISABLE KEYS */;
INSERT INTO `products` VALUES (1,'BANDAI 組裝模型 PG 1/60 機動戰士鋼彈SEED Destiny ZGMF-X20A 攻擊自由鋼彈 豪華版',10000,3,'images/strikefreedom_01.png','精品','◆PG版1/60超大比例 豪華究極版 ◆全展高度可達50公分 ◆附多樣武器配件和展示支架 ◆多色金屬光澤鑽石貼紙 ◆全身可動關節多達30處','2024-12-01',40),(2,'BANDAI 組裝模型 MG 1/100 機動戰士鋼彈SEED Destiny ZGMF-X20A 攻擊自由鋼彈',1920,19,'images/strikefreedom_02.png','景品','◆MG版1/100比例 ◆全展高度30公分 ◆附武器配件、展示支架','2024-12-01',40),(3,'BANDAI 組裝模型 RG 1/144 機動戰士鋼彈SEED ZGMF-X10A 自由鋼彈',1000,50,'images/freedom_01.png','景品','◆RG版1/144比例 ◆全展高度20公分 ◆附展示支架','2024-12-18',43),(4,'BANDAI 組裝模型 MG 1/100 機動戰士鋼彈SEED ZGMF-X09A 正義鋼彈',1920,18,'images/justice_01.png','景品','◆MG版1/100比例 ◆全展高度30公分 ◆附武器配件、展示支架','2024-12-02',43),(5,'BANDAI 組裝模型 MG 1/100 機動戰士鋼彈SEED Destiny ZGMF-X19A 無限正義鋼彈',2000,20,'images/infinityjustice_01.png','景品','◆MG版1/100比例 ◆全展高度30公分 ◆附展示支架','2024-12-02',40),(6,'BANDAI 組裝模型 RG 1/144 機動戰士鋼彈SEED ZGMF-X09A 正義鋼彈',1000,50,'images/justice_02.png','景品','◆RG版1/144比例 ◆全展高度20公分 ◆附展示支架','2024-12-19',43),(7,'BANDAI 組裝模型 MG 1/100 機動戰士鋼彈SEED Destiny ZGMF-X56S 脈衝鋼彈',1800,12,'images/force_impulse.png','景品','','2024-12-30',40),(8,'BANDAI 組裝模型 MG 1/100 機動戰士鋼彈SEED GAT-X105 攻擊鋼彈',2000,16,'images/fly_strike.png','景品','','2024-12-30',20),(9,'BANDAI 現成模型 HG 1/144 機動戰士鋼彈SEED Destiny ZGMF-1000 薩克戰士',1000,39,'images/zaku_warrior.png','景品','','2025-01-02',20),(10,'BANDAI 組裝模型 MG 1/100 機動戰士鋼彈SEED MBF-P02 異端鋼彈',1920,15,'images/astray_red.png','景品','','2025-01-20',30),(11,'BANDAI 現成模型 HG 1/144 機動戰士鋼彈SEED GAT-01 攻擊刃',1000,11,'images/dagger.png','景品','','2025-01-20',40),(12,'BANDAI 現成模型 HG 1/144 機動戰士鋼彈SEED BuCUE 巴庫',1200,43,'images/bucue.png','景品','','2025-01-20',40);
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

-- Dump completed on 2025-01-23 17:16:29
