# Simple Phone Book (Java Swing + MySQL)

This project is a desktop Phone Book app built with Java Swing and MySQL.

## Features

- Login screen (default credentials: root / root)
- Contact listing in table
- Add contact
- Update contact
- Delete contact
- Search contact by name, location, or phone

## Project Files

- main.java: Application source code (UI + DB logic)
- db.SQL: Database schema and sample data

## Prerequisites

- Java JDK 8 or higher
- MySQL Server 8.x (or compatible)
- MySQL Connector/J JAR file

## 1) Database Setup

Open MySQL client and run the SQL script:

source db.SQL;

This creates:
- database: addressbook
- table: Contacts
- one sample contact

## 2) Configure DB Credentials

Open main.java and update these constants inside ContactDAO if needed:

- DB_URL
- DB_USER
- DB_PASS

Default values are:

- DB_URL = jdbc:mysql://localhost:3306/addressbook?useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=UTC
- DB_USER = root
- DB_PASS = (empty)

## 3) Add MySQL JDBC Driver

Create a folder named lib and put the Connector/J jar inside it.
Example:

lib/mysql-connector-j-8.4.0.jar

## 4) Compile and Run

### Windows (PowerShell or CMD)

javac -cp ".;lib/mysql-connector-j-8.4.0.jar" main.java
java -cp ".;lib/mysql-connector-j-8.4.0.jar" main

### Git Bash / Linux / macOS

javac -cp ".:lib/mysql-connector-j-8.4.0.jar" main.java
java -cp ".:lib/mysql-connector-j-8.4.0.jar" main

## Login

Use:
- Username: root
- Password: root

## Troubleshooting

- No suitable driver / Cannot connect:
  - Check Connector/J jar path in classpath.
  - Verify MySQL server is running.
- Access denied:
  - Update DB_USER and DB_PASS in ContactDAO.
- Unknown database addressbook:
  - Run db.SQL again.

## Android Version

An Android version of this project is now available in:

- android-app

See Android instructions here:

- android-app/README.md
