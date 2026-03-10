# LiterAlura

Aplicación de consola en Java con Spring Boot que consulta libros desde la API de Gutendex y guarda información de libros/autores en SQLite.

## Autor
Hugo Ramirez

## Tecnologías
- Java 17
- Spring Boot
- Spring Data JPA
- SQLite
- Jackson

## ¿Qué hace?
- Busca libros por título en Gutendex.
- Guarda el primer resultado (libro + primer autor).
- Lista libros guardados.
- Lista libros por idioma.
- Lista autores.
- Lista autores vivos en un año dado.
- Muestra cantidad de libros por idioma (en/es).

## Base de datos
- Archivo local: `literalura.db`
- Configuración: `src/main/resources/application.properties`

## Cómo usar
1. Compilar:
   ```bash
   mvn -DskipTests compile
   ```
2. Ejecutar:
   ```bash
   java -jar target/literalura-1.0-SNAPSHOT.jar
   ```
3. Usar el menú en consola.

## Notas
- Requiere conexión a internet para consultar Gutendex.
- Si el libro ya existe, no se duplica en la base.
