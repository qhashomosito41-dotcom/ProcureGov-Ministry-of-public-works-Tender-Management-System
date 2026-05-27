-- phpMyAdmin SQL Dump
-- version 5.2.1
-- https://www.phpmyadmin.net/
--
-- Host: 127.0.0.1
-- Generation Time: May 07, 2026 at 04:21 PM
-- Server version: 10.4.32-MariaDB
-- PHP Version: 8.2.12

SET SQL_MODE = "NO_AUTO_VALUE_ON_ZERO";
START TRANSACTION;
SET time_zone = "+00:00";


/*!40101 SET @OLD_CHARACTER_SET_CLIENT=@@CHARACTER_SET_CLIENT */;
/*!40101 SET @OLD_CHARACTER_SET_RESULTS=@@CHARACTER_SET_RESULTS */;
/*!40101 SET @OLD_COLLATION_CONNECTION=@@COLLATION_CONNECTION */;
/*!40101 SET NAMES utf8mb4 */;

--
-- Database: `mositoqhasho2333952`
--

-- --------------------------------------------------------

--
-- Table structure for table `awards`
--

CREATE TABLE `awards` (
  `award_id` int(11) NOT NULL,
  `tender_id` int(11) NOT NULL,
  `winning_bid_id` int(11) NOT NULL,
  `awarded_by` int(11) NOT NULL,
  `awarded_value` decimal(15,2) NOT NULL,
  `justification` text NOT NULL,
  `award_date` datetime NOT NULL DEFAULT current_timestamp()
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

--
-- Dumping data for table `awards`
--

INSERT INTO `awards` (`award_id`, `tender_id`, `winning_bid_id`, `awarded_by`, `awarded_value`, `justification`, `award_date`) VALUES
(1, 5, 17, 1, 1980000.00, 'dfcgvhb', '2026-04-18 20:00:19'),
(2, 3, 10, 1, 5480000.00, 'ghcvb', '2026-04-18 20:03:52'),
(4, 1, 4, 1, 7890000.00, 'ghj', '2026-04-18 20:07:42'),
(5, 6, 18, 1, 1000000000.00, 'Because chelete', '2026-04-18 20:16:14'),
(6, 7, 19, 1, 1234567876542.97, 'because hlmn', '2026-04-18 20:22:02'),
(7, 8, 20, 1, 12344.98, 'haiiiiiiiii seeh', '2026-04-18 20:33:02'),
(8, 4, 13, 1, 1650000.00, 'vbn', '2026-04-18 20:54:47'),
(9, 9, 21, 1, 999.99, 'dfghjk', '2026-04-23 13:09:03'),
(10, 10, 22, 1, 19999998.99, 'zdxfcghj', '2026-04-23 13:18:19'),
(11, 12, 23, 1, 99999999.96, 'dfghjk', '2026-05-07 16:05:06');

-- --------------------------------------------------------

--
-- Table structure for table `bids`
--

CREATE TABLE `bids` (
  `bid_id` int(11) NOT NULL,
  `tender_id` int(11) NOT NULL,
  `supplier_id` int(11) NOT NULL,
  `bid_amount` decimal(15,2) NOT NULL,
  `technical_statement` text NOT NULL,
  `delivery_days` int(11) NOT NULL,
  `document_file_path` varchar(500) DEFAULT NULL,
  `status` enum('Submitted','Under Review','Awarded','Not Awarded') NOT NULL DEFAULT 'Submitted',
  `submitted_at` datetime NOT NULL DEFAULT current_timestamp()
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

--
-- Dumping data for table `bids`
--

INSERT INTO `bids` (`bid_id`, `tender_id`, `supplier_id`, `bid_amount`, `technical_statement`, `delivery_days`, `document_file_path`, `status`, `submitted_at`) VALUES
(1, 1, 5, 8125000.00, 'Experienced road contractor with full fleet of graders and compactors. Completed 5 similar projects.', 45, 'uploads/bids/bid_t1_supp5.pdf', 'Not Awarded', '2026-04-18 19:58:16'),
(2, 1, 6, 7980000.00, 'Specialized in mountain road rehabilitation. Local workforce available.', 38, 'uploads/bids/bid_t1_supp6.pdf', 'Not Awarded', '2026-04-18 19:58:16'),
(3, 1, 7, 8350000.00, 'General road maintenance contractor with 8 years experience.', 50, 'uploads/bids/bid_t1_supp7.pdf', 'Not Awarded', '2026-04-18 19:58:16'),
(4, 1, 8, 7890000.00, 'New entrant with competitive pricing and qualified engineers.', 42, 'uploads/bids/bid_t1_supp8.pdf', 'Awarded', '2026-04-18 19:58:16'),
(5, 2, 5, 3080000.00, 'Registered electrical contractor with generator installation certification.', 30, 'uploads/bids/bid_t2_supp5.pdf', 'Submitted', '2026-04-18 19:58:16'),
(6, 2, 6, 3150000.00, 'Electrical specialist with government building experience.', 35, 'uploads/bids/bid_t2_supp6.pdf', 'Submitted', '2026-04-18 19:58:16'),
(7, 2, 7, 2950000.00, 'LED lighting expert. Energy efficiency guaranteed.', 28, 'uploads/bids/bid_t2_supp7.pdf', 'Submitted', '2026-04-18 19:58:16'),
(8, 3, 5, 5720000.00, 'Building contractor with school construction experience.', 120, 'uploads/bids/bid_t3_supp5.pdf', 'Not Awarded', '2026-04-18 19:58:17'),
(9, 3, 7, 5600000.00, 'General construction services. Completed 3 school projects.', 110, 'uploads/bids/bid_t3_supp7.pdf', 'Not Awarded', '2026-04-18 19:58:17'),
(10, 3, 8, 5480000.00, 'New building contractor with competitive pricing.', 115, 'uploads/bids/bid_t3_supp8.pdf', 'Awarded', '2026-04-18 19:58:17'),
(11, 4, 5, 1680000.00, 'Plumbing specialist with geyser and pipework expertise.', 25, 'uploads/bids/bid_t4_supp5.pdf', 'Not Awarded', '2026-04-18 19:58:17'),
(12, 4, 6, 1720000.00, 'Full plumbing services. 10 years experience.', 30, 'uploads/bids/bid_t4_supp6.pdf', 'Not Awarded', '2026-04-18 19:58:17'),
(13, 4, 7, 1650000.00, 'General plumbing contractor. Quick turnaround.', 22, 'uploads/bids/bid_t4_supp7.pdf', 'Awarded', '2026-04-18 19:58:17'),
(14, 5, 5, 2100000.00, 'Full maintenance services including painting and carpentry.', 60, 'uploads/bids/bid_t5_supp5.pdf', 'Not Awarded', '2026-04-18 19:58:17'),
(15, 5, 6, 2150000.00, 'Government building maintenance specialist.', 55, 'uploads/bids/bid_t5_supp6.pdf', 'Not Awarded', '2026-04-18 19:58:17'),
(16, 5, 7, 2050000.00, 'General services contractor with 7 years experience.', 58, 'uploads/bids/bid_t5_supp7.pdf', 'Not Awarded', '2026-04-18 19:58:17'),
(17, 5, 8, 1980000.00, 'Competitive pricing with qualified workforce.', 62, 'uploads/bids/bid_t5_supp8.pdf', 'Awarded', '2026-04-18 19:58:17'),
(18, 6, 8, 1000000000.00, 'gvbn', 188, 'bids/e73df1df-ba78-40e0-b625-2b6c8945eef0.pdf', 'Awarded', '2026-04-18 20:14:11'),
(19, 7, 8, 1234567876542.97, 'fghjk', 10, 'bids/bef43715-35fc-42c9-80e9-9c3d19718d3a.pdf', 'Awarded', '2026-04-18 20:20:29'),
(20, 8, 8, 12344.98, 'ghjkl', 90, 'bids/0739dc9f-70e7-4fd6-a4aa-a74cc5484289.pdf', 'Awarded', '2026-04-18 20:30:32'),
(21, 9, 8, 999.99, 'cvbn', 6, 'bids/cdc1ac16-a5c9-4f56-9d39-114e6fbfce28.pdf', 'Awarded', '2026-04-23 13:07:47'),
(22, 10, 8, 19999998.99, 'dxfcvbn', 999, 'bids/8d028033-5f6c-41e2-88a1-d71fd657b729.pdf', 'Awarded', '2026-04-23 13:16:51'),
(23, 12, 8, 99999999.96, 'fxcvbn', 70, 'bids/8941383d-abeb-41b7-9be8-af5f753f8441.pdf', 'Awarded', '2026-05-07 16:01:38');

-- --------------------------------------------------------

--
-- Table structure for table `evaluation_scores`
--

CREATE TABLE `evaluation_scores` (
  `score_id` int(11) NOT NULL,
  `bid_id` int(11) NOT NULL,
  `evaluator_id` int(11) NOT NULL,
  `price_score` decimal(7,4) NOT NULL DEFAULT 0.0000,
  `technical_score` decimal(7,4) NOT NULL DEFAULT 0.0000,
  `delivery_score` decimal(7,4) NOT NULL DEFAULT 0.0000,
  `weighted_total` decimal(7,4) NOT NULL DEFAULT 0.0000,
  `scored_at` datetime NOT NULL DEFAULT current_timestamp()
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

--
-- Dumping data for table `evaluation_scores`
--

INSERT INTO `evaluation_scores` (`score_id`, `bid_id`, `evaluator_id`, `price_score`, `technical_score`, `delivery_score`, `weighted_total`, `scored_at`) VALUES
(1, 1, 3, 85.5000, 82.0000, 80.0000, 82.7500, '2026-04-18 19:59:35'),
(2, 1, 4, 86.0000, 84.0000, 82.0000, 84.0000, '2026-04-18 19:59:35'),
(3, 2, 3, 92.0000, 88.0000, 90.0000, 90.0000, '2026-04-18 19:59:36'),
(4, 2, 4, 91.5000, 89.0000, 91.0000, 90.5000, '2026-04-18 19:59:36'),
(5, 3, 3, 80.0000, 75.0000, 78.0000, 77.5000, '2026-04-18 19:59:36'),
(6, 3, 4, 81.0000, 76.0000, 79.0000, 78.5000, '2026-04-18 19:59:36'),
(7, 4, 3, 94.0000, 70.0000, 85.0000, 83.0000, '2026-04-18 19:59:36'),
(8, 4, 4, 93.5000, 72.0000, 86.0000, 84.0000, '2026-04-18 19:59:36'),
(9, 5, 3, 88.0000, 85.0000, 82.0000, 85.0000, '2026-04-18 19:59:36'),
(10, 5, 4, 87.5000, 86.0000, 83.0000, 85.5000, '2026-04-18 19:59:36'),
(11, 6, 3, 84.0000, 80.0000, 78.0000, 80.5000, '2026-04-18 19:59:36'),
(12, 6, 4, 85.0000, 81.0000, 79.0000, 81.5000, '2026-04-18 19:59:36'),
(13, 7, 3, 92.0000, 88.0000, 90.0000, 90.0000, '2026-04-18 19:59:36'),
(14, 7, 4, 91.0000, 89.0000, 91.0000, 90.2500, '2026-04-18 19:59:36'),
(15, 8, 3, 86.0000, 84.0000, 85.0000, 85.0000, '2026-04-18 19:59:36'),
(16, 8, 4, 87.0000, 85.0000, 86.0000, 86.0000, '2026-04-18 19:59:36'),
(17, 9, 3, 90.0000, 87.0000, 88.0000, 88.2500, '2026-04-18 19:59:36'),
(18, 9, 4, 89.5000, 86.0000, 87.0000, 87.5000, '2026-04-18 19:59:36'),
(19, 10, 3, 93.0000, 75.0000, 82.0000, 83.5000, '2026-04-18 19:59:36'),
(20, 10, 4, 92.5000, 74.0000, 83.0000, 83.0000, '2026-04-18 19:59:36'),
(21, 11, 3, 85.0000, 82.0000, 84.0000, 83.5000, '2026-04-18 19:59:36'),
(22, 11, 4, 86.0000, 83.0000, 85.0000, 84.5000, '2026-04-18 19:59:36'),
(23, 12, 3, 82.0000, 85.0000, 80.0000, 82.2500, '2026-04-18 19:59:36'),
(24, 12, 4, 83.0000, 86.0000, 81.0000, 83.2500, '2026-04-18 19:59:36'),
(25, 13, 3, 88.0000, 84.0000, 86.0000, 86.0000, '2026-04-18 19:59:36'),
(26, 13, 4, 87.5000, 85.0000, 87.0000, 86.5000, '2026-04-18 19:59:36'),
(27, 14, 3, 84.0000, 81.0000, 80.0000, 81.7500, '2026-04-18 19:59:36'),
(28, 14, 4, 85.0000, 82.0000, 81.0000, 82.7500, '2026-04-18 19:59:36'),
(29, 15, 3, 81.0000, 83.0000, 82.0000, 82.0000, '2026-04-18 19:59:36'),
(30, 15, 4, 82.0000, 84.0000, 83.0000, 83.0000, '2026-04-18 19:59:36'),
(31, 16, 3, 86.0000, 85.0000, 84.0000, 85.0000, '2026-04-18 19:59:37'),
(32, 16, 4, 87.0000, 86.0000, 85.0000, 86.0000, '2026-04-18 19:59:37'),
(33, 17, 3, 90.0000, 72.0000, 78.0000, 80.0000, '2026-04-18 19:59:37'),
(34, 17, 4, 89.5000, 73.0000, 79.0000, 80.5000, '2026-04-18 19:59:37'),
(35, 18, 4, 100.0000, 100.0000, 100.0000, 100.0000, '2026-04-18 20:15:30'),
(36, 18, 1, 100.0000, 100.0000, 100.0000, 100.0000, '2026-04-18 20:15:45'),
(37, 19, 1, 100.0000, 10.0000, 100.0000, 68.5000, '2026-04-18 20:21:18'),
(38, 19, 4, 100.0000, 50.0000, 100.0000, 82.5000, '2026-04-18 20:21:38'),
(39, 20, 1, 100.0000, 56.0000, 100.0000, 84.6000, '2026-04-18 20:32:18'),
(40, 20, 4, 100.0000, 90.0000, 100.0000, 96.5000, '2026-04-18 20:32:32'),
(41, 21, 4, 100.0000, 80.0000, 100.0000, 93.0000, '2026-04-23 13:08:26'),
(42, 21, 1, 100.0000, 10.0000, 100.0000, 68.5000, '2026-04-23 13:08:45'),
(43, 22, 4, 100.0000, 100.0000, 100.0000, 100.0000, '2026-04-23 13:17:47'),
(44, 22, 1, 100.0000, 89.0000, 100.0000, 96.1500, '2026-04-23 13:18:07'),
(45, 23, 4, 100.0000, 50.0000, 100.0000, 82.5000, '2026-05-07 16:04:37'),
(46, 23, 1, 100.0000, 40.0000, 100.0000, 79.0000, '2026-05-07 16:04:52');

-- --------------------------------------------------------

--
-- Table structure for table `login_attempts`
--

CREATE TABLE `login_attempts` (
  `attempt_id` int(11) NOT NULL,
  `email` varchar(150) NOT NULL,
  `attempt_time` datetime NOT NULL DEFAULT current_timestamp()
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- --------------------------------------------------------

--
-- Table structure for table `roles`
--

CREATE TABLE `roles` (
  `role_id` int(11) NOT NULL,
  `role_name` varchar(50) NOT NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

--
-- Dumping data for table `roles`
--

INSERT INTO `roles` (`role_id`, `role_name`) VALUES
(3, 'EVALUATION_COMMITTEE_MEMBER'),
(2, 'PROCUREMENT_OFFICER'),
(1, 'SUPPLIER');

-- --------------------------------------------------------

--
-- Table structure for table `tenders`
--

CREATE TABLE `tenders` (
  `tender_id` int(11) NOT NULL,
  `created_by` int(11) NOT NULL,
  `reference_number` varchar(20) NOT NULL,
  `title` varchar(255) NOT NULL,
  `category` enum('Construction','Roads','Electrical','Plumbing','General Services') NOT NULL,
  `description` text NOT NULL,
  `estimated_value` decimal(15,2) NOT NULL,
  `closing_datetime` datetime NOT NULL,
  `notice_file_path` varchar(500) DEFAULT NULL,
  `status` enum('Draft','Open','Closed','Under Evaluation','Evaluated','Awarded') NOT NULL DEFAULT 'Draft',
  `created_at` datetime NOT NULL DEFAULT current_timestamp(),
  `updated_at` datetime NOT NULL DEFAULT current_timestamp() ON UPDATE current_timestamp()
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

--
-- Dumping data for table `tenders`
--

INSERT INTO `tenders` (`tender_id`, `created_by`, `reference_number`, `title`, `category`, `description`, `estimated_value`, `closing_datetime`, `notice_file_path`, `status`, `created_at`, `updated_at`) VALUES
(1, 1, 'MPW/T/2025/001', 'Rehabilitation of Main North 1 Road (Phase 1)', 'Roads', 'Gravel re-graveling and drainage improvements on Main North 1 from Hlotse to Butha-Buthe.', 8500000.00, '2026-02-15 12:00:00', 'uploads/notices/MPW_T_2025_001.pdf', 'Awarded', '2026-01-10 09:00:00', '2026-04-18 20:07:42'),
(2, 2, 'MPW/T/2025/002', 'Upgrading of Maseru District Court Electrical System', 'Electrical', 'Complete rewiring, backup generator installation, and LED lighting upgrade.', 3200000.00, '2026-02-20 12:00:00', 'uploads/notices/MPW_T_2025_002.pdf', 'Evaluated', '2026-01-15 10:15:00', '2026-04-12 09:45:00'),
(3, 3, 'MPW/T/2025/003', 'Construction of Ha Tsolo Primary School (2 Classrooms + Admin Block)', 'Construction', 'New construction of two classrooms, an admin block, and ablution facilities.', 5900000.00, '2026-03-05 12:00:00', 'uploads/notices/MPW_T_2025_003.pdf', 'Awarded', '2026-01-20 08:30:00', '2026-04-18 20:03:53'),
(4, 4, 'MPW/T/2025/004', 'Office Plumbing Refurbishment – Ministry of Agriculture', 'Plumbing', 'Replacement of all sanitaryware, pipework, and geysers in Block C & D.', 1750000.00, '2026-03-10 12:00:00', 'uploads/notices/MPW_T_2025_004.pdf', 'Awarded', '2026-01-25 13:45:00', '2026-04-18 20:54:47'),
(5, 5, 'MPW/T/2025/005', 'General Maintenance Services for Government Offices (Maseru Urban)', 'General Services', 'Painting, carpentry, ceiling repairs, and minor renovations across 8 government buildings.', 2200000.00, '2026-03-18 12:00:00', 'uploads/notices/MPW_T_2025_005.pdf', 'Awarded', '2026-02-01 11:00:00', '2026-04-18 20:00:20'),
(6, 1, 'MPW-2026-0006', 'Ministry Of plumbing', 'Plumbing', 'fgvhbjn', 99.98, '2026-04-18 20:15:00', 'notices/dcd11b8e-eded-454a-a8b7-f894abc8a372.pdf', 'Awarded', '2026-04-18 20:13:31', '2026-04-18 20:16:14'),
(7, 1, 'MPW-2026-0007', 'haii', 'Construction', 'fcgvhbjn', 123456789.00, '2026-04-18 20:21:00', 'notices/52cc4794-a5d8-4166-a822-4ccb24352123.pdf', 'Awarded', '2026-04-18 20:19:48', '2026-04-18 20:22:03'),
(8, 1, 'MPW-2026-0008', 'Seeeh', 'Construction', 'dfgvbhjn', 123456000.00, '2026-04-18 20:31:00', 'notices/d75e38bd-0c4a-4197-808d-af28c5e2f469.pdf', 'Awarded', '2026-04-18 20:29:31', '2026-04-18 20:33:02'),
(9, 1, 'MPW-2026-0009', 'see', 'Construction', 'gfhjk', 100000000.00, '2026-04-23 13:08:00', 'notices/4bf24626-f10b-4921-8597-92c8523af531.pdf', 'Awarded', '2026-04-23 13:06:43', '2026-04-23 13:09:04'),
(10, 1, 'MPW-2026-0010', 'doo', 'Construction', 'erdfghj', 10000.00, '2026-04-23 13:17:00', 'notices/2c76fa3f-de5d-4b7b-a712-15716162c191.pdf', 'Awarded', '2026-04-23 13:15:54', '2026-04-23 13:18:19'),
(11, 1, 'MPW-2026-0011', 'Tieli Construction', 'Construction', 'dfghjkl', 1000000.00, '2026-05-07 15:01:00', 'notices/077400a5-406a-46af-8073-e7197c76936f.pdf', 'Closed', '2026-05-07 15:59:48', '2026-05-07 16:00:00'),
(12, 1, 'MPW-2026-0012', 'Qhasho Construction', 'Construction', 'dfghj', 10000.00, '2026-05-07 16:03:00', 'notices/8935750e-dc57-4584-82ef-369f11ccc8a8.pdf', 'Awarded', '2026-05-07 16:01:01', '2026-05-07 16:05:06');

-- --------------------------------------------------------

--
-- Table structure for table `users`
--

CREATE TABLE `users` (
  `user_id` int(11) NOT NULL,
  `role_id` int(11) NOT NULL,
  `full_name` varchar(150) NOT NULL,
  `reg_number` varchar(50) DEFAULT NULL,
  `email` varchar(150) NOT NULL,
  `physical_address` varchar(255) DEFAULT NULL,
  `contact_number` varchar(30) DEFAULT NULL,
  `password_hash` varchar(64) NOT NULL,
  `is_locked` tinyint(1) NOT NULL DEFAULT 0,
  `created_at` datetime NOT NULL DEFAULT current_timestamp(),
  `failed_attempts` int(11) DEFAULT 0,
  `account_locked` tinyint(1) DEFAULT 0,
  `locked` tinyint(1) DEFAULT 0,
  `locked_until` datetime DEFAULT NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

--
-- Dumping data for table `users`
--

INSERT INTO `users` (`user_id`, `role_id`, `full_name`, `reg_number`, `email`, `physical_address`, `contact_number`, `password_hash`, `is_locked`, `created_at`, `failed_attempts`, `account_locked`, `locked`, `locked_until`) VALUES
(1, 2, 'Lerato Molefe', NULL, 'lerato.molefe@mpw.gov.ls', 'Ministry of Public Works, Maseru', '+26622310001', 'bc78e58d55cde1346e68f8e5fe588dedf62fa457aa646a500a53347faff6ee24', 0, '2026-04-15 12:23:02', 0, 0, 0, NULL),
(2, 2, 'Thabang Nkosi', NULL, 'thabang.nkosi@mpw.gov.ls', 'Ministry of Public Works, Maseru', '+26622310002', 'bc78e58d55cde1346e68f8e5fe588dedf62fa457aa646a500a53347faff6ee24', 0, '2026-04-15 12:23:02', 0, 0, 0, NULL),
(3, 3, 'Mamello Thabo', NULL, 'mamello.thabo@mpw.gov.ls', 'Ministry of Public Works, Maseru', '+26622310003', 'bc78e58d55cde1346e68f8e5fe588dedf62fa457aa646a500a53347faff6ee24', 0, '2026-04-15 12:23:02', 0, 0, 0, NULL),
(4, 3, 'Retselisitsoe M', NULL, 'retse.m@mpw.gov.ls', 'Ministry of Public Works, Maseru', '+26622310004', 'bc78e58d55cde1346e68f8e5fe588dedf62fa457aa646a500a53347faff6ee24', 0, '2026-04-15 12:23:02', 0, 0, 0, NULL),
(5, 1, 'Bokang Constructions Ltd', 'SUP-00001', 'bokang@constructions.co.ls', 'Industrial Area, Maseru', '+26658001111', '9fa360597cc299798c86155ad1abd567c1639cb4f3d5a0fc73db38a3131115a3', 0, '2026-04-15 12:23:02', 0, 0, 0, NULL),
(6, 1, 'Nthabiseng Roads (Pty) Ltd', 'SUP-00002', 'nthabiseng@roads.co.ls', 'Leribe District, Lesotho', '+26658002222', '9fa360597cc299798c86155ad1abd567c1639cb4f3d5a0fc73db38a3131115a3', 0, '2026-04-15 12:23:02', 0, 0, 0, NULL),
(7, 1, 'Matlali General Services', 'SUP-00003', 'matlali@generalservices.co.ls', 'Mohales Hoek, Lesotho', '+26658003333', '9fa360597cc299798c86155ad1abd567c1639cb4f3d5a0fc73db38a3131115a3', 0, '2026-04-15 12:23:02', 0, 0, 0, NULL),
(8, 1, 'Makhetha Construction', 'SUP-00004', 'ignatiusthatomakhetha@gmail.com', 'Lesotho', '+2758960929', 'da153c2f943d6476846bb57b89352bcf04a84b21e3ee21ff5e1d809c018ef838', 0, '2026-04-18 19:33:05', 0, 0, 0, NULL),
(9, 1, 'Makhetha Construction', 'SUP-00005', 'matebele@gmail.com', 'Lesotho', 'matebele.mohosho@gmail.com', '08a26c1066537a68ca4d929776635452f7ecfa664c1e251f285385c17d7d78a6', 0, '2026-05-04 17:50:42', 0, 0, 0, NULL);

--
-- Indexes for dumped tables
--

--
-- Indexes for table `awards`
--
ALTER TABLE `awards`
  ADD PRIMARY KEY (`award_id`),
  ADD UNIQUE KEY `tender_id` (`tender_id`),
  ADD KEY `fk_awards_bid` (`winning_bid_id`),
  ADD KEY `fk_awards_officer` (`awarded_by`);

--
-- Indexes for table `bids`
--
ALTER TABLE `bids`
  ADD PRIMARY KEY (`bid_id`),
  ADD UNIQUE KEY `uq_one_bid_per_tender` (`tender_id`,`supplier_id`),
  ADD UNIQUE KEY `unique_bid` (`tender_id`,`supplier_id`),
  ADD UNIQUE KEY `bid_id` (`tender_id`,`supplier_id`),
  ADD KEY `idx_bids_tender` (`tender_id`),
  ADD KEY `idx_bids_supplier` (`supplier_id`);

--
-- Indexes for table `evaluation_scores`
--
ALTER TABLE `evaluation_scores`
  ADD PRIMARY KEY (`score_id`),
  ADD UNIQUE KEY `uq_evaluator_bid` (`bid_id`,`evaluator_id`),
  ADD UNIQUE KEY `unique_eval` (`bid_id`,`evaluator_id`),
  ADD KEY `fk_scores_evaluator` (`evaluator_id`),
  ADD KEY `idx_scores_bid` (`bid_id`);

--
-- Indexes for table `login_attempts`
--
ALTER TABLE `login_attempts`
  ADD PRIMARY KEY (`attempt_id`),
  ADD KEY `idx_attempts_email` (`email`);

--
-- Indexes for table `roles`
--
ALTER TABLE `roles`
  ADD PRIMARY KEY (`role_id`),
  ADD UNIQUE KEY `role_name` (`role_name`);

--
-- Indexes for table `tenders`
--
ALTER TABLE `tenders`
  ADD PRIMARY KEY (`tender_id`),
  ADD UNIQUE KEY `reference_number` (`reference_number`),
  ADD KEY `fk_tenders_officer` (`created_by`),
  ADD KEY `idx_tenders_status` (`status`),
  ADD KEY `idx_tenders_category` (`category`),
  ADD KEY `idx_tenders_closing` (`closing_datetime`);

--
-- Indexes for table `users`
--
ALTER TABLE `users`
  ADD PRIMARY KEY (`user_id`),
  ADD UNIQUE KEY `email` (`email`),
  ADD UNIQUE KEY `reg_number` (`reg_number`),
  ADD KEY `fk_users_role` (`role_id`);

--
-- AUTO_INCREMENT for dumped tables
--

--
-- AUTO_INCREMENT for table `awards`
--
ALTER TABLE `awards`
  MODIFY `award_id` int(11) NOT NULL AUTO_INCREMENT, AUTO_INCREMENT=12;

--
-- AUTO_INCREMENT for table `bids`
--
ALTER TABLE `bids`
  MODIFY `bid_id` int(11) NOT NULL AUTO_INCREMENT, AUTO_INCREMENT=24;

--
-- AUTO_INCREMENT for table `evaluation_scores`
--
ALTER TABLE `evaluation_scores`
  MODIFY `score_id` int(11) NOT NULL AUTO_INCREMENT, AUTO_INCREMENT=47;

--
-- AUTO_INCREMENT for table `login_attempts`
--
ALTER TABLE `login_attempts`
  MODIFY `attempt_id` int(11) NOT NULL AUTO_INCREMENT;

--
-- AUTO_INCREMENT for table `roles`
--
ALTER TABLE `roles`
  MODIFY `role_id` int(11) NOT NULL AUTO_INCREMENT, AUTO_INCREMENT=4;

--
-- AUTO_INCREMENT for table `tenders`
--
ALTER TABLE `tenders`
  MODIFY `tender_id` int(11) NOT NULL AUTO_INCREMENT, AUTO_INCREMENT=13;

--
-- AUTO_INCREMENT for table `users`
--
ALTER TABLE `users`
  MODIFY `user_id` int(11) NOT NULL AUTO_INCREMENT, AUTO_INCREMENT=10;

--
-- Constraints for dumped tables
--

--
-- Constraints for table `awards`
--
ALTER TABLE `awards`
  ADD CONSTRAINT `fk_awards_bid` FOREIGN KEY (`winning_bid_id`) REFERENCES `bids` (`bid_id`),
  ADD CONSTRAINT `fk_awards_officer` FOREIGN KEY (`awarded_by`) REFERENCES `users` (`user_id`),
  ADD CONSTRAINT `fk_awards_tender` FOREIGN KEY (`tender_id`) REFERENCES `tenders` (`tender_id`);

--
-- Constraints for table `bids`
--
ALTER TABLE `bids`
  ADD CONSTRAINT `fk_bids_supplier` FOREIGN KEY (`supplier_id`) REFERENCES `users` (`user_id`),
  ADD CONSTRAINT `fk_bids_tender` FOREIGN KEY (`tender_id`) REFERENCES `tenders` (`tender_id`);

--
-- Constraints for table `evaluation_scores`
--
ALTER TABLE `evaluation_scores`
  ADD CONSTRAINT `fk_scores_bid` FOREIGN KEY (`bid_id`) REFERENCES `bids` (`bid_id`),
  ADD CONSTRAINT `fk_scores_evaluator` FOREIGN KEY (`evaluator_id`) REFERENCES `users` (`user_id`);

--
-- Constraints for table `tenders`
--
ALTER TABLE `tenders`
  ADD CONSTRAINT `fk_tenders_officer` FOREIGN KEY (`created_by`) REFERENCES `users` (`user_id`);

--
-- Constraints for table `users`
--
ALTER TABLE `users`
  ADD CONSTRAINT `fk_users_role` FOREIGN KEY (`role_id`) REFERENCES `roles` (`role_id`);
COMMIT;

/*!40101 SET CHARACTER_SET_CLIENT=@OLD_CHARACTER_SET_CLIENT */;
/*!40101 SET CHARACTER_SET_RESULTS=@OLD_CHARACTER_SET_RESULTS */;
/*!40101 SET COLLATION_CONNECTION=@OLD_COLLATION_CONNECTION */;
