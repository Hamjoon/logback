package ch.qos.logback.core.net;

import ch.qos.logback.core.AppenderBase;
import org.junit.Test;
import java.net.Socket;
import java.util.concurrent.Future;
import static org.junit.Assert.*;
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

        @Override
        protected void startInternal() {
            // no‑op – we only need the started flag to be true
        }

        @Override
        protected void stopInternal() {
            // no‑op – super.stop() will be exercised directly
        }

        void setSocket(Socket socket) {
            this.socket = socket;
        }

        void setTask(Future<?> task) {
            this.task = task;
        }
    }

    @Test
    public void testStop() throws Exception {
        // -------------------------------------------------
        // 1. stop() when the appender has NOT been started
        // -------------------------------------------------
        TestAppender notStartedAppender = new TestAppender();
        Socket mockSocket1 = Mockito.mock(Socket.class);
        @SuppressWarnings("unchecked")
        Future<Object> mockFuture1 = (Future<Object>) Mockito.mock(Future.class);
        notStartedAppender.setSocket(mockSocket1);
        notStartedAppender.setTask(mockFuture1);

        // invoke stop() – should be a no‑op
        notStartedAppender.stop();

        // verify that neither close nor cancel was invoked
        Mockito.verifyZeroInteractions(mockSocket1);
        Mockito.verifyZeroInteractions(mockFuture1);
        assertFalse("Appender should not be started", notStartedAppender.isStarted());

        // -------------------------------------------------
        // 2. stop() when the appender IS started
        // -------------------------------------------------
        TestAppender startedAppender = new TestAppender();
        Socket mockSocket2 = Mockito.mock(Socket.class);
        @SuppressWarnings("unchecked")
        Future<Object> mockFuture2 = (Future<Object>) Mockito.mock(Future.class);
        startedAppender.setSocket(mockSocket2);
        startedAppender.setTask(mockFuture2);

        // start() will set the internal started flag (our startInternal does nothing)
        startedAppender.start();
        assertTrue("Appender should be started", startedAppender.isStarted());

        // now stop() – should close the socket, cancel the task and clear the started flag
        startedAppender.stop();

        // verify that the socket was closed
        Mockito.verify(mockSocket2).close();

        // verify that the task was cancelled with 'mayInterruptIfRunning = true'
        Mockito.verify(mockFuture2).cancel(true);

        // after stop() the appender must no longer be started
        assertFalse("Appender should be stopped", startedAppender.isStarted());
    }
}
