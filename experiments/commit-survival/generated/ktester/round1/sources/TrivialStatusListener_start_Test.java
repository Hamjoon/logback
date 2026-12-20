package ch.qos.logback.core.testUtil;

import ch.qos.logback.core.status.Status;
import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.stream.Stream;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.Collections;
import java.util.Iterator;

@ExtendWith(MockitoExtension.class)
class TrivialStatusListener_start_Test {

    private TrivialStatusListener listener;

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh instance before each test to guarantee isolation.
        listener = new TrivialStatusListener();
    }

    @AfterEach
    void teardownAfterEach() {
        // Explicitly release the reference; helps the garbage collector and makes the
        // test intent clear.
        listener = null;
    }

    /**
     * Provides a range of start() invocation counts to verify idempotence.
     */
    private static Stream<Integer> multipleStartCallsProvider() {
        return Stream.of(1, 2, 5, 10);
    }

    @Test
    @DisplayName("start() should set the started flag to true")
    void startShouldMarkListenerAsStarted() {
        // Given: a newly created listener (setup in @BeforeEach)
        assertFalse(listener.start, "Listener should not be started before invoking start()");
        // When: start() is called
        listener.start();
        // Then: the internal 'start' flag must be true
        assertTrue(listener.start, "Listener should be marked as started after invoking start()");
    }

    @Test
    @DisplayName("start() does not modify the status list")
    void startShouldNotAffectStatusList() {
        // Given: the list is initially empty
        assertTrue(listener.list.isEmpty(), "Status list should be empty before start()");
        // When: start() is invoked
        listener.start();
        // Then: the list should remain unchanged
        assertTrue(listener.list.isEmpty(), "Status list should remain unchanged after start()");
    }

    @Test
    @DisplayName("isStarted() returns false before start() is called")
    void isStartedReturnsFalseBeforeStart() {
        // Verify the listener reports not started immediately after construction.
        assertFalse(listener.isStarted(), "Listener should report not started before start() is invoked");
    }

    @Test
    @DisplayName("isStarted() returns true after a single call to start()")
    void isStartedReturnsTrueAfterSingleStart() {
        listener.start();
        assertTrue(listener.isStarted(), "Listener should report started after a single call to start()");
    }

    @ParameterizedTest(name = "isStarted() returns true after {0} consecutive start() calls")
    @MethodSource("multipleStartCallsProvider")
    @DisplayName("isStarted() remains true after multiple start() invocations (idempotent)")
    void isStartedRemainsTrueAfterMultipleStarts(int callCount) {
        // Invoke start() the specified number of times.
        for (int i = 0; i < callCount; i++) {
            listener.start();
        }
        // The listener must be started and the flag must stay true.
        assertTrue(listener.isStarted(), "Listener should remain started after " + callCount + " start() calls");
        // The status list must stay untouched.
        assertTrue(listener.list.isEmpty(), "Status list should not be modified after multiple start() calls");
    }

    @Test
    @DisplayName("no exception is thrown when start() is executed under normal conditions")
    void startDoesNotThrowException() {
        assertDoesNotThrow(() -> listener.start(), "Calling start() should not throw any exception");
    }

    @Test
    @DisplayName("isStarted() returns true after stop() then start()")
    void startAfterStopRestoresStartedState() {
        // First, start the listener so that stop() has an effect.
        listener.start();
        assertTrue(listener.isStarted(), "Pre‑condition: listener must be started before stopping");
        // Stop the listener – expected to reset the flag.
        listener.stop();
        assertFalse(listener.isStarted(), "Listener should report not started after stop()");
        // Start again.
        listener.start();
        assertTrue(listener.isStarted(), "Listener should be started again after calling start() post‑stop");
    }

//     @Test
//     @DisplayName("list size remains unchanged after stop() followed by start()")
//     void listUnchangedAfterStopAndStart() {
//         // Populate the list with a dummy status to ensure we can detect modifications.
//         Status dummyStatus = new Status() {
// 
//             @Override
//             public String getMessage() {
//                 return "dummy";
//             }
// 
//             @Override
//             public int getLevel() {
//                 return 0;
//             }
// 
//             @Override
//             public String getOrigin() {
//                 return "test";
//             }
// 
//             // The Status interface also requires an iterator() method.
//             @Override
//             public Iterator<Status> iterator() {
//                 return Collections.emptyIterator();
//             }
// 
//             // The Status interface requires add and remove methods.
//             @Override
//             public void add(Status status) {
//                 // No‑op for dummy implementation.
//             }
// 
//             @Override
//             public void remove(Status status) {
//                 // No‑op for dummy implementation.
//             }
//         };
//         listener.list.add(dummyStatus);
//         int originalSize = listener.list.size();
//         // Perform stop() then start().
//         listener.stop();
//         listener.start();
//         // Verify the list size is exactly what we started with.
//         assertEquals(originalSize, listener.list.size(), "Status list size must remain unchanged after stop() and start()");
//     }
}