package ch.qos.logback.core.net;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import java.net.SocketException;
import java.net.UnknownHostException;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import ch.qos.logback.core.Layout;
import java.io.IOException;

@ExtendWith(MockitoExtension.class)
class SyslogAppenderBase_getPort_Test {

    private TestSyslogAppender appender;

    /**
     * Minimal concrete implementation of the abstract {@link SyslogAppenderBase}.
     * It supplies a dummy {@link SyslogOutputStream} so that {@code start()} can
     * complete without throwing NPE.
     */
    private static class TestSyslogAppender extends SyslogAppenderBase<Object> {

        @Override
        public Layout<Object> buildLayout() {
            // Layout is not needed for these tests.
            return null;
        }

        @Override
        public SyslogOutputStream createOutputStream() throws UnknownHostException, SocketException {
            // Return a very small stub that satisfies the abstract contract.
            return new SyslogOutputStream("localhost", 0) {

                @Override
                public void write(int b) throws IOException {
                    // No‑op: we never actually write anything in these tests.
                }

                @Override
                public void close() {
                    // No‑op.
                }
            };
        }

        @Override
        public int getSeverityForEvent(Object eventObject) {
            // Not relevant for the current tests.
            return 0;
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        appender = new TestSyslogAppender();
        // Starting the appender now works because createOutputStream() returns a non‑null stub.
        appender.start();
    }

    @AfterEach
    void teardownAfterEach() {
        if (appender != null) {
            appender.stop();
        }
    }

    @Test
    void defaultPortShouldBeSyslogConstantsPort() {
        // When: we query the port without any prior configuration
        int actualPort = appender.getPort();
        // Then: it should equal the default defined in SyslogConstants
        assertEquals(SyslogConstants.SYSLOG_PORT, actualPort, "Default port should match SyslogConstants.SYSLOG_PORT");
    }

    @Test
    void setPortShouldChangeReturnedPort() {
        // Given: a custom port value
        int customPort = 5140;
        // When: we set the port on the appender
        appender.setPort(customPort);
        // Then: getPort should return the newly set value
        assertEquals(customPort, appender.getPort(), "Port after setPort should be the value that was set");
    }
}
