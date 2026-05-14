# REMVATS — Rwanda Realty Hub 🇷🇼
> **Real Estate Valuation and Trends System**

REMVATS is a professional-grade, distributed desktop application designed for real estate agents and administrative users in Rwanda. It provides real-time property valuation, market trend analysis, and secure property management using a robust, decoupled architecture.

---

## ✨ Key Features
*   **Decoupled RMI Architecture**: Distributed system separating business logic (Server) from the user interface (Client).
*   **Real-time Visualization**: Dynamic price progression line charts and market composition donut charts (JFreeChart).
*   **Contextual Valuation Engine**: "One-click" valuation shortcut from property listings.
*   **UX Safety**: Implementation of **Navigation Guards (Dirty Checks)** to prevent unsaved data loss.
*   **Deep Search**: Real-time "Search-as-you-type" filtering across all management panels.
*   **Containerized Infrastructure**: Fully automated deployment using Docker, MySQL, and ActiveMQ.

---

## 🏗️ Technical Architecture
The system is built on a modern Java stack:
*   **Backend**: Java 17, RMI (Remote Method Invocation).
*   **Persistence**: Hibernate ORM, MySQL 8.0.
*   **Messaging**: Apache ActiveMQ (JMS) for real-time notifications.
*   **Frontend**: Java Swing with a custom **Modern UI Framework** (Glassmorphism & Vibrant Badges).
*   **DevOps**: Docker & Docker Compose for infrastructure orchestration.

---

## 🚀 Quick Start (Local Setup)

### Prerequisites
*   **Java 17** (JDK)
*   **Maven 3.8+**
*   **Docker Desktop** (Required for Server/Database)

### One-Click Launch
1.  Open **Docker Desktop**.
2.  Double-click the `quick_start.bat` file in the root directory.
3.  The script will:
    *   Build and start the MySQL, ActiveMQ, and Server containers.
    *   Wait for services to be healthy.
    *   Compile and launch the **Client Login Window**.

---

## 📂 Project Structure
```text
remvats-parent/
├── RealEstateClient28054/   # Swing UI & Result-based Controllers
├── RealEstateServer28054/   # RMI Services & Business Logic
├── remvats-entities/        # Shared JPA/Hibernate Entities
├── docker/                  # Dockerfiles & Orchestration config
├── quick_start.bat          # Automated deployment script
└── TEST_PLAN.md             # Comprehensive QA documentation
```

---

## 🛡️ Quality Assurance
The system has been audited for architectural standards:
*   **Headless Controllers**: All logic is UI-agnostic and returns `Result<T>` objects.
*   **Validation**: Real-time validation for area metrics and transaction prices.
*   **Logging**: Centralized logging for RMI and Database operations.

---
**Developed by AUCA — Rwanda Realty Hub Team**
