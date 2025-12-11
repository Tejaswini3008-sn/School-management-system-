# Quick Start Guide - School Management System

## Prerequisites

Ensure you have installed:
- Java JDK 17 or higher
- Apache Tomcat 10 or higher (Jakarta EE compatible)
- Maven 3.8 or higher

### Verify Installation

```bash
# Check Java
java -version
# Should output: openjdk version "17" (or higher)

# Check Maven
mvn -version
# Should output: Apache Maven 3.8.x (or higher)
```

---

## Installation Steps

### Step 1: Navigate to Project Directory

```bash
cd "Teja Matric Higher Secondary School Java Project Management system"
```

### Step 2: Build the Project

```bash
mvn clean install
```

This will:
- Compile all Java source files
- Run tests
- Package into WAR file: `target/school-management-system.war`

### Step 3: Deploy to Tomcat

**Option A: Manual Deployment**

```bash
# Copy WAR file to Tomcat
cp target/school-management-system.war /path/to/tomcat/webapps/sms.war

# Start Tomcat
/path/to/tomcat/bin/startup.sh
```

**Option B: Using Maven Tomcat Plugin**

```bash
mvn tomcat7:deploy
```

### Step 4: Access the Application

Open browser and navigate to:
```
http://localhost:8080/sms/
```

You will be redirected to login page automatically.

---

## First-Time Usage

### Login with Default Credentials

The system automatically creates 4 default users on first startup:

| Role | Username | Password |
|------|----------|----------|
| Admin | admin | admin123 |
| Teacher | teacher | teacher123 |
| Student | student | student123 |
| Parent | parent | parent123 |

### Test Each Module

1. **Admin Module**
   - Login as `admin`/`admin123`
   - Go to: Admin Dashboard → User Management
   - View all users, create new user, reset passwords
   - Try: Backup & Restore features

2. **Teacher Module**
   - Login as `teacher`/`teacher123`
   - Go to: Teacher Dashboard → Homework Management
   - Create new homework assignment
   - Try: Mark Attendance feature

3. **Student Module**
   - Login as `student`/`student123`
   - Go to: Student Dashboard → Homework
   - View available homework
   - Try: Submit homework

4. **Parent Module**
   - Login as `parent`/`parent123`
   - Go to: Parent Dashboard
   - View available monitoring tools

---

## System Initialization

When you start the application for the first time:

1. **Data Directory Created**
   ```
   data/
   ├── users.dat
   ├── students.dat
   ├── teachers.dat
   ├── parents.dat
   ├── homework.dat
   ├── submissions.dat
   ├── attendance.dat
   ├── marks.dat
   ├── notifications.dat
   └── auditlog.dat
   ```
   All files are **encrypted with AES-256**

2. **Default Users Loaded**
   - 4 default users created automatically
   - Users stored in encrypted `users.dat`

3. **Auto-Sync Engine Started**
   - Runs every 5 seconds
   - Syncs in-memory cache to disk automatically
   - Ensures data persistence

4. **Cache Loaded**
   - All data loaded from disk into RAM
   - Provides ultra-fast access

---

## Directory Structure After Installation

```
Teja Matric Higher Secondary School Java Project Management system/
├── src/
│   ├── main/
│   │   ├── java/com/school/
│   │   │   ├── model/              (Entity classes)
│   │   │   ├── controller/         (Servlets)
│   │   │   ├── service/            (Business logic)
│   │   │   ├── storage/            (Cache & file storage)
│   │   │   ├── security/           (Encryption & auth)
│   │   │   ├── sync/               (Auto-sync engine)
│   │   │   └── backup/             (Backup/restore)
│   │   └── webapp/
│   │       ├── jsp/
│   │       ├── css/
│   │       ├── js/
│   │       ├── uploads/
│   │       └── WEB-INF/web.xml
│   └── test/
├── data/                           (CREATED AT RUNTIME)
│   ├── users.dat (encrypted)
│   ├── students.dat (encrypted)
│   └── ... (all data files)
├── backups/                        (CREATED AT RUNTIME)
│   ├── backup_2024-12-09_10-30-45.zip
│   └── ... (backup files)
├── target/
│   └── school-management-system.war (COMPILED WAR FILE)
├── pom.xml                         (Maven configuration)
└── README.md                       (Documentation)
```

---

## Common Operations

### Create New Admin User

1. Login as existing admin
2. Go to: Admin Dashboard → User Management
3. Click: Create New User
4. Fill form:
   - Username: (your choice)
   - Email: (your email)
   - Password: (secure password)
   - Role: ADMIN
5. Click: Create User
6. New user can now login

### Create Student with Parent

1. Login as admin
2. Go to: User Management
3. Create new user with role: STUDENT
   - Enter Roll Number
   - Enter Class Section (e.g., "10-A")
4. Create separate user with role: PARENT
   - Link to student

### Create Homework Assignment (Teacher)

1. Login as teacher
2. Go to: Teacher Dashboard → Homework Management
3. Click: Create New Homework
4. Fill:
   - Subject
   - Class Section
   - Title
   - Description
   - Due Date/Time
   - Max Marks
5. Click: Create
6. Students in that class can see and submit homework

### Create System Backup

1. Login as admin
2. Go to: Admin Dashboard → Backup & Restore
3. Click: Create New Backup
4. System creates ZIP file with all encrypted data
5. Can restore anytime if data is corrupted

---

## Troubleshooting

### Application Won't Start

**Check Tomcat logs:**
```bash
tail -f /path/to/tomcat/logs/catalina.out
```

**Common issues:**
- Java not found: Set `JAVA_HOME` environment variable
- Port 8080 in use: Change port in `server.xml`
- Insufficient memory: Increase Tomcat heap: `CATALINA_OPTS="-Xmx512m"`

### Can't Login

1. Verify default users exist:
   - Check server logs for "Default users created"
   
2. Reset admin password:
   - Delete `data/users.dat` to reset to defaults
   - Restart application

3. Check encryption:
   - Verify `data/` directory is writable
   - Check file permissions

### Data Not Saving

1. Check sync engine is running:
   - Look for "[Startup] Starting Auto Sync Engine" in logs
   
2. Verify data directory:
   ```bash
   ls -la data/
   # Should show encrypted .dat files
   ```

3. Check disk space:
   ```bash
   df -h
   # Ensure sufficient space available
   ```

### Backup/Restore Issues

1. Verify backup file:
   ```bash
   # List backups
   ls -la backups/
   ```

2. Check before restore:
   - Go to Admin → Backup & Restore → Verify
   - System checks file integrity

3. If restore fails:
   - Manually restore from previous backup
   - Contact system administrator

---

## Performance Optimization

### In-Memory Cache
- All data automatically cached on startup
- Read operations: ~1 microsecond
- No database queries needed

### Auto-Sync Tuning
- Default interval: 5 seconds
- Modify in `AutoSyncEngine.java` line: `SYNC_INTERVAL_SECONDS = 5`
- More frequent: Better durability, more I/O
- Less frequent: Better performance, higher crash risk

### Memory Configuration
```bash
# Set Tomcat heap size (in catalina.sh)
export CATALINA_OPTS="-Xmx1024m -Xms512m"
```

### Database Size Monitoring
```bash
# Check data directory size
du -sh data/

# Typical sizes:
# 1000 students: ~5-10 MB
# 10000 students: ~50-100 MB
```

---

## Security Recommendations

### Change Default Passwords

Immediately after first login:

1. Each user logs in
2. Goes to: Settings → Change Password
3. Change to strong password
4. Logout and login with new password

### Enable HTTPS (Optional)

For production:
1. Generate SSL certificate
2. Configure in Tomcat `server.xml`
3. Change login URL to `https://`

### Regular Backups

Create automated backups:
```bash
# Linux/Mac: Add to crontab (daily backup)
0 23 * * * curl -u admin:admin123 "http://localhost:8080/sms/admin/backup?action=create"
```

### Monitor Logs

Check logs regularly:
```bash
# View all errors
grep ERROR /path/to/tomcat/logs/catalina.out

# View authentication events
grep "\[Login\]" /path/to/tomcat/logs/catalina.out
```

---

## Maintenance Tasks

### Weekly
- Monitor data directory size
- Check application logs for errors
- Verify backup creation

### Monthly
- Create full system backup (keep for archive)
- Test restore from backup
- Review user access logs

### Quarterly
- Update Java if security patches available
- Review system statistics
- Plan capacity upgrades if needed

---

## File Encryption Details

### Encryption Specification
- **Algorithm**: AES (Advanced Encryption Standard)
- **Key Size**: 256-bit
- **Mode**: ECB (deterministic for same data)
- **Format**: Base64 encoded storage
- **Integrity**: SHA-256 checksums

### Key Storage
- Fixed key: `TejaMatricSchool12345678901234`
- DO NOT change key (will break existing data)
- For production: Use environment variable for key

### Viewing Encrypted Data
- Do NOT try to open `.dat` files with text editor
- Always use application to access data
- Encrypted files are unreadable without proper key

---

## API Endpoints (for future integration)

### Authentication
- POST `/login` - Login user
- GET `/logout` - Logout user

### Admin Operations
- GET `/admin/users` - List all users
- POST `/admin/users?action=create` - Create user
- POST `/admin/users?action=update` - Update user
- POST `/admin/users?action=delete` - Delete user
- POST `/admin/backup?action=create` - Create backup
- POST `/admin/backup?action=restore` - Restore backup

### Teacher Operations
- GET `/teacher/homework` - List homeworks
- POST `/teacher/homework?action=create` - Create homework
- POST `/teacher/homework?action=grade` - Grade submission

### Student Operations
- GET `/student/homework` - View homeworks
- POST `/student/homework?action=submit` - Submit homework

---

## Next Steps

1. **Explore Features**
   - Try all user roles
   - Create test data
   - Test backup/restore

2. **Customize**
   - Modify dashboards in `jsp/` files
   - Add new fields to models
   - Extend services for new features

3. **Deploy to Production**
   - Set strong passwords
   - Enable HTTPS
   - Configure automated backups
   - Monitor system performance

4. **Extend System**
   - Add new user roles
   - Create additional reports
   - Implement file uploads
   - Add email notifications

---

## Support Resources

- **Documentation**: See `README.md`
- **Source Code**: Check `src/main/java/com/school/` comments
- **Configuration**: Edit `pom.xml` for dependencies
- **Logs**: Check Tomcat logs directory

---

## Version Information

- **Version**: 1.0.0
- **Java Version**: 17+
- **Servlet API**: Jakarta 6.0
- **Build Tool**: Maven 3.8+
- **Application Server**: Tomcat 10+

---

**Happy Teaching & Learning!** 📚
