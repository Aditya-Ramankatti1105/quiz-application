# Online Quiz Application

A comprehensive Java-based online quiz application with user authentication, quiz management, scoring, and leaderboard features.

## Features

### 1. User Authentication
- User registration with email validation
- Secure login with password hashing using BCrypt
- Password strength requirements (8+ chars, uppercase, lowercase, digit)
- User profile management

### 2. Quiz Management
- Administrators can create, edit, and delete quizzes
- Support for multiple topics
- Multiple-choice questions with single or multiple correct answers
- Quiz-taking interface with one question per screen

### 3. Quiz Taking
- Browse available quizzes by topic
- Take quizzes with immediate feedback
- Timer to track quiz duration
- Progress tracking across questions
- Submit quiz and get instant results

### 4. Scoring & Progress
- Automatic score calculation
- Quiz history tracking
- Performance statistics
- Time spent on quizzes

### 5. Leaderboard
- Overall leaderboard showing top scorers
- Quiz-specific leaderboards
- Ranking by total score and average percentage
- Attempt tracking

### 6. Admin Panel
- Create new quizzes and questions
- Manage existing quizzes
- View quiz statistics

## Project Structure

```
quiz-application/
├── src/main/java/com/quizapp/
│   ├── QuizApplication.java          # Main application entry point
│   ├── model/                        # Data models
│   │   ├── User.java
│   │   ├── Quiz.java
│   │   ├── Question.java
│   │   └── QuizAttempt.java
│   ├── service/                      # Business logic services
│   │   ├── UserService.java
│   │   ├── QuizService.java
│   │   ├── QuestionService.java
│   │   └── QuizAttemptService.java
│   ├── database/                     # Database management
│   │   ├── DatabaseConnection.java
│   │   └── DatabaseInitializer.java
│   ├── util/                         # Utility classes
│   │   ├── PasswordUtil.java
│   │   └── ValidationUtil.java
│   └── ui/                           # JavaFX UI screens
│       ├── LoginScreen.java
│       ├── RegistrationScreen.java
│       ├── MainDashboard.java
│       ├── QuizTakingScreen.java
│       ├── AdminQuizEditor.java
│       └── AdminQuizManager.java
├── pom.xml                           # Maven configuration
└── README.md                         # This file
```

## Technologies Used

- **Language**: Java 11+
- **UI Framework**: JavaFX
- **Database**: SQLite (JDBC)
- **Build Tool**: Maven
- **Security**: BCrypt for password hashing
- **Logging**: SLF4J + Logback
- **JSON**: Gson

## Dependencies

- JavaFX 21.0.1
- SQLite JDBC 3.44.0.0
- JBCrypt 0.4
- SLF4J 2.0.9
- Logback 1.4.11
- Gson 2.10.1

## Installation & Setup

### Prerequisites
- Java 11 or higher
- Maven 3.8.1 or higher

### Steps

1. **Clone or download the project**
   ```bash
   cd quiz-application
   ```

2. **Build the project**
   ```bash
   mvn clean install
   ```

3. **Run the application**
   ```bash
   mvn javafx:run
   ```

   Or compile and run:
   ```bash
   mvn clean package
   java -jar target/online-quiz-application-1.0.0.jar
   ```

## Usage Guide

### For Users

1. **Register an Account**
   - Click "Create Account"
   - Enter username (3-20 alphanumeric characters)
   - Enter valid email
   - Set a strong password (8+ chars, mixed case, digit)

2. **Login**
   - Enter credentials on login screen
   - Click "Login" to access dashboard

3. **Take a Quiz**
   - Go to "Available Quizzes" tab
   - Select quiz by topic or browse all
   - Click "Start Quiz"
   - Answer questions one at a time
   - Submit quiz to see results

4. **View Progress**
   - Go to "My Progress" tab
   - See all past quiz attempts
   - View scores and dates

5. **Check Leaderboard**
   - Go to "Leaderboard" tab
   - See top scorers overall
   - See ranking based on total and average scores

### For Administrators

1. **Admin Login**
   - Accounts can be created as admin in database or during development
   - Admin panel appears in dashboard when logged in as admin

2. **Create Quiz**
   - Click "Admin Panel" tab
   - Click "Create New Quiz"
   - Enter quiz title, description, and topic
   - Add questions with multiple-choice options
   - Mark correct answers
   - Click "Finish & Close"

3. **Manage Quizzes**
   - Click "Manage Quizzes"
   - View all quizzes
   - Delete quizzes as needed

## Database Schema

The application creates the following tables automatically:

- **users**: User accounts and credentials
- **quizzes**: Quiz definitions
- **questions**: Quiz questions
- **options**: Answer options for questions
- **quiz_attempts**: Records of user quiz attempts
- **user_answers**: Individual user answers to questions

## Security Features

1. **Password Security**
   - BCrypt hashing with salt
   - Minimum 12 rounds for hashing
   - Strong password requirements validation

2. **Input Validation**
   - Email format validation
   - Username format validation
   - Question and option text validation
   - SQL injection prevention through parameterized queries

3. **Data Integrity**
   - Foreign key constraints
   - Cascade delete for related records
   - Transaction support

## Error Handling

- Graceful exception handling with logging
- User-friendly error messages
- Input validation before database operations
- Database connection error recovery

## Limitations & Future Enhancements

### Current Limitations
- Single-user at a time (SQLite limitation)
- No real-time notifications
- Limited to single machine deployment

### Future Enhancements
- Multi-user support with MySQL/PostgreSQL
- Real-time multiplayer quizzes
- Quiz categories and subcategories
- Image support in questions and options
- Timed quizzes with automatic submission
- Export quiz results
- PDF report generation
- API endpoints for mobile apps

## Troubleshooting

### Database Issues
- Ensure `quiz_app.db` file has write permissions
- Delete `quiz_app.db` to reset database (schema will be recreated)

### JavaFX Issues
- Ensure JAVA_HOME is set correctly
- For M1 Mac users, may need to specify target platform

### Login Issues
- Verify username and password are correct
- Check that user is registered in system

## Documentation

- See inline code comments for detailed implementation notes
- Each service class documents its public methods
- Model classes document their responsibilities

## Author & License

Created as a comprehensive Java project demonstrating modern software architecture, database design, and JavaFX UI development.

## Support

For issues or questions, please review the code documentation and comments within each file.
