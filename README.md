# CS2114 Project 3: Restaurant Simulator

Restaurant Simulator models a restaurant with multiple checkout registers.
Customers wait in register lines, place food orders, and the player prepares
and serves those orders. The game tracks active orders, money earned,
completed orders, customer satisfaction, and shift status.

The model uses a custom singly linked FIFO queue for each register's waiting
customers and a shared FIFO queue for orders waiting to be prepared.

## Running the Program

Use JDK 11 or newer. From the repository root, compile the classes:

```sh
mkdir -p /tmp/cs2114-project3-classes
javac -d /tmp/cs2114-project3-classes Classes/*.java
```

Run the console version:

```sh
java -cp /tmp/cs2114-project3-classes GameController
```

Run the Swing version instead:

```sh
java -cp /tmp/cs2114-project3-classes GameController gui
```

The launcher currently selects one view at a time. In the console, a basic
shift can be exercised with commands such as `start`, `arrive 1`,
`select 1`, `order 1 Burger=2 Soda=1`, `prepare`, `serve 1`, `end`, and
`quit`. Use `autocustomers off` to pause automatic arrivals or
`autocustomers on` to resume them; `autocustomers` toggles the setting. The
GUI also has an automatic-arrivals toggle button. Disabling arrivals does
not disable automatic order placement for customers already waiting.

The GUI has controls for starting and ending a shift, selecting a register,
and preparing orders; its command field accepts the other controller commands.

### Running the Model Tests

The JUnit 3 tests in `Tests/` construct model objects directly; they do not
start either view. `GameControllerTest` uses a small recording view that
captures controller messages instead of printing them, so command errors can
be checked without a UI. All 59 tests currently pass. Run `GameTest`, `GameControllerTest`, `LQueueTest`,
`RegisterTest`, `MenuTest`, `OrderTest`, `CustomerTest`, `FoodItemTest`,
`LQueueNodeTest`, `RestaurantSnapshotTest`, and `OrderStatusTest` with the
JUnit runner configured by the course IDE. This repository has no Maven or
Gradle build file and does not include a JUnit dependency, so the test runner
must be available in the IDE.

## Reflection

### Differences from the Scope and Specification

- The controller now supports both manual commands and a shift-controlled
  automatic simulation. The simulation generates arrivals and valid menu
  orders until the shift is ended or the program exits.
- The Specification describes `Game.getSnapshot()`. The implementation
  names this method `Game.getRestaurantSnapshot()` and returns an immutable
  `RestaurantSnapshot` with register names, line lengths, active order
  summaries, and restaurant statistics.
- Register customer lines use the project's `LQueue`; the shared pending
  order queue is backed by Java's `ArrayDeque`.
- Validation is split as designed: the model validates game rules and menu
  selections, while `GameController` parses commands and reports errors.
- The one-argument `LQueueNode` constructor was corrected to initialize its
  customer data and next reference by delegating to the two-argument
  constructor.

### Deliverable 3 Change Reflection

- The feature actually touched `Game`, `RestaurantSnapshot`,
  `GameController`, `ConsoleView`, `WindowView`, `GameTest`, and
  `GameControllerTest`. The core queue, order state, and customer/register classes did not need changes.
- The skip/requeue feature matched the D3 prediction: `Game.deferNextOrder()`
  moves the oldest pending order to the back of `pendingOrders`, and
  `GameController` exposes it as `skip` through
  `handleDeferNextOrder()`. `GameTest` now covers both reordering and the
  empty-queue case.
- The feature crossed the model/view line only through the existing snapshot
  and controller refresh path. `RestaurantSnapshot` gained the pending
  preparation sequence so views can show the new priority. No view-specific
  state or queue implementation was added; both views continue to receive
  formatted snapshots and controller messages.
- The change differs from the D3 plan in that the requeue method returns the
  deferred `Order` for useful controller feedback, while its behavior and
  validation remain otherwise as predicted.
- Customer patience, preparation timing, upgrades, and difficulty progression
  remain stretch-goal behavior outside the current MVP.

### Model/View Separation

The model (`Game`, `Register`, `Customer`, `Order`, `Menu`, `FoodItem`,
`OrderStatus`, `LQueue`, `LQueueNode`, and `RestaurantSnapshot`) does not
depend on either view. `GameController` passes formatted snapshots and
messages to the console or Swing view. The JUnit model tests can therefore
exercise the queues and game rules without opening a UI.

### What We Learned and What Remains Unknown

The custom FIFO queue, multiple register lines, shared order queue, order
state transitions, and immutable snapshots are implemented and covered by
model tests, along with shift-controlled automatic customer and order
generation. A final test pass added queue interleaving, multi-register
ordering, bad-order, shift-state, and controller command-error tests.
Customer patience, cooking-time progression, and difficulty
changes are not implemented.

### Current Gaps

- The optional `purchaseUpgrade` method deducts money but does not yet
  represent or apply a concrete upgrade.
- Customer patience, customer satisfaction ratings, preparation timing,
  and increasing difficulty remain outside the implemented MVP.

## Next Steps

### Remaining Final-Build Work

1. Apply an explicit meaning and behavior to upgrades, or remove the unused
   `purchaseUpgrade()` stub if the team drops upgrades. **Owner:** David
   Solyom, with review by Rohail Amjad.
2. Define how waiting customers affect ending a shift and align that rule
   with controller and model tests. **Owner:** David Solyom.
3. Run and fix the complete console and GUI gameplay paths, including
   start/stop simulation, register selection, order placement, preparation,
   serving, skip/requeue, and ending a shift. **Owner:** Jacob Mapa.
4. ~~Complete a final model-test pass for normal and bad-input behavior,
   especially queue interleavings, negative `FoodItem` values, and controller
   command errors.~~ **Done.** Added interleaving and drain/refill tests to
   `LQueueTest`; multi-register ordering, bad-order, shift-state, and
   skip/prepare tests to `GameTest`; and invalid command, bad argument,
   empty-queue, shift, and upgrade error tests to `GameControllerTest`.
   Negative `FoodItem` values were already covered in `FoodItemTest`.
   **Owner:** Rohail Amjad.

### Stretch Goals and Scope

For the final build, the team commits to the working MVP and the
skip/requeue feature only. Customer patience, customer types and
satisfaction ratings, rush-hour difficulty, inventory/advanced cooking, and
concrete upgrade effects are dropped from the final scope unless a remaining
MVP gap exposes a necessary dependency.

## Attribution

A dash in the GenAI column means no GenAI-assisted change is present in that file;
reverted work and earlier project-wide use are noted below when known.

| Class / test file | Contributor and work (source header) | GenAI note |
| --- | --- | --- |
| `ConsoleView.java` | Jacob Mapa — console view implementation | Assisted implementation |
| `WindowView.java` | Jacob Mapa — Swing view implementation | Assisted implementation |
| `GameController.java` | Rohail Amjad — controller implementation; added skip command and empty-queue handling | Automation draft reverted; skip implementation reviewed |
| `Game.java` | David Solyom — model implementation; added deferNextOrder() | — |
| `Register.java` | David Solyom — model implementation | — |
| `Customer.java` | David Solyom — model implementation | — |
| `Order.java` | David Solyom — model implementation | — |
| `OrderStatus.java` | David Solyom — model implementation | — |
| `Menu.java` | David Solyom — model implementation | — |
| `FoodItem.java` | David Solyom — model implementation; negative value validation added | — |
| `LQueue.java` | David Solyom — queue implementation | — |
| `LQueueNode.java` | David Solyom — queue implementation | Assisted constructor fix |
| `RestaurantSnapshot.java` | David Solyom — snapshot implementation; added pending preparation sequence | — |
| `GameTest.java` | David Solyom — JUnit tests, including skip/requeue coverage; Rohail Amjad — added interleaving and bad-input tests | Assisted implementation |
| `GameControllerTest.java` | Rohail Amjad — JUnit controller and simulation tests; reviewed integration behavior; added command-error tests | Assisted implementation |
| `LQueueTest.java` | David Solyom — JUnit tests; Rohail Amjad — added interleaving tests  | Assisted implementation |
| `RegisterTest.java` | David Solyom — JUnit tests | — |
| `MenuTest.java` | David Solyom — JUnit tests | — |
| `OrderTest.java` | David Solyom — JUnit tests | — |
| `CustomerTest.java` | Copilot — JUnit model tests | Assisted implementation |
| `FoodItemTest.java` | Copilot — JUnit model tests | Assisted implementation |
| `LQueueNodeTest.java` | Copilot — JUnit model tests | Assisted implementation |
| `RestaurantSnapshotTest.java` | Copilot — JUnit model tests | Assisted implementation |
| `OrderStatusTest.java` | Copilot — JUnit model tests | Assisted implementation |

### GenAI Note

GenAI assisted with the `ConsoleView` and `WindowView` implementations, the
`LQueueNode` constructor fix, and this README update. Copilot also drafted the `CustomerTest`, `FoodItemTest`,
`LQueueNodeTest`, `RestaurantSnapshotTest`, and `OrderStatusTest` model test
classes and the associated validation changes. GenAI also helped draft the
final test pass: the interleaving and bad-input tests in `LQueueTest` and
`GameTest`, and the command-error tests in `GameControllerTest`. These were
run and reviewed before being added.
