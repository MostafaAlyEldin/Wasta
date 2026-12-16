-- Wasta database schema
-- Exported from phpMyAdmin 5.2.1 (XAMPP, MariaDB 10.4), structure only.
-- The app also creates these tables itself (spring.jpa.hibernate.ddl-auto=update).

SET SQL_MODE = "NO_AUTO_VALUE_ON_ZERO";
START TRANSACTION;
SET time_zone = "+00:00";

CREATE DATABASE IF NOT EXISTS `wasta` DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci;
USE `wasta`;

CREATE TABLE `users` (
  `id` bigint(20) NOT NULL,
  `active` bit(1) NOT NULL,
  `created_at` datetime(6) DEFAULT NULL,
  `email` varchar(255) NOT NULL,
  `karma` int(11) NOT NULL,
  `name` varchar(255) NOT NULL,
  `password` varchar(255) NOT NULL,
  `role` enum('ADMIN','STUDENT') NOT NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

CREATE TABLE `favors` (
  `id` bigint(20) NOT NULL,
  `created_at` datetime(6) DEFAULT NULL,
  `description` varchar(2000) NOT NULL,
  `reward` int(11) NOT NULL,
  `status` enum('DONE','OPEN','TAKEN') NOT NULL,
  `title` varchar(255) NOT NULL,
  `helper_id` bigint(20) DEFAULT NULL,
  `poster_id` bigint(20) NOT NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

CREATE TABLE `activity_logs` (
  `id` bigint(20) NOT NULL,
  `action` varchar(500) NOT NULL,
  `points_change` int(11) NOT NULL,
  `timestamp` datetime(6) NOT NULL,
  `user_id` bigint(20) NOT NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

ALTER TABLE `users`
  ADD PRIMARY KEY (`id`),
  ADD UNIQUE KEY `UK6dotkott2kjsp8vw4d0m25fb7` (`email`);

ALTER TABLE `favors`
  ADD PRIMARY KEY (`id`),
  ADD KEY `FKrx1px7iq2vj88d0dc4caw9bx1` (`helper_id`),
  ADD KEY `FKr1yy3juqum5391a3in7kyylov` (`poster_id`);

ALTER TABLE `activity_logs`
  ADD PRIMARY KEY (`id`),
  ADD KEY `FK5bm1lt4f4eevt8lv2517soakd` (`user_id`);

ALTER TABLE `users`
  MODIFY `id` bigint(20) NOT NULL AUTO_INCREMENT;

ALTER TABLE `favors`
  MODIFY `id` bigint(20) NOT NULL AUTO_INCREMENT;

ALTER TABLE `activity_logs`
  MODIFY `id` bigint(20) NOT NULL AUTO_INCREMENT;

ALTER TABLE `favors`
  ADD CONSTRAINT `FKr1yy3juqum5391a3in7kyylov` FOREIGN KEY (`poster_id`) REFERENCES `users` (`id`),
  ADD CONSTRAINT `FKrx1px7iq2vj88d0dc4caw9bx1` FOREIGN KEY (`helper_id`) REFERENCES `users` (`id`);

ALTER TABLE `activity_logs`
  ADD CONSTRAINT `FK5bm1lt4f4eevt8lv2517soakd` FOREIGN KEY (`user_id`) REFERENCES `users` (`id`);

COMMIT;
