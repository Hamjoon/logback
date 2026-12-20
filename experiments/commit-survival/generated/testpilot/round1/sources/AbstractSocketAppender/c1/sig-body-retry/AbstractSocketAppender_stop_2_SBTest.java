package ch.qos.logback.core.net;

import ch.qos.logback.core.AppenderBase;
import ch.qos.logback.core.spi.PreSerializationTransformer;
import org.junit.Test;

import java.io.IOException;
import java.lang.reflect.Field;
import java.net.Socket;
import java.util.concurrent.Future;

import static org.junit.Assert.*;
import static org.mockito.Mockito.*;

public class AbstractSocketAppender_stop_2_SBTest {

    /**
     * Minimal concrete implementation of {@link AbstractSocketAppender}
     * that satisfies all abstract contracts and disables the real networking
     * logic.
     */
    private static class TestAppender extends AbstractSocketAppender<Object> {

        @Override
        public String getRemoteHost() {
            return "localhost";
        }

        @Override
        public int getPort() {
            return 0;
        }

        @Override
        public PreSerializationTransformer<Object> getPST() {
            return null;
        }

        @Override
        public Object getPostProcessor() {
            return null;
        }

        /**
         * Prevent the real {@code startInternal()} logic (which would try to
         * open a socket).  The test supplies its own mocked socket.
         */
        @Override
        protected void startInternal() {
            // no‑op
        }
    }

    @Test
    public void testStop() throws Exception {
        // ------------------------------------------------------------
        // Arrange
        // ------------------------------------------------------------
        TestAppender appender = new TestAppender();

        // Mock the socket and the asynchronous task used by the appender
        Socket mockSocket = mock(Socket.class);
        @SuppressWarnings("unchecked")
        Future<Object> mockTask = (Future<Object>) mock(Future.class);

        // Use reflection to inject the mocks into the private fields of
        // AbstractSocketAppender (socket and task)
        Field socketField = AbstractSocketAppender.class.getDeclaredField("socket");
        socketField.setAccessible(true);
        socketField.set(appender, mockSocket);

        Field taskField = AbstractSocketAppender.class.getDeclaredField("task");
        taskField.setAccessible(true);
        taskField.set(appender, mockTask);

        // Start the appender so that isStarted() returns true.
        // The overridden startInternal() does nothing, so no real socket is opened.
        appender.start();
        assertTrue("Appender should be started before stop()", appender.isStarted());

        // ------------------------------------------------------------
        // Act
        // ------------------------------------------------------------
        appender.stop();

        // ------------------------------------------------------------
        // Assert
        // ------------------------------------------------------------
        // Verify that the socket was closed
        verify(mockSocket, times(1)).close();

        // Verify that the task was cancelled with interrupt = true
        verify(mockTask, times(1)).cancel(true);

        // After stop, the appender must report that it is no longer started
        assertFalse("Appender should be stopped after stop()", appender.isStarted());
    }
}
