# Cumbre Café Tostado

Aplicación web para gestionar el catálogo y los pedidos de una cafetería ficticia. Proyecto final del curso Diseño de Patrones de la UTP.

## Funcionalidades

- Registrar, editar y eliminar categorías y productos. Gestionar su disponibilidad.
- Crear pedidos con varios productos y personalizar las bebidas con tamaño, leche y un extra opcional.
- Calcular subtotales y total en el servidor y registrar un pago simulado en efectivo o con tarjeta.
- Consultar el historial y el detalle de cada pedido.
- Actualizar el estado del pedido y mostrar una notificación por cada cambio válido.

## Tecnologías

Java 21, Spring Boot, Spring MVC, Spring Data JPA, MySQL, Thymeleaf, HTML, CSS, JavaScript y Maven.

## Instalación y ejecución

1. Clona este repositorio desde GitHub y abre en IntelliJ IDEA la carpeta que contiene `pom.xml`. Selecciona **JDK 21** y carga el proyecto Maven.
2. En MySQL **8.0.16 o posterior**, ejecuta [el script de instalación](sql/cumbre_cafe.sql). Crea la base `cumbre_cafe`, sus siete tablas y las opciones iniciales de bebida. Ejecuta el script una vez sobre una instalación nueva.
3. En IntelliJ, abre **Run → Edit Configurations** y selecciona o crea una configuración de tipo **Application** para `pe.edu.utp.cumbrecafe.CumbreCafeApplication`. Añade estas variables en **Environment variables**:

   | Variable | Valor |
   |---|---|
   | `DB_USER` | Tu usuario de MySQL |
   | `DB_PASSWORD` | Tu contraseña de MySQL |
   | `DB_URL` | Opcional. Por defecto usa `jdbc:mysql://localhost:3306/cumbre_cafe`. Configúrala si tu servidor usa otro host o puerto. |

4. Ejecuta `CumbreCafeApplication` y abre [http://localhost:8080/](http://localhost:8080/).

Para probar el flujo, registra una categoría y un producto, crea un pedido y actualiza su estado desde el detalle. El flujo normal es **Pendiente → En preparación → Listo → Entregado**. Se puede cancelar desde **Pendiente** o **En preparación**.

## Patrones de diseño

| Tipo | Patrón | Aplicación |
|---|---|---|
| Creacional | Factory Method | Crea un registrador de pago según el método elegido. |
| Creacional | Singleton | Comparte el nombre de la tienda y el símbolo de la moneda con las vistas. |
| Estructural | Decorator | Aplica los recargos de personalización al precio base. |
| Estructural | Facade | Coordina el cálculo, el registro del pago y el guardado transaccional del pedido. |
| Comportamiento | State | Define y valida las transiciones del pedido. |
| Comportamiento | Observer | Genera una notificación cuando cambia el estado. |

## Pruebas

Ejecuta **Maven → Lifecycle → test** en IntelliJ o, si tienes Maven instalado, ejecuta desde la raíz del proyecto:

```bash
mvn test
```

El resultado esperado es **23 pruebas sin fallos**. Las pruebas unitarias se ejecutan sin levantar MySQL.

## Documentación

- [Registro de decisiones](docs/decisiones.md)
- [Script de la base de datos](sql/cumbre_cafe.sql)