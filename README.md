# YourSnacks

YourSnacks is a full-stack snack shop built with Angular and Spring Boot. Shoppers can browse products, choose a pack size, manage a cart, and place a simulated order. The admin panel manages the same catalog, customer accounts, stock, and orders that appear in the storefront.

## Run locally

You’ll need IntelliJ IDEA, JDK 21, and Node.js with npm. The first run needs an internet connection to download dependencies.

1. Extract the project and open the **YourSnacks** folder in IntelliJ. Choose the folder that contains `pom.xml`.
2. Select **JDK 21** as the project SDK and let IntelliJ finish loading Maven. The project uses Java 17 language features and does not require preview mode.
3. Open `src/main/java/com/example/demo/YourSnacksApplication.java` and click the green **Run** button beside `main`. Wait until the console shows `Started YourSnacksApplication`.
4. On Windows, double-click **Start storefront.cmd** in the project folder. On the first run, it installs the frontend dependencies and starts Angular.
5. Open [the storefront](http://localhost:4200). Keep the backend and storefront running while you use the shop.

The backend runs on port `8080`, and Angular runs on port `4200`. To run the shop again, repeat steps 3–5. Your local database keeps the catalog, accounts, stock changes, and orders between runs.

### Admin login

The first backend run creates a local admin account. Open `data/local-demo/login.properties`, then sign in through the storefront with the username `admin` and the value of `admin.password`. Each local installation generates its own password. Keep this file private.

To try the customer experience, register a separate account. To try guest checkout, open the storefront in a private browser window.

## Features

| Area | Features |
| --- | --- |
| Storefront | Search products, browse categories, view product details, select pack sizes, and check stock availability. |
| Cart and checkout | Add and remove items, adjust quantities, review totals, and place a simulated order using delivery details. |
| Order history | Customers can review past purchases after signing in. Guests can look up an order in the browser session where they placed it. |
| Catalog management | Add and edit products, manage photos and pack options, organize categories, update stock, and choose featured products. |
| Customer management | Search customers, filter by account status, review order history and spending, and manage account access. |
| Order management | Filter orders by status or date, inspect delivery details and line items, and mark orders as shipped, delivered, or cancelled. |
| Dashboard | Review revenue, monthly sales, pending orders, bestsellers, and products running low on stock. |

## How checkout works

Spring Boot calculates the total from the selected products, pack prices, and quantities. A successful checkout deducts stock and saves each order line with its purchase price. Editing a product later leaves earlier receipts intact.

Each order has a short reference such as `ORD-1`. The same reference appears on the receipt, in order history, and in the admin panel. Cancelling a pending order restores its stock. Cancelled orders remain in the order count and are excluded from sales revenue.

Checkout is simulated. It collects delivery information and does not request card details or process payments.

## Five-minute demo

These figures apply to a freshly initialized catalog.

1. **Place a guest order.** In a private browser window, add one **Cranberry Trail Mix** at €2.40 and two **Cacao Oat Bites – Sharing pouch** packs at €4.50 each. The cart total should be **€11.40**.
2. **Check the receipt and stock.** Complete checkout with fictional delivery details. Open **View orders** in the same window and compare the receipt with the cart total. Cranberry Trail Mix should now be sold out, and Cacao Oat Bites should have **12** units left.
3. **Try a customer account.** In a regular browser window, register and order one **Cacao Oat Bites – Single pouch** at **€2.80**. Sign out and back in to find the receipt in your order history. The product should have **11** units left.
4. **Review the sales.** Sign in as admin. The dashboard should show **2 orders** and **€14.20** in revenue. Open **Orders** and expand either order to see its items and delivery details.
5. **Edit a product.** In **Products**, open SKU `YS-CACAO`, change the sharing pouch price, and save. The storefront should show the updated price, while the guest receipt still shows the original **€4.50** per pouch.

## Technology and project structure

The frontend uses Angular 16, TypeScript, and Angular Material. The backend uses Spring Boot 3.5, Spring Security with JWT authentication, and Spring Data JPA. A local H2 database stores the shop data, so no separate database installation is required.

| Path | Contents |
| --- | --- |
| `src/main/java/com/example/demo` | Spring Boot controllers, services, repositories, entities, and security configuration |
| `src/main/resources/static/src/app` | Angular storefront, authentication, customer, and admin features |
| `src/test/java` | Backend tests for authentication, carts, checkout, inventory, and administration |
| `data/catalog.sql` | Starting catalog with 115 products and 45 categories |
| `data/local-demo` | Database and private configuration generated on first run |

## Tests and production build

From the project root, run the backend tests and build the executable JAR with the Maven wrapper. Set `JAVA_HOME` to your JDK installation before running Maven in a terminal.

```powershell
.\mvnw.cmd package
```

To run the Angular tests and create the production storefront build, use the following commands. The browser tests require Google Chrome.

```powershell
cd src/main/resources/static
npm.cmd ci
npm.cmd test -- --watch=false --browsers=ChromeHeadless
npm.cmd run build -- --configuration production
```

Maven writes the backend JAR to `target/`. Angular writes the production storefront to `src/main/resources/static/dist/yoursnacks/`.

## Product imagery

The storefront includes product photography from the [Smart Organic catalog](https://smartorganic.bg/). The three sample YourSnacks products use original illustrated packaging.