package ch.qos.logback.core.net.server;

import ch.qos.logback.core.spi.PreSerializationTransformer;
import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.stream.Stream;

@ExtendWith(MockitoExtension.class)
class AbstractServerSocketAppender_setClientQueueSize_Test {

    /**
     * Minimal concrete implementation that disables the networking
     * aspects of {@link AbstractServerSocketAppender}.
     */
    private static class TestAppender extends AbstractServerSocketAppender<String> {

        TestAppender() {
            // No‑arg constructor – the superclass does not require any parameters.
        }

        @Override
        protected PreSerializationTransformer<String> getPST() {
            // Simple identity transformer; not used in these tests.
            return event -> event;
        }

        @Override
        protected void postProcessEvent(String event) {
            // No‑op – not relevant for the setter test.
        }

        // Override lifecycle methods to avoid real socket creation.
        @Override
        public void start() {
            // No‑op – we only need the object to be in a started state.
        }

        @Override
        public void stop() {
            // No‑op – clean shutdown without network resources.
        }
    }

    /**
     * Provides a stream of (input value, expected value) pairs for the
     * {@code setClientQueueSize} basic scenarios.
     */
    private static Stream<Arguments> basicClientQueueSizeProvider() {
        return Stream.of(// default value – no setter call
        Arguments.of(null, AbstractServerSocketAppender.DEFAULT_CLIENT_QUEUE_SIZE, "Default client queue size should match the constant"), // typical positive value
        Arguments.of(200, 200, "Typical positive value should be stored unchanged"), // zero value
        Arguments.of(0, 0, "Zero should be accepted and returned"), // negative value (no validation)
        Arguments.of(-1, -1, "Negative value should be stored as‑is"), // maximum int value
        Arguments.of(Integer.MAX_VALUE, Integer.MAX_VALUE, "Maximum int value must be stored without overflow"));
    }

    private static Stream<Arguments> multipleUpdatesProvider() {
        return Stream.of(Arguments.of(new int[] { 50, 75 }, 75, "Two different values – last value (75) should be stored"), Arguments.of(new int[] { 75, 75 }, 75, "Two identical values – field should remain 75"));
    }

    private static Stream<Arguments> extremeValuesProvider() {
        return Stream.of(Arguments.of(Integer.MIN_VALUE, Integer.MIN_VALUE, "Integer.MIN_VALUE should be stored without overflow"), Arguments.of(-100, -100, "Typical negative value should be stored exactly"), Arguments.of(123_456_789, 123_456_789, "Large positive value well below Integer.MAX_VALUE"));
    }

    @Test
    void defaultClientQueueSize_isInitializedToConstant() {
        TestAppender appender = new TestAppender();
        assertEquals(AbstractServerSocketAppender.DEFAULT_CLIENT_QUEUE_SIZE, appender.getClientQueueSize(), "Default client queue size should match the constant");
    }

    @Test
    void setClientQueueSize_updatesInternalState() {
        TestAppender appender = new TestAppender();
        int newSize = 200;
        appender.setClientQueueSize(newSize);
        assertEquals(newSize, appender.getClientQueueSize(), "setClientQueueSize should update the internal clientQueueSize field");
    }

    @ParameterizedTest(name = "[{index}] {2}")
    @MethodSource("basicClientQueueSizeProvider")
    void setClientQueueSize_basicScenarios(Integer input, int expected, String description) {
        TestAppender appender = new TestAppender();
        // If input is null we are testing the default without invoking the setter.
        if (input != null) {
            appender.setClientQueueSize(input);
        }
        assertEquals(expected, appender.getClientQueueSize(), "Getter should return the expected client queue size");
    }

    @ParameterizedTest(name = "[{index}] {2}")
    @MethodSource("multipleUpdatesProvider")
    void setClientQueueSize_multipleUpdates(int[] values, int expected, String description) {
        TestAppender appender = new TestAppender();
        for (int v : values) {
            appender.setClientQueueSize(v);
        }
        assertEquals(expected, appender.getClientQueueSize(), "After multiple setter calls the last value should be reflected");
    }

    @ParameterizedTest(name = "[{index}] {2}")
    @MethodSource("extremeValuesProvider")
    void setClientQueueSize_extremeValues(int input, int expected, String description) {
        TestAppender appender = new TestAppender();
        appender.setClientQueueSize(input);
        assertEquals(expected, appender.getClientQueueSize(), "Getter must return the extreme value that was set");
    }

    @Test
    void setClientQueueSize_afterLifecycle() {
        TestAppender appender = new TestAppender();
        // Set a value before the lifecycle begins.
        int initialValue = 150;
        appender.setClientQueueSize(initialValue);
        // Simulate the typical Logback lifecycle.
        appender.start();
        appender.stop();
        // The value must remain unchanged.
        assertEquals(initialValue, appender.getClientQueueSize(), "Client queue size should survive start/stop lifecycle calls");
    }
}
