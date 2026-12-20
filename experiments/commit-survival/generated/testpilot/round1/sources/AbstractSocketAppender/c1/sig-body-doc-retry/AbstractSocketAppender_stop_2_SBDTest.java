package ch.qos.logback.core.net;

import ch.qos.logback.core.AppenderBase;
import org.junit.Test;

import java.lang.reflect.Field;
import java.net.Socket;
import java.util.concurrent.Future;

import static org.junit.Assert.*;
import static org.mockito.Mockito.*;

/**
 * Fixed version of {@code AbstractSocketAppender_stop_2_SBDTest}.
 *
 * <p>The original test failed because:
 * <ul>
 *   <li>{@link AbstractSocketAppender} declares an additional abstract method {@code getPST()}
 *       that was not overridden.</li>
 *   <li>The fields {@code socket} and {@code task} are {@code private} in the superclass,
 *       so they cannot be accessed directly from the test subclass.</li>
 * </ul>
 *
 * <p>This version:
 * <ol>
 *   <li>Provides a concrete implementation of {@code getPST()} (returning {@code null}
 *       because the test does not need a real {@link ProtocolSocketFactory}).</li>
 *   <li>Uses reflection to inject mocked {@code Socket} and {@code Future} instances into the
 *       private fields of the appender.</li>
 *   <li>Leaves the rest of the test logic unchanged.</li>
 * </ol>
 */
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

        /**
         * The original {@code AbstractSocketAppender} also declares an abstract
         * {@code getPST()} method (ProtocolSocketFactory).  For the purpose of this
         * test we can safely return {@code null} because the networking code is
         * never executed – {@code startInternal()} is overridden to do nothing.
         */
        @Override
        protected ProtocolSocketFactory getPST() {
            return null;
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

        // Create the appender.
        TestAppender appender = new TestAppender();

        // Inject the mocks into the private fields of AbstractSocketAppender using reflection.
        setPrivateField(appender, "socket", mockSocket);
        setPrivateField(appender, "task",   mockTask);

        // Start the appender so that isStarted() returns true.
        appender.start();
        assertTrue("Appender should be started before stop()", appender.isStarted());

        // Act: invoke the method under test.
        appender.stop();

        // Assert: resources are released and the appender is no longer started.
        verify(mockSocket, times(1)).close();
        verify(mockTask,   times(1)).cancel(true);
        assertFalse("Appender should be stopped after stop()", appender.isStarted());
    }

    /**
     * Utility method that sets a private field (declared in a superclass) via reflection.
     *
     * @param target    the object whose field should be modified
     * @param fieldName the name of the field
     * @param value     the value to set
     * @throws Exception if reflection fails
     */
    private static void setPrivateField(Object target, String fieldName, Object value) throws Exception {
        Field field = null;
        Class<?> cls = target.getClass();
        // Walk up the class hierarchy until we find the field.
        while (cls != null) {
            try {
                field = cls.getDeclaredField(fieldName);
                break;
            } catch (NoSuchFieldException e) {
                cls = cls.getSuperclass();
            }
        }
        if (field == null) {
            throw new NoSuchFieldException("Field '" + fieldName + "' not found in class hierarchy.");
        }
        field.setAccessible(true);
        field.set(target, value);
    }
}
