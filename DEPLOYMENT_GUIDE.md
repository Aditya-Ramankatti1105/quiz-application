# 📦 Customer Delivery & Deployment Guide

## For IT Teams / System Administrators

---

## **What's Included**

```
quiz application/
├── pom.xml                          # Maven configuration
├── src/
│   ├── main/java/com/quizapp/      # Application source code
│   └── resources/                   # Resources (logback config)
├── target/                          # Build output
├── run_makeadmin.bat                # Admin creation script
├── QUICK_START.md                   # User quick start
├── ADMIN_SETUP_GUIDE.md             # Detailed admin guide
└── quiz_db.sqlite                   # Database (auto-created)
```

---

## **System Requirements**

### **Minimum Requirements**
- **OS:** Windows 7 or later (also works on Linux/Mac)
- **Java:** JDK 21 or higher
- **Maven:** 3.9.0 or higher
- **RAM:** 512 MB minimum (1 GB recommended)
- **Disk:** 500 MB available space
- **Screen:** 1366x768 minimum resolution

### **Recommended**
- **OS:** Windows 10/11
- **Java:** JDK 21 (Latest LTS)
- **RAM:** 2 GB
- **Display:** 1920x1080 or higher

---

## **Installation Steps**

### **Step 1: Install Java & Maven**

**Download Java:**
1. Go to https://www.oracle.com/java/technologies/downloads/#java21
2. Download JDK 21
3. Install to `C:\Program Files\Java\jdk-21`

**Download Maven:**
1. Go to https://maven.apache.org/download.cgi
2. Download Maven 3.9.12 or higher
3. Extract to `C:\Program Files\Apache\maven-3.9.12`

**Set Environment Variables:**
1. Open System Properties → Environment Variables
2. Add `JAVA_HOME`: `C:\Program Files\Java\jdk-21`
3. Add `MAVEN_HOME`: `C:\Program Files\Apache\maven-3.9.12`
4. Add to `PATH`: `%JAVA_HOME%\bin;%MAVEN_HOME%\bin`

**Verify Installation:**
```bash
java -version          # Should show Java 21
mvn -version          # Should show Maven 3.9.x
```

### **Step 2: Extract Application**

1. Extract `quiz application.zip` to `D:\quiz application`
2. Or any preferred location

### **Step 3: Initialize Database**

Run the app once (it will auto-create the database):

```bash
cd "d:\quiz application"
mvn javafx:run
```

Let it run for 10-15 seconds, then close.

---

## **Running the Application**

### **Standard Start**
```bash
cd "d:\quiz application"
mvn javafx:run
```

### **Create Desktop Shortcut**

**On Windows:**
1. Create a batch file `start_app.bat`:
```batch
@echo off
cd /d "d:\quiz application"
mvn javafx:run
pause
```

2. Create shortcut to this batch file
3. Users can double-click to start

### **Background Execution**
```bash
# Windows - start in background
start /B mvn javafx:run

# Linux/Mac
nohup mvn javafx:run &
```

---

## **Admin Account Setup**

### **First Time: Create Initial Admin**

#### Method 1: Via Registration
1. Start app
2. Register a regular user
3. Run promotion script:
```bash
run_makeadmin.bat username
```

#### Method 2: Direct Database
1. Stop application
2. Open `quiz_db.sqlite` with SQLite viewer
3. Update users table:
```sql
UPDATE users SET is_admin = 1 WHERE username = 'your_username';
```
4. Restart application

### **Adding More Admins**

```bash
# After user registers through UI
run_makeadmin.bat new_admin_username
```

---

## **Configuration**

### **Change Admin Code** (Production)

**File:** `src/main/java/com/quizapp/ui/AdminLoginScreen.java`
**Line:** ~125

Change:
```java
if (!adminCode.equals("ADMIN2024")) {
```

To:
```java
if (!adminCode.equals("YOUR_SECRET_CODE")) {
```

Then rebuild:
```bash
mvn clean compile
```

### **Database Location**

Default: `quiz_db.sqlite` in application folder

To change, modify:
`src/main/java/com/quizapp/database/DatabaseConnection.java`

---

## **Backup & Restore**

### **Backup Database**

```bash
# Copy the database file
copy quiz_db.sqlite quiz_db_backup.sqlite

# Or use file explorer to copy
```

### **Restore Database**

```bash
# If corrupted, restore from backup
copy quiz_db_backup.sqlite quiz_db.sqlite

# Or delete to recreate empty
del quiz_db.sqlite
# Restart app to recreate
```

---

## **Network Deployment** (Optional)

### **Shared Network Drive**

1. Place on network share: `\\server\QuizApp`
2. Users create shortcut pointing to:
```batch
\\server\QuizApp\run_app.bat
```

3. Each user gets local database or shared (if configured)

### **Local Installation**

Better approach - install locally on each machine:
1. Copy folder to each machine
2. Users run locally
3. Periodically sync databases if needed

---

## **Troubleshooting**

### **Java Not Found**
```
Solution: Set JAVA_HOME environment variable and restart command prompt
```

### **Maven Not Found**
```
Solution: Set MAVEN_HOME environment variable and add to PATH
```

### **Port Already in Use**
```bash
# Check what's using port 8080 (if applicable)
netstat -ano | findstr :8080

# The app uses random ports by default, so unlikely issue
```

### **Database Locked**
```
Solution: Close all app instances, wait 30 seconds, try again
```

### **Out of Memory**
```bash
# Increase heap size
set MAVEN_OPTS=-Xmx2048m
mvn javafx:run
```

---

## **Maintenance**

### **Regular Tasks**

- **Weekly:** Backup database
- **Monthly:** Check for Java/Maven updates
- **Quarterly:** Verify disk space

### **Cleaning Up**

```bash
# Remove build artifacts
mvn clean

# Remove dependencies cache
rmdir /s %USERPROFILE%\.m2\repository
```

---

## **Security Recommendations**

1. **Change admin code** in production
2. **Use strong passwords** (enforced by app)
3. **Regular backups** of database
4. **Restrict database access** to authorized users
5. **Update Java** to latest version
6. **Monitor user accounts** regularly
7. **Archive old databases** for compliance

---

## **Scaling Considerations**

### **Single User**
- Current setup is perfect
- Local database on machine

### **Small Team (2-20 users)**
- Install on each machine locally
- Periodic database sync
- Or use shared network database

### **Large Organization (20+ users)**
- Consider database server (PostgreSQL/MySQL)
- Modify `DatabaseConnection.java` for server connection
- Use load balancer if needed

---

## **Support Information**

For issues, check:
1. Logs in console output
2. Database integrity: Delete and recreate
3. Java/Maven versions
4. File permissions
5. Firewall/antivirus blocking

---

## **Deployment Checklist**

- [ ] Java 21 installed and verified
- [ ] Maven installed and verified
- [ ] Application extracted to deployment folder
- [ ] Database initialized (first run)
- [ ] Initial admin account created
- [ ] Users registered and promoted if needed
- [ ] Admin code documented (if changed)
- [ ] Backup strategy implemented
- [ ] Shortcuts/launchers created
- [ ] User documentation provided
- [ ] Testing completed

---

## **Version Information**

- **App Version:** 1.0
- **Java Target:** 21
- **Database:** SQLite
- **Build Tool:** Maven 3.9.12
- **Framework:** JavaFX

---

**Deployment Date:** _____________  
**Deployed By:** _____________  
**Admin Contact:** _____________

---

For technical support or customization needs, contact the development team.
