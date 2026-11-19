import junit.framework.TestCase;

/**
 * Tests the OrderStatus model enum.
 */
public class OrderStatusTest extends TestCase {
    /**
     * Tests all order lifecycle values.
     */
    public void testValuesAndOrder() {
        assertEquals("PLACED", OrderStatus.PLACED.name());
        assertEquals("PREPARED", OrderStatus.PREPARED.name());
        assertEquals("SERVED", OrderStatus.SERVED.name());
        assertEquals(3, OrderStatus.values().length);
    }

    /**
     * Tests enum lookup by name.
     */
    public void testValueOf() {
        assertSame(OrderStatus.PLACED,
            OrderStatus.valueOf("PLACED"));

        try {
            OrderStatus.valueOf("CANCELLED");
            fail("Expected IllegalArgumentException");
        }
        catch (IllegalArgumentException e) {
            assertTrue(e.getMessage().contains("CANCELLED"));
        }
    }
}
