# Java Restaurant Management & Ordering System

A desktop **Fine-Dining Restaurant Management & Ordering System** (**M.A.T.H. Kitchen**) built with **Java Swing** and **MySQL (JDBC)** following Object-Oriented Programming (OOP) principles.

---

## Screenshots

### Welcome Screen
![M.A.T.H. Kitchen Home Screen](docs/screenshots/home.png)

### Interactive Fine-Dining Menu Catalog
![M.A.T.H. Kitchen Menu Catalog](docs/screenshots/menu.png)

### User Authentication
![M.A.T.H. Kitchen Sign In](docs/screenshots/login.png)

---

## Features

- **User Authentication (`AuthService`, `LoginPanel`, `SignupPanel`):** Register new accounts and sign in securely against a MySQL database.
- **Interactive Menu Catalog (`MenuPanel`, `MenuItem`):** Visual menu featuring dish photos, descriptions, prices, and quick add-to-cart controls.
- **Shopping Cart (`CartPanel`, `CartItem`):** Adjust item quantities, view live subtotals, and place orders.
- **Digital Invoice Generation (`InvoiceDialog`):** Displays a formatted receipt/invoice upon checkout.
- **Order History (`OrderHistoryPanel`, `OrderRepository`, `Order`):** Persists orders and line items in MySQL (`orders` and `order_items` tables) so users can review past orders.

---

## Tech Stack

- **Language & GUI:** Java (JDK 17+) & Java Swing
- **Database:** MySQL / MariaDB (e.g., via XAMPP)
- **Connectivity:** JDBC (`mysql-connector-j`)

---

## Prerequisites

1. **Java Development Kit (JDK 17 or newer)** installed (`javac` and `java` available in `PATH`).
2. **MySQL Server** (such as **XAMPP** with MySQL running on `localhost:3306`).
3. **MySQL Connector/J JDBC Driver** — download the platform-independent `.jar` from [MySQL Connector/J](https://dev.mysql.com/downloads/connector/j/) and place it at `mysql-connector-j-9.5.0/mysql-connector-j-9.5.0.jar` (or pass its path to `-cp`).

---

## Setup & How to Run

### 1. Create the Database
Import `RestaurantSystem/database.sql` in **phpMyAdmin** or MySQL CLI:
```sql
SOURCE RestaurantSystem/database.sql;
```
This creates the `restaurant_db` database with `users`, `orders`, and `order_items` tables plus a demo account (`user@example.com` / `1234`).

### 2. Configure Database Connection (if needed)
Default settings in `RestaurantSystem/DBConnection.java` match standard local XAMPP (`jdbc:mysql://localhost:3306/restaurant_db`, user `root`, empty password). Update them if your local MySQL credentials differ.

### 3. Compile & Run

- **On Windows (Quick Launch):**
  Run `run_restaurant.bat` (after placing `mysql-connector-j-9.5.0.jar` in `mysql-connector-j-9.5.0/`).

- **Manual Command Line:**
  ```bash
  javac RestaurantSystem/*.java
  java -cp ".;path/to/mysql-connector-j.jar" RestaurantSystem.RestaurantSystem
  ```
  *(On macOS/Linux, replace `;` with `:` in the classpath.)*

---

## Project Structure

```text
Java-Restaurant-Management-System/
├── run_restaurant.bat                      # Windows compile & launch helper script
├── README.md                               # Documentation
├── .gitignore                              # Excludes compiled .class files & driver jars
└── RestaurantSystem/
    ├── RestaurantSystem.java               # Main JFrame application entry point
    ├── DBConnection.java                   # MySQL JDBC connection helper
    ├── AuthService.java                    # Login & signup database logic
    ├── OrderRepository.java                # Order persistence (orders & order_items)
    ├── LoginPanel.java                     # Login screen UI
    ├── SignupPanel.java                    # Registration screen UI
    ├── MenuPanel.java                      # Menu catalog UI
    ├── CartPanel.java                      # Shopping cart UI
    ├── OrderHistoryPanel.java              # Past orders screen UI
    ├── InvoiceDialog.java                  # Checkout receipt dialog
    ├── MenuItem.java                       # Menu item model
    ├── CartItem.java                       # Cart line-item model
    ├── Order.java                          # Order model
    ├── database.sql                        # MySQL schema & sample user
    └── *.jpg / *.png                       # Menu dish images & restaurant logo
```
