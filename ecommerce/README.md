# shopeva.com — Modern Fashion & Lifestyle E-Commerce Platform

A full-stack clothing & lifestyle e-commerce platform for **shopeva.com**, built with **Java 27**, **Spring Boot 4.0.10**, **Spring Security (JWT)**, **Spring Data JPA**, **MySQL 8.0**, and an interactive **HTML5 / CSS3 / Vanilla ES6+** storefront and **Admin Console**.

---

## Key Features

### Customer Storefront
- **Kinetic 193-Frame Studio Hero:** Seamless pure-white HTML5 `<canvas>` lookbook with 24fps auto-play, interactive drag/swipe frame scrubbing, and chapter jump pills (`Men`, `Kids`, `Women`, `All 6 Finale`).
- **Lifestyle & Occasion Collections:** Dedicated sections and filters for **Men**, **Women**, **Kids**, **Trip & Travel**, **Festivals**, **Marriage & Wedding**, **Accessories**, **Sandals**, **Shoes**, **New Arrivals**, and **Offers & Deals**.
- **Product Details (Opens in New Tab):** Multi-image gallery, interactive **3D / 360° Rotate** viewer, **localized hover/touch loupe zoom**, **Size Guide & Fit Assistant** modal, live stock indicator, and exact shipping/delivery dates.
- **Shopping Bag, Promo Codes & Wishlist:** Persistent MySQL-backed cart, live promo code engine (`SAVE10`, `SLIKK10`, `DROP200`, `FREESHIP`), and one-click wishlist toggling.
- **Dynamic QR Online Payment & Exact Shipping Dates:** Online payments (`UPI`, `CARD`, `NET_BANKING`) generate a unique scannable UPI QR code with random transaction reference, countdown timer, and order confirmation prompt, alongside exact shipping and delivery dates.
- **Printable GST Tax Invoice (`/invoice.html`):** Standard printable/PDF-ready invoice with 12% GST (`CGST 6%` + `SGST 6%`) breakdown, discount summary, and itemized table.
- **Live Order Tracking:** 5-step visual order progress stepper (`Placed` → `Confirmed` → `Packed` → `Shipped` → `Delivered`) in `profile.html`.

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

