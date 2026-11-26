-- =====================================================================
-- Sistema de Pedidos - base de datos y usuarios de laboratorio (MySQL 8+)
-- Ejecutar con una cuenta administradora:
--   mysql -u root -p < database/Script_BD_usuario_MySql.sql
-- Las contraseñas son las de laboratorio usadas por defecto en los
-- application.properties; en otros entornos se reemplazan con las
-- variables DB_URL, DB_USERNAME y DB_PASSWORD.
-- =====================================================================
CREATE DATABASE IF NOT EXISTS pedidosdb
    CHARACTER SET utf8mb4
    COLLATE utf8mb4_unicode_ci;

-- Usuario de sistema-pedidos-springboot (lectura y escritura)
CREATE USER IF NOT EXISTS 'spedidos_app'@'localhost' IDENTIFIED BY 'userapp_2026!';

GRANT SELECT, INSERT, UPDATE, DELETE, CREATE, ALTER, INDEX, REFERENCES
    ON pedidosdb.* TO 'spedidos_app'@'localhost';

-- Usuario de pedidos-reportes-service (solo lectura)
CREATE USER IF NOT EXISTS 'spedidos_reportes'@'localhost' IDENTIFIED BY 'ReportesDemo2026!';

GRANT SELECT ON pedidosdb.* TO 'spedidos_reportes'@'localhost';

FLUSH PRIVILEGES;
