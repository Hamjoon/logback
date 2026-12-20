package ch.qos.logback.core;

import ch.qos.logback.core.spi.AppenderAttachableImpl;
import java.util.Iterator;
import java.util.stream.Stream;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import static org.junit.jupiter.api.Assertions.*;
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

    /* --------------------------------------------------------------------- *
     *  Argument providers for parameterized tests                           *
     * --------------------------------------------------------------------- */

    private static Stream<Arguments> validSizeProvider() {
        return Stream.of(
                // Default size – keep the default configuration
                Arguments.of("Default queue size", null, AsyncAppenderBase.DEFAULT_QUEUE_SIZE),

                // Custom positive sizes
                Arguments.of("Custom queue size – 1024", 1024, 1024),
                Arguments.of("Custom queue size – minimal positive (1)", 1, 1),

                // Very large size
                Arguments.of("Large queue size – Integer.MAX_VALUE", Integer.MAX_VALUE, Integer.MAX_VALUE),

                // Multiple setQueueSize calls – final value should win
                Arguments.of("Multiple setQueueSize calls – final 256", new int[]{512, 256}, 256),

                // Queue size after lifecycle start/stop – 128
                Arguments.of("Queue size after lifecycle start/stop – 128", 128, 128),

                // Queue size unchanged by appender management – 64
                Arguments.of("Queue size unchanged by appender management – 64", 64, 64)
        );
    }

    private static Stream<Arguments> invalidSizeProvider() {
        return Stream.of(
                Arguments.of("Invalid queue size – negative (-5)", -5),
                Arguments.of("Invalid queue size – zero (0)", 0)
        );
    }

    /* --------------------------------------------------------------------- *
     *  Simple unit tests                                                    *
     * --------------------------------------------------------------------- */

    @Test
    void defaultQueueSizeIsCorrect() {
        int size = asyncAppenderBase.getQueueSize();
        assertEquals(AsyncAppenderBase.DEFAULT_QUEUE_SIZE, size,
                "Default queue size should match the constant DEFAULT_QUEUE_SIZE");
    }

    @Test
    void setQueueSizeChangesValue() {
        int newSize = 512;
        asyncAppenderBase.setQueueSize(newSize);
        assertEquals(newSize, asyncAppenderBase.getQueueSize(),
                "Queue size should reflect the value set via setQueueSize");
    }

    @Test
    void queueSizeIsPreservedAfterStart() {
        int customSize = 1024;
        asyncAppenderBase.setQueueSize(customSize);
        asyncAppenderBase.start();
        assertEquals(customSize, asyncAppenderBase.getQueueSize(),
                "Queue size should remain the same after the appender is started");
    }

    @Test
    void queueSizeIsPreservedAfterStop() {
        asyncAppenderBase.start();
        int customSize = 768;
        asyncAppenderBase.setQueueSize(customSize);
        asyncAppenderBase.stop();
        assertEquals(customSize, asyncAppenderBase.getQueueSize(),
                "Queue size should remain the last set value after stopping the appender");
    }

    @Test
    void setQueueSizeWithNegativeValueKeepsOriginal() {
        int originalSize = asyncAppenderBase.getQueueSize();
        // The implementation throws IllegalArgumentException for non‑positive values,
        // so we catch it and verify the size is unchanged.
        assertThrows(IllegalArgumentException.class, () -> asyncAppenderBase.setQueueSize(-5));
        assertEquals(originalSize, asyncAppenderBase.getQueueSize(),
                "Negative queue size should not alter the current queue size");
    }

    /* --------------------------------------------------------------------- *
     *  Parameterized tests for valid configurations                         *
     * --------------------------------------------------------------------- */

    @ParameterizedTest(name = "{0}")
    @MethodSource("validSizeProvider")
    void validQueueSizeScenarios(String description, Object input, int expectedSize) {
        // Apply the input(s) to the AsyncAppenderBase instance
        if (input instanceof Integer) {
            asyncAppenderBase.setQueueSize((Integer) input);
        } else if (input instanceof int[]) {
            for (int v : (int[]) input) {
                asyncAppenderBase.setQueueSize(v);
            }
        } else if (input == null) {
            // No explicit configuration – keep defaults
        } else {
            fail("Unsupported test input type: " + input);
        }

        // Special handling for lifecycle‑related cases
        if (description.toLowerCase().contains("lifecycle")) {
            asyncAppenderBase.start();
            asyncAppenderBase.stop();
        }

        // Special handling for appender‑management case
        if (description.toLowerCase().contains("appender management")) {
            @SuppressWarnings("unchecked")
            Appender<Integer> mockAppender = mock(Appender.class);
            when(mockAppender.getName()).thenReturn("mock");
            asyncAppenderBase.addAppender(mockAppender);
            asyncAppenderBase.detachAppender(mockAppender);
        }

        // Assert the expected size
        assertEquals(expectedSize, asyncAppenderBase.getQueueSize(),
                "Queue size mismatch for scenario: " + description);
    }

    /* --------------------------------------------------------------------- *
     *  Parameterized tests for invalid configurations                         *
     * --------------------------------------------------------------------- */

    @ParameterizedTest(name = "{0}")
    @MethodSource("invalidSizeProvider")
    void invalidQueueSizeThrowsException(String description, int invalidSize) {
        IllegalArgumentException thrown = assertThrows(IllegalArgumentException.class,
                () -> asyncAppenderBase.setQueueSize(invalidSize),
                "Expected setQueueSize(" + invalidSize + ") to throw IllegalArgumentException");
        // Verify that the size remains the default after the exception
        assertEquals(AsyncAppenderBase.DEFAULT_QUEUE_SIZE, asyncAppenderBase.getQueueSize(),
                "Queue size should remain default after failed setQueueSize");
    }

    @Test
    void queueSizeRemainsDefaultAfterFailedSet() {
        int original = asyncAppenderBase.getQueueSize();
        assertThrows(IllegalArgumentException.class, () -> asyncAppenderBase.setQueueSize(-10));
        assertEquals(original, asyncAppenderBase.getQueueSize(),
                "After catching IllegalArgumentException the queue size must stay at the original default");
    }
}