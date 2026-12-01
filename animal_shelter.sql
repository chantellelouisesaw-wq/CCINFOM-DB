CREATE DATABASE  IF NOT EXISTS `animal_shelter`;
USE `animal_shelter`;

DROP TABLE IF EXISTS `animal_information`;
CREATE TABLE `animal_information` (
	`animal_ID` INT(12) AUTO_INCREMENT PRIMARY KEY NOT NULL,
	`name` varchar(256) NOT NULL,
    `date_registry` DATE NOT NULL,
    `branch` varchar(256) NOT NULL,
    `status` ENUM('Alive', 'Deceased') DEFAULT 'Alive',
    `age` int(3) DEFAULT NULL,
    `diet` varchar(256) DEFAULT NULL,
    `species` varchar(256) DEFAULT NULL,
    `breed` varchar(256) DEFAULT NULL,
	`skin_color` varchar(256) DEFAULT NULL,
    `eye_color` varchar(256) DEFAULT NULL
) ENGINE=InnoDB DEFAULT CHARSET=latin1;

LOCK TABLES `animal_information` WRITE;

INSERT INTO `animal_information`(name, date_registry, branch, status,age, diet, species, breed, skin_color, eye_color) 
VALUES 	('APPLE', '2026-01-31', "Cavite",'Alive',  20, "Normal", "Turtle", "idk man", "idk man", "idk man"),
		('BANANA','2026-02-28' ,"Cavite",'Alive', 10, "Normal", "Dog", "idk man", "idk man", "idk man"),
		('MANGO','2026-03-30',"Manila", 'Deceased', 10, "Normal", "Cat", "idk man", "idk man", "idk man"),
		('TOMATO','2026-04-30',"Manila", 'Deceased', 20, "Normal", "Turtle", "idk man", "idk man", "idk man");
UNLOCK TABLES;

DROP TABLE IF EXISTS `animal_medical_treatment`;
CREATE TABLE `animal_medical_treatment` (
	`medicalrecord_ID` INT(12) AUTO_INCREMENT PRIMARY KEY NOT NULL,
    `animal_ID` int(12) NOT NULL,
    `medicalcondition_ID` int(12) NOT NULL,
	`medication_name` varchar(256) NOT NULL,
    `date_treatment` DATE NOT NULL,
    `treatment_category` ENUM('Vaccine', 'Operations', 'Medication', 'Lab Test') DEFAULT 'Medication',
    `treatment_type` ENUM('Routine', 'Diagnostic', 'Emergency') DEFAULT 'Diagnostic',
    `status`ENUM('On-going', 'Pending', 'Completed') DEFAULT 'On-going'
) ENGINE=InnoDB DEFAULT CHARSET=latin1;

DROP TABLE IF EXISTS `animal_medical_condition`;
CREATE TABLE `animal_medical_condition` (
	`animal_ID` int(12) NOT NULL,
	`medicalcondtion_ID` INT(12) AUTO_INCREMENT PRIMARY KEY NOT NULL,
    `medicalrecord_ID` int(12) NOT NULL,
	`condition_name` varchar(256) UNIQUE NOT NULL,
    `condition_classification` ENUM('Chronic', 'Acute') DEFAULT 'Acute',
    `condition_state` ENUM('Active', 'Resolved') DEFAULT 'Active',
    `start_date` DATE NOT NULL,
    `end_date` DATE DEFAULT NULL
) ENGINE=InnoDB DEFAULT CHARSET=latin1;

DROP TABLE IF EXISTS `volunteers`;
CREATE TABLE `volunteers` (
    `volunteer_ID` INT(12) AUTO_INCREMENT PRIMARY KEY NOT NULL,
	`volunteer_name` varchar(256) UNIQUE NOT NULL,
    `role` varchar(256) NOT NULL
) ENGINE=InnoDB DEFAULT CHARSET=latin1;

DROP TABLE IF EXISTS `volunteer_shift`;
CREATE TABLE `volunteer_shift` (
	`shift_ID` INT(12) PRIMARY KEY AUTO_INCREMENT NOT NULL,
    `volunteer_ID` int(12) NOT NULL,
    `branch` varchar(256) NOT NULL,
    `date` DATE NOT NULL,
    CONSTRAINT vs_pair UNIQUE (volunteer_ID, date)
) ENGINE=InnoDB DEFAULT CHARSET=latin1;

DROP TABLE IF EXISTS `adoptions`;
CREATE TABLE `adoptions` (
	`adoption_ID` int(12) PRIMARY KEY AUTO_INCREMENT NOT NULL,
	`adopter_name` varchar(256) NOT NULL,
	`age` int(3) DEFAULT NULL,
    `city` varchar(256) NOT NULL,
    `barangay` varchar(256) NOT NULL,
    `phone_number` int(12) DEFAULT NULL,
    `animal_ID` int(11) UNIQUE DEFAULT NULL,
    `email` varchar(256) NOT NULL,
	`date_adopted` DATE NOT NULL,
    `status`ENUM('On-going', 'Pending', 'Completed') DEFAULT 'Pending'
) ENGINE=InnoDB DEFAULT CHARSET=latin1;

DROP TABLE IF EXISTS `donations`;
CREATE TABLE `donations` (
	`reference_number` int(12)PRIMARY KEY AUTO_INCREMENT NOT NULL,
    `item_ID` int(12) NOT NULL,
	`donor_name` varchar(256) NOT NULL,
    `branch` varchar(256) NOT NULL,
    `donation_type`ENUM('Cash', 'In-kind') DEFAULT 'In-kind',
    `cash_amount` int(6) NOT NULL,
    `in_kind_quantity` int(6) NOT NULL,
    `date_received` DATE NOT NULL
) ENGINE=InnoDB DEFAULT CHARSET=latin1;

DROP TABLE IF EXISTS `supplies_inventory`;
CREATE TABLE `supplies_inventory` (
	`item_ID` int(12) PRIMARY KEY  AUTO_INCREMENT NOT NULL,
	`item_name` varchar(256) NOT NULL ,
    `item_type` ENUM('Usage', 'Restock') NOT NULL,
    `category`ENUM('Medicine', 'Food', 'Cash') DEFAULT 'Cash',
    `quantity` int(6) NOT NULL,
    `record_date` DATE NOT NULL
) ENGINE=InnoDB DEFAULT CHARSET=latin1;



