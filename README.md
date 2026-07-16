# 🏫 Service Request Portal for Academic Institutions

A full-stack web application designed to simplify maintenance request management within academic institutions. The system enables users to raise service requests, automatically prioritizes issues based on severity, and helps maintenance teams efficiently track and resolve complaints.

---

## ✨ Features

- 🔐 Secure User Authentication using JWT
- 📝 Raise and Track Service Requests
- 🚨 Smart Priority Engine for Automatic Issue Prioritization
- 👨‍💼 Role-Based Access Control (Admin, Staff, Maintenance Team)
- 📊 Analytics Dashboard
- 🔔 Notification Management
- ⚡ Auto Assignment of Requests
- 📈 Escalation Handling for Critical Issues
- 📋 Complaint Status Tracking

---

## 🛠️ Tech Stack

### Backend
- Java
- Spring Boot
- Spring Security
- JWT Authentication

### Database
- H2 Database *(Replace with MySQL if you migrate later.)*

### Frontend
- HTML
- CSS
- JavaScript

### Tools
- Maven
- Git
- GitHub
- VS Code

---

## 📂 Project Structure

```text
src
├── config
├── controller
├── dto
├── model
├── repository
├── security
├── service
└── resources
```

---

## 🤖 Smart Priority Engine

The application includes a custom priority engine that automatically analyzes complaint descriptions using predefined keywords and assigns priority levels. Critical issues such as electrical failures, fire hazards, water leakages, and network outages are identified and prioritized for faster resolution.

---

## 📸 Screenshots

> Screenshots will be added soon.

- Login Page
- Dashboard
- Raise Complaint
- Complaint Management
- Analytics Dashboard

---

## 🚀 Getting Started

### Clone the repository

```bash
git clone https://github.com/krishnadot2025/service-request-portal.git
```

### Navigate to the project

```bash
cd service-request-portal
```

### Run the project

```bash
mvn spring-boot:run
```

---

## 🌱 Future Enhancements

- Email Notifications
- File Attachments for Complaints
- Mobile Responsive Interface
- AI-Based Complaint Categorization
- Cloud Deployment
- Real-Time Notifications

---

## 👨‍💻 Author

**Sri Krishna**

- 💼 LinkedIn: https://www.linkedin.com/in/krishna0425
- 📧 Email: srikrishnags3@gmail.com
