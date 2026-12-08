-- Mở SQLCMD Mode trong SSMS (Query > SQLCMD Mode) trước khi chạy.
-- Khai báo Lab4UserPassword trong SSMS > Query > SQLCMD Mode > Query Variables.
-- Không commit mật khẩu thật vào project hoặc kho Git.
USE master;
GO

IF NOT EXISTS (SELECT 1 FROM sys.server_principals WHERE name = N'lab4_user')
BEGIN
    CREATE LOGIN lab4_user WITH PASSWORD = N'$(Lab4UserPassword)', CHECK_POLICY = ON;
END;
GO

USE LAB4_DHSocket;
GO

IF NOT EXISTS (SELECT 1 FROM sys.database_principals WHERE name = N'lab4_user')
BEGIN
    CREATE USER lab4_user FOR LOGIN lab4_user;
END;
GO

GRANT SELECT, INSERT ON dbo.EventHistory TO lab4_user;
GO
