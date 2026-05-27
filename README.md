# ProcureGov - Tender Management System

A Java EE web application for managing government procurement tenders.

**Author:** Mosito Qhasho (2333952)

---

## Overview

ProcureGov is a role-based tender management system. Procurement officers publish tenders, suppliers submit bids, and evaluation committee members score bids before a contract is awarded.

---

## Technology Stack

| | |
|---|---|
| Language | Java 11 |
| Framework | Java EE Servlets + JSP |
| Database | MySQL / MariaDB |
| Connection Pool | Apache Commons DBCP2 |
| File Uploads | Apache Commons FileUpload |
| Email | JavaMail |
| Server | Apache Tomcat (XAMPP) |
| IDE | Apache NetBeans 25 |

---

## Project Structure

```
MositoQhasho2333952/
├── src/java/com/procuregov/
│   ├── beans/       - JavaBeans (User, Tender, Bid, Award, EvaluationScore)
│   ├── dao/         - DAO interfaces and implementations
│   ├── service/     - Business logic (Email, Evaluation)
│   ├── servlet/     - HTTP Servlets
│   └── util/        - Helpers (DBUtil, FileUtil, PasswordUtil, SessionUtil)
├── web/
│   ├── WEB-INF/
│   │   ├── web.xml
│   │   ├── lib/     - Dependency JARs
│   │   └── views/   - JSP pages (officer, supplier, committee, common, error)
│   └── META-INF/context.xml
└── dist/
    └── MositoQhasho2333952.war
```

---

## Database

Database name: `mositoqhasho2333952`

| Table | Description |
|---|---|
| users | All system users |
| roles | Role definitions |
| tenders | Tender records |
| bids | Supplier bid submissions |
| evaluation_scores | Committee scoring per bid |
| awards | Contract award records |
| login_attempts | Failed login tracking |

---

## Setup

### 1. Database

Open phpMyAdmin, create the database, then import the SQL file:

```sql
CREATE DATABASE mositoqhasho2333952;
```

Import: `mositoqhasho2333952.sql`

### 2. Upload Directory

Create the folder where bid documents will be stored:

```
mkdir C:\procuregov\uploads
```

The path is set in `web/WEB-INF/web.xml`. Update it if needed.

### 3. Database Connection

Edit `src/java/com/procuregov/util/DBUtil.java` if your MySQL credentials differ from the XAMPP defaults:

```java
private static final String DB_HOST     = "localhost";
private static final String DB_PORT     = "3306";
private static final String DB_NAME     = "MositoQhasho2333952";
private static final String DB_USER     = "root";
private static final String DB_PASSWORD = "";
```

### 4. Deploy

Copy `dist/MositoQhasho2333952.war` into Tomcat's `webapps/` folder and start Tomcat, or build and run directly from NetBeans.

### 5. Access

```
http://localhost:8080/MositoQhasho2333952/
```

---

## Login Credentials

Passwords are hashed with SHA-256. The seeded accounts use the passwords below.

### Procurement Officers

| Name | Email | Password |
|---|---|---|
| Lerato Molefe | lerato.molefe@mpw.gov.ls | Admin@1234 |
| Thabang Nkosi | thabang.nkosi@mpw.gov.ls | Admin@1234 |

### Evaluation Committee Members

| Name | Email | Password |
|---|---|---|
| Mamello Thabo | mamello.thabo@mpw.gov.ls | Admin@1234 |
| Retselisitsoe M | retse.m@mpw.gov.ls | Admin@1234 |

### Suppliers

| Name | Reg Number | Email | Password |
|---|---|---|---|
| Bokang Constructions Ltd | SUP-00001 | bokang@constructions.co.ls | Supplier@1 |
| Nthabiseng Roads (Pty) Ltd | SUP-00002 | nthabiseng@roads.co.ls | Supplier@1 |
| Matlali General Services | SUP-00003 | matlali@generalservices.co.ls | Supplier@1 |

New supplier accounts can be created via the Register page.

---

## User Roles

| Role | Permissions |
|---|---|
| Procurement Officer | Create and manage tenders, award contracts |
| Supplier | Browse tenders, submit bids with documents |
| Committee Member | Score bids during evaluation |

---

## File Upload Limits

| Type | Max File | Max Request |
|---|---|---|
| Tender documents | 5 MB | 10 MB |
| Bid documents | 10 MB | 20 MB |
