package ch.qos.logback.core.net;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import java.nio.charset.Charset;
import static org.junit.jupiter.api.Assertions.*;
import ch.qos.logback.core.Layout;

@ExtendWith(MockitoExtension.class)
class SyslogAppenderBase_getSyslogHost_Test {

    private TestSyslogAppender appender;

    /**
     * Minimal concrete implementation of the abstract SyslogAppenderBase.
     */
    private static class TestSyslogAppender extends SyslogAppenderBase<Object> {

        @Override
        public Layout<Object> buildLayout() {
            // not needed for these tests
            return null;
        }

        @Override
        public SyslogOutputStream createOutputStream() {
            // not needed for these tests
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
        // Create a fresh instance before each test.
        appender = new TestSyslogAppender();
    }

    @AfterEach
    void teardownAfterEach() {
        // Ensure the appender is stopped after each test to avoid side‑effects.
        if (appender != null) {
            appender.stop();
        }
    }

    @Test
    void getSyslogHost_returnsNullWhenNotSet() {
        // Given: a newly created appender (no syslog host configured)
        // When:
        String host = appender.getSyslogHost();
        // Then:
        assertNull(host, "Expected syslogHost to be null when not configured");
    }

    @Test
    void getSyslogHost_returnsValueAfterSet() {
        // Given:
        String expectedHost = "logback.example.org";
        appender.setSyslogHost(expectedHost);
        // When:
        String actualHost = appender.getSyslogHost();
        // Then:
        assertEquals(expectedHost, actualHost, "getSyslogHost should return the value previously set via setSyslogHost");
    }

    @Test
    void getSyslogHost_allowsChangingValue() {
        // Given an initial host
        String firstHost = "first.example.com";
        appender.setSyslogHost(firstHost);
        assertEquals(firstHost, appender.getSyslogHost(), "Initial host should be returned correctly");
        // When the host is changed
        String secondHost = "second.example.com";
        appender.setSyslogHost(secondHost);
        // Then the getter reflects the new value
        assertEquals(secondHost, appender.getSyslogHost(), "getSyslogHost should reflect the most recent value set");
    }

    @Test
    void getSyslogHost_handlesEmptyString() {
        // Given an empty string as host
        appender.setSyslogHost("");
        // When:
        String host = appender.getSyslogHost();
        // Then:
        assertEquals("", host, "Empty string should be returned unchanged");
    }

    @Test
    void getSyslogHost_allowsNullAssignment() {
        // Given a non‑null host first
        appender.setSyslogHost("some.host");
        assertNotNull(appender.getSyslogHost(), "Host should be non‑null after first assignment");
        // When a null value is set
        appender.setSyslogHost(null);
        // Then the getter returns null
        assertNull(appender.getSyslogHost(), "Setting syslogHost to null should make getSyslogHost return null");
    }

    @Test
    void getSyslogHost_handlesWhitespaceOnlyString() {
        // Given a whitespace‑only string as host
        String whitespace = "   ";
        appender.setSyslogHost(whitespace);
        // When:
        String host = appender.getSyslogHost();
        // Then:
        assertEquals(whitespace, host, "Whitespace‑only string should be returned unchanged");
    }
}