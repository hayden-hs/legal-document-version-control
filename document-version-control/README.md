# Legal Document Version Control System

## 1. Project Overview
This is a Java network application for managing legal document versions. It uses **Client-Server architecture** with **Java Swing** for GUI and **MySQL** for database.

> **About Project Scope**
> At first, I wanted to make a Git-like system with branching features. But the TA said *"Version control involves advanced graph theory which is very tricky,"* so I changed my plan. Instead of graph structure, I focused on **Linear Versioning** and made sure to implement **Core Java Concepts (Networking, Multithreading, JDBC)** properly.

## 2. Configuration
**Important:** Before running, you need to change the database password.
I put a default password `"1234"` in the code for testing.

**Please update these files with your MySQL password:**

* **Server.java**
  * Find `db = new DatabaseManager("1234");` in the constructor
  * Replace `"1234"` with your actual MySQL root password

* **TestDatabase.java** (optional, just for testing)
  * Find `String password = "1234";` in the main method
  * Update it with your password

## 3. Prerequisites & Setup

### Database Setup
Make sure MySQL is running on port **3306**.

**Steps:**
1. Open MySQL (Workbench or command line)
2. Create database: `documentdb` (name must be exactly this)
3. Run the SQL script: `db_setup.sql` (located in project root)
   - This creates the table structure and some sample data

### Dependencies (Maven)
This project uses Maven. Make sure `pom.xml` is loaded to get these libraries:
* `mysql-connector-j` - for database connection
* `jfreechart` - for making graphs
* `java-diff-utils` - for comparing text files

## 4. Key Features

### Networking & Multithreading (Server.java)
* Made my own TCP protocol with commands: UPLOAD, LIST, GET, DELETE, STATS, DOWNLOAD
* Server creates a new Thread for each client connection
* This allows multiple users to connect at the same time without blocking

### Database (DatabaseManager.java)
* Uses PreparedStatement to prevent SQL injection
* Stores file content and metadata (author, date, size) in MySQL
* Automatic version increment for same filename

### GUI & Visualization (SimpleClient.java)
* **Statistics Feature:** Users can select multiple documents and see a size trend chart (JFreeChart line graph)
* **Compare Feature:** Users can select two versions and see differences side-by-side with color highlighting
  - Red background: Deleted lines
  - Green background: Added lines
  - Yellow background: Changed lines

## 5. How to Run

### Step 1: Start Server
Run `Server.java` first.
* Connects to MySQL database
* Listens on port 8080
* You should see: `Server started. Waiting for clients...`

### Step 2: Start Client
Run `SimpleClient.java`
* GUI window will open
* You can run multiple clients to test concurrent connections

### Step 3: Testing
1. **Upload a file:**
   - Click "Upload" button
   - Choose file
   - Enter author name
   - Click OK

2. **Refresh list:**
   - Click "Refresh" button to see uploaded documents

3. **View Statistics:**
   - Select multiple rows (hold Ctrl/Cmd key)
   - Click "Statistics" to see size trend chart

4. **Compare versions:**
   - Select exactly 2 rows (hold Ctrl/Cmd key)
   - Click "Compare" to see differences with color highlighting

5. **Delete document:**
   - Select a row
   - Click "Delete"

---

## Notes
* Make sure MySQL is running on port 3306 before starting the server
* Default password in code is "1234" - change it to your MySQL password
* You can run multiple SimpleClient instances to test concurrent connections
* The system uses linear versioning (v1, v2, v3...) not branching