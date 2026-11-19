import junit.framework.TestCase;

/**
 * Tests the Customer model class.
 */
public class CustomerTest extends TestCase {
    /**
     * Tests construction and getters.
     */
    public void testGettersAndToString() {
        Customer customer = new Customer(7, "Ava");

        assertEquals(7, customer.getCustomerId());
        assertEquals("Ava", customer.getName());
        assertEquals("Ava (#7)", customer.toString());
    }

    /**
     * Tests invalid customer names.
     */
    public void testInvalidName() {
        try {
            new Customer(1, null);
            fail("Expected IllegalArgumentException");
        }
        catch (IllegalArgumentException e) {
            assertTrue(e.getMessage().contains("Customer name"));
        }

        try {
            new Customer(1, "   ");
            fail("Expected IllegalArgumentException");
        }
        catch (IllegalArgumentException e) {
            assertTrue(e.getMessage().contains("Customer name"));
        }
    }
}
