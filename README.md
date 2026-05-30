# Food Waste Reduction and Donation Management System

A complete Java Swing desktop application for connecting food donors with NGOs, charities, shelters, and food banks. The system uses MySQL with JDBC, follows an MVC-style layered structure, and includes role-based dashboards, donation management, pickup verification, reports, notifications, and admin monitoring.

## Tech Stack

- Java 17+
- Java Swing desktop GUI
- JDBC
- MySQL 8+
- Maven-ready project file, with plain `javac` support

## Project Structure

```text
FoodDonationSystem/
├── database/
│   └── schema.sql
├── docs/
│   ├── CLASS_DIAGRAM.md
│   ├── ER_DIAGRAM.md
│   └── USE_CASES.md
├── exports/
├── src/main/java/com/fooddonation/
│   ├── App.java
│   ├── config/
│   ├── dao/
│   ├── model/
│   ├── service/
│   ├── ui/
│   └── util/
├── src/main/resources/
│   ├── database.properties
│   └── database.properties.example
└── pom.xml
```

## Core Workflow

1. Donor logs in.
2. Donor uploads surplus food details with quantity, food type, expiry, pickup address, instructions, and image path.
3. JDBC DAO stores the donation in MySQL.
4. NGO logs in and views searchable available donations.
5. NGO accepts a donation and schedules pickup.
6. System creates a pickup request and verification QR token.
7. Donor confirms handover using the verification token.
8. Pickup status, donation status, notifications, and reports update from the database.

## Setup

1. Create the database:

```bash
mysql -u root -p < database/schema.sql
```

2. Edit database settings if needed:

```text
src/main/resources/database.properties
```

3. Run with Maven if available:

```bash
mvn exec:java
```

4. Or compile manually:

```bash
javac -d build/classes $(find src/main/java -name "*.java")
```

5. Run manually with MySQL Connector/J on the classpath:

```bash
java -cp "build/classes:src/main/resources:/path/to/mysql-connector-j-9.2.0.jar" com.fooddonation.App
```

On Windows, replace `:` with `;` in the classpath.

## Sample Logins

| Role | Email | Password |
| --- | --- | --- |
| Admin | `admin@fooddonation.local` | `Admin@123` |
| Donor | `donor@fooddonation.local` | `Donor@123` |
| NGO | `ngo@fooddonation.local` | `Ngo@123` |

## Features Implemented

- Role-based registration for donors, NGOs, and admins
- Password hashing with PBKDF2
- Secure login, logout, session-like dashboard routing, and forgot password reset
- Donor food donation CRUD with expiry validation and image path support
- NGO donation search by keyword, location, quantity, and food type
- Pickup generation, scheduling, status tracking, verification tokens, and QR image generation
- Donor handover confirmation and NGO delivery/completion updates
- Admin user approval, activation, suspension, donation monitoring, and pickup monitoring
- Dashboard analytics for users, donations, rescued food, NGOs, pickups, and expired food
- Notifications
- CSV and lightweight PDF export
- Dark mode Swing interface with sidebar navigation, cards, sortable tables, forms, and chart panel

## Notes

- The app uses prepared statements throughout the DAO and transactional pickup workflow.
- QR generation uses an in-project fallback renderer. If ZXing core is added to the runtime classpath, `QrCodeUtil` will use it automatically for standards-based QR images. QR image scanning is also wired in and requires ZXing core plus ZXing javase jars.
- Exported CSV, PDF, and QR images are written to `exports/`.
- Admin approval is required for donor and NGO registrations. The sample admin account is already approved.

## Main Packages

- `model`: entities and enums
- `dao`: JDBC persistence classes
- `service`: business logic and workflow orchestration
- `ui`: Swing screens and reusable dark UI helpers
- `util`: validation, hashing, date/time parsing, CSV/PDF/QR helpers

## Verification

This project was verified locally with:

```bash
javac -d build/classes $(find src/main/java -name "*.java")
```
