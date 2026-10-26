package uniandes.dpoo.hamburguesas.tests;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.File;
import java.io.FileNotFoundException;
import java.io.IOException;
import java.nio.file.Files;
import java.util.ArrayList;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import uniandes.dpoo.hamburguesas.excepciones.IngredienteRepetidoException;
import uniandes.dpoo.hamburguesas.excepciones.NoHayPedidoEnCursoException;
import uniandes.dpoo.hamburguesas.excepciones.ProductoFaltanteException;
import uniandes.dpoo.hamburguesas.excepciones.ProductoRepetidoException;
import uniandes.dpoo.hamburguesas.excepciones.YaHayUnPedidoEnCursoException;
import uniandes.dpoo.hamburguesas.mundo.Combo;
import uniandes.dpoo.hamburguesas.mundo.Pedido;
import uniandes.dpoo.hamburguesas.mundo.ProductoMenu;
import uniandes.dpoo.hamburguesas.mundo.Restaurante;

public class RestauranteTest
{
    private Restaurante restaurante;

    private ProductoMenu hamburguesa;
    private ProductoMenu papas;

    private File archivoIngredientes;
    private File archivoMenu;
    private File archivoCombos;

    private File carpetaFacturas;
    private boolean carpetaFacturasCreada;
    private ArrayList<File> facturasCreadas;

    @TempDir
    File carpetaTemporal;

    @BeforeEach
    void setUp() throws Exception
    {
        restaurante = new Restaurante();

        hamburguesa = new ProductoMenu("hamburguesa", 14000);
        papas = new ProductoMenu("papas", 5500);

        archivoIngredientes = crearArchivo("ingredientes.txt", "lechuga;1000\ntomate;1000\nqueso mozzarella;2500\n");
        archivoMenu = crearArchivo("menu.txt", "hamburguesa;14000\npapas;5500\ngaseosa;5000\n");
        archivoCombos = crearArchivo("combos.txt", "combo clasico;10%;hamburguesa;papas;gaseosa\ncombo sencillo;20%;hamburguesa;gaseosa\n");

        carpetaFacturas = new File("./facturas/");
        carpetaFacturasCreada = !carpetaFacturas.exists();
        carpetaFacturas.mkdirs();
        facturasCreadas = new ArrayList<File>();
    }

    @AfterEach
    void tearDown() throws Exception
    {
        for(File factura : facturasCreadas)
        {
            factura.delete();
        }
        if(carpetaFacturasCreada)
        {
            carpetaFacturas.delete();
        }
    }

    private File crearArchivo(String nombre, String contenido) throws IOException
    {
        File archivo = new File(carpetaTemporal, nombre);
        Files.write(archivo.toPath(), contenido.getBytes());
        return archivo;
    }

    private File archivoFacturaDe(Pedido pedido)
    {
        File archivo = new File("./facturas/factura_" + pedido.getIdPedido() + ".txt");
        facturasCreadas.add(archivo);
        return archivo;
    }

    private String leerArchivo(File archivo) throws IOException
    {
        return new String(Files.readAllBytes(archivo.toPath()));
    }

    private Combo buscarCombo(String nombre)
    {
        for(Combo combo : restaurante.getMenuCombos())
        {
            if(combo.getNombre().equals(nombre))
            {
                return combo;
            }
        }
        return null;
    }

    @Test
    void testRestauranteNuevoEstaVacio()
    {
        assertNull(restaurante.getPedidoEnCurso(), "Un restaurante nuevo no debe tener pedido en curso.");
        assertEquals(0, restaurante.getPedidos().size(), "Un restaurante nuevo no debe tener pedidos cerrados.");
        assertEquals(0, restaurante.getIngredientes().size(), "Un restaurante nuevo no debe tener ingredientes.");
        assertEquals(0, restaurante.getMenuBase().size(), "Un restaurante nuevo no debe tener productos en el menú.");
        assertEquals(0, restaurante.getMenuCombos().size(), "Un restaurante nuevo no debe tener combos.");
    }

    @Test
    void testIniciarPedido() throws Exception
    {
        restaurante.iniciarPedido("Juan Perez", "Calle 123");

        assertNotNull(restaurante.getPedidoEnCurso(), "Después de iniciar un pedido debe haber un pedido en curso.");
        assertEquals("Juan Perez", restaurante.getPedidoEnCurso().getNombreCliente(), "El pedido en curso debe ser del cliente que lo inició.");
        assertEquals(0, restaurante.getPedidos().size(), "Un pedido en curso no debe aparecer en los pedidos cerrados.");
    }

    @Test
    void testIniciarPedidoConPedidoEnCurso() throws Exception
    {
        restaurante.iniciarPedido("Juan Perez", "Calle 123");
        Pedido pedidoOriginal = restaurante.getPedidoEnCurso();

        YaHayUnPedidoEnCursoException excepcion = assertThrows(YaHayUnPedidoEnCursoException.class, () -> restaurante.iniciarPedido("Ana Gomez", "Carrera 7"), "Debe lanzarse YaHayUnPedidoEnCursoException si ya hay un pedido en curso.");

        assertEquals("Ya existe un pedido en curso, para el cliente Juan Perez así que no se puede crear un pedido para Ana Gomez", excepcion.getMessage(), "El mensaje de la excepción no es el esperado.");
        assertSame(pedidoOriginal, restaurante.getPedidoEnCurso(), "El pedido en curso no debe cambiar si falla el inicio de un nuevo pedido.");
    }

    @Test
    void testIniciarPedidoDespuesDeCerrarOtro() throws Exception
    {
        restaurante.iniciarPedido("Juan Perez", "Calle 123");
        archivoFacturaDe(restaurante.getPedidoEnCurso());
        restaurante.cerrarYGuardarPedido();

        restaurante.iniciarPedido("Ana Gomez", "Carrera 7");

        assertEquals("Ana Gomez", restaurante.getPedidoEnCurso().getNombreCliente(), "Debe poder iniciarse un pedido después de cerrar el anterior.");
    }

    @Test
    void testCerrarYGuardarPedidoSinPedidoEnCurso()
    {
        NoHayPedidoEnCursoException excepcion = assertThrows(NoHayPedidoEnCursoException.class, () -> restaurante.cerrarYGuardarPedido(), "Debe lanzarse NoHayPedidoEnCursoException si no hay pedido en curso.");

        assertEquals("Actualmente no hay un pedido en curso", excepcion.getMessage(), "El mensaje de la excepción no es el esperado.");
        assertEquals(0, restaurante.getPedidos().size(), "No debe agregarse ningún pedido al histórico.");
    }

    @Test
    void testCerrarYGuardarPedidoLimpiaPedidoEnCurso() throws Exception
    {
        restaurante.iniciarPedido("Juan Perez", "Calle 123");
        archivoFacturaDe(restaurante.getPedidoEnCurso());

        restaurante.cerrarYGuardarPedido();

        assertNull(restaurante.getPedidoEnCurso(), "Después de cerrar el pedido no debe haber pedido en curso.");
    }

    @Test
    void testCerrarYGuardarPedidoAgregaAlHistorico() throws Exception
    {
        restaurante.iniciarPedido("Juan Perez", "Calle 123");
        Pedido pedido = restaurante.getPedidoEnCurso();
        archivoFacturaDe(pedido);

        restaurante.cerrarYGuardarPedido();

        assertEquals(1, restaurante.getPedidos().size(), "El pedido cerrado debe quedar en el histórico de pedidos.");
        assertSame(pedido, restaurante.getPedidos().get(0), "El histórico debe contener el pedido que se cerró.");
    }

    @Test
    void testCerrarYGuardarPedidoGuardaFactura() throws Exception
    {
        restaurante.iniciarPedido("Juan Perez", "Calle 123");
        Pedido pedido = restaurante.getPedidoEnCurso();
        pedido.agregarProducto(hamburguesa);
        File archivo = archivoFacturaDe(pedido);

        restaurante.cerrarYGuardarPedido();

        String esperado = "Cliente: Juan Perez\n"
                        + "Dirección: Calle 123\n"
                        + "----------------\n"
                        + "hamburguesa\n"
                        + "            14000\n"
                        + "----------------\n"
                        + "Precio Neto:  14000\n"
                        + "IVA:          2660\n"
                        + "Precio Total: 16660\n";
        assertTrue(archivo.exists(), "La factura debe guardarse en ./facturas/ con el nombre factura_ seguido del identificador.");
        assertEquals(esperado, leerArchivo(archivo), "El contenido de la factura guardada no es el esperado.");
    }

    @Test
    void testCerrarVariosPedidos() throws Exception
    {
        restaurante.iniciarPedido("Juan Perez", "Calle 123");
        Pedido primero = restaurante.getPedidoEnCurso();
        primero.agregarProducto(hamburguesa);
        File archivoPrimero = archivoFacturaDe(primero);
        restaurante.cerrarYGuardarPedido();

        restaurante.iniciarPedido("Ana Gomez", "Carrera 7");
        Pedido segundo = restaurante.getPedidoEnCurso();
        segundo.agregarProducto(papas);
        File archivoSegundo = archivoFacturaDe(segundo);
        restaurante.cerrarYGuardarPedido();

        assertEquals(2, restaurante.getPedidos().size(), "Los dos pedidos cerrados deben quedar en el histórico.");
        assertSame(primero, restaurante.getPedidos().get(0), "Los pedidos deben quedar en el orden en que se cerraron.");
        assertSame(segundo, restaurante.getPedidos().get(1), "Los pedidos deben quedar en el orden en que se cerraron.");
        assertTrue(archivoPrimero.exists(), "Debe existir la factura del primer pedido.");
        assertTrue(archivoSegundo.exists(), "Debe existir la factura del segundo pedido.");
        assertEquals(primero.generarTextoFactura(), leerArchivo(archivoPrimero), "La factura del primer pedido no es la esperada.");
        assertEquals(segundo.generarTextoFactura(), leerArchivo(archivoSegundo), "La factura del segundo pedido no es la esperada.");
    }

    @Test
    void testConsultarPedidoPorId() throws Exception
    {
        restaurante.iniciarPedido("Juan Perez", "Calle 123");
        Pedido primero = restaurante.getPedidoEnCurso();
        archivoFacturaDe(primero);
        restaurante.cerrarYGuardarPedido();

        restaurante.iniciarPedido("Ana Gomez", "Carrera 7");
        Pedido segundo = restaurante.getPedidoEnCurso();
        archivoFacturaDe(segundo);
        restaurante.cerrarYGuardarPedido();

        Pedido encontrado = null;
        for(Pedido pedido : restaurante.getPedidos())
        {
            if(pedido.getIdPedido() == segundo.getIdPedido())
            {
                encontrado = pedido;
            }
        }

        assertNotNull(encontrado, "Los pedidos cerrados deben poder consultarse por su identificador.");
        assertEquals("Ana Gomez", encontrado.getNombreCliente(), "El pedido encontrado por identificador no es el esperado.");
    }

    @Test
    void testCargarInformacionRestaurante() throws Exception
    {
        restaurante.cargarInformacionRestaurante(archivoIngredientes, archivoMenu, archivoCombos);

        assertEquals(3, restaurante.getIngredientes().size(), "Deben cargarse los 3 ingredientes del archivo.");
        assertEquals("lechuga", restaurante.getIngredientes().get(0).getNombre(), "El nombre del primer ingrediente no es el esperado.");
        assertEquals(1000, restaurante.getIngredientes().get(0).getCostoAdicional(), "El costo del primer ingrediente no es el esperado.");
        assertEquals("queso mozzarella", restaurante.getIngredientes().get(2).getNombre(), "El nombre del tercer ingrediente no es el esperado.");
        assertEquals(2500, restaurante.getIngredientes().get(2).getCostoAdicional(), "El costo del tercer ingrediente no es el esperado.");

        assertEquals(3, restaurante.getMenuBase().size(), "Deben cargarse los 3 productos del menú.");
        assertEquals("papas", restaurante.getMenuBase().get(1).getNombre(), "El nombre del segundo producto no es el esperado.");
        assertEquals(5500, restaurante.getMenuBase().get(1).getPrecio(), "El precio del segundo producto no es el esperado.");

        assertEquals(2, restaurante.getMenuCombos().size(), "Deben cargarse los 2 combos del archivo.");
        assertEquals("combo clasico", restaurante.getMenuCombos().get(0).getNombre(), "El nombre del primer combo no es el esperado.");
        assertEquals(22050, buscarCombo("combo clasico").getPrecio(), "El precio del combo con 10% de descuento no es el esperado.");
        assertEquals(15200, buscarCombo("combo sencillo").getPrecio(), "El precio del combo con 20% de descuento no es el esperado.");
    }

    @Test
    void testCargarArchivosConLineasVacias() throws Exception
    {
        File ingredientes = crearArchivo("ingredientesVacias.txt", "lechuga;1000\n\ntomate;1000\n\n");
        File menu = crearArchivo("menuVacias.txt", "\nhamburguesa;14000\n\npapas;5500\n");
        File combos = crearArchivo("combosVacias.txt", "\ncombo doble;10%;hamburguesa;papas\n\n");

        restaurante.cargarInformacionRestaurante(ingredientes, menu, combos);

        assertEquals(2, restaurante.getIngredientes().size(), "Las líneas vacías de ingredientes deben ignorarse.");
        assertEquals(2, restaurante.getMenuBase().size(), "Las líneas vacías del menú deben ignorarse.");
        assertEquals(1, restaurante.getMenuCombos().size(), "Las líneas vacías de combos deben ignorarse.");
    }

    @Test
    void testCargarInformacionRestauranteConDatosReales() throws Exception
    {
        restaurante.cargarInformacionRestaurante(new File("./data/ingredientes.txt"), new File("./data/menu.txt"), new File("./data/combos.txt"));

        assertEquals(15, restaurante.getIngredientes().size(), "Deben cargarse los 15 ingredientes del archivo real.");
        assertEquals(22, restaurante.getMenuBase().size(), "Deben cargarse los 22 productos del menú real.");
        assertEquals(4, restaurante.getMenuCombos().size(), "Deben cargarse los 4 combos del archivo real.");
        assertEquals(22050, buscarCombo("combo corral").getPrecio(), "El precio del combo corral no es el esperado.");
        assertEquals(31222, buscarCombo("combo especial").getPrecio(), "El precio del combo especial con descuento decimal de 9.5% no es el esperado.");
    }

    @Test
    void testCargarIngredientesRepetidos() throws Exception
    {
        File ingredientes = crearArchivo("ingredientesRepetidos.txt", "lechuga;1000\ntomate;1000\nlechuga;2000\n");

        IngredienteRepetidoException excepcion = assertThrows(IngredienteRepetidoException.class, () -> restaurante.cargarInformacionRestaurante(ingredientes, archivoMenu, archivoCombos), "Debe lanzarse IngredienteRepetidoException si un ingrediente aparece dos veces.");

        assertEquals("El ingrediente lechuga está repetido", excepcion.getMessage(), "El mensaje de la excepción no es el esperado.");
    }

    @Test
    void testCargarMenuConProductoRepetido() throws Exception
    {
        File menu = crearArchivo("menuRepetido.txt", "hamburguesa;14000\npapas;5500\nhamburguesa;15000\n");

        ProductoRepetidoException excepcion = assertThrows(ProductoRepetidoException.class, () -> restaurante.cargarInformacionRestaurante(archivoIngredientes, menu, archivoCombos), "Debe lanzarse ProductoRepetidoException si un producto aparece dos veces.");

        assertEquals("El producto hamburguesa está repetido", excepcion.getMessage(), "El mensaje de la excepción no es el esperado.");
    }

    @Test
    void testCargarCombosConComboRepetido() throws Exception
    {
        File combos = crearArchivo("combosRepetidos.txt", "combo clasico;10%;hamburguesa;papas\ncombo clasico;5%;hamburguesa\n");

        ProductoRepetidoException excepcion = assertThrows(ProductoRepetidoException.class, () -> restaurante.cargarInformacionRestaurante(archivoIngredientes, archivoMenu, combos), "Debe lanzarse ProductoRepetidoException si un combo aparece dos veces.");

        assertEquals("El producto combo clasico está repetido", excepcion.getMessage(), "El mensaje de la excepción no es el esperado.");
    }

    @Test
    void testCargarCombosConProductoFaltante() throws Exception
    {
        File combos = crearArchivo("combosFaltante.txt", "combo raro;10%;hamburguesa;pizza\n");

        ProductoFaltanteException excepcion = assertThrows(ProductoFaltanteException.class, () -> restaurante.cargarInformacionRestaurante(archivoIngredientes, archivoMenu, combos), "Debe lanzarse ProductoFaltanteException si un combo usa un producto que no está en el menú.");

        assertEquals("El producto pizza no aparece en la información del restaurante", excepcion.getMessage(), "El mensaje de la excepción no es el esperado.");
    }

    @Test
    void testCargarArchivoIngredientesInexistente()
    {
        File inexistente = new File(carpetaTemporal, "noExisteIngredientes.txt");

        assertThrows(FileNotFoundException.class, () -> restaurante.cargarInformacionRestaurante(inexistente, archivoMenu, archivoCombos), "Debe lanzarse FileNotFoundException si el archivo de ingredientes no existe.");
    }

    @Test
    void testCargarArchivoMenuInexistente()
    {
        File inexistente = new File(carpetaTemporal, "noExisteMenu.txt");

        assertThrows(FileNotFoundException.class, () -> restaurante.cargarInformacionRestaurante(archivoIngredientes, inexistente, archivoCombos), "Debe lanzarse FileNotFoundException si el archivo del menú no existe.");
    }

    @Test
    void testCargarArchivoCombosInexistente()
    {
        File inexistente = new File(carpetaTemporal, "noExisteCombos.txt");

        assertThrows(FileNotFoundException.class, () -> restaurante.cargarInformacionRestaurante(archivoIngredientes, archivoMenu, inexistente), "Debe lanzarse FileNotFoundException si el archivo de combos no existe.");
    }

    @Test
    void testCargarIngredientesConCostoInvalido() throws Exception
    {
        File ingredientes = crearArchivo("ingredientesInvalidos.txt", "lechuga;mucho\n");

        assertThrows(NumberFormatException.class, () -> restaurante.cargarInformacionRestaurante(ingredientes, archivoMenu, archivoCombos), "Debe lanzarse NumberFormatException si el costo de un ingrediente no es un número.");
    }

    @Test
    void testCargarMenuConPrecioInvalido() throws Exception
    {
        File menu = crearArchivo("menuInvalido.txt", "hamburguesa;caro\n");

        assertThrows(NumberFormatException.class, () -> restaurante.cargarInformacionRestaurante(archivoIngredientes, menu, archivoCombos), "Debe lanzarse NumberFormatException si el precio de un producto no es un número.");
    }

    @Test
    void testCargarCombosConDescuentoInvalido() throws Exception
    {
        File combos = crearArchivo("combosInvalidos.txt", "combo raro;diez%;hamburguesa;papas\n");

        assertThrows(NumberFormatException.class, () -> restaurante.cargarInformacionRestaurante(archivoIngredientes, archivoMenu, combos), "Debe lanzarse NumberFormatException si el descuento de un combo no es un número.");
    }
}