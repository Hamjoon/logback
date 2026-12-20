package ch.qos.logback.core;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import ch.qos.logback.core.ContextBase;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.Arguments;
import java.util.stream.Stream;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.api.extension.ExtendWith;

@ExtendWith(MockitoExtension.class)
class AsyncAppenderBase_setDiscardingThreshold_Test {

    /**
     * Shared context for all tests – created once for the whole test class.
     */
    private static ContextBase sharedContext;

    /**
     * Instance under test – created fresh for each test method.
     */
    private AsyncAppenderBase<Integer> asyncAppender;

    @BeforeAll
    static void setupBeforeAll() {
        // Initialise a single ContextBase that can be reused.
        sharedContext = new ContextBase();
    }

    @BeforeEach
    void setupBeforeEach() {
        // Create a new AsyncAppenderBase for every test to avoid cross‑test contamination.
        asyncAppender = new AsyncAppenderBase<>();
        asyncAppender.setContext(sharedContext);
    }

    @AfterEach
    void teardownAfterEach() {
        // Ensure the appender is stopped after each test to release its worker thread.
        if (asyncAppender.isStarted()) {
            asyncAppender.stop();
        }
    }

    @AfterAll
    static void teardownAfterAll() {
        // No global resources to clean up beyond the ContextBase which will be GC'd.
        sharedContext = null;
    }

    /**
     * Supplies the integer values from the JSON test cases, including extreme
     * boundaries such as {@link Integer#MAX_VALUE} and {@link Integer#MIN_VALUE}.
     */
    private static Stream<Arguments> discardingThresholdProvider() {
        return Stream.of(// sentinel UNDEFINED
        Arguments.of(-1), // edge case zero
        Arguments.of(0), // typical positive value
        Arguments.of(10), // default queue size
        Arguments.of(256), // larger positive value
        Arguments.of(1000), // upper int boundary
        Arguments.of(Integer.MAX_VALUE), // lower int boundary
        Arguments.of(Integer.MIN_VALUE));
    }

    @Test
    void defaultDiscardingThreshold_isUndefined() {
        // The constant UNDEFINED is -1; we verify the accessor reflects that default.
        assertEquals(-1, asyncAppender.getDiscardingThreshold(), "Default discardingThreshold should be UNDEFINED (-1)");
    }

    @Test
    void setDiscardingThreshold_returnsConfiguredValue() {
        asyncAppender.setDiscardingThreshold(0);
        assertEquals(0, asyncAppender.getDiscardingThreshold(), "Discarding threshold should be 0 after setting it to 0");
        asyncAppender.setDiscardingThreshold(42);
        assertEquals(42, asyncAppender.getDiscardingThreshold(), "Discarding threshold should be 42 after setting it to 42");
    }

    @Test
    void setDiscardingThreshold_allowsNegativeValues() {
        // The implementation does not guard against negative numbers.
        asyncAppender.setDiscardingThreshold(-5);
        assertEquals(-5, asyncAppender.getDiscardingThreshold(), "Discarding threshold should accept negative values");
    }

    @Test
    void discardingThresholdPersistsThroughStartStopLifecycle() {
        asyncAppender.setDiscardingThreshold(10);
        asyncAppender.start();
        assertTrue(asyncAppender.isStarted(), "Appender should be started");
        assertEquals(10, asyncAppender.getDiscardingThreshold(), "Threshold should remain 10 after start");
        asyncAppender.stop();
        assertFalse(asyncAppender.isStarted(), "Appender should be stopped");
        // The value is stored in a plain field; it should stay unchanged after stop.
        assertEquals(10, asyncAppender.getDiscardingThreshold(), "Threshold should remain 10 after stop");
    }

    @Test
    void discardingThresholdCanBeChangedAfterStart() {
        asyncAppender.start();
        asyncAppender.setDiscardingThreshold(7);
        assertEquals(7, asyncAppender.getDiscardingThreshold(), "Threshold should be 7 after being set while started");
        asyncAppender.setDiscardingThreshold(15);
        assertEquals(15, asyncAppender.getDiscardingThreshold(), "Threshold should be 15 after being changed while started");
    }

    /**
     * Parameterized test that covers the full set of values described in the JSON test case
     * specification. It verifies that {@code setDiscardingThreshold} stores the exact value
     * and that {@code getDiscardingThreshold} returns it unchanged.
     */
    @ParameterizedTest(name = "setDiscardingThreshold({0}) → getDiscardingThreshold() == {0}")
    @MethodSource("discardingThresholdProvider")
    void setDiscardingThreshold_variousValues(int threshold) {
        asyncAppender.setDiscardingThreshold(threshold);
        assertEquals(threshold, asyncAppender.getDiscardingThreshold(), "Discarding threshold should be " + threshold + " after setting it");
    }
}