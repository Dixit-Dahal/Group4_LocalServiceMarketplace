# Setyu • MySQL demonstration and verification

The Java application uses one local MySQL schema, localservicemarketplace, on port 3306. Database.MySqlConnection prompts privately at first use. The regular application does not automatically switch to H2. Register accounts inside Setyu. The MySQL user is a separate database login. Use a restricted application account with only the needed table privileges. Reserve DDL permissions for setup. Never package credentials or Stripe secrets.

## Workbench order

1. Existing configured laptop installation needs no setup. For a fresh installation on MySQL 8.0.30 or later open 00_schema.sql and then 01_categories.sql in MySQL Workbench. Run each whole file in order. Refresh Schemas. Setup creates missing objects and adds only missing reference categories. It does not change pre-existing definitions. Inspect pre-existing tables before deploying to another installation.
2. For an isolated SQL walkthrough only, open a fresh, dedicated Workbench connection to a disposable MySQL server on a different port from 3306. Run 00 and 01 there. In the same session run SET @setyu_demo=1; then execute files 02 through 17 in ascending order, once per run. Leave Workbench safe updates enabled. Do not mix these tabs with unsaved transactions or run individual destructive fragments. Variables carry generated IDs between tabs. On interruption immediately run ROLLBACK; and disconnect. Never use demonstration DML on a shared or real database.
3. Tab 02 starts one transaction with random synthetic identifiers and unusable login placeholders. Savepoints allow removal, cancellation and checkout expiry to be demonstrated without losing the fixture. Tab 17 rolls back and checks the fixture count. Sequence counters can advance. Authentication uses the Java password verifier. Logout closes the authenticated window and requires no stored session row. Tab 15 simulates database state only. Only a verified test-mode Stripe response may record payment in the application.
4. In NetBeans 31 use JDK 26, open Group4_LocalServiceMarketplace, Clean and Build and Run Project. Register each role, sign in as a provider and add a skill, experience and active listing. As customer, use Services to discover a listing, submit a request, edit your profile and use My Requests to assign a provider. Confirm and complete a due booking as the assigned provider. Review as the customer. Cancellations preserve history. Use only disposable test records for a write demonstration.

## Relationships and Java entry points

| Files and stories | Keys and relationships | Application |
|---|---|---|
| 02–04 • US01–03 | users.id, unique email, provider_accounts.user_id references users.id and identifies providers | RegisterController, UserData, UserDao, PBKDF2 with random salt, 600000 iterations and parameterized queries |
| 05 • US04 | customer_profiles.user_id and customer_addresses.user_id each reference one users.id | ProfileController, ProfileDao, MarketDao |
| 06–08 • US05–07 | provider_entries.id, provider_id references provider_accounts, category references market_categories.label, unique provider + kind + title | MarketView, MarketDao, owner-scoped CRUD |
| 09–12 • US08–11 | Active listings, skills and grouped booking ratings joined by provider | Services and search, MarketDao.search |
| 13 • US12 | service_requests.id, customer user_id, category references the category label on fresh installs | ServiceRequestController, ServiceRequestDao, BookingDao |
| 14 • US13 | bookings.request_id is both PK and FK to service_requests, provider_id references provider_accounts | RequestActions and BookingDao lock and validate transitions |
| 15 • US14 | booking_terms.request_id references bookings, unique checkout_id, agreed amount and paid_at | Checkout, test mode only |
| 16–17 • US15–16 | bookings.completed_at, rating and review share the booking key | BookingController, BookingDao and RequestActions check provider ownership, dates and completed status |

## Verified scope

The workbook Agile User Story tab defines US01 through US16. The current application and SQL were checked against these features. These results cover the stated cases rather than every possible UI interaction.

- All 18 files ran on disposable MySQL 8.0.30. Each of the 99 SQL statements executed separately over JDBC in sequence on both passes, including DDL, category seeding, transaction controls, queries and writes. The test checked result presence, DML counts, completion, payment simulation and rollback. The server was stopped.
- 82 application checks passed on isolated MySQL with only the localhost port changed for the test build. The same 82 passed on in-memory H2 in MySQL mode. Tests used the project main class, Swing controls and DAO calls. Logs are included. The signed-in Services button now opens discovery and Use in request populated the form. Provider CRUD, ownership, filters, duplicate rejection, login, logout, profile, cancellation, completion and reviews were exercised.
- Live MySQL metadata and schema probes were read-only. Nine tables, nine primary keys, nine foreign keys and three unique constraints were reported. Six categories, one labeled demo provider and six active demo listings were found. Fresh setup adds the request category FK and status checks. Existing installations retain their definitions. Request creation and editing validate categories against the database. No live schema or record changes were made.
- The active NetBeans Ant clean build and run succeeded with Get Started with Setyu. All four GUI Builder forms matched the backup. IDE F6 and Workbench tab interaction were not independently verified. The SQL files are ready to open manually.
- Seven synthetic Stripe verification tests passed including mismatched amounts and IDs. Missing Stripe configuration rejected payment. An external Stripe test checkout, browser return and actual payment remain unverified. This is a classroom desktop system with application-layer role checks, not a public deployment with an independent authentication server.
