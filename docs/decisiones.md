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