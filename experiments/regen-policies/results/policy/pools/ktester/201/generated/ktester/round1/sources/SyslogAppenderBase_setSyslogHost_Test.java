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
class SyslogAppenderBase_setSyslogHost_Test {

    private TestSyslogAppender appender;

    /**
     * Minimal concrete implementation used only for testing the setter/getter.
     */
    private static class TestSyslogAppender extends SyslogAppenderBase<Object> {

        @Override
        public Layout<Object> buildLayout() {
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
            // dummy value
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
        // Explicitly release the reference; helps the GC in long test suites.
        appender = null;
    }

    /**
     * Supplies all test inputs and expected outputs.
     *
     * The cases correspond to:
     * 1. Typical IPv4 address
     * 2. Fully‑qualified domain name
     * 3. Empty string
     * 4. Null value
     * 5. String with leading/trailing whitespace
     * 6. IPv6 literal
     * 7. Hostname with explicit port
     * 8. String containing a newline character
     * 9. Hostname with special characters
     * 10. Very long string (stress test)
     */
    private static Stream<Arguments> provideSyslogHostValues() {
        // a very long string (2 000 'a' characters) to test handling of large inputs
        StringBuilder longStringBuilder = new StringBuilder(2000);
        for (int i = 0; i < 2000; i++) {
            longStringBuilder.append('a');
        }
        String veryLongString = longStringBuilder.toString();
        return Stream.of(Arguments.of("192.168.1.100", "192.168.1.100"), Arguments.of("logs.example.com", "logs.example.com"), Arguments.of("", ""), Arguments.of(null, null), Arguments.of("   localhost   ", "   localhost   "), Arguments.of("[2001:db8::1]", "[2001:db8::1]"), Arguments.of("localhost:514", "localhost:514"), Arguments.of("host\nname", "host\nname"), Arguments.of("host_!@#$.com", "host_!@#$.com"), Arguments.of(veryLongString, veryLongString));
    }

    @Test
    void testSetSyslogHost_assignsValue() {
        // GIVEN
        String expectedHost = "192.168.1.100";
        // WHEN
        appender.setSyslogHost(expectedHost);
        // THEN
        assertEquals(expectedHost, appender.getSyslogHost(), "The syslogHost field should return the value set via setSyslogHost()");
    }

    @Test
    void testSetSyslogHost_allowsNull() {
        // GIVEN
        String expectedHost = null;
        // WHEN
        appender.setSyslogHost(expectedHost);
        // THEN
        assertNull(appender.getSyslogHost(), "Setting syslogHost to null should be reflected by getSyslogHost()");
    }

    @Test
    void testSetSyslogHost_allowsEmptyString() {
        // GIVEN
        String expectedHost = "";
        // WHEN
        appender.setSyslogHost(expectedHost);
        // THEN
        assertEquals(expectedHost, appender.getSyslogHost(), "The syslogHost field should accept an empty string");
    }

    /**
     * Parameterized test that iterates over all the scenarios described in the
     * JSON test case list.  Each argument consists of the value passed to
     * {@code setSyslogHost} and the expected result from {@code getSyslogHost}.
     *
     * The test verifies that the setter stores the exact value without any
     * transformation (no trimming, validation, etc.).
     */
    @ParameterizedTest(name = "[{index}] setSyslogHost(''{0}'') → expected ''{1}''")
    @MethodSource("provideSyslogHostValues")
    void testSetSyslogHost(String input, String expected) {
        // WHEN: set the syslog host
        appender.setSyslogHost(input);
        // THEN: the getter should return exactly what was set (including null)
        assertEquals(expected, appender.getSyslogHost(), () -> "Expected getSyslogHost() to return " + (expected == null ? "null" : "'" + expected + "'"));
    }
}