-- ============================================================
-- Pedidos (Req 19, 20 y 41 a 43), reseñas (Req 22 y 47) y documento y dirección del cliente (Req 1)
-- sobre una base "ristorino" que ya existe. Hace lo mismo que final-db-creation.sql sin borrar nada.
-- Después hay que correr ins_cliente y los SPs nuevos del final de procedimientos.sql.
-- ============================================================

USE ristorino;
GO

-- Registro (Req 1): el caso pide documento y dirección
IF COL_LENGTH('dbo.clientes', 'nro_documento') IS NULL
    ALTER TABLE dbo.clientes ADD nro_documento VARCHAR(20) NULL;
GO

IF COL_LENGTH('dbo.clientes', 'direccion') IS NULL
    ALTER TABLE dbo.clientes ADD direccion VARCHAR(200) NULL;
GO

-- Pedidos para retirar en el local (Req 19, 20 y 41 a 43). Usan los mismos estados que las reservas.
IF OBJECT_ID('dbo.pedidos_restaurantes') IS NULL
CREATE TABLE dbo.pedidos_restaurantes (
    nro_cliente          INT            NOT NULL REFERENCES dbo.clientes (nro_cliente),
    nro_pedido           INT IDENTITY(1,1) NOT NULL,
    fecha_hora_registro  DATETIME2      NOT NULL DEFAULT SYSDATETIME(),
    nro_restaurante      INT            NOT NULL,
    nro_sucursal         INT            NOT NULL,
    fecha_retiro         DATE           NOT NULL,
    hora_retiro          TIME           NOT NULL,
    importe_total        DECIMAL(12,2)  NOT NULL,   -- lo calcula el restaurante con sus precios
    cod_estado           INT            NOT NULL REFERENCES dbo.estados_reservas (cod_estado),
    fecha_cancelacion    DATETIME2      NULL,
    cod_pedido_sucursal  VARCHAR(20)    NOT NULL,   -- código que devolvió el restaurante
    CONSTRAINT PK_pedidos_restaurantes PRIMARY KEY (nro_cliente, nro_pedido),
    CONSTRAINT AK_pedidos_restaurantes UNIQUE (cod_pedido_sucursal),
    CONSTRAINT FK_pedidos_sucursales FOREIGN KEY (nro_restaurante, nro_sucursal)
        REFERENCES dbo.sucursales_restaurantes (nro_restaurante, nro_sucursal)
);
GO

IF OBJECT_ID('dbo.items_pedidos_restaurantes') IS NULL
CREATE TABLE dbo.items_pedidos_restaurantes (
    nro_cliente      INT            NOT NULL,
    nro_pedido       INT            NOT NULL,
    nro_item         INT            NOT NULL,
    nro_restaurante  INT            NOT NULL,
    nro_plato        INT            NOT NULL,
    cantidad         INT            NOT NULL CHECK (cantidad >= 1),
    precio           DECIMAL(12,2)  NOT NULL,
    observaciones    VARCHAR(200)   NULL,
    CONSTRAINT PK_items_pedidos_restaurantes PRIMARY KEY (nro_cliente, nro_pedido, nro_item),
    CONSTRAINT FK_items_pedidos_pedido FOREIGN KEY (nro_cliente, nro_pedido)
        REFERENCES dbo.pedidos_restaurantes (nro_cliente, nro_pedido),
    CONSTRAINT FK_items_pedidos_plato FOREIGN KEY (nro_restaurante, nro_plato)
        REFERENCES dbo.platos_restaurantes (nro_restaurante, nro_plato)
);
GO

-- Reseñas de reservas y pedidos concretados (Req 22 y 47). notificada = 1: ya se informó al restaurante
IF OBJECT_ID('dbo.resenas_restaurantes') IS NULL
CREATE TABLE dbo.resenas_restaurantes (
    nro_resena           INT IDENTITY(1,1) NOT NULL PRIMARY KEY,
    nro_cliente          INT            NOT NULL REFERENCES dbo.clientes (nro_cliente),
    nro_restaurante      INT            NOT NULL REFERENCES dbo.restaurantes (nro_restaurante),
    nro_reserva          INT            NULL,
    nro_pedido           INT            NULL,
    puntaje              INT            NOT NULL CHECK (puntaje BETWEEN 1 AND 5),
    comentario           VARCHAR(1000)  NULL,
    fecha_hora_registro  DATETIME2      NOT NULL DEFAULT SYSDATETIME(),
    notificada           BIT            NOT NULL DEFAULT 0,
    CONSTRAINT FK_resenas_reservas FOREIGN KEY (nro_cliente, nro_reserva)
        REFERENCES dbo.reservas_restaurantes (nro_cliente, nro_reserva),
    CONSTRAINT FK_resenas_pedidos FOREIGN KEY (nro_cliente, nro_pedido)
        REFERENCES dbo.pedidos_restaurantes (nro_cliente, nro_pedido)
);
GO
