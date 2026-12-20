package ch.qos.logback.core.hook;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.spi.LifeCycle;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests the protected {@code stop()} method of {@link ShutdownHookBase}.
 *
 * The test verifies that:
 * <ul>
 *   <li>When the hook is started, {@code stop()} invokes {@code Context.stop()} exactly once.</li>
 *   <li>The hook's {@code isStarted()} flag is cleared after the first stop.</li>
 *   <li>Subsequent calls to {@code stop()} do not trigger additional {@code Context.stop()} calls.</li>
 * </ul>
 */
public class ShutdownHookBase_stop_1_STest {

    @Test
    public void testStop() {
        // ----- arrange -------------------------------------------------------
        // Mock a Context that also implements LifeCycle so we can verify stop().
        Context mockContext = Mockito.mock(
                Context.class,
                Mockito.withSettings().extraInterfaces(LifeCycle.class));

        // Create a concrete instance of the abstract ShutdownHookBase.
        // The run() method is not used in this test, so we provide a no‑op implementation.
        ShutdownHookBase hook = new ShutdownHookBase() {
            @Override
            public void run() {
                // no‑op
            }
        };
        hook.setContext(mockContext);

        // ----- act -----------------------------------------------------------
        // Start the hook via the LifeCycle interface.
        ((LifeCycle) hook).start();
        assertTrue("Hook should be started after start()", ((LifeCycle) hook).isStarted());

        // First stop – should invoke Context.stop() and clear the started flag.
        // The stop() method is protected, but we are in the same package, so we can call it directly.
        hook.stop();

        // ----- assert ---------------------------------------------------------
        // The hook must report that it is no longer started.
        assertFalse("Hook should not be started after stop()", ((LifeCycle) hook).isStarted());

        // Context.stop() must have been called exactly once.
        // Since the mock also implements LifeCycle, we verify the call on that interface.
        Mockito.verify((LifeCycle) mockContext, Mockito.times(1)).stop();

        // A second call to stop() must be a no‑op (no additional Context.stop()).
        hook.stop();
        Mockito.verify((LifeCycle) mockContext, Mockito.times(1)).stop(); // still only one invocation
    }
}
