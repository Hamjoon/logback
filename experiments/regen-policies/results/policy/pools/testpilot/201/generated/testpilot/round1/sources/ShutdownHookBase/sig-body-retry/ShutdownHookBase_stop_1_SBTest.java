package ch.qos.logback.core.hook;

import ch.qos.logback.core.ContextBase;
import org.junit.Test;
import org.mockito.Mockito;

/**
 * Tests the {@link ShutdownHookBase#stop()} method.
 */
public class ShutdownHookBase_stop_1_SBTest {

    @Test
    public void testStop() {
        // ----- arrange -------------------------------------------------------
        // Mock a ContextBase so we can verify that its stop() method is invoked.
        ContextBase mockContext = Mockito.mock(ContextBase.class);

        // Create a concrete instance of ShutdownHookBase with a no‑op run() implementation.
        ShutdownHookBase hook = new ShutdownHookBase() {
            @Override
            public void run() {
                // no‑op for the purpose of this test
            }
        };

        // Install the mocked context into the hook.
        hook.setContext(mockContext);

        // Spy on the hook instance so we can verify the protected addInfo call.
        ShutdownHookBase spyHook = Mockito.spy(hook);

        // ----- act -----------------------------------------------------------
        spyHook.stop();

        // ----- assert ---------------------------------------------------------
        // Verify that the hook logged the expected informational message.
        Mockito.verify(spyHook).addInfo("Logback context being closed via shutdown hook");

        // Verify that the ContextBase's stop() method was delegated to exactly once.
        Mockito.verify(mockContext, Mockito.times(1)).stop();
    }
}
