package ch.qos.logback.core.net;

import ch.qos.logback.core.AppenderBase;
import ch.qos.logback.core.util.CloseUtil;
import org.junit.Test;
import java.net.Socket;
import java.util.concurrent.Future;
import static org.junit.Assert.*;
import static org.mockito.Mockito.*;

public class AbstractSocketAppender_stop_2_SBDTest {

    /**
     * Concrete subclass of {@link AbstractSocketAppender} that disables the
     * networking logic in {@code startInternal()} so that we can control the
     * {@code started} flag without opening a real socket.
     */
    private static class TestAppender extends AbstractSocketAppender<Object> {

        @Override
        protected void append(Object eventObject) {
            // no‑op
        }

        @Override
        public String getRemoteHost() {
            return "localhost";
        }

        @Override
        public int getPort() {
            return 0;
        }

        @Override
        protected void startInternal() throws Exception {
            // Override to avoid real socket creation.
        }
    }

    @Test
    public void testStop() throws Exception {
        // Arrange: create mocks for the resources that stop() should clean up.
        Socket mockSocket = mock(Socket.class);
        @SuppressWarnings("unchecked")
        Future<Object> mockTask = (Future<Object>) mock(Future.class);

        // Create the appender and inject the mocks.
        TestAppender appender = new TestAppender();
        appender.socket = mockSocket;   // protected field, accessible from subclass
        appender.task = mockTask;       // protected field, accessible from subclass

        // Start the appender so that isStarted() returns true.
        appender.start();
        assertTrue("Appender should be started before stop()", appender.isStarted());

        // Act: invoke the method under test.
        appender.stop();

        // Assert: resources are released and the appender is no longer started.
        verify(mockSocket, times(1)).close();
        verify(mockTask, times(1)).cancel(true);
        assertFalse("Appender should be stopped after stop()", appender.isStarted());
    }
}
