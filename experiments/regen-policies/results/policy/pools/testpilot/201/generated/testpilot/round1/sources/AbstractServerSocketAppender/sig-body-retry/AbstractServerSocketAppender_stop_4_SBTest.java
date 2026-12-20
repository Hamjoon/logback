package ch.qos.logback.core.net.server;

import ch.qos.logback.core.AppenderBase;
import ch.qos.logback.classic.encoder.PatternLayoutEncoder;
import org.junit.Test;

import java.lang.reflect.Field;

import static org.junit.Assert.*;

/**
 * Tests the {@link AbstractServerSocketAppender#stop()} method.
 */
public class AbstractServerSocketAppender_stop_4_SBTest {

    /**
     * Concrete appender used for testing. It supplies dummy implementations for the
     * abstract methods of {@link AbstractServerSocketAppender}.
     */
    private static class TestAppender extends AbstractServerSocketAppender<Object> {

        // ----------------------------------------------------------------------
        // AbstractServerSocketAppender requires these methods; they are not
        // used by the stop() logic, so we return harmless dummy values.
        // ----------------------------------------------------------------------
        @Override
        public String getRemoteHost() {
            return "localhost";
        }

        @Override
        public int getRemotePort() {
            return 0;
        }

        @Override
        public int getPort() {
            return 0;
        }

        // The abstract method that the compiler complained about.
        @Override
        public PatternLayoutEncoder getPST() {
            // Not needed for this test – return null.
            return null;
        }
    }

    @Test
    public void testStop() throws Exception {
        // Arrange: create the test appender and start it so that isStarted() == true
        TestAppender appender = new TestAppender();
        appender.start();
        assertTrue("Appender should be started before stop()", appender.isStarted());

        // Create a controllable ServerRunner that records whether stop() is called.
        final boolean[] runnerStopped = {false};
        ServerRunner testRunner = new ServerRunner() {
            @Override
            public void run() {
                // no‑op – we never start a real server thread in the test
            }

            @Override
            public void stop() {
                runnerStopped[0] = true;
            }
        };

        // Inject the test runner into the private 'runner' field of the appender.
        Field runnerField = AbstractServerSocketAppender.class.getDeclaredField("runner");
        runnerField.setAccessible(true);
        runnerField.set(appender, testRunner);

        // Act: invoke stop()
        appender.stop();

        // Assert: the runner's stop() must have been called and the appender must be stopped
        assertTrue("Runner's stop() should have been invoked", runnerStopped[0]);
        assertFalse("Appender should no longer be started after stop()", appender.isStarted());
    }
}
