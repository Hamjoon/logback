package ch.qos.logback.core.hook;

import ch.qos.logback.core.ContextBase;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

/**
 * Tests the protected {@code stop()} method of {@link ShutdownHookBase}.
 */
public class ShutdownHookBase_stop_1_SBTest {

    /**
     * A concrete subclass that exposes the protected {@code stop()} method for testing.
     * It also provides a no‑op implementation of {@link Runnable#run()} which is required
     * because {@link ShutdownHookBase} implements {@link Runnable}.
     */
    private static class TestableShutdownHook extends ShutdownHookBase {
        @Override
        public void run() {
            // No‑op: the test only cares about the stop() behaviour.
        }

        void invokeStop() {
            // call the protected method defined in the superclass
            super.stop();
        }
    }

    @Test
    public void testStop() {
        // Create a real ContextBase and spy on it so we can verify that its stop() method is invoked.
        ContextBase realContext = new ContextBase();
        ContextBase contextSpy = Mockito.spy(realContext);

        // Prepare the hook and inject the spied context.
        TestableShutdownHook hook = new TestableShutdownHook();
        hook.setContext(contextSpy);

        // Invoke the method under test.
        hook.invokeStop();

        // Verify that the context's stop() method was called exactly once.
        Mockito.verify(contextSpy, Mockito.times(1)).stop();

        // Verify that an informational status was added containing the expected message.
        // The status manager lives inside the context we supplied.
        assertThat(
                contextSpy.getStatusManager().getCopyOfStatusList(),
                Matchers.hasItem(
                        Matchers.hasProperty(
                                "message",
                                Matchers.containsString("Logback context being closed via shutdown hook")
                        )
                )
        );
    }
}
