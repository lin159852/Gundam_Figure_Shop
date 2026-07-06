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
-- Table structure for table `product_specs_colors`
--

DROP TABLE IF EXISTS `product_specs_colors`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `product_specs_colors` (
  `product_id` int NOT NULL,
  `spec_name` varchar(10) NOT NULL DEFAULT '',
  `color_name` varchar(10) NOT NULL DEFAULT '',
  `spec_color_stock` int NOT NULL,
  `photo_url` varchar(250) NOT NULL DEFAULT '',
  `list_price` double NOT NULL,
  `ordinal` int NOT NULL DEFAULT '0',
  PRIMARY KEY (`product_id`,`spec_name`,`color_name`),
  CONSTRAINT `FKey_product_specs_colors_TO_products` FOREIGN KEY (`product_id`) REFERENCES `products` (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `product_specs_colors`
--

LOCK TABLES `product_specs_colors` WRITE;
/*!40000 ALTER TABLE `product_specs_colors` DISABLE KEYS */;
INSERT INTO `product_specs_colors` VALUES (9,'一般型','白',12,'',1200,2),(9,'一般型','綠',13,'',1000,1),(9,'特殊型','白',8,'',1500,2),(9,'特殊型','紅',7,'',1500,3),(9,'特殊型','綠',9,'',1500,1),(9,'隊長機','橘',6,'',1800,1),(9,'隊長機','藍',5,'',1800,2),(10,'','紅',7,'',1920,1),(10,'','藍',8,'',1920,2),(11,'','藍',6,'',1000,1),(11,'','黑',5,'',1000,2),(12,'一般型','藍',20,'',1200,1),(12,'一般型','黑',10,'',1200,2),(12,'特殊型','橘',10,'',1400,1),(12,'特殊型','紅',7,'',1400,2);
/*!40000 ALTER TABLE `product_specs_colors` ENABLE KEYS */;
UNLOCK TABLES;
/*!40103 SET TIME_ZONE=@OLD_TIME_ZONE */;

/*!40101 SET SQL_MODE=@OLD_SQL_MODE */;
/*!40014 SET FOREIGN_KEY_CHECKS=@OLD_FOREIGN_KEY_CHECKS */;
/*!40014 SET UNIQUE_CHECKS=@OLD_UNIQUE_CHECKS */;
/*!40101 SET CHARACTER_SET_CLIENT=@OLD_CHARACTER_SET_CLIENT */;
/*!40101 SET CHARACTER_SET_RESULTS=@OLD_CHARACTER_SET_RESULTS */;
/*!40101 SET COLLATION_CONNECTION=@OLD_COLLATION_CONNECTION */;
/*!40111 SET SQL_NOTES=@OLD_SQL_NOTES */;

-- Dump completed on 2025-02-05 20:47:34
