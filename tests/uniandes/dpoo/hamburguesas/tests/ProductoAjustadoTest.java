package uniandes.dpoo.hamburguesas.tests;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import uniandes.dpoo.hamburguesas.mundo.Ingrediente;
import uniandes.dpoo.hamburguesas.mundo.ProductoAjustado;
import uniandes.dpoo.hamburguesas.mundo.ProductoMenu;

public class ProductoAjustadoTest
{
    private ProductoMenu hamburguesa;
    private Ingrediente tocineta;
    private Ingrediente lechuga;
    private Ingrediente queso;

    private ProductoAjustado sinAjustes;
    private ProductoAjustado soloEliminado;
    private ProductoAjustado soloAgregado;
    private ProductoAjustado variosAgregados;
    private ProductoAjustado conAgregadoYEliminado;

    @BeforeEach
    void setUp() throws Exception
    {
        hamburguesa = new ProductoMenu("hamburguesa", 15000);
        tocineta = new Ingrediente("tocineta", 2500);
        lechuga = new Ingrediente("lechuga", 500);
        queso = new Ingrediente("queso", 1000);

        sinAjustes = new ProductoAjustado(hamburguesa);

        soloEliminado = new ProductoAjustado(hamburguesa);
        soloEliminado.eliminarIngrediente(lechuga);

        soloAgregado = new ProductoAjustado(hamburguesa);
        soloAgregado.agregarIngrediente(tocineta);

        variosAgregados = new ProductoAjustado(hamburguesa);
        variosAgregados.agregarIngrediente(tocineta);
        variosAgregados.agregarIngrediente(queso);

        conAgregadoYEliminado = new ProductoAjustado(hamburguesa);
        conAgregadoYEliminado.agregarIngrediente(tocineta);
        conAgregadoYEliminado.eliminarIngrediente(lechuga);
    }

    @AfterEach
    void tearDown() throws Exception
    {
    }

    @Test
    void testGetNombre()
    {
        assertEquals("hamburguesa", sinAjustes.getNombre(), "El nombre debe ser el del producto base.");
        assertEquals("hamburguesa", conAgregadoYEliminado.getNombre(), "Los ajustes no deben cambiar el nombre.");
    }

    @Test
    void testAgregarIngrediente()
    {
        ProductoAjustado agregadoTest = new ProductoAjustado(hamburguesa);

        List<Ingrediente> listaAgregadoTest = agregadoTest.agregarIngrediente(tocineta);
        assertEquals(1, listaAgregadoTest.size(), "La lista de agregados debe tener un ingrediente.");
        assertTrue(listaAgregadoTest.contains(tocineta), "La lista de agregados debe contener la tocineta.");

        listaAgregadoTest = agregadoTest.agregarIngrediente(tocineta);
        assertEquals(2, listaAgregadoTest.size(), "El mismo ingrediente se puede agregar más de una vez.");
        assertEquals(20000, agregadoTest.getPrecio(), "El precio debe sumar la tocineta dos veces.");
    }

    @Test
    void testEliminarIngrediente()
    {
        ProductoAjustado eliminadoTest = new ProductoAjustado(hamburguesa);

        List<Ingrediente> listaEliminadoTest = eliminadoTest.eliminarIngrediente(lechuga);
        assertEquals(1, listaEliminadoTest.size(), "La lista de eliminados debe tener un ingrediente.");
        assertTrue(listaEliminadoTest.contains(lechuga), "La lista de eliminados debe contener la lechuga.");
        assertEquals(15000, eliminadoTest.getPrecio(), "Eliminar un ingrediente no debe cambiar el precio.");
    }

    @Test
    void testGetPrecioSinAjustes()
    {
        assertEquals(15000, sinAjustes.getPrecio(), "Sin ajustes el precio debe ser el del producto base.");
    }

    @Test
    void testGetPrecioSoloEliminado()
    {
        assertEquals(15000, soloEliminado.getPrecio(), "Eliminar un ingrediente no debe bajar el precio.");
    }

    @Test
    void testGetPrecioSoloAgregado()
    {
        assertEquals(17500, soloAgregado.getPrecio(), "El precio debe sumar la tocineta.");
    }

    @Test
    void testGetPrecioVariosAgregados()
    {
        assertEquals(18500, variosAgregados.getPrecio(), "El precio debe sumar tocineta y queso.");
    }

    @Test
    void testGetPrecioConAgregadoYEliminado()
    {
        assertEquals(17500, conAgregadoYEliminado.getPrecio(), "Solo el agregado debe afectar el precio.");
    }

    @Test
    void testGenerarTextoFacturaSinAjustes()
    {
        String esperado = "hamburguesa\n"
                        + "            15000\n"
                        + "            15000\n";
        assertEquals(esperado, sinAjustes.generarTextoFactura(), "La factura sin ajustes no es la esperada.");
    }

    @Test
    void testGenerarTextoFacturaSoloEliminado()
    {
        String esperado = "hamburguesa\n"
                        + "            15000\n"
                        + "    -lechuga\n"
                        + "            15000\n";
        assertEquals(esperado, soloEliminado.generarTextoFactura(), "La factura con un eliminado no es la esperada.");
    }

    @Test
    void testGenerarTextoFacturaSoloAgregado()
    {
        String esperado = "hamburguesa\n"
                        + "            15000\n"
                        + "    +tocineta                2500\n"
                        + "            17500\n";
        assertEquals(esperado, soloAgregado.generarTextoFactura(), "La factura con un agregado no es la esperada.");
    }

    @Test
    void testGenerarTextoFacturaVariosAgregados()
    {
        String esperado = "hamburguesa\n"
                        + "            15000\n"
                        + "    +tocineta                2500\n"
                        + "    +queso                1000\n"
                        + "            18500\n";
        assertEquals(esperado, variosAgregados.generarTextoFactura(), "La factura con varios agregados no es la esperada.");
    }

    @Test
    void testGenerarTextoFacturaConAgregadoYEliminado()
    {
        String esperado = "hamburguesa\n"
                        + "            15000\n"
                        + "    +tocineta                2500\n"
                        + "    -lechuga\n"
                        + "            17500\n";
        assertEquals(esperado, conAgregadoYEliminado.generarTextoFactura(), "La factura con agregado y eliminado no es la esperada.");
    }
}