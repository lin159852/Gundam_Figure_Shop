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
-- Temporary view structure for view `product_detail_view`
--

DROP TABLE IF EXISTS `product_detail_view`;
/*!50001 DROP VIEW IF EXISTS `product_detail_view`*/;
SET @saved_cs_client     = @@character_set_client;
/*!50503 SET character_set_client = utf8mb4 */;
/*!50001 CREATE VIEW `product_detail_view` AS SELECT 
 1 AS `id`,
 1 AS `name`,
 1 AS `spec_name`,
 1 AS `color_spec_name`,
 1 AS `color_list`,
 1 AS `color_count`,
 1 AS `unit_price`,
 1 AS `stock`,
 1 AS `color_total_stock`,
 1 AS `spec_stock`,
 1 AS `photo_url`,
 1 AS `category`,
 1 AS `description`,
 1 AS `release_date`,
 1 AS `discount`,
 1 AS `product_id`,
 1 AS `icon_url`,
 1 AS `spec_photo`,
 1 AS `ordinal`*/;
SET character_set_client = @saved_cs_client;

--
-- Temporary view structure for view `products_view`
--

DROP TABLE IF EXISTS `products_view`;
/*!50001 DROP VIEW IF EXISTS `products_view`*/;
SET @saved_cs_client     = @@character_set_client;
/*!50503 SET character_set_client = utf8mb4 */;
/*!50001 CREATE VIEW `products_view` AS SELECT 
 1 AS `id`,
 1 AS `product_id`,
 1 AS `name`,
 1 AS `unit_price`,
 1 AS `p_stock`,
 1 AS `spec_stock`,
 1 AS `stock`,
 1 AS `spec_name_list`,
 1 AS `photo_url`,
 1 AS `category`,
 1 AS `description`,
 1 AS `release_date`,
 1 AS `discount`*/;
SET character_set_client = @saved_cs_client;

--
-- Final view structure for view `product_detail_view`
--

/*!50001 DROP VIEW IF EXISTS `product_detail_view`*/;
/*!50001 SET @saved_cs_client          = @@character_set_client */;
/*!50001 SET @saved_cs_results         = @@character_set_results */;
/*!50001 SET @saved_col_connection     = @@collation_connection */;
/*!50001 SET character_set_client      = utf8mb4 */;
/*!50001 SET character_set_results     = utf8mb4 */;
/*!50001 SET collation_connection      = utf8mb4_0900_ai_ci */;
/*!50001 CREATE ALGORITHM=UNDEFINED */
/*!50013 DEFINER=`root`@`localhost` SQL SECURITY DEFINER */
/*!50001 VIEW `product_detail_view` AS select `products`.`id` AS `id`,`products`.`name` AS `name`,`product_specs`.`spec_name` AS `spec_name`,max(`product_specs_colors`.`spec_name`) AS `color_spec_name`,group_concat(`product_specs_colors`.`color_name` separator ',') AS `color_list`,count(`product_specs_colors`.`color_name`) AS `color_count`,`products`.`unit_price` AS `unit_price`,`products`.`stock` AS `stock`,sum(`product_specs_colors`.`spec_color_stock`) AS `color_total_stock`,ifnull(sum(`product_specs_colors`.`spec_color_stock`),`product_specs`.`spec_stock`) AS `spec_stock`,`products`.`photo_url` AS `photo_url`,`products`.`category` AS `category`,`products`.`description` AS `description`,`products`.`release_date` AS `release_date`,`products`.`discount` AS `discount`,`product_specs`.`product_id` AS `product_id`,`product_specs`.`icon_url` AS `icon_url`,`product_specs`.`photo_url` AS `spec_photo`,`product_specs`.`ordinal` AS `ordinal` from ((`products` left join `product_specs` on((`products`.`id` = `product_specs`.`product_id`))) left join `product_specs_colors` on(((`products`.`id` = `product_specs_colors`.`product_id`) and ((`product_specs`.`spec_name` = `product_specs_colors`.`spec_name`) or (`product_specs`.`spec_name` is null))))) group by `products`.`id`,`product_specs`.`spec_name` */;
/*!50001 SET character_set_client      = @saved_cs_client */;
/*!50001 SET character_set_results     = @saved_cs_results */;
/*!50001 SET collation_connection      = @saved_col_connection */;

--
-- Final view structure for view `products_view`
--

/*!50001 DROP VIEW IF EXISTS `products_view`*/;
/*!50001 SET @saved_cs_client          = @@character_set_client */;
/*!50001 SET @saved_cs_results         = @@character_set_results */;
/*!50001 SET @saved_col_connection     = @@collation_connection */;
/*!50001 SET character_set_client      = utf8mb4 */;
/*!50001 SET character_set_results     = utf8mb4 */;
/*!50001 SET collation_connection      = utf8mb4_0900_ai_ci */;
/*!50001 CREATE ALGORITHM=UNDEFINED */
/*!50013 DEFINER=`root`@`localhost` SQL SECURITY DEFINER */
/*!50001 VIEW `products_view` AS select `products`.`id` AS `id`,`product_specs`.`product_id` AS `product_id`,`products`.`name` AS `name`,`products`.`unit_price` AS `unit_price`,`products`.`stock` AS `p_stock`,sum(`product_specs`.`spec_stock`) AS `spec_stock`,ifnull(sum(`product_specs`.`spec_stock`),`products`.`stock`) AS `stock`,group_concat(`product_specs`.`spec_name` order by `product_specs`.`ordinal` ASC,`product_specs`.`spec_name` ASC separator ',') AS `spec_name_list`,`products`.`photo_url` AS `photo_url`,`products`.`category` AS `category`,`products`.`description` AS `description`,`products`.`release_date` AS `release_date`,`products`.`discount` AS `discount` from (`products` left join `product_specs` on((`products`.`id` = `product_specs`.`product_id`))) group by `products`.`id` */;
/*!50001 SET character_set_client      = @saved_cs_client */;
/*!50001 SET character_set_results     = @saved_cs_results */;
/*!50001 SET collation_connection      = @saved_col_connection */;
/*!40103 SET TIME_ZONE=@OLD_TIME_ZONE */;

/*!40101 SET SQL_MODE=@OLD_SQL_MODE */;
/*!40014 SET FOREIGN_KEY_CHECKS=@OLD_FOREIGN_KEY_CHECKS */;
/*!40014 SET UNIQUE_CHECKS=@OLD_UNIQUE_CHECKS */;
/*!40101 SET CHARACTER_SET_CLIENT=@OLD_CHARACTER_SET_CLIENT */;
/*!40101 SET CHARACTER_SET_RESULTS=@OLD_CHARACTER_SET_RESULTS */;
/*!40101 SET COLLATION_CONNECTION=@OLD_COLLATION_CONNECTION */;
/*!40111 SET SQL_NOTES=@OLD_SQL_NOTES */;

-- Dump completed on 2025-01-23 17:16:29
