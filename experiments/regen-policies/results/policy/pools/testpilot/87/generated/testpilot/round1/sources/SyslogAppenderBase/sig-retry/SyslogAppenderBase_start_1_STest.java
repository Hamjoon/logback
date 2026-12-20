package ch.qos.logback.core.net;

import ch.qos.logback.core.Layout;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

import java.lang.reflect.Field;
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
     * Minimal concrete implementation of {@link SyslogAppenderBase} that
     *  – provides a mock {@link Socket},
     *  – implements the required {@code getSeverityForEvent} method,
     *  – and exposes the internal {@code socket} field via reflection for verification.
     */
    private static class TestSyslogAppender extends SyslogAppenderBase<Object> {

        private final Socket mockSocket = Mockito.mock(Socket.class);

        @Override
        protected Socket createSocket(String host, int port) {
            // Return a mock socket regardless of the arguments.
            return mockSocket;
        }

        @Override
        protected int getSeverityForEvent(Object eventObject) {
            // For testing we can return any valid severity; INFO (6) is a sensible default.
            return 6;
        }

        /**
         * Retrieves the internal {@code socket} field (which may be private) using reflection.
         *
         * @return the socket instance used by the appender, or {@code null} if it cannot be accessed.
         */
        Socket getSocket() throws Exception {
            try {
                Field socketField = SyslogAppenderBase.class.getDeclaredField("socket");
                socketField.setAccessible(true);
                return (Socket) socketField.get(this);
            } catch (NoSuchFieldException e) {
                // If the implementation changes and the field no longer exists, return null.
                return null;
            }
        }
    }
}
