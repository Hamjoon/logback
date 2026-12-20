package ch.qos.logback.core.testUtil;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import ch.qos.logback.core.status.Status;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.junit.jupiter.MockitoExtension;
import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Stream;
import org.junit.jupiter.params.provider.Arguments;
import java.util.Collections;
import java.util.Iterator;

@ExtendWith(MockitoExtension.class)
class TrivialStatusListener_start_Test {

    private TrivialStatusListener listener;

    /**
     * Simple {@link Status} implementation used only for testing.
     */
//     private static class DummyStatus implements Status {

        private final String message;

        private final int level;

        private final long timestamp;

        DummyStatus(int i) {
            this.message = "dummy-" + i;
            this.level = 0;
            this.timestamp = System.currentTimeMillis();
        }

        @Override
        public String getMessage() {
            return message;
        }

        @Override
        public int getLevel() {
            return level;
        }

        @Override
        public Throwable getThrowable() {
            return null;
        }

//         @Override
//         public long getTimeStamp() {
//             return timestamp;
//         }

//         @Override
//         public Object[] getArgumentArray() {
//             return new Object[0];
//         }

//         @Override
//         public String getThreadName() {
//             return Thread.currentThread().getName();
//         }

//         @Override
//         public StackTraceElement[] getCallerData() {
//             return new StackTraceElement[0];
//         }

        /**
         * The {@code Status} interface extends {@link Iterable}, therefore an
         * {@code iterator()} implementation is required. For the purposes of
         * these tests an empty iterator is sufficient.
         */
        @Override
        public Iterator<Status> iterator() {
            return Collections.emptyIterator();
        }

//         @Override
//         public int compareTo(Status o) {
//             return Integer.compare(this.level, o.getLevel());
//         }

        /**
         * The {@code Status} interface defines a {@code remove(Status)} method that
         * returns {@code boolean}. For the dummy implementation we simply ignore the
         * call and return {@code false}.
         */
        @Override
        public boolean remove(Status status) {
            // no‑op for test purposes
            return false;
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh instance before each test.
        listener = new TrivialStatusListener();
    }

    @AfterEach
    void teardownAfterEach() {
        // Help GC and ensure no state leaks between tests.
        listener = null;
    }

    /**
     * Populates the listener's {@code list} with {@code count} dummy {@link Status}
     * objects. The method does not start the listener.
     */
    private void addDummyStatuses(int count) {
        for (int i = 0; i < count; i++) {
            Status dummy = new DummyStatus(i);
            listener.addStatusEvent(dummy);
        }
    }

    /**
     * Returns the current value of the package‑private {@code start} field via
     * reflection. This is used in test cases that need to verify the internal flag
     * directly (as opposed to the public {@code isStarted()} accessor).
     */
    private boolean getInternalStartFlag() throws Exception {
        Field f = TrivialStatusListener.class.getDeclaredField("start");
        f.setAccessible(true);
        return f.getBoolean(listener);
    }

    // -----------------------------------------------------------------
    static Stream<Arguments> provideStartScenarios() {
        return // (alreadyStarted, listSizeBefore, expectedSizeAfter)
        Stream.of(Arguments.of(false, 0, 0), Arguments.of(false, 3, 3), Arguments.of(true, 2, 2));
    }

    @Test
    void start_setsStartedFlag() {
        // When: start() is invoked
        listener.start();
        // Then: the listener reports that it has been started.
        assertTrue(listener.isStarted(), "Listener should be started after calling start()");
    }

    // -----------------------------------------------------------------
    @Test
    void start_setsStartedFlag_andKeepsListEmpty() {
        // freshly created listener → list is empty
        assertTrue(listener.list.isEmpty(), "Pre‑condition: list should be empty");
        listener.start();
        assertTrue(listener.isStarted(), "Listener should be started after start()");
        assertTrue(listener.list.isEmpty(), "List must remain empty after start()");
    }

    @Test
    void start_onAlreadyStartedListener_keepsListSize() {
        // prepare a started listener with two status objects
        addDummyStatuses(2);
        // now started and list size = 2
        listener.start();
        // capture size before second start
        int sizeBefore = listener.list.size();
        // second start – should be idempotent
        listener.start();
        assertTrue(listener.isStarted(), "Listener must stay started");
        assertEquals(sizeBefore, listener.list.size(), "List size must stay unchanged after a second start()");
    }

    @Test
    void start_isIdempotent_noExceptionThrown() {
        assertDoesNotThrow(() -> {
            // call start many times – should never throw
            for (int i = 0; i < 5; i++) {
                listener.start();
            }
        });
    }

    // -----------------------------------------------------------------
    @Test
    void start_transitionsFlag_falseToTrue_andKeepsEmptyList() throws Exception {
        // start flag is false initially (package‑private field)
        assertFalse(getInternalStartFlag(), "Pre‑condition: internal start flag must be false");
        assertTrue(listener.list.isEmpty(), "Pre‑condition: list must be empty");
        listener.start();
        assertTrue(listener.isStarted(), "Listener should report started");
        assertTrue(getInternalStartFlag(), "Internal start flag must be true after start()");
        assertTrue(listener.list.isEmpty(), "List must stay empty");
    }

    @Test
    void start_transitionsFlag_falseToTrue_withExistingStatuses() throws Exception {
        // populate with three statuses while flag is still false
        addDummyStatuses(3);
        assertEquals(3, listener.list.size(), "Pre‑condition: list should contain 3 elements");
        assertFalse(getInternalStartFlag(), "Pre‑condition: internal start flag must be false");
        listener.start();
        assertTrue(listener.isStarted(), "Listener should be started");
        assertTrue(getInternalStartFlag(), "Internal start flag must be true after start()");
        assertEquals(3, listener.list.size(), "List size must remain 3 after start()");
    }

    // -----------------------------------------------------------------
    @Test
    void start_keepsSameListReference_whenInitiallyEmpty() throws Exception {
        List<Status> originalRef = listener.list;
        listener.start();
        assertSame(originalRef, listener.list, "List reference must not be replaced");
        assertTrue(listener.isStarted(), "Listener must be started");
    }

    @Test
    void start_keepsSameListReference_whenAlreadyStartedAndHasElements() throws Exception {
        // add two statuses and start the listener
        addDummyStatuses(2);
        listener.start();
        List<Status> originalRef = listener.list;
        int originalSize = originalRef.size();
        // invoke start again
        listener.start();
        assertSame(originalRef, listener.list, "List reference must stay identical after second start()");
        assertEquals(originalSize, listener.list.size(), "List size must stay unchanged after second start()");
        assertTrue(listener.isStarted(), "Listener must still be started");
    }

    // -----------------------------------------------------------------
    @Test
    void start_afterStop_setsFlagTrueAgain() {
        // start then stop
        listener.start();
        listener.stop();
        // pre‑condition checks
        assertFalse(listener.isStarted(), "Listener should be stopped");
        // start again
        listener.start();
        assertTrue(listener.isStarted(), "Listener must be started again after stop");
        // also verify internal flag via reflection
        assertDoesNotThrow(() -> assertTrue(getInternalStartFlag()));
    }

    @Test
    void start_afterStop_preservesExistingList() throws Exception {
        // add a single status, start, then stop
        addDummyStatuses(1);
        listener.start();
        listener.stop();
        List<Status> originalRef = listener.list;
        int originalSize = originalRef.size();
        // start again
        listener.start();
        assertTrue(listener.isStarted(), "Listener must be started after stop/start cycle");
        assertSame(originalRef, listener.list, "List reference must stay the same after restart");
        assertEquals(originalSize, listener.list.size(), "List size must remain unchanged after restart");
    }

    // -----------------------------------------------------------------
    @Test
    void start_doesNotModifyUnrelatedFields() throws Exception {
        // Record current state of the only mutable fields.
        List<Status> originalListRef = listener.list;
        boolean originalStartFlag = getInternalStartFlag();
        listener.start();
        // Verify expected changes.
        assertTrue(listener.isStarted(), "Listener must be started");
        assertSame(originalListRef, listener.list, "List reference must stay unchanged");
        // No other fields exist, but we still confirm the start flag changed.
        assertEquals(originalStartFlag, false, "Pre‑condition check: internal start flag was false before start()");
    }

    @ParameterizedTest(name = "alreadyStarted={0}, listSizeBefore={1}")
    @MethodSource("provideStartScenarios")
    void start_parameterizedScenarios(boolean alreadyStarted, int listSizeBefore, int expectedSizeAfter) throws Exception {
        // Arrange
        addDummyStatuses(listSizeBefore);
        if (alreadyStarted) {
            listener.start();
        }
        // Act
        // second (or first) start
        listener.start();
        // Assert
        assertTrue(listener.isStarted(), "Listener must be started");
        assertEquals(expectedSizeAfter, listener.list.size(), "List size must remain as expected after start()");
        // internal flag must be true regardless of previous state
        assertTrue(getInternalStartFlag(), "Internal start flag must be true");
    }
}