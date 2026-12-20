package ch.qos.logback.core.net;

import ch.qos.logback.core.AppenderBase;
import ch.qos.logback.core.net.SocketAppender;
import org.junit.Test;
import org.mockito.Mockito;

import java.net.InetAddress;

import static org.junit.Assert.*;

public class AbstractSocketAppender_connectionFailed_4_STest {

    /**
     * Concrete subclass of {@link SocketAppender} that captures the arguments
     * passed to {@link #addError(String, Throwable)} so that they can be asserted
     * in the test.
     */
    private static class TestAppender extends SocketAppender<Object> {

        String capturedMessage;
        Throwable capturedThrowable;

        @Override
        public void addError(String msg, Throwable ex) {
            // capture instead of delegating to the real implementation
            this.capturedMessage = msg;
            this.capturedThrowable = ex;
        }

        // The following overrides are only needed to satisfy the compiler
        // because {@link SocketAppender} is generic. They are not used in this test.
        @Override
        protected String getRemoteHost() {
            return "unused-host";
        }

        @Override
        protected int getPort() {
            return 0;
        }

        @Override
        protected InetAddress getRemoteAddress() {
            return null;
        }

        @Override
        protected void append(Object eventObject) {
            // no‑op – not needed for this test
        }
    }

    @Test
    public void testConnectionFailed() {
        // Arrange – create a concrete appender and a mocked SocketConnector
        TestAppender appender = new TestAppender();

        AbstractSocketAppender.SocketConnector mockConnector =
                Mockito.mock(AbstractSocketAppender.SocketConnector.class);
        Mockito.when(mockConnector.getRemoteHost()).thenReturn("myhost.example.com");
        Mockito.when(mockConnector.getPort()).thenReturn(9999);

        RuntimeException cause = new RuntimeException("simulated failure");

        // Act – invoke the method under test
        appender.connectionFailed(mockConnector, cause);

        // Assert – the appender should have recorded an error containing host/port
        assertNotNull("addError should have been called", appender.capturedMessage);
        assertNotNull("addError should have been called with a throwable", appender.capturedThrowable);
        assertSame("The throwable passed to addError must be the original exception",
                cause, appender.capturedThrowable);
        assertTrue("Error message must contain the remote host",
                appender.capturedMessage.contains("myhost.example.com"));
        assertTrue("Error message must contain the remote port",
                appender.capturedMessage.contains("9999"));
    }
}
