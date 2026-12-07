-- MySQL dump 10.13  Distrib 8.0.46, for Win64 (x86_64)
--
-- Host: localhost    Database: school_events
-- ------------------------------------------------------
-- Server version	8.0.46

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
-- Table structure for table `club`
--

DROP TABLE IF EXISTS `club`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `club` (
  `club_id` int NOT NULL AUTO_INCREMENT,
  `club_name` varchar(60) NOT NULL,
  `faculty_advisor` varchar(80) NOT NULL,
  `contact_email` varchar(100) NOT NULL,
  PRIMARY KEY (`club_id`),
  UNIQUE KEY `club_name` (`club_name`),
  UNIQUE KEY `contact_email` (`contact_email`)
) ENGINE=InnoDB AUTO_INCREMENT=5 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `club`
--

LOCK TABLES `club` WRITE;
/*!40000 ALTER TABLE `club` DISABLE KEYS */;
INSERT INTO `club` VALUES (1,'Coding Club','Mr. Arjun Menon','coding@school.edu'),(2,'Robotics Club','Ms. Divya Prasad','robotics@school.edu'),(3,'Quiz Club','Ms. Lakshmi Rao','quiz@school.edu'),(4,'Sports Committee','Mr. D. Suresh','sports@school.edu');
/*!40000 ALTER TABLE `club` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `event`
--

DROP TABLE IF EXISTS `event`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `event` (
  `event_id` int NOT NULL AUTO_INCREMENT,
  `title` varchar(100) NOT NULL,
  `description` varchar(500) DEFAULT NULL,
  `category` varchar(20) NOT NULL,
  `event_type` varchar(20) NOT NULL,
  `club_id` int NOT NULL,
  `status` varchar(10) NOT NULL DEFAULT 'Open',
  `registration_deadline` date NOT NULL,
  `max_participants` int NOT NULL,
  `fee` decimal(8,2) NOT NULL DEFAULT '0.00',
  `min_grade` tinyint NOT NULL,
  `max_grade` tinyint NOT NULL,
  `is_team_event` tinyint(1) NOT NULL DEFAULT '0',
  PRIMARY KEY (`event_id`),
  UNIQUE KEY `title` (`title`),
  KEY `fk_event_club` (`club_id`),
  CONSTRAINT `fk_event_club` FOREIGN KEY (`club_id`) REFERENCES `club` (`club_id`) ON DELETE RESTRICT,
  CONSTRAINT `chk_elig_range` CHECK (((`min_grade` between 1 and 12) and (`max_grade` between 1 and 12) and (`min_grade` <= `max_grade`))),
  CONSTRAINT `chk_event_category` CHECK ((`category` in (_utf8mb4'Technical',_utf8mb4'Cultural',_utf8mb4'Sports',_utf8mb4'Academic'))),
  CONSTRAINT `chk_event_fee` CHECK ((`fee` >= 0)),
  CONSTRAINT `chk_event_seats` CHECK ((`max_participants` > 0)),
  CONSTRAINT `chk_event_status` CHECK ((`status` in (_utf8mb4'Open',_utf8mb4'Closed',_utf8mb4'Completed',_utf8mb4'Cancelled'))),
  CONSTRAINT `chk_event_type` CHECK ((`event_type` in (_utf8mb4'Competition',_utf8mb4'Hackathon',_utf8mb4'Workshop',_utf8mb4'Guest Lecture',_utf8mb4'Performance')))
) ENGINE=InnoDB AUTO_INCREMENT=10 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `event`
--

LOCK TABLES `event` WRITE;
/*!40000 ALTER TABLE `event` DISABLE KEYS */;
INSERT INTO `event` VALUES (1,'Orientation Quiz','Welcome quiz for new students','Academic','Competition',3,'Completed','2026-09-30',50,0.00,6,12,0),(2,'Hackathon 2026','Two-day team hackathon','Technical','Hackathon',1,'Open','2026-11-05',60,200.00,9,12,1),(3,'Robo Race','Line-follower robot race','Technical','Competition',2,'Open','2026-11-10',100,150.00,6,12,1),(4,'Chess Tournament','Knockout chess tournament','Sports','Competition',4,'Open','2026-11-15',3,50.00,6,12,0),(5,'Annual Sports Meet','Track and field meet over two days','Sports','Competition',4,'Open','2026-11-25',250,0.00,1,12,0),(6,'Tech Talk: AI','Guest lecture on artificial intelligence','Academic','Guest Lecture',1,'Open','2026-12-05',120,0.00,9,12,0),(8,'Coding Contest','Coding Competition','Academic','Competition',3,'Open','2026-11-05',100,250.00,6,12,0);
/*!40000 ALTER TABLE `event` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `event_result`
--

DROP TABLE IF EXISTS `event_result`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `event_result` (
  `result_id` int NOT NULL AUTO_INCREMENT,
  `event_id` int NOT NULL,
  `registration_id` int NOT NULL,
  `position_no` tinyint NOT NULL,
  `prize_amount` decimal(8,2) NOT NULL DEFAULT '0.00',
  PRIMARY KEY (`result_id`),
  UNIQUE KEY `uq_res_position` (`event_id`,`position_no`),
  UNIQUE KEY `uq_res_winner` (`event_id`,`registration_id`),
  KEY `fk_res_reg` (`registration_id`),
  CONSTRAINT `fk_res_event` FOREIGN KEY (`event_id`) REFERENCES `event` (`event_id`) ON DELETE CASCADE,
  CONSTRAINT `fk_res_reg` FOREIGN KEY (`registration_id`) REFERENCES `registration` (`registration_id`) ON DELETE CASCADE,
  CONSTRAINT `chk_res_pos` CHECK ((`position_no` between 1 and 10)),
  CONSTRAINT `chk_res_prize` CHECK ((`prize_amount` >= 0))
) ENGINE=InnoDB AUTO_INCREMENT=3 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `event_result`
--

LOCK TABLES `event_result` WRITE;
/*!40000 ALTER TABLE `event_result` DISABLE KEYS */;
INSERT INTO `event_result` VALUES (1,1,1,1,500.00),(2,1,2,2,300.00);
/*!40000 ALTER TABLE `event_result` ENABLE KEYS */;
UNLOCK TABLES;
/*!50003 SET @saved_cs_client      = @@character_set_client */ ;
/*!50003 SET @saved_cs_results     = @@character_set_results */ ;
/*!50003 SET @saved_col_connection = @@collation_connection */ ;
/*!50003 SET character_set_client  = utf8mb4 */ ;
/*!50003 SET character_set_results = utf8mb4 */ ;
/*!50003 SET collation_connection  = utf8mb4_0900_ai_ci */ ;
/*!50003 SET @saved_sql_mode       = @@sql_mode */ ;
/*!50003 SET sql_mode              = 'ONLY_FULL_GROUP_BY,STRICT_TRANS_TABLES,NO_ZERO_IN_DATE,NO_ZERO_DATE,ERROR_FOR_DIVISION_BY_ZERO,NO_ENGINE_SUBSTITUTION' */ ;
DELIMITER ;;
/*!50003 CREATE*/ /*!50017 DEFINER=`root`@`localhost`*/ /*!50003 TRIGGER `trg_result_before_insert` BEFORE INSERT ON `event_result` FOR EACH ROW BEGIN
  DECLARE v_event INT;
  DECLARE v_status VARCHAR(10);
  SELECT event_id, status INTO v_event, v_status FROM registration WHERE registration_id = NEW.registration_id;
  IF v_event <> NEW.event_id OR v_status <> 'Registered' THEN
    SIGNAL SQLSTATE '45000' SET MESSAGE_TEXT = 'Winner is not registered for this event';
  END IF;
END */;;
DELIMITER ;
/*!50003 SET sql_mode              = @saved_sql_mode */ ;
/*!50003 SET character_set_client  = @saved_cs_client */ ;
/*!50003 SET character_set_results = @saved_cs_results */ ;
/*!50003 SET collation_connection  = @saved_col_connection */ ;

--
-- Table structure for table `event_session`
--

DROP TABLE IF EXISTS `event_session`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `event_session` (
  `session_id` int NOT NULL AUTO_INCREMENT,
  `event_id` int NOT NULL,
  `venue_id` int NOT NULL,
  `session_title` varchar(80) NOT NULL,
  `event_date` date NOT NULL,
  `start_time` time NOT NULL,
  `end_time` time NOT NULL,
  PRIMARY KEY (`session_id`),
  UNIQUE KEY `uq_venue_slot` (`venue_id`,`event_date`,`start_time`),
  KEY `fk_session_event` (`event_id`),
  CONSTRAINT `fk_session_event` FOREIGN KEY (`event_id`) REFERENCES `event` (`event_id`) ON DELETE CASCADE,
  CONSTRAINT `fk_session_venue` FOREIGN KEY (`venue_id`) REFERENCES `venue` (`venue_id`) ON DELETE RESTRICT,
  CONSTRAINT `chk_session_time` CHECK ((`end_time` > `start_time`))
) ENGINE=InnoDB AUTO_INCREMENT=10 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `event_session`
--

LOCK TABLES `event_session` WRITE;
/*!40000 ALTER TABLE `event_session` DISABLE KEYS */;
INSERT INTO `event_session` VALUES (1,1,2,'Quiz round','2026-10-05','10:00:00','11:30:00'),(2,2,1,'Hackathon day 1','2026-11-10','09:00:00','17:00:00'),(3,2,1,'Hackathon day 2','2026-11-11','09:00:00','13:00:00'),(4,2,2,'Final demos','2026-11-11','14:00:00','16:00:00'),(5,3,4,'Race day','2026-11-15','10:00:00','16:00:00'),(6,4,5,'Chess rounds','2026-11-20','09:30:00','15:00:00'),(7,5,4,'Sports meet day 1','2026-12-02','08:00:00','16:00:00'),(8,5,4,'Sports meet day 2','2026-12-03','08:00:00','14:00:00'),(9,6,3,'AI talk','2026-12-10','14:00:00','15:30:00');
/*!40000 ALTER TABLE `event_session` ENABLE KEYS */;
UNLOCK TABLES;
/*!50003 SET @saved_cs_client      = @@character_set_client */ ;
/*!50003 SET @saved_cs_results     = @@character_set_results */ ;
/*!50003 SET @saved_col_connection = @@collation_connection */ ;
/*!50003 SET character_set_client  = utf8mb4 */ ;
/*!50003 SET character_set_results = utf8mb4 */ ;
/*!50003 SET collation_connection  = utf8mb4_0900_ai_ci */ ;
/*!50003 SET @saved_sql_mode       = @@sql_mode */ ;
/*!50003 SET sql_mode              = 'ONLY_FULL_GROUP_BY,STRICT_TRANS_TABLES,NO_ZERO_IN_DATE,NO_ZERO_DATE,ERROR_FOR_DIVISION_BY_ZERO,NO_ENGINE_SUBSTITUTION' */ ;
DELIMITER ;;
/*!50003 CREATE*/ /*!50017 DEFINER=`root`@`localhost`*/ /*!50003 TRIGGER `trg_session_before_insert` BEFORE INSERT ON `event_session` FOR EACH ROW BEGIN
  DECLARE v_cap INT;
  DECLARE v_max INT;
  DECLARE v_clash INT;
  SELECT capacity INTO v_cap FROM venue WHERE venue_id = NEW.venue_id;
  SELECT max_participants INTO v_max FROM event WHERE event_id = NEW.event_id;
  IF v_max > v_cap THEN
    SIGNAL SQLSTATE '45000' SET MESSAGE_TEXT = 'max_participants exceeds venue capacity';
  END IF;
  SELECT COUNT(*) INTO v_clash
    FROM event_session s JOIN event e ON e.event_id = s.event_id
   WHERE s.venue_id = NEW.venue_id AND s.event_date = NEW.event_date
     AND e.status <> 'Cancelled'
     AND s.start_time < NEW.end_time AND s.end_time > NEW.start_time;
  IF v_clash > 0 THEN
    SIGNAL SQLSTATE '45000' SET MESSAGE_TEXT = 'Venue already booked for this time slot';
  END IF;
END */;;
DELIMITER ;
/*!50003 SET sql_mode              = @saved_sql_mode */ ;
/*!50003 SET character_set_client  = @saved_cs_client */ ;
/*!50003 SET character_set_results = @saved_cs_results */ ;
/*!50003 SET collation_connection  = @saved_col_connection */ ;

--
-- Table structure for table `event_staff`
--

DROP TABLE IF EXISTS `event_staff`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `event_staff` (
  `staff_id` int NOT NULL AUTO_INCREMENT,
  `event_id` int NOT NULL,
  `staff_name` varchar(80) NOT NULL,
  `staff_role` varchar(15) NOT NULL,
  PRIMARY KEY (`staff_id`),
  UNIQUE KEY `uq_event_staff` (`event_id`,`staff_name`,`staff_role`),
  CONSTRAINT `fk_staff_event` FOREIGN KEY (`event_id`) REFERENCES `event` (`event_id`) ON DELETE CASCADE,
  CONSTRAINT `chk_staff_role` CHECK ((`staff_role` in (_utf8mb4'Coordinator',_utf8mb4'Judge',_utf8mb4'Speaker',_utf8mb4'Volunteer')))
) ENGINE=InnoDB AUTO_INCREMENT=11 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `event_staff`
--

LOCK TABLES `event_staff` WRITE;
/*!40000 ALTER TABLE `event_staff` DISABLE KEYS */;
INSERT INTO `event_staff` VALUES (2,1,'Mr. S. Venkat','Judge'),(1,1,'Ms. Lakshmi Rao','Coordinator'),(4,2,'Dr. P. Nandini','Judge'),(3,2,'Mr. Arjun Menon','Coordinator'),(5,3,'Ms. Divya Prasad','Coordinator'),(6,4,'Mr. D. Suresh','Coordinator'),(7,4,'Ms. Farida Khan','Judge'),(8,5,'Mr. D. Suresh','Coordinator'),(9,6,'Dr. Anil Prakash','Speaker'),(10,6,'Mr. Arjun Menon','Coordinator');
/*!40000 ALTER TABLE `event_staff` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `feedback`
--

DROP TABLE IF EXISTS `feedback`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `feedback` (
  `feedback_id` int NOT NULL AUTO_INCREMENT,
  `registration_id` int NOT NULL,
  `rating` tinyint NOT NULL,
  `comments` varchar(300) DEFAULT NULL,
  `submitted_on` date NOT NULL,
  PRIMARY KEY (`feedback_id`),
  UNIQUE KEY `registration_id` (`registration_id`),
  CONSTRAINT `fk_fb_reg` FOREIGN KEY (`registration_id`) REFERENCES `registration` (`registration_id`) ON DELETE CASCADE,
  CONSTRAINT `chk_fb_rating` CHECK ((`rating` between 1 and 5))
) ENGINE=InnoDB AUTO_INCREMENT=7 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `feedback`
--

LOCK TABLES `feedback` WRITE;
/*!40000 ALTER TABLE `feedback` DISABLE KEYS */;
INSERT INTO `feedback` VALUES (1,1,5,'Well organised','2026-10-06'),(2,2,4,'Good questions','2026-10-06'),(3,3,4,'Enjoyed it','2026-10-06'),(4,18,1,'poor','2026-10-29'),(6,7,5,NULL,'2026-10-29');
/*!40000 ALTER TABLE `feedback` ENABLE KEYS */;
UNLOCK TABLES;
/*!50003 SET @saved_cs_client      = @@character_set_client */ ;
/*!50003 SET @saved_cs_results     = @@character_set_results */ ;
/*!50003 SET @saved_col_connection = @@collation_connection */ ;
/*!50003 SET character_set_client  = utf8mb4 */ ;
/*!50003 SET character_set_results = utf8mb4 */ ;
/*!50003 SET collation_connection  = utf8mb4_0900_ai_ci */ ;
/*!50003 SET @saved_sql_mode       = @@sql_mode */ ;
/*!50003 SET sql_mode              = 'ONLY_FULL_GROUP_BY,STRICT_TRANS_TABLES,NO_ZERO_IN_DATE,NO_ZERO_DATE,ERROR_FOR_DIVISION_BY_ZERO,NO_ENGINE_SUBSTITUTION' */ ;
DELIMITER ;;
/*!50003 CREATE*/ /*!50017 DEFINER=`root`@`localhost`*/ /*!50003 TRIGGER `trg_feedback_before_insert` BEFORE INSERT ON `feedback` FOR EACH ROW BEGIN
  DECLARE v_att DATE;
  SELECT attended_on INTO v_att FROM registration WHERE registration_id = NEW.registration_id;
  IF v_att IS NULL THEN
    SIGNAL SQLSTATE '45000' SET MESSAGE_TEXT = 'Feedback allowed only after attending the event';
  END IF;
END */;;
DELIMITER ;
/*!50003 SET sql_mode              = @saved_sql_mode */ ;
/*!50003 SET character_set_client  = @saved_cs_client */ ;
/*!50003 SET character_set_results = @saved_cs_results */ ;
/*!50003 SET collation_connection  = @saved_col_connection */ ;

--
-- Table structure for table `registration`
--

DROP TABLE IF EXISTS `registration`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `registration` (
  `registration_id` int NOT NULL AUTO_INCREMENT,
  `student_id` int NOT NULL,
  `event_id` int NOT NULL,
  `team_id` int DEFAULT NULL,
  `registration_date` date NOT NULL,
  `status` varchar(10) NOT NULL DEFAULT 'Registered',
  `amount_paid` decimal(8,2) DEFAULT NULL,
  `payment_mode` varchar(10) DEFAULT NULL,
  `payment_date` date DEFAULT NULL,
  `attended_on` date DEFAULT NULL,
  PRIMARY KEY (`registration_id`),
  UNIQUE KEY `uq_student_event` (`student_id`,`event_id`),
  UNIQUE KEY `uq_reg_event` (`registration_id`,`event_id`),
  KEY `fk_reg_event` (`event_id`),
  KEY `fk_reg_team` (`team_id`,`event_id`),
  CONSTRAINT `fk_reg_event` FOREIGN KEY (`event_id`) REFERENCES `event` (`event_id`) ON DELETE CASCADE,
  CONSTRAINT `fk_reg_student` FOREIGN KEY (`student_id`) REFERENCES `student` (`student_id`) ON DELETE RESTRICT,
  CONSTRAINT `fk_reg_team` FOREIGN KEY (`team_id`, `event_id`) REFERENCES `team` (`team_id`, `event_id`) ON DELETE RESTRICT,
  CONSTRAINT `chk_reg_payment` CHECK ((((`amount_paid` is null) and (`payment_mode` is null) and (`payment_date` is null)) or ((`amount_paid` is not null) and (`amount_paid` >= 0) and (`payment_mode` in (_utf8mb4'Cash',_utf8mb4'UPI',_utf8mb4'Card')) and (`payment_date` is not null)))),
  CONSTRAINT `chk_reg_status` CHECK ((`status` in (_utf8mb4'Registered',_utf8mb4'Waitlisted',_utf8mb4'Cancelled',_utf8mb4'Attended',_utf8mb4'Absent')))
) ENGINE=InnoDB AUTO_INCREMENT=19 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `registration`
--

LOCK TABLES `registration` WRITE;
/*!40000 ALTER TABLE `registration` DISABLE KEYS */;
INSERT INTO `registration` VALUES (1,1,1,NULL,'2026-09-25','Registered',NULL,NULL,NULL,'2026-10-05'),(2,2,1,NULL,'2026-09-25','Registered',NULL,NULL,NULL,'2026-10-05'),(3,3,1,NULL,'2026-09-26','Registered',NULL,NULL,NULL,'2026-10-05'),(4,4,2,1,'2026-10-10','Registered',200.00,'UPI','2026-10-10',NULL),(5,5,2,1,'2026-10-10','Registered',200.00,'Cash','2026-10-10',NULL),(6,6,2,1,'2026-10-11','Registered',200.00,'Card','2026-10-11',NULL),(7,4,4,NULL,'2026-10-11','Attended',50.00,'Cash','2026-10-11','2026-10-29'),(8,5,3,2,'2026-10-12','Attended',150.00,'UPI','2026-10-12','2026-10-29'),(9,6,3,2,'2026-10-12','Registered',NULL,NULL,NULL,NULL),(10,5,4,NULL,'2026-10-12','Registered',NULL,NULL,NULL,NULL),(11,7,4,NULL,'2026-10-12','Registered',NULL,NULL,NULL,NULL),(12,7,3,2,'2026-10-13','Registered',NULL,NULL,NULL,NULL),(13,8,4,NULL,'2026-10-13','Waitlisted',NULL,NULL,NULL,NULL),(14,1,5,NULL,'2026-10-14','Registered',NULL,NULL,NULL,NULL),(15,2,5,NULL,'2026-10-14','Registered',NULL,NULL,NULL,NULL),(16,5,5,NULL,'2026-10-15','Registered',NULL,NULL,NULL,NULL),(17,8,5,NULL,'2026-10-15','Registered',NULL,NULL,NULL,NULL),(18,9,6,NULL,'2026-10-29','Attended',100.00,'Cash','2026-10-29','2026-10-29');
/*!40000 ALTER TABLE `registration` ENABLE KEYS */;
UNLOCK TABLES;
/*!50003 SET @saved_cs_client      = @@character_set_client */ ;
/*!50003 SET @saved_cs_results     = @@character_set_results */ ;
/*!50003 SET @saved_col_connection = @@collation_connection */ ;
/*!50003 SET character_set_client  = utf8mb4 */ ;
/*!50003 SET character_set_results = utf8mb4 */ ;
/*!50003 SET collation_connection  = utf8mb4_0900_ai_ci */ ;
/*!50003 SET @saved_sql_mode       = @@sql_mode */ ;
/*!50003 SET sql_mode              = 'ONLY_FULL_GROUP_BY,STRICT_TRANS_TABLES,NO_ZERO_IN_DATE,NO_ZERO_DATE,ERROR_FOR_DIVISION_BY_ZERO,NO_ENGINE_SUBSTITUTION' */ ;
DELIMITER ;;
/*!50003 CREATE*/ /*!50017 DEFINER=`root`@`localhost`*/ /*!50003 TRIGGER `trg_reg_before_insert` BEFORE INSERT ON `registration` FOR EACH ROW BEGIN
  DECLARE v_status VARCHAR(10);
  DECLARE v_deadline DATE;
  DECLARE v_min TINYINT;
  DECLARE v_max TINYINT;
  DECLARE v_seats INT;
  DECLARE v_taken INT;
  DECLARE v_grade TINYINT;
  SELECT status, registration_deadline, min_grade, max_grade, max_participants
    INTO v_status, v_deadline, v_min, v_max, v_seats
    FROM event WHERE event_id = NEW.event_id;
  SELECT grade INTO v_grade FROM student WHERE student_id = NEW.student_id;
  IF v_status <> 'Open' THEN
    SIGNAL SQLSTATE '45000' SET MESSAGE_TEXT = 'Event is not open for registration';
  END IF;
  IF NEW.registration_date > v_deadline THEN
    SIGNAL SQLSTATE '45000' SET MESSAGE_TEXT = 'Registration deadline has passed';
  END IF;
  IF v_grade < v_min OR v_grade > v_max THEN
    SIGNAL SQLSTATE '45000' SET MESSAGE_TEXT = 'Student grade is outside the allowed range for this event';
  END IF;
  SELECT COUNT(*) INTO v_taken FROM registration
   WHERE event_id = NEW.event_id AND status = 'Registered';
  IF v_taken >= v_seats THEN
    SET NEW.status = 'Waitlisted';
  ELSE
    SET NEW.status = 'Registered';
  END IF;
END */;;
DELIMITER ;
/*!50003 SET sql_mode              = @saved_sql_mode */ ;
/*!50003 SET character_set_client  = @saved_cs_client */ ;
/*!50003 SET character_set_results = @saved_cs_results */ ;
/*!50003 SET collation_connection  = @saved_col_connection */ ;
/*!50003 SET @saved_cs_client      = @@character_set_client */ ;
/*!50003 SET @saved_cs_results     = @@character_set_results */ ;
/*!50003 SET @saved_col_connection = @@collation_connection */ ;
/*!50003 SET character_set_client  = utf8mb4 */ ;
/*!50003 SET character_set_results = utf8mb4 */ ;
/*!50003 SET collation_connection  = utf8mb4_0900_ai_ci */ ;
/*!50003 SET @saved_sql_mode       = @@sql_mode */ ;
/*!50003 SET sql_mode              = 'ONLY_FULL_GROUP_BY,STRICT_TRANS_TABLES,NO_ZERO_IN_DATE,NO_ZERO_DATE,ERROR_FOR_DIVISION_BY_ZERO,NO_ENGINE_SUBSTITUTION' */ ;
DELIMITER ;;
/*!50003 CREATE*/ /*!50017 DEFINER=`root`@`localhost`*/ /*!50003 TRIGGER `trg_reg_before_update` BEFORE UPDATE ON `registration` FOR EACH ROW BEGIN
    IF NEW.attended_on IS NOT NULL
       AND NEW.status NOT IN ('Registered', 'Attended') THEN
        SIGNAL SQLSTATE '45000'
        SET MESSAGE_TEXT =
        'Only registered students can be marked present';
    END IF;
END */;;
DELIMITER ;
/*!50003 SET sql_mode              = @saved_sql_mode */ ;
/*!50003 SET character_set_client  = @saved_cs_client */ ;
/*!50003 SET character_set_results = @saved_cs_results */ ;
/*!50003 SET collation_connection  = @saved_col_connection */ ;

--
-- Table structure for table `student`
--

DROP TABLE IF EXISTS `student`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `student` (
  `student_id` int NOT NULL AUTO_INCREMENT,
  `reg_no` varchar(15) NOT NULL,
  `first_name` varchar(50) NOT NULL,
  `last_name` varchar(50) NOT NULL,
  `email` varchar(100) NOT NULL,
  `phone` char(10) DEFAULT NULL,
  `grade` tinyint NOT NULL,
  `section` char(1) NOT NULL,
  PRIMARY KEY (`student_id`),
  UNIQUE KEY `reg_no` (`reg_no`),
  UNIQUE KEY `email` (`email`),
  CONSTRAINT `chk_student_grade` CHECK ((`grade` between 1 and 12)),
  CONSTRAINT `chk_student_phone` CHECK (((`phone` is null) or regexp_like(`phone`,_utf8mb4'^[0-9]{10}$')))
) ENGINE=InnoDB AUTO_INCREMENT=12 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `student`
--

LOCK TABLES `student` WRITE;
/*!40000 ALTER TABLE `student` DISABLE KEYS */;
INSERT INTO `student` VALUES (1,'SCH2026001','Aarav','Nair','aarav.nair@school.edu','9876500001',8,'A'),(2,'SCH2026002','Diya','Sharma','diya.sharma@school.edu','9876500002',8,'B'),(3,'SCH2026003','Rohan','Mehta','rohan.mehta@school.edu','9876500003',6,'A'),(4,'SCH2026004','Meera','Krishnan','meera.krishnan@school.edu','9876500004',9,'A'),(5,'SCH2026005','Karthik','Reddy','karthik.reddy@school.edu','9876500005',10,'A'),(6,'SCH2026006','Ananya','Iyer','ananya.iyer@school.edu','9876500006',11,'A'),(7,'SCH2026007','Vikram','Singh','vikram.singh@school.edu','9876500007',12,'A'),(8,'SCH2026008','Sneha','Joshi','sneha.joshi@school.edu','9876500008',10,'B'),(9,'25BCE0173','Rahul','Sharma','rahul@gmail.com','9876543210',10,'A');
/*!40000 ALTER TABLE `student` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `team`
--

DROP TABLE IF EXISTS `team`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `team` (
  `team_id` int NOT NULL AUTO_INCREMENT,
  `event_id` int NOT NULL,
  `team_name` varchar(60) NOT NULL,
  `leader_id` int NOT NULL,
  PRIMARY KEY (`team_id`),
  UNIQUE KEY `uq_team_name` (`event_id`,`team_name`),
  UNIQUE KEY `uq_team_event` (`team_id`,`event_id`),
  KEY `fk_team_leader` (`leader_id`),
  CONSTRAINT `fk_team_event` FOREIGN KEY (`event_id`) REFERENCES `event` (`event_id`) ON DELETE CASCADE,
  CONSTRAINT `fk_team_leader` FOREIGN KEY (`leader_id`) REFERENCES `student` (`student_id`) ON DELETE RESTRICT
) ENGINE=InnoDB AUTO_INCREMENT=3 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `team`
--

LOCK TABLES `team` WRITE;
/*!40000 ALTER TABLE `team` DISABLE KEYS */;
INSERT INTO `team` VALUES (1,2,'Byte Force',5),(2,3,'Circuit Breakers',7);
/*!40000 ALTER TABLE `team` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `venue`
--

DROP TABLE IF EXISTS `venue`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `venue` (
  `venue_id` int NOT NULL AUTO_INCREMENT,
  `venue_name` varchar(60) NOT NULL,
  `building` varchar(60) NOT NULL,
  `capacity` int NOT NULL,
  PRIMARY KEY (`venue_id`),
  UNIQUE KEY `venue_name` (`venue_name`),
  CONSTRAINT `chk_venue_capacity` CHECK ((`capacity` > 0))
) ENGINE=InnoDB AUTO_INCREMENT=6 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `venue`
--

LOCK TABLES `venue` WRITE;
/*!40000 ALTER TABLE `venue` DISABLE KEYS */;
INSERT INTO `venue` VALUES (1,'Computer Lab 3','Science Block',60),(2,'Seminar Hall','Admin Block',150),(3,'Main Auditorium','Main Block',500),(4,'Sports Ground','Sports Complex',1000),(5,'Indoor Games Hall','Sports Complex',40);
/*!40000 ALTER TABLE `venue` ENABLE KEYS */;
UNLOCK TABLES;
/*!40103 SET TIME_ZONE=@OLD_TIME_ZONE */;

/*!40101 SET SQL_MODE=@OLD_SQL_MODE */;
/*!40014 SET FOREIGN_KEY_CHECKS=@OLD_FOREIGN_KEY_CHECKS */;
/*!40014 SET UNIQUE_CHECKS=@OLD_UNIQUE_CHECKS */;
/*!40101 SET CHARACTER_SET_CLIENT=@OLD_CHARACTER_SET_CLIENT */;
/*!40101 SET CHARACTER_SET_RESULTS=@OLD_CHARACTER_SET_RESULTS */;
/*!40101 SET COLLATION_CONNECTION=@OLD_COLLATION_CONNECTION */;
/*!40111 SET SQL_NOTES=@OLD_SQL_NOTES */;

-- Dump completed on 2026-12-07 20:32:52
