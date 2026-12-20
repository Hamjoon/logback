package ch.qos.logback.core.net;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import java.net.SocketException;
import java.net.UnknownHostException;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.List;
import java.util.stream.Stream;
import static org.junit.jupiter.api.Assertions.*;
import ch.qos.logback.core.Layout;

@ExtendWith(MockitoExtension.class)
class SyslogAppenderBase_setMaxMessageSize_Test {

    private TestSyslogAppender appender;

    /**
     * Minimal concrete implementation of the abstract class under test.
     */
    private static class TestSyslogAppender extends SyslogAppenderBase<Object> {

        @Override
        public Layout<Object> buildLayout() {
            // Not needed for this test – return null.
            return null;
        }

        @Override
        public SyslogOutputStream createOutputStream() throws UnknownHostException, SocketException {
            // Provide dummy host/port values required by the SyslogOutputStream constructor.
            return new SyslogOutputStream("localhost", 0) {

                @Override
                public void write(byte[] b) {
                    // no‑op
                }

                @Override
                public void close() {
                    // no‑op
                }
            };
        }

        @Override
        public int getSeverityForEvent(Object eventObject) {
            // The actual severity is irrelevant for the maxMessageSize tests.
            // Return a constant integer (e.g., 0) to satisfy the abstract contract.
            return 0;
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh instance before each test to avoid state leakage.
        appender = new TestSyslogAppender();
    }

    @AfterEach
    void teardownAfterEach() {
        // Explicitly stop the appender in case start() was invoked in future tests.
        if (appender != null) {
            appender.stop();
            appender = null;
        }
    }

    private static Stream<Arguments> provideTypicalValues() {
        return Stream.of(// typical positive
        Arguments.of(1024), // zero
        Arguments.of(0), // negative
        Arguments.of(-1), // above documented limit
        Arguments.of(70000));
    }

    private static Stream<Arguments> provideBoundaryValues() {
        return Stream.of(// just below limit
        Arguments.of(64999), // exactly at limit
        Arguments.of(65000), // just above limit
        Arguments.of(65001));
    }

    private static Stream<Arguments> provideExtremeValues() {
        return Stream.of(Arguments.of(Integer.MAX_VALUE), Arguments.of(Integer.MIN_VALUE));
    }

    private static Stream<Arguments> provideSequentialUpdates() {
        return Stream.of(// Multiple different values – expect the last one.
        Arguments.of(List.of(2000, 4000, 8000), 8000), // Same value repeated – final should be that value.
        Arguments.of(List.of(12345, 12345), 12345));
    }

    @Test
    void setMaxMessageSize_updatesInternalField() {
        // given
        int expectedSize = 4096;
        // when
        appender.setMaxMessageSize(expectedSize);
        // then
        assertEquals(expectedSize, appender.getMaxMessageSize(), "The maxMessageSize field should be updated by setMaxMessageSize()");
    }

    @Test
    void setMaxMessageSize_allowsZeroAndNegativeValues() {
        // given
        int[] edgeValues = { 0, -1, -12345 };
        for (int value : edgeValues) {
            // when
            appender.setMaxMessageSize(value);
            // then
            assertEquals(value, appender.getMaxMessageSize(), "setMaxMessageSize should store the provided value even if it is zero or negative");
        }
    }

    @Test
    void setMaxMessageSize_respectsUpperLimitWhenUsedInCombination() {
        // given
        int overLimit = SyslogAppenderBase.MAX_MESSAGE_SIZE_LIMIT + 1;
        int withinLimit = SyslogAppenderBase.MAX_MESSAGE_SIZE_LIMIT;
        // when
        appender.setMaxMessageSize(overLimit);
        int storedOver = appender.getMaxMessageSize();
        appender.setMaxMessageSize(withinLimit);
        int storedWithin = appender.getMaxMessageSize();
        // then
        assertEquals(overLimit, storedOver, "The class does not enforce the limit internally; the value should be stored as‑is");
        assertEquals(withinLimit, storedWithin, "The value within the defined limit should be stored unchanged");
    }

    /**
     * Typical and edge values (positive, zero, negative, over‑limit).
     */
    @ParameterizedTest(name = "[{index}] setMaxMessageSize({0}) → expect {0}")
    @MethodSource("provideTypicalValues")
    void setMaxMessageSize_typicalValues(int input) {
        // when
        appender.setMaxMessageSize(input);
        // then
        assertEquals(input, appender.getMaxMessageSize(), () -> "Expected maxMessageSize to be stored as " + input);
    }

    /**
     * Boundary values around the documented limit (65000).
     */
    @ParameterizedTest(name = "[{index}] setMaxMessageSize({0}) → expect {0}")
    @MethodSource("provideBoundaryValues")
    void setMaxMessageSize_boundaryLimits(int input) {
        appender.setMaxMessageSize(input);
        assertEquals(input, appender.getMaxMessageSize(), () -> "Boundary value " + input + " should be stored unchanged");
    }

    /**
     * Extreme integer values (Integer.MAX_VALUE and Integer.MIN_VALUE).
     */
    @ParameterizedTest(name = "[{index}] setMaxMessageSize({0}) → expect {0}")
    @MethodSource("provideExtremeValues")
    void setMaxMessageSize_extremeValues(int input) {
        appender.setMaxMessageSize(input);
        assertEquals(input, appender.getMaxMessageSize(), () -> "Extreme value " + input + " should be stored correctly");
    }

    /**
     * Sequential updates – the final stored value must equal the last argument.
     */
    @ParameterizedTest(name = "[{index}] sequential updates {0} → expect final {1}")
    @MethodSource("provideSequentialUpdates")
    void setMaxMessageSize_sequentialUpdates(List<Integer> inputs, int expectedFinal) {
        // Apply each value in order.
        for (int v : inputs) {
            appender.setMaxMessageSize(v);
        }
        // Verify only the last value is retained.
        assertEquals(expectedFinal, appender.getMaxMessageSize(), () -> "After sequential updates " + inputs + " the final value should be " + expectedFinal);
    }
}
