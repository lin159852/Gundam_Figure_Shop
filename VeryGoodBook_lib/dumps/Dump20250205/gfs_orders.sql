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
-- Table structure for table `orders`
--

DROP TABLE IF EXISTS `orders`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `orders` (
  `id` int NOT NULL AUTO_INCREMENT,
  `customer_id` char(10) NOT NULL,
  `trade_status` int NOT NULL DEFAULT '0',
  `created_date` date NOT NULL,
  `created_time` time NOT NULL,
  `payment_type` varchar(12) NOT NULL,
  `payment_fee` double NOT NULL,
  `payment_note` varchar(200) DEFAULT NULL,
  `shipping_type` varchar(12) NOT NULL,
  `shipping_fee` double NOT NULL,
  `shipping_note` varchar(200) DEFAULT NULL,
  `recipient_name` varchar(20) NOT NULL,
  `recipient_email` varchar(60) NOT NULL,
  `recipient_phone` varchar(20) NOT NULL,
  `shipping_address` varchar(200) NOT NULL,
  PRIMARY KEY (`id`),
  KEY `FKEY_orders_TO_customers_idx` (`customer_id`),
  CONSTRAINT `FKEY_orders_TO_customers` FOREIGN KEY (`customer_id`) REFERENCES `customers` (`id`)
) ENGINE=InnoDB AUTO_INCREMENT=23 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `orders`
--

LOCK TABLES `orders` WRITE;
/*!40000 ALTER TABLE `orders` DISABLE KEYS */;
INSERT INTO `orders` VALUES (1,'A123456789',0,'2025-01-16','19:44:59','ATM',0,NULL,'HOME',120,NULL,'王小明','test123@gmail.com','0987654321','台北市復興北路99號14F'),(2,'A123123123',0,'2025-01-17','16:34:02','ATM',0,NULL,'HOME',120,NULL,'張中華','test222@gmail.com','0987999999','台北市復興北路'),(3,'A123123123',0,'2025-01-17','18:10:41','ATM',0,NULL,'SHOP',0,NULL,'張中華','test222@gmail.com','0987999999','台北市復興北路'),(4,'A123456789',0,'2025-01-21','10:19:36','SHOP',0,NULL,'SHOP',0,NULL,'王小明','test123@gmail.com','0987654321','台北市復興北路99號14F'),(5,'A123456789',0,'2025-01-21','10:22:02','SHOP',0,NULL,'SHOP',0,NULL,'王小明','test123@gmail.com','0987654321','台北市復興北路99號14F'),(6,'A123456789',0,'2025-01-21','10:22:45','SHOP',0,NULL,'SHOP',0,NULL,'王小明','test123@gmail.com','0987654321','台北市復興北路99號14F'),(7,'A123456789',0,'2025-01-21','10:23:47','SHOP',0,NULL,'SHOP',0,NULL,'王小明','test123@gmail.com','0987654321','台北市復興北路99號14F'),(8,'A123456789',0,'2025-01-21','10:24:13','SHOP',0,NULL,'SHOP',0,NULL,'王小明','test123@gmail.com','0987654321','台北市復興北路99號14F'),(9,'A123456789',0,'2025-01-21','10:25:06','SHOP',0,NULL,'SHOP',0,NULL,'王小明','test123@gmail.com','0987654321','台北市復興北路99號14F'),(10,'A123456789',0,'2025-01-21','10:25:29','SHOP',0,NULL,'SHOP',0,NULL,'王小明','test123@gmail.com','0987654321','台北市復興北路99號14F'),(11,'A123456789',0,'2025-01-21','10:27:48','SHOP',0,NULL,'SHOP',0,NULL,'王小明','test123@gmail.com','0987654321','台北市復興北路99號14F'),(12,'A123456789',0,'2025-01-21','13:08:05','HOME',80,NULL,'HOME',120,NULL,'王小明賴清德','test123@gmail.com','0987654321','台北市凱德格蘭大道1號'),(13,'A123123123',0,'2025-02-04','18:51:38','CARD',0,NULL,'SHOP',0,NULL,'麥麥','test222@gmail.com','0987999999','台北市'),(14,'A123123123',0,'2025-02-04','19:08:27','ATM',0,NULL,'SHOP',0,NULL,'麥麥','test222@gmail.com','0987999999','台北市'),(15,'A123123123',0,'2025-02-05','12:05:18','STORE',0,NULL,'STORE',50,NULL,'麥麥','test222@gmail.com','0987999999','台北市'),(16,'A123123123',0,'2025-02-05','14:09:06','STORE',0,NULL,'STORE',50,NULL,'麥麥','test222@gmail.com','0987999999','全家慶城店,台北市松山區慶城街8號,店號:2710'),(17,'A123123123',0,'2025-02-05','15:10:10','CARD',0,NULL,'SHOP',0,NULL,'麥麥','test222@gmail.com','0987999999','台北市'),(18,'A123123123',0,'2025-02-05','16:01:05','CARD',0,NULL,'STORE',50,NULL,'麥麥','test222@gmail.com','0987999999','全家慶城店,台北市松山區慶城街8號,店號:2710'),(19,'A123123123',0,'2025-02-05','20:39:16','CARD',0,NULL,'STORE',50,NULL,'麥麥','test222@gmail.com','0987999999','全家慶城店,台北市松山區慶城街8號,店號:2710'),(20,'A123123123',0,'2025-02-05','20:40:51','CARD',0,NULL,'STORE',50,NULL,'麥麥','test222@gmail.com','0987999999','全家慶城店,台北市松山區慶城街8號,店號:2710'),(21,'A123123123',0,'2025-02-05','20:44:49','CARD',0,NULL,'STORE',50,NULL,'麥麥','test222@gmail.com','0987999999','全家慶城店,台北市松山區慶城街8號,店號:2710'),(22,'A123123123',0,'2025-02-05','20:46:00','CARD',0,NULL,'STORE',50,NULL,'麥麥','test222@gmail.com','0987999999','全家慶城店,台北市松山區慶城街8號,店號:2710');
/*!40000 ALTER TABLE `orders` ENABLE KEYS */;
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
