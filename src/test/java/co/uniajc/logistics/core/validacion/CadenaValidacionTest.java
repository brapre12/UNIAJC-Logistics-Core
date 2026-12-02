package co.uniajc.logistics.core.validacion;

import co.uniajc.logistics.core.DatosDePrueba;
import co.uniajc.logistics.core.dominio.Pedido;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Pruebas del patrón Chain of Responsibility: validadores y cadena.
 *
 * <p>Cubren los tres validadores obligatorios (stock, fraude, cobertura) y
 * la semántica de la cadena (detención ante el primer rechazo).</p>
 */
class CadenaValidacionTest {

    private CadenaValidacion cadena;

    @BeforeEach
    void configurarCadena() {
        cadena = new CadenaValidacion(
                new ValidadorDeStock(),
                new ValidadorDeFraude(DatosDePrueba.UMBRAL_FRAUDE),
                new ValidadorDeCobertura(DatosDePrueba.ZONAS_CUBIERTAS)
        );
    }

    @Test
    @DisplayName("1. Pedido con stock suficiente pasa ValidadorDeStock")
    void validadorDeStock_aceptaPedidoConStockSuficiente() {
        Pedido pedido = DatosDePrueba.pedidoValido();
        ResultadoValidacion r = new ValidadorDeStock().ejecutar(pedido);

        assertTrue(r.isValido(), "El pedido con stock suficiente debe ser aceptado");
        assertNull(r.getMotivo(), "Un resultado exitoso no debe tener motivo");
    }

    @Test
    @DisplayName("2. Pedido de alto monto por cliente sin historial es rechazado por ValidadorDeFraude")
    void validadorDeFraude_rechazaPedidoRiesgoso() {
        Pedido pedido = DatosDePrueba.pedidoRiesgosoFraude();
        ResultadoValidacion r = new ValidadorDeFraude(DatosDePrueba.UMBRAL_FRAUDE).ejecutar(pedido);

        assertFalse(r.isValido(), "El pedido riesgoso debe ser rechazado");
        assertEquals(ValidadorDeFraude.NOMBRE, r.getNombreValidador());
        assertNotNull(r.getMotivo(), "El motivo del rechazo debe estar presente");
        assertTrue(r.getMotivo().contains("umbral"), "El motivo debe mencionar el umbral de riesgo");
    }

    @Test
    @DisplayName("3. Pedido hacia zona no cubierta es rechazado por ValidadorDeCobertura")
    void validadorDeCobertura_rechazaZonaNoCubierta() {
        Pedido pedido = DatosDePrueba.pedidoSinCobertura();
        ResultadoValidacion r = new ValidadorDeCobertura(DatosDePrueba.ZONAS_CUBIERTAS).ejecutar(pedido);

        assertFalse(r.isValido(), "El pedido hacia zona no cubierta debe ser rechazado");
        assertEquals(ValidadorDeCobertura.NOMBRE, r.getNombreValidador());
        assertTrue(r.getMotivo().contains("Antártida"), "El motivo debe mencionar la zona no cubierta");
    }

    @Test
    @DisplayName("4. La cadena detiene la ejecución en el primer rechazo (stock antes que fraude)")
    void cadena_seDetieneEnPrimerRechazo() {
        // Pedido sin stock Y riesgoso: el de stock debe ejecutarse primero y detener la cadena.
        Pedido pedido = DatosDePrueba.pedidoSinStock();
        ResultadoValidacion r = cadena.validar(pedido);

        assertFalse(r.isValido(), "El pedido debe ser rechazado");
        assertEquals(ValidadorDeStock.NOMBRE, r.getNombreValidador(),
                "El rechazo debe provenir del primer validador (stock)");
    }

    @Test
    @DisplayName("5. Pedido válido pasa toda la cadena exitosamente")
    void cadena_aceptaPedidoValido() {
        Pedido pedido = DatosDePrueba.pedidoValido();
        ResultadoValidacion r = cadena.validar(pedido);

        assertTrue(r.isValido(), "El pedido válido debe pasar toda la cadena");
        assertNull(r.getMotivo());
    }

    @Test
    @DisplayName("6. La cadena permite agregar/quitar validadores en tiempo de ejecución (OCP)")
    void cadena_esConfigurableDinamicamente() {
        // Quitar el validador de cobertura debe permitir que un pedido sin cobertura pase.
        CadenaValidacion cadenaFlexible = new CadenaValidacion(
                new ValidadorDeStock(),
                new ValidadorDeFraude(DatosDePrueba.UMBRAL_FRAUDE),
                new ValidadorDeCobertura(DatosDePrueba.ZONAS_CUBIERTAS)
        );
        cadenaFlexible.quitar(ValidadorDeCobertura.class);

        Pedido pedido = DatosDePrueba.pedidoSinCobertura();
        ResultadoValidacion r = cadenaFlexible.validar(pedido);

        assertTrue(r.isValido(), "Sin el validador de cobertura, el pedido debe pasar");
        assertEquals(2, cadenaFlexible.validadores().size(),
                "La cadena debe tener ahora solo dos validadores");
    }

    @Test
    @DisplayName("7. La cadena permite reordenar validadores")
    void cadena_permiteReordenar() {
        // Reordenar poniendo fraude primero: el pedido sin stock pero con monto pequeño pasa fraude
        // y luego es rechazado por stock.
        cadena.reordenar(
                new ValidadorDeFraude(DatosDePrueba.UMBRAL_FRAUDE),
                new ValidadorDeStock(),
                new ValidadorDeCobertura(DatosDePrueba.ZONAS_CUBIERTAS)
        );
        Pedido pedido = DatosDePrueba.pedidoSinStock();
        ResultadoValidacion r = cadena.validar(pedido);

        assertFalse(r.isValido(), "El pedido debe ser rechazado");
        assertEquals(ValidadorDeStock.NOMBRE, r.getNombreValidador(),
                "El rechazo debe venir del ValidadorDeStock");
    }
}
