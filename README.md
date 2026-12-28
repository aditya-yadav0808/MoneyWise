# 💰 MoneyWise – AWS Backup, Disaster Recovery & Business Continuity

<p align="center">
  <strong>A Cloud-Deployed Personal Finance Management Application with Cross-Region Backup and Disaster Recovery on AWS</strong>
</p>

<p align="center">
  <img src="https://img.shields.io/badge/AWS-Cloud-orange?logo=amazonaws" alt="AWS Cloud"/>
  <img src="https://img.shields.io/badge/React-Frontend-blue?logo=react" alt="React"/>
  <img src="https://img.shields.io/badge/Spring%20Boot-Backend-brightgreen?logo=springboot" alt="Spring Boot"/>
  <img src="https://img.shields.io/badge/DynamoDB-Database-blue?logo=amazondynamodb" alt="DynamoDB"/>
  <img src="https://img.shields.io/badge/Disaster%20Recovery-Cross--Region-success" alt="Cross Region Disaster Recovery"/>
</p>

---

## 📌 Project Overview

**MoneyWise** is a personal finance management application deployed on Amazon Web Services (AWS). It helps users manage their financial information while demonstrating cloud deployment, automated backup, data protection, and disaster recovery capabilities.

The project focuses on building a reliable cloud architecture using AWS services and implementing a cross-region backup and restoration strategy to improve business continuity.

The primary infrastructure is deployed in the **Mumbai Region (ap-south-1)**, with disaster recovery backups maintained in the **Singapore Region (ap-southeast-1)**.

## 🎯 Project Objectives

- Deploy a full-stack application on AWS.
- Host the frontend using Amazon S3.
- Deploy the Spring Boot backend on Amazon EC2.
- Use Amazon DynamoDB for application data storage.
- Implement automated backups using AWS Backup.
- Configure cross-region backup replication.
- Restore database backups in a separate AWS region.
- Validate restored data and measure recovery performance.
- Design a disaster recovery strategy for business continuity.

## 🏗️ AWS Architecture

### Primary Region – Mumbai (ap-south-1)

- Amazon S3 – Frontend hosting.
- Amazon EC2 – Spring Boot backend.
- Amazon DynamoDB – Application database.
- AWS Backup – Backup management and scheduling.

### Disaster Recovery Region – Singapore (ap-southeast-1)

- AWS Backup – Cross-region backup vault.
- Amazon DynamoDB – Restored disaster recovery database.
- Separate recovery environment planned for application failover.

### Architecture Diagram

```mermaid
flowchart TB
    U[Users] --> S3[Amazon S3 - React Frontend]
    S3 --> EC2[Amazon EC2 - Spring Boot Backend]
    EC2 --> DB[(DynamoDB - money-manager)]

    DB --> AB[AWS Backup]
    AB --> BV[Mumbai Backup Vault]
    BV --> CP[Cross-Region Backup Copy]

    CP --> DRV[Singapore DR Backup Vault]
    DRV --> RDB[(Restored DynamoDB Table)]

    style U fill:#dbeafe,stroke:#2563eb,color:#111827
    style DB fill:#dcfce7,stroke:#16a34a,color:#111827
    style RDB fill:#dcfce7,stroke:#16a34a,color:#111827
    style CP fill:#fef3c7,stroke:#d97706,color:#111827
```

## 🛠️ Technology Stack

| Category          | Technologies                 |
| ----------------- | ---------------------------- |
| Frontend          | React, JavaScript, HTML, CSS |
| Backend           | Java, Spring Boot, Maven     |
| Database          | Amazon DynamoDB              |
| Cloud Platform    | AWS                          |
| Frontend Hosting  | Amazon S3                    |
| Backend Hosting   | Amazon EC2                   |
| Backup            | AWS Backup                   |
| Disaster Recovery | Cross-Region Backup          |
| Operating System  | Amazon Linux 2023            |
| Version Control   | Git and GitHub               |

## 📸 Project Screenshots

### Application Dashboard
![Dashboard 1](https://github.com/aditya-yadav0808/MoneyWise/blob/main/Screenshots/Dashboard-1.png)
![Dashboard 2](https://github.com/aditya-yadav0808/MoneyWise/blob/main/Screenshots/Dashboard-2.png)

### Login & Authentication
![Login Page](https://github.com/aditya-yadav0808/MoneyWise/blob/main/Screenshots/LoginPage.png)

### Financial Reports
![Report 1](https://github.com/aditya-yadav0808/MoneyWise/blob/main/Screenshots/Report-1.png)
![Report 2](https://github.com/aditya-yadav0808/MoneyWise/blob/main/Screenshots/Report-2.png)

### AWS Infrastructure & Deployment
![EC2 Backend](https://github.com/aditya-yadav0808/MoneyWise/blob/main/Screenshots/EC2-Backend.png)
![S3 Frontend](https://github.com/aditya-yadav0808/MoneyWise/blob/main/Screenshots/S3-frontend.png)
![CloudFront](https://github.com/aditya-yadav0808/MoneyWise/blob/main/Screenshots/Cloudfront.png)

### Amazon DynamoDB
![DynamoDB Tables](https://github.com/aditya-yadav0808/MoneyWise/blob/main/Screenshots/Dynamodb-Tables.png)
![DynamoDB Items](https://github.com/aditya-yadav0808/MoneyWise/blob/main/Screenshots/Dynamodb-exploreItem.png)

### AWS Backup & Disaster Recovery
![Backup Vault](https://github.com/aditya-yadav0808/MoneyWise/blob/main/Screenshots/Backup-Vault.png)
![Cross Region Copy](https://github.com/aditya-yadav0808/MoneyWise/blob/main/Screenshots/cross-region-copy.png)
![DR Restore](https://github.com/aditya-yadav0808/MoneyWise/blob/main/Screenshots/dr-restore.png)

## ☁️ AWS Implementation

### 1. Application Deployment

- Built and deployed the React frontend.
- Hosted frontend files using Amazon S3.
- Built the Spring Boot backend using Maven.
- Deployed the backend JAR on Amazon EC2.
- Configured the application to use Amazon DynamoDB.

### 2. AWS Backup Configuration

- Created an AWS Backup vault in Mumbai.
- Configured a daily backup plan.
- Protected the DynamoDB application database.
- Configured backup retention and recovery point management.

### 3. Cross-Region Disaster Recovery

- Created a destination backup vault in Singapore.
- Configured cross-region backup copying.
- Successfully copied the DynamoDB recovery point from Mumbai to Singapore.
- Verified the recovery point in the destination backup vault.

### 4. Database Restoration

- Restored the Singapore recovery point into a separate DynamoDB table.
- Verified the restored table status.
- Compared source and restored database item counts.
- Successfully verified 27 records in both databases.

## 📊 Disaster Recovery Validation

| Test                      | Result    |
| ------------------------- | --------- |
| Primary DynamoDB backup   | Completed |
| Cross-region copy         | Completed |
| Singapore recovery point  | Verified  |
| DynamoDB restore          | Completed |
| Restored table status     | ACTIVE    |
| Restored records          | 27        |
| Primary records           | 27        |
| Restore job duration      | 4 minutes |
| Full application failover | Planned   |

### Recovery Metrics

**Recovery Time Objective (RTO)**

Observed AWS Backup restore job duration: **4 minutes**.

This measures the database restore job, not the complete application recovery time.

**Recovery Point Objective (RPO)**

To be determined from the recovery point timestamp and the last successful source database write.

## 🔄 Disaster Recovery Workflow

1. Create database backups in the primary AWS region.
2. Store recovery points in the Mumbai backup vault.
3. Copy recovery points to the Singapore backup vault.
4. Verify copied recovery points.
5. Restore the recovery point in Singapore.
6. Validate the restored database and records.
7. Prepare the DR application infrastructure.
8. Perform application failover testing.

## 🔐 Security Considerations

- Use IAM roles for EC2 access to AWS services.
- Follow least-privilege IAM permissions.
- Avoid storing AWS credentials in source code.
- Keep application secrets outside GitHub.
- Restrict access to backup resources.
- Protect production data during restoration testing.

## 📁 Repository Structure

```text
MoneyWise/
├── Frontend/
│   └── money-manager/
├── Backend/
│   └── MoneyManger/
├── aws/
│   ├── architecture/
│   ├── backup/
│   ├── disaster-recovery/
│   └── screenshots/
├── docs/
├── .gitignore
└── README.md
```

## 🚀 Future Enhancements

- Complete Singapore application failover.
- Deploy a separate Spring Boot backend in the DR region.
- Configure frontend recovery in Singapore.
- Implement automated recovery validation.
- Measure complete application RTO and RPO.
- Implement a documented disaster recovery runbook.
- Automate infrastructure provisioning.

## 👨‍💻 Author

**Aditya Yadav**

Cloud & DevOps Engineer | AWS | CI/CD | Docker | Linux

- GitHub: [aditya-yadav0808](https://github.com/aditya-yadav0808)
- LinkedIn: [Aditya Yadav](https://linkedin.com/in/aditya-yadav-17b262290)

---

<p align="center">
  ⭐ If you find this project useful, consider giving it a star!
</p>

<p align="center">
  <strong>MoneyWise – Building Reliable Applications with AWS Cloud and Disaster Recovery.</strong>
</p>
