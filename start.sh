#!/bin/bash
# School Management System - Admin User Initialization Script
# This script creates the initial admin user for first-time setup

echo "========================================="
echo "School Management System - Admin Setup"
echo "========================================="
echo ""

# Check if data directory exists
if [ ! -d "data" ]; then
    echo "Creating /data directory..."
    mkdir -p data
fi

# Check if users.dat exists
if [ ! -f "data/users.dat" ]; then
    echo "First-time setup detected - initializing system..."
    
    # Run Maven to compile and create initial data
    echo "Building system..."
    mvn clean install -DskipTests > /dev/null 2>&1
    
    echo ""
    echo "✓ System ready!"
    echo ""
    echo "Default Admin Credentials:"
    echo "  Username: admin"
    echo "  Password: admin123"
    echo ""
    echo "⚠️  IMPORTANT: Change password after first login!"
    echo ""
else
    echo "✓ System already initialized"
fi

echo ""
echo "Starting application..."
echo "Application will be available at: http://localhost:8080/sms/"
echo ""
echo "Press Ctrl+C to stop the application"
echo ""

# Start the application
mvn tomcat7:run-war
