# Registro de decisiones

## Etapa 1 · Proyecto base

- Usamos Java 21, Maven y Spring Boot 3.5.8.
- El paquete raíz es `pe.edu.utp.cumbrecafe`.
- Spring MVC atiende la ruta `/` y Thymeleaf renderiza `inicio.html`.
- Integraremos MySQL y Spring Data JPA en la etapa 2.

### Verificación local

- [x] IntelliJ cargó las dependencias de Maven.
- [x] Spring Boot arrancó en el puerto 8080.
- [x] La ruta `/` mostró «Cumbre Café Tostado».

## Etapa 2 · MySQL y persistencia

- `sql/cumbre_cafe.sql` crea las siete tablas, sus claves foráneas y ocho opciones iniciales de bebida.
- Spring Boot usa variables de entorno para las credenciales de MySQL.
- Hibernate valida el esquema con `ddl-auto=validate`.
- `Producto` referencia a `Categoria` mediante `@ManyToOne`. Las entidades de pedidos se incorporarán cuando se usen.

### Verificación local

- [x] MySQL muestra siete tablas y ocho opciones de bebida.
- [x] Spring Boot conecta con MySQL.
- [x] Hibernate valida los mapeos de `Categoria` y `Producto` al arrancar.