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

## Etapa 3 · Catálogo

- Categorías y productos se pueden listar, registrar, editar, eliminar y cambiar de disponibilidad desde la web.
- El listado de productos distingue entre un producto agotado y uno cuya categoría está inactiva.
- MySQL protege las categorías con productos asociados y los productos con historial de pedidos. El bloqueo de productos se verificará cuando podamos registrar pedidos.

### Verificación local

- [x] Se probaron el registro, la edición, la disponibilidad y la eliminación en ambos listados.
- [x] La aplicación muestra un aviso al intentar eliminar una categoría con productos asociados.
- [x] Se puede volver al inicio desde los listados de categorías y productos.

## Etapa 4 · Pedidos y Decorator

- El formulario permite agregar y quitar líneas mediante Spring MVC.
- El servidor consulta precios y recargos en MySQL, valida la disponibilidad y calcula los subtotales y el total.
- Decorator aplica un recargo por cada opción elegida. Las bebidas requieren tamaño y leche, y admiten un extra opcional.
- En esta etapa, el formulario muestra el resumen. El pedido y el pago se guardarán juntos en la etapa 5.

### Verificación local

- [x] Pasaron las 3 pruebas de Decorator y las 7 pruebas de cálculo y validación de líneas.
- [x] El formulario calculó un pedido con varias líneas y actualizó el total después de quitar una.
- [x] Una bebida sin tamaño mostró un error que identifica la línea.

## Etapa 5 · Pago simulado e historial

- Factory Method crea el registrador de pago en efectivo o con tarjeta.
- El servidor recalcula los importes al guardar. El pedido, sus detalles y el pago se guardan en una sola transacción.
- El historial muestra los pedidos del más reciente al más antiguo. El detalle muestra las personalizaciones, el método de pago y los importes guardados.

### Verificación local

- [x] Pasaron las dos pruebas de Factory Method.
- [x] Se registraron pedidos en efectivo y con tarjeta en estado Pendiente.
- [x] El historial y el detalle muestran los pedidos guardados.
- [x] Cambiar el precio del catálogo conserva el importe del pedido anterior.
- [x] El catálogo bloquea la eliminación de un producto que figura en un pedido.

## Etapa 6 · Estados y notificaciones

- State define las transiciones permitidas. El servidor valida cada cambio y el detalle muestra los destinos válidos.
- Observer publica el cambio y guarda una notificación con el estado anterior, el nuevo y la fecha.
- La actualización y la notificación se guardan en la misma transacción. El detalle muestra las notificaciones de la más reciente a la más antigua.

### Verificación local

- [x] Las pruebas de State cubren los 25 pares posibles de estados.
- [x] Las pruebas de Observer verifican la entrega a los suscriptores y los datos de la notificación.
- [x] El detalle muestra una notificación por cada cambio y las conserva al recargar.
- [x] El formulario de cambio desaparece al llegar a Entregado.

## Etapa 7 · Diseño y verificación final

- Las vistas comparten un menú fijo y un único archivo CSS con la paleta del proyecto, Fraunces y DM Sans.
- La instalación se probó en una base MySQL separada, creada con el script del proyecto.

### Verificación local

- [ ] El script crea siete tablas y ocho opciones de bebida en una base limpia.
- [ ] Maven ejecuta las 19 pruebas unitarias sin fallos.
- [ ] Se probó el flujo completo desde el catálogo hasta el pago, el historial y las notificaciones.
- [ ] El historial conserva los importes originales y MySQL protege los productos referenciados.

### Ajustes posteriores a la verificación

- La página de inicio da acceso directo a Nuevo pedido, Historial y Catálogo.
- Los listados distinguen las acciones principales y secundarias. El detalle resalta el estado del pedido.
- En Nuevo pedido, la personalización solo aparece para bebidas. El tamaño inicial es Pequeño y la leche inicial es Entera. El extra es opcional.
- El borrador se guarda en `sessionStorage`. Se recupera al volver al formulario en la misma pestaña y se borra tras guardar el pedido correctamente en MySQL.

### Verificación de los ajustes

- [x] Se comprobó la navegación, la legibilidad de los botones y el estado destacado.
- [x] Se comprobó que cambiar a un producto que no es bebida oculta y limpia la personalización.
- [x] Se recuperó un borrador con varias líneas y se verificó que desaparezca después de guardar.

## Ampliación de patrones para la rúbrica

| Tipo | Patrones | Uso en la aplicación |
|---|---|---|
| Creacional | Factory Method y Singleton | Creación de registradores de pago y configuración compartida de la tienda. |
| Estructural | Decorator y Facade | Recargos de bebidas y registro de pedidos mediante una sola operación. |
| Comportamiento | State y Observer | Validación de transiciones y registro de notificaciones. |

- `ConfiguracionTienda` usa un constructor privado y una instancia estática. Las vistas leen de ella el nombre de la cafetería y el símbolo de la moneda.
- `PedidoFacade.registrar` coordina el cálculo, la creación del pago y el guardado del pedido, sus detalles y el pago en una sola transacción.

### Verificación

- [ ] Maven ejecuta 23 pruebas sin fallos.
- [ ] Se registró un pedido con tarjeta y el detalle mostró el método y el total correctos.
- [ ] Al volver a Nuevo pedido tras guardar, el borrador quedó vacío.