package ch.qos.logback.core.hook;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.ContextBase;
import org.junit.Test;

import static org.junit.Assert.*;

/**
 * Unit tests for {@link ShutdownHookBase}.
 *
 * The class under test is abstract; a minimal concrete subclass is created
 * inside the test suite so that the protected {@code stop()} method can be
 * exercised.  The tests cover the following scenarios:
 *
 * <ul>
 *   <li>Calling {@code stop()} when no {@link Context} has been set – the method
 *       must not throw any exception and must leave the internal state unchanged.</li>
 *   <li>Calling {@code stop()} with a {@link ContextBase} that is started – the
 *       {@link ContextBase#stop()} method must be invoked, causing the context to
 *       transition to the stopped state.</li>
 *   <li>Calling {@code stop()} with a {@link ContextBase} that is already stopped –
 *       the method must complete without error and the context must remain stopped.</li>
 * </ul>
 *
 * No external mocking frameworks are used; real {@link ContextBase} instances are
 * created and their lifecycle methods are exercised.
 */
public class ShutdownHookBaseTest {

    /**
     * Minimal concrete implementation of {@link ShutdownHookBase}.
     * It only needs to implement {@link Runnable#run()} (required by the
     * {@link ShutdownHook} interface) and expose the protected {@code stop()}
     * method for testing.
     */
    private static class ConcreteShutdownHook extends ShutdownHookBase {
        @Override
        public void run() {
            // No‑op for this test suite.
        }

        /** Calls the protected {@code stop()} method of the super‑class. */
        void invokeStop() {
            super.stop();
        }
    }

    /**
     * Verify that invoking {@code stop()} when no context has been set does
     * not throw any exception and leaves the internal context reference as {@code null}.
     */
    @Test
    public void testStopWithoutContext() {
        ConcreteShutdownHook hook = new ConcreteShutdownHook();

        // Pre‑condition: no context associated.
        assertNull("Context should be null before stop()", hook.getContext());

        // The method under test must not throw.
        hook.invokeStop();

        // Post‑condition: still no context.
        assertNull("Context should remain null after stop()", hook.getContext());
    }

    /**
     * Verify that {@code stop()} stops a started {@link ContextBase}.
     */
    @Test
    public void testStopStopsStartedContextBase() {
        // Create a real ContextBase and start it.
        ContextBase context = new ContextBase();
        context.start();
        assertTrue("ContextBase should be started before stop()", context.isStarted());

        // Attach the context to the hook.
        ConcreteShutdownHook hook = new ConcreteShutdownHook();
        hook.setContext(context);
        assertSame("Hook should return the context that was set", context, hook.getContext());

        // Invoke the protected stop() method.
        hook.invokeStop();

        // After stop() the context must be stopped.
        assertFalse("ContextBase should be stopped after hook.stop()", context.isStarted());
    }

    /**
     * Verify that invoking {@code stop()} on an already stopped {@link ContextBase}
     * does not cause an exception and leaves the context in the stopped state.
     */
    @Test
    public void testStopOnAlreadyStoppedContextBase() {
        // Create a ContextBase, start it and then stop it.
        ContextBase context = new ContextBase();
        context.start();
        context.stop();
        assertFalse("ContextBase should be stopped before invoking hook.stop()", context.isStarted());

        // Attach the stopped context to the hook.
        ConcreteShutdownHook hook = new ConcreteShutdownHook();
        hook.setContext(context);

        // Invoke stop() – this should be a no‑op but must not fail.
        hook.invokeStop();

        // The context must remain stopped.
        assertFalse("ContextBase must remain stopped after hook.stop()", context.isStarted());
    }

    /**
     * Verify that the informational message is added to the status manager
     * when {@code stop()} is executed with a {@link ContextBase}.
     *
     * The {@link ContextBase#getStatusManager()} returns a concrete
     * {@code StatusManager} implementation that records statuses internally.
     * After calling {@code stop()}, we check that at least one INFO status
     * with the expected message exists.
     */
    @Test
    public void testInfoMessageAddedWhenStoppingContextBase() {
        ContextBase context = new ContextBase();
        context.start();

        ConcreteShutdownHook hook = new ConcreteShutdownHook();
        hook.setContext(context);

        // Ensure the status manager is initially empty.
        assertEquals("Status manager should have no entries before stop()", 0,
                context.getStatusManager().getCount());

        // Perform the stop operation.
        hook.invokeStop();

        // Verify that an INFO status with the expected text was added.
        // The exact API of StatusManager is not part of the public contract
        // provided here, but it offers a {@code getCount()} method and a
        // {@code getCopyOfStatusList()} method that can be inspected.
        assertTrue("Status manager should contain at least one entry after stop()",
                context.getStatusManager().getCount() > 0);

        boolean foundInfo = context.getStatusManager().getCopyOfStatusList().stream()
                .anyMatch(s -> s.getMessage().contains("Logback context being closed via shutdown hook"));
        assertTrue("Info message about shutdown hook should be present in status manager", foundInfo);
    }
}
