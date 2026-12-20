package ch.qos.logback.core.net;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import java.net.SocketException;
import java.net.UnknownHostException;
import static org.mockito.Mockito.mock;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.NullAndEmptySource;
import org.junit.jupiter.params.provider.ValueSource;
import static org.junit.jupiter.api.Assertions.*;
import ch.qos.logback.core.Layout;

@ExtendWith(MockitoExtension.class)
class SyslogAppenderBase_setSyslogHost_Test {

    /**
     * Concrete instance of the abstract {@link SyslogAppenderBase}.
     */
    private SyslogAppenderBase<String> appender;

    @BeforeEach
    void setupBeforeEach() {
        // Create a minimal concrete implementation of the abstract class.
        appender = new SyslogAppenderBase<String>() {

            @Override
            public Layout<String> buildLayout() {
                // Layout is not used in this test; a mock is sufficient.
                return mock(Layout.class);
            }

            @Override
            public SyslogOutputStream createOutputStream() throws UnknownHostException, SocketException {
                // SyslogOutputStream is not exercised here; a mock suffices.
                return mock(SyslogOutputStream.class);
            }

            @Override
            public int getSeverityForEvent(Object eventObject) {
                // Severity mapping is irrelevant for this test.
                return 0;
            }
        };
    }

    @AfterEach
    void teardownAfterEach() {
        // Clear the reference to help GC and avoid side‑effects between tests.
        appender = null;
    }

    @Test
    @DisplayName("setSyslogHost should store the supplied host and be retrievable via getSyslogHost")
    void testSetSyslogHost() {
        // GIVEN
        String expectedHost = "syslog.example.com";
        // WHEN
        appender.setSyslogHost(expectedHost);
        // THEN
        assertEquals(expectedHost, appender.getSyslogHost(), "The syslogHost field should return the value set via setSyslogHost");
    }

    /**
     * Verify that a typical host name is stored and can be retrieved via
     * {@link SyslogAppenderBase#getSyslogHost()}.
     */
    @Test
    @DisplayName("setSyslogHost should store the supplied host and be retrievable via getSyslogHost")
    void testSetSyslogHostTypical() {
        // GIVEN
        String expectedHost = "syslog.example.com";
        // WHEN
        appender.setSyslogHost(expectedHost);
        // THEN
        assertEquals(expectedHost, appender.getSyslogHost(), "The syslogHost field should return the value set via setSyslogHost");
    }

    /**
     * Parameterized test covering normal, empty and null host values.
     *
     * <p>Even though a {@code null} or empty host is not a useful configuration,
     * the setter does not perform validation, so the getter must return exactly
     * what was supplied.
     */
    @ParameterizedTest(name = "setSyslogHost should accept \"{0}\"")
    @ValueSource(strings = { "localhost", "192.168.0.1", "my-syslog-server.company.org" })
    @NullAndEmptySource
    @DisplayName("setSyslogHost accepts various valid and edge‑case strings")
    void testSetSyslogHostVariousValues(String host) {
        // WHEN
        appender.setSyslogHost(host);
        // THEN
        assertEquals(host, appender.getSyslogHost(), () -> "Expected getSyslogHost() to return the same value that was set (was: " + host + ")");
    }

    /**
     * Ensure that a second call overwrites the previously stored host.
     */
    @Test
    @DisplayName("subsequent setSyslogHost calls overwrite previous value")
    void testSetSyslogHostOverwrite() {
        // GIVEN
        String firstHost = "first.example.com";
        String secondHost = "second.example.com";
        // WHEN
        appender.setSyslogHost(firstHost);
        appender.setSyslogHost(secondHost);
        // THEN
        assertEquals(secondHost, appender.getSyslogHost(), "The most recent call to setSyslogHost should overwrite the earlier value");
    }
}