# Real-Time Shop Floor Labour Tracking & Costing System

A Flutter-based labour tracking and costing application designed to help supervisors manage workforce activity, job assignments, attendance, working hours, and labour costs efficiently.

## 📌 Project Overview

The **Real-Time Shop Floor Labour Tracking & Costing System** provides a centralized platform for supervisors to record and monitor labour activities on the shop floor.

The system follows a simple **Start Job → Track Work → Stop Job** workflow and automatically calculates working hours and labour costs.

## ✨ Features

### 🔐 Supervisor Login

* Secure supervisor authentication
* Access to the labour management dashboard
* Protected application screens

### ▶️ Start Job

Supervisors can:

* Select a Sales Order
* Select a Labour Category
* Enter the number of personnel
* Start a job

### ⏱️ Real-Time Job Tracking

* Displays currently running jobs
* Tracks job start time
* Calculates elapsed working time
* Monitors active labour assignments

### ⏹️ Stop Job

* Stops an active job
* Records the completed work
* Calculates total man-hours
* Calculates labour cost

### 💰 Labour Cost Calculation

The system calculates labour cost based on:

**Labour Cost = Man-hours × Hourly Rate**

This helps supervisors monitor labour expenses for individual jobs and sales orders.

### 📊 Dashboard

The dashboard provides an overview of:

* Active jobs
* Completed jobs
* Labour hours
* Labour costs
* Workforce activity

### 📄 Reports & Export

The system supports generating and exporting labour records for further analysis and reporting.

## 🛠️ Technology Stack

### Frontend

* Flutter
* Dart
* Material Design

### Backend / Database

* Firebase
* Firebase Authentication
* Cloud Firestore

### Additional Libraries

* `firebase_core`
* `firebase_auth`
* `cloud_firestore`
* `fl_chart`
* `pdf`
* `printing`
* `excel`

## 🏗️ System Workflow

```text
Supervisor Login
       ↓
   Dashboard
       ↓
   Start Job
       ↓
Select Sales Order
       ↓
Select Labour Category
       ↓
Enter Personnel Count
       ↓
     START
       ↓
 Running Jobs
       ↓
     STOP
       ↓
Calculate Man-hours
       ↓
Calculate Labour Cost
       ↓
Store Transaction
       ↓
Reports / Dashboard
```

## 🗄️ Firestore Collections

The application uses Cloud Firestore for centralized data management.

Main collections include:

```text
sales_orders
labourCategories
transactions
```

## 📱 Main Application Screens

* Supervisor Login
* Dashboard
* Start Job
* Running Jobs
* Stop Job
* Labour Transactions
* Reports
* Export

## 🚀 Getting Started

### Prerequisites

Make sure you have installed:

* Flutter SDK
* Dart SDK
* Android Studio or VS Code
* Firebase project

### Clone the Repository

```bash
git clone https://github.com/Hamdha13/Labour-Tracking-System.git
cd Labour-Tracking-System
```

### Install Dependencies

```bash
flutter pub get
```

### Configure Firebase

Connect the project to your Firebase project and make sure the required Firebase configuration files are present.

### Run the Application

For Chrome:

```bash
flutter run -d chrome
```

For Android:

```bash
flutter run
```

## 📈 Example

A supervisor can start a job using:

```text
Sales Order: SO-24015
Labour Category: Fitter
Personnel: 2
Hourly Rate: ₹500
```

The system tracks the time while the job is running.

When the supervisor stops the job, the system calculates:

```text
Man-hours = Personnel × Working Hours

Labour Cost = Man-hours × Hourly Rate
```

The completed transaction is then stored in Firestore.

## 🎯 Objective

The main objective of this project is to replace manual labour tracking with a centralized digital system that provides:

* Accurate labour records
* Real-time job tracking
* Automated cost calculation
* Better workforce monitoring
* Organized reporting
* Reduced manual data entry

## 👩‍💻 Project

**Real-Time Shop Floor Labour Tracking & Costing System**

Built using **Flutter, Dart, Firebase Authentication, and Cloud Firestore**.
