package ch.qos.logback.core.net;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import static org.junit.jupiter.api.Assertions.*;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import ch.qos.logback.core.Layout;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.*;
import java.util.stream.Stream;

@ExtendWith(MockitoExtension.class)
class SyslogAppenderBase_setSyslogHost_Test {

    private TestSyslogAppender appender;

    /**
     * Minimal concrete implementation of the abstract SyslogAppenderBase.
     */
    private static class TestSyslogAppender extends SyslogAppenderBase<String> {

        @Override
        public Layout<String> buildLayout() {
            // Not needed for this test
            return null;
        }

        @Override
        public SyslogOutputStream createOutputStream() {
            // Not needed for this test
            return null;
        }

        @Override
        public int getSeverityForEvent(Object eventObject) {
            // Not needed for this test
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
        // Explicitly stop the appender if it was started (not the case here)
        // and release references for GC.
        if (appender != null) {
            appender.stop();
        }
        appender = null;
    }

    private static Stream<Arguments> basicAssignmentsProvider() {
        return Stream.of(// typical hostname
        Arguments.of("log.example.com", "log.example.com"), // empty string
        Arguments.of("", ""), // null value
        Arguments.of(null, null));
    }

    private static Stream<Arguments> whitespaceProvider() {
        return Stream.of(// three spaces only
        Arguments.of("   ", "   "), // leading and trailing spaces
        Arguments.of("  example.com  ", "  example.com  "));
    }

    private static Stream<Arguments> unusualCharsProvider() {
        return Stream.of(Arguments.of("host_!@#$.example", "host_!@#$.example"), // string containing a newline character
        Arguments.of("host\nname", "host\nname"));
    }

    private static Stream<Arguments> numericIpProvider() {
        return Stream.of(Arguments.of("12345", "12345"), Arguments.of("192.168.1.1", "192.168.1.1"), Arguments.of("[2001:db8::1]", "[2001:db8::1]"));
    }

    @Test
    void testSetSyslogHostStoresValue() {
        // GIVEN
        String expectedHost = "syslog.example.com";
        // WHEN
        appender.setSyslogHost(expectedHost);
        // THEN
        assertEquals(expectedHost, appender.getSyslogHost(), "The syslogHost field should be set to the value passed to setSyslogHost()");
    }

    @Test
    void testSetSyslogHostAcceptsNull() {
        // GIVEN
        String expectedHost = null;
        // WHEN
        appender.setSyslogHost(expectedHost);
        // THEN
        assertNull(appender.getSyslogHost(), "setSyslogHost should allow null values and getSyslogHost should return null");
    }

    @ParameterizedTest(name = "[{index}] host=''{0}'' → expected=''{1}''")
    @MethodSource("basicAssignmentsProvider")
    @DisplayName("setSyslogHost - basic assignments")
    void testBasicAssignments(String inputHost, String expectedHost) {
        // WHEN
        appender.setSyslogHost(inputHost);
        // THEN
        assertEquals(expectedHost, appender.getSyslogHost(), "The getter should return exactly the value passed to setSyslogHost()");
    }

    @ParameterizedTest(name = "[{index}] host=''{0}'' (whitespace)")
    @MethodSource("whitespaceProvider")
    @DisplayName("setSyslogHost - whitespace and trimming")
    void testWhitespaceHandling(String inputHost, String expectedHost) {
        appender.setSyslogHost(inputHost);
        assertEquals(expectedHost, appender.getSyslogHost(), "Whitespace should be preserved exactly as supplied");
    }

    @ParameterizedTest(name = "[{index}] host=''{0}'' (special chars)")
    @MethodSource("unusualCharsProvider")
    @DisplayName("setSyslogHost - unusual but legal characters")
    void testUnusualCharacters(String inputHost, String expectedHost) {
        appender.setSyslogHost(inputHost);
        assertEquals(expectedHost, appender.getSyslogHost(), "The setter should accept any character sequence without validation");
    }

    @ParameterizedTest(name = "[{index}] host=''{0}'' (numeric/IP)")
    @MethodSource("numericIpProvider")
    @DisplayName("setSyslogHost - numeric and IP formats")
    void testNumericAndIpFormats(String inputHost, String expectedHost) {
        appender.setSyslogHost(inputHost);
        assertEquals(expectedHost, appender.getSyslogHost(), "Numeric strings and IP representations should be stored unchanged");
    }

    @Test
    @DisplayName("setSyslogHost - extreme length (65535 characters)")
    void testExtremeLength() {
        // Build a 65 535‑character string consisting of 'a'
        StringBuilder sb = new StringBuilder(65535);
        for (int i = 0; i < 65535; i++) {
            sb.append('a');
        }
        String longHost = sb.toString();
        // WHEN
        appender.setSyslogHost(longHost);
        // THEN
        assertEquals(65535, appender.getSyslogHost().length(), "The stored string should have exactly 65 535 characters");
        assertEquals(longHost, appender.getSyslogHost(), "The getter must return the exact same long string");
    }

    @Test
    @DisplayName("setSyslogHost - repeated assignments")
    void testRepeatedAssignments() {
        // First assignment
        appender.setSyslogHost("first.example.com");
        // Second assignment overwrites the first
        appender.setSyslogHost("second.example.org");
        assertEquals("second.example.org", appender.getSyslogHost(), "The second call to setSyslogHost should overwrite the previous value");
    }
}
