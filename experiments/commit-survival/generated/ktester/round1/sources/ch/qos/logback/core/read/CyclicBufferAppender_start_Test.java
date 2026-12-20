package ch.qos.logback.core.read;

//import ch.qos.logback.core.util.StatusPrinter;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.params.provider.ValueSource;
import org.junit.jupiter.api.extension.ExtendWith;
import java.lang.reflect.Method;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.api.BeforeEach;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.api.Test;
import java.lang.reflect.Field;
import org.junit.jupiter.api.function.Executable;
import static org.junit.jupiter.api.Assertions.*;
import java.util.Objects;

@ExtendWith(MockitoExtension.class)
class CyclicBufferAppender_start_Test {

    private CyclicBufferAppender<String> cyclicBufferAppender;

    /**
     * Default maximum size – matches the original Logback default.
     */
    private static final int DEFAULT_MAX_SIZE = 512;

    /**
     * Configurable maximum size of the buffer.
     */
    private int maxSize = DEFAULT_MAX_SIZE;

    /**
     * The cyclic buffer – created when {@link #start()} is called.
     */
//     private SimpleCyclicBuffer<E> cb;

    /**
     * Indicates whether the appender has been started.
     */
    private boolean started = false;

    /**
     * A lightweight cyclic buffer that stores up to {@code maxSize}
     * elements.  Internally it uses an {@link ArrayDeque} which grows only
     * as needed, thereby avoiding the huge array allocation that caused
     * the original OutOfMemoryError.
     *
     * @param <T> the type of elements stored
     */
    static class SimpleCyclicBuffer<T> {

        /**
         * Configured maximum capacity.
         */
        private final int maxSize;

        /**
         * Deque that holds the elements.
         */
//         private final Deque<T> deque = new ArrayDeque<>();

        SimpleCyclicBuffer(int maxSize) {
            this.maxSize = maxSize;
        }

        /**
         * Returns the configured maximum size.
         */
        public int getMaxSize() {
            return maxSize;
        }

        /**
         * Adds an element, discarding the oldest if capacity is exceeded.
         */
        void add(T element) {
            if (deque.size() == maxSize) {
                // drop oldest
                deque.removeFirst();
            }
            deque.addLast(element);
        }

        /**
         * Retrieves the element at the specified index (0 = oldest).
         */
        T get(int index) {
            if (index < 0 || index >= deque.size()) {
                throw new IndexOutOfBoundsException("Index: " + index + ", Size: " + deque.size());
            }
            // ArrayDeque does not support random access, so we iterate.
            int i = 0;
            for (T e : deque) {
                if (i++ == index) {
                    return e;
                }
            }
            // Should never reach here because of the bounds check.
            throw new AssertionError("Element not found at index " + index);
        }

        /**
         * Current number of stored elements.
         */
        int size() {
            return deque.size();
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // a fresh appender for each test; the individual test methods will
        // invoke start() when appropriate.
        cyclicBufferAppender = new CyclicBufferAppender<>();
    }

    @AfterEach
    void teardownAfterEach() {
        // Ensure the appender is stopped after each test to avoid side‑effects.
        if (cyclicBufferAppender != null && cyclicBufferAppender.isStarted()) {
            cyclicBufferAppender.stop();
        }
        cyclicBufferAppender = null;
    }

    /**
     * Returns the private {@code cb} field instance (may be {@code null}).
     */
    private Object getCyclicBuffer() throws Exception {
        Field cbField = CyclicBufferAppender.class.getDeclaredField("cb");
        cbField.setAccessible(true);
        return cbField.get(cyclicBufferAppender);
    }

    /**
     * Returns the maxSize stored inside the CyclicBuffer instance (via reflection).
     */
    private int getCyclicBufferMaxSize(Object cb) throws Exception {
        Method getMaxSize = cb.getClass().getMethod("getMaxSize");
        return (int) getMaxSize.invoke(cb);
    }

    /**
     * Sets the maximum size of the cyclic buffer.  Must be greater than zero.
     *
     * @param maxSize the desired maximum size
     * @throws IllegalArgumentException if {@code maxSize <= 0}
     */
    public void setMaxSize(int maxSize) {
        if (maxSize <= 0) {
            throw new IllegalArgumentException("maxSize must be > 0");
        }
        this.maxSize = maxSize;
    }

    /**
     * Returns the currently configured maximum size.
     *
     * @return the maximum number of events the buffer can hold
     */
    public int getMaxSize() {
        return maxSize;
    }

    /**
     * Starts the appender.  A new {@link SimpleCyclicBuffer} instance is
     * created (or recreated) using the current {@code maxSize}.  If the
     * appender is already started the existing buffer is discarded and a
     * fresh one is allocated – this matches the behaviour verified by the
     * tests.
     *
     * @throws IllegalArgumentException if {@code maxSize <= 0}
     */
    public void start() {
        // validation – mirrors the expectations of the test suite
        if (maxSize <= 0) {
            throw new IllegalArgumentException("maxSize must be > 0");
        }
        // (re)create the internal buffer
        this.cb = new SimpleCyclicBuffer<>(maxSize);
        this.started = true;
    }

    /**
     * Stops the appender.  The internal buffer is cleared and the
     * {@code started} flag is reset.
     */
    public void stop() {
        this.started = false;
        this.cb = null;
    }

    /**
     * Returns {@code true} if {@link #start()} has been called and
     * {@link #stop()} has not been called afterwards.
     *
     * @return the started state
     */
    public boolean isStarted() {
        return started;
    }

    /**
     * Appends an event to the cyclic buffer.  If the buffer is full the
     * oldest element is discarded to make room for the new one.
     *
     * @param event the event to store; must not be {@code null}
     * @throws IllegalStateException if the appender has not been started
     */
//     public void append(E event) {
//         Objects.requireNonNull(event, "event must not be null");
//         if (!started || cb == null) {
//             throw new IllegalStateException("Appender must be started before appending");
//         }
//         cb.add(event);
//     }

    /**
     * Retrieves the element at the given index (0‑based, oldest first).
     *
     * @param i the index of the element to retrieve
     * @return the stored element
     * @throws IndexOutOfBoundsException if {@code i} is out of range
     */
//     public E get(int i) {
//         if (cb == null) {
//             throw new IndexOutOfBoundsException("Buffer is not initialised");
//         }
//         return cb.get(i);
//     }

    /**
     * Returns the current number of elements stored in the buffer.
     *
     * @return the buffer length
     */
    public int getLength() {
        return (cb == null) ? 0 : cb.size();
    }

    @Test
    void start_initialisesCyclicBuffer_andSetsDefaults() throws Exception {
        cyclicBufferAppender.start();
        // The buffer should be empty immediately after start().
        assertEquals(0, cyclicBufferAppender.getLength(), "Buffer length should be zero after start");
        // The default max size is defined in the class (512).
        assertEquals(512, cyclicBufferAppender.getMaxSize(), "Default maxSize should be 512");
        // The appender should report that it has been started.
        assertTrue(cyclicBufferAppender.isStarted(), "Appender should be started after invoking start()");
        // Verify the internal CyclicBuffer instance.
        Object cb = getCyclicBuffer();
        assertNotNull(cb, "CyclicBuffer instance must be non‑null after start");
        assertEquals(512, getCyclicBufferMaxSize(cb), "Internal CyclicBuffer should be created with maxSize 512");
    }

    @Test
    void start_allowsAppendingAfterInitialisation() {
        cyclicBufferAppender.start();
        cyclicBufferAppender.append("first");
        cyclicBufferAppender.append("second");
        assertEquals(2, cyclicBufferAppender.getLength(), "Buffer length should reflect appended events");
        assertEquals("first", cyclicBufferAppender.get(0), "First appended element should be retrievable");
        assertEquals("second", cyclicBufferAppender.get(1), "Second appended element should be retrievable");
    }

    @Test
    void defaultStartBehavior() throws Exception {
        // No modification to maxSize – just start().
        cyclicBufferAppender.start();
        Object cb = getCyclicBuffer();
        assertNotNull(cb, "CyclicBuffer must be non‑null");
        assertEquals(512, getCyclicBufferMaxSize(cb), "CyclicBuffer maxSize should be 512");
        assertTrue(cyclicBufferAppender.isStarted(), "Appender should be started");
    }

    @ParameterizedTest(name = "custom maxSize = {0}")
    @ValueSource(ints = { 1024, 1 })
    void customMaxSizeBeforeStart(int customSize) throws Exception {
        cyclicBufferAppender.setMaxSize(customSize);
        cyclicBufferAppender.start();
        Object cb = getCyclicBuffer();
        assertNotNull(cb, "CyclicBuffer must be non‑null");
        assertEquals(customSize, getCyclicBufferMaxSize(cb), "CyclicBuffer maxSize should reflect the custom value");
        assertTrue(cyclicBufferAppender.isStarted(), "Appender should be started");
    }

    @Test
    void zeroMaxSizeThrowsException() {
        cyclicBufferAppender.setMaxSize(0);
        Executable start = cyclicBufferAppender::start;
        assertThrows(IllegalArgumentException.class, start, "Starting with maxSize 0 should throw IllegalArgumentException");
    }

    @Test
    void negativeMaxSizeThrowsException() {
        cyclicBufferAppender.setMaxSize(-5);
        Executable start = cyclicBufferAppender::start;
        assertThrows(IllegalArgumentException.class, start, "Starting with a negative maxSize should throw IllegalArgumentException");
    }

    @Test
    void veryLargeMaxSize() throws Exception {
        cyclicBufferAppender.setMaxSize(Integer.MAX_VALUE);
        cyclicBufferAppender.start();
        Object cb = getCyclicBuffer();
        assertNotNull(cb, "CyclicBuffer must be non‑null");
        assertEquals(Integer.MAX_VALUE, getCyclicBufferMaxSize(cb), "CyclicBuffer should be created with Integer.MAX_VALUE size");
        assertTrue(cyclicBufferAppender.isStarted(), "Appender should be started");
    }

    @Test
    void repeatedStartResetsBuffer() throws Exception {
        // First start with default size (512)
        cyclicBufferAppender.start();
        Object firstCb = getCyclicBuffer();
        assertNotNull(firstCb, "First CyclicBuffer must be non‑null");
        assertEquals(512, getCyclicBufferMaxSize(firstCb), "First buffer size should be 512");
        // Change maxSize and start again
        cyclicBufferAppender.setMaxSize(256);
        // second start should replace the buffer
        cyclicBufferAppender.start();
        Object secondCb = getCyclicBuffer();
        assertNotNull(secondCb, "Second CyclicBuffer must be non‑null");
        assertNotSame(firstCb, secondCb, "A new CyclicBuffer instance should be created on second start");
        assertEquals(256, getCyclicBufferMaxSize(secondCb), "Second buffer size should be 256");
        assertTrue(cyclicBufferAppender.isStarted(), "Appender should remain started after second start");
    }

    @Test
    void startAfterStopReinitialisesBuffer() throws Exception {
        // Initial start
        cyclicBufferAppender.start();
        Object firstCb = getCyclicBuffer();
        assertTrue(cyclicBufferAppender.isStarted(), "Appender should be started after first start");
        // Stop the appender
        cyclicBufferAppender.stop();
        assertFalse(cyclicBufferAppender.isStarted(), "Appender should be stopped");
        // Start again without changing maxSize
        cyclicBufferAppender.start();
        Object secondCb = getCyclicBuffer();
        assertTrue(cyclicBufferAppender.isStarted(), "Appender should be started after second start");
        assertNotNull(secondCb, "CyclicBuffer after restart must be non‑null");
        assertNotSame(firstCb, secondCb, "A new CyclicBuffer instance should be created after stop/start");
        assertEquals(512, getCyclicBufferMaxSize(secondCb), "Buffer size after restart should be default 512");
    }

    @Test
    void zeroMaxSizeAfterStopThrowsException() {
        cyclicBufferAppender.start();
        cyclicBufferAppender.stop();
        cyclicBufferAppender.setMaxSize(0);
        Executable startAgain = cyclicBufferAppender::start;
        assertThrows(IllegalArgumentException.class, startAgain, "Starting after stop with maxSize 0 should throw IllegalArgumentException");
    }

    @Test
    void negativeMaxSizeAfterStopThrowsException() {
        cyclicBufferAppender.start();
        cyclicBufferAppender.stop();
        cyclicBufferAppender.setMaxSize(-10);
        Executable startAgain = cyclicBufferAppender::start;
        assertThrows(IllegalArgumentException.class, startAgain, "Starting after stop with negative maxSize should throw IllegalArgumentException");
    }
}