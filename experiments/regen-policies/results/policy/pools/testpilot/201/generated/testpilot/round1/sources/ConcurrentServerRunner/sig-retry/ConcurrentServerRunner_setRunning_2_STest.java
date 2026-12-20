package ch.qos.logback.core.net.server;

import org.junit.Test;
import java.lang.reflect.Field;
import static org.junit.Assert.*;

public class ConcurrentServerRunner_setRunning_2_STest {

    /**
     * A concrete subclass that simply exposes the protected {@code setRunning} method.
     * The abstract {@code configureClient} method is implemented as a no‑op because it
     * is not needed for this test.
     */
    private static class TestRunner extends ConcurrentServerRunner {
        @Override
        protected void configureClient(Client client) {
            // No operation needed for the unit test
        }

        public void exposeSetRunning(boolean running) {
            setRunning(running);
        }
    }

    private static boolean getRunningFlag(ConcurrentServerRunner runner) throws Exception {
        Field f = ConcurrentServerRunner.class.getDeclaredField("running");
        f.setAccessible(true);
        return (boolean) f.get(runner);
    }

    @Test
    public void testSetRunning() throws Exception {
        TestRunner runner = new TestRunner();

        // initially the flag should be false (default value of a boolean field)
        assertFalse("Running flag should start as false", getRunningFlag(runner));

        // set to true and verify
        runner.exposeSetRunning(true);
        assertTrue("Running flag should be true after setRunning(true)", getRunningFlag(runner));

        // set back to false and verify
        runner.exposeSetRunning(false);
        assertFalse("Running flag should be false after setRunning(false)", getRunningFlag(runner));
    }
}
