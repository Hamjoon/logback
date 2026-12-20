package ch.qos.logback.core.net;

import ch.qos.logback.core.AppenderBase;
import ch.qos.logback.core.spi.PreSerializationTransformer;
import org.junit.Test;
import org.mockito.Mockito;

import java.io.IOException;
import java.net.Socket;
import java.util.concurrent.Future;

import static org.junit.Assert.*;
import static org.mockito.Mockito.*;

public class AbstractSocketAppender_stop_2_SBTest {

    // Minimal concrete implementation of AbstractSocketAppender for testing
    private static class TestAppender extends AbstractSocketAppender<Object> {

        @Override
        protected String getRemoteHost() {
            return "localhost";
        }

        @Override
        protected int getPort() {
            return 0;
        }

        @Override
        protected Object getPostProcess() {
            return null;
        }

        @Override
        protected PreSerializationTransformer<Object> getPreSerializationTransformer() {
            return null;
        }

        // Prevent the real startInternal logic (which would try to open a socket)
        @Override
        protected void startInternal() {
            // no‑op
        }
    }

    @Test
    public void testStop() throws IOException {
        // Arrange
        TestAppender appender = new TestAppender();

        // Mock the socket and the task that AbstractSocketAppender uses
        Socket mockSocket = mock(Socket.class);
        @SuppressWarnings("unchecked")
        Future<Object> mockTask = (Future<Object>) mock(Future.class);

        // Inject mocks into the appender (fields are protected, so accessible here)
        appender.socket = mockSocket;
        appender.task = mockTask;

        // Start the appender so that isStarted() returns true
        appender.start();
        assertTrue("Appender should be started before stop()", appender.isStarted());

        // Act
        appender.stop();

        // Assert
        // Verify that the socket was closed quietly
        verify(mockSocket, times(1)).close();

        // Verify that the task was cancelled with interrupt = true
        verify(mockTask, times(1)).cancel(true);

        // After stop, the appender should no longer be started
        assertFalse("Appender should be stopped after stop()", appender.isStarted());
    }
}
