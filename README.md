# 💰 MoneyWise – Personal Finance Management Application

<div align="center">

## 💰 MoneyWise

### Personal Finance Management & Expense Tracking System

*Track your income, manage expenses, control budgets, and achieve your financial goals.*

### Full-Stack Cloud-Based Financial Application with AWS Backup & Disaster Recovery

<br/>

![React](https://img.shields.io/badge/FRONTEND-REACT-61DAFB?style=for-the-badge&logo=react&logoColor=black)
![Spring Boot](https://img.shields.io/badge/BACKEND-SPRING_BOOT-6DB33F?style=for-the-badge&logo=springboot&logoColor=white)
![Java](https://img.shields.io/badge/LANGUAGE-JAVA-ED8B00?style=for-the-badge&logo=openjdk&logoColor=white)

![AWS](https://img.shields.io/badge/CLOUD-AWS-FF9900?style=for-the-badge&logo=amazonaws&logoColor=white)
![DynamoDB](https://img.shields.io/badge/DATABASE-DYNAMODB-4053D6?style=for-the-badge&logo=amazondynamodb&logoColor=white)
![Docker](https://img.shields.io/badge/CONTAINER-DOCKER-2496ED?style=for-the-badge&logo=docker&logoColor=white)
![Terraform](https://img.shields.io/badge/IAC-TERRAFORM-844FBA?style=for-the-badge&logo=terraform&logoColor=white)

<br/>

![Security](https://img.shields.io/badge/AUTHENTICATION-JWT-red?style=flat-square)
![Backup](https://img.shields.io/badge/DISASTER_RECOVERY-AWS_BACKUP-orange?style=flat-square)
![Purpose](https://img.shields.io/badge/PURPOSE-PERSONAL_FINANCE-2E8B57?style=flat-square)

<br/>

**Manage Your Money. Protect Your Data. Stay Resilient.**

</div>

---

## 📌 Project Overview

**MoneyWise** is a full-stack personal finance management application designed to help users manage their financial activities from a single platform.

The application enables users to track income and expenses, manage budgets, monitor savings goals, organize transactions, and manage recurring financial activities.

MoneyWise uses React with Vite for the frontend, Java Spring Boot for the backend, and Amazon DynamoDB for database management.

Docker Compose provides containerized local development, while Terraform supports AWS infrastructure provisioning.

The project is also being extended with **AWS Backup, Disaster Recovery & Business Continuity** to protect financial data, improve application availability, and enable recovery during infrastructure failures.

## ✨ Key Features

### 👤 User Management & Authentication
- User registration and login.
- JWT-based authentication.
- Role-based access control.
- User profile management.
- Password management.

### 💸 Transaction Management
- Add, update, delete and view transactions.
- Track income and expenses.
- Organize financial records.
- Manage recurring transactions.

### 📊 Budget Management
- Create and manage budgets.
- Monitor spending against budgets.
- Track financial activities.

### 🎯 Savings Goals
- Create personal savings goals.
- Monitor savings progress.
- Manage financial targets.

### 🏷️ Category Management
- Organize income and expense categories.
- Manage custom financial categories.
- Support global application categories.

### ⚙️ Administration
- Admin and user roles.
- Manage user accounts.
- Configure application settings.
- Maintain audit records.

---

## 🛠️ Technology Stack

| Layer | Technologies |
|---|---|
| Frontend | React, Vite, JavaScript |
| Backend | Java, Spring Boot |
| Database | Amazon DynamoDB |
| Authentication | JWT |
| Containerization | Docker, Docker Compose |
| Infrastructure as Code | Terraform |
| Cloud Platform | Amazon Web Services |
| Version Control | Git, GitHub |

---

## 🏗️ Application Architecture

```text
                  USERS
                    |
                    v
            React + Vite Frontend
                    |
                    v
              REST APIs
                    |
                    v
           Spring Boot Backend
                    |
             JWT Authentication
                    |
                    v
             Amazon DynamoDB
                    |
       ---------------------------
       |           |             |
   Users      Transactions    Budgets
       |           |             |
     Goals      Categories    Audit Logs
```

### Application Components

- **Frontend:** React application providing the user interface.
- **Backend:** Spring Boot REST APIs handling business logic and authentication.
- **Database:** Amazon DynamoDB storing application and financial records.
- **Docker:** Containerized application development and deployment.
- **Terraform:** Infrastructure provisioning through Infrastructure as Code.

---

## 🗄️ DynamoDB Database Design

MoneyWise uses a DynamoDB single-table design with partition keys (`pk`) and sort keys (`sk`).

| Partition Key | Sort Key | Purpose |
|---|---|---|
| USER#id | PROFILE | User information |
| USER#id | TX#id | Financial transactions |
| USER#id | BUD#id | Budget information |
| USER#id | CAT#id | Financial categories |
| USER#id | GOAL#id | Savings goals |
| USER#id | REC#id | Recurring transactions |
| EMAIL#email | LOCK | Unique email management |
| GLOBAL | CONFIG | Application configuration |
| GLOBAL | AUDIT#time#id | Audit records |

---

## 🚀 Getting Started

### Prerequisites

Install the following tools:

- Git
- Docker and Docker Compose
- Node.js and npm
- Java Development Kit (JDK 25)
- Maven or Maven Wrapper

### 1. Clone the Repository

```bash
git clone https://github.com/aditya-yadav0808/MoneyWise.git

cd MoneyWise
```

### 2. Start Backend and DynamoDB Local

```bash
docker compose up --build
```

This starts:

- Spring Boot Backend – Port 8080
- DynamoDB Local – Port 8000

### 3. Start Frontend

Open another terminal:

```bash
cd Frontend/money-manager

npm install

npm run dev
```

### 4. Access the Application

| Component | URL |
|---|---|
| Frontend | http://localhost:5173 |
| Backend API | http://localhost:8080 |
| DynamoDB Local | http://localhost:8000 |

**Note:** Local DynamoDB uses in-memory storage, so data is cleared when the local database restarts.

---

## 🔌 REST API Endpoints

The application exposes REST APIs under `/api`.

| HTTP Method | Endpoint | Description |
|---|---|---|
| POST | `/auth/register` | Register new user |
| POST | `/auth/login` | Authenticate user |
| GET | `/config` | Retrieve application settings |
| GET | `/bootstrap` | Retrieve user application data |
| PATCH | `/me` | Update user profile |
| POST | `/me/password` | Change password |
| PUT | `/me/notifications` | Update notification preferences |
| POST / PUT / DELETE | `/transactions` | Manage transactions |
| POST / PUT / DELETE | `/budgets` | Manage budgets |
| POST / PUT / DELETE | `/savings-goals` | Manage savings goals |
| POST / PUT / DELETE | `/recurring-transactions` | Manage recurring transactions |
| POST / PUT / DELETE | `/categories` | Manage categories |
| PATCH | `/admin/users/{id}` | Admin user management |
| PUT | `/admin/config` | Update application configuration |

Authenticated endpoints require a valid Bearer token.

---

## ☁️ AWS Cloud Infrastructure

MoneyWise is designed to run on AWS using scalable and secure cloud infrastructure.

### AWS Services & Their Usage

| AWS Service | Implementation |
|---|---|
| Amazon VPC | Secure cloud networking |
| Public Subnets | Load balancer and NAT infrastructure |
| Private Subnets | Backend EC2 instances |
| Amazon EC2 | Host Spring Boot application |
| Application Load Balancer | Distribute application traffic |
| Auto Scaling | Maintain backend instance capacity |
| Amazon S3 | Host frontend and store financial exports |
| Amazon CloudFront | Frontend content delivery |
| Amazon DynamoDB | Financial application database |
| Amazon EBS | EC2 block storage |
| EBS Snapshots | Volume backup and restoration |
| Amazon EFS | Shared financial report storage |
| AWS Backup | Centralized backup management |
| Backup Vault | Store recovery points |
| AWS KMS | Encryption and key management |
| IAM | Identity and access management |
| CloudWatch | Application and infrastructure monitoring |
| CloudTrail | AWS activity auditing |
| Amazon SNS | Backup and monitoring notifications |

---

## 🔐 AWS Backup, Disaster Recovery & Business Continuity

A major enhancement of MoneyWise is implementing a disaster recovery architecture to protect financial records and maintain business continuity.

### 📦 Backup Strategy

- Configure DynamoDB point-in-time recovery.
- Configure AWS Backup plans and backup vaults.
- Create EBS snapshots.
- Configure AMI-based EC2 recovery.
- Enable S3 versioning.
- Configure S3 lifecycle policies.
- Configure EFS backups where applicable.
- Implement backup retention policies.
- Configure cross-Region backup copies.

### 🌍 Multi-Region Disaster Recovery Architecture

| Environment | AWS Region |
|---|---|
| Primary Region | Mumbai – ap-south-1 |
| Disaster Recovery Region | Hyderabad – ap-south-2 |

### 🔄 Disaster Recovery Scenarios

| Failure Scenario | Recovery Strategy |
|---|---|
| EC2 instance failure | Recover using AMI |
| EBS volume failure | Restore EBS snapshot |
| DynamoDB table deletion | Restore from backup |
| Accidental transaction deletion | Point-in-time recovery |
| S3 document deletion | Restore previous object version |
| EFS availability issue | Restore and remount filesystem |
| Primary Region failure | Recover using secondary Region backups |
| Backup job failure | CloudWatch monitoring and SNS alerts |

### 🎯 Recovery Objectives

- **RPO – Recovery Point Objective:** Maximum acceptable data loss.
- **RTO – Recovery Time Objective:** Maximum acceptable application downtime.

Actual RPO and RTO will be measured through disaster recovery testing.

---

## 📊 Monitoring & Security

The project includes a roadmap for improving infrastructure visibility and security.

- IAM roles and least-privilege permissions.
- KMS encryption for supported AWS resources.
- CloudWatch metrics and logs.
- CloudWatch alarms.
- CloudTrail activity auditing.
- SNS email notifications.
- AWS Backup job monitoring.
- Regular disaster recovery testing.

---

## 📂 Repository Structure

```text
MoneyWise/
│
├── Backend/
│   └── MoneyManger/
│       └── Spring Boot Application
│
├── Frontend/
│   └── money-manager/
│       └── React + Vite Application
│
├── infra/
│   └── Terraform Infrastructure
│
├── docker-compose.yml
│
├── package-lock.json
│
└── README.md
```

Additional AWS backup, monitoring and disaster recovery documentation will be added during implementation.

---

## 🔮 Future Enhancements

- AWS production deployment.
- Automated infrastructure provisioning using Terraform.
- CI/CD pipeline integration.
- Automated backup scheduling.
- Cross-Region disaster recovery.
- Disaster recovery automation.
- CloudWatch monitoring and alerting.
- Recovery testing and documentation.
- Improved application availability and scalability.

---

## 🎯 Project Objectives

This project demonstrates practical knowledge of:

- Full-Stack Application Development.
- Java and Spring Boot.
- React and REST API integration.
- Amazon DynamoDB.
- AWS Cloud Infrastructure.
- Docker and Containerization.
- Terraform and Infrastructure as Code.
- AWS Backup and Recovery.
- Disaster Recovery and Business Continuity.
- Cloud Monitoring and Security.

---

## 👨‍💻 Author

**Aditya Yadav**

- GitHub: [@aditya-yadav0808](https://github.com/aditya-yadav0808)
- Project Repository: [MoneyWise](https://github.com/aditya-yadav0808/MoneyWise)

---

<div align="center">

### 💰 MoneyWise

**Manage Your Money. Protect Your Data. Stay Resilient.**

⭐ If you find this project interesting, consider giving it a star!

</div>
