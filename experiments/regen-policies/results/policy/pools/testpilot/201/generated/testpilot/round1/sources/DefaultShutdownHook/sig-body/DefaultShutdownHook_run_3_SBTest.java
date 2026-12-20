package ch.qos.logback.core.hook;

import ch.qos.logback.core.util.Duration;
import org.junit.Test;
import static org.junit.Assert.*;

import java.lang.reflect.Field;

/**
 * Tests the behaviour of {@link DefaultShutdownHook#run()}.
 *
 * <p>The test verifies that:
 * <ul>
 *   <li>When the configured {@code delay} is greater than zero the hook logs an
 *       informational message containing the delay description.</li>
 *   <li>The {@code stop()} method of the superclass is always invoked.</li>
 * </ul>
 *
 * <p>Both the positive‑delay and zero‑delay paths are exercised in a single
 * test method as required.</p>
 */
public class DefaultShutdownHook_run_3_SBTest {

    @Test
    public void testRun() throws Exception {
        // --------------------------------------------------------------------
        // 1. Create a concrete instance that records calls to addInfo and stop().
        // --------------------------------------------------------------------
        class RecordingShutdownHook extends DefaultShutdownHook {
            boolean addInfoCalled = false;
            String addInfoMessage = null;
            boolean stopCalled = false;

            @Override
            public void addInfo(String msg) {
                addInfoCalled = true;
                addInfoMessage = msg;
            }

            @Override
            public void stop() {
                stopCalled = true;
            }
        }

        RecordingShutdownHook hook = new RecordingShutdownHook();

        // --------------------------------------------------------------
        // 2. Inject a positive delay (10 ms) via reflection.
        // --------------------------------------------------------------
        Field delayField = DefaultShutdownHook.class.getDeclaredField("delay");
        delayField.setAccessible(true);
        delayField.set(hook, new Duration(10L)); // 10 milliseconds

        // --------------------------------------------------------------
        // 3. Run the hook – the positive‑delay branch should be taken.
        // --------------------------------------------------------------
        hook.run();

        // --------------------------------------------------------------
        // 4. Verify that addInfo was called with the expected text and that
        //    stop() was invoked.
        // --------------------------------------------------------------
        assertTrue("addInfo should have been called for a positive delay", hook.addInfoCalled);
        assertNotNull("addInfo message must not be null", hook.addInfoMessage);
        assertTrue("addInfo message should contain the delay description",
                hook.addInfoMessage.contains("Sleeping for"));
        assertTrue("stop() must have been called", hook.stopCalled);

        // --------------------------------------------------------------
        // 5. Reset the flags and set delay to zero to test the other branch.
        // --------------------------------------------------------------
        hook.addInfoCalled = false;
        hook.addInfoMessage = null;
        hook.stopCalled = false;
        delayField.set(hook, new Duration(0L)); // zero delay

        // --------------------------------------------------------------
        // 6. Run again – this time no sleeping/info should occur.
        // --------------------------------------------------------------
        hook.run();

        // --------------------------------------------------------------
        // 7. Verify expectations for the zero‑delay case.
        // --------------------------------------------------------------
        assertFalse("addInfo must NOT be called when delay is zero", hook.addInfoCalled);
        assertTrue("stop() must still be called even when delay is zero", hook.stopCalled);
    }
}
