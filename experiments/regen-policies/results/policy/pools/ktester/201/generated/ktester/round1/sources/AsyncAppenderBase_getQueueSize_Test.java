package ch.qos.logback.core;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import ch.qos.logback.core.Context;
import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.spi.AppenderAttachable;
import ch.qos.logback.core.spi.AppenderAttachableImpl;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.*;
import java.util.stream.Stream;
import static org.mockito.Mockito.*;

class AsyncAppenderBase_getQueueSize_Test {

    private AsyncAppenderBase<Integer> asyncAppenderBase;

    private Context context;

    @BeforeEach
    void setupBeforeEach() {
        context = new ContextBase();
        asyncAppenderBase = new AsyncAppenderBase<>();
        asyncAppenderBase.setContext(context);
    }

    @AfterEach
    void teardownAfterEach() {
        // Ensure the worker thread is stopped if it was started.
        asyncAppenderBase.stop();
    }

    /**
     * Arguments holder for successful size configuration tests.
     */
    private static Stream<Arguments> validSizeProvider() {
        return Stream.of(// Default size – already covered by a dedicated test, but kept for completeness
        Arguments.of("Default queue size", null, AsyncAppenderBase.DEFAULT_QUEUE_SIZE), // Custom positive sizes
        Arguments.of("Custom queue size – 1024", 1024, 1024), Arguments.of("Custom queue size – minimal positive (1)", 1, 1), // Very large size (Integer.MAX_VALUE)
        Arguments.of("Large queue size – Integer.MAX_VALUE", Integer.MAX_VALUE, Integer.MAX_VALUE), // Multiple successive calls – final value should win
        Arguments.of("Multiple setQueueSize calls – final 256", new int[] { 512, 256 }, 256), // After lifecycle start/stop – size must survive
        Arguments.of("Queue size after lifecycle start/stop – 128", 128, 128), // Queue size unchanged by appender management – 64
        Arguments.of("Queue size unchanged by appender management – 64", 64, 64));
    }

    /**
     * Arguments holder for invalid size configuration tests.
     */
    private static Stream<Arguments> invalidSizeProvider() {
        return Stream.of(Arguments.of("Invalid queue size – negative (-5)", -5), Arguments.of("Invalid queue size – zero (0)", 0));
    }

    @Test
    void defaultQueueSizeIsCorrect() {
        // GIVEN a freshly created AsyncAppenderBase
        // WHEN we query its queue size
        int size = asyncAppenderBase.getQueueSize();
        // THEN it should be the documented default
        assertEquals(AsyncAppenderBase.DEFAULT_QUEUE_SIZE, size, "Default queue size should match the constant DEFAULT_QUEUE_SIZE");
    }

    @Test
    void setQueueSizeChangesValue() {
        // GIVEN an AsyncAppenderBase
        int newSize = 512;
        // WHEN we set a new queue size
        asyncAppenderBase.setQueueSize(newSize);
        // THEN getQueueSize should reflect the change
        assertEquals(newSize, asyncAppenderBase.getQueueSize(), "Queue size should reflect the value set via setQueueSize");
    }

    @Test
    void queueSizeIsPreservedAfterStart() {
        // GIVEN an AsyncAppenderBase with a custom queue size
        int customSize = 1024;
        asyncAppenderBase.setQueueSize(customSize);
        // WHEN the appender is started
        asyncAppenderBase.start();
        // THEN the queue size remains unchanged
        assertEquals(customSize, asyncAppenderBase.getQueueSize(), "Queue size should remain the same after the appender is started");
    }

    @Test
    void queueSizeIsPreservedAfterStop() {
        // GIVEN an AsyncAppenderBase that has been started
        asyncAppenderBase.start();
        // AND a custom queue size is set while running
        int customSize = 768;
        asyncAppenderBase.setQueueSize(customSize);
        // WHEN the appender is stopped
        asyncAppenderBase.stop();
        // THEN the queue size still reflects the last set value
        assertEquals(customSize, asyncAppenderBase.getQueueSize(), "Queue size should remain the last set value after stopping the appender");
    }

    @Test
    void setQueueSizeWithNegativeValueKeepsOriginal() {
        // GIVEN an AsyncAppenderBase with the default size
        int originalSize = asyncAppenderBase.getQueueSize();
        // WHEN we attempt to set a negative queue size
        asyncAppenderBase.setQueueSize(-5);
        // THEN the queue size should stay unchanged (the implementation treats negative as undefined)
        assertEquals(originalSize, asyncAppenderBase.getQueueSize(), "Negative queue size should not alter the current queue size");
    }

    @ParameterizedTest(name = "{0}")
    @MethodSource("validSizeProvider")
    void validQueueSizeScenarios(String description, Object input, int expectedSize) {
        // --------------------------------------------------------------
        // Arrange – apply the input(s) to the AsyncAppenderBase instance
        // --------------------------------------------------------------
        if (input instanceof Integer) {
            asyncAppenderBase.setQueueSize((Integer) input);
        } else if (input instanceof int[]) {
            // Apply each value in order, mimicking “multiple setQueueSize calls”
            for (int v : (int[]) input) {
                asyncAppenderBase.setQueueSize(v);
            }
        } else if (input == null) {
            // No explicit configuration – keep defaults
        } else {
            fail("Unsupported test input type: " + input);
        }
        // --------------------------------------------------------------
        // Special handling for lifecycle‑related cases
        // --------------------------------------------------------------
        if (description.contains("lifecycle")) {
            asyncAppenderBase.start();
            asyncAppenderBase.stop();
        }
        // --------------------------------------------------------------
        // Special handling for appender‑management case
        // --------------------------------------------------------------
        if (description.contains("appender management")) {
            // Create a mock Appender and attach/detach it – this must NOT affect the queue size
            @SuppressWarnings("unchecked")
            Appender<Integer> mockAppender = mock(Appender.class);
            when(mockAppender.getName()).thenReturn("mock");
            asyncAppenderBase.addAppender(mockAppender);
            asyncAppenderBase.detachAppender(mockAppender);
        }
        // --------------------------------------------------------------
        // Assert – the getter must return the expected size
        // --------------------------------------------------------------
        assertEquals(expectedSize, asyncAppenderBase.getQueueSize(), "Queue size mismatch for scenario: " + description);
    }

    @ParameterizedTest(name = "{0}")
    @MethodSource("invalidSizeProvider")
    void invalidQueueSizeThrowsException(String description, int invalidSize) {
        // The contract (as per the JSON spec) is that an IllegalArgumentException is thrown.
        IllegalArgumentException thrown = assertThrows(IllegalArgumentException.class, () -> asyncAppenderBase.setQueueSize(invalidSize), "Expected setQueueSize(" + invalidSize + ") to throw IllegalArgumentException");
        // After the exception the internal size must remain unchanged (still default)
        assertEquals(AsyncAppenderBase.DEFAULT_QUEUE_SIZE, asyncAppenderBase.getQueueSize(), "Queue size should remain default after failed setQueueSize");
    }

    /**
     * Additional explicit test for the “queue size remains default after failed set” case.
     */
    @Test
    void queueSizeRemainsDefaultAfterFailedSet() {
        int original = asyncAppenderBase.getQueueSize();
        assertThrows(IllegalArgumentException.class, () -> asyncAppenderBase.setQueueSize(-10));
        assertEquals(original, asyncAppenderBase.getQueueSize(), "After catching IllegalArgumentException the queue size must stay at the original default");
    }
}
