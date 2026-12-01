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

INSERT INTO `animal_information`(name, date_registry, branch, status, age, diet, species, breed, skin_color, eye_color) 
VALUES 	('APPLE', '2026-01-31', "Cavite",'Alive',  20, "Normal", "Turtle", "Sea", "Green", "Brown"),
		('BANANA','2026-02-28' ,"Cavite",'Alive', 10, "Normal", "Dog", "Golden Retriver", "Golden", "Brown"),
		('SEAN','2026-03-30',"Manila", 'Deceased', 10, "Normal", "Cat", "Calico", "White", "Heterochromic"),
		('TOMATO','2026-04-30',"Manila", 'Deceased', 20, "Normal", "Turtle", "Galapagos", "Brown", "Black");
        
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


LOCK TABLES `animal_medical_treatment` WRITE;

INSERT INTO `animal_medical_treatment`(animal_ID, medicalcondition_ID, medication_name, date_treatment, treatment_category, treatment_type, status) 
VALUES 	('3','1', "Rabies Vaccine", '2026-01-31', "Vaccine", "Routine", "Completed"),
		('1','2', "Wound Cleaning", '2026-02-28' , "Operations", "Emergency", "Pending"),
		('3','3', "Antifungal Cream", '2026-03-30', "Medication", "Diagnostic", "On-going"),
		('2','4', "X-ray Examination", '2026-04-30', "Lab Test", "Diagnostic", "Pending");
        
UNLOCK TABLES;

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
LOCK TABLES `animal_medical_condition` WRITE;
INSERT INTO `animal_medical_condition`(`animal_ID`, `medicalrecord_ID`, `condition_name`, `condition_classification`, `condition_state`, `start_date`, `end_date`)
VALUES
	(1, 1, 'Shell Rot', 'Acute', 'Resolved', '2026-02-05', '2026-02-20'),
	(2, 2, 'Hip Dysplasia', 'Chronic', 'Active', '2026-03-05', NULL),
	(3, 3, 'Feline Respiratory Infection', 'Acute', 'Resolved', '2026-04-05', '2026-04-15'),
	(4, 4, 'Metabolic Bone Disease', 'Chronic', 'Active', '2026-05-05', NULL);
    UNLOCK TABLES;

DROP TABLE IF EXISTS `volunteers`;
CREATE TABLE `volunteers` (
    `volunteer_ID` INT(12) AUTO_INCREMENT PRIMARY KEY NOT NULL,
	`volunteer_name` varchar(256) UNIQUE NOT NULL,
    `role` varchar(256) NOT NULL
) ENGINE=InnoDB DEFAULT CHARSET=latin1;

LOCK TABLES `volunteers` WRITE;
INSERT INTO `volunteers`(volunteer_name, role) 
VALUES 	( "Iris Salvador", "Caretaker"),
		( "Chantelle Saw", "Caretaker"),
		( "Lance Nañola ", "Trainer"),
		( "Hannah Cheng", "Trainer");
        
UNLOCK TABLES;


DROP TABLE IF EXISTS `volunteer_shift`;
CREATE TABLE `volunteer_shift` (
	`shift_ID` INT(12) PRIMARY KEY AUTO_INCREMENT NOT NULL,
    `volunteer_ID` int(12) NOT NULL,
    `branch` varchar(256) NOT NULL,
    `date` DATE NOT NULL,
    CONSTRAINT vs_pair UNIQUE (volunteer_ID, date)
) ENGINE=InnoDB DEFAULT CHARSET=latin1;

LOCK TABLES `volunteer_shift` WRITE;
INSERT INTO `volunteer_shift`(volunteer_ID, branch, date) 
VALUES 	( '1', "Cavite",'2026-01-20' ),
		( '2', "Cavite",'2026-01-20' ),
		( '3', "Manila",'2026-01-20' ),
        ( '4', "Manila",'2026-01-20' ),
        ( '1', "Cavite",'2026-05-20' ),
        ( '2', "Cavite",'2026-05-20' ),
        ( '3', "Manila",'2026-05-20' ),
        ( '4', "Manila",'2026-05-20' );
		
        
UNLOCK TABLES;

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

LOCK TABLES `adoptions` WRITE;
INSERT INTO `adoptions` (`adopter_name`, `age`, `city`, `barangay`, `phone_number`, `animal_ID`, `email`, `date_adopted`, `status`)
VALUES
	('Juan Dela Cruz', 25, 'Bacoor', 'Molino III', 917123456, 1, 'juan.delacruz@gmail.com', '2026-01-15', 'Completed'),
	('Maria Santos', 28, 'Imus', 'Anabu I-B', 918234567, 2, 'maria.santos@gmail.com', '2026-02-10', 'On-going'),
	('Pedro Reyes', 32, 'Dasmarinas', 'Salawag', 919345678, 3, 'pedro.reyes@gmail.com', '2026-02-18', 'Pending'),
	('Ana Garcia', 22, 'Bacoor', 'Talaba II', 920456789, 4, 'ana.garcia@gmail.com', '2026-03-05', 'Completed');

UNLOCK TABLES;


DROP TABLE IF EXISTS `donations`;
CREATE TABLE `donations` (
	`reference_number` int(12)PRIMARY KEY AUTO_INCREMENT NOT NULL,
    `item_name` varchar(256) NOT NULL,
	`donor_name` varchar(256) NOT NULL,
    `branch` varchar(256) NOT NULL,
    `donation_type`ENUM('Cash', 'In-kind') DEFAULT 'In-kind',
    `amount` int(6) NOT NULL,
    `date_received` DATE NOT NULL
) ENGINE=InnoDB DEFAULT CHARSET=latin1;

LOCK TABLES `donations` WRITE;
INSERT INTO `donations`(`item_name`, `donor_name`, `branch`, `donation_type`, `amount`, `date_received`)
VALUES
	('Cash Donation', 'Maria Santos', 'Bacoor Branch', 'Cash', 5000, '2026-01-15'),
	('Dog Food', 'Juan Dela Cruz', 'Imus Branch', 'In-kind', 1500, '2026-01-20'),
	('Cat Food', 'Angela Reyes', 'Dasmarinas Branch', 'In-kind', 850, '2026-02-05'),
	('Cash Donation', 'Pedro Garcia', 'General Trias Branch', 'Cash', 3000, '2026-02-12'),
	('Pet Blankets', 'Sofia Mendoza', 'Bacoor Branch', 'In-kind', 1200, '2026-02-25'),
	('Cash Donation', 'Miguel Torres', 'Kawit Branch', 'Cash', 2500, '2026-03-10'),
	('Dog Vitamins', 'Isabella Flores', 'Imus Branch', 'In-kind', 1800, '2026-03-18'),
	('Pet Cages', 'Carlos Bautista', 'Dasmarinas Branch', 'In-kind', 4000, '2026-04-02'),
	('Cash Donation', 'Mark Salvador', 'General Trias Branch', 'Cash', 7500, '2026-04-15'),
	('Cat Litter', 'Ana Garcia', 'Bacoor Branch', 'In-kind', 2200, '2026-04-25');

UNLOCK TABLES;

DROP TABLE IF EXISTS `supplies_inventory`;
CREATE TABLE `supplies_inventory` (
	`item_ID` int(12) PRIMARY KEY  AUTO_INCREMENT NOT NULL,
	`item_name` varchar(256) NOT NULL ,
    `item_type` ENUM('Usage', 'Restock') NOT NULL,
    `category`ENUM('Medicine', 'Food', 'Cash') DEFAULT 'Cash',
    `quantity` int(6) NOT NULL,
    `record_date` DATE NOT NULL
) ENGINE=InnoDB DEFAULT CHARSET=latin1;


LOCK TABLES `supplies_inventory` WRITE;
INSERT INTO `supplies_inventory`(`item_name`, `item_type`, `category`, `quantity`, `record_date`)
VALUES
	('Dog Food', 'Restock', 'Food', 20, '2026-01-05'),
	('Cat Food', 'Restock', 'Food', 15, '2026-01-08'),
	('Dog Food', 'Usage', 'Food', 5, '2026-01-12'),
	('Antibiotics Tablets', 'Restock', 'Medicine', 100, '2026-01-15'),
	('Deworming Medicine', 'Usage', 'Medicine', 10, '2026-01-18'),
	('Pet Vitamins', 'Restock', 'Medicine', 50, '2026-01-22'),
	('Cat Litter', 'Restock', 'Food', 12, '2026-02-01'),
	('Cash', 'Restock', 'Cash', 5000, '2026-02-05'),
    ('Cash', 'Restock', 'Cash', 5000, '2026-02-06'),
    ('Cash', 'Restock', 'Cash', 5000, '2026-02-07'),
	('Dog Food', 'Usage', 'Food', 8, '2026-02-10'),
	('Wound Cleaning Solution', 'Usage', 'Medicine', 5, '2026-02-15');
UNLOCK TABLES;
