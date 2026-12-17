# 📦 StockMaster — Desktop Stock & Invoicing Management

<p align="center">
  <img src="https://images.unsplash.com/photo-1586528116311-ad8dd3c8310d?auto=format&fit=crop&w=1400&q=80" alt="StockMaster Banner" width="100%" />
</p>

<p align="center">
  <a href="https://www.java.com/"><img src="https://img.shields.io/badge/Java-ED8B00?style=for-the-badge&logo=openjdk&logoColor=white" alt="Java"/></a>
  <a href="https://openjfx.io/"><img src="https://img.shields.io/badge/JavaFX-2E86C1?style=for-the-badge&logo=java&logoColor=white" alt="JavaFX"/></a>
  <a href="https://www.mysql.com/"><img src="https://img.shields.io/badge/MySQL-4479A1?style=for-the-badge&logo=mysql&logoColor=white" alt="MySQL"/></a>
  <a href="https://maven.apache.org/"><img src="https://img.shields.io/badge/Maven-C71A36?style=for-the-badge&logo=apache-maven&logoColor=white" alt="Maven"/></a>
  <img src="https://img.shields.io/badge/Architecture-Layered-6f42c1?style=for-the-badge" alt="Layered Architecture"/>
</p>

<p align="center">
  <img src="https://media.giphy.com/media/qgQUggAC3Pfv687qPC/giphy.gif" alt="Coding animation" width="520"/>
</p>

---

## ✨ About the Project

**StockMaster** is a desktop application for small businesses to manage **products, categories, customers, suppliers, inventory movements, physical inventory, and invoices** — with reliable stock updates powered by **MySQL transactions**.

Built as a **Master 1 (MP2L)** academic project, it emphasizes **clean OOP design**, a **JavaFX UI**, and a **separation between UI, business logic, and data access (DAO/JDBC)**.

> 🎓 **Program:** 1st year Master MP2L  
> 🏫 **Institutions:** Université Virtuelle de Tunis & Institut Supérieur d’Informatique  
> 👨‍🏫 **Supervisor:** Sahbi Bahroun (Maître de Conférences en Informatique)

---

## 🚀 Key Features

- 🔐 **Authentication** (login screen, safe password handling guidance)
- 🗂️ **Categories** management (create, edit, list, search, safe disable rules)
- 📦 **Products** CRUD + search + low-stock alerts (unique reference, validated prices/thresholds)
- 👥 **Customers** & 🏭 **Suppliers** management
- 🔄 **Stock movements**: **IN**, **OUT**, **ADJUSTMENT** (positive/negative), full traceability
- 🧾 **Invoicing**: multi-line invoices, automatic totals (HT/TVA/TTC), invoice history
- ✅ **Transactional sales**: stock is decremented only when the invoice is fully valid (rollback on error)
- 📊 **Dashboard**: KPIs + low-stock list + quick navigation
- 🧮 **Physical inventory**: compare theoretical vs physical quantities and record adjustments

---

## 🧱 Tech Stack

| Layer | Technology |
|------|------------|
| Language | Java (JDK compatible with chosen JavaFX version) |
| UI | JavaFX (+ optional Scene Builder, FXML/CSS) |
| Database | MySQL |
| Data Access | JDBC (prepared statements, transactions) |
| Build | Maven (`pom.xml`) |
| VCS (recommended) | Git |

---

## 🏗️ Suggested Architecture (Layered)

```
src/main/java (example)
├── model        # Product, Category, Customer, Supplier, Invoice, InvoiceLine, StockMovement, ...
├── controller   # JavaFX controllers (UI events only)
├── service      # Business rules & transactions (e.g. InvoiceService, StockService)
├── dao          # JDBC repositories/DAOs (MySQL)
└── util         # DB connection, validation, helpers

src/main/resources
├── fxml         # Screens (Login, Dashboard, Products, ...)
└── css          # Stylesheets
```

**Core rule:** JavaFX controllers should **not** contain raw SQL. Business transactions (e.g. validating an invoice + updating stock) belong in the **service layer**.

---

## 🗄️ Database (Overview)

Main tables (minimum expected):

- `categorie`, `produit`
- `client`, `fournisseur`
- `facture`, `ligne_facture`
- `mouvement_stock`
- `utilisateur` (if authentication is implemented)

**Important notes**
- Use appropriate **DECIMAL** types for money and quantities rules as defined in the spec.
- Keep **invoice line prices** snapshoted so later catalog price changes do not alter old invoices.
- Enforce integrity with **foreign keys** and validate business rules in services.

> 📌 Provide a SQL script to create the schema and seed demo data (recommended file: `database/schema.sql` / `database/seed.sql`).

---

## ✅ Business Rules (Must-Haves)

- A product has a **unique reference**, name, category, purchase/sale price, stock quantity, minimum alert threshold, and active status.
- A sale **cannot** be validated if requested quantity exceeds available stock.
- An invoice has a **header + one or more lines**.
- Validating an invoice and updating stock must happen in a **SQL transaction** (rollback on any failure).
- Money values should be handled with a proper type in Java (e.g. **`BigDecimal`**).
- Every stock entry/exit/adjustment must be **traceable** (`mouvement_stock`).

---

## 🖥️ UI Screens (Target)

- **Login** — credentials + error messages
- **Dashboard** — KPIs, low-stock table, quick links
- **Products** — table, search, form, category dropdown, actions
- **Customers / Suppliers** — tables + forms + search
- **Stock Movements** — product selector, type, quantity, reason, history
- **Inventory** — theoretical vs physical, computed difference, adjustment validation
- **Invoicing** — customer, lines, HT/TVA/TTC, validate, view invoices

<p align="center">
  <img src="https://media.giphy.com/media/3oKIPEqDGUULpEU0aQ/giphy.gif" alt="Dashboard animation" width="520"/>
</p>

---

## ⚙️ Getting Started

### Prerequisites

- **JDK** (version compatible with your JavaFX setup)
- **IntelliJ IDEA** / Eclipse / VS Code
- **JavaFX** (via Maven recommended)
- **MySQL Server** + **MySQL Workbench** (optional)
- **Maven**

Verify Java:

```bash
java -version
javac -version
```

### 1) Clone the repository

```bash
git clone <your-repo-url>
cd "miniProjetJava M1"
```

### 2) Create the database

1. Start MySQL.
2. Create a database (example): `stockmaster`.
3. Import your SQL script (schema + demo data) using MySQL Workbench or CLI.

### 3) Configure database connection (do NOT commit secrets)

Create/update your config (example pattern) and **never commit real passwords**. Typical approaches:
- a `config.properties` file ignored by Git, or
- environment variables loaded by your `util`/connection class.

Example (illustrative):

```properties
db.url=jdbc:mysql://localhost:3306/stockmaster?useSSL=false&serverTimezone=UTC
db.user=YOUR_USER
db.password=YOUR_PASSWORD
```

### 4) Run the app (Maven)

If your project is configured with the JavaFX Maven plugin, run:

```bash
mvn clean javafx:run
```

> If your `pom.xml` uses a different main class or plugin configuration, follow the commands defined in your project.

---

## 🧪 Suggested Test Scenarios (from spec)

| ID | Scenario | Expected |
|----|----------|----------|
| T1 | Add a valid product | Product saved |
| T2 | Add a duplicate reference | Rejected |
| T3 | Negative price | Rejected |
| T4 | Stock entry of +10 | Stock increases by 10 |
| T5 | Stock out greater than available | Rejected |
| T6 | Inventory with difference | Adjustment saved + stock updated |
| T7 | Invoice with sufficient stock | Invoice + lines saved |
| T8 | Invoice with no lines | Rejected |
| T9 | Sell more than available stock | Rejected |
| T10 | Error during save | Transaction rolled back |
| T11 | Product movement history | Movements displayed |
| T12 | Change catalog price after sale | Old invoice unchanged |

---

## 📁 Recommended Repository Contents

- `pom.xml`
- `src/` (application source)
- `database/` SQL scripts (schema + demo data)
- UML diagrams (class diagram, ER/model)
- Screenshots of main UI screens
- This `README.md`

---

## 🤝 Contributing / Academic Notes

This repository is prepared for an academic deliverable. If you extend it:
- Keep **services** responsible for transactions and business rules.
- Use **prepared statements** everywhere.
- Validate inputs on both UI and service layers.

---

## 📄 License

Academic project — use according to your course/university guidelines.

---

<p align="center">
  Made with ☕ and JavaFX — <strong>StockMaster</strong>
</p>