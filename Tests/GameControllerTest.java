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
}
