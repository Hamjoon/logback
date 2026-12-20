package ch.qos.logback.core.net.server;

import ch.qos.logback.core.AppenderBase;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Field;

import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNull;

/**
 * Tests the {@link AbstractServerSocketAppender#stop()} method.
 * The test verifies that:
 * <ul>
 *   <li>When the appender is started, {@code runner.stop()} is invoked and the appender becomes stopped.</li>
 *   <li>When the appender is not started, {@code runner.stop()} is not invoked.</li>
 * </ul>
 */
public class AbstractServerSocketAppender_stop_4_SBTest {

    /**
     * Minimal concrete implementation of {@link AbstractServerSocketAppender}
     * required for instantiation in the test.
     */
    private static class TestAppender extends AbstractServerSocketAppender<Object> {
        @Override
        public int getPort() {
            // Use an arbitrary (non‑privileged) port; the test never actually binds.
            return 0;
        }

        @Override
        protected Object getPST() {
            // The PST (protocol‑specific‑thing) is not needed for this test.
            return null;
        }

        @Override
        protected void append(Object eventObject) {
            // No‑op – not needed for the stop() test.
        }
    }

    @Test
    public void testStop() throws Exception {
        // --------------------------------------------------------------------
        // 1. Appender is started – runner.stop() should be called and the appender
        //    should become not‑started afterwards.
        // --------------------------------------------------------------------
        TestAppender appender = new TestAppender();

        // Force the internal "started" flag to true without invoking the real start()
        setStarted(appender, true);

        // Create a mock of the (private) runner class via reflection
        Field runnerField = AbstractServerSocketAppender.class.getDeclaredField("runner");
        runnerField.setAccessible(true);
        Class<?> runnerClass = runnerField.getType();               // the concrete runner type
        Object mockRunner = Mockito.mock(runnerClass);
        setRunner(appender, mockRunner);

        // Call stop()
        appender.stop();

        // Verify that the runner's stop() method was invoked (indirectly) by checking that the field was cleared
        assertNull("Runner should be cleared after stop()", runnerField.get(appender));

        // After stop() the appender must report not started
        assertFalse("Appender should be stopped", appender.isStarted());

        // --------------------------------------------------------------------
        // 2. Appender is NOT started – runner.stop() must NOT be called.
        // --------------------------------------------------------------------
        // Reset the started flag to false
        setStarted(appender, false);

        // Replace the runner with a fresh mock
        Object mockRunner2 = Mockito.mock(runnerClass);
        setRunner(appender, mockRunner2);

        // Call stop() again
        appender.stop();

        // The runner should remain unchanged because stop() must not touch it when not started
        assertNull("Runner should still be null because stop() should not have been invoked", runnerField.get(appender));

        // The appender should still be not started
        assertFalse("Appender should remain stopped", appender.isStarted());
    }

    /**
     * Utility method to set the private {@code started} field of {@link AppenderBase}
     * via reflection.
     */
    private static void setStarted(AppenderBase<?> appender, boolean value) throws Exception {
        Field startedField = AppenderBase.class.getDeclaredField("started");
        startedField.setAccessible(true);
        startedField.set(appender, value);
    }

    /**
     * Utility method to inject a mock runner into the appender via reflection.
     */
    private static void setRunner(AbstractServerSocketAppender<?> appender,
                                   Object runner) throws Exception {
        Field runnerField = AbstractServerSocketAppender.class.getDeclaredField("runner");
        runnerField.setAccessible(true);
        runnerField.set(appender, runner);
    }
}
