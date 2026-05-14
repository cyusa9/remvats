# REMVATS — Testing Strategy & Quality Assurance Plan

This document outlines the testing framework and test cases for the Real Estate Valuation and Trends System (REMVATS) to satisfy the project quality requirements.

---

## 1. Testing Goals & Alignment
The primary goal of testing is to ensure that REMVATS provides a reliable, secure, and performant platform for real estate agents and clients.
*   **Alignment with Requirements**: 
    *   Validate the **Decoupled RMI Architecture** (Client-Server connectivity).
    *   Ensure **Data Integrity** in the MySQL persistence layer.
    *   Verify **Real-time Synchronization** between agents via ActiveMQ.
    *   Guarantee **User Experience (UX)** standards through navigation guards and responsive UI.

## 2. Features to be Tested
| Feature ID | Feature Name | Description |
| :--- | :--- | :--- |
| **F-AUTH** | Authentication | Login, session management, and role-based access control (Admin vs Agent). |
| **F-PROP** | Property Management | CRUD operations for properties, including image handling and "search-as-you-type" filtering. |
| **F-VALU** | Valuation Engine | Creation of property valuations and generation of PDF/CSV reports. |
| **F-NOTI** | Messaging System | Real-time notifications for new valuations or status updates via ActiveMQ. |
| **F-VISU** | Data Visualization | Market trend charts and dashboard analytics using JFreeChart. |
| **F-NAV** | UX Safety | Navigation guards (Dirty Checks) and button feedback loops. |

## 3. Core Test Cases (Normal & Edge)

### TC-01: Successful Authentication (Normal)
*   **Input**: Valid Admin username and password.
*   **Expected Result**: Access granted to MainFrame; Admin sidebar items (Users, Agents) are visible.

### TC-02: Property Validation (Normal/Negative)
*   **Input**: Create property with Area = -50m².
*   **Expected Result**: System displays a validation error badge: "Area must be a number ≥ 10 m²." Data is NOT saved to the database.

### TC-03: Real-time Search Filter (Normal)
*   **Input**: Type "Kigali" into the search bar.
*   **Expected Result**: The table instantly filters to show only properties where the city or address contains "Kigali".

### TC-04: Navigation Guard / Dirty Check (Normal)
*   **Input**: Edit a property address → Do NOT click save → Click "Dashboard" in the sidebar.
*   **Expected Result**: A confirmation dialog appears: "You have unsaved changes. Discard them?".

### TC-05: PDF Report Generation (Normal)
*   **Input**: Select a valuation → Click "Export PDF".
*   **Expected Result**: A PDF file is generated in the `Downloads` folder containing the property details and estimated price.

## 4. Issue Tracking & Bug Reporting
To maintain high software quality, the following methods are used:
*   **JUnit 5**: Used for automated unit testing of the Service layer logic (e.g., Valuation math).
*   **GitHub Issues**: Used as the primary tool for tracking bugs, feature requests, and technical debt. Each issue is tagged by priority (P0-Critical to P2-Low).
*   **Manual Exploratory Testing**: Conducted weekly using the "Quick Start" environment to verify UI responsiveness and cross-container communication.

---
**Status**: ✅ Testing Strategy Fully Configured.
