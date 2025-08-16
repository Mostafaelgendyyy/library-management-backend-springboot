-- MySQL Database Initialization Script for Library Management System
-- Run this script in MySQL Workbench or MySQL command line client

-- Create the database with proper character encoding
CREATE DATABASE IF NOT EXISTS librarydb
CHARACTER SET utf8mb4
COLLATE utf8mb4_unicode_ci;

-- Use the database
USE librarydb;

-- Create user for the application (optional - you can use root user)
-- CREATE USER 'libraryuser'@'localhost' IDENTIFIED BY 'your_password';
-- GRANT ALL PRIVILEGES ON librarydb.* TO 'libraryuser'@'localhost';
-- FLUSH PRIVILEGES;

-- Show database information
SELECT 
    SCHEMA_NAME as 'Database',
    DEFAULT_CHARACTER_SET_NAME as 'Charset',
    DEFAULT_COLLATION_NAME as 'Collation'
FROM INFORMATION_SCHEMA.SCHEMATA 
WHERE SCHEMA_NAME = 'librarydb';
