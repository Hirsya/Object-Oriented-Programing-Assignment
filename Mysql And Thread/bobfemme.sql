-- BobFemme database schema
-- phpMyAdmin import: select this file in the Import tab and click Go.
-- This script creates the HirsyaPBO database if needed, then recreates
-- the accounts and stats tables (existing rows in those two tables are dropped).
-- If your MySQL URL/user/password differ, adjust them in BobFemme.java.

CREATE DATABASE IF NOT EXISTS `HirsyaPBO`
  CHARACTER SET utf8mb4
  COLLATE utf8mb4_unicode_ci;

USE `HirsyaPBO`;

SET FOREIGN_KEY_CHECKS = 0;

DROP TABLE IF EXISTS `stats`;
DROP TABLE IF EXISTS `accounts`;

SET FOREIGN_KEY_CHECKS = 1;

CREATE TABLE `accounts` (
  `id` int(11) NOT NULL AUTO_INCREMENT,
  `username` varchar(50) NOT NULL,
  `password` varchar(255) NOT NULL,
  `created_at` timestamp NULL DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`),
  UNIQUE KEY `username` (`username`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE `stats` (
  `account_id` int(11) NOT NULL,
  `clicks` bigint(20) NOT NULL DEFAULT 0,
  `click_power` int(11) NOT NULL DEFAULT 1,
  `auto_per_sec` int(11) NOT NULL DEFAULT 0,
  `last_seen` timestamp NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  `confirm_upgrade` tinyint(1) NOT NULL DEFAULT 1,
  `show_feedback` tinyint(1) NOT NULL DEFAULT 1,
  PRIMARY KEY (`account_id`),
  CONSTRAINT `fk_stats_account` FOREIGN KEY (`account_id`) REFERENCES `accounts` (`id`) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
