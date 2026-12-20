package ch.qos.logback.core.net.server;

import ch.qos.logback.core.spi.PreSerializationTransformer;
import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

class AbstractServerSocketAppender_getClientQueueSize_Test {

    private TestAppender appender;

    /**
     * Minimal concrete implementation of {@link AbstractServerSocketAppender}
     * required for instantiating the abstract class. All abstract methods are
     * stubbed because they are irrelevant for the {@code getClientQueueSize}
     * behaviour.
     */
    private static class TestAppender extends AbstractServerSocketAppender<String> {

        @Override
        protected PreSerializationTransformer<String> getPST() {
            // No transformation needed for the test
            return null;
        }

        @Override
        protected void postProcessEvent(String event) {
            // No post‑processing needed for the test
        }

        @Override
        protected void append(String event) {
            // No actual appending needed for the test
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        appender = new TestAppender();
    }

    @Test
    void defaultClientQueueSizeIsConstant() {
        // The default value is defined in AbstractServerSocketAppender
        int expected = AbstractServerSocketAppender.DEFAULT_CLIENT_QUEUE_SIZE;
        assertEquals(expected, appender.getClientQueueSize(), "Default client queue size should match the constant defined in the class");
    }

    @Test
    void setClientQueueSizeUpdatesValue() {
        int newSize = 250;
        appender.setClientQueueSize(newSize);
        assertEquals(newSize, appender.getClientQueueSize(), "After setting a new size, getClientQueueSize should return the updated value");
    }

    @Test
    void setClientQueueSizeAcceptsZeroAndNegativeValues() {
        // The class does not enforce validation, so we verify that the setter stores the value as‑is.
        int[] testValues = { 0, -1, -100 };
        for (int value : testValues) {
            appender.setClientQueueSize(value);
            assertEquals(value, appender.getClientQueueSize(), "getClientQueueSize should return the exact value supplied to setClientQueueSize");
        }
    }
}
