package ch.qos.logback.core.net;

import ch.qos.logback.core.Layout;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.junit.jupiter.api.Assertions.assertEquals;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.stream.Stream;
import static org.junit.jupiter.params.provider.Arguments.arguments;

@ExtendWith(MockitoExtension.class)
class SyslogAppenderBase_setMaxMessageSize_Test {

    @Mock
    Layout<String> mockLayout;

    @Mock
    SyslogOutputStream mockSos;

    private TestSyslogAppender appender;

    /**
     * A very small concrete implementation used only for testing.
     */
    private static class TestSyslogAppender extends SyslogAppenderBase<String> {

        private final Layout<String> layout;

        private final SyslogOutputStream sos;

        TestSyslogAppender(Layout<String> layout, SyslogOutputStream sos) {
            this.layout = layout;
            this.sos = sos;
        }

        @Override
        public Layout<String> buildLayout() {
            return layout;
        }

        @Override
        public SyslogOutputStream createOutputStream() {
            return sos;
        }

        @Override
        public int getSeverityForEvent(Object eventObject) {
            // For the purpose of these tests the severity is irrelevant.
            return 0;
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // Initialise a fresh appender instance before each test.
        appender = new TestSyslogAppender(mockLayout, mockSos);
    }

    @AfterEach
    void teardownAfterEach() {
        // Ensure the appender is stopped after each test to avoid side‑effects.
        appender.stop();
    }

    /**
     * Provides the test data extracted from the supplied JSON. Each {@link Arguments}
     * consists of: the value passed to the setter, the expected value returned by
     * the getter, and a human‑readable description.
     */
    private static Stream<Arguments> provideMaxMessageSizeCases() {
        return Stream.of(// 0 – explicit zero
        arguments(0, 0, "Verify that setting maxMessageSize to 0 stores the value correctly; getMaxMessageSize should return 0."), // typical positive value
        arguments(1024, 1024, "Typical usage: set a moderate positive size (1 KiB) and ensure it is reflected by getMaxMessageSize."), // boundary equal to documented limit
        arguments(SyslogAppenderBase.MAX_MESSAGE_SIZE_LIMIT, SyslogAppenderBase.MAX_MESSAGE_SIZE_LIMIT, "Boundary condition: set the value equal to the documented MAX_MESSAGE_SIZE_LIMIT and verify it is stored unchanged."), // just above the documented limit
        arguments(SyslogAppenderBase.MAX_MESSAGE_SIZE_LIMIT + 1, SyslogAppenderBase.MAX_MESSAGE_SIZE_LIMIT + 1, "Above‑limit case: the method does not enforce the limit, so a value greater than MAX_MESSAGE_SIZE_LIMIT should be accepted and returned unchanged."), // negative value
        arguments(-1, -1, "Negative value: ensure that the setter stores negative numbers without validation (as per current implementation)."), // maximum int value
        arguments(Integer.MAX_VALUE, Integer.MAX_VALUE, "Maximum int value: confirm that the setter can handle the largest possible int without overflow."));
    }

    @Test
    void testSetMaxMessageSize() {
        // given
        int expectedSize = 42_000;
        // when
        appender.setMaxMessageSize(expectedSize);
        // then
        assertEquals(expectedSize, appender.getMaxMessageSize(), "The maxMessageSize field should be updated by setMaxMessageSize()");
    }

    @Test
    void testSetMaxMessageSizeZero() {
        // given
        int expectedSize = 0;
        // when
        appender.setMaxMessageSize(expectedSize);
        // then
        assertEquals(expectedSize, appender.getMaxMessageSize(), "Zero should be accepted as a valid maxMessageSize");
    }

    @Test
    void testSetMaxMessageSizeAboveLimit() {
        // given
        int expectedSize = SyslogAppenderBase.MAX_MESSAGE_SIZE_LIMIT + 10_000;
        // when
        appender.setMaxMessageSize(expectedSize);
        // then
        assertEquals(expectedSize, appender.getMaxMessageSize(), "Values above the documented limit are stored as‑is; validation is performed elsewhere.");
    }

    /**
     * Parameterized test covering the full set of JSON‑driven scenarios for
     * {@code setMaxMessageSize}. The method simply stores the supplied value,
     * so each case asserts that the getter returns exactly what was set.
     */
    @ParameterizedTest(name = "{index}: setMaxMessageSize({0}) → expected {1} – {2}")
    @MethodSource("provideMaxMessageSizeCases")
    void testSetMaxMessageSizeParameterized(int input, int expected, String description) {
        // when
        appender.setMaxMessageSize(input);
        // then
        assertEquals(expected, appender.getMaxMessageSize(), description);
    }

    /**
     * Verifies the default state of the field before any setter invocation.
     * Java initializes primitive {@code int} fields to {@code 0}, which is the
     * expected baseline.
     */
    @Test
    void testDefaultMaxMessageSize() {
        assertEquals(0, appender.getMaxMessageSize(), "Default maxMessageSize should be 0 before any call to setMaxMessageSize.");
    }
}
