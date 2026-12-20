package ch.qos.logback.core.net.server;

import ch.qos.logback.core.AppenderBase;
import ch.qos.logback.core.net.server.AbstractServerSocketAppender;
import ch.qos.logback.core.net.server.ServerRunner;
import org.junit.Test;
import org.mockito.Mockito;

import java.io.IOException;
import java.lang.reflect.Field;

import static org.junit.Assert.*;

public class AbstractServerSocketAppender_stop_4_SBTest {

    /**
     * Tests that {@link AbstractServerSocketAppender#stop()}:
     * <ul>
     *   <li>invokes {@code runner.stop()} and clears the started flag when the appender is started,</li>
     *   <li>records an error via {@code addError(...)} when {@code runner.stop()} throws an {@link IOException}.</li>
     * </ul>
     */
    @Test
    public void testStop() throws Exception {
        // ---------- normal shutdown ----------
        TestAppender normal = new TestAppender();
        ServerRunner normalRunner = Mockito.mock(ServerRunner.class);
        injectRunner(normal, normalRunner);
        normal.start();                     // sets started = true
        normal.stop();                      // should call runner.stop() and super.stop()
        Mockito.verify(normalRunner, Mockito.times(1)).stop();
        assertFalse("Appender should no longer be started", normal.isStarted());

        // ---------- shutdown with IOException ----------
        TestAppender faulty = Mockito.spy(new TestAppender());
        ServerRunner faultyRunner = Mockito.mock(ServerRunner.class);
        Mockito.doThrow(new IOException("boom")).when(faultyRunner).stop();
        injectRunner(faulty, faultyRunner);
        faulty.start();                     // sets started = true
        faulty.stop();                      // should catch IOException and call addError(...)
        Mockito.verify(faultyRunner, Mockito.times(1)).stop();
        // verify that addError was invoked with a message containing the expected text
        Mockito.verify(faulty).addError(Mockito.matches("server shutdown error: .*"),
                Mockito.any(IOException.class));
        assertFalse("Appender should be stopped even after IOException", faulty.isStarted());
    }

    /**
     * Helper that uses reflection to set the protected {@code runner} field of
     * {@link AbstractServerSocketAppender}.
     */
    private static void injectRunner(AbstractServerSocketAppender<?> appender,
                                     ServerRunner runner) throws Exception {
        Field f = AbstractServerSocketAppender.class.getDeclaredField("runner");
        f.setAccessible(true);
        f.set(appender, runner);
    }

    /**
     * Minimal concrete implementation of {@link AbstractServerSocketAppender}
     * required for the test. All abstract methods are stubbed out because the
     * test only exercises the {@code stop()} logic.
     */
    private static class TestAppender extends AbstractServerSocketAppender<Object> {

        @Override
        protected void startInternal() {
            // No real server is started – we only need the started flag.
        }

        @Override
        protected void stopInternal() {
            // No real resources to release.
        }

        @Override
        protected java.net.ServerSocket buildServerSocket() throws IOException {
            // Not used in this test.
            return null;
        }

        @Override
        protected String getRemoteHost() {
            return null;
        }

        @Override
        protected int getRemotePort() {
            return 0;
        }

        @Override
        protected int getLocalPort() {
            return 0;
        }

        @Override
        protected java.net.InetAddress getRemoteAddress() {
            return null;
        }

        @Override
        protected java.net.InetAddress getLocalAddress() {
            return null;
        }

        @Override
        protected String getRemoteHostName() {
            return null;
        }
    }
}
