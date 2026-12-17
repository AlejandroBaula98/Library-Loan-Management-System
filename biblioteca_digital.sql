-- Library Loan Management System
-- Based on the April 15, 2026 schema from the original academic project.
-- Example accounts are synthetic; the orphaned historical user ID was remapped.
-- Import into a fresh local database, not an existing production database.

CREATE DATABASE IF NOT EXISTS `biblioteca_digital`
  DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci;
USE `biblioteca_digital`;

SET SQL_MODE = "NO_AUTO_VALUE_ON_ZERO";
START TRANSACTION;
SET time_zone = "+00:00";


/*!40101 SET @OLD_CHARACTER_SET_CLIENT=@@CHARACTER_SET_CLIENT */;
/*!40101 SET @OLD_CHARACTER_SET_RESULTS=@@CHARACTER_SET_RESULTS */;
/*!40101 SET @OLD_COLLATION_CONNECTION=@@COLLATION_CONNECTION */;
/*!40101 SET NAMES utf8mb4 */;

--
-- Base de datos: `biblioteca_digital`
--

-- --------------------------------------------------------

--
-- Estructura de tabla para la tabla `libro`
--

CREATE TABLE `libro` (
  `id` int(11) NOT NULL,
  `codigo` varchar(20) DEFAULT NULL,
  `titulo` varchar(100) DEFAULT NULL,
  `autor` varchar(100) DEFAULT NULL,
  `categoria` varchar(50) DEFAULT NULL,
  `estado` varchar(20) DEFAULT 'Disponible'
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

--
-- Volcado de datos para la tabla `libro`
--

INSERT INTO `libro` (`id`, `codigo`, `titulo`, `autor`, `categoria`, `estado`) VALUES
(3, 'LIB-001', 'Cien años de soledad', 'Gabriel García Márquez', 'Literatura', 'Disponible'),
(4, 'LIB-002', 'El resplandor', 'Stephen King', 'Terror', 'Disponible'),
(5, 'LIB-003', 'Breve historia del tiempo', 'Stephen Hawking', 'Ciencia', 'Prestado'),
(6, 'LIB-004', 'Don Quijote de la Mancha', 'Miguel de Cervantes', 'Clásico', 'Disponible'),
(7, 'LIB-005', 'Harry Potter y la piedra filosofal', 'J.K. Rowling', 'Fantasía', 'Disponible'),
(8, 'LIB-006', 'El código Da Vinci', 'Dan Brown', 'Suspenso', 'Disponible'),
(9, 'LIB-007', 'Clean Code', 'Robert C. Martin', 'Tecnología', 'Disponible'),
(10, 'LIB-008', 'La ciudad y los perros', 'Mario Vargas Llosa', 'Literatura', 'Disponible'),
(11, 'LIB-009', 'It (Eso)', 'Stephen King', 'Terror', 'Disponible'),
(12, 'LIB-010', 'Design Patterns', 'Erich Gamma', 'Tecnología', 'Prestado');

-- --------------------------------------------------------

--
-- Estructura de tabla para la tabla `prestamo`
--

CREATE TABLE `prestamo` (
  `idPrestamo` int(11) NOT NULL,
  `idLibro` int(11) DEFAULT NULL,
  `idUsuario` int(11) DEFAULT NULL,
  `fechaSalida` date DEFAULT NULL,
  `fechaVencimiento` date DEFAULT NULL,
  `fechaDevolucion` date DEFAULT NULL,
  `montoMulta` decimal(10,2) DEFAULT 0.00
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

--
-- Volcado de datos para la tabla `prestamo`
--

INSERT INTO `prestamo` (`idPrestamo`, `idLibro`, `idUsuario`, `fechaSalida`, `fechaVencimiento`, `fechaDevolucion`, `montoMulta`) VALUES
(1, 3, 1, '2026-04-11', '2026-04-18', '2026-04-11', 0.00),
(6, 3, 1, '2026-04-11', '2026-04-18', '2026-04-11', 0.00),
(7, 4, 2, '2026-04-11', '2026-04-18', '2026-04-11', 0.00),
(8, 6, 1, '2026-04-01', '2026-04-09', '2026-04-11', 1000.00),
(9, 12, 2, '2026-04-11', '2026-04-18', NULL, 0.00),
(10, 5, 2, '2026-04-11', '2026-04-18', NULL, 0.00);

-- --------------------------------------------------------

--
-- Estructura de tabla para la tabla `usuarios`
--

CREATE TABLE `usuarios` (
  `id` int(11) NOT NULL,
  `nombre` varchar(100) DEFAULT NULL,
  `correo` varchar(100) DEFAULT NULL,
  `contraseña` varchar(100) DEFAULT NULL,
  `rol` varchar(50) DEFAULT NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

--
-- Volcado de datos para la tabla `usuarios`
--

INSERT INTO `usuarios` (`id`, `nombre`, `correo`, `contraseña`, `rol`) VALUES
(1, 'Demo Student 1', 'student1@example.test', 'demo123', 'ESTUDIANTE'),
(2, 'Demo Student 2', 'student2@example.test', 'demo123', 'ESTUDIANTE'),
(3, 'Demo Administrator', 'admin@example.test', 'demo123', 'ADMIN');

--
-- Índices para tablas volcadas
--

--
-- Indices de la tabla `libro`
--
ALTER TABLE `libro`
  ADD PRIMARY KEY (`id`),
  ADD UNIQUE KEY `codigo` (`codigo`);

--
-- Indices de la tabla `prestamo`
--
ALTER TABLE `prestamo`
  ADD PRIMARY KEY (`idPrestamo`),
  ADD KEY `fk_libro_prestamo` (`idLibro`);

--
-- Indices de la tabla `usuarios`
--
ALTER TABLE `usuarios`
  ADD PRIMARY KEY (`id`);

--
-- AUTO_INCREMENT de las tablas volcadas
--

--
-- AUTO_INCREMENT de la tabla `libro`
--
ALTER TABLE `libro`
  MODIFY `id` int(11) NOT NULL AUTO_INCREMENT, AUTO_INCREMENT=13;

--
-- AUTO_INCREMENT de la tabla `prestamo`
--
ALTER TABLE `prestamo`
  MODIFY `idPrestamo` int(11) NOT NULL AUTO_INCREMENT, AUTO_INCREMENT=11;

--
-- AUTO_INCREMENT de la tabla `usuarios`
--
ALTER TABLE `usuarios`
  MODIFY `id` int(11) NOT NULL AUTO_INCREMENT, AUTO_INCREMENT=4;

--
-- Restricciones para tablas volcadas
--

--
-- Filtros para la tabla `prestamo`
--
ALTER TABLE `prestamo`
  ADD CONSTRAINT `fk_libro_prestamo` FOREIGN KEY (`idLibro`) REFERENCES `libro` (`id`) ON DELETE CASCADE ON UPDATE CASCADE;
COMMIT;

/*!40101 SET CHARACTER_SET_CLIENT=@OLD_CHARACTER_SET_CLIENT */;
/*!40101 SET CHARACTER_SET_RESULTS=@OLD_CHARACTER_SET_RESULTS */;
/*!40101 SET COLLATION_CONNECTION=@OLD_COLLATION_CONNECTION */;
