import junit.framework.TestCase;

/**
 * Tests the LQueueNode model class.
 */
public class LQueueNodeTest extends TestCase {
    /**
     * Tests data and next-node accessors.
     */
    public void testDataAndNext() {
        Customer ava = new Customer(1, "Ava");
        Customer ben = new Customer(2, "Ben");
        LQueueNode second = new LQueueNode(ben);
        LQueueNode first = new LQueueNode(ava, second);

        assertSame(ava, first.getData());
        assertSame(second, first.getNext());
        assertSame(ben, second.getData());
        assertNull(second.getNext());

        first.setData(ben);
        assertSame(ben, first.getData());
        first.setNext(null);
        assertNull(first.getNext());
    }

    /**
     * Tests the one-argument constructor.
     */
    public void testOneArgumentConstructor() {
        Customer customer = new Customer(3, "Chloe");
        LQueueNode node = new LQueueNode(customer);

        assertSame(customer, node.getData());
        assertNull(node.getNext());
    }
}
