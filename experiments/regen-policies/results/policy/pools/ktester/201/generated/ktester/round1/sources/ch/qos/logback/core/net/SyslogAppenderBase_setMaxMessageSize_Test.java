package ch.qos.logback.core.net;

import ch.qos.logback.core.Layout;
import org.junit.jupiter.api.*;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import java.net.SocketException;
import java.net.UnknownHostException;
import static org.junit.jupiter.api.Assertions.assertEquals;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.stream.Stream;
import org.junit.jupiter.api.extension.ExtendWith;

@ExtendWith(MockitoExtension.class)
class SyslogAppenderBase_setMaxMessageSize_Test {

    private TestSyslogAppender appender;

    /**
     * Minimal concrete implementation of the abstract class.
     */
    private static class TestSyslogAppender extends SyslogAppenderBase<String> {

        @Override
        public Layout<String> buildLayout() {
            // Layout is not needed for the setMaxMessageSize tests.
            return null;
        }

        @Override
        public SyslogOutputStream createOutputStream() throws UnknownHostException, SocketException {
            // Output stream is not needed for the setMaxMessageSize tests.
            return null;
        }

        @Override
        public int getSeverityForEvent(Object eventObject) {
            // Severity mapping is irrelevant for this test.
            return 0;
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh instance for each test to avoid side‑effects.
        appender = new TestSyslogAppender();
    }

    @AfterEach
    void teardownAfterEach() {
        // Explicitly release the reference – helpful for memory‑leak detection tools.
        appender = null;
    }

    /**
     * Supplies the arguments for {@link #setMaxMessageSize_shouldStoreProvidedValue(int, int)}.
     */
    private static Stream<Arguments> provideMaxMessageSizeValues() {
        return Stream.of(// typical positive
        Arguments.of(1024, 1024), // zero
        Arguments.of(0, 0), // negative
        Arguments.of(-1, -1), // boundary
        Arguments.of(SyslogAppenderBase.MAX_MESSAGE_SIZE_LIMIT, SyslogAppenderBase.MAX_MESSAGE_SIZE_LIMIT), Arguments.of(SyslogAppenderBase.MAX_MESSAGE_SIZE_LIMIT + 1, // just above limit
        SyslogAppenderBase.MAX_MESSAGE_SIZE_LIMIT + 1), // extreme positive
        Arguments.of(Integer.MAX_VALUE, Integer.MAX_VALUE), // extreme negative
        Arguments.of(Integer.MIN_VALUE, Integer.MIN_VALUE));
    }

    @Test
    void setMaxMessageSize_shouldStoreProvidedValue() {
        // GIVEN
        int expected = 12345;
        // WHEN
        appender.setMaxMessageSize(expected);
        // THEN
        assertEquals(expected, appender.getMaxMessageSize(), "The maxMessageSize field should contain the value supplied to setMaxMessageSize");
    }

    @Test
    void setMaxMessageSize_shouldAcceptBoundaryValue() {
        // GIVEN
        // 65000
        int boundary = SyslogAppenderBase.MAX_MESSAGE_SIZE_LIMIT;
        // WHEN
        appender.setMaxMessageSize(boundary);
        // THEN
        assertEquals(boundary, appender.getMaxMessageSize(), "The maxMessageSize field should accept the defined upper limit");
    }

    @Test
    void setMaxMessageSize_shouldAllowZeroAndNegativeValues() {
        // The implementation does not validate the argument, so any int is permitted.
        int[] testValues = { 0, -1, -999 };
        for (int value : testValues) {
            // WHEN
            appender.setMaxMessageSize(value);
            // THEN
            assertEquals(value, appender.getMaxMessageSize(), "setMaxMessageSize should store the exact value even if it is zero or negative");
        }
    }

    /**
     * Verifies that invoking {@code setMaxMessageSize} multiple times overwrites the
     * previously stored value. The final stored value must be the one from the last call.
     */
    @Test
    void setMaxMessageSize_multipleCalls_overwritesPreviousValue() {
        // GIVEN – first call
        appender.setMaxMessageSize(2048);
        // WHEN – second call with a different value
        appender.setMaxMessageSize(4096);
        // THEN – the getter should return the value from the last call
        assertEquals(4096, appender.getMaxMessageSize(), "Calling setMaxMessageSize twice should overwrite the previous value; the final value should be the last one set.");
    }
}