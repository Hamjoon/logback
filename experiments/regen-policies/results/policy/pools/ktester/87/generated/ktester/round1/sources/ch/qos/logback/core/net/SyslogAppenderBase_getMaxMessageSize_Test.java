package ch.qos.logback.core.net;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.junit.jupiter.api.Assertions.*;
import ch.qos.logback.core.Layout;
import java.net.SocketException;
import java.net.UnknownHostException;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.stream.Stream;

@ExtendWith(MockitoExtension.class)
class SyslogAppenderBase_getMaxMessageSize_Test {

    private TestSyslogAppender appender;

    /**
     * Concrete implementation of the abstract {@link SyslogAppenderBase}.
     */
    private static class TestSyslogAppender extends SyslogAppenderBase<String> {

        @Override
        public Layout<String> buildLayout() {
            // not needed for these tests
            return null;
        }

        @Override
        public SyslogOutputStream createOutputStream() throws UnknownHostException, SocketException {
            // not needed for these tests
            return null;
        }

        @Override
        public int getSeverityForEvent(Object eventObject) {
            // dummy implementation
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
        // Help GC and make sure no lingering state.
        appender = null;
    }

    /**
     * Supplies the test data for {@link #testGetMaxMessageSize(Integer, int, String)}.
     *
     * @return a stream of arguments: (value to set, expected getter result, description)
     */
    private static Stream<Arguments> provideMaxMessageSizeCases() {
        return Stream.of(// Default case – no setter call
        Arguments.of(null, 0, "When a SyslogAppenderBase instance is newly created and no maxMessageSize has been set, getMaxMessageSize() should return the default value (0)."), // Typical positive value
        Arguments.of(1024, 1024, "After calling setMaxMessageSize(1024), getMaxMessageSize() must return the same value."), // Upper limit defined by the constant
        Arguments.of(SyslogAppenderBase.MAX_MESSAGE_SIZE_LIMIT, SyslogAppenderBase.MAX_MESSAGE_SIZE_LIMIT, "Setting maxMessageSize to the defined upper limit (MAX_MESSAGE_SIZE_LIMIT) should be reflected exactly."), // Negative value – semantically invalid but allowed by the setter
        Arguments.of(-1, -1, "Even though a negative maxMessageSize is semantically invalid, the class does not enforce validation; the getter should return the negative value that was set."), // Value exceeding the documented limit – no internal clamping
        Arguments.of(70000, 70000, "When a value exceeding the documented limit is set, getMaxMessageSize() should still return the exact value supplied."));
    }

    @Test
    void defaultMaxMessageSizeShouldBeZero() {
        // Given a newly constructed appender (no explicit configuration)
        // When we query the max message size
        int size = appender.getMaxMessageSize();
        // Then it should be the default value (0)
        assertEquals(0, size, "Default maxMessageSize should be 0");
    }

    @Test
    void setMaxMessageSizeShouldBeReturnedByGetter() {
        // Given a specific max message size
        int expectedSize = 4096;
        appender.setMaxMessageSize(expectedSize);
        // When we retrieve it via the getter
        int actualSize = appender.getMaxMessageSize();
        // Then it must match the value we set
        assertEquals(expectedSize, actualSize, "getMaxMessageSize should return the value supplied to setMaxMessageSize");
    }

    @Test
    void setMaxMessageSizeCanAcceptValuesUpToLimit() {
        // The constant defined in SyslogAppenderBase
        int limit = SyslogAppenderBase.MAX_MESSAGE_SIZE_LIMIT;
        // Given a size equal to the limit
        appender.setMaxMessageSize(limit);
        // When we read it back
        int actual = appender.getMaxMessageSize();
        // Then it should be exactly the limit (the class does not enforce a lower bound)
        assertEquals(limit, actual, "getMaxMessageSize should return the limit value when set to MAX_MESSAGE_SIZE_LIMIT");
    }

    /**
     * Parameterized test that covers all scenarios for {@code getMaxMessageSize()}.
     *
     * <ul>
     *   <li>When no value is set, the default should be {@code 0}.</li>
     *   <li>Typical positive values (e.g., 1024) are returned unchanged.</li>
     *   <li>Values equal to the documented upper limit (65000) are accepted.</li>
     *   <li>Negative values are allowed because the setter does not validate input.</li>
     *   <li>Values exceeding the documented limit (e.g., 70000) are also returned unchanged.</li>
     * </ul>
     *
     * @param setValue   the value passed to {@code setMaxMessageSize}; {@code null} means the setter is not called.
     * @param expected   the value we expect {@code getMaxMessageSize()} to return.
     * @param description a human‑readable description of the scenario (used only for test naming).
     */
    @ParameterizedTest(name = "{index}: {2}")
    @MethodSource("provideMaxMessageSizeCases")
    void testGetMaxMessageSize(Integer setValue, int expected, String description) {
        // Arrange: optionally set a custom maxMessageSize
        if (setValue != null) {
            appender.setMaxMessageSize(setValue);
        }
        // Act: retrieve the current maxMessageSize
        int actual = appender.getMaxMessageSize();
        // Assert: the getter must return exactly what we expect
        assertEquals(expected, actual, () -> "Expected getMaxMessageSize() to return " + expected + " for case: " + description);
    }
}
