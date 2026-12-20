package ch.qos.logback.core.net;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import ch.qos.logback.core.net.SyslogConstants;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.stream.Stream;
import org.junit.jupiter.api.extension.ExtendWith;

@ExtendWith(MockitoExtension.class)
class SyslogAppenderBase_facilityStringToint_Test {

    private static Stream<Arguments> validExactProvider() {
        return Stream.of(Arguments.of("KERN", SyslogConstants.LOG_KERN), Arguments.of("USER", SyslogConstants.LOG_USER), Arguments.of("MAIL", SyslogConstants.LOG_MAIL), Arguments.of("DAEMON", SyslogConstants.LOG_DAEMON), Arguments.of("AUTH", SyslogConstants.LOG_AUTH), Arguments.of("SYSLOG", SyslogConstants.LOG_SYSLOG), Arguments.of("LPR", SyslogConstants.LOG_LPR), Arguments.of("NEWS", SyslogConstants.LOG_NEWS), Arguments.of("UUCP", SyslogConstants.LOG_UUCP), Arguments.of("CRON", SyslogConstants.LOG_CRON), Arguments.of("AUTHPRIV", SyslogConstants.LOG_AUTHPRIV), Arguments.of("FTP", SyslogConstants.LOG_FTP), Arguments.of("NTP", SyslogConstants.LOG_NTP), Arguments.of("AUDIT", SyslogConstants.LOG_AUDIT), Arguments.of("ALERT", SyslogConstants.LOG_ALERT), Arguments.of("CLOCK", SyslogConstants.LOG_CLOCK), Arguments.of("LOCAL0", SyslogConstants.LOG_LOCAL0), Arguments.of("LOCAL1", SyslogConstants.LOG_LOCAL1), Arguments.of("LOCAL2", SyslogConstants.LOG_LOCAL2), Arguments.of("LOCAL3", SyslogConstants.LOG_LOCAL3), Arguments.of("LOCAL4", SyslogConstants.LOG_LOCAL4), Arguments.of("LOCAL5", SyslogConstants.LOG_LOCAL5), Arguments.of("LOCAL6", SyslogConstants.LOG_LOCAL6), Arguments.of("LOCAL7", SyslogConstants.LOG_LOCAL7));
    }

    private static Stream<Arguments> validMixedProvider() {
        return Stream.of(// basic mixed cases
        Arguments.of("kern", SyslogConstants.LOG_KERN), Arguments.of("User", SyslogConstants.LOG_USER), Arguments.of("LoCaL7", SyslogConstants.LOG_LOCAL7), // additional mixed cases from the JSON spec
        Arguments.of("lPr", SyslogConstants.LOG_LPR), Arguments.of("AuThPrIv", SyslogConstants.LOG_AUTHPRIV), Arguments.of("cLoCk", SyslogConstants.LOG_CLOCK), Arguments.of("LoCaL3", SyslogConstants.LOG_LOCAL3));
    }

    private static Stream<Arguments> invalidProvider() {
        return Stream.of(// unknown facility
        Arguments.of("INVALID_FACILITY", "INVALID_FACILITY"), // empty string
        Arguments.of("", " is not a valid syslog facility string"), // null input – the string literal "null" appears in the message
        Arguments.of(null, "null"), // whitespace variations
        Arguments.of(" KERN", " KERN"), Arguments.of("KERN ", "KERN "), // extra characters after a valid token
        Arguments.of("LOCAL0extra", "LOCAL0extra"), Arguments.of("LOCAL1A", "LOCAL1A"), // out‑of‑range LOCAL facility
        Arguments.of("LOCAL9", "LOCAL9"), // non‑ASCII characters
        Arguments.of("KĖRN", "KĖRN"), // control characters (newline)
        Arguments.of("KERN\n", "KERN\n"));
    }

    @Test
    void testValidFacilityStrings() {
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
    void testFacilityStringCaseInsensitive() {
        assertEquals(SyslogConstants.LOG_DAEMON, SyslogAppenderBase.facilityStringToint("daemon"));
        assertEquals(SyslogConstants.LOG_LOCAL0, SyslogAppenderBase.facilityStringToint("LoCaL0"));
        assertEquals(SyslogConstants.LOG_USER, SyslogAppenderBase.facilityStringToint("uSeR"));
    }

    @Test
    void testInvalidFacilityStringThrows() {
        IllegalArgumentException thrown = assertThrows(IllegalArgumentException.class, () -> SyslogAppenderBase.facilityStringToint("INVALID_FACILITY"));
        assertTrue(thrown.getMessage().contains("INVALID_FACILITY"));
    }

    /* --------------------------------------------------------------
     *  Valid facility strings – exact upper‑case representation
     * -------------------------------------------------------------- */
    @ParameterizedTest(name = "[{index}] \"{0}\" → {1}")
    @MethodSource("validExactProvider")
    void testValidFacilityStringsExactCase(String facilityStr, int expectedConstant) {
        assertEquals(expectedConstant, SyslogAppenderBase.facilityStringToint(facilityStr), () -> "Facility \"" + facilityStr + "\" should map to constant " + expectedConstant);
    }

    /* --------------------------------------------------------------
     *  Valid facility strings – mixed / lower case (case‑insensitivity)
     * -------------------------------------------------------------- */
    @ParameterizedTest(name = "[{index}] \"{0}\" (mixed case) → {1}")
    @MethodSource("validMixedProvider")
    void testValidFacilityStringsMixedCase(String facilityStr, int expectedConstant) {
        assertEquals(expectedConstant, SyslogAppenderBase.facilityStringToint(facilityStr), () -> "Mixed‑case facility \"" + facilityStr + "\" should map to constant " + expectedConstant);
    }

    /* --------------------------------------------------------------
     *  Invalid facility strings – should throw IllegalArgumentException
     * -------------------------------------------------------------- */
    @ParameterizedTest(name = "[{index}] Invalid \"{0}\"")
    @MethodSource("invalidProvider")
    void testInvalidFacilityStrings(String facilityStr, String expectedMessageFragment) {
        IllegalArgumentException thrown = assertThrows(IllegalArgumentException.class, () -> SyslogAppenderBase.facilityStringToint(facilityStr), () -> "Calling with \"" + facilityStr + "\" should throw IllegalArgumentException");
        // The method concatenates the raw argument (including null) into the message.
        assertTrue(thrown.getMessage().contains(expectedMessageFragment), () -> "Exception message [" + thrown.getMessage() + "] should contain [" + expectedMessageFragment + "]");
    }
}