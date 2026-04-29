@echo off
echo ========================================
echo MinIO Bucket Configuration Script
echo ========================================
echo.

REM 使用绝对路径
set MC_PATH=D:\MiniO\bin\mc.exe

REM 检查 mc.exe 是否存在
if not exist "%MC_PATH%" (
    echo [ERROR] mc.exe not found at %MC_PATH%
    echo.
    echo Please download MinIO Client from:
    echo https://dl.min.io/client/mc/release/windows-amd64/mc.exe
    echo.
    echo Save it to: D:\MiniO\bin\mc.exe
    echo.
    pause
    exit /b 1
)

echo [1/4] Setting up MinIO alias...
%MC_PATH% alias set local http://127.0.0.1:9005 minioadmin minioadmin
if %errorlevel% neq 0 (
    echo [ERROR] Failed to set alias. Please check if MinIO is running.
    pause
    exit /b 1
)
echo [OK] Alias configured successfully
echo.

echo [2/4] Checking if 'blog' bucket exists...
%MC_PATH% ls local/blog >nul 2>&1
if %errorlevel% neq 0 (
    echo [INFO] Bucket 'blog' not found, creating...
    %MC_PATH% mb local/blog
    if %errorlevel% neq 0 (
        echo [ERROR] Failed to create bucket
        pause
        exit /b 1
    )
    echo [OK] Bucket 'blog' created successfully
) else (
    echo [OK] Bucket 'blog' already exists
)
echo.

echo [3/4] Setting bucket policy to public (download only)...
%MC_PATH% anonymous set download local/blog
if %errorlevel% neq 0 (
    echo [ERROR] Failed to set bucket policy
    pause
    exit /b 1
)
echo [OK] Bucket policy set to public download
echo.

echo [4/4] Verifying configuration...
%MC_PATH% anonymous get local/blog
%MC_PATH% ls local/
echo.

echo ========================================
echo Configuration completed successfully!
echo ========================================
echo.
echo Bucket: blog
echo Access: Public (read-only)
echo Endpoint: http://127.0.0.1:9005
echo.
echo You can now upload files to this bucket.
echo Uploaded files will be accessible via:
echo http://127.0.0.1:9005/blog/your-file-name
echo.
pause
