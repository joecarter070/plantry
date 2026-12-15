
# Plantry — Meal Planning & Grocery List Web Application (Demo 4)

Plantry is a full-stack meal planning web application that enables users to create custom recipe catalogues, track meal nutritional values, schedule meals onto a calendar, and generate consolidated grocery lists with interactive purchase tracking.

Demo 4 finalizes cloud persistence on MongoDB Atlas, hardens authentication with BCrypt password hashing and 30-minute JWT session tokens, adds automated JUnit 5/Mockito verification tests, and specifies pantry inventory subtraction and daily nutrition analytics.

---

## Team Members
- **Alexis Moore** – Frontend Lead (Meal CRUD, Ingredient Management, Meal Scheduling & Grocery Checklist UI)
- **Hassan Salem** – Back-End Lead (REST Services, Grocery List Ingredient Aggregation, Pantry Subtraction & Nutrition Specs)
- **Joe Carter** – Project Manager / Lead Editor (MongoDB Atlas Cloud Migration, BCrypt/JWT Security Hardening, JUnit Testing, PR Integration)
- **Safa Gadoura** – Database & UML Lead (Updated Demo 4 Use Case, Activity & Class Diagrams, MongoDB Schema Validation)

---

## Project Structure

```text
plantry/
├── backend/                  # Spring Boot REST API (Java 17, Maven)
│   ├── src/main/java/        # Controllers, Services, Repositories, Models, Security/CORS Config
│   ├── src/main/resources/   # application.properties (Port 8080, externalized MONGODB_URI & JWT_SECRET)
│   ├── src/test/java/        # JUnit 5 & Mockito unit tests (UserServiceTest)
│   └── pom.xml               # Maven dependencies
├── frontend/                 # React Single-Page Application (Vite)
│   ├── src/components/       # Reusable UI components (Navbar, GroceryChecklist, MealForm, MealCard)
│   ├── src/pages/            # Route views (LoginPage, MealsPage, PlannerPage, GroceryListPage)
│   ├── src/services/         # Axios API clients (axiosClient)
│   └── package.json          # NPM dependencies
└── README.md                 # Project documentation and setup instructions
