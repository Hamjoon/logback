package ch.qos.logback.core.net;

import ch.qos.logback.core.AppenderBase;
import ch.qos.logback.core.encoder.Encoder;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Field;
import java.net.Socket;
import java.util.concurrent.Future;

import static org.junit.Assert.*;

public class AbstractSocketAppender_stop_2_SBDTest {

    /**
     * Minimal concrete implementation of {@link AbstractSocketAppender} for testing.
     * The only abstract members of {@code AbstractSocketAppender} that we need to
     * implement are {@code getRemoteHost()}, {@code getPort()} and {@code getPST()}.
     * The {@code getPST()} method (named as such in the version of Logback used in
     * the test suite) returns an {@link Encoder}. For the purpose of these tests a
     * {@code null} encoder is sufficient.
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

        /**
         * In the Logback version exercised by the tests the abstract method is named
         * {@code getPST()} and returns an {@link Encoder}. Returning {@code null}
         * satisfies the contract for this test because the encoder is never used.
         */
        @Override
        protected Encoder<Object> getPST() {
            return null;
        }

        @Override
        protected void append(Object eventObject) {
            // no‑op – we are only interested in the lifecycle behaviour
        }
    }

    /**
     * Utility to set a private field via reflection.
     */
    private static void setPrivateField(Object target, String fieldName, Object value) throws Exception {
        Field f = AbstractSocketAppender.class.getDeclaredField(fieldName);
        f.setAccessible(true);
        f.set(target, value);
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

        // inject mocks (socket and task are private in the superclass)
        setPrivateField(appenderNotStarted, "socket", socketMock1);
        setPrivateField(appenderNotStarted, "task", futureMock1);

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

        setPrivateField(appenderStarted, "socket", socketMock2);
        setPrivateField(appenderStarted, "task", futureMock2);

        // force the internal 'started' flag to true via reflection
        Field startedField = AppenderBase.class.getDeclaredField("started");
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
