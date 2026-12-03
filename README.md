# CS2114 Project 3: Restaurant Simulator

Restaurant Simulator models a restaurant with multiple checkout registers.
Customers wait in register lines, place food orders, and the player prepares
and serves those orders. The game tracks active orders, money earned,
completed orders, customer satisfaction, and shift status.

Public repository: https://github.com/jmapa26/cs2114-project3-group86

The model uses a custom singly linked FIFO queue for each register's waiting
customers and a shared FIFO queue for orders waiting to be prepared.

## Running the Program

Use JDK 11-17. JDK 17 is recommended because the course's
`Libraries/student.jar` test support uses the Java security manager. JDK 18 and
newer may reject that test-support API. From the repository root, compile the
classes:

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
be checked without a UI. All 59 tests currently pass with JDK 17.

Compile and run every test from the repository root:

```sh
mkdir -p /tmp/cs2114-project3-test-classes
javac -cp Libraries/student.jar -d /tmp/cs2114-project3-test-classes Classes/*.java Tests/*.java
java -cp Libraries/student.jar:/tmp/cs2114-project3-test-classes org.junit.runner.JUnitCore \
  GameTest GameControllerTest LQueueTest RegisterTest MenuTest OrderTest CustomerTest \
  FoodItemTest LQueueNodeTest RestaurantSnapshotTest OrderStatusTest
```

This repository has no Maven or Gradle build file. The same tests can also be
run with JUnit configured in the course IDE.

### Model/View Separation

The model (`Game`, `Register`, `Customer`, `Order`, `Menu`, `FoodItem`,
`OrderStatus`, `LQueue`, `LQueueNode`, and `RestaurantSnapshot`) does not
depend on either view. `GameController` passes formatted snapshots and
messages to the console or Swing view. The JUnit model tests can therefore
exercise the queues and game rules without opening a UI.

## Attribution

A dash in the GenAI column means no GenAI-assisted change is known for that file.
The entries below cover work through the final build and identify changes made
since the D4 feature deliverable when applicable.

| Class / test file | Contributor and work (source header) | GenAI note |
| --- | --- | --- |
| `ConsoleView.java` | Jacob Mapa — console view implementation; closed the console scanner | Assisted implementation |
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
| `GameTest.java` | David Solyom — JUnit tests, including skip/requeue coverage; Rohail Amjad — added interleaving and bad-input tests since D4 | Assisted implementation |
| `GameControllerTest.java` | Rohail Amjad — JUnit controller and simulation tests; added command-error tests and reviewed integration behavior since D4 | Assisted implementation |
| `LQueueTest.java` | David Solyom — JUnit tests; Rohail Amjad — added interleaving, drain, and refill tests since D4 | Assisted implementation |
| `RegisterTest.java` | David Solyom — JUnit tests | — |
| `MenuTest.java` | David Solyom — JUnit tests | — |
| `OrderTest.java` | David Solyom — JUnit tests | — |
| `CustomerTest.java` | David Solyom — JUnit model tests | — |
| `FoodItemTest.java` | David Solyom — JUnit model tests | — |
| `LQueueNodeTest.java` | David Solyom — JUnit model tests | — |
| `RestaurantSnapshotTest.java` | David Solyom — JUnit model tests | — |
| `OrderStatusTest.java` | David Solyom — JUnit model tests | — |
| `README.md` | Rohail Amjad — maintained README test and contribution updates; Jacob Mapa — revised compile/test and attribution instructions | Assisted implementation |

### GenAI Note

Since D4, Copilot-assisted work was used to draft and revise the final README
instructions and attribution, draft the attribution and GenAI notes, and help
shape the final test documentation. The group also used Copilot-assisted
drafting earlier in the project for the console and Swing views, the
`LQueueNode` constructor fix, several model test classes, and associated
validation changes.

Rohail Amjad added the final post-D4 JUnit coverage for controller command
errors, queue interleavings and drain/refill behavior, and bad order and
shift-state cases in `GameControllerTest`, `LQueueTest`, and `GameTest`.
David Solyom reviewed and contributed the core model implementation and
D4 skip/requeue feature; Jacob Mapa completed and maintained the views.
These implementations and test additions were compiled and run, and the
reviewed changes were committed by the team.
