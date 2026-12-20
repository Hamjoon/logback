package ch.qos.logback.core.net;

import ch.qos.logback.core.AppenderBase;
import org.junit.Test;
import org.mockito.Mockito;

import java.net.Socket;
import java.util.concurrent.Future;

import static org.junit.Assert.*;

public class AbstractSocketAppender_stop_2_SBDTest {

    // Minimal concrete implementation of AbstractSocketAppender for testing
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
        protected void append(Object eventObject) {
            // no‑op
        }
    }

    @Test
    public void testStop() throws Exception {
        // -------------------------------------------------
        // 1. stop() when the appender has NOT been started
        // -------------------------------------------------
        TestAppender appenderNotStarted = new TestAppender();

        Socket socketMock1 = Mockito.mock(Socket.class);
        @SuppressWarnings("unchecked")
        Future<Object> futureMock1 = (Future<Object>) Mockito.mock(Future.class);

        // inject mocks (socket and task are protected in the superclass)
        appenderNotStarted.socket = socketMock1;
        appenderNotStarted.task = futureMock1;

        // ensure the appender is not started (default state)
        appenderNotStarted.stop();

        // verify that nothing was closed or cancelled
        Mockito.verifyNoInteractions(socketMock1, futureMock1);
        assertFalse(appenderNotStarted.isStarted());

        // -------------------------------------------------
        // 2. stop() when the appender IS started
        // -------------------------------------------------
        TestAppender appenderStarted = new TestAppender();

        Socket socketMock2 = Mockito.mock(Socket.class);
        @SuppressWarnings("unchecked")
        Future<Object> futureMock2 = (Future<Object>) Mockito.mock(Future.class);

        appenderStarted.socket = socketMock2;
        appenderStarted.task = futureMock2;

        // force the internal 'started' flag to true via reflection
        java.lang.reflect.Field startedField = AppenderBase.class.getDeclaredField("started");
        startedField.setAccessible(true);
        startedField.set(appenderStarted, true);

        // invoke stop()
        appenderStarted.stop();

        // verify that the socket was closed and the task was cancelled
        Mockito.verify(socketMock2).close();
        Mockito.verify(futureMock2).cancel(true);

        // after stop() the appender must report not started
        assertFalse(appenderStarted.isStarted());
    }
}
