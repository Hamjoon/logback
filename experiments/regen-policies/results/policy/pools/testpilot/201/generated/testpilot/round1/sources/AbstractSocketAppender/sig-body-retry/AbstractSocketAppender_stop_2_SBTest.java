package ch.qos.logback.core.net;

import ch.qos.logback.core.AppenderBase;
import ch.qos.logback.core.spi.PreSerializationTransformer;
import ch.qos.logback.core.util.CloseUtil;
import org.junit.Test;
import org.mockito.Mockito;

import java.net.Socket;
import java.util.concurrent.Future;

import static org.junit.Assert.*;
import static org.mockito.Mockito.*;

public class AbstractSocketAppender_stop_2_SBTest {

    /**
     * Concrete subclass of {@link AbstractSocketAppender} that provides the minimal
     * abstract method implementations required for instantiation.
     */
    private static class TestAppender extends AbstractSocketAppender<Object> {

        // The abstract methods in the real Logback version are **public**,
        // therefore we must keep the same visibility here.

        @Override
        public String getRemoteHost() {
            return "localhost";
        }

        @Override
        public int getPort() {
            return 0;
        }

        @Override
        public String getRemoteAddress() {
            return null;
        }

        @Override
        public int getRemotePort() {
            return 0;
        }

        /**
         * In Logback the method is called {@code getPST()} (Pre‑Serialization Transformer).
         */
        @Override
        public PreSerializationTransformer<Object> getPST() {
            return null;
        }

        @Override
        protected void append(Object eventObject) {
            // no‑op for the test
        }
    }

    @Test
    public void testStop() throws Exception {
        // ------------------------------------------------------------
        // Arrange
        // ------------------------------------------------------------
        TestAppender appender = new TestAppender();

        // Mock the socket and the task that AbstractSocketAppender expects.
        Socket mockSocket = mock(Socket.class);
        @SuppressWarnings("unchecked")
        Future<Object> mockTask = (Future<Object>) mock(Future.class);

        // Use reflection to inject the mocks and to mark the appender as started.
        setField(appender, "socket", mockSocket);
        setField(appender, "task", mockTask);
        // The 'started' flag lives in AppenderBase, not directly in AbstractSocketAppender.
        setField(appender, "started", true);

        // ------------------------------------------------------------
        // Act
        // ------------------------------------------------------------
        appender.stop();

        // ------------------------------------------------------------
        // Assert
        // ------------------------------------------------------------
        // Verify that the socket was closed quietly via CloseUtil.
        verify(mockSocket, times(1)).close();

        // Verify that the task was cancelled with interrupt = true.
        verify(mockTask, times(1)).cancel(eq(true));

        // After stop() the appender must no longer be started.
        assertFalse("Appender should be stopped", appender.isStarted());
    }

    /**
     * Helper that sets a (possibly private) field via reflection.
     * It walks the class hierarchy until the field is found.
     */
    private static void setField(Object target, String fieldName, Object value) throws Exception {
        Class<?> cls = target.getClass();
        java.lang.reflect.Field f = null;
        while (cls != null) {
            try {
                f = cls.getDeclaredField(fieldName);
                break;
            } catch (NoSuchFieldException e) {
                cls = cls.getSuperclass();
            }
        }
        if (f == null) {
            throw new NoSuchFieldException("Field '" + fieldName + "' not found in class hierarchy.");
        }
        f.setAccessible(true);
        f.set(target, value);
    }
}
