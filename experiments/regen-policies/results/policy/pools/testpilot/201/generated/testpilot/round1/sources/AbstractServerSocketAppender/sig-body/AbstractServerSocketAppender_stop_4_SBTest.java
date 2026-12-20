package ch.qos.logback.core.net.server;

import ch.qos.logback.core.AppenderBase;
import org.junit.Test;
import static org.junit.Assert.*;

/**
 * Tests the {@link AbstractServerSocketAppender#stop()} method.
 */
public class AbstractServerSocketAppender_stop_4_SBTest {

    /**
     * Concrete appender used for testing. It supplies dummy implementations for the
     * abstract methods and provides a controllable {@link ServerRunner} that records
     * whether its {@code stop()} method has been invoked.
     */
    private static class TestAppender extends AbstractServerSocketAppender<Object> {

        /** Flag set by the custom runner when {@code stop()} is called. */
        boolean runnerStopped = false;

        /** A minimal runner that does nothing on {@code run()} and records {@code stop()}. */
        private final ServerRunner testRunner = new ServerRunner(this) {
            @Override
            public void run() {
                // no‑op – we never start a real server thread in the test
            }

            @Override
            public void stop() {
                runnerStopped = true;
            }
        };

        /** Starts the appender and injects the test runner. */
        @Override
        public void start() {
            // inject the controllable runner before delegating to AppenderBase.start()
            this.runner = testRunner;
            super.start(); // marks the appender as started
        }

        // ----------------------------------------------------------------------
        // AbstractServerSocketAppender requires these three methods; they are not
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
    }

    @Test
    public void testStop() {
        // Arrange: create the test appender and start it so that isStarted() == true
        TestAppender appender = new TestAppender();
        appender.start();
        assertTrue("Appender should be started before stop()", appender.isStarted());

        // Act: invoke stop()
        appender.stop();

        // Assert: the runner's stop() must have been called and the appender must be stopped
        assertTrue("Runner's stop() should have been invoked", appender.runnerStopped);
        assertFalse("Appender should no longer be started after stop()", appender.isStarted());
    }
}
