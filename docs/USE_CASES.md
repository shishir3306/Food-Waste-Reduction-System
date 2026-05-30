# Use Case Descriptions

## UC-01 Register User

- Actors: Donor, NGO, Admin
- Preconditions: User is not logged in.
- Main flow: User opens registration, selects role, enters organization and contact details, submits form.
- Result: Account is stored in MySQL. Donor and NGO accounts remain pending until admin approval.

## UC-02 Login

- Actors: Donor, NGO, Admin
- Preconditions: Account exists, is active, and is approved.
- Main flow: User enters email and password. System verifies PBKDF2 hash and opens role-based dashboard.
- Result: User accesses the appropriate workspace.

## UC-03 Add Food Donation

- Actor: Donor
- Preconditions: Donor is logged in.
- Main flow: Donor enters food name, quantity, type, preparation date, expiry, pickup address, handling notes, and optional image path.
- Result: Donation is stored as `AVAILABLE` and visible to NGOs.

## UC-04 Search Available Donations

- Actor: NGO
- Preconditions: NGO is logged in.
- Main flow: NGO filters by keyword, location, quantity, expiry order, and food type.
- Result: Matching non-expired available donations appear in a sortable table.

## UC-05 Accept Donation

- Actor: NGO
- Preconditions: Donation is available and not expired.
- Main flow: NGO selects donation and schedules pickup.
- Result: Donation becomes `ACCEPTED`, pickup request is created, QR token is generated, and notifications are sent.

## UC-06 Confirm Handover

- Actors: Donor, NGO
- Preconditions: Pickup exists and is accepted.
- Main flow: NGO presents verification code/QR. Donor enters code and confirms handover.
- Result: Pickup and donation statuses change to `PICKED_UP`.

## UC-07 Complete Pickup

- Actor: NGO or Admin
- Preconditions: Food has been picked up.
- Main flow: NGO marks delivered, then completed.
- Result: Records update to `DELIVERED` and `COMPLETED`, and analytics count rescued food.

## UC-08 Manage Users

- Actor: Admin
- Preconditions: Admin is logged in.
- Main flow: Admin views users, approves registrations, suspends fraudulent users, or reactivates accounts.
- Result: User access is controlled centrally.

## UC-09 Generate Reports

- Actors: Donor, NGO, Admin
- Preconditions: User is logged in.
- Main flow: User opens Reports, reviews cards and monthly chart, exports CSV or PDF.
- Result: Report files are written to `exports/`.

## UC-10 Forgot Password

- Actor: Any registered user
- Preconditions: Account email exists.
- Main flow: User enters email on login screen.
- Result: System creates a temporary password and stores its hash.
