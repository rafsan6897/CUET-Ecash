# CUET eCash System

A comprehensive electronic cash management system for Chittagong University of Engineering & Technology (CUET).

## Project Structure

```
├── ecash/          # Spring Boot Backend
├── frontendcuet/   # Frontend HTML/CSS/JS
└── README.md       # This file
```

## Prerequisites

- Java 17 or higher
- MySQL 8.0 or higher
- Maven 3.6 or higher
- Modern web browser

## Backend Setup (Spring Boot)

1. **Database Setup**
   ```sql
   CREATE DATABASE CUET_E_CASH;
   ```

2. **Configure Database Connection**
   - Open `ecash/src/main/resources/application.properties`
   - Update MySQL credentials if needed:
     ```properties
     spring.datasource.username=root
     spring.datasource.password=220427
     ```

3. **Run the Backend**
   ```bash
   cd ecash
   mvn spring-boot:run
   ```
   
   The backend will start on `http://localhost:8080`

## Frontend Setup

1. **Open Frontend**
   - Navigate to `frontendcuet/` directory
   - Open `loginpage.html` in your web browser
   - Or serve it using a local web server

2. **Using Live Server (Recommended)**
   ```bash
   cd frontendcuet
   # If you have Node.js installed
   npx serve .
   ```

## Testing the System

### 1. Backend Health Check
Visit: `http://localhost:8080/api/test/health`

Expected response:
```json
{
  "status": "OK",
  "message": "CUET eCash Backend is running",
  "timestamp": 1234567890
}
```

### 2. Database Status Check
Visit: `http://localhost:8080/api/test/db-status`

This will show:
- Database connection status
- Number of users and halls created
- List of available halls

## Default Login Credentials

The system comes with pre-configured accounts:

### Admin Account
- **Email:** `admin@cuet.ac.bd`
- **Password:** `admin123`
- **Role:** Admin

### Officer Account
- **Email:** `officer@cuet.ac.bd`
- **Password:** `officer123`
- **Role:** Officer

### Student Account
- Students need to register through the signup page
- Use the signup form to create a new student account

## Features

- **Authentication & Authorization**
  - JWT-based authentication
  - Role-based access control (Admin, Officer, Student)
  
- **User Management**
  - Pre-defined admin and officer accounts
  - Student self-registration
  
- **Database Integration**
  - MySQL database with JPA/Hibernate
  - Automatic table creation and data initialization

## API Endpoints

### Authentication
- `POST /api/auth/login` - User login
- `POST /api/auth/signup/student` - Student registration

### Testing
- `GET /api/test/health` - System health check
- `GET /api/test/db-status` - Database connectivity check

### Admin Endpoints
- `GET /api/admin/**` - Admin-specific operations

### Officer Endpoints
- `GET /api/officer/**` - Officer-specific operations

### Student Endpoints
- `GET /api/student/**` - Student-specific operations

## Database Schema

The system automatically creates the following tables:
- `User` - Base user authentication
- `Admin` - Admin-specific information
- `Officer` - Officer-specific information
- `Student` - Student-specific information
- `Hall` - Dormitory/Hall information
- `Payment` - Payment records
- `Notice` - System notices
- `ExamApproval` - Exam approval records

## Development Notes

- The backend uses Spring Security with JWT tokens
- CORS is configured to allow frontend connections
- Database tables are auto-created on first run (`create-drop` mode for development)
- Default data (halls, admin, officer) is initialized automatically

## Troubleshooting

### 1. Database Connection Issues
- **Problem**: Tables not being created
- **Solution**: 
  - Ensure MySQL is running on port 3306
  - Check database credentials in `application.properties`
  - The database `CUET_E_CASH` will be created automatically
  - Check console logs for Hibernate SQL statements

### 2. Login Issues
- **Problem**: Admin/Officer login failing
- **Solution**:
  - Check console logs for "Login attempt for email: ..."
  - Verify database has been initialized (check `/api/test/db-status`)
  - Ensure you're selecting the correct role in the frontend

### 3. Student Signup Issues
- **Problem**: Student registration failing
- **Solution**:
  - Check console logs for validation errors
  - Ensure all required fields are filled
  - Mobile number format: `01XXXXXXXXX` (11 digits starting with 01)
  - Select a valid hall from the dropdown

### 4. CORS Issues
- **Problem**: Frontend can't connect to backend
- **Solution**:
  - Ensure backend is running on port 8080
  - Check browser console for CORS errors
  - Backend has `@CrossOrigin` annotations

### 5. JWT Token Issues
- **Problem**: Authentication errors
- **Solution**:
  - Tokens expire after 10 hours
  - Clear browser localStorage if experiencing auth issues
  - Check browser developer tools → Application → Local Storage

## Step-by-Step Testing

1. **Start Backend**: Run `mvn spring-boot:run` in `ecash/` directory
2. **Check Health**: Visit `http://localhost:8080/api/test/health`
3. **Check Database**: Visit `http://localhost:8080/api/test/db-status`
4. **Test Login**: Open frontend and login with admin credentials
5. **Test Signup**: Register a new student account
6. **Verify Data**: Check database status again to see new user

## Contributing

1. Fork the repository
2. Create a feature branch
3. Make your changes
4. Test thoroughly
5. Submit a pull request

## License

This project is developed for educational purposes at CUET.
