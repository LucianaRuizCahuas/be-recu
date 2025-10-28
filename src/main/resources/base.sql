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
('010103','Lima','Callao','Callao'),
('020101','Cusco','Cusco','Cusco'),
('020102','Cusco','Urubamba','Ollantaytambo'),
('030101','Arequipa','Arequipa','Cayma'),
('030102','Arequipa','Arequipa','Yanahuara'),
('040101','Piura','Piura','Piura'),
('050101','Ica','Ica','Nazca'),
('060101','Puno','Puno','Juliaca');

-- INSERTS EN DRIVER
INSERT INTO driver (first_name, last_name, license_number, phone_number, document_number) VALUES
('Juan','Perez','LIC123','987654321','12345678'),
('Maria','Lopez','LIC124','987654322','12345679'),
('Carlos','Gomez','LIC125','987654323','12345680'),
('Pedro','Vargas','LIC126','987654324','12345681'),
('Lucia','Fernandez','LIC127','987654325','12345682'),
('Andres','Ramirez','LIC128','987654326','12345683'),
('Sofia','Torres','LIC129','987654327','12345684'),
('Jorge','Paredes','LIC130','987654328','12345685'),
('Diana','Salas','LIC131','987654329','12345686'),
('Fernando','Mejia','LIC132','987654330','12345687');

-- INSERTS EN CUSTOMER
INSERT INTO customer (first_name, last_name, document_type, document_number, phone, email, birth_date, is_verified) VALUES
('Luis','Martinez','DNI','87654321','987654321','luis@mail.com','1990-05-12',1),
('Ana','Ramirez','DNI','87654322','987654322','ana@mail.com','1985-11-23',1),
('Pedro','Gonzalez','PAS','P1234567','987654323','pedro@mail.com','1995-03-05',0),
('Carla','Sanchez','CE','C1234567','987654324','carla@mail.com','2000-01-15',0),
('Mario','Diaz','DNI','87654323','987654325','mario@mail.com','1992-02-20',1),
('Julia','Cortez','DNI','87654324','987654326','julia@mail.com','1991-09-09',1),
('Andres','Flores','PAS','P9876543','987654327','andres@mail.com','1988-07-07',0),
('Paula','Medina','DNI','87654325','987654328','paula@mail.com','1999-10-10',1),
('Ricardo','Salazar','CE','C8765432','987654329','ricardo@mail.com','1987-03-12',1),
('Lucero','Jimenez','DNI','87654326','987654330','lucero@mail.com','1993-04-18',1);

-- INSERTS EN TOUR_PACKAGE
INSERT INTO tour_package (package_name, descripcion, price, start_date, end_date, ubigeo_code, driver_id) VALUES
('Tour Lima Full','Recorrido completo por Lima',250.00,'2025-11-01','2025-11-05','010101',1),
('Cusco Mágico','Tour por Cusco y Machu Picchu',500.00,'2025-12-10','2025-12-15','020101',2),
('Ollantaytambo Express','Excursión corta a Ollantaytambo',150.00,'2025-10-30','2025-11-01','020102',3),
('Arequipa Colonial','City Tour por Arequipa y alrededores',300.00,'2025-11-15','2025-11-18','030101',4),
('Nazca Aéreo','Vuelo sobre las Líneas de Nazca',400.00,'2025-12-01','2025-12-02','050101',5),
('Puno Lago Titicaca','Tour por las Islas Uros y Taquile',350.00,'2025-12-05','2025-12-07','060101',6),
('Callao Histórico','Tour marítimo y Castillo Real Felipe',180.00,'2025-11-10','2025-11-11','010103',7),
('Piura Sol y Playa','Tour por Máncora y Vichayito',600.00,'2025-11-20','2025-11-25','040101',8),
('Cusco Aventurero','Trekking por el Valle Sagrado',550.00,'2025-12-18','2025-12-23','020101',9),
('Arequipa Gastronómico','Experiencia culinaria en Arequipa',320.00,'2025-11-25','2025-11-28','030102',10);

-- INSERTS EN ITINERARY
INSERT INTO itinerary (day_number, tour_package_id) VALUES
(1,1),(2,1),
(1,2),(2,2),
(1,3),
(1,4),(2,4),
(1,5),
(1,6),
(1,7);

-- INSERTS EN ITINERARY_DETAIL
INSERT INTO itinerary_detail (activity_description, start_time, end_time, itinerary_id, ubigeo_code) VALUES
('Visita al Parque Kennedy','09:00','12:00',1,'010101'),
('Almuerzo en Centro Histórico','12:30','14:00',1,'010102'),
('Tour por Plaza de Armas','15:00','18:00',2,'010101'),
('Machu Picchu tour guiado','06:00','13:00',3,'020101'),
('Valle Sagrado de los Incas','14:00','18:00',3,'020102'),
('City Tour Arequipa','09:00','13:00',6,'030101'),
('Tour gastronómico Arequipa','14:00','17:00',7,'030102'),
('Vuelo sobre las líneas de Nazca','07:00','08:00',8,'050101'),
('Tour Lago Titicaca','08:00','16:00',9,'060101'),
('Castillo Real Felipe','09:00','12:00',10,'010103');

-- INSERTS EN BOOKING
INSERT INTO booking (customer_id, tour_package_id, booking_date, booking_type, total_amount, status, is_paid) VALUES
(1,1,'2025-10-20','P',250.00,'C',1),
(2,2,'2025-10-21','V',500.00,'P',0),
(3,3,'2025-10-22','P',150.00,'R',0),
(4,1,'2025-10-23','P',250.00,'C',1),
(1,2,'2025-10-24','V',500.00,'P',0),
(5,4,'2025-10-25','P',300.00,'C',1),
(6,5,'2025-10-26','V',400.00,'C',1),
(7,6,'2025-10-27','P',350.00,'P',0),
(8,7,'2025-10-28','V',180.00,'C',1),
(9,8,'2025-10-29','P',600.00,'P',0);

-- INSERTS EN PAYMENT
INSERT INTO payment (booking_id, amount, payment_date, payment_method, status) VALUES
(1,250.00,'2025-10-20','Tarjeta','C'),
(2,500.00,'2025-10-21','Transferencia','C'),
(4,250.00,'2025-10-23','Efectivo','C'),
(5,500.00,'2025-10-24','Tarjeta','P'),
(6,300.00,'2025-10-25','Efectivo','C'),
(7,400.00,'2025-10-26','Yape','C'),
(8,350.00,'2025-10-27','Tarjeta','P'),
(9,180.00,'2025-10-28','Efectivo','C'),
(10,600.00,'2025-10-29','Tarjeta','P'),
(3,150.00,'2025-10-22','Transferencia','A');

-- INSERTS EN BOOKING_DETAIL
INSERT INTO booking_detail (booking_id, quantity, unit_price, service_extra) VALUES
(1,2,125.00,'Almuerzo incluido'),
(2,1,500.00,'Tour guiado'),
(4,2,125.00,'Almuerzo incluido'),
(5,1,500.00,'Traslado aeropuerto'),
(6,3,100.00,'Souvenir de cortesía'),
(7,2,150.00,'Descuento por grupo'),
(8,4,87.50,'Incluye entradas'),
(9,1,350.00,'Guía personalizado'),
(10,2,300.00,'Hospedaje incluido'),
(3,1,150.00,'Tour básico');