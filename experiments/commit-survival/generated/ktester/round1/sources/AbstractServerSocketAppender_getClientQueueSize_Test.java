package ch.qos.logback.core.net.server;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import ch.qos.logback.core.spi.PreSerializationTransformer;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.stream.Stream;

class AbstractServerSocketAppender_getClientQueueSize_Test {

    private TestAppender appender;

    /**
     * Minimal concrete implementation of {@link AbstractServerSocketAppender}
     * required for instantiating the abstract class.
     */
    private static class TestAppender extends AbstractServerSocketAppender<String> {

        @Override
        protected PreSerializationTransformer<String> getPST() {
            // Not needed for the tests of getClientQueueSize()
            return null;
        }

        @Override
        protected void postProcessEvent(String event) {
            // No‑op for the purpose of this test
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh instance before each test to avoid state leakage.
        appender = new TestAppender();
    }

    @AfterEach
    void teardownAfterEach() {
        // Ensure the appender is stopped after each test (good practice, though not strictly required here).
        if (appender.isStarted()) {
            appender.stop();
        }
    }

    /**
     * Provides a stream of (input value, expected returned value) pairs for
     * ordinary, zero, negative and extreme values.
     */
    private static Stream<Arguments> clientQueueSizeProvider() {
        return Stream.of(Arguments.of(200, 200, "Typical positive value"), Arguments.of(0, 0, "Zero value should be stored as‑is"), Arguments.of(-5, -5, "Negative value should be stored as‑is"), Arguments.of(Integer.MAX_VALUE, Integer.MAX_VALUE, "Maximum int value"), Arguments.of(Integer.MIN_VALUE, Integer.MIN_VALUE, "Minimum int value"));
    }

    @Test
    void defaultClientQueueSizeIsConstant() {
        // The default value is defined in AbstractServerSocketAppender.DEFAULT_CLIENT_QUEUE_SIZE (100).
        int expected = AbstractServerSocketAppender.DEFAULT_CLIENT_QUEUE_SIZE;
        assertEquals(expected, appender.getClientQueueSize(), "The default client queue size should match the constant defined in the class.");
    }

    @Test
    void setClientQueueSizeChangesReturnedValue() {
        int newSize = 250;
        appender.setClientQueueSize(newSize);
        assertEquals(newSize, appender.getClientQueueSize(), "After invoking setClientQueueSize, getClientQueueSize should return the new value.");
    }

    @ParameterizedTest(name = "[{index}] setClientQueueSize({0}) → getClientQueueSize() = {1} ({2})")
    @MethodSource("clientQueueSizeProvider")
    void setClientQueueSizeReturnsExpected(int setValue, int expected, String description) {
        appender.setClientQueueSize(setValue);
        assertEquals(expected, appender.getClientQueueSize(), () -> "After setClientQueueSize(" + setValue + "), getClientQueueSize() should return " + expected + ". " + description);
    }

    /**
     * Verifies that the last call to {@code setClientQueueSize} wins when the
     * method is invoked multiple times.
     */
    @Test
    void successiveSetClientQueueSizeCalls_LastOneWins() {
        appender.setClientQueueSize(10);
        // last assignment should dominate
        appender.setClientQueueSize(20);
        assertEquals(20, appender.getClientQueueSize(), "When setClientQueueSize is called twice, the last value (20) should be returned.");
    }

    @Test
    void setClientQueueSizeAfterStartIsReflected() {
        // Starting the appender should not prevent later modifications of the queue size.
        // may throw if configuration is missing; let the test fail naturally.
        appender.start();
        appender.setClientQueueSize(30);
        assertEquals(30, appender.getClientQueueSize(), "After start() and setClientQueueSize(30), getClientQueueSize() must return 30.");
    }

    @Test
    void setClientQueueSizeAfterStopIsReflected() {
        // Stopping the appender should also not block the setter.
        // safe even if not started
        appender.stop();
        appender.setClientQueueSize(40);
        assertEquals(40, appender.getClientQueueSize(), "After stop() and setClientQueueSize(40), getClientQueueSize() must return 40.");
    }
}
