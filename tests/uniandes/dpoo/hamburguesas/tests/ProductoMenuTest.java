package uniandes.dpoo.hamburguesas.tests;

import static org.junit.jupiter.api.Assertions.*;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import uniandes.dpoo.hamburguesas.mundo.ProductoMenu;

public class ProductoMenuTest
{
    private ProductoMenu ProductoMenu;

    @BeforeEach
    void setUp() throws Exception
    {
    	ProductoMenu = new ProductoMenu("hamburguesa", 25000);
    }

    @AfterEach
    void tearDown() throws Exception
    {
    }

    @Test
    void testGetNombre()
    {
        assertEquals("hamburguesa", ProductoMenu.getNombre(), "El nombre del producto no es el esperado.");
    }

    @Test
    void testGetPrecio()
    {
        assertEquals(25000, ProductoMenu.getPrecio(), "El costo del producto no es el esperado.");
    }
    
    @Test
    void testGenerarTextoFactura()
    {
        assertEquals("hamburguesa\n            25000\n", ProductoMenu.generarTextoFactura(), "El recibo del producto no es el esperado.");
    }
}
