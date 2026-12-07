# SLIKK — Modern Clothing E-Commerce Management System

A full-stack clothing e-commerce platform inspired by **SLIKK**, built with **Java 27**, **Spring Boot 4.0.10**, **Spring Security (JWT)**, **Spring Data JPA**, **MySQL 8.0**, and a responsive **HTML5 / CSS3 / Vanilla ES6+** storefront and **Admin Console**.

---

## Key Features

### Customer Storefront
- **Modern Editorial UI:** Slikk-inspired opening intro animation, marquee ticker, Men/Women promo splits, and responsive mobile-first design.
- **Catalog & Discovery:** Filter by Men / Women / Unisex, category chips, live search, and sorting (Newest, Price Low–High, Price High–Low, Biggest Discount).
- **Product Details:** Multi-image gallery, interactive size & color selection pills, live stock indicator, discount pricing, and fabric/care info.
- **Shopping Bag & Wishlist:** Persistent MySQL-backed cart with quantity management, free shipping threshold calculation, and one-click wishlist toggling.
- **Checkout & Orders:** Saved shipping addresses, payment method selection (`UPI`, `CARD`, `NET_BANKING`, `COD`), atomic stock deduction, order history, and order cancellation (with stock restoration).

### Admin Console (`/admin.html`)
- **Dedicated Dark-Sidebar Dashboard:** Distinct from the customer storefront with KPI cards (Revenue, Orders, Active Products, Low Stock Alerts, Categories, Users).
- **Product & Inventory Management:** Add, edit, and archive clothing products with stock tracking.
- **Image Uploads:** Multipart file upload (`POST /api/admin/upload`) serving images from `/uploads/**`, plus external URL support.
- **Category, Order & User Management:** Manage categories, update order statuses (`PLACED` → `CONFIRMED` → `PACKED` → `SHIPPED` → `DELIVERED` / `CANCELLED`), and activate/suspend users.
- **Order SMS Alerts:** Configurable `NotificationService` supporting **Fast2SMS** and **Twilio** (with console log fallback).

---

## Tech Stack
- **Backend:** Java 27, Spring Boot 4.0.10, Spring Web MVC, Spring Security, Spring Data JPA, Hibernate 7, JJWT (`0.12.6`), Bean Validation
- **Database:** MySQL 8.0 (plus H2 in-memory MySQL-mode for automated tests)
- **Frontend:** HTML5, CSS3, Vanilla JavaScript (ES Modules)

---

## Database Schema
11 relational tables (auto-managed by Hibernate `ddl-auto=update`, full SQL reference in [`docs/schema.sql`](docs/schema.sql)):
`users`, `categories`, `products`, `product_images`, `carts`, `cart_items`, `wishlist`, `addresses`, `orders`, `order_items`, `payments`.

---

## Getting Started

### Prerequisites
- **Java 27**
- **MySQL 8.0** running on `localhost:3306`

### 1. Configure Environment / Database
Update `src/main/resources/application.properties` or set environment variables:
```powershell
$env:DB_USERNAME="root"
$env:DB_PASSWORD="your_mysql_password"
```
*(Optional)* To enable live SMS order alerts via Fast2SMS or Twilio:
```powershell
$env:SMS_PROVIDER="FAST2SMS"
$env:FAST2SMS_API_KEY="your_api_key"
$env:ADMIN_ALERT_PHONE="+917899198471"
```

### 2. Run Automated Tests
```powershell
.\mvnw.cmd test
```

### 3. Run the Application
```powershell
.\mvnw.cmd spring-boot:run
```
Open **http://localhost:8080** in your browser.

---

## Demo Accounts (Seeded Automatically)
| Role | Email | Password |
| :--- | :--- | :--- |
| **Admin** | `admin@slikk.in` | `Admin@123` |
| **Customer** | `riya@slikk.in` | `Customer@123` |
