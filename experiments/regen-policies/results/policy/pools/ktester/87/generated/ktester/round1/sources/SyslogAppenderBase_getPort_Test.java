package ch.qos.logback.core.net;

import ch.qos.logback.core.Layout;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import java.net.SocketException;
import java.net.UnknownHostException;
import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(MockitoExtension.class)
class SyslogAppenderBase_getPort_Test {

    // -------------------------------------------------------------------------
    @Mock
    Layout<String> mockLayout;

    @Mock
    SyslogOutputStream mockSyslogOutputStream;

    // -------------------------------------------------------------------------
    private SyslogAppenderBase<String> appender;

    @BeforeEach
    void setupBeforeEach() throws UnknownHostException, SocketException {
        // Create a minimal concrete subclass of the abstract SyslogAppenderBase.
        appender = new SyslogAppenderBase<String>() {

            @Override
            public Layout<String> buildLayout() {
                // Use the mocked layout – the concrete implementation is irrelevant
                // for the getPort() tests.
                return mockLayout;
            }

            @Override
            public SyslogOutputStream createOutputStream() throws UnknownHostException, SocketException {
                // Return the mocked output stream – we never actually write.
                return mockSyslogOutputStream;
            }

            @Override
            public int getSeverityForEvent(Object eventObject) {
                // Severity is not part of the getPort() contract; return a dummy value.
                return 0;
            }
        };
    }

    @AfterEach
    void teardownAfterEach() {
        // Reset the reference to help the garbage collector; no other cleanup needed.
        appender = null;
    }

    @Test
    void defaultPortShouldBeSyslogConstant() {
        // Given – the appender has just been instantiated (no explicit setPort call)
        // When
        int actualPort = appender.getPort();
        // Then
        assertEquals(SyslogConstants.SYSLOG_PORT, actualPort, "The default port must match SyslogConstants.SYSLOG_PORT");
    }

    @Test
    void setPortShouldChangeReturnedPort() {
        // Given
        int newPort = 12345;
        appender.setPort(newPort);
        // When
        int actualPort = appender.getPort();
        // Then
        assertEquals(newPort, actualPort, "After calling setPort, getPort should return the newly set value");
    }

    /**
     * Even if an out‑of‑range value such as {@code -1} is supplied to {@code setPort(-1)},
     * {@code getPort()} should return the exact value that was set because the method does
     * not perform validation.
     */
    @Test
    void setPortWithNegativeValueShouldBeReturnedUnchanged() {
        // Given
        int illegalPort = -1;
        appender.setPort(illegalPort);
        // When
        int actualPort = appender.getPort();
        // Then
        assertEquals(illegalPort, actualPort, "getPort should return the exact value set, even if it is out of the valid range");
    }
}
