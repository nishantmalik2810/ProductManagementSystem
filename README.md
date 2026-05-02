# 🛒 Product Management System

<div align="center">

![Java](https://img.shields.io/badge/Java-ED8B00?style=for-the-badge&logo=openjdk&logoColor=white)
![Swing](https://img.shields.io/badge/Java%20Swing-GUI-blue?style=for-the-badge&logo=java&logoColor=white)
![OOP](https://img.shields.io/badge/OOP-Concepts-green?style=for-the-badge)
![License](https://img.shields.io/badge/License-MIT-yellow?style=for-the-badge)

**A fully-featured desktop inventory management application built with Java Swing — demonstrating core Object-Oriented Programming principles.**

</div>

---

## 📋 Table of Contents

- [Overview](#-overview)
- [Features](#-features)
- [OOP Concepts Demonstrated](#-oop-concepts-demonstrated)
- [Project Structure](#-project-structure)
- [Screenshots](#-screenshots)
- [Getting Started](#-getting-started)
- [How to Use](#-how-to-use)
- [Technologies Used](#-technologies-used)
- [Author](#-author)

---

## 🌟 Overview

The **Product Management System** is a desktop GUI application built using **Java** and **Java Swing**. It allows users to manage a product inventory with full **CRUD** (Create, Read, Update, Delete) operations, live search/filter functionality, stock status indicators, inventory statistics, and a weekly sales chart — all in a clean, user-friendly interface.

This project was developed as part of an **Object-Oriented Programming (OOP)** course to demonstrate key OOP principles such as **Encapsulation**, **Abstraction**, **Inheritance**, and **Polymorphism** through a real-world application.

---

## ✨ Features

| Feature | Description |
|---|---|
| ➕ **Add Product** | Add new products with name, category, price, and stock quantity |
| ✏️ **Edit Product** | Update any existing product's details via a modal form |
| 🗑️ **Delete Product** | Remove products from inventory with confirmation |
| 🔍 **Search & Filter** | Live keyword search with category dropdown filtering |
| 📊 **Dashboard Stats** | Real-time totals: product count, total stock, inventory value |
| 🟢 **Stock Status** | Automatic status labels — *In Stock*, *Low Stock*, *Out of Stock* |
| 📈 **Sales Chart** | Built-in bar chart visualizing weekly sales (Mon–Sun) |
| 💰 **INR Pricing** | Prices displayed in Indian Rupee (₹) format |

---

## 🧩 OOP Concepts Demonstrated

### 1. 🔒 Encapsulation
The `Product` class encapsulates all product-related data (`id`, `name`, `category`, `price`, `stock`) using **private fields** and exposes them only through **public getters and setters**.

```java
public class Product {
    private int id;
    private String name;
    private double price;
    private int stock;

    public String getName() { return name; }
    public void setPrice(double price) { this.price = price; }
}
```

### 2. 🎭 Abstraction
The `ProductManager` class abstracts all business logic (add, delete, search, stats) away from the UI layer. The `MainFrame` (view) only interacts with `ProductManager` through clean, high-level method calls.

```java
manager.addProduct(name, category, price, stock);
manager.deleteProduct(id);
manager.search(keyword, category);
```

### 3. 🏛️ Inheritance
`ProductForm` extends `JDialog`, and `MainFrame` extends `JFrame` — both inheriting the full power of Java Swing's window management while extending with custom behavior.

```java
public class MainFrame extends JFrame { ... }
public class ProductForm extends JDialog { ... }
```

### 4. 🔄 Polymorphism
Java Swing event listeners and the Stream API's lambda expressions demonstrate runtime polymorphism. The `toTableRow()` method in `Product` polymorphically converts product data into a format suitable for `JTable`.

```java
products.stream()
    .filter(p -> p.getCategory().equals(category))
    .collect(Collectors.toList());
```

---

## 📁 Project Structure

```
ProductManagementSystem/
│
├── Main.java              # Entry point — launches the application on the Event Dispatch Thread
├── Product.java           # Entity class — encapsulates product data with getters/setters
├── ProductManager.java    # Business logic — CRUD operations, search, statistics, sales tracking
├── ProductForm.java       # Modal dialog — form for adding/editing products with validation
├── MainFrame.java         # Main UI — Swing JFrame with table, dashboard, chart, and controls
│
├── OOPS_PRESENTATION.pptx # Project presentation slides
├── .gitignore             # Excludes compiled .class files and IDE metadata
└── README.md              # Project documentation
```

### Class Responsibilities

```
┌─────────────┐     uses     ┌──────────────────┐     manages    ┌─────────┐
│  MainFrame  │ ──────────► │  ProductManager   │ ─────────────► │ Product │
│  (View/UI)  │             │  (Business Logic) │                │ (Model) │
└─────────────┘             └──────────────────┘                └─────────┘
       │
       │  spawns
       ▼
┌─────────────┐
│ ProductForm │
│  (Dialog)   │
└─────────────┘
```

---

## 🚀 Getting Started

### Prerequisites

- **Java JDK 8 or higher** — [Download from Oracle](https://www.oracle.com/java/technologies/downloads/) or use OpenJDK
- A terminal / command prompt

### Verify Java Installation

```bash
java -version
javac -version
```

### Clone the Repository

```bash
git clone https://github.com/nishantmalik2810/ProductManagementSystem.git
cd ProductManagementSystem
```

### Compile the Project

```bash
javac Main.java Product.java ProductManager.java ProductForm.java MainFrame.java
```

### Run the Application

```bash
java Main
```

---

## 📖 How to Use

1. **Launch** the application — it opens with 3 sample products pre-loaded.
2. **Add a Product** — Click the **"Add Product"** button, fill in the form, and click Save.
3. **Edit a Product** — Select a row in the table, then click **"Edit"**.
4. **Delete a Product** — Select a row and click **"Delete"** (confirmation required).
5. **Search** — Type in the search box to filter by product name in real-time.
6. **Filter by Category** — Use the category dropdown to narrow results.
7. **View Stats** — The dashboard at the top shows total products, stock, and inventory value.
8. **Sales Chart** — View the weekly sales bar chart updated each time a sale is recorded.

### Stock Status Indicators

| Stock Level | Status |
|---|---|
| 0 units | 🔴 Out of Stock |
| 1 – 5 units | 🟡 Low Stock |
| 6+ units | 🟢 In Stock |

---

## 🛠️ Technologies Used

| Technology | Purpose |
|---|---|
| **Java SE** | Core programming language |
| **Java Swing** | Desktop GUI framework |
| **Java AWT** | Graphics rendering (sales chart) |
| **Java Stream API** | Functional-style data filtering & aggregation |
| **java.time API** | Day-of-week detection for sales recording |

---

## 👨‍💻 Author

**Nishant Malik**

[![GitHub](https://img.shields.io/badge/GitHub-nishantmalik2810-181717?style=for-the-badge&logo=github)](https://github.com/nishantmalik2810)

---

## 📄 License

This project is licensed under the **MIT License** — feel free to use and modify it for educational purposes.

---

<div align="center">
  <i>Built with ❤️ as part of an OOP Course Project</i>
</div>
