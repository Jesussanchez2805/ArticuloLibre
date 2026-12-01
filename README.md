# ArticuloLibre

Aplicación web sencilla inspirada en Mercado Libre construida con **Java 21**, **Spring Boot**, **Gradle**, **PostgreSQL** y frontend estático en HTML, CSS y JavaScript.

## Entidades del sistema

1. **Articulo** (`articulos`): nombre, descripción, precio, stock, envío gratis y URL de imagen.
2. **Cliente** (`clientes`): nombre, correo único, teléfono y dirección.
3. **Pedido** (`pedidos`): relaciona un `Cliente` y un `Articulo`, calcula el total automáticamente, descuenta stock al crear y lo repone si se cancela.

## Cómo conectar a PostgreSQL

1. Instala PostgreSQL y crea una base de datos llamada `articulolibre`:
   ```sql
   CREATE DATABASE articulolibre;
   ```
2. Copia el archivo `.env.example` como `.env` en la raíz del proyecto:
   ```properties
   DB_URL=jdbc:postgresql://localhost:5432/articulolibre
   DB_USER=postgres
   DB_PASSWORD=tu_password
   ```
3. Ejecuta la aplicación:
   ```bash
   ./gradlew bootRun
   ```

> **Modo rápido sin PostgreSQL (opcional):** si aún no instalaste PostgreSQL y quieres probar la interfaz primero, ejecuta:
> ```bash
> ./gradlew bootRun --args="--spring.profiles.active=local"
> ```
4. Abre en tu navegador:
   - Frontend: `http://localhost:8080`
   - Swagger UI: `http://localhost:8080/swagger-ui.html`
