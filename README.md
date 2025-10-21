## 🗳️ Online Voting System — Java Servlet & JDBC Project

### 📘 Overview

The **Online Voting System** is a Java web application that allows registered voters to log in, view candidates, and cast votes securely.
It also provides an **admin interface** for managing candidates and viewing top results.

This project demonstrates:

* Java Servlets & JSP concepts
* Session management
* DAO (Data Access Object) pattern
* JDBC database connectivity
* MVC-style design for separation of concerns

---

### ⚙️ Tech Stack

| Layer        | Technology            |
| ------------ | --------------------- |
| Backend      | Java (Servlets, JDBC) |
| Web Server   | Apache Tomcat         |
| Database     | MySQL                 |
| Frontend     | HTML                  |
| Architecture | MVC + DAO Pattern     |

---

### 📂 Project Structure

```
com.onlinevoting/
│
├── model/
│   ├── Candidates.java
│   └── Voter.java
│
├── dao/
│   ├── BaseDao.java
│   ├── CandidatesDao.java
│   ├── CandidatesDaoImpl.java
│   ├── VoterDao.java
│   └── VoterDaoImpl.java
│
├── dto/
│   └── CandidateNameDto.java
│
├── servlet/
│   ├── VoterLoginServlet.java
│   ├── CandidatesServlet.java
│   ├── VoteServlet.java
│   ├── UserLogoutServlet.java
│   └── AdminServlet.java
│
└── util/
    └── DBUtils.java
```

---

### 🧠 Application Flow

#### 1️⃣ **Login**

* The user visits `login.html` and enters email & password.
* `VoterLoginServlet` validates credentials using `VoterDaoImpl`.
* Depending on the user’s **role** (`voter` or `admin`):

  * Voters are redirected to `/list`
  * Admins are redirected to `/admin`

---

#### 2️⃣ **Voting (Voter Flow)**

* `/list` servlet shows all candidate names.
* Each name has a **Vote** link → `/vote?candidateId=X`.
* `VoteServlet` checks if the voter has already voted:

  * If yes → redirected to `/logout?status=alreadyVoted`
  * If not → vote is registered and redirected to `/logout?status=success`

---

#### 3️⃣ **Logout**

* `/logout` invalidates the HTTP session.
* Displays appropriate message based on vote status.
* Shows a link back to login page.

---

#### 4️⃣ **Admin Flow**

* `/admin` servlet displays:

  * Top 2 candidates by votes
  * Links to view all candidates
* The **All Candidates** page shows all candidates with options:

  * Update candidate name or party
  * Delete a candidate
  * Add a new candidate (planned extension)

---

### 🧩 Database Schema (MySQL)

**Database:** `iacsd_25`

#### `users` table

| Column     | Type    | Description              |
| ---------- | ------- | ------------------------ |
| id         | INT     | Primary key              |
| first_name | VARCHAR | Voter first name         |
| last_name  | VARCHAR | Voter last name          |
| email      | VARCHAR | Unique email             |
| password   | VARCHAR | Password                 |
| dob        | DATE    | Date of birth            |
| status     | INT     | 0 = not voted, 1 = voted |
| role       | VARCHAR | voter / admin            |

#### `candidates` table

| Column | Type    | Description     |
| ------ | ------- | --------------- |
| id     | INT     | Primary key     |
| name   | VARCHAR | Candidate name  |
| party  | VARCHAR | Political party |
| votes  | INT     | Vote count      |

---

### 🔌 Database Connection Configuration

`DBUtils.java`

```java
private static String url = "jdbc:mysql://localhost:3306/iacsd_25";
private static String user = "root";
private static String password = "root123";
```

You can modify these values to match your local database credentials.

---

### 🧱 DAO Pattern Summary

**Why DAO?**

* Encapsulates database access logic.
* Keeps Servlets clean and focused on request/response handling.
* Promotes modularity and easier testing.

**Example:**

```java
CandidatesDao candidateDao = new CandidatesDaoImpl();
List<CandidateNameDto> list = candidateDao.listAllCandidatesNames();
```

Each DAO class uses JDBC PreparedStatements for efficient, secure SQL execution.

---

### 🔐 Session Management

* On successful login, a `Voter` object is stored in session:

  ```java
  session.setAttribute("voter", voter);
  ```
* Before serving any page, servlets check if a session exists.
* On logout, the session is invalidated to prevent reuse.

---

### 🚀 Deployment & Setup Instructions

1. **Database Setup**

   * Create a MySQL database `iacsd_25`.
   * Run SQL scripts to create `users` and `candidates` tables.
   * Optionally create a stored procedure `voteCandidate(voterId, candidateId)` that:

     * Updates the voter’s status
     * Increments the selected candidate’s vote count

2. **Import Project**

   * Open in Eclipse or IntelliJ as a **Dynamic Web Project** or **Maven project**.

3. **Configure Tomcat**

   * Add Apache Tomcat (v10 or compatible).
   * Deploy the project.

4. **Access Application**

   * Open: `http://localhost:8080/onlinevoting/login.html`

---

### 💡 Features Implemented

✅ Voter login and authentication
✅ Role-based redirection (Voter/Admin)
✅ Candidate listing and voting
✅ Prevent double voting
✅ Session handling and logout
✅ Admin dashboard showing top candidates
✅ DAO pattern with JDBC
✅ Stored procedure integration

