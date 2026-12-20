package ch.qos.logback.core.net.server;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import java.util.concurrent.Executor;
import java.net.ServerSocket;
import ch.qos.logback.core.spi.PreSerializationTransformer;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.Arguments;
import java.util.stream.Stream;

class AbstractServerSocketAppender_getClientQueueSize_Test {

    private TestAppender appender;

    /**
     * Simple concrete implementation used only for testing the getter/setter.
     */
    private static class TestAppender extends AbstractServerSocketAppender<Object> {

        // --------------------------------------------------------------------
        // Abstract method stubs – they are not exercised in these tests.
        // --------------------------------------------------------------------
        @Override
        protected PreSerializationTransformer<Object> getPST() {
            return null;
        }

        @Override
        protected ServerListener createServerListener(ServerSocket socket) {
            return null;
        }

        @Override
        protected ServerRunner createServerRunner(ServerListener listener, Executor executor) {
            return null;
        }

        @Override
        protected void postProcessEvent(Object event) {
            // no‑op
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        appender = new TestAppender();
    }

    @AfterEach
    void teardownAfterEach() {
        // Ensure the appender is stopped in case a future test calls start().
        if (appender.isStarted()) {
            appender.stop();
        }
    }

    private static Stream<Arguments> singleValueProvider() {
        return Stream.of(Arguments.of("Set client queue size to a positive value (250)", 250, 250), Arguments.of("Set client queue size to zero (0)", 0, 0), Arguments.of("Set client queue size to a negative value (-5)", -5, -5));
    }

    @Test
    void defaultClientQueueSize_isReturned() {
        // The default is defined by the constant in the abstract class.
        int expected = AbstractServerSocketAppender.DEFAULT_CLIENT_QUEUE_SIZE;
        assertEquals(expected, appender.getClientQueueSize(), "The default client queue size should match the constant value.");
    }

    @Test
    void setClientQueueSize_changesReturnedValue() {
        int newSize = 250;
        appender.setClientQueueSize(newSize);
        assertEquals(newSize, appender.getClientQueueSize(), "After setting a new size, getClientQueueSize() should return the updated value.");
    }

    @Test
    void setClientQueueSize_acceptsZeroAndNegativeValues() {
        // The class does not enforce validation, so any int should be stored.
        int[] testValues = { 0, -1, -100 };
        for (int v : testValues) {
            appender.setClientQueueSize(v);
            assertEquals(v, appender.getClientQueueSize(), "getClientQueueSize() should return the value that was set, even if it is zero or negative.");
        }
    }

    /* -----------------------------------------------------------------------
     * Parameterized tests for single‑value setter scenarios (positive, zero,
     * negative). The JSON test cases are supplied via method source.
     * --------------------------------------------------------------------- */
    @ParameterizedTest(name = "{index} => {0}")
    @MethodSource("singleValueProvider")
    void setClientQueueSize_singleValue_returnsExpected(String description, int setValue, int expected) {
        // Act
        appender.setClientQueueSize(setValue);
        // Assert
        assertEquals(expected, appender.getClientQueueSize(), () -> "After setting clientQueueSize to " + setValue + ", getter should return " + expected);
    }

    /* -----------------------------------------------------------------------
     * Test for multiple sequential updates. The last call should win.
     * --------------------------------------------------------------------- */
    @Test
    void setClientQueueSize_multipleSequentialUpdates_lastValueReturned() {
        // Arrange – a series of updates
        int[] updates = { 150, 75, 200 };
        // Act – apply each update in order
        for (int v : updates) {
            appender.setClientQueueSize(v);
        }
        // Assert – the getter reflects the most recent value (200)
        assertEquals(200, appender.getClientQueueSize(), "After multiple sequential setClientQueueSize calls, the getter should return the last value set.");
    }
}
