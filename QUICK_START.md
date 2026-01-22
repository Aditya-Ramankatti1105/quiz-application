# 🚀 Quick Start Guide

## For Customers - Getting Started in 5 Minutes

---

## **Step 1: Run the Application**

Open Command Prompt or PowerShell and run:

```bash
cd "d:\quiz application"
mvn javafx:run
```

The application will launch with a beautiful login screen.

---

## **Step 2: Choose Your Login Type**

### **Option A: Regular User**
1. Click **"👤 User Login"**
2. **First time?** Click **"Create Account"**
   - Username: (3-20 characters)
   - Email: (valid email)
   - Password: (min 8 chars, with uppercase, lowercase, digit)
3. Click **"Create Account"**
4. Login with your credentials

### **Option B: Administrator**
1. Click **"👨‍💼 Admin Login"**
2. Enter username and password
3. Enter Admin Code: **`ADMIN2024`**
4. Click **"Sign In as Admin"**

---

## **Step 3: Create Your First Admin**

### **If you want to make someone an admin:**

1. Have them register as a regular user first
2. Open Command Prompt
3. Run:
```bash
run_makeadmin.bat username_here
```

Example:
```bash
run_makeadmin.bat john_doe
```

✅ That user is now an admin!

---

## **Step 4: Admin Functions**

Once logged in as admin, you can:

### 📝 **Create Quizzes**
- Go to **Admin Panel**
- Click **"Create New Quiz"**
- Fill title, topic, time limit
- Add 5-10 questions
- Save

### 👥 **View Users**
- Click **"User Management"** in Admin Panel
- See all registered users
- View admin status

### 📊 **View Analytics**
- Go to **My Progress** tab
- See scores and leaderboard
- Track performance

---

## **Step 5: Users Taking Quizzes**

### **Regular users can:**
1. Go to **📝 Available Quizzes**
2. Click on any quiz to select it (turns blue)
3. Click **"▶️ Start"**
4. Answer questions
5. Click **"✓ Submit Answer"** after each
6. Click **"✓ Submit Quiz"** at the end

---

## **Common Admin Tasks**

### Make User an Admin
```bash
run_makeadmin.bat username
```

### Check Users
1. Login as admin
2. Go to **Admin Panel** → **User Management**
3. See all users and their roles

### Create Quiz
1. Admin Panel → **Create New Quiz**
2. Enter details
3. Add questions (each needs 4 options)
4. Save

---

## **Passwords Requirements**

- **Minimum 8 characters**
- **At least 1 UPPERCASE letter**
- **At least 1 lowercase letter**
- **At least 1 digit (0-9)**

Example valid passwords:
- `Password123`
- `Quiz@Admin1`
- `Test2024Pass`

---

## **Admin Code**

When logging in as admin:
- **Username:** Your username
- **Password:** Your password
- **Admin Code:** `ADMIN2024`

⚠️ **Note:** Change this in production for security!

---

## **Troubleshooting**

| Problem | Solution |
|---------|----------|
| Can't start app | Make sure Java & Maven are installed |
| Invalid admin code | Check it's exactly `ADMIN2024` |
| User not found in admin script | Register user first through app |
| Quiz not showing | Make sure it's saved in Admin Panel |
| Can't submit answer | Select an option first |

---

## **Database**

- Database file: `quiz_db.sqlite`
- **If you need to reset:** Delete the file, restart app
- **Backup:** Keep copies of `quiz_db.sqlite` for backup

---

## **Need More Help?**

See **ADMIN_SETUP_GUIDE.md** for detailed instructions.

---

**Happy Quizzing! 🎉**
