# 🎓 Online Quiz Application - Admin Setup Guide

Welcome to the Online Quiz Application! This guide explains how to set up admin accounts and manage the application.

---

## 📋 Table of Contents

1. [First-Time Setup](#first-time-setup)
2. [Creating Admin Accounts](#creating-admin-accounts)
3. [User Types & Roles](#user-types--roles)
4. [Admin Features](#admin-features)
5. [Regular User Features](#regular-user-features)
6. [Troubleshooting](#troubleshooting)

---

## 🚀 First-Time Setup

### Step 1: Install Java & Maven
The application requires:
- **Java 21** (JDK)
- **Maven 3.9.12** (or higher)

These should already be installed on your system.

### Step 2: Run the Application
```bash
cd "d:\quiz application"
mvn javafx:run
```

The application will start and show the **Login Selection Screen**.

---

## 👨‍💼 Creating Admin Accounts

There are **three ways** to create admin accounts:

### **Method 1: Make Existing User an Admin (Recommended)**

Once a user registers through the application, you can promote them to admin using the provided script:

**On Windows:**
```bash
run_makeadmin.bat username
```

**Example:**
```bash
run_makeadmin.bat john_doe
```

**Output:**
```
✅ User 'john_doe' is now an admin!
```

### **Method 2: Admin Code Login**

When logging in as admin:
1. Click **"👨‍💼 Admin Login"** on the login selection screen
2. Enter username and password
3. Enter the **Admin Code**: `ADMIN2024`
4. Click **"Sign In as Admin"**

**Note:** The user must already be registered and marked as admin in the database.

### **Method 3: Creating First Admin**

If you need to create the very first admin before any users exist:

**Using MakeAdminUtil directly:**
```bash
# Build the project first
cd "d:\quiz application"
mvn clean compile

# Run the admin utility
mvn exec:java -Dexec.mainClass=com.quizapp.util.MakeAdminUtil -Dexec.args="admin_username"
```

---

## 🎭 User Types & Roles

### **Admin Account**
- ✅ Create and manage quizzes
- ✅ Add questions with multiple options
- ✅ View all registered users
- ✅ View user management panel
- ✅ Take quizzes
- ✅ View performance analytics

### **Regular User Account**
- ✅ Take quizzes
- ✅ View quiz attempts and scores
- ✅ Track performance progress
- ✅ View leaderboard
- ❌ Cannot create quizzes
- ❌ Cannot manage users

---

## ⚙️ Admin Features

### 1. **Dashboard Access**
After admin login, you'll see tabs:
- 📝 **Available Quizzes** - Take quizzes
- 📊 **My Progress** - View scores and attempts
- 🏆 **Leaderboard** - See top performers
- ⚙️ **Admin Panel** - Exclusive admin tools

### 2. **Quiz Management**
In the **Admin Panel**:
- **Create New Quiz** - Add quiz title, topic, time limit
- **Add Questions** - Multiple choice questions with 4 options
- **Edit Quizzes** - Modify existing quizzes
- **Delete Quizzes** - Remove quizzes
- **View All Quizzes** - Manage quiz collection

### 3. **User Management**
- View all registered users
- See user roles (Admin/Regular)
- View registration dates
- Monitor user activities

---

## 👤 Regular User Features

### 1. **Registration**
1. Click **"👤 User Login"** on login screen
2. Click **"Create Account"** link
3. Fill in:
   - Username (3-20 alphanumeric characters)
   - Email (valid email format)
   - Password (min 8 chars, 1 uppercase, 1 lowercase, 1 digit)
4. Click **"Create Account"**

### 2. **Login**
1. Select **"👤 User Login"**
2. Enter username and password
3. Click **"Sign In"**

### 3. **Taking Quizzes**
1. Navigate to **📝 Available Quizzes** tab
2. Select a quiz from the list (it will highlight in blue)
3. Click **"▶️ Start"** button
4. Answer each question
5. Click **"✓ Submit Answer"** to confirm
6. Use navigation buttons to move between questions
7. Click **"✓ Submit Quiz"** when done

### 4. **Tracking Progress**
- Go to **📊 My Progress** tab
- View:
  - Total attempts
  - Average score
  - Best score
  - Recent attempt history

---

## 📊 Workflow Examples

### **Example 1: Setting Up First Admin**

```
1. User registers: "manager_user"
2. Run: run_makeadmin.bat manager_user
3. User logs in with Admin credentials
4. User can now create quizzes and manage system
```

### **Example 2: Creating a Quiz**

```
1. Admin logs in
2. Go to Admin Panel
3. Click "Create New Quiz"
4. Fill in:
   - Title: "Java Fundamentals"
   - Topic: "Programming"
   - Time Limit: 30 minutes
5. Add 5 questions with options
6. Save quiz
7. Users can now take the quiz
```

### **Example 3: Promoting Existing User**

```
1. User "student_john" registers via user login
2. You decide to make them an admin
3. Run: run_makeadmin.bat student_john
4. User logs out and back in
5. User sees admin login option now
6. User logs in with admin credentials + code "ADMIN2024"
```

---

## 🔑 Important Credentials

### **Admin Login Code**
```
ADMIN2024
```

**Note:** Change this code in production! It's located in `src/main/java/com/quizapp/ui/AdminLoginScreen.java` at line ~125

---

## ❓ Troubleshooting

### **Problem: "Invalid admin code"**
- **Solution:** Make sure you enter exactly `ADMIN2024`
- **Production:** Update the code in AdminLoginScreen.java

### **Problem: User not found when promoting**
- **Solution:** Verify the username is spelled correctly
- **Check:** User must be registered first

### **Problem: Admin login doesn't work after running script**
- **Solution:** 
  1. Verify user exists: Check database or try registering again
  2. Restart the application
  3. Try logging in with admin code

### **Problem: Can't run run_makeadmin.bat**
- **Solution:**
  1. Verify Java and Maven are installed
  2. Check paths in run_makeadmin.bat are correct
  3. Run from Command Prompt/PowerShell as Administrator
  4. Use forward slashes in paths

### **Problem: Database errors**
- **Solution:** 
  1. Delete `quiz_db.sqlite` file (database will recreate)
  2. Restart application
  3. Register as new user and promote to admin

---

## 📝 Quick Start for Customers

### **For First-Time Admin Setup:**
```bash
# 1. Start the application
mvn javafx:run

# 2. Register a user account through the UI
# 3. In another terminal/command prompt, make them admin:
run_makeadmin.bat your_username

# 4. Restart and login as admin with code ADMIN2024
```

### **For Adding More Admins:**
```bash
# Register user first through app UI
# Then promote:
run_makeadmin.bat new_admin_username
```

---

## 🔐 Security Notes

- Change the admin code (`ADMIN2024`) in production
- Use strong passwords for all admin accounts
- Keep the `quiz_db.sqlite` file secure
- Don't share the admin code with regular users

---

## 📞 Support

For technical issues:
1. Check the logs in application output
2. Verify Java/Maven installation
3. Ensure database file exists and is readable
4. Try deleting and recreating the database

---

**Version:** 1.0  
**Last Updated:** January 22, 2026
