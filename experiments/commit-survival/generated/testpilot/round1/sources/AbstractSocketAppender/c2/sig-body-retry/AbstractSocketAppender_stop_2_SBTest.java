package ch.qos.logback.core.net;

import ch.qos.logback.core.AppenderBase;
import org.junit.Test;
import java.net.Socket;
import java.util.concurrent.Future;
import static org.junit.Assert.*;
import static org.mockito.Mockito.*;
import org.mockito.Mockito;

/**
 * Tests the {@link AbstractSocketAppender#stop()} implementation.
 */
public class AbstractSocketAppender_stop_2_SBTest {

    /**
     * A minimal concrete implementation of {@link AbstractSocketAppender}
     * that exposes the protected fields for testing.
     */
    private static class TestAppender extends AbstractSocketAppender<Object> {

        @Override
        protected void append(Object eventObject) {
            // no‑op
        }

        /**
         * {@link AbstractSocketAppender} requires a concrete implementation of
         * {@code getPST()}.  For the purpose of this test the method can simply
         * return {@code null}.
         */
        @Override
        protected Object getPST() {
            return null;
        }

        /** Helper to inject a mock {@link Socket} into the private field of the super‑class. */
        void setSocket(Socket socket) {
            try {
                java.lang.reflect.Field f = AbstractSocketAppender.class.getDeclaredField("socket");
                f.setAccessible(true);
                f.set(this, socket);
            } catch (Exception e) {
                throw new RuntimeException(e);
            }
        }

        /** Helper to inject a mock {@link Future} into the private field of the super‑class. */
        void setTask(Future<?> task) {
            try {
                java.lang.reflect.Field f = AbstractSocketAppender.class.getDeclaredField("task");
                f.setAccessible(true);
                f.set(this, task);
            } catch (Exception e) {
                throw new RuntimeException(e);
            }
        }
    }

    @Test
    public void testStop() throws Exception {
        // -------------------------------------------------
        // 1. stop() when the appender has NOT been started
        // -------------------------------------------------
        TestAppender notStartedAppender = new TestAppender();
        Socket mockSocket1 = mock(Socket.class);
        @SuppressWarnings("unchecked")
        Future<Object> mockFuture1 = (Future<Object>) mock(Future.class);
        notStartedAppender.setSocket(mockSocket1);
        notStartedAppender.setTask(mockFuture1);

        // invoke stop() – should be a no‑op
        notStartedAppender.stop();

        // verify that neither close nor cancel was invoked
        verifyNoInteractions(mockSocket1);
        verifyNoInteractions(mockFuture1);
        assertFalse("Appender should not be started", notStartedAppender.isStarted());

        // -------------------------------------------------
        // 2. stop() when the appender IS started
        // -------------------------------------------------
        TestAppender startedAppender = new TestAppender();
        Socket mockSocket2 = mock(Socket.class);
        @SuppressWarnings("unchecked")
        Future<Object> mockFuture2 = (Future<Object>) mock(Future.class);
        startedAppender.setSocket(mockSocket2);
        startedAppender.setTask(mockFuture2);

        // start() will set the internal started flag (our startInternal does nothing)
        startedAppender.start();
        assertTrue("Appender should be started", startedAppender.isStarted());

        // now stop() – should close the socket, cancel the task and clear the started flag
        startedAppender.stop();

        // verify that the socket was closed
        verify(mockSocket2).close();

        // verify that the task was cancelled with 'mayInterruptIfRunning = true'
        verify(mockFuture2).cancel(true);

        // after stop() the appender must no longer be started
        assertFalse("Appender should be stopped", startedAppender.isStarted());
    }
}
