# Internet and Distributed Systems (ISD) - UDC Engineering
This repository contains the development of a distributed survey management platform for **TechFic**, implemented using a robust layered architecture during the ISD course at the University of A Coruña.

## 🏗 System Architecture
The application follows a strictly decoupled layered pattern:
- **Data Access Layer (DAO)**: Relational database management.
- **Business Logic Layer**: Core system rules and survey processing.
- **Service Layer (REST)**: Remote API exposing functionality via JSON.
- **Service Access Layer**: Client-side abstraction for remote communication.
- **User Interface**: Command-line interface (CLI) for system interaction.

## 🛠 Tech Stack
- **Language**: Java
- **Build Tool**: Maven
- **Communication**: REST / JSON (Primary) & Apache Thrift (Tutored work)
- **Database**: Relational Database Management System (RDBMS)

## 📋 Core Functionalities
1. **Survey Creation**: Defined with questions and future expiration dates.
2. **Search Engine**: Keyword-based search and filtering by expiration status.
3. **Survey Management**: Detailed retrieval by ID and cancellation logic.
4. **Participation**: Asynchronous answer submission (Positive/Negative) with timestamping.
5. **Analytics**: Retrieval of all employee responses and results.
