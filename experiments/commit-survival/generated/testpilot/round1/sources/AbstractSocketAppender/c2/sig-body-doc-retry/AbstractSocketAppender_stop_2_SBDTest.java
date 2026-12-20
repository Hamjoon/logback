package ch.qos.logback.core.net;

import ch.qos.logback.core.AppenderBase;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Field;
import java.net.Socket;
import java.util.concurrent.Future;

import static org.junit.Assert.*;

public class AbstractSocketAppender_stop_2_SBDTest {

    /**
     * Minimal concrete implementation of {@link AbstractSocketAppender} so that we can
     * instantiate it and exercise the {@code stop()} method.
     */
    private static class TestSocketAppender extends AbstractSocketAppender<Object> {

        @Override
        public String getRemoteHost() {
            return "localhost";
        }

        @Override
        public int getPort() {
            return 0;
        }

        @Override
        public java.net.InetAddress getRemoteAddress() {
            return null;
        }

        @Override
        public int getRemotePort() {
            return 0;
        }

        // AbstractSocketAppender defines this abstract method; for the purpose of the test
        // we can simply return {@code null}.
        @Override
        public ProtocolSocketTransport getPST() {
            return null;
        }

        // Override start() to avoid any real socket creation – we only need the
        // AppenderBase start logic (which sets the started flag).
        @Override
        public void start() {
            super.start(); // simply marks the appender as started
        }
    }

    @Test
    public void testStop() throws Exception {
        // --------------------------------------------------------------------
        // Arrange – create appender and inject mocked collaborators
        // --------------------------------------------------------------------
        TestSocketAppender appender = new TestSocketAppender();

        Socket mockSocket = Mockito.mock(Socket.class);
        @SuppressWarnings("unchecked")
        Future<Object> mockFuture = (Future<Object>) Mockito.mock(Future.class);

        // The fields in AbstractSocketAppender are protected, but we use reflection
        // to be safe in case the implementation changes visibility.
        Field socketField = AbstractSocketAppender.class.getDeclaredField("socket");
        socketField.setAccessible(true);
        socketField.set(appender, mockSocket);

        Field taskField = AbstractSocketAppender.class.getDeclaredField("task");
        taskField.setAccessible(true);
        taskField.set(appender, mockFuture);

        // --------------------------------------------------------------------
        // Act & Assert – stop() when the appender has NOT been started
        // --------------------------------------------------------------------
        assertFalse("Appender should initially be stopped", appender.isStarted());

        appender.stop(); // should be a no‑op

        // No interaction with the mocked socket or future should have occurred.
        Mockito.verifyNoInteractions(mockSocket, mockFuture);
        assertFalse("Appender must remain stopped after stop() when not started", appender.isStarted());

        // --------------------------------------------------------------------
        // Act – start the appender, then stop it
        // --------------------------------------------------------------------
        appender.start();
        assertTrue("Appender should be started after start()", appender.isStarted());

        appender.stop();

        // --------------------------------------------------------------------
        // Assert – verify that stop() performed the expected clean‑up
        // --------------------------------------------------------------------
        // CloseUtil.closeQuietly should have invoked Socket.close()
        Mockito.verify(mockSocket, Mockito.times(1)).close();

        // The scheduled task must be cancelled with interrupt = true
        Mockito.verify(mockFuture, Mockito.times(1)).cancel(true);

        // After stop() the appender must be marked as not started
        assertFalse("Appender must be stopped after stop()", appender.isStarted());
    }
}
