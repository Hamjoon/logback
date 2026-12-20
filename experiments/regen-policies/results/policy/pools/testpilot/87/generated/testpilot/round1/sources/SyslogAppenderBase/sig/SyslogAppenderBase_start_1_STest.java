package ch.qos.logback.core.net;

import ch.qos.logback.core.Layout;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

import java.net.Socket;

/**
 * Tests for {@link SyslogAppenderBase#start()}.
 */
public class SyslogAppenderBase_start_1_STest {

    /**
     * Verifies that {@code start()} successfully initializes the appender when all required
     * properties are supplied. The test uses a concrete subclass that overrides the socket
     * creation to avoid real network activity.
     */
    @Test
    public void testStart() throws Exception {
        // Arrange – create a test appender with the minimal required configuration.
        TestSyslogAppender appender = new TestSyslogAppender();
        appender.setSyslogHost("localhost");
        appender.setPort(514);
        @SuppressWarnings("unchecked")
        Layout<Object> layout = Mockito.mock(Layout.class);
        appender.setLayout(layout);

        // Act – start the appender.
        appender.start();

        // Assert – the appender should be started and a (mock) socket should have been created.
        assertTrue("Appender should be started", appender.isStarted());
        assertNotNull("Socket should have been created", appender.getSocket());
    }

    /**
     * Minimal concrete implementation of {@link SyslogAppenderBase} that exposes the
     * protected {@code socket} field via a getter and overrides {@code createSocket}
     * to return a Mockito mock, preventing real network connections during the test.
     */
    private static class TestSyslogAppender extends SyslogAppenderBase<Object> {

        private final Socket mockSocket = Mockito.mock(Socket.class);

        @Override
        protected Socket createSocket(String host, int port) {
            // Return a mock socket regardless of the arguments.
            return mockSocket;
        }

        /**
         * Exposes the protected {@code socket} field for verification in tests.
         */
        Socket getSocket() {
            return this.socket;
        }
    }
}
