package ch.qos.logback.core.net;

import java.io.IOException;
import java.net.SocketException;
import java.net.UnknownHostException;
import java.nio.charset.Charset;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.List;
import java.util.Map;
import java.util.stream.Stream;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import static org.junit.jupiter.api.Assertions.*;
import ch.qos.logback.core.Layout;

@ExtendWith(MockitoExtension.class)
class SyslogAppenderBase_getFacility_Test {

    private TestAppender appender;

    /**
     * Concrete implementation used only for testing.
     */
    private static class TestAppender extends SyslogAppenderBase<String> {

        @Override
        public Layout<String> buildLayout() {
            // not needed for this test
            return null;
        }

        @Override
        public SyslogOutputStream createOutputStream() throws UnknownHostException, SocketException {
            // not needed for this test
            return null;
        }

        @Override
        public int getSeverityForEvent(Object eventObject) {
            // not needed for this test
            return 0;
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh instance for every test method.
        appender = new TestAppender();
    }

    @AfterEach
    void teardownAfterEach() {
        // Explicitly stop the appender in case start() was called in a future test.
        if (appender != null) {
            appender.stop();
        }
        appender = null;
    }

    /**
     * Provides a stream of arguments, each representing one test case from the
     * JSON specification.  The structure of each argument is:
     *
     * <ul>
     *   <li>displayName – a human readable description (used by @DisplayName)</li>
     *   <li>operations  – a list of maps; each map contains a {@code parameter}
     *                    key and a {@code value} key.  Supported parameters are
     *                    {@code facilityStr}, {@code start}, {@code stop},
     *                    {@code syslogHost}.</li>
     *   <li>expected    – the expected result of {@code getFacility()} after
     *                    performing all operations.</li>
     * </ul>
     */
    private static Stream<Arguments> facilityScenarios() {
        // Helper to create a long string (200 characters) for the stress test.
        String longString = "L".repeat(200);
        return Stream.of(// 1. Default facility (no prior set)
        Arguments.of("Default facility (no prior set)", List.of(), null), // 2. Single valid facility assignment
        Arguments.of("Single valid facility assignment", List.of(Map.of("parameter", "facilityStr", "value", "LOCAL0")), "LOCAL0"), // 3. Empty string as facility
        Arguments.of("Empty string as facility", List.of(Map.of("parameter", "facilityStr", "value", "")), ""), // 4. Whitespace‑only facility string
        Arguments.of("Whitespace‑only facility string", List.of(Map.of("parameter", "facilityStr", "value", "   ")), "   "), // 5. Numeric string as facility
        Arguments.of("Numeric string as facility", List.of(Map.of("parameter", "facilityStr", "value", "12345")), "12345"), // 6. Very long facility string (stress test)
        Arguments.of("Very long facility string (stress test)", List.of(Map.of("parameter", "facilityStr", "value", longString)), longString), // 7. Repeated identical assignments
        Arguments.of("Repeated identical assignments", List.of(Map.of("parameter", "facilityStr", "value", "LOCAL2"), Map.of("parameter", "facilityStr", "value", "LOCAL2")), "LOCAL2"), // 8. Facility set to null after a previous non‑null value
        Arguments.of("Facility set to null after a previous non‑null value", List.of(Map.of("parameter", "facilityStr", "value", "LOCAL1"), Map.of("parameter", "facilityStr", "value", null)), null), // 9. Facility set before start() and after stop()
        Arguments.of("Facility set before start() and after stop()", List.of(Map.of("parameter", "facilityStr", "value", "LOCAL3"), Map.of("parameter", "start", "value", true), Map.of("parameter", "stop", "value", true)), "LOCAL3"), // 10. Facility unchanged after modifying unrelated property
        Arguments.of("Facility unchanged after modifying unrelated property", List.of(Map.of("parameter", "facilityStr", "value", "LOCAL4"), Map.of("parameter", "syslogHost", "value", "example.com")), "LOCAL4"), // 11. Explicit null assignment as first operation
        Arguments.of("Explicit null assignment as first operation", List.of(Map.of("parameter", "facilityStr", "value", null)), null));
    }

    @Test
    void facilityIsNullWhenNotSet() {
        // Given – nothing has been configured yet (the default state).
        // When
        String facility = appender.getFacility();
        // Then
        assertNull(facility, "Facility should be null before any value is set");
    }

    @Test
    void facilityIsReturnedAfterBeingSet() {
        // Given
        String expected = "LOCAL0";
        // When
        appender.setFacility(expected);
        String actual = appender.getFacility();
        // Then
        assertEquals(expected, actual, "getFacility() should return the value set via setFacility()");
    }

    @Test
    void facilityCanBeChangedMultipleTimes() {
        // Given
        String first = "USER";
        String second = "MAIL";
        // When
        appender.setFacility(first);
        String afterFirst = appender.getFacility();
        appender.setFacility(second);
        String afterSecond = appender.getFacility();
        // Then
        assertEquals(first, afterFirst, "First set value should be returned");
        assertEquals(second, afterSecond, "Second set value should overwrite the first one");
    }

    @Test
    void setFacilityAcceptsNull() {
        // Given
        // set a non‑null value first
        appender.setFacility("KERN");
        // When
        appender.setFacility(null);
        String actual = appender.getFacility();
        // Then
        assertNull(actual, "Setting facility to null should result in a null return value");
    }

    @ParameterizedTest(name = "{0}")
    @MethodSource("facilityScenarios")
    void facilityScenarios(String displayName, List<Map<String, Object>> operations, String expected) {
        // Apply each operation in order.
        for (Map<String, Object> op : operations) {
            String param = (String) op.get("parameter");
            Object value = op.get("value");
            switch(param) {
                case "facilityStr":
                    // value may be null or a String
                    appender.setFacility((String) value);
                    break;
                case "start":
                    if (Boolean.TRUE.equals(value)) {
                        appender.start();
                    }
                    break;
                case "stop":
                    if (Boolean.TRUE.equals(value)) {
                        appender.stop();
                    }
                    break;
                case "syslogHost":
                    appender.setSyslogHost((String) value);
                    break;
                default:
                    fail("Unsupported operation parameter: " + param);
            }
        }
        // Verify the final state.
        assertEquals(expected, appender.getFacility(), () -> "After operations " + operations + " expected facility to be " + expected);
    }
}