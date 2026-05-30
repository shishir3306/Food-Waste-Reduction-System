# Class Diagram Description

```mermaid
classDiagram
    class App {
        +main(String[] args)
    }

    class MainFrame {
        +showLogin()
        +showRegistration()
        +showDashboard(User)
    }

    class AuthService {
        +login(String, char[]) User
        +register(RegistrationRequest)
        +resetPassword(String) String
    }

    class DonationService {
        +addDonation(User, FoodDonation) int
        +updateDonation(User, FoodDonation)
        +cancelDonation(User, int)
        +myDonations(User) List
        +availableDonations(String, String, String, Double) List
    }

    class PickupService {
        +acceptDonation(User, int, LocalDateTime) int
        +pickupsFor(User) List
        +updateStatus(User, int, PickupStatus, String)
    }

    class ReportService {
        +stats(User) DashboardStats
        +monthlyAnalytics(User) List
        +exportCsv(User) Path
        +exportPdf(User) Path
    }

    class AdminService {
        +users() List
        +donations() List
        +pickups() List
        +approveUser(int)
        +suspendUser(int)
        +activateUser(int)
    }

    class UserDao
    class DonationDao
    class PickupDao
    class ReportDao
    class NotificationDao
    class Database

    class User
    class FoodDonation
    class PickupRequest
    class Notification
    class DashboardStats

    App --> MainFrame
    MainFrame --> AuthService
    MainFrame --> DonationService
    MainFrame --> PickupService
    MainFrame --> ReportService
    MainFrame --> AdminService
    AuthService --> UserDao
    DonationService --> DonationDao
    PickupService --> PickupDao
    PickupService --> Database
    ReportService --> ReportDao
    AdminService --> UserDao
    AdminService --> DonationDao
    AdminService --> PickupDao
    UserDao --> Database
    DonationDao --> Database
    PickupDao --> Database
    ReportDao --> Database
    NotificationDao --> Database
    UserDao --> User
    DonationDao --> FoodDonation
    PickupDao --> PickupRequest
```

## Layer Responsibilities

- UI layer: Swing screens, navigation, tables, forms, and user feedback.
- Service layer: validation, authorization, workflow rules, and transactions.
- DAO layer: JDBC queries and result mapping.
- Model layer: plain Java entities and enums.
- Utility layer: password hashing, input validation, date parsing, exports, and QR image generation.
