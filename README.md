<div align="center">

# 🩸 BloodLink
### Blood Donation Management System

**A Java Swing-based desktop application for efficient blood donation management.**

![Java](https://img.shields.io/badge/Java-21-orange?logo=openjdk)
![Swing](https://img.shields.io/badge/GUI-Java%20Swing-darkred)
![OOP](https://img.shields.io/badge/Architecture-OOP-blue)
![Platform](https://img.shields.io/badge/Platform-Desktop-green)
![Version](https://img.shields.io/badge/Version-3.0-red)

</div>

---

## 📌 Project Overview

BloodLink is a Java-based Blood Donation Management System designed to simplify donor registration, blood requests, donor matching, donation tracking and administrative reporting.

The application demonstrates Object-Oriented Programming, GUI development, event-driven programming, data persistence and software engineering principles.

![Dashboard](Java_Blood_Donation_System/docs/screenshots/dashboard.png)

## ✨ Key Features

- Secure Login and Registration
- Role-Based Authentication
- Interactive Dashboard
- Donor Management
- Blood Request Management
- Blood Group Matching
- Donation Tracking
- Reports and Analytics
- Search and Filtering
- Persistent Data Storage
- CSV Report Export

## 📸 Application Screenshots

### 01. Login Interface

![Login](Java_Blood_Donation_System/docs/screenshots/login.png)

### 02. Dashboard

![Dashboard](Java_Blood_Donation_System/docs/screenshots/dashboard.png)

### 03. Donor Management

![Donors](Java_Blood_Donation_System/docs/screenshots/donors.png)

### 04. Blood Request Management

![Requests](Java_Blood_Donation_System/docs/screenshots/requests.png)

### 05. Blood Matching Center

![Matching](Java_Blood_Donation_System/docs/screenshots/matching.png)

### 06. Reports and Analytics

![Reports](Java_Blood_Donation_System/docs/screenshots/reports.png)

## 🛠️ Technology Stack

| Technology | Purpose |
|---|---|
| Java 21 | Core Programming |
| Java Swing | Graphical User Interface |
| Java AWT | GUI Components |
| Java Collections | Data Management |
| Object Serialization | Persistent Storage |
| PBKDF2 | Password Hashing |
| VS Code | Development Environment |
| Git & GitHub | Version Control |

## 🧩 Object-Oriented Programming Concepts

| Concept | Implementation |
|---|---|
| Encapsulation | Account and application data management |
| Inheritance | FormPanel and specialized form classes |
| Polymorphism | Method overriding and specialized behavior |
| Abstraction | Common form operations |
| Composition | Application components and data services |
| Event Handling | Action listeners and GUI interactions |

## 🏗️ System Architecture

```mermaid
flowchart TD
    A[User / Administrator] --> B[Login and Authentication]
    B --> C[Application Dashboard]
    C --> D[Donor Management]
    C --> E[Blood Requests]
    C --> F[Blood Matching]
    C --> G[Reports and Analytics]
    D --> H[DataStore]
    E --> H
    F --> H
    G --> H
    H --> I[Local Data Storage]
```

## 📂 Project Structure

```text
Java_Blood_Donation_System/
├── .vscode/
├── docs/
│   ├── screenshots/
│   ├── Blood_Donation_Project_Report.pdf
│   └── Video_Demonstration_Guide.md
├── src/
│   ├── Main.java
│   ├── AppShell.java
│   ├── LoginPanel.java
│   ├── Dashboard.java
│   ├── Accounts.java
│   ├── Donor.java
│   ├── DonorForm.java
│   ├── BloodRequest.java
│   ├── RequestForm.java
│   ├── Donation.java
│   ├── DonationForm.java
│   ├── DataStore.java
│   ├── Analytics.java
│   └── Other supporting classes
├── test/
│   └── ProjectTest.java
├── .gitignore
└── README.md
```

## 🚀 Getting Started

### Prerequisites

- Java Development Kit (JDK 21)
- Visual Studio Code or another Java IDE
- Git

### Clone the Repository

```bash
git clone https://github.com/mahbuba7451/Java-Blood-Donation-System.git
```

### Navigate to the Project

```bash
cd Java-Blood-Donation-System/Java_Blood_Donation_System
```

### Compile the Application

```bash
javac -d out src/*.java
```

### Run the Application

```bash
java -cp out Main
```

## 🧪 Testing

The project includes a dedicated automated test class for validating core application functionality.

[View Project Tests](Java_Blood_Donation_System/test/ProjectTest.java)

## 📚 Project Documentation

- [Full Project Report](Java_Blood_Donation_System/docs/Blood_Donation_Project_Report.pdf)
- [Video Demonstration Guide](Java_Blood_Donation_System/docs/Video_Demonstration_Guide.md)
- [Source Code](Java_Blood_Donation_System/src/)
- [Application Screenshots](Java_Blood_Donation_System/docs/screenshots/)

## 🔒 Security and Data Management

- Salted password hashing
- Role-based application access
- Local persistent storage
- Input validation
- Donation allocation validation

This project is intended for academic and demonstration purposes, not production clinical use.

## 🔮 Future Enhancements

- Cloud Database Integration
- Real-Time Blood Availability
- Email and SMS Notifications
- Mobile Application Integration
- Hospital Management Integration
- Advanced Reporting

## 👩‍💻 Developer

**Mahbuba Chowdhury Eity**

Software Engineering Student

[GitHub Profile](https://github.com/mahbuba7451)

---

<div align="center">

### Developed with Java, OOP and Software Engineering Principles

**Donate Blood. Save Lives.**

⭐ If you find this project useful, consider starring the repository.

</div>
