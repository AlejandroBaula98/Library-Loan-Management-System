# 📚 Library Loan Management System

An academic desktop application developed in Java Swing using the Model–View–Controller (MVC) pattern and a MariaDB relational database. It simulates a university library's catalog, lending, returns, overdue fines, and reporting workflows.

Developed as a team project for **SC-303 — Concurrent Client/Server Programming** at Universidad Fidélitas, Costa Rica (2026). This repository preserves the original Java implementation and NetBeans forms; the application interface remains in Spanish.

## 🛠️ Technologies

- Java (original project targets Java 20; JDK 21 recommended)
- Java Swing and Apache NetBeans (Ant)
- MVC architecture and object-oriented programming
- MariaDB, SQL, and JDBC prepared statements
- MySQL Connector/J 5.1.39 (original legacy dependency, obtained separately)

## Features

| Module | Functionality |
| --- | --- |
| Authentication | Login using email, password, and role (administrator or student). |
| Book catalog | Search by title and review author, category, and availability. |
| Loans and returns | Confirm loans, assign a seven-day due date, update book availability, and process returns. |
| Administrator | Add or remove books, process loans and returns, consult overdue fines, and view reports. |
| Student | Consult books, request loans, return books, and view personal loan history. |
| Alerts and fines | Display overdue and upcoming due-date alerts on student login; calculate overdue fines based on a daily rate of CRC 500. |
| Reports | View borrowing history by user and aggregate book availability and loan frequency. |

## Project Structure

```text
Library-Loan-Management-System/
├── src/
│   ├── Controlador/          # Application controllers
│   ├── Modelo/               # Models, database access, and queries
│   ├── Principal/            # Application entry point
│   └── Vista/                # Swing windows and NetBeans form files
├── nbproject/                # Shareable NetBeans project settings
├── dist/
│   └── AvanceV6.jar          # Original compiled application
├── biblioteca_digital.sql    # Database schema and demo records
├── build.xml                 # Ant build script
├── manifest.mf
├── .gitignore
├── LICENSE
└── README.md
```

## 🚀 Getting Started

### Requirements

- JDK 21 (the provided JAR targets Java 20).
- A locally running MariaDB server, such as a local XAMPP development installation (original database version: MariaDB 10.4.32).
- MySQL Connector/J 5.1.39.
- Apache NetBeans is optional for launching the JAR, but helpful for editing and rebuilding the project.

### 1. Download the project

Choose **Code → Download ZIP**, extract the archive, and open the resulting repository folder.

Alternatively, clone the repository.

### 2. Restore the database

Start your local MariaDB service. If you are using XAMPP, start Apache and MySQL, then open phpMyAdmin.

Import `biblioteca_digital.sql`, or import the file with your MariaDB client using an appropriately authorized local account.

The script creates and selects the `biblioteca_digital` database, then creates three tables:

- `libro`
- `prestamo`
- `usuarios`

Use a **fresh database**: the script is not designed to overwrite an existing database or to be imported repeatedly.

It includes ten catalog entries, six sample loan records, and three synthetic accounts.

### 3. Set up the JDBC driver

The original project uses MySQL Connector/J 5.1.39. The connector is a separate third-party legacy dependency, so it is not redistributed in this repository.

Download that exact version from the [MySQL Connector/J archive](https://downloads.mysql.com/archives/c-j/) or [Maven Central](https://central.sonatype.com/artifact/mysql/mysql-connector-java/5.1.39).

If the download is named `mysql-connector-java-5.1.39.jar`, rename it to `mysql-connector-java-5.1.39-bin.jar`.

Put a copy of the driver in both locations:

- `mysql-connector-java-5.1.39-bin.jar` (repository root, for the NetBeans/Ant build).
- `dist/lib/mysql-connector-java-5.1.39-bin.jar` (create `dist/lib/` if needed, for the executable JAR).

The distribution folder should look like this:

```text
dist/
├── AvanceV6.jar
└── lib/
    └── mysql-connector-java-5.1.39-bin.jar
```

### 4. Configure the connection

The original connection settings are in `src/Modelo/Conexion.java`:

- Database: `biblioteca_digital`
- Host: `localhost`
- Port: `3306`
- JDBC URL: `jdbc:mysql://localhost:3306/biblioteca_digital`

The original Java code assumes the local database's `root` user with an empty password. This is an original classroom configuration, not a secure deployment recommendation.

Do not remove or weaken an existing database password. For a differently configured or password-protected server, use a dedicated database account restricted to the project database, update the connection settings locally, and rebuild in NetBeans.

Do not commit private credentials.

The supplied JAR uses the original connection settings; it can connect as-is only if those settings match your isolated classroom environment.

### 5. Run the application

After setting up the database and JDBC driver, open a terminal in the repository's root directory and execute:

```bash
java -jar dist/AvanceV6.jar
```

Alternatively, open a terminal directly inside the `dist` folder:

```bash
java -jar AvanceV6.jar
```

Make sure MariaDB remains running while using the application.

To run from NetBeans instead, select **File → Open Project**, choose the repository folder, set a compatible JDK, and select **Run Project**.

If you changed the connection settings, use **Clean and Build** before launching the newly built JAR.

### Demo Login

Enter the role in the **Acceso** field exactly as shown below, the email in **Correo**, and the password in **Password**.

These are synthetic application accounts included in the repository's demo SQL, not MariaDB credentials.

| Role | Email | Password |
| --- | --- | --- |
| `ADMIN` | `admin@example.test` | `demo123` |
| `ESTUDIANTE` | `student1@example.test` | `demo123` |
| `ESTUDIANTE` | `student2@example.test` | `demo123` |

Student IDs are 1 and 2. The second student has active historical loans, so overdue alerts may appear at login. Dismiss the alerts to continue.

To explore the system, select an available book, confirm the loan, and then process a return.

## Database and Publication Notes

The SQL script is based on the more complete database export included in the original project archive (April 15, 2026).

Its table definitions, primary keys, auto-increment configuration, unique book code, and book-to-loan foreign key are preserved.

A later export from April 17 lacked some of these constraints and contained references to deleted rows, so it was not used as the publication baseline.

The public SQL copy adds database creation and selection, replaces personal account details with synthetic demo accounts, and remaps one orphaned historical user reference to a valid demo student.

The catalog data and remaining historical loan values are unchanged. No Java source files or Swing forms were modified for this publication.

## ✅ Testing and Verification

The project was reviewed and tested using JDK 21, the original JDBC driver, XAMPP, and MariaDB 10.4.32.

| Test | Result |
| --- | --- |
| Java source compilation | Passed |
| Original JAR integrity | Verified |
| Application startup | Passed |
| JDBC database connectivity | Passed |
| Administrator authentication | Passed |
| Book catalog retrieval from MariaDB | Passed |

All 39 recompiled Java class files matched the original JAR byte for byte.

The application was successfully launched and connected to the original local MariaDB database without modifying the Java source code.

## Limitations

- Academic demonstration, not a production library platform.
- The original application connects directly to a local database with JDBC.
- The original authentication stores passwords in plain text. Demo credentials are intentionally fictitious; never store real passwords in this application.
- The original loan workflow assigns IDs using a maximum-ID query, and returns are matched by book ID rather than also enforcing the authenticated borrower. Concurrent transactions and role-level authorization need further hardening before any real deployment.
- The original JDBC driver is a legacy dependency kept for compatibility. Updating the driver and secure connection configuration is future work.
- Full loan and return testing and a fresh installation using the repository's demo SQL remain unverified.

## Academic Context

This project demonstrates Java desktop development, MVC separation of concerns, JDBC integration, SQL queries, relational data modeling, transactions, and rule-based library workflows as part of university coursework.

## Academic Context

This project demonstrates Java desktop development, MVC separation of concerns, JDBC integration, SQL queries, relational data modeling, transactions, and rule-based library workflows as part of university coursework.
