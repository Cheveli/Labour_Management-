@echo off
cd /d "C:\Users\cheveli sai kumar\Desktop\labourproject"

cd discovery-server\discovery-server
start /b mvn spring-boot:run
cd..\..

cd api-gateway\api-gateway
start /b mvn spring-boot:run
cd..\..

cd auth-service\auth-service
start /b mvn spring-boot:run
cd..\..

cd payroll-invoice-service\payroll-invoice-service
start /b mvn spring-boot:run
cd..\..

cd service\service
start /b mvn spring-boot:run
