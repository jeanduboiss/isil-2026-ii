-- PA4: misma estructura que database/PA4_revision_pedido.sql, para H2 en pruebas
DROP TABLE IF EXISTS pedido_revision;

CREATE TABLE pedido_revision (
    id             BIGINT       NOT NULL AUTO_INCREMENT,
    pedido_id      BIGINT       NOT NULL,
    observacion    VARCHAR(250) NOT NULL,
    fecha_revision TIMESTAMP(6) NOT NULL,
    PRIMARY KEY (id),
    CONSTRAINT uk_pedido_revision_pedido UNIQUE (pedido_id),
    CONSTRAINT fk_pedido_revision_pedido FOREIGN KEY (pedido_id) REFERENCES pedido (id)
);
