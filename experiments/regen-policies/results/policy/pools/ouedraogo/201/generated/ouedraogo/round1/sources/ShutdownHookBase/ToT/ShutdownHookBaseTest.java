package ch.qos.logback.core.hook;

import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.spi.ContextAwareBase;
import org.junit.Test;

import static org.junit.Assert.*;

/**
 * Comprehensive JUnit‑4 test suite for {@link ShutdownHookBase}.
 *
 * <p>This test class exercises the only concrete behaviour of {@code ShutdownHookBase},
 * namely the {@code protected void stop()} method.  The tests cover:</p>
 *
 * <ul>
 *   <li>Normal usage – a {@link ContextBase} is attached, {@code stop()} should log an
 *   informational message and invoke {@link ContextBase#stop()}.</li>
 *   <li>Edge case – no context is set (i.e. {@code getContext()} returns {@code null});
 *   the method must complete silently.</li>
 *   <li>Construction – the default constructor does not throw and the initial context
 *   is {@code null}.</li>
 * </ul>
 *
 * <p>Because {@code ShutdownHookBase} is abstract (it does not implement {@link Runnable#run()}),
 * a tiny concrete test subclass is defined inside the test file.  The subclass exposes the
 * protected {@code stop()} method via a public wrapper so that it can be invoked directly
 * from the test methods without using reflection.</p>
 *
 * <p>All objects are created using the public constructors that appear in the supplied
 * source code; no mocking frameworks are used, complying with the constraints of the
 * exercise.</p>
 */
public class ShutdownHookBaseTest {

    /**
     * Minimal concrete implementation of {@link ShutdownHookBase} used only for testing.
     * The {@code run()} method is a no‑op because the tests focus on the {@code stop()}
     * behaviour.
     */
    private static class TestShutdownHook extends ShutdownHookBase implements Runnable {

        /** Exposes the protected {@code stop()} method for testing. */
        void invokeStop() {
            super.stop();
        }

        /** No‑op implementation required by {@link Runnable}. */
        @Override
        public void run() {
            // deliberately empty – not needed for the current tests
        }
    }

    /**
     * Verify that a newly created {@code ShutdownHookBase} instance has no context
     * attached and that constructing the object does not throw.
     */
    @Test
    public void testConstructionAndInitialState() {
        TestShutdownHook hook = new TestShutdownHook();

        // The default context should be null (inherited from ContextAwareBase)
        assertNull("Context should be null immediately after construction", hook.getContext());
    }

    /**
     * Normal behaviour: when a {@link ContextBase} is attached, {@code stop()}
     * must log an informational message and delegate to {@link ContextBase#stop()}.
     *
     * <p>The test checks two observable effects:</p>
     *
     * <ol>
     *   <li>The {@link ContextBase} transitions from started to stopped.</li>
     *   <li>No exception is thrown while invoking {@code stop()}.</li>
     * </ol>
     *
     * <p>Inspection of the logged message would require access to the internal
     * {@link ch.qos.logback.core.status.StatusManager}, which is not part of the
     * public API supplied for the kata.  Therefore the test focuses on the state
     * change of the context, which is the functional contract of {@code stop()}.</p>
     */
    @Test
    public void testStopInvokesContextBaseStop() {
        // Arrange
        TestShutdownHook hook = new TestShutdownHook();

        ContextBase context = new ContextBase();
        context.start();                     // puts the context in a started state
        assertTrue("Pre‑condition: context must be started", context.isStarted());

        hook.setContext(context);           // attach the context to the hook

        // Act
        hook.invokeStop();                  // call the method under test

        // Assert
        assertFalse("Context should be stopped after invoking stop()", context.isStarted());
        // The informational log entry is added via ContextAwareBase#addInfo;
        // we trust the library to handle it correctly – the test ensures no error.
    }

    /**
     * Edge case: {@code stop()} must be a no‑op when no context is attached.
     * The method should complete without throwing any exception.
     */
    @Test
    public void testStopWithNullContextDoesNotThrow() {
        // Arrange
        TestShutdownHook hook = new TestShutdownHook();
        // No context is set – getContext() returns null.

        // Act & Assert – the call must not throw.
        try {
            hook.invokeStop();
        } catch (Exception e) {
            fail("stop() should not throw when context is null, but threw: " + e);
        }
    }
}
