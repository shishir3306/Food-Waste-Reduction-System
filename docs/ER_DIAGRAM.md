# ER Diagram Description

```mermaid
erDiagram
    USERS ||--o| DONORS : "has donor profile"
    USERS ||--o| NGOS : "has NGO profile"
    USERS ||--o| ADMIN : "has admin profile"
    USERS ||--o{ FOOD_DONATIONS : "creates"
    USERS ||--o{ FOOD_DONATIONS : "accepts as NGO"
    FOOD_DONATIONS ||--o| PICKUP_REQUESTS : "generates"
    USERS ||--o{ PICKUP_REQUESTS : "donor"
    USERS ||--o{ PICKUP_REQUESTS : "NGO"
    USERS ||--o{ NOTIFICATIONS : "receives"
    USERS ||--o{ REPORTS : "generates"

    USERS {
        int id PK
        string organization_name
        string contact_person
        string email UK
        string phone
        text address
        string password_hash
        enum role
        boolean approved
        boolean active
        timestamp created_at
    }

    DONORS {
        int id PK
        int user_id FK
        string donor_type
        string license_number
        decimal rating
    }

    NGOS {
        int id PK
        int user_id FK
        string registration_number
        string service_area
        int capacity_per_day
        boolean verified
    }

    ADMIN {
        int id PK
        int user_id FK
        string designation
    }

    FOOD_DONATIONS {
        int id PK
        int donor_id FK
        string food_name
        string quantity
        decimal quantity_value
        string food_type
        datetime preparation_date
        datetime expiry_date
        text pickup_address
        text handling_instructions
        string image_path
        enum status
        int accepted_by_ngo_id FK
    }

    PICKUP_REQUESTS {
        int id PK
        int donation_id FK
        int donor_id FK
        int ngo_id FK
        datetime scheduled_at
        enum status
        string qr_code
        datetime accepted_at
        datetime picked_up_at
        datetime delivered_at
        datetime completed_at
    }

    NOTIFICATIONS {
        int id PK
        int user_id FK
        string title
        text message
        boolean is_read
        timestamp created_at
    }

    REPORTS {
        int id PK
        int generated_by FK
        string report_type
        string file_path
        timestamp generated_at
    }
```

## Normalization

- Common login and contact data lives in `users`.
- Role-specific data is separated into `donors`, `ngos`, and `admin`.
- Donations reference donor users and optionally the accepting NGO user.
- Pickup requests reference one donation, one donor, and one NGO.
- Notifications and generated report records are user-owned.

## Relationship Summary

- One user can have one role profile.
- One donor can create many food donations.
- One NGO can accept many donations.
- One accepted donation generates one pickup request.
- One user can receive many notifications and generate many reports.
