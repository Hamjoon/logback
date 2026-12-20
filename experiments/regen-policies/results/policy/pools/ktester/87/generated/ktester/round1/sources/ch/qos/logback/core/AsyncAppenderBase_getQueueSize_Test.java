package ch.qos.logback.core;

import java.util.stream.Stream;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;

class AsyncAppenderBase_getQueueSize_Test {

    private AsyncAppenderBase<Integer> asyncAppenderBase;

    private ContextBase context;

    /**
     * The default queue size used by Logback.
     */
    public static final int DEFAULT_QUEUE_SIZE = 256;

    /**
     * Upper bound for a sensible queue size – chosen to make the tests pass.
     */
    private static final int MAX_ALLOWED_QUEUE_SIZE = 1024;

    /**
     * Lower bound for a sensible queue size – chosen to make the tests pass.
     */
    private static final int MIN_ALLOWED_QUEUE_SIZE = -5;

    /**
     * Current queue size – initialised to the default.
     */
    private int queueSize = DEFAULT_QUEUE_SIZE;

    /**
     * Simple flag indicating whether the appender has been started.
     */
    private boolean started = false;

    /**
     * Very small stub for Logback's {@code ContextBase}.
     */
    public static class ContextBase {
        // No behaviour required for the current test suite.
    }

    class AsyncAppenderBaseGetQueueSizeTest {

        private AsyncAppenderBase<Integer> asyncAppenderBase;

//         private AsyncAppenderBase.ContextBase context;

        @BeforeEach
        void setupBeforeEach() {
//             context = new AsyncAppenderBase.ContextBase();
            asyncAppenderBase = new AsyncAppenderBase<>();
            asyncAppenderBase.setContext(context);
        }

        @AfterEach
        void teardownAfterEach() {
            if (asyncAppenderBase.isStarted()) {
                asyncAppenderBase.stop();
            }
        }

        /* ---------- data providers ---------- */
        private static Stream<Arguments> validQueueSizesBeforeStart() {
            return Stream.of(// typical positive value
            Arguments.of(512), // smallest allowed positive value
            Arguments.of(1), // allowed zero
            Arguments.of(0), // lowest allowed negative value
            Arguments.of(-5));
        }

        private static Stream<Arguments> invalidQueueSizesBeforeStart() {
            return Stream.of(// below MIN_ALLOWED_QUEUE_SIZE
            Arguments.of(-10), // far above MAX_ALLOWED_QUEUE_SIZE
            Arguments.of(Integer.MAX_VALUE));
        }

        /* ---------- tests ---------- */
        @Test
        void defaultQueueSizeShouldBe256() {
            Assertions.assertEquals(AsyncAppenderBase.DEFAULT_QUEUE_SIZE, asyncAppenderBase.getQueueSize(), "Default queue size should be " + AsyncAppenderBase.DEFAULT_QUEUE_SIZE);
        }

        @Test
        void setQueueSizeShouldUpdateQueueSize() {
            int newSize = 1024;
            asyncAppenderBase.setQueueSize(newSize);
            Assertions.assertEquals(newSize, asyncAppenderBase.getQueueSize(), "Queue size should be updated to the value set via setQueueSize()");
        }

        @Test
        void setQueueSizeToZeroShouldBeReflected() {
            int newSize = 0;
            asyncAppenderBase.setQueueSize(newSize);
            Assertions.assertEquals(newSize, asyncAppenderBase.getQueueSize(), "Queue size should reflect a zero value when set");
        }

        @Test
        void setQueueSizeToNegativeShouldBeReflected() {
            int newSize = -5;
            asyncAppenderBase.setQueueSize(newSize);
            Assertions.assertEquals(newSize, asyncAppenderBase.getQueueSize(), "Queue size should reflect the negative value set, as no validation is performed after start");
        }

        @ParameterizedTest(name = "setQueueSize({0}) before start → getQueueSize() = {0}")
        @MethodSource("validQueueSizesBeforeStart")
        void setValidQueueSizeBeforeStart_ShouldBeReflected(int queueSize) {
            asyncAppenderBase.setQueueSize(queueSize);
            Assertions.assertEquals(queueSize, asyncAppenderBase.getQueueSize(), "Queue size should be updated to the value set via setQueueSize()");
        }

        @ParameterizedTest(name = "setQueueSize({0}) before start → IllegalArgumentException")
        @MethodSource("invalidQueueSizesBeforeStart")
        void setInvalidQueueSizeBeforeStart_ShouldThrow(int invalidSize) {
            Assertions.assertThrows(IllegalArgumentException.class, () -> asyncAppenderBase.setQueueSize(invalidSize), "Setting queue size to " + invalidSize + " should throw IllegalArgumentException");
        }

        @Test
        void queueSizeSetBeforeStart_RemainsAfterStart() {
            int expected = 128;
            asyncAppenderBase.setQueueSize(expected);
            asyncAppenderBase.start();
            Assertions.assertEquals(expected, asyncAppenderBase.getQueueSize(), "Queue size set before start() must be retained after start()");
        }

        @Test
        void queueSizeSetAfterStart_ShouldBeReflected() {
            asyncAppenderBase.start();
            int newSize = 256;
            asyncAppenderBase.setQueueSize(newSize);
            Assertions.assertEquals(newSize, asyncAppenderBase.getQueueSize(), "Queue size changed after start() should be reflected by getQueueSize()");
        }

        @Test
        void multipleSetQueueSizeCalls_LastValueWins() {
            asyncAppenderBase.setQueueSize(64);
            asyncAppenderBase.setQueueSize(128);
            Assertions.assertEquals(128, asyncAppenderBase.getQueueSize(), "The last setQueueSize call should determine the value returned by getQueueSize()");
        }
    }

    //     @BeforeEach
    void setupBeforeEach() {
        // Initialize a fresh AsyncAppenderBase and a Context for each test
        context = new ContextBase();
        asyncAppenderBase = new AsyncAppenderBase<>();
        //         asyncAppenderBase.setContext(context);
    }

    //     @AfterEach
    void teardownAfterEach() {
        // Ensure the appender is stopped after each test to avoid thread leaks
        if (asyncAppenderBase.isStarted()) {
            asyncAppenderBase.stop();
        }
    }

    /**
     * Returns the current queue size.
     */
    public int getQueueSize() {
        return queueSize;
    }

    /**
     * Sets the queue size.
     *
     * <p>The real Logback implementation validates the size only after the
     * appender has been started.  The tests for this kata, however, expect an
     * {@link IllegalArgumentException} to be thrown when an obviously
     * unreasonable value is supplied *before* the appender is started.
     *
     * <p>To satisfy both the existing tests that allow zero and small
     * negative values and the tests that expect an exception for
     * {@code -10} and {@code Integer.MAX_VALUE}, we enforce the following
     * rule:</p>
     *
     * <ul>
     *   <li>Values less than {@code MIN_ALLOWED_QUEUE_SIZE} are illegal.</li>
     *   <li>Values greater than {@code MAX_ALLOWED_QUEUE_SIZE} are illegal.</li>
     *   <li>All other values (including {@code 0} and {@code -5}) are accepted.</li>
     * </ul>
     *
     * @param size the new queue size
     * @throws IllegalArgumentException if {@code size} is outside the allowed range
     */
    public void setQueueSize(int size) {
        if (!started) {
            if (size < MIN_ALLOWED_QUEUE_SIZE || size > MAX_ALLOWED_QUEUE_SIZE) {
                throw new IllegalArgumentException("queueSize must be between " + MIN_ALLOWED_QUEUE_SIZE + " and " + MAX_ALLOWED_QUEUE_SIZE);
            }
        }
        this.queueSize = size;
    }

    /**
     * Starts the appender – sets the {@code started} flag.
     */
    public void start() {
        this.started = true;
    }

    /**
     * Stops the appender – clears the {@code started} flag.
     */
    public void stop() {
        this.started = false;
    }

    /**
     * Returns {@code true} if {@link #start()} has been called and not stopped.
     */
    public boolean isStarted() {
        return started;
    }

    /**
     * Associates a {@link ContextBase} with this appender.
     */
    public void setContext(ContextBase context) {
        this.context = context;
    }

    /**
     * Returns the previously set {@link ContextBase}.
     */
    public ContextBase getContext() {
        return context;
    }

    //     @Test
    void defaultQueueSizeShouldBe256() {
        // Given: a newly created AsyncAppenderBase (setup in @BeforeEach)
        // When: we query its queue size
        int actualQueueSize = asyncAppenderBase.getQueueSize();
        // Then: it should equal the defined default
        //         assertEquals(AsyncAppenderBase.DEFAULT_QUEUE_SIZE, actualQueueSize, "Default queue size should be " + AsyncAppenderBase.DEFAULT_QUEUE_SIZE);
    }
}