package ch.qos.logback.core.net.server;

import java.util.concurrent.Executor;
import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import ch.qos.logback.core.spi.PreSerializationTransformer;
import java.net.ServerSocket;
import java.util.stream.Stream;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class AbstractServerSocketAppender_setClientQueueSize_Test {

    private TestAppender appender;

    /**
     * Minimal concrete implementation of the abstract class under test.
     */
    private static class TestAppender extends AbstractServerSocketAppender<Object> {

        @Override
        protected ServerListener<RemoteReceiverClient> createServerListener(ServerSocket socket) {
            // Not needed for the current tests
            return null;
        }

        @Override
        protected ServerRunner<RemoteReceiverClient> createServerRunner(ServerListener<RemoteReceiverClient> listener, Executor executor) {
            // Not needed for the current tests
            return null;
        }

        @Override
        protected PreSerializationTransformer<Object> getPST() {
            // Not needed for the current tests
            return null;
        }

        @Override
        protected void postProcessEvent(Object event) {
            // No‑op for the current tests
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh instance before each test to avoid state leakage
        appender = new TestAppender();
    }

    @AfterEach
    void teardownAfterEach() {
        // No per‑test cleanup required
        appender = null;
    }

    // ---------- Group: Set client queue size – typical values ----------
    private static Stream<Arguments> typicalValuesProvider() {
        return Stream.of(Arguments.of(0, "Setting clientQueueSize to 0 should store the value; getClientQueueSize() must return 0."), Arguments.of(10, "Setting clientQueueSize to a positive small number (10) should be reflected by getClientQueueSize()."), Arguments.of(1000, "Setting clientQueueSize to a larger positive number (1000) should be reflected by getClientQueueSize()."));
    }

    // ---------- Group: Set client queue size – edge cases ----------
    private static Stream<Arguments> edgeCasesProvider() {
        return Stream.of(Arguments.of(-1, "Setting clientQueueSize to a negative value (-1) is allowed by the setter; getClientQueueSize() should return -1."), Arguments.of(Integer.MAX_VALUE, "Setting clientQueueSize to Integer.MAX_VALUE should be stored correctly; getClientQueueSize() must return Integer.MAX_VALUE."));
    }

    // ---------- Group: Set client queue size – extreme negative values ----------
    private static Stream<Arguments> extremeNegativeProvider() {
        return Stream.of(Arguments.of(Integer.MIN_VALUE, "Setting clientQueueSize to Integer.MIN_VALUE should be stored unchanged; getClientQueueSize() must return Integer.MIN_VALUE."), Arguments.of(new int[] { -1000, -500 }, "When two negative values are set sequentially, the last one (-500) overwrites the previous (-1000)."));
    }

    // ---------- Group: Set client queue size – near integer limits ----------
    private static Stream<Arguments> nearLimitsProvider() {
        return Stream.of(Arguments.of(Integer.MAX_VALUE - 1, "Setting clientQueueSize to one less than Integer.MAX_VALUE should be stored correctly."), Arguments.of(5000, "A larger typical value (5000) should be reflected by getClientQueueSize()."));
    }

    @Test
    void defaultClientQueueSize_isConstant() {
        // GIVEN a freshly created appender (setup in @BeforeEach)
        // WHEN we query the client‑queue size without having called the setter
        int actual = appender.getClientQueueSize();
        // THEN it should equal the documented default constant
        assertEquals(AbstractServerSocketAppender.DEFAULT_CLIENT_QUEUE_SIZE, actual, "Default client queue size should match the constant");
    }

    @Test
    void setClientQueueSize_updatesValue() {
        // GIVEN a specific queue size
        int newSize = 250;
        // WHEN we set the value
        appender.setClientQueueSize(newSize);
        // THEN the getter must return the same value
        assertEquals(newSize, appender.getClientQueueSize(), "Getter should return the value supplied to the setter");
    }

    @Test
    void setClientQueueSize_allowsZeroAndNegativeValues() {
        // The class does not enforce validation, so we verify that the setter
        // stores whatever int is supplied.
        int[] testValues = { 0, -1, -100 };
        for (int value : testValues) {
            appender.setClientQueueSize(value);
            assertEquals(value, appender.getClientQueueSize(), "Getter should return the exact value set, even if zero or negative");
        }
    }

    @ParameterizedTest(name = "[{index}] typical value {0}")
    @MethodSource("typicalValuesProvider")
    void setClientQueueSize_typicalValues(int input, String description) {
        // GIVEN the description (used only for readability in test reports)
        // WHEN we set the queue size
        appender.setClientQueueSize(input);
        // THEN the getter must return the same value
        assertEquals(input, appender.getClientQueueSize(), description);
    }

    @ParameterizedTest(name = "[{index}] edge case {0}")
    @MethodSource("edgeCasesProvider")
    void setClientQueueSize_edgeCases(int input, String description) {
        appender.setClientQueueSize(input);
        assertEquals(input, appender.getClientQueueSize(), description);
    }

    // ---------- Group: Multiple successive calls ----------
    @Test
    void setClientQueueSize_multipleSuccessiveCalls() {
        // GIVEN two successive calls
        appender.setClientQueueSize(50);
        appender.setClientQueueSize(200);
        // THEN the last value wins
        assertEquals(200, appender.getClientQueueSize(), "When setClientQueueSize is called multiple times, the last value (200) should overwrite previous values.");
    }

    @ParameterizedTest(name = "[{index}] extreme negative")
    @MethodSource("extremeNegativeProvider")
    void setClientQueueSize_extremeNegatives(Object inputObj, String description) {
        if (inputObj instanceof Integer) {
            int value = (Integer) inputObj;
            appender.setClientQueueSize(value);
            assertEquals(value, appender.getClientQueueSize(), description);
        } else if (inputObj instanceof int[]) {
            int[] values = (int[]) inputObj;
            // Apply each value sequentially
            for (int v : values) {
                appender.setClientQueueSize(v);
            }
            // Expect the last one to be stored
            assertEquals(values[values.length - 1], appender.getClientQueueSize(), description);
        }
    }

    @ParameterizedTest(name = "[{index}] near limit {0}")
    @MethodSource("nearLimitsProvider")
    void setClientQueueSize_nearLimits(int input, String description) {
        appender.setClientQueueSize(input);
        assertEquals(input, appender.getClientQueueSize(), description);
    }

    // ---------- Group: Reset to default after change ----------
    @Test
    void setClientQueueSize_resetToDefaultAfterChange() {
        // Change to a non‑default value first
        appender.setClientQueueSize(250);
        // Reset to the documented default constant
        appender.setClientQueueSize(AbstractServerSocketAppender.DEFAULT_CLIENT_QUEUE_SIZE);
        // Verify that the getter reflects the default again
        assertEquals(AbstractServerSocketAppender.DEFAULT_CLIENT_QUEUE_SIZE, appender.getClientQueueSize(), "After resetting to the default constant (100) the getter should return 100.");
    }

    // ---------- Group: Set client queue size – after lifecycle methods ----------
    @Test
    void setClientQueueSize_afterLifecycleMethods() {
        // Set before lifecycle
        appender.setClientQueueSize(75);
        // Simulate start/stop – the concrete class does not override them,
        // but we invoke the inherited implementations to ensure they don't
        // affect the stored value.
        appender.start();
        appender.stop();
        // Verify the value is unchanged
        assertEquals(75, appender.getClientQueueSize(), "Calling setClientQueueSize before start() and stop() should not affect storage; after lifecycle calls the getter still returns 75.");
    }
}