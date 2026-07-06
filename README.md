# Library Management System (JDBC)

A Java-based console application for managing library operations using PostgreSQL as the backend database. This system provides complete CRUD functionality for books and members, along with book issuance and return tracking.

## 🛠️ Technologies Used

- **Java** - Core programming language (JDBC API)
- **PostgreSQL** - Relational database management system
- **JDBC (Java Database Connectivity)** - Database connectivity driver
- **SQL** - Database queries (DDL & DML)

## 📋 Features

- Add, view, update, and delete books
- Register and view library members
- Issue books to members with availability tracking
- Return books with automatic inventory updates
- Automatic database and table creation on first run

## 🔧 Prerequisites & Installation

### Step 1: Install Java Development Kit (JDK)

**Windows:**
1. Download JDK 17 or later from [Oracle JDK](https://www.oracle.com/java/technologies/downloads/) or [OpenJDK](https://jdk.java.net/)
2. Run the installer and follow the wizard
3. Set `JAVA_HOME` environment variable:
   - Open System Properties → Environment Variables
   - Add new system variable: `JAVA_HOME` = path to JDK installation (e.g., `C:\Program Files\Java\jdk-17`)
   - Edit `Path` variable and add `%JAVA_HOME%\bin`
4. Verify installation:
   ```bash
   java -version
   javac -version
   ```

### Step 2: Install PostgreSQL Database

**Windows:**
1. Download PostgreSQL 14+ from [postgresql.org](https://www.postgresql.org/download/windows/)
2. Run the installer (choose default settings for most options)
3. **Important:** Note the password you set for the `postgres` user during installation
4. Complete the installation

### Step 3: Configure PostgreSQL Password (if needed)

The application uses default credentials. If your PostgreSQL `postgres` user has a different password:
1. Open pgAdmin or use psql command line
2. Change the password to `1234` or update the `PASSWORD` constant in `Main.java`:
   ```java
   static final String PASSWORD = "your_password_here";
   ```

## 🚀 Running the Project

### Step 1: Navigate to Project Directory
```bash
cd C:\Users\Bharat\OneDrive\Desktop\LibraryManagmentJDBC
```

### Step 2: Add PostgreSQL JDBC Driver to Classpath
The project includes `lib/postgresql-42.7.12.jar`. Ensure it's in your classpath:
```bash
# Compile the project
javac -cp "lib/postgresql-42.7.12.jar;src" -d bin src/Main.java

# Run the application
java -cp "lib/postgresql-42.7.12.jar;bin" Main
```

**Note:** On Linux/Mac, use `:` instead of `;` as classpath separator:
```bash
javac -cp "lib/postgresql-42.7.12.jar:src" -d bin src/Main.java
java -cp "lib/postgresql-42.7.12.jar:bin" Main
```

### Step 3: Start PostgreSQL Service (if not running)

**Windows:**
- PostgreSQL typically runs as a Windows service automatically
- To manually start: Open Services (`services.msc`) → Start "postgresql-x64-14" (or your version)
- Or via command line:
  ```bash
  net start postgresql-x64-14
  ```

### Step 4: First-Time Database Setup

On first run, the application will automatically:
1. Connect to the default `postgres` database
2. Create a new database named `library_db`
3. Create three tables: `books`, `members`, and `issued_books`

No manual database setup required!

### Step 5: Execute the Application

Run the compiled Main class:
```bash
java -cp "lib/postgresql-42.7.12.jar;bin" Main
```

You will see the main menu:
```
===== LIBRARY MANAGEMENT SYSTEM =====
1. Add Book
2. View All Books
3. Update Book
4. Delete Book
5. Register Member
6. View All Members
7. Issue Book
8. Return Book
9. Exit
Enter your choice:
```

## 📊 Database Schema

### Books Table
| Column | Type | Description |
|--------|------|-------------|
| book_id | SERIAL (PK) | Auto-generated book identifier |
| title | VARCHAR(150) | Book title (required) |
| author | VARCHAR(100) | Book author |
| isbn | VARCHAR(20) | ISBN number |
| quantity | INT | Total copies available |
| available_copies | INT | Currently available copies |

### Members Table
| Column | Type | Description |
|--------|------|-------------|
| member_id | SERIAL (PK) | Auto-generated member identifier |
| name | VARCHAR(100) | Member name (required) |
| phone | VARCHAR(15) | Contact phone number |

### Issued Books Table
| Column | Type | Description |
|--------|------|-------------|
| issue_id | SERIAL (PK) | Auto-generated issue identifier |
| book_id | INT (FK) | Reference to books table |
| member_id | INT (FK) | Reference to members table |
| issue_date | DATE | Date book was issued (defaults to current) |
| return_date | DATE | Date book was returned (NULL if still issued) |

## 🎯 Usage Examples

### Adding a Book:
```
Select option 1 → Add Book
Title: The Great Gatsby
Author: F. Scott Fitzgerald
ISBN: 9780743273565
Quantity: 5
```

### Registering a Member:
```
Select option 5 → Register Member
Name: John Doe
Phone: 555-1234
```

### Issuing a Book:
```
Select option 7 → Issue Book
Enter Book ID: 1
Enter Member ID: 1
Book issued successfully.
```

### Returning a Book:
```
Select option 8 → Return Book
[Displays all currently issued books with Issue IDs]
Enter Issue ID to return: 1
Book returned successfully.
```

## 🔒 Security Notes

- All SQL operations use `PreparedStatement` to prevent SQL injection attacks
- Database credentials are stored in constants (consider moving to environment variables for production)
- Input validation handles non-numeric inputs gracefully

## 📦 Project Structure

```
LibraryManagmentJDBC/
├── lib/
│   └── postgresql-42.7.12.jar    # PostgreSQL JDBC driver
├── src/
│   └── Main.java                  # Main application source
├── bin/
│   └── Main.class                 # Compiled class file
└── README.md                      # This file
```

## 🐛 Troubleshooting

**Connection refused error:**
- Ensure PostgreSQL service is running
- Check if PostgreSQL is listening on port 5432

**Authentication failed:**
- Verify the `postgres` user password in the code matches your PostgreSQL installation
- Update the `PASSWORD` constant in `Main.java` if needed

**JDBC driver not found:**
- Ensure the `lib/postgresql-42.7.12.jar` file exists
- Verify classpath includes the JAR file when compiling and running