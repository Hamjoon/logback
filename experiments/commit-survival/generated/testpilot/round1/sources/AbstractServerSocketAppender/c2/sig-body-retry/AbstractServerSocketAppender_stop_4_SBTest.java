package ch.qos.logback.core.net.server;

import ch.qos.logback.core.AppenderBase;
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
        // Use a real‑method mock of the abstract class – Mockito will supply
        // default (no‑op) implementations for all abstract members.
        AbstractServerSocketAppender<Object> normal =
                Mockito.mock(AbstractServerSocketAppender.class, Mockito.CALLS_REAL_METHODS);
        ServerRunner normalRunner = Mockito.mock(ServerRunner.class);
        injectRunner(normal, normalRunner);

        normal.start();                     // sets started = true
        normal.stop();                      // should call runner.stop() and super.stop()
        Mockito.verify(normalRunner, Mockito.times(1)).stop();
        assertFalse("Appender should no longer be started", normal.isStarted());

        // ---------- shutdown with IOException ----------
        // Spy the mock so we can verify that addError(...) is invoked.
        AbstractServerSocketAppender<Object> faulty =
                Mockito.spy(Mockito.mock(AbstractServerSocketAppender.class, Mockito.CALLS_REAL_METHODS));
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
}
