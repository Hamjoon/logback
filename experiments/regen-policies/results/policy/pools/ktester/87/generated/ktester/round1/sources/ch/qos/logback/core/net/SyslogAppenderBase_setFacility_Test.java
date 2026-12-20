package ch.qos.logback.core.net;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import java.net.SocketException;
import java.net.UnknownHostException;
import java.nio.charset.Charset;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.stream.Stream;
import ch.qos.logback.core.Layout;

@ExtendWith(MockitoExtension.class)
class SyslogAppenderBase_setFacility_Test {

    /**
     * Concrete instance of the abstract SyslogAppenderBase used for testing.
     */
    private SyslogAppenderBase<Object> appender;

    @BeforeEach
    void setupBeforeEach() {
        // Create a minimal concrete subclass that satisfies the abstract contract.
        appender = new SyslogAppenderBase<Object>() {

            @Override
            public Layout<Object> buildLayout() {
                // Layout is not needed for the setFacility tests.
                return null;
            }

            @Override
            public SyslogOutputStream createOutputStream() throws UnknownHostException, SocketException {
                // No real network interaction is required.
                return null;
            }

            @Override
            public int getSeverityForEvent(Object eventObject) {
                // Severity is irrelevant for the current test suite.
                return 0;
            }
        };
    }

    @AfterEach
    void teardownAfterEach() {
        // Help the garbage collector; not strictly necessary but keeps the test tidy.
        appender = null;
    }

    /**
     * Provides the test data for the primary {@code setFacility} group.
     *
     * <p>Each {@link Arguments} consists of:
     * <ul>
     *   <li>the input string (may be {@code null})</li>
     *   <li>the expected value returned by {@link SyslogAppenderBase#getFacility()}</li>
     *   <li>a short description used as the display name of the test case</li>
     * </ul>
     */
    private static Stream<Arguments> providePrimaryFacilityValues() {
        return Stream.of(// null input → null stored
        Arguments.of(null, null, "null input should be stored as null"), // empty string → empty string (trim does nothing)
        Arguments.of("", "", "empty string should be stored unchanged"), // whitespace‑only string → empty string after trim
        Arguments.of("   ", "", "whitespace‑only string should become empty after trim"), // already trimmed regular value
        Arguments.of("LOCAL0", "LOCAL0", "regular trimmed value stays unchanged"), // value with surrounding whitespace
        Arguments.of("  LOCAL1  ", "LOCAL1", "leading/trailing whitespace is trimmed"));
    }

    /**
     * Provides the test data for the additional edge‑case group.
     *
     * <p>These cases explore internal spaces, other whitespace characters,
     * case preservation, and the behaviour of {@link String#trim()} with
     * non‑breaking spaces.
     */
    private static Stream<Arguments> provideAdditionalFacilityValues() {
        return Stream.of(// internal space – trim only affects ends
        Arguments.of("LOCAL 2", "LOCAL 2", "internal space should be preserved after trim"), // tab and newline are trimmed
        Arguments.of("\tLOCAL3\n", "LOCAL3", "tab and newline are considered whitespace and removed by trim"), // lower‑case input – method does not change case
        Arguments.of("local4", "local4", "lower‑case facility should be stored unchanged"), // non‑breaking space (U+00A0) is NOT trimmed by String.trim()
        Arguments.of("\u00A0LOCAL5\u00A0", "\u00A0LOCAL5\u00A0", "non‑breaking spaces are not removed by trim"));
    }

    @Test
    void testSetFacilityTrimsWhitespace() {
        // GIVEN
        String rawFacility = "  USER  ";
        // WHEN
        appender.setFacility(rawFacility);
        // THEN
        assertEquals("USER", appender.getFacility(), "setFacility should trim leading and trailing whitespace");
    }

    @Test
    void testSetFacilityWithNull() {
        // GIVEN
        String nullFacility = null;
        // WHEN
        appender.setFacility(nullFacility);
        // THEN
        assertNull(appender.getFacility(), "setFacility should store null when the input is null");
    }

    @Test
    void testSetFacilityWithAlreadyTrimmedString() {
        // GIVEN
        String facility = "LOCAL0";
        // WHEN
        appender.setFacility(facility);
        // THEN
        assertEquals("LOCAL0", appender.getFacility(), "setFacility should keep an already trimmed string unchanged");
    }

    @Test
    void testSetFacilityWithEmptyString() {
        // GIVEN
        String empty = "   ";
        // WHEN
        appender.setFacility(empty);
        // THEN
        // After trimming, an empty string becomes "" (empty, not null).
        assertEquals("", appender.getFacility(), "setFacility should store an empty string after trimming whitespace-only input");
    }

    @ParameterizedTest(name = "[{index}] {2}")
    @MethodSource("providePrimaryFacilityValues")
    void testSetFacilityPrimaryGroup(String input, String expected, String description) {
        // WHEN
        appender.setFacility(input);
        // THEN
        assertEquals(expected, appender.getFacility(), "setFacility should store the expected value for case: " + description);
    }

    @ParameterizedTest(name = "[{index}] {2}")
    @MethodSource("provideAdditionalFacilityValues")
    void testSetFacilityAdditionalGroup(String input, String expected, String description) {
        // WHEN
        appender.setFacility(input);
        // THEN
        assertEquals(expected, appender.getFacility(), "setFacility should store the expected value for case: " + description);
    }
}