# SmartKitchen: Kitchen Inventory and Expiry Tracking System

BAXU 3113 Object Oriented Programming project (Group B).
A Java Swing desktop app that helps hostel and home users track food, use it before it expires, and reduce food waste.

## Features
- Log in (passwords stored as SHA-256 hashes)
- **View** all items, colour-coded by urgency, with days left
- **Search** items by name
- **Add / Edit** items (category, quantity, unit price, expiry date, minimum stock) with input validation
- **Soft delete**: Delete sets `is_deleted = 1`; the row stays in the database
- **Expiry alerts** grouped as Expired, within 3 days, within 7 days, plus a warning banner on the dashboard
- **Recipe suggestions** ranked by how many expiring items they use, showing which other ingredients are in stock
- **Waste cost** (quantity x unit price) saved in a waste log when an item is marked as thrown away
- **Analytics**: monthly waste bar chart (JFreeChart)
- **Automatic shopping list** of items below minimum stock, exported as a PDF (OpenPDF)

## Requirements
- JDK 17 or newer
- Apache Maven 3.8 or newer (downloads the libraries automatically)

## Run
```bash
mvn compile exec:java
```
The database file `smartkitchen.db` is created in the folder you run the command from, with sample data.

**Sample login:** username `student01`, password `password123`

To reset the data, close the app and delete `smartkitchen.db`.

## Run the unit tests
```bash
mvn test
```

## Project structure (MVC)
```
src/main/java/com/smartkitchen/
├── Main.java
├── model/        Item, Category, User, Recipe, RecipeSuggestion, Urgency
├── view/         LoginFrame, DashboardFrame, ItemsPanel, ItemFormDialog,
│                 ExpiryAlertsPanel, RecipePanel, AnalyticsPanel, UiTheme, UiUtil
├── controller/   LoginController, ItemController, ExpiryController,
│                 RecipeController, AnalyticsController
├── dao/          DatabaseConnection, UserDAO, CategoryDAO, ItemDAO,
│                 RecipeDAO, WasteLogDAO, DataAccessException
└── util/         ExpiryCalculator, CostCalculator, DateUtil, FormatUtil,
                  PasswordUtil, PdfExporter
src/main/resources/schema.sql   database tables and sample data
src/test/java/                  JUnit tests for the calculation module
docs/TEST_CASES.md              functional test cases
docs/screenshots/               screens for the slides
```
Views never run SQL. Controllers connect views to DAOs. DAOs are the only classes that use JDBC.

## Database (6 tables)
`users`, `categories`, `items`, `recipes`, `recipe_ingredients`, `waste_log`.
See `database/schema.sql`.

## Calculation module
| Calculation | Formula | Class |
|---|---|---|
| Days left | expiry date - today | `ExpiryCalculator` |
| Waste cost (RM) | quantity x unit price | `CostCalculator` |
| Quantity to buy | minimum stock - current stock | `CostCalculator` |

## Third-party libraries
- **JFreeChart**: waste cost bar chart
- **OpenPDF**: shopping list PDF
- **sqlite-jdbc**: database driver

## Team
Harish Raj A/L Ragavan, Mohamad Syafiq Bin Abdul Rahman, Nadrah Binti Rosli, Nik Irdina A'dlin Bt Nik Hazin
