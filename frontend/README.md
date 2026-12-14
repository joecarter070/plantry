Markdown
# Plantry — Meal Planning & Grocery List Web Application (Demo 3)

Plantry is a full-stack meal planning web application that enables users to create custom recipe catalogues, track meal nutritional values, schedule meals onto a calendar, and generate consolidated grocery lists with interactive purchase tracking.

---

## Team Members
* **Joe Carter** – Project Manager / Lead Editor (Setup, Authentication, Session Sync, PR Integration)
* **Alexis Moore** – Frontend Lead (Meal CRUD, Ingredient Management, Meal Scheduling UI)
* **Hassan Salem** – Back-End Lead (Grocery List Endpoints, Ingredient Aggregation, Checklist UI)
* **Safa Gadoura** – Database Lead (UML Diagrams, MongoDB Document Schema Validation)

---

## Project Structure

```text
plantry/
├── backend/                  # Spring Boot REST API (Java 17, Maven)
│   ├── src/main/java/        # Controllers, Services, Repositories, Models, Security/CORS Config
│   ├── src/main/resources/   # application.properties (Port 8080, MongoDB URI)
│   └── pom.xml               # Maven dependencies
├── frontend/                 # React Single-Page Application (Vite)
│   ├── src/components/       # Reusable UI components (Navbar, Checklist, Forms)
│   ├── src/pages/            # Route views (LoginPage, Meals, Planner, GroceryList)
│   ├── src/services/         # Axios API clients (withCredentials enabled)
│   └── package.json          # NPM dependencies
└── README.md                 # Project documentation and setup instructions