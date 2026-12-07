# 💰 Finance Tracker

A desktop personal finance management application built with **Java**, **JavaFX** and **MySQL**. It helps users track income and expenses, set monthly budgets, and view reports of their spending.

## ✨ Features
- User registration and login with SHA-256 password hashing
- Add, edit, delete and view income records
- Expense tracking by category: Food, Transport, Bills, Shopping, Education, Health, Entertainment, Other
- Monthly category-wise budgets
- Dashboard with financial summary
- Reports screen
- Profile management with profile picture and currency (default PKR)

## 🛠️ Tech Stack
| Technology | Purpose |
|---|---|
| Java | Core language (OOP) |
| JavaFX + FXML | GUI |
| CSS | UI styling |
| MySQL | Database |
| JDBC | Database connectivity |

## 🏗️ Project Structure
- `controller/` : JavaFX controllers (Login, Register, Dashboard, Income, Expense, Budget, Report, Profile)
- `model/` : Data classes (User, Income, Expense, Budget, Report)
- `dao/` : Database access layer (UserDAO, IncomeDAO, ExpenseDAO, BudgetDAO)
- `database/` : Database connection (DBConnection)
- `utility/` : Helpers (AlertUtil, NavigationUtil, PasswordUtil, SessionManager, ValidationUtil)
- `view/` : FXML screens
- `css/` : Stylesheet
- `main/` : Application entry point (MainApp)
- `database_setup.sql` : Database schema and demo user

## 📸 Screenshots

### Login
<img width="957" height="437" alt="Login Screen" src="https://github.com/user-attachments/assets/1969a95c-23d3-482a-9676-4ccc14f522da" />

### Dashboard
<img width="959" height="471" alt="Dashboard" src="https://github.com/user-attachments/assets/429623f2-d541-4c37-a659-72cf31bd0824" />

### Income
<img width="959" height="506" alt="Income Page" src="https://github.com/user-attachments/assets/70b82c46-e686-4ddb-a6c4-6c05e3d1406a" />

### Expense
<img width="959" height="482" alt="Expense Page" src="https://github.com/user-attachments/assets/aa7f43ca-5a45-4f64-8430-b59d27e82379" />

### Budget
<img width="959" height="481" alt="Budget Page" src="https://github.com/user-attachments/assets/7a021ebc-3ea5-448c-854b-0d5543292983" />

### Report
<img width="958" height="491" alt="Report Page" src="https://github.com/user-attachments/assets/b09aaf27-d1c8-45b3-bad3-a3c8d9b81358" />

### Profile
<img width="955" height="506" alt="Profile Page" src="https://github.com/user-attachments/assets/72055c72-87a3-4198-b87f-5a539fe60758" />






## 🚀 How to Run
1. Install **JDK**, **JavaFX SDK** and **MySQL**
2. Run `database_setup.sql` in MySQL to create the database and tables
3. Open `database/DBConnection.java` and set your MySQL `USER` and `PASSWORD` if needed
4. Import the project in Eclipse and add the JavaFX libraries and MySQL Connector/J to the build path
5. Run `main/MainApp.java`

**Demo login:** username `admin`, password `Admin@123`

## 👨‍💻 Author
**Abdullah Raees**  
Software Engineering, UET Taxila
