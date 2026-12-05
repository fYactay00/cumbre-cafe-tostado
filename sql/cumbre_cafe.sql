CREATE
DATABASE IF NOT EXISTS cumbre_cafe
    CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci;

USE
cumbre_cafe;

CREATE TABLE categorias
(
    id         BIGINT AUTO_INCREMENT PRIMARY KEY,
    nombre     VARCHAR(80) NOT NULL UNIQUE,
    disponible BOOLEAN     NOT NULL DEFAULT TRUE
) ENGINE = InnoDB;

CREATE TABLE productos
(
    id           BIGINT AUTO_INCREMENT PRIMARY KEY,
    categoria_id BIGINT         NOT NULL,
    nombre       VARCHAR(120)   NOT NULL,
    precio_base  DECIMAL(10, 2) NOT NULL,
    es_bebida    BOOLEAN        NOT NULL DEFAULT FALSE,
    disponible   BOOLEAN        NOT NULL DEFAULT TRUE,
    FOREIGN KEY (categoria_id) REFERENCES categorias (id),
    CHECK (precio_base >= 0)
) ENGINE = InnoDB;

CREATE TABLE pedidos
(
    id        BIGINT AUTO_INCREMENT PRIMARY KEY,
    creado_en DATETIME    NOT NULL DEFAULT CURRENT_TIMESTAMP,
    estado    VARCHAR(20) NOT NULL DEFAULT 'PENDIENTE',
    CHECK (estado IN (
                      'PENDIENTE', 'EN_PREPARACION', 'LISTO', 'ENTREGADO', 'CANCELADO'
        ))
) ENGINE = InnoDB;

CREATE TABLE opciones_bebida
(
    id      BIGINT AUTO_INCREMENT PRIMARY KEY,
    tipo    VARCHAR(10)    NOT NULL,
    nombre  VARCHAR(60)    NOT NULL,
    recargo DECIMAL(10, 2) NOT NULL,
    UNIQUE (tipo, nombre),
    CHECK (tipo IN ('TAMANO', 'LECHE', 'EXTRA')),
    CHECK (recargo >= 0)
) ENGINE = InnoDB;

CREATE TABLE detalles_pedido
(
    id              BIGINT AUTO_INCREMENT PRIMARY KEY,
    pedido_id       BIGINT         NOT NULL,
    producto_id     BIGINT         NOT NULL,
    cantidad        INT            NOT NULL,
    precio_unitario DECIMAL(10, 2) NOT NULL,
    tamano_id       BIGINT,
    leche_id        BIGINT,
    extra_id        BIGINT,
    FOREIGN KEY (pedido_id) REFERENCES pedidos (id),
    FOREIGN KEY (producto_id) REFERENCES productos (id),
    FOREIGN KEY (tamano_id) REFERENCES opciones_bebida (id),
    FOREIGN KEY (leche_id) REFERENCES opciones_bebida (id),
    FOREIGN KEY (extra_id) REFERENCES opciones_bebida (id),
    CHECK (cantidad > 0),
    CHECK (precio_unitario >= 0)
) ENGINE = InnoDB;

CREATE TABLE pagos
(
    id            BIGINT AUTO_INCREMENT PRIMARY KEY,
    pedido_id     BIGINT      NOT NULL UNIQUE,
    metodo        VARCHAR(10) NOT NULL,
    registrado_en DATETIME    NOT NULL DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (pedido_id) REFERENCES pedidos (id),
    CHECK (metodo IN ('EFECTIVO', 'TARJETA'))
) ENGINE = InnoDB;

CREATE TABLE notificaciones
(
    id              BIGINT AUTO_INCREMENT PRIMARY KEY,
    pedido_id       BIGINT      NOT NULL,
    estado_anterior VARCHAR(20) NOT NULL,
    estado_nuevo    VARCHAR(20) NOT NULL,
    creada_en       DATETIME    NOT NULL DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (pedido_id) REFERENCES pedidos (id),
    CHECK (estado_anterior IN (
                               'PENDIENTE', 'EN_PREPARACION', 'LISTO', 'ENTREGADO', 'CANCELADO'
        )),
    CHECK (estado_nuevo IN (
                            'PENDIENTE', 'EN_PREPARACION', 'LISTO', 'ENTREGADO', 'CANCELADO'
        )),
    CHECK (estado_anterior <> estado_nuevo)
) ENGINE = InnoDB;

INSERT INTO opciones_bebida (tipo, nombre, recargo)
VALUES ('TAMANO', 'Pequeño', 0.00),
       ('TAMANO', 'Mediano', 2.00),
       ('TAMANO', 'Grande', 3.50),
       ('LECHE', 'Entera', 0.00),
       ('LECHE', 'Deslactosada', 1.00),
       ('LECHE', 'De avena', 2.00),
       ('EXTRA', 'Shot de espresso', 2.50),
       ('EXTRA', 'Jarabe de vainilla', 1.50);