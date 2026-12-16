-- ============================================================
-- Favoritos (Req 21) y administración (Req 23 a 33) sobre una base "ristorino" que ya existe.
-- Hace lo mismo que final-db-creation.sql (tablas, columnas y datos nuevos) sin borrar nada.
-- Después hay que correr los SPs nuevos y modificados de procedimientos.sql.
-- ============================================================

USE ristorino;
GO

IF COL_LENGTH('dbo.clientes', 'rol') IS NULL
    ALTER TABLE dbo.clientes ADD rol VARCHAR(10) NOT NULL DEFAULT 'CLIENTE';
GO

IF COL_LENGTH('dbo.restaurantes', 'habilitado') IS NULL
    ALTER TABLE dbo.restaurantes ADD habilitado BIT NOT NULL DEFAULT 1;
GO

IF OBJECT_ID('dbo.favoritos_clientes') IS NULL
    CREATE TABLE dbo.favoritos_clientes (
        nro_cliente      INT        NOT NULL REFERENCES dbo.clientes (nro_cliente),
        nro_restaurante  INT        NOT NULL REFERENCES dbo.restaurantes (nro_restaurante),
        fecha_alta       DATETIME2  NOT NULL DEFAULT SYSDATETIME(),
        CONSTRAINT PK_favoritos_clientes PRIMARY KEY (nro_cliente, nro_restaurante)
    );
GO

IF OBJECT_ID('dbo.reglas_portal') IS NULL
    CREATE TABLE dbo.reglas_portal (
        cod_regla  VARCHAR(30)  NOT NULL PRIMARY KEY,
        nom_regla  VARCHAR(150) NOT NULL,
        valor      INT          NOT NULL
    );
GO

IF NOT EXISTS (SELECT 1 FROM dbo.reglas_portal)
    INSERT INTO dbo.reglas_portal (cod_regla, nom_regla, valor)
    VALUES ('MAX_COMENSALES',       'Máximo de comensales por reserva', 20),
           ('DIAS_VIGENCIA_PROMOS', 'Días de vigencia de las promociones que se sincronizan', 30);
GO

-- Administrador del portal. La clave es el hash BCrypt de admin1234
IF NOT EXISTS (SELECT 1 FROM dbo.clientes WHERE correo = 'admin@ristorino.com')
    INSERT INTO dbo.clientes (apellido, nombre, clave, correo, nro_localidad, rol)
    VALUES ('Ristorino', 'Administrador', '$2a$10$cJw/dyo6hTGlxJodVigRG.tErTb504cwHGFdeZM6xtkdFR8zzyxqC', 'admin@ristorino.com', 1, 'ADMIN');
GO
