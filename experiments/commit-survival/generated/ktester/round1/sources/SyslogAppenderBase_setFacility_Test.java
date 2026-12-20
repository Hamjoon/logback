package ch.qos.logback.core.net;

import ch.qos.logback.core.Layout;
import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.stream.Stream;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.api.extension.ExtendWith;

@ExtendWith(MockitoExtension.class)
class SyslogAppenderBase_setFacility_Test {

    private TestSyslogAppender appender;

    /**
     * Minimal concrete implementation of the abstract SyslogAppenderBase
     */
    private static class TestSyslogAppender extends SyslogAppenderBase<Object> {

        @Override
        public Layout<Object> buildLayout() {
            return null;
        }

        @Override
        public SyslogOutputStream createOutputStream() {
            return null;
        }

        @Override
        public int getSeverityForEvent(Object eventObject) {
            return 0;
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        appender = new TestSyslogAppender();
    }

    @AfterEach
    void teardownAfterEach() {
        // Ensure the appender is stopped after each test to avoid side‑effects
        if (appender != null) {
            appender.stop();
        }
    }

    /**
     * Provides a stream of arguments: the raw facility string passed to {@code setFacility}
     * and the expected value returned by {@code getFacility()} after trimming.
     */
    private static Stream<Arguments> facilityProvider() {
        return Stream.of(// group: setFacility
        Arguments.of(null, null, "null input should result in null facility"), Arguments.of("LOCAL0", "LOCAL0", "already trimmed string stays unchanged"), Arguments.of("  LOCAL1  ", "LOCAL1", "leading/trailing spaces are trimmed"), Arguments.of("", "", "empty string stays empty"), Arguments.of("   \t\n  ", "", "string consisting only of whitespace becomes empty"), // group: setFacilityAdditional
        Arguments.of("LOCAL 2", "LOCAL 2", "internal whitespace is preserved"), Arguments.of("\u00A0LOCAL3\u00A0", "\u00A0LOCAL3\u00A0", "non‑breaking spaces are not removed by trim"), Arguments.of("\u0001LOCAL4\u0001", "LOCAL4", "control characters (<= U+0020) are trimmed from both ends"), Arguments.of("LOCAL5\n", "LOCAL5", "trailing newline is removed by trim"), Arguments.of(" \u00A0LOCAL7 ", "\u00A0LOCAL7", "regular spaces are trimmed, NBSP remains"));
    }

    @Test
    void setFacilityShouldStoreNullWhenArgumentIsNull() {
        // given
        String input = null;
        // when
        appender.setFacility(input);
        // then
        assertNull(appender.getFacility(), "Facility should be null when setFacility is called with null");
    }

    @Test
    void setFacilityShouldTrimWhitespace() {
        // given
        String input = "  USER  ";
        // when
        appender.setFacility(input);
        // then
        assertEquals("USER", appender.getFacility(), "Facility string should be trimmed of leading/trailing whitespace");
    }

    @Test
    void setFacilityShouldAcceptAlreadyTrimmedString() {
        // given
        String input = "LOCAL0";
        // when
        appender.setFacility(input);
        // then
        assertEquals("LOCAL0", appender.getFacility(), "Facility string should be stored unchanged when already trimmed");
    }

    @ParameterizedTest(name = "[{index}] {2}")
    @MethodSource("facilityProvider")
    void setFacility_ShouldStoreExpectedValue(String input, String expected, String _description) {
        // when
        appender.setFacility(input);
        // then
        assertEquals(expected, appender.getFacility(), "Facility stored value does not match expectation for input: " + input);
    }

    @Test
    void setFacility_SequentialCalls_LastCallWins() {
        // first call with a non‑null value
        appender.setFacility("LOCAL6");
        assertEquals("LOCAL6", appender.getFacility(), "First call should store the provided non‑null facility");
        // second call with null should reset the field to null
        appender.setFacility(null);
        assertNull(appender.getFacility(), "Second call with null should reset facility to null");
    }
}