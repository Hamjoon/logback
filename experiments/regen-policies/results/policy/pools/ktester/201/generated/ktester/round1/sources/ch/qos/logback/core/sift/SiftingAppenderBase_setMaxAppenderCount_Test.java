package ch.qos.logback.core.sift;

import ch.qos.logback.core.Appender;
import ch.qos.logback.core.AppenderBase;
import ch.qos.logback.core.util.Duration;
import ch.qos.logback.core.model.SiftModel;
import ch.qos.logback.core.sift.AppenderFactory;
import ch.qos.logback.core.sift.AppenderTracker;
import ch.qos.logback.core.sift.Discriminator;
import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.*;
import java.util.stream.Stream;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class SiftingAppenderBase_setMaxAppenderCount_Test {

    private TestSiftingAppender appender;

    /**
     * Concrete subclass used only for testing the base‑class behaviour.
     */
    private static class TestSiftingAppender extends SiftingAppenderBase<String> {

        @Override
        protected void append(String event) {
            // no‑op for the test
        }

        @Override
        protected boolean eventMarksEndOfLife(String event) {
            return false;
        }

        @Override
        protected long getTimestamp(String event) {
            return System.currentTimeMillis();
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        appender = new TestSiftingAppender();
        // NOTE: we deliberately do NOT call appender.start() because the
        // SiftingAppenderBase implementation requires a non‑null Discriminator,
        // which is irrelevant for the maxAppenderCount tests.
    }

    @AfterEach
    void teardownAfterEach() {
        if (appender != null && appender.isStarted()) {
            appender.stop();
        }
    }

    /**
     * Provides the arguments for {@link #setMaxAppenderCount_singleCall_updatesField}.
     * Each argument is a pair: the value passed to the setter and the expected value
     * returned by the getter.
     */
    private static Stream<Arguments> singleSetProvider() {
        return Stream.of(// typical positive count
        Arguments.of(5, 5), // zero
        Arguments.of(0, 0), // negative count (no validation performed)
        Arguments.of(-1, -1), // maximum int value
        Arguments.of(Integer.MAX_VALUE, Integer.MAX_VALUE), // minimum int value
        Arguments.of(Integer.MIN_VALUE, Integer.MIN_VALUE), // another typical positive count
        Arguments.of(100, 100), // large positive number that is not the max int
        Arguments.of(123_456_789, 123_456_789), // final typical value
        Arguments.of(7, 7));
    }

    @Test
    void setMaxAppenderCount_updatesInternalField() {
        // given – the default value defined in AppenderTracker
        int defaultMax = AppenderTracker.DEFAULT_MAX_COMPONENTS;
        assertEquals(defaultMax, appender.getMaxAppenderCount(), "Default maxAppenderCount should match the constant");
        // when – set a new value
        int newMax = 7;
        appender.setMaxAppenderCount(newMax);
        // then – the getter must reflect the change
        assertEquals(newMax, appender.getMaxAppenderCount(), "setMaxAppenderCount should update the internal maxAppenderCount");
    }

    /**
     * Parameterized test that verifies a single call to {@code setMaxAppenderCount}
     * stores the supplied value and that {@code getMaxAppenderCount} returns it.
     *
     * The test data covers typical, boundary and extreme integer values,
     * including zero and negative numbers.
     */
    @ParameterizedTest(name = "{index} => setMaxAppenderCount({0}) expects {1}")
    @MethodSource("singleSetProvider")
    void setMaxAppenderCount_singleCall_updatesField(int input, int expected) {
        // when – invoke the setter once
        appender.setMaxAppenderCount(input);
        // then – the getter must reflect the exact value that was set
        assertEquals(expected, appender.getMaxAppenderCount(), () -> "After setMaxAppenderCount(" + input + "), getMaxAppenderCount() should return " + expected);
    }

    /**
     * Verifies that when {@code setMaxAppenderCount} is called twice,
     * the last invocation wins.
     */
    @Test
    void setMaxAppenderCount_multipleCalls_lastValueWins() {
        // first call
        appender.setMaxAppenderCount(10);
        // second call – should overwrite the previous value
        appender.setMaxAppenderCount(20);
        // the getter must return the value from the last call
        assertEquals(20, appender.getMaxAppenderCount(), "When setMaxAppenderCount is called twice, the last value (20) should be stored");
    }
}
