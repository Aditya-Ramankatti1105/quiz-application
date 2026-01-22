# 📋 Admin & Customer Setup Summary

## Quick Reference for Your Customer

---

## **How to Become Admin - 3 Easy Methods**

### **Method 1: Using the run_makeadmin.bat Script (EASIEST)**

1. User registers as regular user through app
2. Open Command Prompt/PowerShell
3. Navigate to app folder:
   ```bash
   cd "d:\quiz application"
   ```
4. Run:
   ```bash
   run_makeadmin.bat username_here
   ```
5. Restart app - user is now admin! ✅

**Example:**
```bash
run_makeadmin.bat john_smith
# ✅ User 'john_smith' is now an admin!
```

---

### **Method 2: Using Admin Login Code**

If user is already in database:

1. Start app
2. Click **"👨‍💼 Admin Login"**
3. Enter username and password
4. Enter code: **`ADMIN2024`**
5. Click **"Sign In as Admin"**

---

### **Method 3: Direct Database Update (Technical)**

For IT teams:

1. Open `quiz_db.sqlite` with SQLite viewer
2. Run SQL:
   ```sql
   UPDATE users SET is_admin = 1 WHERE username = 'username';
   ```
3. Restart app

---

## **User Types**

### **Admin** 👨‍💼
- ✅ Create quizzes
- ✅ Add questions
- ✅ Manage users
- ✅ View analytics
- ✅ Take quizzes
- ✅ View leaderboard

**Admin Login:** Username + Password + Code `ADMIN2024`

### **Regular User** 👤
- ✅ Take quizzes
- ✅ View scores
- ✅ Track progress
- ✅ See leaderboard
- ❌ Cannot manage system

**User Login:** Username + Password only

---

## **Step-by-Step: Making Your First Admin**

### **Scenario: You want to make "Sarah" an admin**

```
Step 1: Sarah registers
   - App starts
   - Click "👤 User Login"
   - Click "Create Account"
   - Fill: username: sarah, password: StrongPass123!
   - Sarah logs out

Step 2: You promote Sarah
   - Open Command Prompt
   - cd "d:\quiz application"
   - run_makeadmin.bat sarah
   - Output: ✅ User 'sarah' is now an admin!

Step 3: Sarah logs in as admin
   - Sarah starts app
   - Click "👨‍💼 Admin Login"
   - Enter username: sarah
   - Enter password: StrongPass123!
   - Enter code: ADMIN2024
   - Sarah sees Admin Panel! ✅
```

---

## **Critical Information for Your Customer**

### **Admin Code:**
```
ADMIN2024
```
⚠️ **IMPORTANT:** Change this in production for security!

### **Database File:**
```
quiz_db.sqlite
```
- Stores all users and quizzes
- **Backup regularly!**
- If corrupted, delete to recreate

### **Password Requirements:**
- Minimum 8 characters
- At least 1 UPPERCASE letter
- At least 1 lowercase letter
- At least 1 number

---

## **Files Provided**

1. **Application** - Full working app with UI
2. **QUICK_START.md** - 5-minute getting started guide
3. **ADMIN_SETUP_GUIDE.md** - Detailed instructions
4. **DEPLOYMENT_GUIDE.md** - IT/sysadmin guide
5. **run_makeadmin.bat** - Admin creation script

---

## **Common Tasks**

| Task | How To |
|------|--------|
| Start App | `mvn javafx:run` |
| Make User Admin | `run_makeadmin.bat username` |
| Create Quiz | Admin Login → Admin Panel → Create |
| View Users | Admin Login → Admin Panel → Users |
| Reset Database | Delete `quiz_db.sqlite` + restart |
| Change Admin Code | Edit `AdminLoginScreen.java` line 125 |

---

## **Support Contacts**

**For Installation Issues:**
- Verify Java 21 is installed
- Verify Maven 3.9.12 is installed
- Check internet connection for initial download

**For Database Issues:**
- Delete `quiz_db.sqlite`
- Restart application
- System will recreate database

**For User Issues:**
- Password must meet requirements
- Username must be 3-20 characters
- All usernames are unique

---

## **All Documents**

📄 **QUICK_START.md**
- For end users
- 5-minute setup
- Basic operations

📋 **ADMIN_SETUP_GUIDE.md**
- Comprehensive guide
- All features explained
- Troubleshooting included

📦 **DEPLOYMENT_GUIDE.md**
- For IT teams
- Installation steps
- Server deployment
- Maintenance procedures

---

## **Training Outline for Customer**

### **Session 1: Basics (15 min)**
1. Start application
2. Create test user account
3. Login as regular user
4. Take a sample quiz

### **Session 2: Admin Features (20 min)**
1. Promote user to admin
2. Login as admin
3. Create sample quiz
4. View user management

### **Session 3: Maintenance (10 min)**
1. Backup database
2. Change admin code
3. User management
4. Troubleshooting

---

## **Checklists**

### **Before Delivery**
- [ ] Test on customer's machine
- [ ] Verify Java/Maven installed
- [ ] Create first admin account
- [ ] Test quiz creation
- [ ] Test user registration
- [ ] Backup database
- [ ] Provide all documentation

### **Customer Setup**
- [ ] Follow QUICK_START.md
- [ ] Create first admin
- [ ] Test basic features
- [ ] Create sample quiz
- [ ] Invite test users

---

## **Quick Command Reference**

```bash
# Start application
mvn javafx:run

# Make user admin
run_makeadmin.bat username

# Check Java version
java -version

# Check Maven version
mvn -version

# Clean build
mvn clean compile

# Full rebuild
mvn clean install
```

---

## **Emergency Procedures**

**If app won't start:**
```bash
# Clear cache
mvn clean

# Rebuild
mvn compile

# Run
mvn javafx:run
```

**If database is corrupted:**
```bash
# Delete database file
del quiz_db.sqlite

# Restart app (will recreate)
mvn javafx:run
```

**If admin password forgotten:**
```bash
# Delete database, recreate users
del quiz_db.sqlite
# Restart app
mvn javafx:run
# Register new admin
```

---

## **Contact & Support**

Send the customer these guides:
1. **QUICK_START.md** - Most important
2. **ADMIN_SETUP_GUIDE.md** - For detailed questions
3. **DEPLOYMENT_GUIDE.md** - For IT team

---

## **Version & Date**

- **Version:** 1.0 (Production Ready)
- **Date:** January 22, 2026
- **Java Target:** 21 LTS
- **Framework:** JavaFX (Modern UI)
- **Database:** SQLite

---

**🎉 Application is ready for customer delivery!**

All documentation and guides are complete.

For the best customer experience:
1. Share QUICK_START.md first
2. Follow up with ADMIN_SETUP_GUIDE.md
3. Keep DEPLOYMENT_GUIDE.md for IT team reference
