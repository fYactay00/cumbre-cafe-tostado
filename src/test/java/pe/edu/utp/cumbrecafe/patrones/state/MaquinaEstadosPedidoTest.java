package pe.edu.utp.cumbrecafe.patrones.state;

import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;

import pe.edu.utp.cumbrecafe.modelo.EstadoPedido;

import java.util.List;
import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static pe.edu.utp.cumbrecafe.modelo.EstadoPedido.CANCELADO;
import static pe.edu.utp.cumbrecafe.modelo.EstadoPedido.EN_PREPARACION;
import static pe.edu.utp.cumbrecafe.modelo.EstadoPedido.ENTREGADO;
import static pe.edu.utp.cumbrecafe.modelo.EstadoPedido.LISTO;
import static pe.edu.utp.cumbrecafe.modelo.EstadoPedido.PENDIENTE;

class MaquinaEstadosPedidoTest {

    private final MaquinaEstadosPedido maquina = new MaquinaEstadosPedido();

    @ParameterizedTest(name = "{0}")
    @MethodSource("reglas")
    void aplicaLasTransicionesDelEstado(EstadoPedido actual, List<EstadoPedido> permitidos) {
        assertEquals(permitidos, maquina.destinosPermitidos(actual));

        for (EstadoPedido destino : EstadoPedido.values()) {
            if (permitidos.contains(destino)) {
                assertDoesNotThrow(() -> maquina.validarTransicion(actual, destino));
            } else {
                assertThrows(IllegalArgumentException.class,
                        () -> maquina.validarTransicion(actual, destino));
            }
        }
    }

    private static Stream<Arguments> reglas() {
        return Stream.of(
                Arguments.of(PENDIENTE, List.of(EN_PREPARACION, CANCELADO)),
                Arguments.of(EN_PREPARACION, List.of(LISTO, CANCELADO)),
                Arguments.of(LISTO, List.of(ENTREGADO)),
                Arguments.of(ENTREGADO, List.of()),
                Arguments.of(CANCELADO, List.of()));
    }
}