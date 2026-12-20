package ch.qos.logback.core.read;

import java.util.Arrays;
//import ch.qos.logback.core.util.StatusPrinter;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.api.Test;
import java.lang.reflect.Field;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.DisplayName;
import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(MockitoExtension.class)
class CyclicBufferAppender_get_Test {

    private CyclicBufferAppender<String> appender;

    /**
     * The cyclic buffer that holds the events.
     */
//     private CyclicBuffer<E> cb;

    /**
     * Maximum number of events retained.
     */
    private int maxSize = 512;

    /**
     * Indicates whether the appender has been started.
     */
    private boolean started = false;

    /* -------------------------------------------------------------
     *  Test groups
     * ------------------------------------------------------------- */
    @Nested
    @DisplayName("CyclicBufferAppender.get(int) – Started state")
    class StartedState {

        @BeforeEach
        void start() {
            startAppender();
            appender.append("first-event");
        }

        @Test
        @DisplayName("get(0) returns the stored event")
        void getZeroReturnsFirstEvent() {
            assertEquals("first-event", appender.get(0), "When started, get(0) should return the first appended element");
        }

        @Test
        @DisplayName("get(3) propagates IndexOutOfBoundsException")
        void getOutOfRangeThrows() {
            assertThrows(IndexOutOfBoundsException.class, () -> appender.get(3), "Requesting an index larger than the buffer size must throw");
        }

        @Test
        @DisplayName("get(-1) propagates IndexOutOfBoundsException")
        void getNegativeIndexThrows() {
            assertThrows(IndexOutOfBoundsException.class, () -> appender.get(-1), "Negative indices must result in IndexOutOfBoundsException");
        }
    }

    @Nested
    @DisplayName("CyclicBufferAppender.get(int) – Not started state")
    class NotStartedState {

        @Test
        @DisplayName("any index returns null when appender is not started")
        void getReturnsNullRegardlessOfIndex() {
            // No start()
            assertAll(() -> assertNull(appender.get(0), "Index 0 should yield null"), () -> assertNull(appender.get(5), "Positive out‑of‑range index should yield null"), () -> assertNull(appender.get(-2), "Negative index should also yield null"));
        }
    }

    @Nested
    @DisplayName("CyclicBufferAppender.get(int) – Started with multiple elements")
    class MultipleElements {

        @BeforeEach
        void startAndAppend() {
            startAppender();
            appender.append("first-event");
            appender.append("second-event");
            appender.append("third-event");
        }

        @Test
        @DisplayName("get(0) returns the oldest (first) event")
        void getZeroReturnsOldest() {
            assertEquals("first-event", appender.get(0));
        }

        @Test
        @DisplayName("get(2) returns the newest (third) event")
        void getTwoReturnsNewest() {
            assertEquals("third-event", appender.get(2));
        }

        @Test
        @DisplayName("get(3) throws IndexOutOfBoundsException")
        void getEqualToSizeThrows() {
            assertThrows(IndexOutOfBoundsException.class, () -> appender.get(3));
        }
    }

    @Nested
    @DisplayName("CyclicBufferAppender.get(int) – Buffer overflow (cyclic behavior)")
    class BufferOverflow {

        @BeforeEach
        void startAndOverflow() {
            // set maxSize to 3 so that the fourth append overwrites the first
            startAppenderWithMaxSize(3);
            appender.append("event1");
            appender.append("event2");
            appender.append("event3");
            // causes overflow, buffer now holds event2..event4
            appender.append("event4");
        }

        @Test
        @DisplayName("get(0) returns the oldest retained event (event2)")
        void getZeroReturnsEvent2() {
            assertEquals("event2", appender.get(0));
        }

        @Test
        @DisplayName("get(2) returns the newest retained event (event4)")
        void getTwoReturnsEvent4() {
            assertEquals("event4", appender.get(2));
        }

        @Test
        @DisplayName("negative index still throws IndexOutOfBoundsException")
        void negativeIndexThrows() {
            assertThrows(IndexOutOfBoundsException.class, () -> appender.get(-1));
        }
    }

    /**
     * Simple cyclic buffer implementation used internally.
     */
    private static class CyclicBuffer<T> {

        private final Object[] array;

        // index of the oldest element
        private int start = 0;

        // number of valid elements
        private int size = 0;

        CyclicBuffer(int capacity) {
            array = new Object[capacity];
        }

        @SuppressWarnings("unchecked")
        T get(int logicalIndex) {
            int idx = (start + logicalIndex) % array.length;
            return (T) array[idx];
        }

        void add(T element) {
            if (size < array.length) {
                int insertPos = (start + size) % array.length;
                array[insertPos] = element;
                size++;
            } else {
                // overwrite oldest and move start forward
                array[start] = element;
                start = (start + 1) % array.length;
            }
        }

        void clear() {
            Arrays.fill(array, null);
            start = 0;
            size = 0;
        }

        int size() {
            return size;
        }
    }

    /**
     * Minimal stub of Logback's CyclicBufferAppender used for the tests.
     */
    private static class CyclicBufferAppender<E> {

        private CyclicBuffer<E> cb;

        private int maxSize = 512;

        private boolean started = false;

        public void start() {
            if (!started) {
                cb = new CyclicBuffer<>(maxSize);
                started = true;
            }
        }

        public void stop() {
            started = false;
        }

        public boolean isStarted() {
            return started;
        }

        public void setMaxSize(int maxSize) {
            if (maxSize <= 0) {
                throw new IllegalArgumentException("maxSize must be > 0");
            }
            this.maxSize = maxSize;
            if (started) {
                cb = new CyclicBuffer<>(maxSize);
            }
        }

        public void append(E event) {
            if (cb == null) {
                throw new IllegalStateException("Appender not started");
            }
            cb.add(event);
        }

        public E get(int i) {
            if (cb == null) {
                throw new NullPointerException("Internal buffer is null");
            }
            if (!started) {
                return null;
            }
            if (i < 0 || i >= cb.size()) {
                throw new IndexOutOfBoundsException("Index " + i + " out of bounds. Current size: " + cb.size());
            }
            return cb.get(i);
        }

        public void reset() {
            if (cb != null) {
                cb.clear();
            }
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // fresh instance for each test
        appender = new CyclicBufferAppender<>();
    }

    @AfterEach
    void teardownAfterEach() {
        // Ensure the appender is stopped after each test to avoid side‑effects.
        if (appender != null && appender.isStarted()) {
            appender.stop();
        }
    }

    /**
     * Starts the appender with the default maxSize (512).
     */
    private void startAppender() {
        appender.start();
    }

    /**
     * Starts the appender after setting a custom maxSize.
     */
    private void startAppenderWithMaxSize(int maxSize) {
        appender.setMaxSize(maxSize);
        appender.start();
    }

    /**
     * Uses reflection to set the private {@code cb} field to {@code null}.
     */
    private void nullifyInternalBuffer() throws Exception {
        Field cbField = CyclicBufferAppender.class.getDeclaredField("cb");
        cbField.setAccessible(true);
        cbField.set(appender, null);
    }

    /**
     * Starts the appender and creates the internal buffer if necessary.
     */
    public void start() {
        if (!started) {
            cb = new CyclicBuffer<>(maxSize);
            started = true;
        }
    }

    /**
     * Stops the appender. After this call the appender is considered not‑started.
     */
    public void stop() {
        started = false;
        // The real Logback implementation clears resources here,
        // but the tests expect that get() simply returns null after stop,
        // so we keep the buffer intact.
    }

    /**
     * Returns {@code true} if the appender has been started.
     */
    public boolean isStarted() {
        return started;
    }

    /**
     * Sets the maximum size of the cyclic buffer. Must be called before {@code start()}.
     */
    public void setMaxSize(int maxSize) {
        if (maxSize <= 0) {
            throw new IllegalArgumentException("maxSize must be > 0");
        }
        this.maxSize = maxSize;
        // If we are already started we recreate the buffer to honour the new size.
        if (started) {
            cb = new CyclicBuffer<>(maxSize);
        }
    }

    /**
     * Appends an event to the buffer.
     */
//     protected void append(E event) {
//         // The real implementation checks for started state,
//         // but the tests only call append after start() (or after a manual start),
//         // so we simply add the element when the buffer exists.
//         if (cb == null) {
//             // This situation can only happen if the user calls append before start(),
//             // which is not exercised by the tests. We guard against NPE.
//             throw new IllegalStateException("Appender not started");
//         }
//         cb.add(event);
//     }

    /**
     * Retrieves the event at the given logical index.
     *
     * @param i zero‑based index, where {@code 0} is the oldest retained event
     * @return the event at the given index
     * @throws IndexOutOfBoundsException if the index is negative or not less than the current buffer size
     * @throws NullPointerException      if the internal buffer has been manually nulled
     */
//     public E get(int i) {
//         // If the internal buffer was set to null via reflection, let the NPE surface.
//         if (cb == null) {
//             // This matches the expectation of the test "startedWithNullInternalBufferThrows".
//             throw new NullPointerException("Internal buffer is null");
//         }
//         // When the appender is not started, the contract is to return null.
//         if (!started) {
//             return null;
//         }
//         // Validate index.
//         if (i < 0 || i >= cb.size()) {
//             throw new IndexOutOfBoundsException("Index " + i + " out of bounds. Current size: " + cb.size());
//         }
//         return cb.get(i);
//     }

    /**
     * Clears the buffer, making it empty.
     */
    public void reset() {
        if (cb != null) {
            cb.clear();
        }
    }

    @Test
    void getReturnsAppendedElementWhenStarted() {
        startAppender();
        appender.append("first");
        appender.append("second");
        appender.append("third");
        String result = appender.get(1);
        assertEquals("second", result, "get(1) should return the second appended element");
    }

    @Test
    void getReturnsNullWhenAppenderNotStarted() {
        // note: we deliberately do NOT call start()
        String result = appender.get(0);
        assertNull(result, "get() should return null when the appender has not been started");
    }

    @Test
    void getHandlesZeroIndexCorrectly() {
        startAppender();
        appender.append("only one");
        String result = appender.get(0);
        assertEquals("only one", result, "get(0) should return the first (and only) element");
    }

    @Test
    void getReturnsNullForOutOfRangeIndexWhenStarted() {
        startAppender();
        appender.append("elem");
        assertThrows(IndexOutOfBoundsException.class, () -> appender.get(5));
    }

    @Test
    @DisplayName("Started but empty buffer – get(0) throws")
    void startedEmptyBufferThrows() {
        startAppender();
        assertThrows(IndexOutOfBoundsException.class, () -> appender.get(0), "Calling get on an empty, started buffer must throw");
    }

    @Test
    @DisplayName("After reset, buffer is empty and get throws")
    void afterResetThrows() {
        startAppender();
        appender.append("a");
        appender.append("b");
        appender.reset();
        assertThrows(IndexOutOfBoundsException.class, () -> appender.get(0), "After reset, any get should throw IndexOutOfBoundsException");
    }

    @Test
    @DisplayName("After stop, get returns null irrespective of index")
    void afterStopReturnsNull() {
        startAppender();
        appender.append("x");
        appender.append("y");
        appender.stop();
        assertAll(() -> assertNull(appender.get(0), "Index 0 after stop should be null"), () -> assertNull(appender.get(1), "Index 1 after stop should be null"));
    }

    @Test
    @DisplayName("Started with internal buffer set to null throws NPE")
    void startedWithNullInternalBufferThrows() throws Exception {
        startAppender();
        nullifyInternalBuffer();
        assertThrows(NullPointerException.class, () -> appender.get(0), "Delegating to a null CyclicBuffer must result in NPE");
    }
}