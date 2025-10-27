-- ============================================================
--  ELIMINACIÓN DE LA BASE DE DATOS
-- ============================================================
USE master;
GO
ALTER DATABASE AngomaTours SET SINGLE_USER WITH ROLLBACK IMMEDIATE;
DROP DATABASE AngomaTours;

-- ============================================================
--  CREACIÓN DE LA BASE DE DATOS
-- ============================================================
CREATE DATABASE AngomaTours;
GO

USE AngomaTours;
GO

-- Listar todas las tablas
SELECT 
    s.name AS SchemaName,
    t.name AS TableName,
    t.create_date,
    t.modify_date
FROM sys.tables t
INNER JOIN sys.schemas s ON t.schema_id = s.schema_id
ORDER BY s.name, t.name;


-- Base de datos en uso 
SELECT DB_NAME() AS BaseDeDatos_Actual;

-- ============================================================
-- 1. TABLAS MAESTRAS (CON MEJORAS DE NORMALIZACIÓN Y TIPOS DE DATOS)
-- ============================================================

-- TABLA: ubigeo (Maestra)
CREATE TABLE ubigeo (
    code CHAR(6) PRIMARY KEY,
    departament VARCHAR(100) NOT NULL,
    province VARCHAR(100) NOT NULL,
    district VARCHAR(100) NOT NULL
);

-- TABLA: driver (Maestra)
CREATE TABLE driver (
    id BIGINT PRIMARY KEY IDENTITY(1,1),
    first_name VARCHAR(45) NOT NULL,
    last_name VARCHAR(45) NOT NULL,
    license_number VARCHAR(20) UNIQUE NOT NULL,
    phone_number CHAR(9),
    document_number CHAR(8) UNIQUE NOT NULL
);

-- ============================================================
-- TABLA: customer (MAESTRA ASIGNADA)

CREATE TABLE customer (
    id BIGINT PRIMARY KEY IDENTITY(1,1),                      -- Identificador único del cliente
    first_name VARCHAR(45) NOT NULL,                       -- Nombres del cliente
    last_name VARCHAR(45) NOT NULL,                        -- Apellidos del cliente
    document_type VARCHAR(3) NOT NULL CHECK (document_type IN ('DNI','PAS','CE')), -- Tipo de documento
    document_number VARCHAR(20) NOT NULL UNIQUE,           -- Número de documento (único)
    phone VARCHAR(20),                                     -- Teléfono de contacto
    email VARCHAR(100) UNIQUE,                             -- Correo electrónico (único)
    fecha_registro DATETIME2 DEFAULT GETDATE(),            -- Fecha y hora de registro automático
    birth_date DATE,                                       -- Fecha de nacimiento
    is_verified BIT NOT NULL DEFAULT 0,                    -- Verificación de identidad
    state VARCHAR(1) NOT NULL DEFAULT 'A' CHECK (state IN ('A','I')) -- Estado lógico
);


-- ============================================================
-- TABLA: tour_package (MAESTRA)

CREATE TABLE tour_package (
    id BIGINT PRIMARY KEY IDENTITY(1,1),                      -- Identificador único del paquete
    package_name VARCHAR(100) NOT NULL UNIQUE,             -- Nombre del paquete turístico (único)
    descripcion VARCHAR(MAX),                              -- Descripción general del tour
    price DECIMAL(10,2) NOT NULL CHECK (price > 0),        -- Precio del paquete (>0)
    start_date DATE NOT NULL,                              -- Fecha de inicio del tour
    end_date DATE NOT NULL,                                -- Fecha de término del tour
    ubigeo_code CHAR(6),                                   -- Ubicación (Ubigeo)
    driver_id BIGINT,                                         -- Conductor asignado
    state VARCHAR(1) NOT NULL DEFAULT 'A' 
        CHECK (state IN ('A','I')),                        -- Estado lógico del paquete

    -- 🔹 Restricciones
    CONSTRAINT chk_tourpackage_dates CHECK (end_date > start_date),
    CONSTRAINT fk_tourpackage_ubigeo FOREIGN KEY (ubigeo_code) REFERENCES ubigeo(code),
    CONSTRAINT fk_tourpackage_driver FOREIGN KEY (driver_id) REFERENCES driver(id)
);

-- TABLA: itinerary (Maestra)
CREATE TABLE itinerary (
    id BIGINT PRIMARY KEY IDENTITY(1,1),
    day_number INT NOT NULL CHECK (day_number > 0),
    tour_package_id BIGINT NOT NULL,
    CONSTRAINT fk_itinerary_tourpackage FOREIGN KEY (tour_package_id) REFERENCES tour_package(id)
);

-- TABLA: itinerary_detail (Maestra)
CREATE TABLE itinerary_detail (
    id BIGINT PRIMARY KEY IDENTITY(1,1),
    activity_description TEXT NOT NULL,
    start_time TIME NOT NULL,
    end_time TIME NOT NULL,
    itinerary_id BIGINT NOT NULL,
    ubigeo_code CHAR(6),
    CONSTRAINT fk_itinerarydetail_itinerary FOREIGN KEY (itinerary_id) REFERENCES itinerary(id),
    CONSTRAINT fk_itinerarydetail_ubigeo FOREIGN KEY (ubigeo_code) REFERENCES ubigeo(code)
);

-- ============================================================
-- 2. TABLAS TRANSACCIONALES
-- ============================================================

-- TABLA: booking (TRANSACCIONAL ASIGNADA)
CREATE TABLE booking (
    id BIGINT PRIMARY KEY IDENTITY(1,1),
    customer_id BIGINT NOT NULL,
    tour_package_id BIGINT NOT NULL,
    booking_date DATE NOT NULL DEFAULT GETDATE(),
    booking_type CHAR(1) NOT NULL CHECK (booking_type IN ('P','V')), -- P=Presencial, V=Virtual
    total_amount DECIMAL(10,2) NOT NULL CHECK (total_amount > 0),
    status CHAR(1) NOT NULL CHECK (status IN ('P','C','R')), -- P=Pendiente, C=Confirmada, R=Rechazada
    is_paid BIT NOT NULL DEFAULT 0,                          -- Pago rápido

    CONSTRAINT fk_booking_customer FOREIGN KEY (customer_id) REFERENCES customer(id),
    CONSTRAINT fk_booking_tourpackage FOREIGN KEY (tour_package_id) REFERENCES tour_package(id)
);

-- TABLA: payment (Transaccional)
CREATE TABLE payment (
    id BIGINT PRIMARY KEY IDENTITY(1,1),
    booking_id BIGINT UNIQUE NOT NULL,                          -- Un pago por reserva
    amount DECIMAL(10,2) NOT NULL CHECK (amount > 0),
    payment_date DATE NOT NULL DEFAULT GETDATE(),
    payment_method VARCHAR(50) NOT NULL,
    status CHAR(1) NOT NULL CHECK (status IN ('P','C','A')), -- P=Pendiente, C=Completado, A=Anulado
    CONSTRAINT fk_payment_booking FOREIGN KEY (booking_id) REFERENCES booking(id)
);

-- TABLA: booking_detail (Transaccional)
CREATE TABLE booking_detail (
    id BIGINT PRIMARY KEY IDENTITY(1,1),
    booking_id BIGINT NOT NULL,
    quantity INT NOT NULL CHECK (quantity > 0),
    unit_price DECIMAL(10,2) NOT NULL CHECK (unit_price > 0),
    service_extra TEXT NULL,
    CONSTRAINT fk_bookingdetail_booking FOREIGN KEY (booking_id) REFERENCES booking(id)
);


-- INSERTS EN UBIGEO
INSERT INTO ubigeo (code, departament, province, district) VALUES
('010101','Lima','Lima','Miraflores'),
('010102','Lima','Lima','San Isidro'),
('020101','Cusco','Cusco','Cusco'),
('020102','Cusco','Urubamba','Ollantaytambo'),
('030101','Arequipa','Arequipa','Cayma');

-- INSERTS EN DRIVER
INSERT INTO driver (first_name, last_name, license_number, phone_number, document_number) VALUES
('Juan','Perez','LIC123','987654321','12345678'),
('Maria','Lopez','LIC124','987654322','12345679'),
('Carlos','Gomez','LIC125','987654323','12345680');

-- INSERTS EN CUSTOMER
INSERT INTO customer (first_name, last_name, document_type, document_number, phone, email, birth_date, is_verified) VALUES
('Luis','Martinez','DNI','87654321','987654321','luis@mail.com','1990-05-12',1),
('Ana','Ramirez','DNI','87654322','987654322','ana@mail.com','1985-11-23',1),
('Pedro','Gonzalez','PAS','P1234567','987654323','pedro@mail.com','1995-03-05',0),
('Carla','Sanchez','CE','C1234567','987654324','carla@mail.com','2000-01-15',0);

-- INSERTS EN TOUR_PACKAGE
INSERT INTO tour_package (package_name, descripcion, price, start_date, end_date, ubigeo_code, driver_id) VALUES
('Tour Lima Full','Recorrido completo por Lima',250.00,'2025-11-01','2025-11-05','010101',1),
('Cusco Magico','Tour por Cusco y Machu Picchu',500.00,'2025-12-10','2025-12-15','020101',2),
('Ollantaytambo Express','Excursion corta a Ollantaytambo',150.00,'2025-10-30','2025-11-01','020102',3);

-- INSERTS EN ITINERARY
INSERT INTO itinerary (day_number, tour_package_id) VALUES
(1,1),(2,1),(1,2),(2,2),(1,3);

-- INSERTS EN ITINERARY_DETAIL
INSERT INTO itinerary_detail (activity_description, start_time, end_time, itinerary_id, ubigeo_code) VALUES
('Visita al Parque Kennedy','09:00','12:00',1,'010101'),
('Almuerzo en centro historico','12:30','14:00',1,'010102'),
('Tour por Plaza de Armas','15:00','18:00',2,'010101'),
('Machu Picchu tour guiado','06:00','13:00',3,'020101'),
('Valle Sagrado','14:00','18:00',3,'020102');

-- INSERTS EN BOOKING
INSERT INTO booking (customer_id, tour_package_id, booking_date, booking_type, total_amount, status, is_paid) VALUES
(1,1,'2025-10-20','P',250.00,'C',1),
(2,2,'2025-10-21','V',500.00,'P',0),
(3,3,'2025-10-22','P',150.00,'R',0),
(4,1,'2025-10-23','P',250.00,'C',1),
(1,2,'2025-10-24','V',500.00,'P',0);

-- INSERTS EN PAYMENT
INSERT INTO payment (booking_id, amount, payment_date, payment_method, status) VALUES
(1,250.00,'2025-10-20','Tarjeta','C'),
(4,250.00,'2025-10-23','Efectivo','C');

-- INSERTS EN BOOKING_DETAIL
INSERT INTO booking_detail (booking_id, quantity, unit_price, service_extra) VALUES
(1,2,125.00,'Almuerzo incluido'),
(2,1,500.00,'Tour guiado'),
(4,2,125.00,'Almuerzo incluido'),
(5,1,500.00,'Traslado aeropuerto');


SELECT * FROM customer;

-Eliminar tablas
EXEC sp_msforeachtable "ALTER TABLE ? NOCHECK CONSTRAINT ALL";
DROP TABLE IF EXISTS booking_detail;
DROP TABLE IF EXISTS payment;
DROP TABLE IF EXISTS booking;
DROP TABLE IF EXISTS itinerary_detail;
DROP TABLE IF EXISTS itinerary;
DROP TABLE IF EXISTS tour_package;
DROP TABLE IF EXISTS customer;
DROP TABLE IF EXISTS driver;
DROP TABLE IF EXISTS ubigeo;


