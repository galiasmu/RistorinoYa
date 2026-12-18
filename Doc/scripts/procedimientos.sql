-- ============================================================
-- STORED PROCEDURES — BD ristorino
-- Ejecutar DESPUÉS de final-db-creation.sql.
-- Columnas en snake_case → BeanPropertyRowMapper las mapea a camelCase.
-- Fechas y horas se devuelven como VARCHAR (yyyy-MM-dd / HH:mm).
-- ============================================================

USE ristorino;
GO

SET ANSI_NULLS ON;
SET QUOTED_IDENTIFIER ON;
GO

-- ============================================================
-- RESTAURANTES E INTEGRACIÓN
-- ============================================================

CREATE OR ALTER PROCEDURE dbo.get_restaurantes
AS
BEGIN
    SET NOCOUNT ON;
    SELECT r.nro_restaurante, r.razon_social, r.cuit, r.descripcion
    FROM dbo.restaurantes r
    WHERE r.habilitado = 1
    ORDER BY r.razon_social;
END;
GO

CREATE OR ALTER PROCEDURE dbo.get_restaurante
    @nro_restaurante INT
AS
BEGIN
    SET NOCOUNT ON;
    SELECT r.nro_restaurante, r.razon_social, r.cuit, r.descripcion
    FROM dbo.restaurantes r
    WHERE r.nro_restaurante = @nro_restaurante;
END;
GO

-- Configuración de la integración (tabla atributo/valor pivoteada en una fila).
-- La mapea CustomRowMapper a RestConfig o SoapConfig según tipo_servicio.
CREATE OR ALTER PROCEDURE dbo.get_configuracion_restaurante
    @nro_restaurante INT
AS
BEGIN
    SET NOCOUNT ON;
    SELECT @nro_restaurante AS nro_restaurante,
           MAX(CASE WHEN cod_atributo = 'TIPO_SERVICIO' THEN valor END) AS tipo_servicio,
           MAX(CASE WHEN cod_atributo = 'URL_SERVICIO'  THEN valor END) AS url_servicio,
           MAX(CASE WHEN cod_atributo = 'USUARIO'       THEN valor END) AS username,
           MAX(CASE WHEN cod_atributo = 'PASSWORD'      THEN valor END) AS password,
           MAX(CASE WHEN cod_atributo = 'TOKEN'         THEN valor END) AS token,
           MAX(CASE WHEN cod_atributo = 'NAMESPACE'     THEN valor END) AS namespace,
           MAX(CASE WHEN cod_atributo = 'SERVICE_NAME'  THEN valor END) AS service_name,
           MAX(CASE WHEN cod_atributo = 'PORT_NAME'     THEN valor END) AS port_name
    FROM dbo.configuracion_restaurantes
    WHERE nro_restaurante = @nro_restaurante
    HAVING COUNT(*) > 0;
END;
GO

-- Sincronización de una sucursal (Req 45): la llama RestauranteRepository.insUpdSucursal con lo que
-- devuelve obtenerSucursales del restaurante. Los datos anidados llegan como JSON (FOR JSON PATH
-- del lado del restaurante) y se leen con OPENJSON.
CREATE OR ALTER PROCEDURE dbo.ins_upd_sucursal_restaurante
    @nro_restaurante         INT,
    @nro_sucursal            INT,
    @nom_sucursal            VARCHAR(100),
    @calle                   VARCHAR(100),
    @nro_calle               INT,
    @barrio                  VARCHAR(100),
    @nom_localidad           VARCHAR(100),
    @cod_postal              VARCHAR(10)   = NULL,
    @telefonos               VARCHAR(100)  = NULL,
    @total_comensales        INT,
    @min_tolerencia_reserva  INT,
    @nom_categoria           VARCHAR(100)  = NULL,   -- nivel de precio
    @turnos                  NVARCHAR(MAX) = NULL,
    @zonas                   NVARCHAR(MAX) = NULL,
    @tipos_comidas           NVARCHAR(MAX) = NULL,
    @especialidades          NVARCHAR(MAX) = NULL,
    @estilos                 NVARCHAR(MAX) = NULL
AS
BEGIN
    SET NOCOUNT ON;
    SET XACT_ABORT ON;

    DECLARE @nro_localidad INT;

    BEGIN TRAN;

    -- Localidad (todas las sucursales del caso están en la provincia de Córdoba)
    SELECT @nro_localidad = nro_localidad FROM dbo.localidades WHERE nom_localidad = @nom_localidad;
    IF @nro_localidad IS NULL
    BEGIN
        INSERT INTO dbo.localidades (nom_localidad, cod_provincia) VALUES (@nom_localidad, 1);
        SET @nro_localidad = SCOPE_IDENTITY();
    END;

    -- Sucursal (nro_sucursal del portal = número del restaurante; cod_sucursal_restaurante lo guarda como texto)
    MERGE dbo.sucursales_restaurantes AS t
    USING (SELECT @nro_restaurante AS nro_restaurante, @nro_sucursal AS nro_sucursal) AS s
       ON t.nro_restaurante = s.nro_restaurante AND t.nro_sucursal = s.nro_sucursal
    WHEN MATCHED THEN
        UPDATE SET nom_sucursal = @nom_sucursal, calle = @calle, nro_calle = @nro_calle, barrio = @barrio,
                   nro_localidad = @nro_localidad, cod_postal = @cod_postal, telefonos = @telefonos,
                   total_comensales = @total_comensales, min_tolerencia_reserva = @min_tolerencia_reserva
    WHEN NOT MATCHED THEN
        INSERT (nro_restaurante, nro_sucursal, nom_sucursal, calle, nro_calle, barrio, nro_localidad, cod_postal,
                telefonos, total_comensales, min_tolerencia_reserva, cod_sucursal_restaurante)
        VALUES (@nro_restaurante, @nro_sucursal, @nom_sucursal, @calle, @nro_calle, @barrio, @nro_localidad, @cod_postal,
                @telefonos, @total_comensales, @min_tolerencia_reserva, CAST(@nro_sucursal AS VARCHAR(20)));

    -- Turnos
    MERGE dbo.turnos_sucursales_restaurantes AS t
    USING (SELECT CAST(hora_desde AS TIME) AS hora_desde, CAST(hora_hasta AS TIME) AS hora_hasta, habilitado
           FROM OPENJSON(@turnos) WITH (hora_desde VARCHAR(5), hora_hasta VARCHAR(5), habilitado BIT)) AS s
       ON t.nro_restaurante = @nro_restaurante AND t.nro_sucursal = @nro_sucursal AND t.hora_desde = s.hora_desde
    WHEN MATCHED THEN
        UPDATE SET hora_hasta = s.hora_hasta, habilitado = s.habilitado
    WHEN NOT MATCHED THEN
        INSERT (nro_restaurante, nro_sucursal, hora_desde, hora_hasta, habilitado)
        VALUES (@nro_restaurante, @nro_sucursal, s.hora_desde, s.hora_hasta, s.habilitado);

    -- Zonas
    MERGE dbo.zonas_sucursales_restaurantes AS t
    USING (SELECT cod_zona, nom_zona, cant_comensales, permite_menores, habilitada
           FROM OPENJSON(@zonas) WITH (cod_zona INT, nom_zona VARCHAR(100), cant_comensales INT,
                                       permite_menores BIT, habilitada BIT)) AS s
       ON t.nro_restaurante = @nro_restaurante AND t.nro_sucursal = @nro_sucursal AND t.cod_zona = s.cod_zona
    WHEN MATCHED THEN
        UPDATE SET desc_zona = s.nom_zona, cant_comensales = s.cant_comensales,
                   permite_menores = s.permite_menores, habilitada = s.habilitada
    WHEN NOT MATCHED THEN
        INSERT (nro_restaurante, nro_sucursal, cod_zona, desc_zona, cant_comensales, permite_menores, habilitada)
        VALUES (@nro_restaurante, @nro_sucursal, s.cod_zona, s.nom_zona, s.cant_comensales, s.permite_menores, s.habilitada);

    -- Nombre de la zona en español (el inglés lo completaría la IA o un administrador)
    MERGE dbo.idiomas_zonas_suc_restaurantes AS t
    USING (SELECT cod_zona, nom_zona FROM OPENJSON(@zonas) WITH (cod_zona INT, nom_zona VARCHAR(100))) AS s
       ON t.nro_restaurante = @nro_restaurante AND t.nro_sucursal = @nro_sucursal
      AND t.cod_zona = s.cod_zona AND t.nro_idioma = 1
    WHEN MATCHED THEN UPDATE SET zona = s.nom_zona
    WHEN NOT MATCHED THEN
        INSERT (nro_restaurante, nro_sucursal, cod_zona, nro_idioma, zona)
        VALUES (@nro_restaurante, @nro_sucursal, s.cod_zona, 1, s.nom_zona);

    -- Turnos de cada zona (JSON anidado dentro de cada zona)
    MERGE dbo.zonas_turnos_sucurales_restaurantes AS t
    USING (SELECT z.cod_zona, CAST(zt.hora_desde AS TIME) AS hora_desde, zt.permite_menores
           FROM OPENJSON(@zonas) WITH (cod_zona INT, turnos NVARCHAR(MAX) AS JSON) z
           CROSS APPLY OPENJSON(z.turnos) WITH (hora_desde VARCHAR(5), permite_menores BIT) zt) AS s
       ON t.nro_restaurante = @nro_restaurante AND t.nro_sucursal = @nro_sucursal
      AND t.cod_zona = s.cod_zona AND t.hora_desde = s.hora_desde
    WHEN MATCHED THEN UPDATE SET permite_menores = s.permite_menores
    WHEN NOT MATCHED THEN
        INSERT (nro_restaurante, nro_sucursal, cod_zona, hora_desde, permite_menores)
        VALUES (@nro_restaurante, @nro_sucursal, s.cod_zona, s.hora_desde, s.permite_menores);

    -- Preferencias del restaurante para esta sucursal: se vinculan por nombre con los valores
    -- de dominio de cada categoría (1 tipo de cocina, 2 especialidades, 3 estilo, 4 nivel de precio)
    ;WITH valores AS (
        SELECT 1 AS cod_categoria, nombre FROM OPENJSON(@tipos_comidas)  WITH (nombre VARCHAR(100) '$.nom_tipo_comida')
        UNION
        SELECT 2, nombre FROM OPENJSON(@especialidades) WITH (nombre VARCHAR(100) '$.nom_especialidad')
        UNION
        SELECT 3, nombre FROM OPENJSON(@estilos)        WITH (nombre VARCHAR(100) '$.nom_estilo')
        UNION
        SELECT 4, @nom_categoria WHERE @nom_categoria IS NOT NULL
    ),
    nuevas AS (
        SELECT d.cod_categoria, d.nro_valor_dominio
        FROM valores v
        JOIN dbo.dominio_categorias_preferencias d
          ON d.cod_categoria = v.cod_categoria AND d.nom_valor_dominio = v.nombre
        WHERE NOT EXISTS (SELECT 1 FROM dbo.preferencias_restaurantes p
                          WHERE p.nro_restaurante = @nro_restaurante AND p.nro_sucursal = @nro_sucursal
                            AND p.cod_categoria = d.cod_categoria AND p.nro_valor_dominio = d.nro_valor_dominio)
    )
    INSERT INTO dbo.preferencias_restaurantes (nro_restaurante, cod_categoria, nro_valor_dominio, nro_preferencia, nro_sucursal)
    SELECT @nro_restaurante, n.cod_categoria, n.nro_valor_dominio,
           (SELECT COALESCE(MAX(nro_preferencia), 0) FROM dbo.preferencias_restaurantes WHERE nro_restaurante = @nro_restaurante)
           + ROW_NUMBER() OVER (ORDER BY n.cod_categoria, n.nro_valor_dominio),
           @nro_sucursal
    FROM nuevas n;

    COMMIT;
END;
GO

-- Sucursales de un restaurante para la ficha (Req 11) y el inicio de reserva (Req 14).
-- Zonas (con sus turnos) y preferencias vuelven como JSON, igual que en los servicios de los restaurantes.
CREATE OR ALTER PROCEDURE dbo.get_sucursales_restaurante
    @nro_restaurante INT,
    @cod_idioma      VARCHAR(5) = 'es'
AS
BEGIN
    SET NOCOUNT ON;
    DECLARE @nro_idioma INT = COALESCE((SELECT nro_idioma FROM dbo.idiomas WHERE cod_idioma = @cod_idioma), 1);

    SELECT s.nro_restaurante,
           r.razon_social,
           s.nro_sucursal,
           s.nom_sucursal,
           s.calle,
           s.nro_calle,
           s.barrio,
           l.nom_localidad,
           s.cod_postal,
           s.telefonos,
           s.total_comensales,
           s.min_tolerencia_reserva,

           (SELECT z.cod_zona,
                   COALESCE(iz.zona, iz_es.zona, z.desc_zona) AS zona,
                   z.cant_comensales,
                   z.permite_menores,
                   (SELECT CONVERT(VARCHAR(5), zt.hora_desde, 108) AS hora_desde,
                           CONVERT(VARCHAR(5), t.hora_hasta, 108)  AS hora_hasta,
                           zt.permite_menores
                    FROM dbo.zonas_turnos_sucurales_restaurantes zt
                    JOIN dbo.turnos_sucursales_restaurantes t
                      ON t.nro_restaurante = zt.nro_restaurante AND t.nro_sucursal = zt.nro_sucursal
                     AND t.hora_desde = zt.hora_desde
                    WHERE zt.nro_restaurante = z.nro_restaurante AND zt.nro_sucursal = z.nro_sucursal
                      AND zt.cod_zona = z.cod_zona AND t.habilitado = 1
                    ORDER BY zt.hora_desde
                    FOR JSON PATH) AS turnos
            FROM dbo.zonas_sucursales_restaurantes z
            LEFT JOIN dbo.idiomas_zonas_suc_restaurantes iz
              ON iz.nro_restaurante = z.nro_restaurante AND iz.nro_sucursal = z.nro_sucursal
             AND iz.cod_zona = z.cod_zona AND iz.nro_idioma = @nro_idioma
            LEFT JOIN dbo.idiomas_zonas_suc_restaurantes iz_es
              ON iz_es.nro_restaurante = z.nro_restaurante AND iz_es.nro_sucursal = z.nro_sucursal
             AND iz_es.cod_zona = z.cod_zona AND iz_es.nro_idioma = 1
            WHERE z.nro_restaurante = s.nro_restaurante AND z.nro_sucursal = s.nro_sucursal AND z.habilitada = 1
            ORDER BY z.cod_zona
            FOR JSON PATH) AS zonas,

           (SELECT ic.categoria, idc.valor_dominio
            FROM dbo.preferencias_restaurantes p
            JOIN dbo.idiomas_categorias_preferencias ic
              ON ic.cod_categoria = p.cod_categoria AND ic.nro_idioma = @nro_idioma
            JOIN dbo.idiomas_dominio_cat_preferencias idc
              ON idc.cod_categoria = p.cod_categoria AND idc.nro_valor_dominio = p.nro_valor_dominio
             AND idc.nro_idioma = @nro_idioma
            WHERE p.nro_restaurante = s.nro_restaurante AND p.nro_sucursal = s.nro_sucursal
            ORDER BY p.cod_categoria
            FOR JSON PATH) AS preferencias
    FROM dbo.sucursales_restaurantes s
    JOIN dbo.restaurantes r ON r.nro_restaurante = s.nro_restaurante
    JOIN dbo.localidades  l ON l.nro_localidad   = s.nro_localidad
    WHERE s.nro_restaurante = @nro_restaurante
    ORDER BY s.nro_sucursal;
END;
GO

-- Req 44: guarda un plato que mandó el restaurante (si ya está, lo actualiza)
CREATE OR ALTER PROCEDURE dbo.ins_upd_plato_restaurante
    @nro_restaurante  INT,
    @nro_plato        INT,
    @nom_plato        VARCHAR(100),
    @descripcion      VARCHAR(500)   = NULL,
    @precio           DECIMAL(12,2)
AS
BEGIN
    SET NOCOUNT ON;

    IF EXISTS (SELECT 1 FROM dbo.platos_restaurantes
               WHERE nro_restaurante = @nro_restaurante AND nro_plato = @nro_plato)
    BEGIN
        UPDATE dbo.platos_restaurantes
        SET nom_plato = @nom_plato, descripcion = @descripcion, precio = @precio
        WHERE nro_restaurante = @nro_restaurante AND nro_plato = @nro_plato;
        RETURN;
    END;

    INSERT INTO dbo.platos_restaurantes (nro_restaurante, nro_plato, nom_plato, descripcion, precio)
    VALUES (@nro_restaurante, @nro_plato, @nom_plato, @descripcion, @precio);
END;
GO

-- Req 44: el menú de un restaurante, para la ficha
CREATE OR ALTER PROCEDURE dbo.get_platos_restaurante
    @nro_restaurante INT
AS
BEGIN
    SET NOCOUNT ON;
    SELECT nro_plato, nom_plato, descripcion, precio
    FROM dbo.platos_restaurantes
    WHERE nro_restaurante = @nro_restaurante
    ORDER BY nro_plato;
END;
GO

-- Búsqueda estructurada (Req 9 y destino de la búsqueda en lenguaje natural, Req 10/35).
-- @valores_dominio: JSON [{"codCategoria":1,"nroValorDominio":5}, ...]. Devuelve las sucursales
-- ordenadas por cantidad de coincidencias. Sin filtros devuelve todas.
CREATE OR ALTER PROCEDURE dbo.buscar_restaurantes
    @valores_dominio NVARCHAR(MAX) = NULL,
    @barrio          VARCHAR(100)  = NULL
AS
BEGIN
    SET NOCOUNT ON;

    DECLARE @filtros TABLE (cod_categoria INT, nro_valor_dominio INT);
    INSERT INTO @filtros
    SELECT codCategoria, nroValorDominio
    FROM OPENJSON(COALESCE(@valores_dominio, N'[]')) WITH (codCategoria INT, nroValorDominio INT);

    SELECT s.nro_restaurante,
           r.razon_social,
           s.nro_sucursal,
           s.nom_sucursal,
           s.calle,
           s.nro_calle,
           s.barrio,
           l.nom_localidad,
           (SELECT COUNT(*) FROM dbo.preferencias_restaurantes p
            JOIN @filtros f ON f.cod_categoria = p.cod_categoria AND f.nro_valor_dominio = p.nro_valor_dominio
            WHERE p.nro_restaurante = s.nro_restaurante AND p.nro_sucursal = s.nro_sucursal) AS coincidencias
    FROM dbo.sucursales_restaurantes s
    JOIN dbo.restaurantes r ON r.nro_restaurante = s.nro_restaurante
    JOIN dbo.localidades  l ON l.nro_localidad   = s.nro_localidad
    WHERE (@barrio IS NULL OR s.barrio = @barrio COLLATE Modern_Spanish_CI_AI)
      AND (@barrio IS NOT NULL OR NOT EXISTS (SELECT 1 FROM @filtros)
           OR EXISTS (SELECT 1 FROM dbo.preferencias_restaurantes p
                      JOIN @filtros f ON f.cod_categoria = p.cod_categoria AND f.nro_valor_dominio = p.nro_valor_dominio
                      WHERE p.nro_restaurante = s.nro_restaurante AND p.nro_sucursal = s.nro_sucursal))
    ORDER BY coincidencias DESC, r.razon_social, s.nro_sucursal;
END;
GO

-- ============================================================
-- CONTENIDOS PROMOCIONALES Y CLICS
-- ============================================================

-- Sincronización de un contenido (Req 46): lo llama ContenidoRepository.insUpdContenido con lo que devuelve obtenerContenidos.
-- Se guarda en español; contenido_promocional queda NULL hasta que lo genere la IA (Req 34/48).
CREATE OR ALTER PROCEDURE dbo.ins_upd_contenido_restaurante
    @nro_restaurante            INT,
    @cod_contenido_restaurante  VARCHAR(20),
    @nro_sucursal               INT           = NULL,
    @contenido_a_publicar       VARCHAR(1000),
    @imagen_a_publicar          VARCHAR(255)  = NULL,
    @costo_click                DECIMAL(12,2),
    @dias_vigencia              INT           = 30
AS
BEGIN
    SET NOCOUNT ON;

    IF EXISTS (SELECT 1 FROM dbo.contenidos_restaurantes
               WHERE nro_restaurante = @nro_restaurante AND nro_idioma = 1
                 AND cod_contenido_restaurante = @cod_contenido_restaurante)
    BEGIN
        UPDATE dbo.contenidos_restaurantes
        SET nro_sucursal = @nro_sucursal, contenido_a_publicar = @contenido_a_publicar,
            imagen_promocional = @imagen_a_publicar, costo_click = @costo_click,
            contenido_promocional = NULL,
            fecha_ini_vigencia = CAST(GETDATE() AS DATE),
            fecha_fin_vigencia = DATEADD(DAY, @dias_vigencia, CAST(GETDATE() AS DATE))
        WHERE nro_restaurante = @nro_restaurante
          AND cod_contenido_restaurante = @cod_contenido_restaurante;
        RETURN;
    END;

    INSERT INTO dbo.contenidos_restaurantes (nro_restaurante, nro_idioma, nro_contenido, nro_sucursal,
                                             contenido_promocional, imagen_promocional, contenido_a_publicar,
                                             fecha_ini_vigencia, fecha_fin_vigencia, costo_click, cod_contenido_restaurante)
    SELECT @nro_restaurante, 1,
           COALESCE((SELECT MAX(nro_contenido) FROM dbo.contenidos_restaurantes
                     WHERE nro_restaurante = @nro_restaurante AND nro_idioma = 1), 0) + 1,
           @nro_sucursal, NULL, @imagen_a_publicar, @contenido_a_publicar,
           CAST(GETDATE() AS DATE), DATEADD(DAY, @dias_vigencia, CAST(GETDATE() AS DATE)),
           @costo_click, @cod_contenido_restaurante;
END;
GO

-- Contenidos vigentes para la portada y la ficha del restaurante (Req 12).
-- Muestra el texto generado por IA si existe; si no, el que envió el restaurante.
-- Si no hay versión en el idioma pedido, usa la de español.
CREATE OR ALTER PROCEDURE dbo.get_contenidos_vigentes
    @cod_idioma      VARCHAR(5) = 'es',
    @nro_restaurante INT        = NULL
AS
BEGIN
    SET NOCOUNT ON;
    DECLARE @nro_idioma INT = COALESCE((SELECT nro_idioma FROM dbo.idiomas WHERE cod_idioma = @cod_idioma), 1);
    DECLARE @hoy DATE = CAST(GETDATE() AS DATE);

    SELECT c.nro_restaurante,
           c.nro_idioma,
           c.nro_contenido,
           c.nro_sucursal,
           r.razon_social,
           s.nom_sucursal,
           COALESCE(c.contenido_promocional, c.contenido_a_publicar) AS contenido_promocional,
           c.imagen_promocional,
           CONVERT(VARCHAR(10), c.fecha_ini_vigencia, 23) AS fecha_ini_vigencia,
           CONVERT(VARCHAR(10), c.fecha_fin_vigencia, 23) AS fecha_fin_vigencia,
           c.costo_click,
           c.cod_contenido_restaurante
    FROM dbo.contenidos_restaurantes c
    JOIN dbo.restaurantes r ON r.nro_restaurante = c.nro_restaurante
    LEFT JOIN dbo.sucursales_restaurantes s ON s.nro_restaurante = c.nro_restaurante AND s.nro_sucursal = c.nro_sucursal
    WHERE @hoy BETWEEN c.fecha_ini_vigencia AND c.fecha_fin_vigencia
      AND r.habilitado = 1
      AND (@nro_restaurante IS NULL OR c.nro_restaurante = @nro_restaurante)
      AND (c.nro_idioma = @nro_idioma
           OR (c.nro_idioma = 1 AND NOT EXISTS (SELECT 1 FROM dbo.contenidos_restaurantes c2
                                                WHERE c2.nro_restaurante = c.nro_restaurante
                                                  AND c2.cod_contenido_restaurante = c.cod_contenido_restaurante
                                                  AND c2.nro_idioma = @nro_idioma)))
    ORDER BY CASE WHEN c.contenido_promocional IS NOT NULL THEN 0 ELSE 1 END,
             c.fecha_fin_vigencia, r.razon_social;
END;
GO

-- Contenidos que todavía no tienen texto generado por IA (insumo del Req 34)
CREATE OR ALTER PROCEDURE dbo.get_contenidos_sin_generar
AS
BEGIN
    SET NOCOUNT ON;
    SELECT c.nro_restaurante, c.nro_idioma, c.nro_contenido, c.nro_sucursal, r.razon_social,
           c.contenido_a_publicar, c.imagen_promocional, c.costo_click, c.cod_contenido_restaurante
    FROM dbo.contenidos_restaurantes c
    JOIN dbo.restaurantes r ON r.nro_restaurante = c.nro_restaurante
    WHERE c.contenido_promocional IS NULL
      AND c.nro_idioma = 1;
END;
GO

-- Guarda el texto generado por IA en un idioma; si es inglés y no existe, copia la fila en español (Req 34/48)
CREATE OR ALTER PROCEDURE dbo.ins_upd_contenido_promocional
    @nro_restaurante        INT,
    @nro_contenido          INT,
    @cod_idioma             VARCHAR(5),
    @contenido_promocional  VARCHAR(2000)
AS
BEGIN
    SET NOCOUNT ON;
    DECLARE @nro_idioma INT = (SELECT nro_idioma FROM dbo.idiomas WHERE cod_idioma = @cod_idioma);

    IF EXISTS (SELECT 1 FROM dbo.contenidos_restaurantes
               WHERE nro_restaurante = @nro_restaurante AND nro_idioma = @nro_idioma AND nro_contenido = @nro_contenido)
        BEGIN
            UPDATE dbo.contenidos_restaurantes
            SET contenido_promocional = @contenido_promocional
            WHERE nro_restaurante = @nro_restaurante AND nro_idioma = @nro_idioma AND nro_contenido = @nro_contenido;
            RETURN;
        END;

    -- La versión en inglés no existe: se copia la fila en español con el texto nuevo
    INSERT INTO dbo.contenidos_restaurantes (nro_restaurante, nro_idioma, nro_contenido, nro_sucursal,
                                             contenido_promocional, imagen_promocional, contenido_a_publicar,
                                             fecha_ini_vigencia, fecha_fin_vigencia, costo_click, cod_contenido_restaurante)
    SELECT nro_restaurante, @nro_idioma, nro_contenido, nro_sucursal,
           @contenido_promocional, imagen_promocional, contenido_a_publicar,
           fecha_ini_vigencia, fecha_fin_vigencia, costo_click, cod_contenido_restaurante
    FROM dbo.contenidos_restaurantes
    WHERE nro_restaurante = @nro_restaurante AND nro_idioma = 1 AND nro_contenido = @nro_contenido;
END;
GO

-- Clic en un contenido (Req 50). @costo_click = fee vigente (tabla costos, Req 31); si no viene, el del contenido.
-- @nro_cliente NULL = visitante.
CREATE OR ALTER PROCEDURE dbo.ins_click_contenido
    @nro_restaurante  INT,
    @nro_idioma       INT,
    @nro_contenido    INT,
    @nro_cliente      INT = NULL,
    @costo_click      DECIMAL(12,2) = NULL,
    @nro_click        INT OUTPUT
AS
BEGIN
    SET NOCOUNT ON;

    INSERT INTO dbo.clicks_contenidos_restaurantes (nro_restaurante, nro_idioma, nro_contenido, nro_cliente, costo_click)
    SELECT c.nro_restaurante, c.nro_idioma, c.nro_contenido, @nro_cliente, COALESCE(@costo_click, c.costo_click)
    FROM dbo.contenidos_restaurantes c
    WHERE c.nro_restaurante = @nro_restaurante AND c.nro_idioma = @nro_idioma AND c.nro_contenido = @nro_contenido;

    SET @nro_click = SCOPE_IDENTITY();
END;
GO

-- Clics todavía no informados al restaurante (los notifica el batch / AdminTask)
CREATE OR ALTER PROCEDURE dbo.get_clicks_pendientes
    @nro_restaurante INT
AS
BEGIN
    SET NOCOUNT ON;
    SELECT k.nro_restaurante, k.nro_idioma, k.nro_contenido, k.nro_click,
           c.cod_contenido_restaurante,
           CONVERT(VARCHAR(19), k.fecha_hora_registro, 126) AS fecha_hora_registro,
           k.costo_click,
           cl.apellido, cl.nombre, cl.correo, cl.telefonos
    FROM dbo.clicks_contenidos_restaurantes k
    JOIN dbo.contenidos_restaurantes c
      ON c.nro_restaurante = k.nro_restaurante AND c.nro_idioma = k.nro_idioma AND c.nro_contenido = k.nro_contenido
    LEFT JOIN dbo.clientes cl ON cl.nro_cliente = k.nro_cliente
    WHERE k.nro_restaurante = @nro_restaurante AND k.notificado = 0
    ORDER BY k.fecha_hora_registro;
END;
GO

CREATE OR ALTER PROCEDURE dbo.upd_click_notificado
    @nro_restaurante  INT,
    @nro_idioma       INT,
    @nro_contenido    INT,
    @nro_click        INT
AS
BEGIN
    SET NOCOUNT ON;
    UPDATE dbo.clicks_contenidos_restaurantes
    SET notificado = 1
    WHERE nro_restaurante = @nro_restaurante AND nro_idioma = @nro_idioma
      AND nro_contenido = @nro_contenido AND nro_click = @nro_click;
END;
GO



CREATE OR ALTER PROCEDURE dbo.upd_descripcion_restaurante
    @nro_restaurante  INT,
    @descripcion      VARCHAR(1000)
AS
BEGIN
    SET NOCOUNT ON;                              -- no devuelve el "1 row affected"
    UPDATE dbo.restaurantes                      -- la TABLA que se modifica
    SET descripcion = @descripcion               -- la COLUMNA = el VALOR que llega por parámetro
    WHERE nro_restaurante = @nro_restaurante;    -- solo la fila de ESE restaurante
END;
GO

-- ============================================================
-- CLIENTES (registro y login)
-- ============================================================

-- Alta de cliente (Req 1). @clave llega ya hasheada (BCrypt) desde el backend.
-- @preferencias: JSON [{"codCategoria":1,"nroValorDominio":5,"observaciones":null}, ...]
CREATE OR ALTER PROCEDURE dbo.ins_cliente
    @apellido       VARCHAR(100),
    @nombre         VARCHAR(100),
    @clave          VARCHAR(100),
    @correo         VARCHAR(150),
    @telefonos      VARCHAR(100)  = NULL,
    @nro_localidad  INT           = NULL,
    @preferencias   NVARCHAR(MAX) = NULL,
    @nro_documento  VARCHAR(20)   = NULL,
    @direccion      VARCHAR(200)  = NULL
AS
BEGIN
    SET NOCOUNT ON;
    SET XACT_ABORT ON;

    IF EXISTS (SELECT 1 FROM dbo.clientes WHERE correo = @correo)
    BEGIN
        SELECT CAST(NULL AS INT) AS nro_cliente, 'RECHAZADO' AS estado, 'CORREO_EXISTENTE' AS motivo;
        RETURN;
    END;

    DECLARE @nro_cliente INT;

    BEGIN TRAN;

    INSERT INTO dbo.clientes (apellido, nombre, clave, correo, telefonos, nro_documento, direccion, nro_localidad)
    VALUES (@apellido, @nombre, @clave, @correo, @telefonos, @nro_documento, @direccion, @nro_localidad);
    SET @nro_cliente = SCOPE_IDENTITY();

    INSERT INTO dbo.preferencias_clientes (nro_cliente, cod_categoria, nro_valor_dominio, observaciones)
    SELECT DISTINCT @nro_cliente, codCategoria, nroValorDominio, observaciones
    FROM OPENJSON(COALESCE(@preferencias, N'[]'))
         WITH (codCategoria INT, nroValorDominio INT, observaciones VARCHAR(255));

    COMMIT;

    SELECT @nro_cliente AS nro_cliente, 'REGISTRADO' AS estado, CAST(NULL AS VARCHAR(50)) AS motivo;
END;
GO

-- Para el login (Req 2): devuelve la clave hasheada para que el backend la verifique
CREATE OR ALTER PROCEDURE dbo.get_cliente_por_correo
    @correo VARCHAR(150)
AS
BEGIN
    SET NOCOUNT ON;
    SELECT nro_cliente, apellido, nombre, clave, correo, telefonos, nro_localidad, habilitado, rol
    FROM dbo.clientes
    WHERE correo = @correo;
END;
GO

CREATE OR ALTER PROCEDURE dbo.get_cliente
    @nro_cliente INT
AS
BEGIN
    SET NOCOUNT ON;
    SELECT nro_cliente, apellido, nombre, correo, telefonos, nro_localidad, habilitado
    FROM dbo.clientes
    WHERE nro_cliente = @nro_cliente;
END;
GO

--Son las preferencias de menus/comidas que el cliente selecciona
CREATE OR ALTER PROCEDURE dbo.get_preferencias_clientes
@nro_cliente INT
AS
BEGIN
    SET NOCOUNT ON;
    SELECT cod_categoria, nro_valor_dominio
    FROM dbo.preferencias_clientes
    WHERE nro_cliente = @nro_cliente;
END;
GO

CREATE OR ALTER PROCEDURE dbo.upd_preferencias_cliente
    @nro_cliente    INT,
    @preferencias    NVARCHAR(MAX)

AS
BEGIN
    SET NOCOUNT ON;
    DELETE FROM dbo.preferencias_clientes
           WHERE nro_cliente = @nro_cliente;

    INSERT INTO dbo.preferencias_clientes (nro_cliente, cod_categoria, nro_valor_dominio, observaciones)
    SELECT DISTINCT @nro_cliente, codCategoria, nroValorDominio, observaciones
    FROM OPENJSON(COALESCE(@preferencias, N'[]'))
                  WITH (codCategoria INT, nroValorDominio INT, observaciones VARCHAR(255));

END;
GO


CREATE OR ALTER PROCEDURE dbo.upd_cliente
    @nro_cliente    INT,
    @apellido       VARCHAR(100),
    @nombre         VARCHAR(100),
    @telefonos      VARCHAR(100) = NULL,
    @nro_localidad  INT          = NULL

AS
BEGIN
    SET NOCOUNT ON;
    UPDATE dbo.clientes
    SET apellido      = @apellido,
        nombre        = @nombre,
        telefonos     = @telefonos,
        nro_localidad = @nro_localidad
    WHERE nro_cliente = @nro_cliente;

    --devuelve el cliente ya modificado
    SELECT nro_cliente, apellido, nombre, correo, telefonos, nro_localidad, habilitado
    FROM dbo.clientes
    WHERE nro_cliente = @nro_cliente;
END;
GO
--Test de udp_cliente
EXEC dbo.upd_cliente @nro_cliente = 3, @apellido = 'Prueba', @nombre = 'Gali', @telefonos = '351-0000000';

CREATE OR ALTER PROCEDURE dbo.upd_clave_cliente
    @nro_cliente    INT,
    @clave          VARCHAR(100)

AS
BEGIN
    SET NOCOUNT ON;
    UPDATE dbo.clientes
    SET clave         = @clave
    WHERE nro_cliente = @nro_cliente;
END;
GO
-- ============================================================
-- CATÁLOGOS
-- ============================================================

-- Valores de preferencias en el idioma pedido (formulario de registro y filtros de búsqueda)
CREATE OR ALTER PROCEDURE dbo.get_preferencias
    @cod_idioma VARCHAR(5) = 'es'
AS
BEGIN
    SET NOCOUNT ON;
    DECLARE @nro_idioma INT = COALESCE((SELECT nro_idioma FROM dbo.idiomas WHERE cod_idioma = @cod_idioma), 1);

    SELECT d.cod_categoria, ic.categoria, d.nro_valor_dominio, idc.valor_dominio
    FROM dbo.dominio_categorias_preferencias d
    JOIN dbo.idiomas_categorias_preferencias ic
      ON ic.cod_categoria = d.cod_categoria AND ic.nro_idioma = @nro_idioma
    JOIN dbo.idiomas_dominio_cat_preferencias idc
      ON idc.cod_categoria = d.cod_categoria AND idc.nro_valor_dominio = d.nro_valor_dominio AND idc.nro_idioma = @nro_idioma
    ORDER BY d.cod_categoria, d.nro_valor_dominio;
END;
GO

-- Req 13: las preferencias de un cliente con sus nombres, para mandárselas a la IA
CREATE OR ALTER PROCEDURE dbo.get_preferencias_cliente_nombres
    @nro_cliente INT,
    @cod_idioma VARCHAR(5) = 'es'
AS
BEGIN
    SET NOCOUNT ON;
    DECLARE @nro_idioma INT = COALESCE((SELECT nro_idioma FROM dbo.idiomas WHERE cod_idioma = @cod_idioma), 1);

    SELECT pc.cod_categoria, ic.categoria, pc.nro_valor_dominio, idc.valor_dominio
    FROM dbo.preferencias_clientes pc
    JOIN dbo.idiomas_categorias_preferencias ic
      ON ic.cod_categoria = pc.cod_categoria AND ic.nro_idioma = @nro_idioma
    JOIN dbo.idiomas_dominio_cat_preferencias idc
      ON idc.cod_categoria = pc.cod_categoria AND idc.nro_valor_dominio = pc.nro_valor_dominio AND idc.nro_idioma = @nro_idioma
    WHERE pc.nro_cliente = @nro_cliente
    ORDER BY pc.cod_categoria, pc.nro_valor_dominio;
END;
GO




CREATE OR ALTER PROCEDURE dbo.get_localidades
AS
BEGIN
    SET NOCOUNT ON;
    SELECT l.nro_localidad, l.nom_localidad, p.cod_provincia, p.nom_provincia
    FROM dbo.localidades l
    JOIN dbo.provincias p ON p.cod_provincia = l.cod_provincia
    ORDER BY p.nom_provincia, l.nom_localidad;
END;
GO

-- Barrios con sucursales: la IA elige de esta lista al interpretar una búsqueda (Req 35)
CREATE OR ALTER PROCEDURE dbo.get_barrios
AS
BEGIN
    SET NOCOUNT ON;
    SELECT DISTINCT barrio
    FROM dbo.sucursales_restaurantes
    ORDER BY barrio;
END;
GO

CREATE OR ALTER PROCEDURE dbo.get_estados_reservas
    @cod_idioma VARCHAR(5) = 'es'
AS
BEGIN
    SET NOCOUNT ON;
    DECLARE @nro_idioma INT = COALESCE((SELECT nro_idioma FROM dbo.idiomas WHERE cod_idioma = @cod_idioma), 1);
    SELECT e.cod_estado, ie.estado
    FROM dbo.estados_reservas e
    JOIN dbo.idiomas_estados ie ON ie.cod_estado = e.cod_estado AND ie.nro_idioma = @nro_idioma
    ORDER BY e.cod_estado;
END;
GO

-- ============================================================
-- RESERVAS
-- ============================================================

-- Fee vigente hoy para un tipo de costo (RESERVA | CLICK)
CREATE OR ALTER PROCEDURE dbo.get_costo_vigente
    @tipo_costo VARCHAR(20)
AS
BEGIN
    SET NOCOUNT ON;
    SELECT TOP 1 tipo_costo, monto
    FROM dbo.costos
    WHERE tipo_costo = @tipo_costo
      AND CAST(GETDATE() AS DATE) >= fecha_ini_vigencia
      AND (fecha_fin_vigencia IS NULL OR CAST(GETDATE() AS DATE) <= fecha_fin_vigencia)
    ORDER BY fecha_ini_vigencia DESC;
END;
GO

-- Registra en el portal una reserva que el restaurante ya confirmó (Req 15/38).
-- Guarda el código del restaurante y el fee para la liquidación mensual.
CREATE OR ALTER PROCEDURE dbo.ins_reserva_restaurante
    @nro_cliente           INT,
    @nro_restaurante       INT,
    @nro_sucursal          INT,
    @cod_zona              INT,
    @fecha_reserva         DATE,
    @hora_reserva          TIME,
    @cant_adultos          INT,
    @cant_menores          INT,
    @costo_reserva         DECIMAL(12,2),
    @cod_reserva_sucursal  VARCHAR(20),
    @nro_reserva           INT OUTPUT
AS
BEGIN
    SET NOCOUNT ON;

    INSERT INTO dbo.reservas_restaurantes (nro_cliente, fecha_reserva, nro_restaurante, nro_sucursal, cod_zona,
                                           hora_reserva, cant_adultos, cant_menores, cod_estado, costo_reserva,
                                           cod_reserva_sucursal)
    VALUES (@nro_cliente, @fecha_reserva, @nro_restaurante, @nro_sucursal, @cod_zona,
            @hora_reserva, @cant_adultos, COALESCE(@cant_menores, 0), 1, @costo_reserva,
            @cod_reserva_sucursal);

    SET @nro_reserva = SCOPE_IDENTITY();
END;
GO

-- Reservas del cliente con filtros (Req 16)
CREATE OR ALTER PROCEDURE dbo.get_reservas_cliente
    @nro_cliente  INT,
    @cod_idioma   VARCHAR(5) = 'es',
    @cod_estado   INT        = NULL,
    @fecha_desde  DATE       = NULL,
    @fecha_hasta  DATE       = NULL
AS
BEGIN
    SET NOCOUNT ON;
    DECLARE @nro_idioma INT = COALESCE((SELECT nro_idioma FROM dbo.idiomas WHERE cod_idioma = @cod_idioma), 1);

    SELECT rr.nro_reserva,
           rr.cod_reserva_sucursal,
           r.razon_social,
           s.nom_sucursal,
           s.calle,
           s.nro_calle,
           s.barrio,
           CONVERT(VARCHAR(10), rr.fecha_reserva, 23) AS fecha_reserva,
           CONVERT(VARCHAR(5), rr.hora_reserva, 108)  AS hora_reserva,
           rr.cod_zona,
           COALESCE(iz.zona, z.desc_zona) AS zona,
           rr.cant_adultos,
           rr.cant_menores,
           rr.cod_estado,
           ie.estado,
           rr.costo_reserva
    FROM dbo.reservas_restaurantes rr
    JOIN dbo.restaurantes r ON r.nro_restaurante = rr.nro_restaurante
    JOIN dbo.sucursales_restaurantes s ON s.nro_restaurante = rr.nro_restaurante AND s.nro_sucursal = rr.nro_sucursal
    JOIN dbo.zonas_sucursales_restaurantes z
      ON z.nro_restaurante = rr.nro_restaurante AND z.nro_sucursal = rr.nro_sucursal AND z.cod_zona = rr.cod_zona
    LEFT JOIN dbo.idiomas_zonas_suc_restaurantes iz
      ON iz.nro_restaurante = z.nro_restaurante AND iz.nro_sucursal = z.nro_sucursal
     AND iz.cod_zona = z.cod_zona AND iz.nro_idioma = @nro_idioma
    JOIN dbo.idiomas_estados ie ON ie.cod_estado = rr.cod_estado AND ie.nro_idioma = @nro_idioma
    WHERE rr.nro_cliente = @nro_cliente
      AND (@cod_estado  IS NULL OR rr.cod_estado = @cod_estado)
      AND (@fecha_desde IS NULL OR rr.fecha_reserva >= @fecha_desde)
      AND (@fecha_hasta IS NULL OR rr.fecha_reserva <= @fecha_hasta)
    ORDER BY rr.fecha_reserva DESC, rr.hora_reserva DESC;
END;
GO



CREATE OR ALTER PROCEDURE dbo.upd_reserva_cancelada
    @nro_cliente    INT,
    @nro_reserva    INT
AS
BEGIN
    SET NOCOUNT ON;
    UPDATE dbo.reservas_restaurantes
    SET cod_estado = 2, fecha_cancelacion = SYSDATETIME()
    WHERE @nro_cliente = nro_cliente and @nro_reserva = nro_reserva;
END;
GO

CREATE OR ALTER PROCEDURE dbo.upd_reserva_modificada
    @nro_cliente    INT,
    @nro_reserva    INT,
    @fecha_reserva  DATE,
    @hora_reserva   TIME,
    @cant_adultos   INT,
    @cant_menores   INT
AS
BEGIN
    SET NOCOUNT ON;
    UPDATE dbo.reservas_restaurantes
    SET fecha_reserva = @fecha_reserva,
        hora_reserva  = @hora_reserva,
        cant_adultos  = @cant_adultos,
        cant_menores  = @cant_menores
    WHERE @nro_cliente = nro_cliente and @nro_reserva = nro_reserva;
END;
GO

--Traera una reserva de un cliente especifico para luego lograr cancelarla o realizar otra tarea

CREATE OR ALTER PROCEDURE dbo.get_reserva_cliente
@nro_cliente INT,
@nro_reserva INT
AS
BEGIN
    SET NOCOUNT ON;
    SELECT nro_reserva, nro_restaurante, cod_reserva_sucursal
        from dbo.reservas_restaurantes
    WHERE nro_cliente = @nro_cliente and @nro_reserva = nro_reserva;
END;
GO

-- COnformar liquidacion mensual

CREATE OR ALTER PROCEDURE dbo.get_liquidacion_mensual
    @anio INT,
    @mes  INT
AS
BEGIN
    SET NOCOUNT ON;

    SELECT r.nro_restaurante,
           r.razon_social,
           COALESCE(res.cant, 0)  AS cant_reservas,
           COALESCE(res.total, 0) AS total_reservas,
           COALESCE(clk.cant, 0)  AS cant_clicks,
           COALESCE(clk.total, 0) AS total_clicks,
           COALESCE(res.total, 0) + COALESCE(clk.total, 0) AS total_liquidar
    FROM dbo.restaurantes r
             LEFT JOIN (SELECT nro_restaurante, COUNT(*) AS cant, SUM(costo_reserva) AS total
                        FROM dbo.reservas_restaurantes
                        WHERE cod_estado <> 2
                          AND YEAR(fecha_hora_registro) = @anio
                          AND MONTH(fecha_hora_registro) = @mes
                        GROUP BY nro_restaurante) res ON res.nro_restaurante = r.nro_restaurante
             LEFT JOIN (SELECT nro_restaurante, COUNT(*) AS cant, SUM(costo_click) AS total
                        FROM dbo.clicks_contenidos_restaurantes
                        WHERE YEAR(fecha_hora_registro) = @anio
                          AND MONTH(fecha_hora_registro) = @mes
                        GROUP BY nro_restaurante) clk ON clk.nro_restaurante = r.nro_restaurante
    ORDER BY r.nro_restaurante;
END;
GO


-- ============================================================
-- FAVORITOS (Req 21)
-- ============================================================

CREATE OR ALTER PROCEDURE dbo.get_favoritos_cliente
    @nro_cliente INT
AS
BEGIN
    SET NOCOUNT ON;
    SELECT r.nro_restaurante, r.razon_social, r.cuit, r.descripcion
    FROM dbo.favoritos_clientes f
    JOIN dbo.restaurantes r ON r.nro_restaurante = f.nro_restaurante
    WHERE f.nro_cliente = @nro_cliente
      AND r.habilitado = 1
    ORDER BY r.razon_social;
END;
GO

CREATE OR ALTER PROCEDURE dbo.ins_favorito_cliente
    @nro_cliente      INT,
    @nro_restaurante  INT
AS
BEGIN
    SET NOCOUNT ON;
    IF NOT EXISTS (SELECT 1 FROM dbo.favoritos_clientes
                   WHERE nro_cliente = @nro_cliente AND nro_restaurante = @nro_restaurante)
        INSERT INTO dbo.favoritos_clientes (nro_cliente, nro_restaurante)
        VALUES (@nro_cliente, @nro_restaurante);
END;
GO

CREATE OR ALTER PROCEDURE dbo.del_favorito_cliente
    @nro_cliente      INT,
    @nro_restaurante  INT
AS
BEGIN
    SET NOCOUNT ON;
    DELETE FROM dbo.favoritos_clientes
    WHERE nro_cliente = @nro_cliente AND nro_restaurante = @nro_restaurante;
END;
GO

-- ============================================================
-- RECOMENDACIONES CON IA (Req 13, 36 y 49)
-- ============================================================

-- Req 13: las recomendaciones guardadas del cliente, en el idioma pedido
CREATE OR ALTER PROCEDURE dbo.get_recomendaciones_cliente
    @nro_cliente INT,
    @cod_idioma  VARCHAR(5) = 'es'
AS
BEGIN
    SET NOCOUNT ON;
    DECLARE @nro_idioma INT = COALESCE((SELECT nro_idioma FROM dbo.idiomas WHERE cod_idioma = @cod_idioma), 1);

    SELECT rc.nro_restaurante, r.razon_social, rc.motivo
    FROM dbo.recomendaciones_clientes rc
    JOIN dbo.restaurantes r ON r.nro_restaurante = rc.nro_restaurante
    WHERE rc.nro_cliente = @nro_cliente AND rc.nro_idioma = @nro_idioma AND r.habilitado = 1
    ORDER BY rc.fecha_generacion, rc.nro_restaurante;
END;
GO

-- Req 49: borra las recomendaciones anteriores del cliente, antes de guardar las nuevas
CREATE OR ALTER PROCEDURE dbo.del_recomendaciones_cliente
    @nro_cliente INT
AS
BEGIN
    SET NOCOUNT ON;
    DELETE FROM dbo.recomendaciones_clientes
    WHERE nro_cliente = @nro_cliente;
END;
GO

-- Req 49: guarda una recomendación de la IA en un idioma
CREATE OR ALTER PROCEDURE dbo.ins_recomendacion_cliente
    @nro_cliente      INT,
    @nro_restaurante  INT,
    @cod_idioma       VARCHAR(5),
    @motivo           VARCHAR(500)
AS
BEGIN
    SET NOCOUNT ON;
    DECLARE @nro_idioma INT = (SELECT nro_idioma FROM dbo.idiomas WHERE cod_idioma = @cod_idioma);

    INSERT INTO dbo.recomendaciones_clientes (nro_cliente, nro_restaurante, nro_idioma, motivo)
    VALUES (@nro_cliente, @nro_restaurante, @nro_idioma, @motivo);
END;
GO

-- ============================================================
-- ADMINISTRACIÓN: USUARIOS (Req 23 y 24)
-- ============================================================

CREATE OR ALTER PROCEDURE dbo.get_clientes
    @texto       VARCHAR(150) = NULL,
    @habilitado  BIT          = NULL
AS
BEGIN
    SET NOCOUNT ON;
    SELECT nro_cliente, apellido, nombre, correo, telefonos, nro_localidad, habilitado, rol
    FROM dbo.clientes
    WHERE (@texto IS NULL
           OR (apellido + ' ' + nombre + ' ' + correo) COLLATE Modern_Spanish_CI_AI LIKE '%' + @texto + '%')
      AND (@habilitado IS NULL OR habilitado = @habilitado)
    ORDER BY apellido, nombre;
END;
GO

-- El administrador cambia los datos, el estado (habilitado = puede iniciar sesión) y el rol
CREATE OR ALTER PROCEDURE dbo.upd_cliente_admin
    @nro_cliente  INT,
    @apellido     VARCHAR(100),
    @nombre       VARCHAR(100),
    @telefonos    VARCHAR(100) = NULL,
    @habilitado   BIT,
    @rol          VARCHAR(10)
AS
BEGIN
    SET NOCOUNT ON;
    UPDATE dbo.clientes
    SET apellido   = @apellido,
        nombre     = @nombre,
        telefonos  = @telefonos,
        habilitado = @habilitado,
        rol        = @rol
    WHERE nro_cliente = @nro_cliente;

    SELECT nro_cliente, apellido, nombre, correo, telefonos, nro_localidad, habilitado, rol
    FROM dbo.clientes
    WHERE nro_cliente = @nro_cliente;
END;
GO

-- ============================================================
-- ADMINISTRACIÓN: RESTAURANTES (Req 25 a 28)
-- ============================================================

-- Cada restaurante con su configuración (atributo/valor pivoteado, como get_configuracion_restaurante)
CREATE OR ALTER PROCEDURE dbo.get_restaurantes_admin
AS
BEGIN
    SET NOCOUNT ON;
    SELECT r.nro_restaurante, r.razon_social, r.cuit, r.descripcion, r.habilitado,
           (SELECT COUNT(*) FROM dbo.sucursales_restaurantes s WHERE s.nro_restaurante = r.nro_restaurante) AS cant_sucursales,
           MAX(CASE WHEN c.cod_atributo = 'TIPO_SERVICIO' THEN c.valor END) AS tipo_servicio,
           MAX(CASE WHEN c.cod_atributo = 'URL_SERVICIO'  THEN c.valor END) AS url_servicio,
           MAX(CASE WHEN c.cod_atributo = 'TOKEN'         THEN c.valor END) AS token,
           MAX(CASE WHEN c.cod_atributo = 'USUARIO'       THEN c.valor END) AS username,
           MAX(CASE WHEN c.cod_atributo = 'PASSWORD'      THEN c.valor END) AS password,
           MAX(CASE WHEN c.cod_atributo = 'NAMESPACE'     THEN c.valor END) AS namespace,
           MAX(CASE WHEN c.cod_atributo = 'SERVICE_NAME'  THEN c.valor END) AS service_name,
           MAX(CASE WHEN c.cod_atributo = 'PORT_NAME'     THEN c.valor END) AS port_name
    FROM dbo.restaurantes r
    LEFT JOIN dbo.configuracion_restaurantes c ON c.nro_restaurante = r.nro_restaurante
    GROUP BY r.nro_restaurante, r.razon_social, r.cuit, r.descripcion, r.habilitado
    ORDER BY r.nro_restaurante;
END;
GO

-- Alta: el restaurante y las filas de configuracion_restaurantes que lee la Factory (REST o SOAP).
-- Los atributos vacíos no se guardan (un REST no tiene usuario y un SOAP no tiene token).
CREATE OR ALTER PROCEDURE dbo.ins_restaurante
    @razon_social     VARCHAR(100),
    @cuit             VARCHAR(13),
    @descripcion      VARCHAR(1000) = NULL,
    @tipo_servicio    VARCHAR(500),
    @url_servicio     VARCHAR(500),
    @token            VARCHAR(500)  = NULL,
    @username         VARCHAR(500)  = NULL,
    @password         VARCHAR(500)  = NULL,
    @namespace        VARCHAR(500)  = NULL,
    @service_name     VARCHAR(500)  = NULL,
    @port_name        VARCHAR(500)  = NULL,
    @nro_restaurante  INT OUTPUT
AS
BEGIN
    SET NOCOUNT ON;
    SET XACT_ABORT ON;

    BEGIN TRAN;

    SET @nro_restaurante = COALESCE((SELECT MAX(nro_restaurante) FROM dbo.restaurantes), 0) + 1;

    INSERT INTO dbo.restaurantes (nro_restaurante, razon_social, cuit, descripcion)
    VALUES (@nro_restaurante, @razon_social, @cuit, @descripcion);

    INSERT INTO dbo.configuracion_restaurantes (nro_restaurante, cod_atributo, valor)
    SELECT @nro_restaurante, cod_atributo, valor
    FROM (VALUES ('TIPO_SERVICIO', @tipo_servicio), ('URL_SERVICIO', @url_servicio), ('TOKEN', @token),
                 ('USUARIO', @username), ('PASSWORD', @password), ('NAMESPACE', @namespace),
                 ('SERVICE_NAME', @service_name), ('PORT_NAME', @port_name)) AS a (cod_atributo, valor)
    WHERE valor IS NOT NULL AND valor <> '';

    COMMIT;
END;
GO

-- Modificación: los datos, el estado y la configuración (se borra y se vuelve a cargar, como upd_preferencias_cliente)
CREATE OR ALTER PROCEDURE dbo.upd_restaurante
    @nro_restaurante  INT,
    @razon_social     VARCHAR(100),
    @cuit             VARCHAR(13),
    @descripcion      VARCHAR(1000) = NULL,
    @habilitado       BIT,
    @tipo_servicio    VARCHAR(500),
    @url_servicio     VARCHAR(500),
    @token            VARCHAR(500)  = NULL,
    @username         VARCHAR(500)  = NULL,
    @password         VARCHAR(500)  = NULL,
    @namespace        VARCHAR(500)  = NULL,
    @service_name     VARCHAR(500)  = NULL,
    @port_name        VARCHAR(500)  = NULL
AS
BEGIN
    SET NOCOUNT ON;
    SET XACT_ABORT ON;

    BEGIN TRAN;

    UPDATE dbo.restaurantes
    SET razon_social = @razon_social,
        cuit         = @cuit,
        descripcion  = @descripcion,
        habilitado   = @habilitado
    WHERE nro_restaurante = @nro_restaurante;

    DELETE FROM dbo.configuracion_restaurantes
    WHERE nro_restaurante = @nro_restaurante;

    INSERT INTO dbo.configuracion_restaurantes (nro_restaurante, cod_atributo, valor)
    SELECT @nro_restaurante, cod_atributo, valor
    FROM (VALUES ('TIPO_SERVICIO', @tipo_servicio), ('URL_SERVICIO', @url_servicio), ('TOKEN', @token),
                 ('USUARIO', @username), ('PASSWORD', @password), ('NAMESPACE', @namespace),
                 ('SERVICE_NAME', @service_name), ('PORT_NAME', @port_name)) AS a (cod_atributo, valor)
    WHERE valor IS NOT NULL AND valor <> '';

    COMMIT;
END;
GO

-- Baja lógica: el restaurante deja de aparecer en el portal, pero sus reservas y clics quedan para la liquidación
CREATE OR ALTER PROCEDURE dbo.upd_restaurante_baja
    @nro_restaurante INT
AS
BEGIN
    SET NOCOUNT ON;
    UPDATE dbo.restaurantes
    SET habilitado = 0
    WHERE nro_restaurante = @nro_restaurante;
END;
GO

-- ============================================================
-- ADMINISTRACIÓN: MÉTRICAS (Req 29)
-- ============================================================

CREATE OR ALTER PROCEDURE dbo.get_metricas
    @fecha_desde DATE,
    @fecha_hasta DATE
AS
BEGIN
    SET NOCOUNT ON;
    SELECT (SELECT COUNT(*) FROM dbo.clientes WHERE rol = 'CLIENTE') AS cant_clientes,
           (SELECT COUNT(*) FROM dbo.reservas_restaurantes
            WHERE CAST(fecha_hora_registro AS DATE) BETWEEN @fecha_desde AND @fecha_hasta) AS cant_reservas,
           (SELECT COUNT(*) FROM dbo.reservas_restaurantes
            WHERE cod_estado = 2
              AND CAST(fecha_hora_registro AS DATE) BETWEEN @fecha_desde AND @fecha_hasta) AS cant_canceladas,
           (SELECT COUNT(*) FROM dbo.clicks_contenidos_restaurantes
            WHERE CAST(fecha_hora_registro AS DATE) BETWEEN @fecha_desde AND @fecha_hasta) AS cant_clicks,
           (SELECT COUNT(*) FROM dbo.favoritos_clientes) AS cant_favoritos;
END;
GO

-- Por restaurante: cada tabla se agrupa en su subconsulta y se une con LEFT JOIN, como get_liquidacion_mensual
CREATE OR ALTER PROCEDURE dbo.get_metricas_restaurantes
    @fecha_desde DATE,
    @fecha_hasta DATE
AS
BEGIN
    SET NOCOUNT ON;
    SELECT r.nro_restaurante,
           r.razon_social,
           COALESCE(res.cant, 0)       AS cant_reservas,
           COALESCE(res.canceladas, 0) AS cant_canceladas,
           COALESCE(res.comensales, 0) AS cant_comensales,
           COALESCE(clk.cant, 0)       AS cant_clicks,
           COALESCE(fav.cant, 0)       AS cant_favoritos
    FROM dbo.restaurantes r
             LEFT JOIN (SELECT nro_restaurante, COUNT(*) AS cant,
                               SUM(CASE WHEN cod_estado = 2 THEN 1 ELSE 0 END) AS canceladas,
                               SUM(cant_adultos + cant_menores) AS comensales
                        FROM dbo.reservas_restaurantes
                        WHERE CAST(fecha_hora_registro AS DATE) BETWEEN @fecha_desde AND @fecha_hasta
                        GROUP BY nro_restaurante) res ON res.nro_restaurante = r.nro_restaurante
             LEFT JOIN (SELECT nro_restaurante, COUNT(*) AS cant
                        FROM dbo.clicks_contenidos_restaurantes
                        WHERE CAST(fecha_hora_registro AS DATE) BETWEEN @fecha_desde AND @fecha_hasta
                        GROUP BY nro_restaurante) clk ON clk.nro_restaurante = r.nro_restaurante
             LEFT JOIN (SELECT nro_restaurante, COUNT(*) AS cant
                        FROM dbo.favoritos_clientes
                        GROUP BY nro_restaurante) fav ON fav.nro_restaurante = r.nro_restaurante
    WHERE r.habilitado = 1
    ORDER BY r.nro_restaurante;
END;
GO

-- ============================================================
-- ADMINISTRACIÓN: REGLAS DEL PORTAL Y TASAS (Req 30 y 31)
-- ============================================================

CREATE OR ALTER PROCEDURE dbo.get_reglas_portal
AS
BEGIN
    SET NOCOUNT ON;
    SELECT cod_regla, nom_regla, valor
    FROM dbo.reglas_portal
    ORDER BY cod_regla;
END;
GO

CREATE OR ALTER PROCEDURE dbo.get_regla_portal
    @cod_regla VARCHAR(30)
AS
BEGIN
    SET NOCOUNT ON;
    SELECT cod_regla, nom_regla, valor
    FROM dbo.reglas_portal
    WHERE cod_regla = @cod_regla;
END;
GO

CREATE OR ALTER PROCEDURE dbo.upd_regla_portal
    @cod_regla  VARCHAR(30),
    @valor      INT
AS
BEGIN
    SET NOCOUNT ON;
    UPDATE dbo.reglas_portal
    SET valor = @valor
    WHERE cod_regla = @cod_regla;
END;
GO

CREATE OR ALTER PROCEDURE dbo.get_costos
AS
BEGIN
    SET NOCOUNT ON;
    SELECT tipo_costo,
           CONVERT(VARCHAR(10), fecha_ini_vigencia, 23) AS fecha_ini_vigencia,
           CONVERT(VARCHAR(10), fecha_fin_vigencia, 23) AS fecha_fin_vigencia,
           monto
    FROM dbo.costos
    ORDER BY tipo_costo, fecha_ini_vigencia DESC;
END;
GO

-- Tasa nueva: la anterior vence el día antes y se reemplazan las que empezaban ese día o después.
-- Las reservas y los clics ya registrados no cambian: guardan el fee del momento.
CREATE OR ALTER PROCEDURE dbo.ins_costo
    @tipo_costo          VARCHAR(20),
    @fecha_ini_vigencia  DATE,
    @monto               DECIMAL(12,2)
AS
BEGIN
    SET NOCOUNT ON;
    SET XACT_ABORT ON;

    BEGIN TRAN;

    UPDATE dbo.costos
    SET fecha_fin_vigencia = DATEADD(DAY, -1, @fecha_ini_vigencia)
    WHERE tipo_costo = @tipo_costo
      AND fecha_ini_vigencia < @fecha_ini_vigencia
      AND (fecha_fin_vigencia IS NULL OR fecha_fin_vigencia >= @fecha_ini_vigencia);

    DELETE FROM dbo.costos
    WHERE tipo_costo = @tipo_costo AND fecha_ini_vigencia >= @fecha_ini_vigencia;

    INSERT INTO dbo.costos (tipo_costo, fecha_ini_vigencia, fecha_fin_vigencia, monto)
    VALUES (@tipo_costo, @fecha_ini_vigencia, NULL, @monto);

    COMMIT;
END;
GO

-- ============================================================
-- ADMINISTRACIÓN: CONTENIDOS GENERADOS POR IA (Req 32 y 33)
-- ============================================================

CREATE OR ALTER PROCEDURE dbo.get_contenidos_generados
    @nro_restaurante  INT        = NULL,
    @cod_idioma       VARCHAR(5) = NULL,
    @solo_vigentes    BIT        = 1
AS
BEGIN
    SET NOCOUNT ON;
    SELECT c.nro_restaurante,
           r.razon_social,
           s.nom_sucursal,
           c.nro_contenido,
           i.cod_idioma,
           c.contenido_a_publicar,
           c.contenido_promocional,
           CONVERT(VARCHAR(10), c.fecha_ini_vigencia, 23) AS fecha_ini_vigencia,
           CONVERT(VARCHAR(10), c.fecha_fin_vigencia, 23) AS fecha_fin_vigencia
    FROM dbo.contenidos_restaurantes c
    JOIN dbo.restaurantes r ON r.nro_restaurante = c.nro_restaurante
    JOIN dbo.idiomas i ON i.nro_idioma = c.nro_idioma
    LEFT JOIN dbo.sucursales_restaurantes s ON s.nro_restaurante = c.nro_restaurante AND s.nro_sucursal = c.nro_sucursal
    WHERE c.contenido_promocional IS NOT NULL
      AND (@nro_restaurante IS NULL OR c.nro_restaurante = @nro_restaurante)
      AND (@cod_idioma IS NULL OR i.cod_idioma = @cod_idioma)
      AND (@solo_vigentes = 0 OR CAST(GETDATE() AS DATE) BETWEEN c.fecha_ini_vigencia AND c.fecha_fin_vigencia)
    ORDER BY r.razon_social, c.nro_contenido, c.nro_idioma;
END;
GO

-- Borra el texto de la IA de una promo en los dos idiomas: se vuelve a mostrar el del restaurante
-- y el batch diario lo genera de nuevo
CREATE OR ALTER PROCEDURE dbo.del_contenido_promocional
    @nro_restaurante  INT,
    @nro_contenido    INT
AS
BEGIN
    SET NOCOUNT ON;
    UPDATE dbo.contenidos_restaurantes
    SET contenido_promocional = NULL
    WHERE nro_restaurante = @nro_restaurante AND nro_contenido = @nro_contenido;
END;
GO

-- ============================================================
-- Pedidos para retirar en el local (Req 16, 19, 20 y 41 a 43)
-- ============================================================

-- Guarda en el portal un pedido que el restaurante ya confirmó (como ins_reserva_restaurante).
-- @items: JSON [{"nroPlato":1,"cantidad":2,"observaciones":null}]; el precio de cada plato sale del menú del portal.
CREATE OR ALTER PROCEDURE dbo.ins_pedido_restaurante
    @nro_cliente          INT,
    @nro_restaurante      INT,
    @nro_sucursal         INT,
    @fecha_retiro         DATE,
    @hora_retiro          TIME,
    @importe_total        DECIMAL(12,2),
    @cod_pedido_sucursal  VARCHAR(20),
    @items                NVARCHAR(MAX),
    @nro_pedido           INT OUTPUT
AS
BEGIN
    SET NOCOUNT ON;

    INSERT INTO dbo.pedidos_restaurantes (nro_cliente, nro_restaurante, nro_sucursal, fecha_retiro, hora_retiro,
                                          importe_total, cod_estado, cod_pedido_sucursal)
    VALUES (@nro_cliente, @nro_restaurante, @nro_sucursal, @fecha_retiro, @hora_retiro,
            @importe_total, 1, @cod_pedido_sucursal);

    SET @nro_pedido = SCOPE_IDENTITY();

    INSERT INTO dbo.items_pedidos_restaurantes (nro_cliente, nro_pedido, nro_item, nro_restaurante, nro_plato,
                                                cantidad, precio, observaciones)
    SELECT @nro_cliente, @nro_pedido, ROW_NUMBER() OVER (ORDER BY i.nroPlato), @nro_restaurante, i.nroPlato,
           i.cantidad, p.precio, i.observaciones
    FROM OPENJSON(@items) WITH (nroPlato INT, cantidad INT, observaciones VARCHAR(200)) i
    JOIN dbo.platos_restaurantes p ON p.nro_restaurante = @nro_restaurante AND p.nro_plato = i.nroPlato;
END;
GO

-- Pedidos del cliente con filtros (Req 16). items: los platos del pedido en JSON, para mostrarlos y modificarlos.
CREATE OR ALTER PROCEDURE dbo.get_pedidos_cliente
    @nro_cliente  INT,
    @cod_idioma   VARCHAR(5) = 'es',
    @cod_estado   INT        = NULL,
    @fecha_desde  DATE       = NULL,
    @fecha_hasta  DATE       = NULL
AS
BEGIN
    SET NOCOUNT ON;
    DECLARE @nro_idioma INT = COALESCE((SELECT nro_idioma FROM dbo.idiomas WHERE cod_idioma = @cod_idioma), 1);

    SELECT p.nro_pedido,
           p.cod_pedido_sucursal,
           p.nro_restaurante,
           r.razon_social,
           s.nom_sucursal,
           s.calle,
           s.nro_calle,
           s.barrio,
           CONVERT(VARCHAR(10), p.fecha_retiro, 23) AS fecha_retiro,
           CONVERT(VARCHAR(5), p.hora_retiro, 108)  AS hora_retiro,
           p.importe_total,
           p.cod_estado,
           ie.estado,
           (SELECT i.nro_plato AS nroPlato, pl.nom_plato AS nomPlato, i.cantidad, i.observaciones
            FROM dbo.items_pedidos_restaurantes i
            JOIN dbo.platos_restaurantes pl ON pl.nro_restaurante = i.nro_restaurante AND pl.nro_plato = i.nro_plato
            WHERE i.nro_cliente = p.nro_cliente AND i.nro_pedido = p.nro_pedido
            FOR JSON PATH) AS items
    FROM dbo.pedidos_restaurantes p
    JOIN dbo.restaurantes r ON r.nro_restaurante = p.nro_restaurante
    JOIN dbo.sucursales_restaurantes s ON s.nro_restaurante = p.nro_restaurante AND s.nro_sucursal = p.nro_sucursal
    JOIN dbo.idiomas_estados ie ON ie.cod_estado = p.cod_estado AND ie.nro_idioma = @nro_idioma
    WHERE p.nro_cliente = @nro_cliente
      AND (@cod_estado  IS NULL OR p.cod_estado = @cod_estado)
      AND (@fecha_desde IS NULL OR p.fecha_retiro >= @fecha_desde)
      AND (@fecha_hasta IS NULL OR p.fecha_retiro <= @fecha_hasta)
    ORDER BY p.fecha_retiro DESC, p.hora_retiro DESC;
END;
GO

-- Un pedido del cliente (para pedirle al restaurante que lo modifique o lo cancele)
CREATE OR ALTER PROCEDURE dbo.get_pedido_cliente
    @nro_cliente  INT,
    @nro_pedido   INT
AS
BEGIN
    SET NOCOUNT ON;
    SELECT nro_pedido, nro_restaurante, cod_pedido_sucursal
    FROM dbo.pedidos_restaurantes
    WHERE nro_cliente = @nro_cliente AND nro_pedido = @nro_pedido;
END;
GO

CREATE OR ALTER PROCEDURE dbo.upd_pedido_cancelado
    @nro_cliente  INT,
    @nro_pedido   INT
AS
BEGIN
    SET NOCOUNT ON;
    UPDATE dbo.pedidos_restaurantes
    SET cod_estado = 2, fecha_cancelacion = SYSDATETIME()
    WHERE nro_cliente = @nro_cliente AND nro_pedido = @nro_pedido;
END;
GO

-- Graba los platos, el horario y el importe nuevos que confirmó el restaurante
CREATE OR ALTER PROCEDURE dbo.upd_pedido_modificado
    @nro_cliente    INT,
    @nro_pedido     INT,
    @fecha_retiro   DATE,
    @hora_retiro    TIME,
    @importe_total  DECIMAL(12,2),
    @items          NVARCHAR(MAX)
AS
BEGIN
    SET NOCOUNT ON;
    DECLARE @nro_restaurante INT = (SELECT nro_restaurante FROM dbo.pedidos_restaurantes
                                    WHERE nro_cliente = @nro_cliente AND nro_pedido = @nro_pedido);

    UPDATE dbo.pedidos_restaurantes
    SET fecha_retiro = @fecha_retiro, hora_retiro = @hora_retiro, importe_total = @importe_total
    WHERE nro_cliente = @nro_cliente AND nro_pedido = @nro_pedido;

    DELETE FROM dbo.items_pedidos_restaurantes
    WHERE nro_cliente = @nro_cliente AND nro_pedido = @nro_pedido;

    INSERT INTO dbo.items_pedidos_restaurantes (nro_cliente, nro_pedido, nro_item, nro_restaurante, nro_plato,
                                                cantidad, precio, observaciones)
    SELECT @nro_cliente, @nro_pedido, ROW_NUMBER() OVER (ORDER BY i.nroPlato), @nro_restaurante, i.nroPlato,
           i.cantidad, p.precio, i.observaciones
    FROM OPENJSON(@items) WITH (nroPlato INT, cantidad INT, observaciones VARCHAR(200)) i
    JOIN dbo.platos_restaurantes p ON p.nro_restaurante = @nro_restaurante AND p.nro_plato = i.nroPlato;
END;
GO

-- ============================================================
-- Reseñas (Req 22 y 47)
-- ============================================================

-- Guarda la reseña de una reserva o de un pedido concretado del cliente y lo pasa a "Evaluada" (4).
-- Devuelve estado REGISTRADA o RECHAZADA + motivo, como los restaurantes.
CREATE OR ALTER PROCEDURE dbo.ins_resena_cliente
    @nro_cliente  INT,
    @nro_reserva  INT           = NULL,
    @nro_pedido   INT           = NULL,
    @puntaje      INT,
    @comentario   VARCHAR(1000) = NULL
AS
BEGIN
    SET NOCOUNT ON;

    DECLARE @motivo           VARCHAR(50) = NULL,
            @nro_restaurante  INT,
            @cod_estado       INT,
            @fecha_hora       DATETIME,
            @nro_resena       INT;

    IF @nro_reserva IS NOT NULL
        SELECT @nro_restaurante = nro_restaurante,
               @cod_estado      = cod_estado,
               @fecha_hora      = CAST(fecha_reserva AS DATETIME) + CAST(hora_reserva AS DATETIME)
        FROM dbo.reservas_restaurantes
        WHERE nro_cliente = @nro_cliente AND nro_reserva = @nro_reserva;
    ELSE
        SELECT @nro_restaurante = nro_restaurante,
               @cod_estado      = cod_estado,
               @fecha_hora      = CAST(fecha_retiro AS DATETIME) + CAST(hora_retiro AS DATETIME)
        FROM dbo.pedidos_restaurantes
        WHERE nro_cliente = @nro_cliente AND nro_pedido = @nro_pedido;

    IF @nro_restaurante IS NULL
        SET @motivo = CASE WHEN @nro_reserva IS NOT NULL THEN 'RESERVA_INEXISTENTE' ELSE 'PEDIDO_INEXISTENTE' END;
    ELSE IF @cod_estado = 4
        SET @motivo = 'YA_EVALUADA';
    ELSE IF @cod_estado = 2 OR @fecha_hora > GETDATE()
        SET @motivo = 'NO_CONCRETADA';
    ELSE IF @puntaje IS NULL OR @puntaje NOT BETWEEN 1 AND 5
        SET @motivo = 'PUNTAJE_INVALIDO';

    IF @motivo IS NOT NULL
    BEGIN
        SELECT CAST(NULL AS INT) AS nro_resena,
               @nro_restaurante  AS nro_restaurante,
               'RECHAZADA'       AS estado,
               @motivo           AS motivo;
        RETURN;
    END;

    INSERT INTO dbo.resenas_restaurantes (nro_cliente, nro_restaurante, nro_reserva, nro_pedido, puntaje, comentario)
    VALUES (@nro_cliente, @nro_restaurante, @nro_reserva, @nro_pedido, @puntaje, @comentario);

    SET @nro_resena = SCOPE_IDENTITY();

    IF @nro_reserva IS NOT NULL
        UPDATE dbo.reservas_restaurantes SET cod_estado = 4
        WHERE nro_cliente = @nro_cliente AND nro_reserva = @nro_reserva;
    ELSE
        UPDATE dbo.pedidos_restaurantes SET cod_estado = 4
        WHERE nro_cliente = @nro_cliente AND nro_pedido = @nro_pedido;

    SELECT @nro_resena               AS nro_resena,
           @nro_restaurante          AS nro_restaurante,
           'REGISTRADA'              AS estado,
           CAST(NULL AS VARCHAR(50)) AS motivo;
END;
GO

-- Reseñas de un restaurante, para la ficha
CREATE OR ALTER PROCEDURE dbo.get_resenas_restaurante
    @nro_restaurante INT
AS
BEGIN
    SET NOCOUNT ON;
    SELECT r.nro_resena,
           CONCAT(c.nombre, ' ', LEFT(c.apellido, 1), '.') AS cliente,
           r.puntaje,
           r.comentario,
           CONVERT(VARCHAR(10), r.fecha_hora_registro, 23) AS fecha
    FROM dbo.resenas_restaurantes r
    JOIN dbo.clientes c ON c.nro_cliente = r.nro_cliente
    WHERE r.nro_restaurante = @nro_restaurante
    ORDER BY r.fecha_hora_registro DESC;
END;
GO

-- Reseñas que todavía no se informaron al restaurante (como get_clicks_pendientes)
CREATE OR ALTER PROCEDURE dbo.get_resenas_pendientes
    @nro_restaurante INT
AS
BEGIN
    SET NOCOUNT ON;
    SELECT r.nro_resena,
           rr.cod_reserva_sucursal,
           p.cod_pedido_sucursal,
           r.puntaje,
           r.comentario,
           CONVERT(VARCHAR(19), r.fecha_hora_registro, 126) AS fecha_hora_registro,
           c.apellido,
           c.nombre,
           c.correo
    FROM dbo.resenas_restaurantes r
    JOIN dbo.clientes c ON c.nro_cliente = r.nro_cliente
    LEFT JOIN dbo.reservas_restaurantes rr ON rr.nro_cliente = r.nro_cliente AND rr.nro_reserva = r.nro_reserva
    LEFT JOIN dbo.pedidos_restaurantes p ON p.nro_cliente = r.nro_cliente AND p.nro_pedido = r.nro_pedido
    WHERE r.nro_restaurante = @nro_restaurante
      AND r.notificada = 0
    ORDER BY r.nro_resena;
END;
GO

CREATE OR ALTER PROCEDURE dbo.upd_resena_notificada
    @nro_resena INT
AS
BEGIN
    SET NOCOUNT ON;
    UPDATE dbo.resenas_restaurantes SET notificada = 1 WHERE nro_resena = @nro_resena;
END;
GO
