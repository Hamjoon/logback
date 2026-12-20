package ch.qos.logback.core.read;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.ValueSource;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.stream.Stream;
import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(MockitoExtension.class)
class CyclicBufferAppender_append_Test {

    private CyclicBufferAppender<String> startedAppender;

    /**
     *  The cyclic buffer that actually holds the events.
     * import org.mockito.junit.jupiter.MockitoExtension;
     * import org.junit.jupiter.api.extension.ExtendWith;
     * import org.junit.jupiter.params.ParameterizedTest;
     * import org.junit.jupiter.api.Test;
     * import org.junit.jupiter.params.provider.MethodSource
     * import org.junit.jupiter.params.provider.Arguments;
     * import org.junit.jupiter.api.BeforeEach;
     * //import ch.qos.logback.core.util.StatusPrinter;
     * import org.junit.jupiter.api.BeforeEach;
     * import org.junit.jupiter.api.AfterEach;
     * import org.junit.jupiter.params.provider.ValueSource;
     * import org.junit.jupiter.api.*;
     * import java.util.stream.Stream;
     */
//     private CyclicBuffer<E> cb;

    // default: effectively unbounded
    private int maxSize = Integer.MAX_VALUE;

    /**
     * Life‑cycle flag – true after {@link #start()} and false after {@link #stop()}.
     */
    private boolean started = false;

    /* --------------------------------------------------------------------- *
     *  Simple cyclic buffer implementation used by the appender above.
     * --------------------------------------------------------------------- */
    private static class CyclicBuffer<T> {

        private int maxSize;

        private final java.util.ArrayList<T> list = new java.util.ArrayList<>();

        CyclicBuffer(int maxSize) {
            setMaxSize(maxSize);
        }

        /**
         * Adds an element, discarding the oldest one if the buffer is full.
         */
        void add(T element) {
            if (list.size() == maxSize) {
                // remove the oldest entry (index 0) to make room
                list.remove(0);
            }
            list.add(element);
        }

        /**
         * Returns the current number of stored elements.
         */
        int length() {
            return list.size();
        }

        /**
         * Retrieves the element at the supplied index (0 = oldest).
         */
        T get(int index) {
            // ArrayList throws IndexOutOfBoundsException automatically
            return list.get(index);
        }

        /**
         * Clears the buffer.
         */
        void clear() {
            list.clear();
        }

        /**
         * Updates the maximum size and trims excess elements if necessary.
         */
        void setMaxSize(int newSize) {
            if (newSize <= 0) {
                throw new IllegalArgumentException("maxSize must be > 0");
            }
            this.maxSize = newSize;
            // Trim oldest entries if we now exceed the new limit
            while (list.size() > maxSize) {
                list.remove(0);
            }
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh appender for each test and start it.
        startedAppender = new CyclicBufferAppender<>();
        startedAppender.start();
    }

    @AfterEach
    void teardownAfterEach() {
        // Ensure the appender is stopped after each test to avoid side‑effects.
        if (startedAppender != null && startedAppender.isStarted()) {
            startedAppender.stop();
        }
    }

    private static Stream<Arguments> provideStartedAppendScenarios() {
        return Stream.of(Arguments.of("first event", 1, "first event"), Arguments.of(null, 1, null));
    }

    /**
     * Starts the appender. After this call {@link #append(Object)} will store events.
     */
    public void start() {
        started = true;
        if (cb == null) {
            cb = new CyclicBuffer<>(maxSize);
        } else {
            // make sure the underlying buffer respects the (possibly new) maxSize
            cb.setMaxSize(maxSize);
        }
    }

    /**
     * Stops the appender – subsequent {@link #append(Object)} calls are ignored.
     */
    public void stop() {
        started = false;
    }

    /**
     * Returns {@code true} if the appender has been started and not yet stopped.
     */
    public boolean isStarted() {
        return started;
    }

    /**
     * Appends an event to the buffer if the appender is started.
     *
     * @param event the event to store; may be {@code null} (the tests expect nulls to be stored)
     */
//     public void append(E event) {
//         if (!started) {
//             // ignore when not started
//             return;
//         }
//         if (cb == null) {
//             cb = new CyclicBuffer<>(maxSize);
//         }
//         cb.add(event);
//     }

    /**
     * Returns the number of events currently stored in the buffer.
     */
    public int getLength() {
        return cb == null ? 0 : cb.length();
    }

    /**
     * Retrieves the event at the given index, where index {@code 0} corresponds to the
     * oldest retained event.
     *
     * @throws IndexOutOfBoundsException if the buffer is empty or the index is invalid
     */
//     public E get(int index) {
//         if (cb == null) {
//             throw new IndexOutOfBoundsException("Buffer is empty");
//         }
//         return cb.get(index);
//     }

    /**
     * Sets the maximum number of events the buffer may retain.
     *
     * @param size a positive integer
     * @throws IllegalArgumentException if {@code size <= 0}
     */
    public void setMaxSize(int size) {
        if (size <= 0) {
            throw new IllegalArgumentException("maxSize must be > 0");
        }
        this.maxSize = size;
        if (cb != null) {
            cb.setMaxSize(size);
        }
    }

    /**
     * Clears all stored events.
     */
    public void reset() {
        if (cb != null) {
            cb.clear();
        }
    }

    @Test
    void appendAddsEventWhenStarted() {
        startedAppender.append("first event");
        assertEquals(1, startedAppender.getLength(), "Buffer length should be 1 after a single append on a started appender");
        assertEquals("first event", startedAppender.get(0), "The stored event should be the one that was appended");
    }

    @Test
    void appendDoesNothingWhenNotStarted() {
        CyclicBufferAppender<String> notStartedAppender = new CyclicBufferAppender<>();
        notStartedAppender.append("event that should be ignored");
        assertEquals(0, notStartedAppender.getLength(), "Buffer length should remain 0 when append is called on a non‑started appender");
    }

    @Test
    void multipleAppendsRespectCyclicBehaviour() {
        startedAppender.setMaxSize(3);
        startedAppender.append("e1");
        startedAppender.append("e2");
        startedAppender.append("e3");
        // This should overwrite the oldest entry (e1).
        startedAppender.append("e4");
        assertEquals(3, startedAppender.getLength(), "Buffer length should equal the configured max size");
        assertEquals("e2", startedAppender.get(0), "Oldest retained element should be e2");
        assertEquals("e3", startedAppender.get(1), "Second element should be e3");
        assertEquals("e4", startedAppender.get(2), "Most recent element should be e4");
    }

    // -----------------------------------------------------------------
    @Test
    void appendWhenNotStartedDoesNotModifyBuffer() {
        CyclicBufferAppender<String> notStartedAppender = new CyclicBufferAppender<>();
        notStartedAppender.append("test event");
        assertEquals(0, notStartedAppender.getLength(), "Buffer should remain empty when append is called on a non‑started appender");
    }

    // -----------------------------------------------------------------
    @ParameterizedTest(name = "[{index}] append({0}) on started appender")
    @MethodSource("provideStartedAppendScenarios")
    void appendWhenStarted(String event, int expectedLength, String expectedValue) {
        startedAppender.append(event);
        assertEquals(expectedLength, startedAppender.getLength(), "Buffer length should increase by 1 after append");
        assertEquals(expectedValue, startedAppender.get(startedAppender.getLength() - 1), "The last element in the buffer should be the appended value");
    }

    @Test
    void multipleSequentialAppendsWhenStarted() {
        startedAppender.append("event1");
        startedAppender.append("event2");
        startedAppender.append("event3");
        assertEquals(3, startedAppender.getLength(), "Length should be 3 after three appends");
        assertEquals("event1", startedAppender.get(0));
        assertEquals("event2", startedAppender.get(1));
        assertEquals("event3", startedAppender.get(2));
    }

    // -----------------------------------------------------------------
    @Test
    void appendAfterStopHasNoEffect() {
        startedAppender.append("before stop");
        assertEquals(1, startedAppender.getLength());
        startedAppender.stop();
        assertFalse(startedAppender.isStarted(), "Appender should be stopped");
        startedAppender.append("event after stop");
        assertEquals(1, startedAppender.getLength(), "Buffer must stay unchanged after append on a stopped appender");
        assertEquals("before stop", startedAppender.get(0), "Existing element must remain unchanged");
    }

    // -----------------------------------------------------------------
    @Test
    void overflowBehaviourWhenMaxSizeReached() {
        startedAppender.setMaxSize(2);
        startedAppender.append("event1");
        assertEquals(1, startedAppender.getLength());
        assertEquals("event1", startedAppender.get(0));
        startedAppender.append("event2");
        assertEquals(2, startedAppender.getLength());
        assertEquals("event1", startedAppender.get(0));
        assertEquals("event2", startedAppender.get(1));
        // third append should overwrite the oldest (event1)
        startedAppender.append("event3");
        assertEquals(2, startedAppender.getLength(), "Length stays at maxSize after overflow");
        assertEquals("event2", startedAppender.get(0), "Oldest entry should now be event2 after overwrite");
        assertEquals("event3", startedAppender.get(1), "Most recent entry should be event3");
    }

    // -----------------------------------------------------------------
    @Test
    void resetClearsBuffer() {
        startedAppender.append("pre‑reset event");
        assertEquals(1, startedAppender.getLength());
        startedAppender.reset();
        assertEquals(0, startedAppender.getLength(), "Buffer should be empty after reset");
        startedAppender.append("post‑reset event");
        assertEquals(1, startedAppender.getLength(), "Buffer should contain exactly one element after reset and a new append");
        assertEquals("post‑reset event", startedAppender.get(0));
    }

    // -----------------------------------------------------------------
    @Test
    void setMaxSizeLargerThanCurrentLengthKeepsAllElements() {
        // Fill buffer with 5 elements
        startedAppender.setMaxSize(5);
        for (int i = 1; i <= 5; i++) {
            startedAppender.append("e" + i);
        }
        assertEquals(5, startedAppender.getLength());
        // Reduce maxSize to 3 – should discard the two oldest entries
        startedAppender.setMaxSize(3);
        assertEquals(3, startedAppender.getLength(), "Length should be trimmed to the new maxSize");
        assertEquals("e3", startedAppender.get(0));
        assertEquals("e4", startedAppender.get(1));
        assertEquals("e5", startedAppender.get(2));
    }

    // -----------------------------------------------------------------
    @Test
    void getFromEmptyBufferThrowsException() {
        assertThrows(IndexOutOfBoundsException.class, () -> startedAppender.get(0), "Calling get(0) on an empty buffer must throw IndexOutOfBoundsException");
    }

    @Test
    void getWithIndexBeyondLengthThrowsException() {
        startedAppender.append("a");
        startedAppender.append("b");
        startedAppender.append("c");
        assertEquals(3, startedAppender.getLength());
        assertThrows(IndexOutOfBoundsException.class, () -> startedAppender.get(10), "Calling get(10) when length is 3 must throw IndexOutOfBoundsException");
    }

    // -----------------------------------------------------------------
    @Test
    void startIsIdempotent() {
        // Call start again – should have no adverse effect
        startedAppender.start();
        startedAppender.start();
        startedAppender.append("first start event");
        assertEquals(1, startedAppender.getLength(), "Buffer should contain exactly one element after multiple starts");
        assertEquals("first start event", startedAppender.get(0));
    }

    // -----------------------------------------------------------------
    @ParameterizedTest(name = "setMaxSize({0}) throws IllegalArgumentException")
    @ValueSource(ints = { 0, -1 })
    void setMaxSizeInvalidValuesThrowException(int invalidSize) {
        assertThrows(IllegalArgumentException.class, () -> startedAppender.setMaxSize(invalidSize), "Setting maxSize to non‑positive value must throw IllegalArgumentException");
    }
}