import junit.framework.TestCase;

/**
 * Tests the FoodItem model class.
 */
public class FoodItemTest extends TestCase {
    /**
     * Tests construction and getters.
     */
    public void testGettersAndSetters() {
        FoodItem item = new FoodItem("Burger", 6.50, 4);

        assertEquals("Burger", item.getName());
        assertEquals(6.50, item.getPrice(), 0.001);
        assertEquals(4, item.getPreparationTime());

        item.setName("Double Burger");
        item.setPrice(8.25);
        item.setPreparationTime(6);
        assertEquals("Double Burger", item.getName());
        assertEquals(8.25, item.getPrice(), 0.001);
        assertEquals(6, item.getPreparationTime());
    }

    /**
     * Tests invalid constructor values.
     */
    public void testNegativeConstructorValues() {
        try {
            new FoodItem("Burger", -1.0, 4);
            fail("Expected IllegalArgumentException");
        }
        catch (IllegalArgumentException e) {
            assertTrue(e.getMessage().contains("Price"));
        }

        try {
            new FoodItem("Burger", 6.50, -1);
            fail("Expected IllegalArgumentException");
        }
        catch (IllegalArgumentException e) {
            assertTrue(e.getMessage().contains("Preparation time"));
        }
    }

    /**
     * Tests invalid names and setter values.
     */
    public void testInvalidSetterValues() {
        FoodItem item = new FoodItem("Burger", 6.50, 4);

        try {
            item.setName(" ");
            fail("Expected IllegalArgumentException");
        }
        catch (IllegalArgumentException e) {
            assertEquals("Burger", item.getName());
        }

        try {
            item.setPrice(-0.01);
            fail("Expected IllegalArgumentException");
        }
        catch (IllegalArgumentException e) {
            assertEquals(6.50, item.getPrice(), 0.001);
        }

        try {
            item.setPreparationTime(-2);
            fail("Expected IllegalArgumentException");
        }
        catch (IllegalArgumentException e) {
            assertEquals(4, item.getPreparationTime());
        }
    }
}
