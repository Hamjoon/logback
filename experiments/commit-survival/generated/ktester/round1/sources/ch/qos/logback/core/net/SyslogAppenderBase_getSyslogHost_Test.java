package ch.qos.logback.core.net;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.stream.Stream;
import ch.qos.logback.core.Layout;
import org.junit.jupiter.api.extension.ExtendWith;

@ExtendWith(MockitoExtension.class)
class SyslogAppenderBase_getSyslogHost_Test {

    private TestSyslogAppender appender;

    /**
     * Concrete test implementation of the abstract {@code SyslogAppenderBase}.
     */
    private static class TestSyslogAppender extends SyslogAppenderBase<Object> {

        @Override
        public Layout<Object> buildLayout() {
            // Not needed for the getSyslogHost tests.
            return null;
        }

        @Override
        public SyslogOutputStream createOutputStream() {
            // Not needed for the getSyslogHost tests.
            return null;
        }

        @Override
        public int getSeverityForEvent(Object eventObject) {
            // Not needed for the getSyslogHost tests.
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
        // Explicitly release the reference; helps the GC in longer test suites.
        appender = null;
    }

    private static Stream<org.junit.jupiter.params.provider.Arguments> multipleSetCallsProvider() {
        return Stream.of(// set to "example.com", then to "example.org" → expect "example.org"
        org.junit.jupiter.params.provider.Arguments.of("example.com", "example.org", "example.org"), // set to "example.com", then to null → expect null
        org.junit.jupiter.params.provider.Arguments.of("example.com", null, null), // set to null, then to "final-host" → expect "final-host"
        org.junit.jupiter.params.provider.Arguments.of(null, "final-host", "final-host"));
    }

    private static Stream<org.junit.jupiter.params.provider.Arguments> whitespaceProvider() {
        return Stream.of(org.junit.jupiter.params.provider.Arguments.of("   leading", "   leading"), org.junit.jupiter.params.provider.Arguments.of("trailing   ", "trailing   "), org.junit.jupiter.params.provider.Arguments.of("  both  ", "  both  "));
    }

    @Test
    @DisplayName("Default syslog host is null")
    void defaultSyslogHostIsNull() {
        // GIVEN: a newly created appender (setUp already performed)
        // WHEN: we retrieve the syslog host without having set it
        String host = appender.getSyslogHost();
        // THEN: the result should be null
        assertNull(host, "Expected syslogHost to be null before it is set");
    }

    @Test
    @DisplayName("Setter and getter for syslog host work correctly")
    void setAndGetSyslogHost() {
        // GIVEN: a specific host name
        String expectedHost = "my.syslog.server";
        // WHEN: we set the host and then retrieve it
        appender.setSyslogHost(expectedHost);
        String actualHost = appender.getSyslogHost();
        // THEN: the retrieved value matches the one we set
        assertEquals(expectedHost, actualHost, "The syslogHost returned by getSyslogHost() should match the value set via setSyslogHost()");
    }

    @ParameterizedTest(name = "setSyslogHost({0}) then setSyslogHost({1}) → expected {2}")
    @MethodSource("multipleSetCallsProvider")
    void multipleSetCalls(String first, String second, String expected) {
        // Apply the first set call (may be null)
        appender.setSyslogHost(first);
        // Apply the second set call (may be null)
        appender.setSyslogHost(second);
        // Verify that the getter reflects the last assignment
        assertEquals(expected, appender.getSyslogHost(), () -> String.format("After setting \"%s\" then \"%s\", expected host \"%s\"", first, second, expected));
    }

    @ParameterizedTest(name = "Whitespace preservation for \"{0}\"")
    @MethodSource("whitespaceProvider")
    void whitespacePreservation(String input, String expected) {
        appender.setSyslogHost(input);
        assertEquals(expected, appender.getSyslogHost(), () -> "Getter should return the exact string with whitespace preserved");
    }

    @Test
    @DisplayName("Long hostname is returned unchanged")
    void longHostnameIsReturnedUnchanged() {
        // Build a very long hostname (e.g., 2000 'a' characters)
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < 2000; i++) {
            sb.append('a');
        }
        String longHost = sb.toString();
        appender.setSyslogHost(longHost);
        String retrieved = appender.getSyslogHost();
        assertEquals(longHost, retrieved, "Getter should return the full long hostname without truncation");
    }
}