-- =====================================================================
-- PA4 - Revisión y trazabilidad de pedidos (MySQL 8+)
-- Ejecutar después de Script_BD_usuario_MySql.sql:
--   mysql -u root -p pedidosdb < database/PA4_revision_pedido.sql
-- El script se puede ejecutar más de una vez.
-- =====================================================================
USE pedidosdb;

-- Tabla base de pedidos (normalmente la crea Hibernate al iniciar la app)
CREATE TABLE IF NOT EXISTS pedido (
    id              BIGINT        NOT NULL AUTO_INCREMENT,
    cliente         VARCHAR(120)  NOT NULL,
    producto_codigo VARCHAR(30)   NOT NULL,
    producto_nombre VARCHAR(120)  NOT NULL,
    precio_unitario DECIMAL(12,2) NOT NULL,
    cantidad        INT           NOT NULL,
    total           DECIMAL(12,2) NOT NULL,
    fecha           DATETIME(6)   NOT NULL,
    PRIMARY KEY (id)
);

-- 1. Nuevo atributo pedido.revisado (valor inicial false)
SET @existe := (SELECT COUNT(*) FROM information_schema.COLUMNS
                WHERE TABLE_SCHEMA = 'pedidosdb'
                  AND TABLE_NAME = 'pedido'
                  AND COLUMN_NAME = 'revisado');
SET @ddl := IF(@existe = 0,
    'ALTER TABLE pedido ADD COLUMN revisado BOOLEAN NOT NULL DEFAULT FALSE',
    'SELECT ''pedido.revisado ya existe'' AS mensaje');
PREPARE stmt FROM @ddl;
EXECUTE stmt;
DEALLOCATE PREPARE stmt;

-- 2. Tabla de trazabilidad de revisiones
--    fk_pedido_revision_pedido: integridad referencial con pedido
--    uk_pedido_revision_pedido: impide una segunda revisión del mismo pedido
CREATE TABLE IF NOT EXISTS pedido_revision (
    id             BIGINT       NOT NULL AUTO_INCREMENT,
    pedido_id      BIGINT       NOT NULL,
    observacion    VARCHAR(250) NOT NULL,
    fecha_revision DATETIME(6)  NOT NULL,
    PRIMARY KEY (id),
    CONSTRAINT uk_pedido_revision_pedido UNIQUE (pedido_id),
    CONSTRAINT fk_pedido_revision_pedido FOREIGN KEY (pedido_id)
        REFERENCES pedido (id)
);

-- Verificación
DESCRIBE pedido;
DESCRIBE pedido_revision;
