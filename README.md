# Attendance Tracking System

A comprehensive full-stack attendance tracking system built with Spring Boot and React. Features include teacher/admin authentication, real-time attendance marking with autosave, timetable management, and statistical analysis with interactive graphs.

## Features

### Admin Features
- User management (create, update, delete teachers)
- Student management (add, edit, remove students)
- Class management (create classes and sections)
- Timetable creation and management
- Complete system control with cascade delete support

### Teacher Features
- View personal timetable (weekly and daily)
- Mark student attendance (individual or bulk)
- Auto-save functionality for seamless data entry
- Mark all students present with one click
- View detailed statistics and trends
- Interactive charts and graphs (daily, weekly, monthly)
- Class-wise and student-wise attendance reports

![](<assets/1.png>)
![](<assets/2.png>)
![](<assets/3.png>)

## Technology Stack

### Backend
- **Framework:** Spring Boot 3.2.1
- **Security:** Spring Security with JWT authentication
- **Database:** MariaDB 10.11
- **ORM:** Spring Data JPA with Hibernate
- **Build Tool:** Maven
- **Containerization:** Docker & Docker Compose

### Frontend
- **Framework:** React 18+
- **UI Library:** Material-UI (MUI)
- **Charts:** Recharts
- **HTTP Client:** Axios
- **Build Tool:** Vite
- **Routing:** React Router DOM v6

## Prerequisites

Before you begin, ensure you have the following installed:
- **Docker** - [Install Docker](https://www.docker.com/get-started)
- **Java** 17 or higher - [Install Java](https://adoptium.net/)
- **Maven** 3.6+ - [Install Maven](https://maven.apache.org/download.cgi)
- **Node.js** 18+ and npm - [Install Node.js](https://nodejs.org/)

## Quick Start

### Option 1: Automated Setup (Recommended)

Run the master setup script:

```bash
./setup-all.sh
```

This will:
1. Check all prerequisites
2. Start MariaDB in Docker
3. Create and seed the database
4. Build the Spring Boot application

The frontend will start at http://localhost:3000

## Accessing the Application

Once both backend and frontend are running:

- **Frontend UI:** http://localhost:3000 (Login page)
- **Backend API:** http://localhost:8080
- **Health Check:** http://localhost:8080/api/auth/me (requires authentication)

## Default Credentials

### Admin Account
- **Username:** `admin`
- **Password:** `admin123`

### Sample Teacher Accounts
| Username | Password | Full Name |
|----------|----------|-----------|
| john.doe | teacher123 | John Doe |
| jane.smith | teacher123 | Jane Smith |
| mike.wilson | teacher123 | Mike Wilson |

## Database Configuration

### Connection Details
- **Host:** localhost
- **Port:** 3306
- **Database:** attendance_db
- **Username:** attendance_user
- **Password:** attendance_pass

### Managing the Database

Stop the database:
```bash
docker-compose down
```

Start the database:
```bash
docker-compose up -d mariadb
```

View database logs:
```bash
docker logs attendance-mariadb
```

Access database CLI:
```bash
docker exec -it attendance-mariadb mysql -uattendance_user -pattendance_pass attendance_db
```

## API Documentation

### Authentication Endpoints

#### Login
```http
POST /api/auth/login
Content-Type: application/json

{
  "username": "admin",
  "password": "admin123"
}
```

Response:
```json
{
  "token": "eyJhbGc...",
  "tokenType": "Bearer",
  "user": {
    "id": 1,
    "username": "admin",
    "fullName": "System Administrator",
    "email": "admin@attendance.com",
    "role": "ADMIN"
  }
}
```

#### Get Current User
```http
GET /api/auth/me
Authorization: Bearer <token>
```

### Admin Endpoints

All admin endpoints require `Authorization: Bearer <token>` header with admin role.

#### Teacher Management
- `POST /api/admin/teachers` - Create teacher
- `GET /api/admin/teachers` - List all teachers
- `GET /api/admin/teachers/{id}` - Get teacher by ID
- `PUT /api/admin/teachers/{id}` - Update teacher
- `DELETE /api/admin/teachers/{id}` - Delete teacher

#### Student Management
- `POST /api/admin/students` - Create student
- `GET /api/admin/students` - List all students
- `GET /api/admin/students?classId={id}` - List students by class
- `GET /api/admin/students/{id}` - Get student by ID
- `PUT /api/admin/students/{id}` - Update student
- `DELETE /api/admin/students/{id}` - Delete student

#### Class Management
- `POST /api/admin/classes` - Create class
- `GET /api/admin/classes` - List all classes
- `GET /api/admin/classes/{id}` - Get class with students
- `PUT /api/admin/classes/{id}` - Update class
- `DELETE /api/admin/classes/{id}` - Delete class (cascades to students)

#### Timetable Management
- `POST /api/admin/timetable` - Create timetable entry
- `GET /api/admin/timetable` - List all timetable entries
- `GET /api/admin/timetable/teacher/{id}` - Get teacher's timetable
- `PUT /api/admin/timetable/{id}` - Update timetable entry
- `DELETE /api/admin/timetable/{id}` - Delete timetable entry

### Teacher Endpoints

All teacher endpoints require `Authorization: Bearer <token>` header with teacher role.

#### Timetable & Classes
- `GET /api/teacher/timetable` - Get my full timetable
- `GET /api/teacher/timetable/today` - Get today's classes
- `GET /api/teacher/classes` - Get my assigned classes
- `GET /api/teacher/classes/{classId}/students` - Get student list

#### Attendance Management
- `POST /api/teacher/attendance` - Mark individual attendance
- `POST /api/teacher/attendance/bulk` - Mark bulk attendance
- `POST /api/teacher/attendance/mark-all-present` - Mark all students present
- `GET /api/teacher/attendance/class/{classId}?date=YYYY-MM-DD` - Get attendance for class
- `PUT /api/teacher/attendance/{id}` - Update attendance record

#### Statistics & Analytics
- `GET /api/teacher/stats/class/{classId}?date=YYYY-MM-DD` - Get class statistics
- `GET /api/teacher/stats/student/{studentId}` - Get student statistics
- `GET /api/teacher/stats/overview?days=30` - Get overview statistics with trends

## Project Structure

```
attendance/
├── backend/                          # Spring Boot backend
│   ├── src/
│   │   ├── main/
│   │   │   ├── java/com/attendance/
│   │   │   │   ├── config/          # Security & app configuration
│   │   │   │   ├── controller/      # REST controllers
│   │   │   │   │   ├── admin/       # Admin endpoints
│   │   │   │   │   └── teacher/     # Teacher endpoints
│   │   │   │   ├── dto/             # Data Transfer Objects
│   │   │   │   ├── entity/          # JPA entities
│   │   │   │   ├── repository/      # Data repositories
│   │   │   │   ├── security/        # JWT & security
│   │   │   │   ├── service/         # Business logic
│   │   │   │   └── AttendanceApplication.java
│   │   │   └── resources/
│   │   │       ├── application.yml  # Application config
│   │   │       └── schema.sql       # Database schema
│   │   └── test/                    # Unit tests
│   └── pom.xml                      # Maven dependencies
├── docker-compose.yml               # Docker configuration
├── seed.sql                         # Sample data
├── setup-db.sh                      # Database setup script
├── build.sh                         # Build script
├── run.sh                           # Run script
├── setup.sh                         # Master setup script
└── README.md                        # This file
```

## Sample Data

The system comes pre-loaded with sample data:

- **1 Admin user** (admin/admin123)
- **3 Teachers** (john.doe, jane.smith, mike.wilson - all use teacher123)
- **4 Classes** (CS 101, Math 201, Physics 101, English 301)
- **30 Students** distributed across classes
- **8 Timetable entries** with various schedules
- **Sample attendance records** for the last 5 days

## Development

### Building the Project

```bash
cd backend
mvn clean install
```

### Running Tests

```bash
cd backend
mvn test
```

### Running in Development Mode

```bash
cd backend
mvn spring-boot:run
```

### Changing Database Password

1. Update `docker-compose.yml`
2. Update `backend/src/main/resources/application.yml`
3. Recreate the database:
   ```bash
   docker-compose down -v
   ./setup-db.sh
   ```

## Security

- **JWT Authentication:** All endpoints (except `/api/auth/login`) require valid JWT token
- **Password Encryption:** BCrypt hashing for all passwords
- **Role-Based Access:** Admin and Teacher roles with specific permissions
- **CORS:** Configured for localhost:3000 and localhost:8080
- **SQL Injection Prevention:** Parameterized queries via JPA

## Troubleshooting

### Database Connection Issues

```bash
# Check if container is running
docker ps | grep mariadb

# View logs
docker logs attendance-mariadb

# Restart container
docker-compose restart mariadb
```

### Port Already in Use

If port 8080 or 3306 is already in use:

1. For MariaDB (3306), update `docker-compose.yml`:
   ```yaml
   ports:
     - "3307:3306" 
   ```

2. For Spring Boot (8080), update `backend/src/main/resources/application.yml`:
   ```yaml
   server:
     port: 8081
   ```

### Build Failures

```bash
# Clean Maven cache
cd backend
mvn clean

# Rebuild
mvn package -DskipTests
```

## Features Implemented

### Admin Dashboard
- Modern React-based UI with Material-UI
- Complete system management interface
- Teacher CRUD operations with validation
- Student management with class filtering
- Class management with student count display
- Timetable management (basic implementation)
- Responsive design for mobile, tablet, and desktop

### Teacher Dashboard
- Personal timetable view
- Attendance marking interface with auto-save
- Mark all students present feature
- Interactive statistics dashboard with Recharts
- Daily attendance trends (line charts)
- Class-wise distribution (pie charts)
- Class-wise comparison (bar charts)
- Top students ranking
- Date range filters (7/30/90 days)

## Future Enhancements

Potential improvements:

- Enhanced timetable management with weekly grid view and conflict detection
- Export functionality (PDF/CSV) for reports
- Email notifications for low attendance
- Bulk student import (CSV)
- Mobile app (React Native)
- Real-time updates with WebSockets
- Audit logging
- Advanced reporting with custom date ranges

## License

This project is created for educational purposes.

## Support

For issues or questions:
1. Check the troubleshooting section
2. Review the API documentation
3. Check Docker and database logs
4. Ensure all prerequisites are properly installed

## Implementation Status

- Backend API: Complete
- Database & Schema: Complete
- Authentication & Security: Complete
- Docker Setup: Complete 
- Automation Scripts: Complete 
- Frontend React Application: Complete 
- Admin Dashboard: Complete 
- Teacher Dashboard: Complete 
- Attendance Marking with Auto-save: Complete 
- Statistics with Charts: Complete 

All core features have been implemented and are ready to use!
