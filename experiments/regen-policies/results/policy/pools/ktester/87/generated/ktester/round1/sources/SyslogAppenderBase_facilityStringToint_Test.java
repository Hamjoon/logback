package ch.qos.logback.core.net;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import static org.junit.jupiter.api.Assertions.*;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.stream.Stream;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;

@ExtendWith(MockitoExtension.class)
class SyslogAppenderBase_facilityStringToint_Test {

    private static Stream<Arguments> validFacilityProvider() {
        return Stream.of(Arguments.of("KERN", SyslogConstants.LOG_KERN), Arguments.of("user", SyslogConstants.LOG_USER), Arguments.of("MaIl", SyslogConstants.LOG_MAIL), Arguments.of("daemon", SyslogConstants.LOG_DAEMON), Arguments.of("AUTH", SyslogConstants.LOG_AUTH), Arguments.of("syslog", SyslogConstants.LOG_SYSLOG), Arguments.of("lpr", SyslogConstants.LOG_LPR), Arguments.of("NEWS", SyslogConstants.LOG_NEWS), Arguments.of("uUcp", SyslogConstants.LOG_UUCP), Arguments.of("cron", SyslogConstants.LOG_CRON), Arguments.of("authpriv", SyslogConstants.LOG_AUTHPRIV), Arguments.of("FTP", SyslogConstants.LOG_FTP), Arguments.of("ntp", SyslogConstants.LOG_NTP), Arguments.of("audit", SyslogConstants.LOG_AUDIT), Arguments.of("ALERT", SyslogConstants.LOG_ALERT), Arguments.of("clock", SyslogConstants.LOG_CLOCK), Arguments.of("LOCAL0", SyslogConstants.LOG_LOCAL0), Arguments.of("local1", SyslogConstants.LOG_LOCAL1), Arguments.of("LoCaL2", SyslogConstants.LOG_LOCAL2), Arguments.of("LOCAL3", SyslogConstants.LOG_LOCAL3), Arguments.of("local4", SyslogConstants.LOG_LOCAL4), Arguments.of("LOCAL5", SyslogConstants.LOG_LOCAL5), Arguments.of("local6", SyslogConstants.LOG_LOCAL6), Arguments.of("LOCAL7", SyslogConstants.LOG_LOCAL7), // Additional mixed‑case variation from the JSON matrix
        Arguments.of("lOcAl5", SyslogConstants.LOG_LOCAL5));
    }

    private static Stream<Arguments> invalidFacilityProvider() {
        return Stream.of(// Unknown facility
        Arguments.of("UNKNOWN", "UNKNOWN is not a valid syslog facility string"), // Null argument – concatenation yields the literal "null"
        Arguments.of(null, "null is not a valid syslog facility string"), // Whitespace handling
        Arguments.of(" LOCAL0", " LOCAL0 is not a valid syslog facility string"), Arguments.of("LOCAL0 ", "LOCAL0  is not a valid syslog facility string"), Arguments.of("\tLOCAL1\n", "\tLOCAL1\n is not a valid syslog facility string"), // Empty / blank strings
        Arguments.of("", " is not a valid syslog facility string"), Arguments.of("   ", "    is not a valid syslog facility string"), // Extra characters
        Arguments.of("KERN0", "KERN0 is not a valid syslog facility string"), Arguments.of("LOCAL0X", "LOCAL0X is not a valid syslog facility string"), Arguments.of("LOCAL0LOCAL1", "LOCAL0LOCAL1 is not a valid syslog facility string"), // Non‑ASCII Unicode strings
        // Cyrillic look‑alike
        Arguments.// Cyrillic look‑alike
        of(// Cyrillic look‑alike
        "КЕРН", "КЕРН is not a valid syslog facility string"), // Japanese characters
        Arguments.// Japanese characters
        of(// Japanese characters
        "ローカル0", "ローカル0 is not a valid syslog facility string"), // Internal whitespace
        Arguments.of("LOCAL 0", "LOCAL 0 is not a valid syslog facility string"), Arguments.of("LO CAL0", "LO CAL0 is not a valid syslog facility string"), Arguments.of("L O C A L0", "L O C A L0 is not a valid syslog facility string"));
    }

    @Test
    void testFacilityStringTointValidMappings() {
        // Verify that each known facility string maps to the correct constant.
        assertEquals(SyslogConstants.LOG_KERN, SyslogAppenderBase.facilityStringToint("KERN"));
        assertEquals(SyslogConstants.LOG_USER, SyslogAppenderBase.facilityStringToint("USER"));
        assertEquals(SyslogConstants.LOG_MAIL, SyslogAppenderBase.facilityStringToint("MAIL"));
        assertEquals(SyslogConstants.LOG_DAEMON, SyslogAppenderBase.facilityStringToint("DAEMON"));
        assertEquals(SyslogConstants.LOG_AUTH, SyslogAppenderBase.facilityStringToint("AUTH"));
        assertEquals(SyslogConstants.LOG_SYSLOG, SyslogAppenderBase.facilityStringToint("SYSLOG"));
        assertEquals(SyslogConstants.LOG_LPR, SyslogAppenderBase.facilityStringToint("LPR"));
        assertEquals(SyslogConstants.LOG_NEWS, SyslogAppenderBase.facilityStringToint("NEWS"));
        assertEquals(SyslogConstants.LOG_UUCP, SyslogAppenderBase.facilityStringToint("UUCP"));
        assertEquals(SyslogConstants.LOG_CRON, SyslogAppenderBase.facilityStringToint("CRON"));
        assertEquals(SyslogConstants.LOG_AUTHPRIV, SyslogAppenderBase.facilityStringToint("AUTHPRIV"));
        assertEquals(SyslogConstants.LOG_FTP, SyslogAppenderBase.facilityStringToint("FTP"));
        assertEquals(SyslogConstants.LOG_NTP, SyslogAppenderBase.facilityStringToint("NTP"));
        assertEquals(SyslogConstants.LOG_AUDIT, SyslogAppenderBase.facilityStringToint("AUDIT"));
        assertEquals(SyslogConstants.LOG_ALERT, SyslogAppenderBase.facilityStringToint("ALERT"));
        assertEquals(SyslogConstants.LOG_CLOCK, SyslogAppenderBase.facilityStringToint("CLOCK"));
        assertEquals(SyslogConstants.LOG_LOCAL0, SyslogAppenderBase.facilityStringToint("LOCAL0"));
        assertEquals(SyslogConstants.LOG_LOCAL1, SyslogAppenderBase.facilityStringToint("LOCAL1"));
        assertEquals(SyslogConstants.LOG_LOCAL2, SyslogAppenderBase.facilityStringToint("LOCAL2"));
        assertEquals(SyslogConstants.LOG_LOCAL3, SyslogAppenderBase.facilityStringToint("LOCAL3"));
        assertEquals(SyslogConstants.LOG_LOCAL4, SyslogAppenderBase.facilityStringToint("LOCAL4"));
        assertEquals(SyslogConstants.LOG_LOCAL5, SyslogAppenderBase.facilityStringToint("LOCAL5"));
        assertEquals(SyslogConstants.LOG_LOCAL6, SyslogAppenderBase.facilityStringToint("LOCAL6"));
        assertEquals(SyslogConstants.LOG_LOCAL7, SyslogAppenderBase.facilityStringToint("LOCAL7"));
    }

    @Test
    void testFacilityStringTointInvalidInput() {
        // An unknown facility string must result in IllegalArgumentException.
        IllegalArgumentException exception = assertThrows(IllegalArgumentException.class, () -> SyslogAppenderBase.facilityStringToint("UNKNOWN_FACILITY"));
        assertTrue(exception.getMessage().contains("UNKNOWN_FACILITY"));
    }

    @Test
    void testFacilityStringTointCaseInsensitivity() {
        // The method should be case‑insensitive.
        assertEquals(SyslogConstants.LOG_KERN, SyslogAppenderBase.facilityStringToint("kern"));
        assertEquals(SyslogConstants.LOG_USER, SyslogAppenderBase.facilityStringToint("UsEr"));
        assertEquals(SyslogConstants.LOG_LOCAL7, SyslogAppenderBase.facilityStringToint("local7"));
    }

    /* -------------------------------------------------------------
     *  Invalid facility strings – expect IllegalArgumentException
     * ------------------------------------------------------------- */
    @ParameterizedTest(name = "[{index}] Invalid \"{0}\"")
    @MethodSource("invalidFacilityProvider")
    void testFacilityStringTointInvalidMappings(String input, String expectedMessage) {
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> SyslogAppenderBase.facilityStringToint(input), () -> "Expected IllegalArgumentException for input: " + input);
        assertEquals(expectedMessage, ex.getMessage(), () -> "Exception message mismatch for input: " + input);
    }
}
