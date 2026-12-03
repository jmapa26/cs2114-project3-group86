import java.util.Random;
import junit.framework.TestCase;

/**
 * Tests controller command integration and automatic shift simulation.
 */
public class GameControllerTest extends TestCase {
    private Game game;
    private GameController controller;

    public void setUp() {
        game = new Game();
        controller = new GameController(game, null, null, new Random(42));
    }

    public void testAutomaticArrivalAndOrderGeneration() {
        controller.handleCommand("start");
        assertTrue(game.isShiftActive());

        assertTrue(controller.handleAutomaticArrival());
        assertEquals(1, game.getRegister(1).getLineLength());

        assertTrue(controller.generateNextOrder());
        assertEquals(0, game.getRegister(1).getLineLength());
        assertEquals(1, game.getPendingOrderCount());
        assertEquals(1, game.getActiveOrderCount());
    }

    public void testSimulationStepIsShiftControlled() {
        controller.runSimulationStep();
        assertEquals(0, game.getActiveOrderCount());

        controller.handleCommand("start");
        controller.startSimulation();
        assertTrue(controller.isAutomaticSimulationRunning());
        controller.runSimulationStep();
        assertEquals(1, game.getRegister(1).getLineLength());

        controller.stopSimulation();
        assertFalse(controller.isAutomaticSimulationRunning());
        controller.runSimulationStep();
        assertEquals(1, game.getRegister(1).getLineLength());

        controller.handleCommand("end");
        assertTrue(game.isShiftActive());
    }

    public void testEndAndQuitStopSimulation() {
        controller.handleCommand("start");
        controller.startSimulation();
        assertTrue(controller.isAutomaticSimulationRunning());

        controller.handleCommand("end");
        assertFalse(controller.isAutomaticSimulationRunning());

        controller.handleCommand("start");
        controller.startSimulation();
        assertTrue(controller.isAutomaticSimulationRunning());
        controller.handleCommand("quit");
        assertFalse(controller.isAutomaticSimulationRunning());
    }

    public void testAutomaticCustomerPlacementCommand() {
        controller.handleCommand("start");
        assertTrue(controller.isAutomaticCustomerPlacementEnabled());

        controller.handleCommand("autocustomers off");
        assertFalse(controller.isAutomaticCustomerPlacementEnabled());
        assertFalse(controller.handleAutomaticArrival());

        controller.handleCommand("autocustomers on");
        assertTrue(controller.isAutomaticCustomerPlacementEnabled());
        assertTrue(controller.handleAutomaticArrival());
        assertEquals(1, game.getWaitingCustomerCount());

        controller.handleCommand("autocustomers");
        assertFalse(controller.isAutomaticCustomerPlacementEnabled());
        controller.handleCommand("autocustomers");
        assertTrue(controller.isAutomaticCustomerPlacementEnabled());
    }

    public void testInvalidAutomaticCustomerPlacementCommandDoesNotChangeState() {
        controller.handleCommand("autocustomers maybe");
        assertTrue(controller.isAutomaticCustomerPlacementEnabled());

        controller.handleCommand("autocustomers on extra");
        assertTrue(controller.isAutomaticCustomerPlacementEnabled());
    }

    /**
     * A console view that records messages instead of printing them
     */
    private static class RecordingView extends ConsoleView {
        private String lastMessage = "";

        @Override
        public void displayMessage(String message) {
            lastMessage = message;
        }

        @Override
        public void displayStatus(String status) {
            // ignore status output in tests
        }
    }

    private RecordingView view;
    private GameController viewController;

    private String send(String command) {
        viewController.handleCommand(command);
        return view.lastMessage;
    }

    private void setUpWithView() {
        view = new RecordingView();
        viewController = new GameController(game, view, null, new Random(42));
    }

    @Override
    public void tearDown() {
        controller.stopSimulation();
        if (viewController != null) {
            viewController.stopSimulation();
        }
    }

    /**
     * Tests blank, null, and unknown commands
     */
    public void testInvalidCommands() {
        setUpWithView();
        assertTrue(send(null).startsWith("Please enter a command"));
        assertTrue(send("   ").startsWith("Please enter a command"));
        assertTrue(send("dance").startsWith("Unknown command 'dance'"));
        assertFalse(game.isShiftActive());
    }

    /**
     * Tests commands with missing or non-numeric arguments
     */
    public void testMissingAndBadArguments() {
        setUpWithView();
        send("start");
        viewController.stopSimulation();

        assertEquals("Error: Missing register ID", send("arrive"));
        assertEquals("Error: 'x' is not a valid register ID", send("arrive x"));
        assertEquals("Error: Missing register ID", send("select"));
        assertEquals("Error: Missing order ID", send("serve"));
        assertEquals("Error: 'abc' is not a valid order ID", send("serve abc"));
        assertEquals("Error: Missing cost", send("upgrade"));
        assertEquals("Error: 'cheap' is not a valid cost", send("upgrade cheap"));
        assertTrue(send("order 1").startsWith("Error: List items like"));
        assertEquals(0, game.getWaitingCustomerCount());
        assertEquals(0, game.getMoney(), 0.001);
    }

    /**
     * Tests bad registers, items, and quantities through the controller
     */
    public void testBadOrderCommandsKeepCustomerWaiting() {
        setUpWithView();
        send("start");
        viewController.stopSimulation();

        assertTrue(send("arrive 9").startsWith("Error: No register with ID 9"));
        assertTrue(send("select 9").startsWith("Error: No register with ID 9"));
        send("arrive 1");
        assertEquals(1, game.getRegister(1).getLineLength());

        assertTrue(send("order 1 Pizza=1").startsWith("Error:"));
        assertEquals("Error: 'two' is not a valid quantity",
            send("order 1 Burger=two"));
        assertTrue(send("order 1 Burger=-2").startsWith("Error:"));
        assertTrue(send("order 1 Burger=0").startsWith("Error:"));
        assertEquals("Error: Bad item: Burger=1=2", send("order 1 Burger=1=2"));
        assertTrue(send("order 2 Burger=1").startsWith("Error: No customers"));

        assertEquals(1, game.getRegister(1).getLineLength());
        assertEquals(0, game.getPendingOrderCount());
    }

    /**
     * Tests commands that need customers or orders when there are none
     */
    public void testEmptyQueueCommands() {
        setUpWithView();
        send("start");
        viewController.stopSimulation();

        assertTrue(send("select 1").startsWith("No customers are waiting"));
        assertEquals("No orders are waiting to be prepared.", send("prepare"));
        assertEquals("No orders are waiting to be prepared.", send("skip"));
        assertEquals("Order #1 doesn't exist or isn't prepared yet.",
            send("serve 1"));

        // An order that exists but isn't prepared can't be served
        send("arrive 1");
        send("order 1 Burger=1");
        assertEquals("Order #1 doesn't exist or isn't prepared yet.",
            send("serve 1"));
        assertEquals(0, game.getCompletedOrders());
    }

    /**
     * Tests shift commands used at the wrong time
     */
    public void testShiftCommandErrors() {
        setUpWithView();
        assertTrue(send("arrive 1").startsWith("Error: Start a shift first"));
        assertTrue(send("end").startsWith("Can't end"));
        send("start");
        viewController.stopSimulation();
        assertEquals("A shift is already running.", send("start"));

        send("arrive 1");
        send("order 1 Burger=1");
        assertTrue(send("end").startsWith("Can't end"));
        assertTrue(game.isShiftActive());
    }

    /**
     * Tests upgrade command errors
     */
    public void testUpgradeCommandErrors() {
        setUpWithView();
        assertEquals("Error: Cost cannot be negative", send("upgrade -5"));
        assertEquals("Not enough money for that upgrade.", send("upgrade 5"));
        assertEquals(0, game.getMoney(), 0.001);
    }
}
