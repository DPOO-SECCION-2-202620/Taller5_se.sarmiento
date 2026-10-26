package uniandes.dpoo.hamburguesas.tests;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.io.File;
import java.io.FileNotFoundException;
import java.io.IOException;
import java.nio.file.Files;
import java.util.ArrayList;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import uniandes.dpoo.hamburguesas.mundo.Combo;
import uniandes.dpoo.hamburguesas.mundo.Ingrediente;
import uniandes.dpoo.hamburguesas.mundo.Pedido;
import uniandes.dpoo.hamburguesas.mundo.ProductoAjustado;
import uniandes.dpoo.hamburguesas.mundo.ProductoMenu;

public class PedidoTest
{
    private ProductoMenu hamburguesa;
    private ProductoMenu papas;
    private ProductoMenu gaseosa;
    private Ingrediente tocineta;
    private Ingrediente lechuga;

    private Combo comboClasico;
    private ProductoAjustado hamburguesaAjustado;

    private Pedido pedidoVacio;
    private Pedido pedidoUnProducto;
    private Pedido pedidoVarios;
    private Pedido pedidoConCombo;
    private Pedido pedidoMixto;
    
    private ArrayList<ProductoMenu> itemsClasico;

    @TempDir
    File carpetaTemporal;

    @BeforeEach
    void setUp() throws Exception
    {
        hamburguesa = new ProductoMenu("hamburguesa", 24000);
        papas = new ProductoMenu("papas", 5500);
        gaseosa = new ProductoMenu("gaseosa", 5000);
        tocineta = new Ingrediente("tocineta", 2500);
        lechuga = new Ingrediente("lechuga", 500);

        itemsClasico = new ArrayList<ProductoMenu>();
        itemsClasico.add(hamburguesa);
        itemsClasico.add(papas);
        itemsClasico.add(gaseosa);
        comboClasico = new Combo("Combo Clasico", 0.1, itemsClasico);

        hamburguesaAjustado = new ProductoAjustado(hamburguesa);
        hamburguesaAjustado.agregarIngrediente(tocineta);
        hamburguesaAjustado.eliminarIngrediente(lechuga);

        pedidoVacio = new Pedido("Juan Perez", "Calle 123");

        pedidoUnProducto = new Pedido("Juan Perez", "Calle 123");
        pedidoUnProducto.agregarProducto(hamburguesa);

        pedidoVarios = new Pedido("Juan Perez", "Calle 123");
        pedidoVarios.agregarProducto(hamburguesa);
        pedidoVarios.agregarProducto(papas);
        pedidoVarios.agregarProducto(gaseosa);

        pedidoConCombo = new Pedido("Juan Perez", "Calle 123");
        pedidoConCombo.agregarProducto(comboClasico);

        pedidoMixto = new Pedido("Juan Perez", "Calle 123");
        pedidoMixto.agregarProducto(hamburguesa);
        pedidoMixto.agregarProducto(comboClasico);
        pedidoMixto.agregarProducto(hamburguesaAjustado);
    }

    @AfterEach
    void tearDown() throws Exception
    {
    }

    @Test
    void testGetIdPedido()
    {
        Pedido primero = new Pedido("Ana", "Carrera 7");
        Pedido segundo = new Pedido("Luis", "Calle 45");
        Pedido tercero = new Pedido("Marta", "Avenida 68");

        assertEquals(primero.getIdPedido() + 1, segundo.getIdPedido(), "El identificador debe aumentar en 1 con cada pedido nuevo.");
        assertEquals(segundo.getIdPedido() + 1, tercero.getIdPedido(), "El identificador debe aumentar en 1 con cada pedido nuevo.");
    }

    @Test
    void testIdPedidoEsUnico()
    {
        assertEquals(pedidoVacio.getIdPedido() + 1, pedidoUnProducto.getIdPedido(), "Los pedidos creados en secuencia deben tener identificadores consecutivos.");
        assertEquals(pedidoUnProducto.getIdPedido() + 1, pedidoVarios.getIdPedido(), "Los pedidos creados en secuencia deben tener identificadores consecutivos.");
    }

    @Test
    void testGetNombreCliente()
    {
        assertEquals("Juan Perez", pedidoVacio.getNombreCliente(), "El nombre del cliente no es el esperado.");
    }

    @Test
    void testAgregarProducto()
    {
        assertEquals(0, pedidoVacio.getPrecioTotalPedido(), "Un pedido sin productos debe costar 0.");

        pedidoVacio.agregarProducto(hamburguesa);
        assertEquals(28560, pedidoVacio.getPrecioTotalPedido(), "El pedido debe incluir el precio del producto agregado.");

        pedidoVacio.agregarProducto(papas);
        assertEquals(35105, pedidoVacio.getPrecioTotalPedido(), "El pedido debe sumar el precio del segundo producto.");
    }

    @Test
    void testAgregarProductoRepetido()
    {
        pedidoUnProducto.agregarProducto(hamburguesa);

        assertEquals(57120, pedidoUnProducto.getPrecioTotalPedido(), "Un producto repetido debe contarse cada vez que se agrega.");
    }

    @Test
    void testGetPrecioTotalPedidoVacio()
    {
        assertEquals(0, pedidoVacio.getPrecioTotalPedido(), "Un pedido vacío debe costar 0.");
    }

    @Test
    void testGetPrecioTotalPedidoUnProducto()
    {
        assertEquals(28560, pedidoUnProducto.getPrecioTotalPedido(), "El precio total debe ser el neto más el 19% de IVA.");
    }

    @Test
    void testGetPrecioTotalPedidoVarios()
    {
        assertEquals(41055, pedidoVarios.getPrecioTotalPedido(), "El precio total de varios productos no es el esperado.");
    }

    @Test
    void testGetPrecioTotalPedidoConCombo()
    {
        assertEquals(36949, pedidoConCombo.getPrecioTotalPedido(), "El IVA con decimal (5899.5) debe quedar como el entero 5899.");
    }

    @Test
    void testGetPrecioTotalPedidoMixto()
    {
        assertEquals(97044, pedidoMixto.getPrecioTotalPedido(), "El precio total con productos, combos y ajustados no es el esperado.");
    }

    @Test
    void testGenerarTextoFacturaVacio()
    {
        String esperado = "Cliente: Juan Perez\n"
                        + "Dirección: Calle 123\n"
                        + "----------------\n"
                        + "----------------\n"
                        + "Precio Neto:  0\n"
                        + "IVA:          0\n"
                        + "Precio Total: 0\n";
        assertEquals(esperado, pedidoVacio.generarTextoFactura(), "La factura del pedido vacío no es la esperada.");
    }

    @Test
    void testGenerarTextoFacturaUnProducto()
    {
        String esperado = "Cliente: Juan Perez\n"
                        + "Dirección: Calle 123\n"
                        + "----------------\n"
                        + "hamburguesa\n"
                        + "            24000\n"
                        + "----------------\n"
                        + "Precio Neto:  24000\n"
                        + "IVA:          4560\n"
                        + "Precio Total: 28560\n";
        assertEquals(esperado, pedidoUnProducto.generarTextoFactura(), "La factura del pedido con un producto no es la esperada.");
    }

    @Test
    void testGenerarTextoFacturaVarios()
    {
        String esperado = "Cliente: Juan Perez\n"
                        + "Dirección: Calle 123\n"
                        + "----------------\n"
                        + "hamburguesa\n"
                        + "            24000\n"
                        + "papas\n"
                        + "            5500\n"
                        + "gaseosa\n"
                        + "            5000\n"
                        + "----------------\n"
                        + "Precio Neto:  34500\n"
                        + "IVA:          6555\n"
                        + "Precio Total: 41055\n";
        assertEquals(esperado, pedidoVarios.generarTextoFactura(), "La factura del pedido con varios productos no es la esperada.");
    }

    @Test
    void testGenerarTextoFacturaConCombo()
    {
        String esperado = "Cliente: Juan Perez\n"
                        + "Dirección: Calle 123\n"
                        + "----------------\n"
                        + "Combo Combo Clasico\n"
                        + " Descuento: 0.1\n"
                        + "            31050\n"
                        + "----------------\n"
                        + "Precio Neto:  31050\n"
                        + "IVA:          5899\n"
                        + "Precio Total: 36949\n";
        assertEquals(esperado, pedidoConCombo.generarTextoFactura(), "La factura del pedido con un combo no es la esperada.");
    }

    @Test
    void testGenerarTextoFacturaMixto()
    {
        String esperado = "Cliente: Juan Perez\n"
                        + "Dirección: Calle 123\n"
                        + "----------------\n"
                        + hamburguesa.generarTextoFactura()
                        + comboClasico.generarTextoFactura()
                        + hamburguesaAjustado.generarTextoFactura()
                        + "----------------\n"
                        + "Precio Neto:  81550\n"
                        + "IVA:          15494\n"
                        + "Precio Total: 97044\n";
        assertEquals(esperado, pedidoMixto.generarTextoFactura(), "La factura del pedido con productos, combos y ajustados no es la esperada.");
    }

    @Test
    void testGuardarFactura() throws IOException
    {
        File archivo = new File(carpetaTemporal, "factura.txt");

        pedidoVarios.guardarFactura(archivo);

        assertEquals(true, archivo.exists(), "El archivo de la factura debe haberse creado.");
        String contenido = new String(Files.readAllBytes(archivo.toPath()));
        assertEquals(pedidoVarios.generarTextoFactura(), contenido, "El archivo debe contener exactamente el texto de la factura.");
    }

    @Test
    void testGuardarFacturaVacia() throws IOException
    {
        File archivo = new File(carpetaTemporal, "facturaVacia.txt");

        pedidoVacio.guardarFactura(archivo);

        String contenido = new String(Files.readAllBytes(archivo.toPath()));
        assertEquals(pedidoVacio.generarTextoFactura(), contenido, "El archivo de un pedido vacío debe contener la factura vacía.");
    }

    @Test
    void testGuardarFacturaSobrescribeArchivoExistente() throws IOException
    {
        File archivo = new File(carpetaTemporal, "existente.txt");
        Files.write(archivo.toPath(), "contenido anterior que debe desaparecer, muy largo para ser reemplazado".getBytes());

        pedidoUnProducto.guardarFactura(archivo);

        String contenido = new String(Files.readAllBytes(archivo.toPath()));
        assertEquals(pedidoUnProducto.generarTextoFactura(), contenido, "El archivo existente debe reemplazarse por la nueva factura.");
    }

    @Test
    void testGuardarFacturaArchivoInvalido()
    {
        File archivoInvalido = new File(carpetaTemporal, "noexiste/factura.txt");

        assertThrows(FileNotFoundException.class, () -> pedidoVarios.guardarFactura(archivoInvalido), "Debe lanzarse FileNotFoundException si no se puede crear el archivo.");
    }
}