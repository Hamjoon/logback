package ch.qos.logback.core.net;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import ch.qos.logback.core.Layout;
import java.net.SocketException;
import java.net.UnknownHostException;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.stream.Stream;

@ExtendWith(MockitoExtension.class)
class SyslogAppenderBase_getMaxMessageSize_Test {

    @Mock
    Layout<Object> mockLayout;

    @Mock
    SyslogOutputStream mockSyslogOutputStream;

    private SyslogAppenderBase<Object> appender;

    @BeforeEach
    void setupBeforeEach() {
        // Create a concrete instance of the abstract SyslogAppenderBase
        appender = new SyslogAppenderBase<Object>() {

            @Override
            public Layout<Object> buildLayout() {
                return mockLayout;
            }

            @Override
            public SyslogOutputStream createOutputStream() throws UnknownHostException, SocketException {
                return mockSyslogOutputStream;
            }

            @Override
            public int getSeverityForEvent(Object eventObject) {
                // Severity is not relevant for the getMaxMessageSize tests
                return 0;
            }
        };
    }

    @AfterEach
    void teardownAfterEach() {
        // Ensure the appender is stopped after each test to release any resources
        appender.stop();
    }

    /**
     * Provides a variety of single values that are set via {@code setMaxMessageSize}
     * and then read back with {@code getMaxMessageSize}.
     */
    private static Stream<Arguments> provideSingleSizeAssignments() {
        return Stream.of(// Valid size assignment
        Arguments.of(1024, 1024, "Typical positive value"), // Upper documented limit
        Arguments.of(65000, 65000, "Exact upper limit defined by MAX_MESSAGE_SIZE_LIMIT"), // Out‑of‑range (greater than limit)
        Arguments.of(70000, 70000, "Value larger than documented limit"), // Negative value (no validation in setter)
        Arguments.of(-1, -1, "Negative value should be stored as‑is"), // Explicit zero
        Arguments.of(0, 0, "Explicit zero should behave like the default"), // Smallest positive non‑zero
        Arguments.of(1, 1, "Smallest positive value"), // Just below the documented limit (note: 65535 > 65000, but still allowed)
        Arguments.of(65535, 65535, "Value just below Integer.MAX_VALUE"), // Extreme positive integer
        Arguments.of(Integer.MAX_VALUE, Integer.MAX_VALUE, "Integer.MAX_VALUE should be stored unchanged"), // Extreme negative integer
        Arguments.of(Integer.MIN_VALUE, Integer.MIN_VALUE, "Integer.MIN_VALUE should be stored unchanged"));
    }

    /**
     * Provides pairs of sequential assignments and the expected final value.
     */
    private static Stream<Arguments> provideSequentialAssignments() {
        return Stream.of(// Different values, last one wins
        Arguments.of(5000, 8000, 8000, "Two different values, expect the second"), // Same value assigned twice
        Arguments.of(12345, 12345, 12345, "Identical consecutive assignments"));
    }

    @Test
    void defaultMaxMessageSizeShouldBeZero() {
        // Given a freshly created appender (no explicit size set)
        // When we query the max message size
        int actual = appender.getMaxMessageSize();
        // Then it should be the default value (0)
        assertEquals(0, actual, "Default maxMessageSize should be 0");
    }

    @Test
    void setMaxMessageSizeShouldBeReturnedByGetter() {
        // Given a specific max message size
        int expectedSize = 4096;
        appender.setMaxMessageSize(expectedSize);
        // When we retrieve it
        int actualSize = appender.getMaxMessageSize();
        // Then it should match the value we set
        assertEquals(expectedSize, actualSize, "getMaxMessageSize should return the value set via setMaxMessageSize");
    }

    @Test
    void setMaxMessageSizeBeyondLimitShouldReturnExactValue() {
        // The class defines a constant MAX_MESSAGE_SIZE_LIMIT = 65000,
        // but the setter does not enforce it, so we verify the getter reflects any value.
        int oversized = 70000;
        appender.setMaxMessageSize(oversized);
        assertEquals(oversized, appender.getMaxMessageSize(), "Getter should return the value even if it exceeds the documented limit");
    }

    @ParameterizedTest(name = "[{index}] set={0} => expected={1} ({2})")
    @MethodSource("provideSingleSizeAssignments")
    void testSetMaxMessageSizeSingleAssignment(int inputSize, int expected, String description) {
        // When we set the size
        appender.setMaxMessageSize(inputSize);
        // Then the getter must return exactly what was set
        assertEquals(expected, appender.getMaxMessageSize(), () -> "Failed for case: " + description);
    }

    @ParameterizedTest(name = "[{index}] first={0}, second={1} => expected={2} ({3})")
    @MethodSource("provideSequentialAssignments")
    void testMultipleSequentialAssignments(int first, int second, int expected, String description) {
        appender.setMaxMessageSize(first);
        appender.setMaxMessageSize(second);
        assertEquals(expected, appender.getMaxMessageSize(), () -> "Failed for case: " + description);
    }

    @Test
    void testMaxMessageSizePreservedAfterStartAndStop() {
        // Arrange: set a size before the lifecycle starts
        int size = 4096;
        appender.setMaxMessageSize(size);
        // Act: invoke start() and stop()
        // uses mocked layout/output stream – no side‑effects for size
        appender.start();
        appender.stop();
        // Assert: the size remains unchanged
        assertEquals(size, appender.getMaxMessageSize(), "maxMessageSize must survive start()/stop() lifecycle calls");
    }
}
