package ch.qos.logback.core.net;

import ch.qos.logback.core.AppenderBase;
import ch.qos.logback.classic.encoder.PatternLayoutEncoder;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Field;
import java.net.Socket;

import static org.junit.Assert.*;
import static org.mockito.Mockito.*;

/**
 * Tests for {@link AbstractSocketAppender#stop()}.
 */
public class AbstractSocketAppender_stop_2_SDTest {

    /**
     * A minimal concrete implementation of {@link AbstractSocketAppender}
     * that allows us to instantiate the abstract class.
     */
    private static class DummySocketAppender extends AbstractSocketAppender<Object> {

        @Override
        protected void append(Object eventObject) {
            // no‑op – we never actually log anything in this test
        }

        @Override
        public void start() {
            // we deliberately do NOT call super.start() because the real
            // implementation would try to open a real socket.
            // Instead we just mark the appender as started.
            this.started = true;
        }

        @Override
        public void stop() {
            // invoke the real implementation we want to test
            super.stop();
        }

        // -----------------------------------------------------------------
        // The abstract method required by AbstractSocketAppender.
        // The concrete implementation is irrelevant for this test, so we
        // simply return null.
        // -----------------------------------------------------------------
        @Override
        protected PatternLayoutEncoder getPST() {
            return null;
        }
    }

    @Test
    public void testStop() throws Exception {
        // Arrange ------------------------------------------------------------
        DummySocketAppender appender = new DummySocketAppender();

        // create a mock Socket that we can verify close() is invoked
        Socket mockSocket = Mockito.mock(Socket.class);

        // inject the mock socket into the appender (the field is protected)
        Field socketField = AbstractSocketAppender.class.getDeclaredField("socket");
        socketField.setAccessible(true);
        socketField.set(appender, mockSocket);

        // make sure the appender thinks it has been started
        Field startedField = AppenderBase.class.getDeclaredField("started");
        startedField.setAccessible(true);
        startedField.setBoolean(appender, true);

        // Act ----------------------------------------------------------------
        appender.stop();

        // Assert -------------------------------------------------------------
        // 1. The socket's close() method must have been called exactly once
        verify(mockSocket, times(1)).close();

        // 2. The socket field must be cleared (set to null)
        assertNull("socket field should be null after stop()", socketField.get(appender));

        // 3. The appender must report that it is no longer started
        assertFalse("Appender should not be started after stop()", appender.isStarted());
    }
}
