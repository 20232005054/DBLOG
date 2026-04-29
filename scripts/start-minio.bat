@echo off
echo ========================================
echo Starting MinIO for Blog System
echo ========================================
echo Web Console: http://127.0.0.1:9000
echo API Endpoint: http://127.0.0.1:9005
echo Username: minioadmin
echo Password: minioadmin
echo ========================================
echo.

REM 设置MinIO的用户名和密码（临时环境变量，仅本次启动有效）
set MINIO_ROOT_USER=minioadmin
set MINIO_ROOT_PASSWORD=minioadmin

REM 切换到MinIO安装目录
cd /d D:\MiniO\bin

REM 启动MinIO服务
echo Starting MinIO server...
minio.exe server D:\develpo\minio\data --console-address "127.0.0.1:9000" --address "127.0.0.1:9005"

pause
