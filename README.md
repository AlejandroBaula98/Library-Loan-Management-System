# Clothing Store Management Database

An academic relational database project developed in Microsoft SQL Server using Transact-SQL (T-SQL). It models a clothing retailer's product catalog, branch-level inventory, customers, suppliers, purchases, and sales.

Developed as a team project for the **SC-404 — Fundamentals of Relational Database Design** course at Universidad Fidélitas, Costa Rica. The original database design, SQL logic, and Spanish identifiers are preserved.

## Technologies and Concepts

- Microsoft SQL Server and Transact-SQL (T-SQL)
- SQL Server Management Studio (SSMS)
- Relational database design and referential integrity
- Primary keys, foreign keys, unique and check constraints
- Views, stored procedures, triggers, and aggregate queries
- Input validation and exception handling

## Features

| Module | Implementation |
| --- | --- |
| Product catalog | Clothing products organized by brand, category, season, size, color, and price. |
| Inventory | Tracks the stock of each product at individual branches. |
| Customers and suppliers | Stores customer and supplier records and associates them with transactions. |
| Purchases and sales | Separates transaction headers from line items, including quantities, unit prices, and subtotals. |
| Triggers | Adjusts existing inventory records when purchase or sale details are inserted and recalculates transaction totals after changes to detail records. |
| Views | Joins transaction, customer, supplier, branch, and product information for reporting. |
| Stored procedures | Registers and updates selected records, consults branch inventory, and generates sales reports by date range. |
| Analytics | Includes example queries for sales counts, revenue, and product price statistics. |

## Database Overview

| Object | Count |
| --- | ---: |
| Tables | 12 |
| Views | 5 |
| Triggers | 4 |
| Stored procedures | 10 |
| Initial sample records | 600 |

The script contains 50 initial records per table. The database is named `DB_TIENDA_ROPA`.

### Tables

- Catalog: `Producto`, `Marca`, `Categoria`, `Temporada`
- Branches and stock: `Sucursal`, `Inventario`
- Business contacts: `Cliente`, `Proveedor`
- Sales: `Venta`, `DetalleVenta`
- Purchases: `Compra`, `DetalleCompra`

### Views

- `vw_Ventas_Clientes`
- `vw_Ventas_Sucursales`
- `vw_DetalleVentas_Productos`
- `vw_Compras_Proveedores`
- `vw_DetalleCompras_Productos`

### Stored Procedures

| Purpose | Procedures |
| --- | --- |
| Customer management | `sp_InsertarCliente`, `sp_ActualizarCliente` |
| Product management | `sp_InsertarProducto`, `sp_ActualizarPrecioProducto` |
| Sales | `sp_RegistrarVenta`, `sp_RegistrarDetalleVenta` |
| Purchases | `sp_RegistrarCompra`, `sp_RegistrarDetalleCompra` |
| Reporting | `sp_ConsultarInventarioSucursal`, `sp_ReporteVentasPorRangoFecha` |

## Project Structure

```text
Clothing-Store-Management-Database/
├── TiendaDeRopa.sql
└── README.md
```

## Getting Started

### Requirements

- Microsoft SQL Server (a local development instance, such as Developer or Express).
- SQL Server Management Studio (SSMS), or another SQL Server client that supports T-SQL batches separated by `GO`.
- Permission to create a database on the selected instance.

This is a SQL Server project, not a MySQL, MariaDB, or phpMyAdmin project.

### 1. Download the project

Select **Code → Download ZIP** on GitHub and extract the archive, or clone the repository.

### 2. Connect to SQL Server

Open SSMS and connect to your local SQL Server instance. Open `TiendaDeRopa.sql` using **File → Open → File**.

### 3. Execute the SQL script

Use a fresh development environment where `DB_TIENDA_ROPA` does not already exist. Select **Execute** in SSMS (or press F5) to run the complete script.

The file creates the database, defines its tables and constraints, inserts the sample records, creates views, triggers and stored procedures, and runs example queries.

Refresh the **Databases** node in Object Explorer to locate the new database.

**Important:** The script is not idempotent. Running it repeatedly against an existing database may produce errors or duplicate sample records. If the database already exists, use a separate test database by changing the database name in a local copy of the script. Do not delete an existing database that contains valuable data.

### 4. Explore the database

After successful execution, open a new query window and try these read-only examples:

```sql
USE DB_TIENDA_ROPA;
GO

SELECT COUNT(*) AS TotalVentas,
       SUM(Total) AS MontoTotalVentas
FROM Venta;

SELECT COUNT(*) AS TotalProductos
FROM Producto;

SELECT TOP (10) *
FROM vw_Ventas_Clientes;

EXEC sp_ConsultarInventarioSucursal
    @IdSucursal = 1;

EXEC sp_ReporteVentasPorRangoFecha
    @FechaInicio = '20240101',
    @FechaFin = '20261231';
```

## Testing and Validation

The published SQL script was successfully executed in Microsoft SQL Server using SSMS on December 17, 2026.

A fresh test database named `DB_TIENDA_ROPA_TEST` was used to avoid conflicts with an existing database. Only the database name was changed locally for testing; the SQL implementation remained unchanged.

| Test | Expected Result | Actual Result | Status |
| --- | --- | --- | --- |
| SQL script execution | No execution errors | Successful | Passed |
| Sales count | 50 | 50 | Passed |
| Total sales amount | 6,025,170 | 6,025,170 | Passed |
| Product count | 50 | 50 | Passed |
| Customer sales view | Returns sales records | Successful | Passed |
| Branch inventory procedure | Returns inventory records | Successful | Passed |

These tests confirm successful database initialization, sample data insertion, selected queries, and the tested view and stored procedure.

Individual behavioral and edge-case testing of all triggers and stored procedures remains outside the scope of this validation.

## Publication and Data Privacy

- The original schema, constraints, queries, views, triggers, and stored procedure definitions remain unchanged.
- Customer identities, supplier names, and contact information in the customer, supplier, and branch sample records have been replaced with synthetic demonstration values for public distribution.
- Record counts, generated identifiers, relationships, catalog data, and transaction amounts are preserved.
- The published SQL file was checked against the original script: all bytes outside the three modified seed-data value blocks match exactly.
- All 600 initial records and their foreign-key relationships were additionally validated using a temporary SQLite-compatible adaptation of the table definitions and inserts.

## Limitations

- This is an academic database demonstration, not a production retail system.
- The seed inserts precede trigger creation. The original sample stock and transaction history are therefore not fully reconciled; some transaction headers lack details.
- The inventory triggers handle inserts against existing matching inventory rows. Additional handling for missing rows, multi-row operations, updates, and deletes is needed for a complete stock-management workflow.
- The original total-calculation triggers and transaction procedures would require additional edge-case and concurrency testing before production use.

## Academic Context

The project demonstrates relational data modeling, SQL programming, integrity constraints, database automation, and operational reporting for a retail business scenario.


