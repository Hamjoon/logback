package ch.qos.logback.core.net.server;

import ch.qos.logback.core.AppenderBase;
import org.junit.Test;
import org.mockito.Mockito;

import java.io.IOException;
import java.lang.reflect.Field;
import java.net.ServerSocket;

import static org.junit.Assert.*;

public class AbstractServerSocketAppender_stop_4_SBTest {

    /**
     * Minimal concrete implementation of {@link AbstractServerSocketAppender}
     * that simply creates a {@link ServerSocket} bound to an arbitrary free port.
     */
    private static class TestAppender extends AbstractServerSocketAppender<Object> {
        @Override
        protected ServerSocket createServerSocket() throws IOException {
            // bind to any free port – we never actually accept connections in the test
            return new ServerSocket(0);
        }

        @Override
        protected void append(Object eventObject) {
            // No‑op – not needed for the stop/start test
        }
    }

    @Test
    public void testStop() throws Exception {
        // concrete appender to test the abstract class
        TestAppender appender = new TestAppender();

        // obtain the (private) ServerRunner class via reflection
        Class<?> runnerClass = Class.forName(
                "ch.qos.logback.core.net.server.AbstractServerSocketAppender$ServerRunner");

        // create a mock of the inner ServerRunner class
        Object mockRunner = Mockito.mock(runnerClass);

        // inject the mock runner via reflection
        Field runnerField = AbstractServerSocketAppender.class.getDeclaredField("runner");
        runnerField.setAccessible(true);
        runnerField.set(appender, mockRunner);

        // -------------------------------------------------
        // 1. stop() when the appender has NOT been started
        // -------------------------------------------------
        appender.stop(); // should return early, not invoking runner.stop()
        Mockito.verify(mockRunner, Mockito.never()).stop();
        assertFalse("Appender should still be not started", appender.isStarted());

        // -------------------------------------------------
        // 2. start the appender, then stop()
        // -------------------------------------------------
        appender.start();               // marks the appender as started
        assertTrue("Appender should be started", appender.isStarted());

        // start() may have created its own runner; replace it with our mock again
        runnerField.set(appender, mockRunner);

        // now invoke stop()
        appender.stop();

        // verify that the runner's stop() was called exactly once
        Mockito.verify(mockRunner, Mockito.times(1)).stop();

        // after stop() the appender must be marked as not started
        assertFalse("Appender should be stopped", appender.isStarted());
    }
}
