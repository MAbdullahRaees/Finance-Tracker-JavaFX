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
<img width="800" height="420" alt="Login Screen" src="https://github.com/user-attachments/assets/745155e8-2565-4f75-a676-9e43898c09e7" />

### Dashboard
<img width="800" height="420" alt="Dashboard" src="https://github.com/user-attachments/assets/5489b82f-2764-4a5e-a1c6-a571ae768eae" />

### Income
<img width="800" height="420" alt="Income" src="https://github.com/user-attachments/assets/d29139f3-1163-4a21-b855-dc1d07994cf3" />

### Expense
<img width="800" height="420" alt="Expense" src="https://github.com/user-attachments/assets/f1d8e283-f3f1-41de-9dcd-8bcca1303155" />

### Budget
<img width="800" height="420" alt="Budget" src="https://github.com/user-attachments/assets/6538cade-9b10-4a68-bd12-58ad6bdb9576" />

### Report
<img width="800" height="420" alt="Report" src="https://github.com/user-attachments/assets/f0c26798-879d-4fdf-a8ea-a7b90de82c9f" />

### Profile
<img width="800" height="420" alt="Profile" src="https://github.com/user-attachments/assets/7e12af01-d788-420a-a22f-65190d7869ee" />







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
