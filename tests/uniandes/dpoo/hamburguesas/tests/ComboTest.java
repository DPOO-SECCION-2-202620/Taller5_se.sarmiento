package uniandes.dpoo.hamburguesas.tests;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.util.ArrayList;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import uniandes.dpoo.hamburguesas.mundo.Combo;
import uniandes.dpoo.hamburguesas.mundo.ProductoMenu;

public class ComboTest
{
    private ProductoMenu hamburguesa;
    private ProductoMenu helado;
    private ProductoMenu papas;
    private ProductoMenu gaseosa;
    private ProductoMenu nuguets;

    private ArrayList<ProductoMenu> itemsClasico;
    private ArrayList<ProductoMenu> itemsUnItem;
    private ArrayList<ProductoMenu> itemsPrecioTotalDecimal;

    private Combo comboClasico;
    private Combo comboDecimal;
    private Combo comboSinDescuento;
    private Combo comboGratis;
    private Combo comboUnItem;
    private Combo comboVacio;

    @BeforeEach
    void setUp() throws Exception
    {
        hamburguesa = new ProductoMenu("hamburguesa", 24000);
        helado = new ProductoMenu("helado", 3700);
        papas = new ProductoMenu("papas", 5500);
        gaseosa = new ProductoMenu("gaseosa", 5000);
        nuguets = new ProductoMenu("nuguets", 1550);
        
        itemsClasico = new ArrayList<ProductoMenu>();
        itemsClasico.add(hamburguesa);
        itemsClasico.add(helado);
        itemsClasico.add(papas);
        itemsClasico.add(gaseosa);
        comboClasico = new Combo("Combo Clasico", 0.15, itemsClasico);
        
        itemsPrecioTotalDecimal = new ArrayList<ProductoMenu>();
        itemsPrecioTotalDecimal.add(hamburguesa);
        itemsPrecioTotalDecimal.add(helado);
        itemsPrecioTotalDecimal.add(papas);
        itemsPrecioTotalDecimal.add(gaseosa);
        itemsPrecioTotalDecimal.add(nuguets);
        comboDecimal = new Combo("Combo Decimal", 0.37, itemsPrecioTotalDecimal);

        comboSinDescuento = new Combo("Combo Sin Descuento", 0.0, itemsClasico);

        comboGratis = new Combo("Combo Gratis", 1.0, itemsClasico);

        itemsUnItem = new ArrayList<ProductoMenu>();
        itemsUnItem.add(helado);
        comboUnItem = new Combo("Combo Helado", 0.5, itemsUnItem);

        comboVacio = new Combo("Combo Vacio", 0.1, new ArrayList<ProductoMenu>());
    }

    @AfterEach
    void tearDown() throws Exception
    {
    }

    @Test
    void testGetNombre()
    {
        assertEquals("Combo Clasico", comboClasico.getNombre(), "El nombre del combo no es el esperado.");
    }

    @Test
    void testGetPrecioConDescuento()
    {
        assertEquals(32470, comboClasico.getPrecio(), "El precio del combo con 15% de descuento no es el esperado.");
    }
    
    @Test
    void testGetPrecioConDescuentoDecimal()
    {
        assertEquals(25042, comboDecimal.getPrecio(), "El precio del combo con 37% de descuento no es el esperado. En decimales el precio es 25042.5, deberia quedar en 25042");
    }
    
    @Test
    void testGetPrecioSinDescuento()
    {
        assertEquals(38200, comboSinDescuento.getPrecio(), "El precio debe ser la suma de los productos.");
    }

    @Test
    void testGetPrecioGratis()
    {
        assertEquals(0, comboGratis.getPrecio(), "Con 100% de descuento el precio debe ser 0.");
    }

    @Test
    void testGetPrecioUnItem()
    {
        assertEquals(1850, comboUnItem.getPrecio(), "El precio del combo de un ítem con 50% no es el esperado.");
    }

    @Test
    void testGetPrecioComboVacio()
    {
        assertEquals(0, comboVacio.getPrecio(), "Un combo sin productos debe costar 0.");
    }
    
    @Test
    void testConstanciaCombo( )
    {
        int precioInicial = comboClasico.getPrecio();
        itemsClasico.add(helado);
        assertEquals(precioInicial, comboClasico.getPrecio(), "El combo debe conservarse incluso si se modifica la lista que lo compone.");
    }

    @Test
    void testGenerarTextoFactura()
    {
        String esperado = "Combo Combo Clasico\n"
                        + " Descuento: 0.15\n"
                        + "            32470\n";
        assertEquals(esperado, comboClasico.generarTextoFactura(), "La factura del combo no es la esperada.");
    }

    @Test
    void testGenerarTextoFacturaDescuentoDecimal()
    {
        String esperado = "Combo Combo Decimal\n"
                        + " Descuento: 0.37\n"
                        + "            25042\n";
        assertEquals(esperado, comboDecimal.generarTextoFactura(), "La factura del combo con descuento decimal no es la esperada.");
    }

    @Test
    void testGenerarTextoFacturaSinDescuento()
    {
        String esperado = "Combo Combo Sin Descuento\n"
                        + " Descuento: 0.0\n"
                        + "            38200\n";
        assertEquals(esperado, comboSinDescuento.generarTextoFactura(), "La factura del Combo Sin Descuento no es la esperada.");
    }
    
    @Test
    void testGenerarTextoFacturaUnItem()
    {
        String esperado = "Combo Combo Helado\n"
                        + " Descuento: 0.5\n"
                        + "            1850\n";
        assertEquals(esperado, comboUnItem.generarTextoFactura(), "La factura del combo con un item no es la esperada.");
    }

    @Test
    void testGenerarTextoFacturaComboVacio()
    {
        String esperado = "Combo Combo Vacio\n"
                        + " Descuento: 0.1\n"
                        + "            0\n";
        assertEquals(esperado, comboVacio.generarTextoFactura(), "La factura del combo vacío no es la esperada.");
    }
}