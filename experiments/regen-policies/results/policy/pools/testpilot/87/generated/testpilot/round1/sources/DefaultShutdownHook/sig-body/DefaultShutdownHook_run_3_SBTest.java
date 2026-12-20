package ch.qos.logback.core.hook;

import ch.qos.logback.core.util.Duration;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;

/**
 * Tests the {@link DefaultShutdownHook#run()} method.
 */
public class DefaultShutdownHook_run_3_SBTest {

    /**
     * Verifies that {@code run()} respects the configured delay, logs the expected
     * message and finally invokes {@code stop()}.
     */
    @Test
    public void testRun() throws Exception {
        // --------------------------------------------------------------------
        // Arrange – create a concrete hook that records calls to addInfo() and stop()
        // --------------------------------------------------------------------
        class TestHook extends DefaultShutdownHook {
            volatile boolean stopped = false;
            volatile String infoMessage = null;

            @Override
            protected void addInfo(String msg) {
                // capture the log message instead of sending it to the real logger
                this.infoMessage = msg;
            }

            @Override
            public void stop() {
                // record that stop() was invoked and then delegate to the real implementation
                this.stopped = true;
                super.stop();
            }
        }

        TestHook hook = new TestHook();

        // --------------------------------------------------------------------
        // Arrange – inject a non‑zero delay (10 ms) via reflection
        // --------------------------------------------------------------------
        Field delayField = DefaultShutdownHook.class.getDeclaredField("delay");
        delayField.setAccessible(true);
        delayField.set(hook, new Duration(10L)); // 10 ms delay

        // --------------------------------------------------------------------
        // Act – run the shutdown hook
        // --------------------------------------------------------------------
        long start = System.nanoTime();
        hook.run();
        long elapsedMs = (System.nanoTime() - start) / 1_000_000L;

        // --------------------------------------------------------------------
        // Assert – the hook should have logged a sleeping message,
        //          slept for at least the configured time,
        //          and finally called stop()
        // --------------------------------------------------------------------
        assertNotNull("addInfo should have been called", hook.infoMessage);
        assertTrue("Info message should mention sleeping",
                hook.infoMessage.contains("Sleeping for"));
        assertTrue("Elapsed time should be >= configured delay (10 ms)",
                elapsedMs >= 10L);
        assertTrue("stop() should have been invoked", hook.stopped);
    }
}
