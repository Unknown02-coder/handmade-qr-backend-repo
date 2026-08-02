# MySQL connection guide

## 1. Create database

Run this SQL in MySQL Workbench, IntelliJ Database, or MySQL CLI:

```sql
CREATE DATABASE IF NOT EXISTS handmade_qr
CHARACTER SET utf8mb4
COLLATE utf8mb4_unicode_ci;
```

## 2. Set environment variables in PowerShell

Replace the password with your real local MySQL password.

```powershell
$env:DB_HOST="localhost"
$env:DB_PORT="3306"
$env:DB_NAME="handmade_qr"
$env:DB_USERNAME="root"
$env:DB_PASSWORD="your-mysql-password"
$env:JWT_SECRET="dev-jwt-secret-change-before-production"
```

## 3. Start backend with MySQL

```powershell
cd "C:\Users\PC\OneDrive\Documents\handmade-qr-backend-repo"
$env:JAVA_HOME="C:\Program Files\Microsoft\jdk-21.0.12.8-hotspot"
$env:Path="$env:JAVA_HOME\bin;$env:Path"
.\gradlew.bat bootRun --args='--spring.profiles.active=dev'
```

## 4. Check that data persists

1. Sign up from the frontend or Postman.
2. Stop the backend.
3. Start the backend again with the `dev` profile.
4. Log in with the same account.

If login still works after restart, MySQL persistence is working.

## Local vs dev profile

- `local`: H2 memory DB. Data disappears when the backend stops.
- `dev`: MySQL DB. Data stays after the backend stops.
