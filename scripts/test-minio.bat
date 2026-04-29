@echo off
echo ========================================
echo MinIO Configuration Test
echo ========================================
echo.

set MC_PATH=D:\MiniO\bin\mc.exe

echo [Test 1] Checking MinIO service...
curl -s http://127.0.0.1:9005/minio/health/live >nul 2>&1
if %errorlevel% equ 0 (
    echo [OK] MinIO service is running
) else (
    echo [FAIL] MinIO service is not running
    echo Please start MinIO first: scripts\start-minio.bat
    pause
    exit /b 1
)
echo.

echo [Test 2] Checking mc.exe...
if exist "%MC_PATH%" (
    echo [OK] mc.exe found
) else (
    echo [FAIL] mc.exe not found at %MC_PATH%
    pause
    exit /b 1
)
echo.

echo [Test 3] Checking MinIO alias...
%MC_PATH% alias list | findstr "local" >nul 2>&1
if %errorlevel% equ 0 (
    echo [OK] MinIO alias configured
) else (
    echo [FAIL] MinIO alias not configured
    echo Run: scripts\setup-minio-bucket.bat
    pause
    exit /b 1
)
echo.

echo [Test 4] Checking 'blog' bucket...
%MC_PATH% ls local/blog >nul 2>&1
if %errorlevel% equ 0 (
    echo [OK] Bucket 'blog' exists
) else (
    echo [FAIL] Bucket 'blog' not found
    echo Run: scripts\setup-minio-bucket.bat
    pause
    exit /b 1
)
echo.

echo [Test 5] Checking bucket policy...
%MC_PATH% anonymous get local/blog | findstr "download" >nul 2>&1
if %errorlevel% equ 0 (
    echo [OK] Bucket policy is set to public download
) else (
    echo [FAIL] Bucket policy not configured
    echo Run: scripts\setup-minio-bucket.bat
    pause
    exit /b 1
)
echo.

echo [Test 6] Listing all buckets...
%MC_PATH% ls local/
echo.

echo ========================================
echo All tests passed!
echo ========================================
echo.
echo MinIO is ready for file upload.
echo.
echo Configuration:
echo - Endpoint: http://127.0.0.1:9005
echo - Bucket: blog
echo - Access: Public (read-only)
echo.
pause
