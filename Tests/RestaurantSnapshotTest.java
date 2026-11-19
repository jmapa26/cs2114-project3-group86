import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import junit.framework.TestCase;

/**
 * Tests the immutable RestaurantSnapshot model class.
 */
public class RestaurantSnapshotTest extends TestCase {
    /**
     * Tests snapshot values and formatted output.
     */
    public void testSnapshotValuesAndFormat() {
        Map<Integer, Integer> lines = new LinkedHashMap<>();
        lines.put(1, 2);
        Map<Integer, String> names = new LinkedHashMap<>();
        names.put(1, "Register 1");
        List<String> active = List.of("Order #1 [PLACED]");

        RestaurantSnapshot snapshot = new RestaurantSnapshot(
            lines, names, active, 12.50, 3, 65.0, true,
            List.of("Order #1 [PLACED]", "Order #2 [PLACED]"));

        assertEquals(Integer.valueOf(2), snapshot.getRegisterLines().get(1));
        assertEquals("Register 1", snapshot.getRegisterNames().get(1));
        assertEquals(active, snapshot.getActiveOrderSummaries());
        assertEquals(2, snapshot.getPendingOrderSummaries().size());
        assertEquals(snapshot.getPendingOrderSummaries(),
            snapshot.getPendingOrderSequence());
        assertEquals(12.50, snapshot.getMoney(), 0.001);
        assertEquals(3, snapshot.getCompletedOrders());
        assertEquals(65.0, snapshot.getCustomerSatisfaction(), 0.001);
        assertTrue(snapshot.isShiftActive());

        String formatted = snapshot.format();
        assertTrue(formatted.contains("Shift: ACTIVE"));
        assertTrue(formatted.contains("Pending orders"));
        assertTrue(formatted.contains("Order #2 [PLACED]"));
        assertTrue(formatted.contains("Active orders"));
    }

    /**
     * Tests that collections copied into snapshots cannot be changed
     * through the input or the returned views.
     */
    public void testImmutableSnapshotCopies() {
        Map<Integer, Integer> lines = new LinkedHashMap<>();
        lines.put(1, 1);
        Map<Integer, String> names = new LinkedHashMap<>();
        names.put(1, "Register 1");

        RestaurantSnapshot snapshot = new RestaurantSnapshot(
            lines, names, List.of("active"), 0.0, 0, 50.0, false,
            List.of("pending"));
        lines.put(1, 99);
        names.put(1, "Changed");

        assertEquals(Integer.valueOf(1), snapshot.getRegisterLines().get(1));
        assertEquals("Register 1", snapshot.getRegisterNames().get(1));

        try {
            snapshot.getRegisterLines().put(1, 42);
            fail("Expected UnsupportedOperationException");
        }
        catch (UnsupportedOperationException e) {
            assertEquals(Integer.valueOf(1),
                snapshot.getRegisterLines().get(1));
        }

        try {
            snapshot.getActiveOrderSummaries().add("changed");
            fail("Expected UnsupportedOperationException");
        }
        catch (UnsupportedOperationException e) {
            assertEquals(1, snapshot.getActiveOrderSummaries().size());
        }
    }

    /**
     * Tests the snapshot constructor's bad-input case.
     */
    public void testNullCollectionIsRejected() {
        try {
            new RestaurantSnapshot(null, Map.of(), List.of(), 0.0, 0,
                50.0, false);
            fail("Expected IllegalArgumentException");
        }
        catch (IllegalArgumentException e) {
            assertTrue(e.getMessage().contains("collections"));
        }
    }

    /**
     * Tests the default pending sequence constructor.
     */
    public void testDefaultConstructorHasEmptyPendingSequence() {
        RestaurantSnapshot snapshot = new RestaurantSnapshot(
            Map.of(), Map.of(), List.of(), 0.0, 0, 50.0, false);

        assertTrue(snapshot.getPendingOrderSummaries().isEmpty());
        assertTrue(snapshot.format().contains("Pending orders:\n"));
    }
}
