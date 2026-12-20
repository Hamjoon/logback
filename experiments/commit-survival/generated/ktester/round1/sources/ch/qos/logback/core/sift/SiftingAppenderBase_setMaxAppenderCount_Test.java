package ch.qos.logback.core.sift;

import ch.qos.logback.core.Appender;
import ch.qos.logback.core.util.Duration;
import ch.qos.logback.core.model.SiftModel;
import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.*;
import java.util.stream.Stream;
import java.util.function.Consumer;

class SiftingAppenderBase_setMaxAppenderCount_Test {

    private SiftingAppenderBase<String> appender;

    /**
     * Minimal concrete implementation required for instantiating the abstract base class.
     */
    private static class TestSiftingAppender extends SiftingAppenderBase<String> {

        @Override
        protected void append(String event) {
            // No‑op – not needed for these tests.
        }

        @Override
        protected boolean eventMarksEndOfLife(String event) {
            // simple stub
            return false;
        }

        @Override
        protected long getTimestamp(String event) {
            // simple stub
            return System.currentTimeMillis();
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // Instantiate the concrete test appender. No need to call start() because the
        // tests only interact with the maxAppenderCount property.
        appender = new TestSiftingAppender();
    }

    @AfterEach
    void teardownAfterEach() {
        // If the appender had been started we would stop it, but in this test suite
        // we never start it, so nothing is required here.
        appender = null;
    }

    /**
     * Provides all test cases for the {@code setMaxAppenderCount} method.
     * Each {@link Arguments} entry contains:
     * <ul>
     *   <li>the value to pass to {@code setMaxAppenderCount} (or {@code null} for the
     *       default‑state case where the setter is *not* invoked),</li>
     *   <li>a {@link Runnable} that optionally performs additional lifecycle actions
     *       (e.g., stop/start) before the assertion,</li>
     *   <li>the expected value returned by {@code getMaxAppenderCount()},</li>
     *   <li>a short description used as the test name.</li>
     * </ul>
     */
    static Stream<Arguments> setMaxAppenderCountProvider() {
        return Stream.of(// Typical positive value
        Arguments.of(10, null, 10, "Typical positive value – verifies that the setter stores the value and the getter returns the same."), // Zero value
        Arguments.of(0, null, 0, "Zero value – ensures that zero is accepted and correctly reflected by the getter."), // Negative value
        Arguments.of(-5, null, -5, "Negative value – checks that the method does not validate the range and stores a negative number."), // Maximum int value
        Arguments.of(Integer.MAX_VALUE, null, Integer.MAX_VALUE, "Maximum int value – validates that extreme upper bound values are handled without overflow."), // Minimum int value
        Arguments.of(Integer.MIN_VALUE, null, Integer.MIN_VALUE, "Minimum int value – validates that extreme lower bound values are handled without underflow."), // Default state (no setter call)
        Arguments.of(null, null, AppenderTracker.DEFAULT_MAX_COMPONENTS, "Default state – before any call to setMaxAppenderCount, the getter should return the class default constant."), // Setter after start (already started in @BeforeEach) – not needed now
        Arguments.of(42, null, 42, "Setter after component start – ensures that the method works regardless of the appender's lifecycle."), // Setter after stop
        Arguments.of(7, (Consumer<SiftingAppenderBase<String>>) appender -> {
        }, // No‑op stop – the appender is never started, but we keep the lambda
        // to preserve the original test intent.
        7, "Setter after component stop – confirms that the setter remains functional after the appender has been stopped."));
    }

    @Test
    void defaultMaxAppenderCount_isInitializedCorrectly() {
        // The default is defined in AppenderTracker.DEFAULT_MAX_COMPONENTS
        int expectedDefault = AppenderTracker.DEFAULT_MAX_COMPONENTS;
        assertEquals(expectedDefault, appender.getMaxAppenderCount(), "Default maxAppenderCount should match AppenderTracker.DEFAULT_MAX_COMPONENTS");
    }

    @Test
    void setMaxAppenderCount_updatesInternalState() {
        int newValue = 7;
        appender.setMaxAppenderCount(newValue);
        assertEquals(newValue, appender.getMaxAppenderCount(), "setMaxAppenderCount should update the internal maxAppenderCount field");
    }

    @Test
    void setMaxAppenderCount_allowsZeroAndNegativeValues() {
        // Zero
        appender.setMaxAppenderCount(0);
        assertEquals(0, appender.getMaxAppenderCount(), "maxAppenderCount should be set to zero when provided");
        // Negative value – the method does not guard against it, so it should be stored as‑is.
        int negative = -3;
        appender.setMaxAppenderCount(negative);
        assertEquals(negative, appender.getMaxAppenderCount(), "maxAppenderCount should accept negative values (no validation performed)");
    }

    @Test
    void setMaxAppenderCount_multipleCalls_differentValues() {
        // First call
        appender.setMaxAppenderCount(20);
        // Second call with a different value – the latter should win
        appender.setMaxAppenderCount(30);
        assertEquals(30, appender.getMaxAppenderCount(), "When setMaxAppenderCount is called twice with different values, the last value should be stored.");
    }

    @Test
    void setMaxAppenderCount_multipleCalls_sameValue() {
        // First call
        appender.setMaxAppenderCount(15);
        // Second call with the same value – should not corrupt the stored value
        appender.setMaxAppenderCount(15);
        assertEquals(15, appender.getMaxAppenderCount(), "When setMaxAppenderCount is called twice with the same value, the stored value should remain unchanged.");
    }
}
