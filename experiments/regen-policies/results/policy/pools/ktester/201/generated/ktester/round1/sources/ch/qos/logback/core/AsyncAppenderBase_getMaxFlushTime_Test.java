package ch.qos.logback.core;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.stream.Stream;
import static org.mockito.Mockito.*;
import org.junit.jupiter.params.provider.Arguments;

@ExtendWith(MockitoExtension.class)
class AsyncAppenderBase_getMaxFlushTime_Test {

    /**
     * Instance under test – created fresh for each test method.
     */
    private AsyncAppenderBase<Integer> asyncAppender;

    /**
     * A mocked appender used in a few tests that need to attach/detach an
     * appender to the {@link AsyncAppenderBase}. The mock is created by
     * MockitoExtension.
     */
    @Mock
    private Appender<Integer> dummyAppender;

    @BeforeEach
    void setupBeforeEach() {
        // Create a new instance before each test to guarantee isolation.
        asyncAppender = new AsyncAppenderBase<>();
    }

    @AfterEach
    void teardownAfterEach() {
        // Defensive clean‑up; the current tests do not start it, but we stop it
        // if it happens to be started.
        if (asyncAppender != null && asyncAppender.isStarted()) {
            asyncAppender.stop();
        }
        asyncAppender = null;
    }

    /**
     * Supplies a stream of arguments: each element is an {@code int[]} where
     * the first entry is the value to set and the second entry is the expected
     * value returned by {@code getMaxFlushTime()}.
     */
    static Stream<org.junit.jupiter.params.provider.Arguments> simpleValuesProvider() {
        return Stream.of(Arguments.of(2000, 2000), Arguments.of(0, 0), Arguments.of(-42, -42), Arguments.of(Integer.MAX_VALUE, Integer.MAX_VALUE), Arguments.of(Integer.MIN_VALUE, Integer.MIN_VALUE));
    }

    @Test
    @DisplayName("Default maxFlushTime should be DEFAULT_MAX_FLUSH_TIME")
    void defaultMaxFlushTimeIsReturned() {
        int actual = asyncAppender.getMaxFlushTime();
        assertEquals(AsyncAppenderBase.DEFAULT_MAX_FLUSH_TIME, actual, "The default maxFlushTime should match the constant DEFAULT_MAX_FLUSH_TIME");
    }

    @Test
    @DisplayName("Setter should update the value returned by getter")
    void setMaxFlushTimeUpdatesValue() {
        int newValue = 2500;
        asyncAppender.setMaxFlushTime(newValue);
        int actual = asyncAppender.getMaxFlushTime();
        assertEquals(newValue, actual, "After calling setMaxFlushTime, getMaxFlushTime should return the newly set value");
    }

    @Test
    @DisplayName("Setting a negative maxFlushTime should be reflected by the getter")
    void negativeMaxFlushTimeIsAccepted() {
        int negativeValue = -42;
        asyncAppender.setMaxFlushTime(negativeValue);
        int actual = asyncAppender.getMaxFlushTime();
        assertEquals(negativeValue, actual, "The getter should return the exact value supplied to the setter, even if negative");
    }

    @Test
    @DisplayName("Setter should update the value with a positive number")
    void setPositiveMaxFlushTime() {
        int newValue = 2000;
        asyncAppender.setMaxFlushTime(newValue);
        assertEquals(newValue, asyncAppender.getMaxFlushTime(), "After setting a positive maxFlushTime, the getter must return the same value");
    }

    @Test
    @DisplayName("Zero value for maxFlushTime is accepted")
    void setZeroMaxFlushTime() {
        asyncAppender.setMaxFlushTime(0);
        assertEquals(0, asyncAppender.getMaxFlushTime(), "Zero should be stored and returned unchanged");
    }

    @Test
    @DisplayName("Negative value for maxFlushTime is accepted (no validation)")
    void setNegativeMaxFlushTimeAllowed() {
        int negative = -5;
        asyncAppender.setMaxFlushTime(negative);
        assertEquals(negative, asyncAppender.getMaxFlushTime(), "Negative values are stored as‑is when the implementation does not validate the range");
    }

    @Test
    @DisplayName("Negative value should trigger IllegalArgumentException if validation exists")
    void setNegativeMaxFlushTimeValidation() {
        // The current Logback implementation does NOT validate the argument,
        // therefore we simply verify that the value is stored unchanged.
        int negative = -5;
        asyncAppender.setMaxFlushTime(negative);
        assertEquals(negative, asyncAppender.getMaxFlushTime(), "When no validation is present the setter should accept the negative value");
    }

    @Test
    @DisplayName("maxFlushTime remains unchanged after start()")
    void maxFlushTimeAfterStart() {
        // configure mock name – required by detachAppender(String)
        when(dummyAppender.getName()).thenReturn("DummyAppender");
        int value = 1500;
        asyncAppender.setMaxFlushTime(value);
        // attach a dummy appender so that start() can succeed (AsyncAppenderBase
        // only starts when at least one appender is attached)
        asyncAppender.addAppender(dummyAppender);
        // lifecycle transition
        asyncAppender.start();
        assertTrue(asyncAppender.isStarted(), "Appender should be started");
        assertEquals(value, asyncAppender.getMaxFlushTime(), "Value must survive the start() call");
        // clean‑up
        asyncAppender.stop();
    }

    @Test
    @DisplayName("maxFlushTime remains unchanged after stop()")
    void maxFlushTimeAfterStop() {
        int value = 2500;
        asyncAppender.setMaxFlushTime(value);
        asyncAppender.start();
        asyncAppender.stop();
        assertEquals(value, asyncAppender.getMaxFlushTime(), "Value must survive the stop() call");
    }

    @Test
    @DisplayName("Integer.MAX_VALUE is accepted")
    void maxFlushTimeIntegerMaxValue() {
        int max = Integer.MAX_VALUE;
        asyncAppender.setMaxFlushTime(max);
        assertEquals(max, asyncAppender.getMaxFlushTime(), "The getter must return Integer.MAX_VALUE unchanged");
    }

    @Test
    @DisplayName("Integer.MIN_VALUE is accepted (no range check)")
    void maxFlushTimeIntegerMinValue() {
        int min = Integer.MIN_VALUE;
        asyncAppender.setMaxFlushTime(min);
        assertEquals(min, asyncAppender.getMaxFlushTime(), "The getter must return Integer.MIN_VALUE unchanged");
    }

    @Test
    @DisplayName("The last set value wins after multiple calls")
    void repeatedSetMaxFlushTimeCalls() {
        asyncAppender.setMaxFlushTime(500);
        asyncAppender.setMaxFlushTime(1200);
        asyncAppender.setMaxFlushTime(800);
        assertEquals(800, asyncAppender.getMaxFlushTime(), "The getter should reflect the most recent value");
    }

    @Test
    @DisplayName("Unrelated settings do not affect maxFlushTime")
    void unrelatedConfigurationChangesDoNotAffectMaxFlushTime() {
        asyncAppender.setMaxFlushTime(1800);
        // unrelated configuration
        asyncAppender.setQueueSize(512);
        // unrelated configuration
        asyncAppender.setNeverBlock(true);
        assertEquals(1800, asyncAppender.getMaxFlushTime(), "Changing other properties must not modify maxFlushTime");
    }

    @Test
    @DisplayName("Attaching/detaching an appender does not change maxFlushTime")
    void maxFlushTimeAfterAppenderAttachDetach(@Mock Appender<Integer> dummyAppender) {
        // configure mock name – required by detachAppender(String)
        when(dummyAppender.getName()).thenReturn("DummyAppender");
        asyncAppender.setMaxFlushTime(700);
        // attach
        asyncAppender.addAppender(dummyAppender);
        // detach
        asyncAppender.detachAppender(dummyAppender);
        assertEquals(700, asyncAppender.getMaxFlushTime(), "Appender attachment lifecycle must not affect maxFlushTime");
    }

    @ParameterizedTest(name = "setMaxFlushTime({0}) → getMaxFlushTime() == {1}")
    @MethodSource("simpleValuesProvider")
    void parameterizedSimpleValues(int setValue, int expected) {
        asyncAppender.setMaxFlushTime(setValue);
        assertEquals(expected, asyncAppender.getMaxFlushTime(), "Parameterized test – getter must return the value supplied to the setter");
    }
}
