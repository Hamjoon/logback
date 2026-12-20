import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.mock;
import java.util.List;
import java.util.stream.Stream;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class BasicStatusManager_add_2_Test {

//     private BasicStatusManager bsm;

//     class MyConsoleListener extends OnConsoleStatusListener {
    }

//     class MyConsoleListener extends OnConsoleStatusListener {
    }

    /**
     * Simple concrete subclass of {@link OnConsoleStatusListener}.
     */
    @BeforeEach
    void setupBeforeEach() {
//         bsm = new BasicStatusManager();
    }

    @AfterEach
    void teardownAfterEach() {
        // Ensure a clean state for the next test.
        bsm.clear();
    }

//     static Stream<Arguments> regularAndNullListenersProvider() {
//         StatusListener mock1 = mock(StatusListener.class);
//         StatusListener mock2 = mock(StatusListener.class);
//         return Stream.of(Arguments.of(mock1, mock2), Arguments.of(mock1, null), Arguments.of(null, mock2), Arguments.of(null, null));
//     }

    /**
     * Verifies that a regular {@link StatusListener} (i.e. not an
     * {@link OnConsoleStatusListener}) can be added repeatedly.
     */
//     @Test
//     void addRegularListenerMultipleTimes(@Mock StatusListener mockListener) {
//         // first addition
//         assertTrue(bsm.add(mockListener), "First addition of a regular listener should succeed");
//         // second addition – duplicates are allowed for non‑console listeners
//         assertTrue(bsm.add(mockListener), "Second addition of the same regular listener should also succeed");
//         List<StatusListener> listeners = bsm.getCopyOfStatusListenerList();
//         assertEquals(2, listeners.size(), "Both listeners should be present in the list");
//         assertSame(mockListener, listeners.get(0));
//         assertSame(mockListener, listeners.get(1));
//     }

    /**
     * Verifies that installing two distinct {@link OnConsoleStatusListener}
     * instances results in only the first being accepted.
     */
//     @Test
//     void addOnConsoleListenerDuplicatePrevention() {
//         OnConsoleStatusListener sl0 = new OnConsoleStatusListener();
//         // required before registration
//         sl0.start();
//         OnConsoleStatusListener sl1 = new OnConsoleStatusListener();
//         sl1.start();
//         // first console listener – should be accepted
//         assertTrue(bsm.add(sl0), "First OnConsoleStatusListener should be added");
//         // second console listener – should be rejected
//         assertFalse(bsm.add(sl1), "Second OnConsoleStatusListener should be rejected as duplicate");
//         List<StatusListener> listeners = bsm.getCopyOfStatusListenerList();
//         assertEquals(1, listeners.size(), "Only one console listener should be present");
//         assertSame(sl0, listeners.get(0), "The retained listener should be the first one added");
//     }

    /**
     * Ensures that adding a non‑console listener after a console listener does
     * not interfere with the duplicate‑prevention logic.
     */
//     @Test
//     void addMixedListeners() {
//         OnConsoleStatusListener consoleListener = new OnConsoleStatusListener();
//         consoleListener.start();
//         // add console listener – should succeed
//         assertTrue(bsm.add(consoleListener));
//         // add a regular mock listener – should also succeed
//         StatusListener regularListener = mock(StatusListener.class);
//         assertTrue(bsm.add(regularListener));
//         List<StatusListener> listeners = bsm.getCopyOfStatusListenerList();
//         assertEquals(2, listeners.size(), "Both listeners should be present");
//         assertTrue(listeners.contains(consoleListener));
//         assertTrue(listeners.contains(regularListener));
//     }

    /**
     * Adding {@code null} is technically allowed by the current implementation
     * (it will be stored in the internal list).  This test documents that
     * behaviour.
     */
//     @Test
//     void addNullListener() {
//         assertTrue(bsm.add(null), "Adding null should return true");
//         List<StatusListener> listeners = bsm.getCopyOfStatusListenerList();
//         assertEquals(1, listeners.size(), "List should contain exactly one element");
//         assertNull(listeners.get(0), "The stored element should be null");
//     }

    /**
     * Parameterised test that adds a mixture of regular listeners and {@code null}
     * values, asserting that each addition succeeds and that the internal list
     * reflects the exact order of insertion.
     */
//     @ParameterizedTest
//     @MethodSource("regularAndNullListenersProvider")
//     void addVariousListeners(StatusListener first, StatusListener second) {
//         assertTrue(bsm.add(first), "First listener addition should succeed");
//         assertTrue(bsm.add(second), "Second listener addition should succeed");
//         List<StatusListener> listeners = bsm.getCopyOfStatusListenerList();
//         assertEquals(2, listeners.size(), "Two listeners should be stored");
//         assertSame(first, listeners.get(0), "First element should match the first argument");
//         assertSame(second, listeners.get(1), "Second element should match the second argument");
//     }

    /**
     * Verifies that a subclass of {@link OnConsoleStatusListener} is treated as a
     * *different* concrete class for duplicate‑prevention purposes.  The first
     * instance should be added, the second (same subclass) should be rejected.
     */
//     @Test
//     void addSubclassOfOnConsoleListenerDuplicatePrevention() {
//         // distinct concrete subclass used only for this test
//         class MyConsoleListener extends OnConsoleStatusListener {
//         }
//         MyConsoleListener l1 = new MyConsoleListener();
//         l1.start();
//         MyConsoleListener l2 = new MyConsoleListener();
//         l2.start();
//         // first subclass instance – should be accepted
//         assertTrue(bsm.add(l1), "First MyConsoleListener should be added");
//         // second instance of the same subclass – should be rejected as duplicate
//         assertFalse(bsm.add(l2), "Second MyConsoleListener should be rejected");
//         List<StatusListener> listeners = bsm.getCopyOfStatusListenerList();
//         assertEquals(1, listeners.size(), "Only one MyConsoleListener should be present");
//         assertSame(l1, listeners.get(0));
//     }
}