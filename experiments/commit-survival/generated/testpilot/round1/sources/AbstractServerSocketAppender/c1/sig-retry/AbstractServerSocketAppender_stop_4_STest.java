package ch.qos.logback.core.net.server;

import ch.qos.logback.core.AppenderBase;
import ch.qos.logback.classic.encoder.PatternLayoutEncoder;
import org.junit.Test;

import java.lang.reflect.Field;
import java.net.ServerSocket;

import static org.junit.Assert.*;
import static org.mockito.Mockito.*;

public class AbstractServerSocketAppender_stop_4_STest {

    // Minimal concrete subclass to allow instantiation
    private static class TestAppender extends AbstractServerSocketAppender<Object> {

        @Override
        protected ServerSocket createServerSocket() {
            // Not used in this test
            return null;
        }

        @Override
        protected void append(Object eventObject) {
            // No‑op
        }

        @Override
        protected PatternLayoutEncoder getPST() {
            // Not used in this test – return a dummy value
            return null;
        }
    }

    @Test
    public void testStop() throws Exception {
        // Arrange: create appender and inject mocked collaborators
        TestAppender appender = new TestAppender();

        ServerSocket mockSocket = mock(ServerSocket.class);
        Thread mockThread = mock(Thread.class);

        // Use reflection to set the private fields that stop() works on
        setPrivateField(appender, "serverSocket", mockSocket);
        setPrivateField(appender, "serverThread", mockThread);
        setPrivateField(appender, "started", true);

        // Act: invoke the method under test
        appender.stop();

        // Assert: verify that resources were released and state cleared
        verify(mockSocket, times(1)).close();
        verify(mockThread, times(1)).interrupt();
        assertFalse("Appender should no longer be marked as started", appender.isStarted());
    }

    // Helper to set private fields via reflection
    private static void setPrivateField(Object target, String fieldName, Object value) throws Exception {
        Field field = target.getClass().getSuperclass().getDeclaredField(fieldName);
        field.setAccessible(true);
        field.set(target, value);
    }
}
