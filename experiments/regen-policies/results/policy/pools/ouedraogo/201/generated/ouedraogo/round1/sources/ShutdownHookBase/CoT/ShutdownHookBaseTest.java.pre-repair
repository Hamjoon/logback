package ch.qos.logback.core.hook;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.CoreConstants;
import ch.qos.logback.core.spi.ContextAwareBase;
import ch.qos.logback.core.status.StatusManager;
import org.junit.Test;

import static org.junit.Assert.*;

/**
 * Unit tests for {@link ShutdownHookBase}.
 *
 * The tests cover:
 * <ul>
 *   <li>Public constructor</li>
 *   <li>Protected {@code stop()} method under normal conditions</li>
 *   <li>Behaviour when the attached {@link Context} is {@code null}</li>
 *   <li>Behaviour when the attached {@link Context} is not a {@link ContextBase}</li>
 *   <li>Propagation of runtime exceptions thrown by a {@link ContextBase#stop()} implementation</li>
 * </ul>
 *
 * Because {@code ShutdownHookBase} is abstract we create a minimal concrete
 * subclass inside the test suite that simply exposes the protected {@code stop()}
 * method for verification.
 */
public class ShutdownHookBaseTest {

    /**
     * Minimal concrete implementation of {@link ShutdownHookBase} that
     * implements {@link Runnable} with a no‑op {@code run()} method.
     * It also exposes the protected {@code stop()} method via a public
     * wrapper so that the test code can invoke it directly.
     */
    private static class TestShutdownHook extends ShutdownHookBase {
        @Override
        public void run() {
            // no‑op – not needed for the current tests
        }

        /** Expose the protected {@code stop()} for testing. */
        public void invokeStop() {
            super.stop();
        }
    }

    /**
     * Subclass of {@link ContextBase} that records whether {@code stop()}
     * has been invoked.  The original {@code stop()} implementation is still
     * executed so the internal state of {@link ContextBase} remains consistent.
     */
    private static class RecordingContextBase extends ContextBase {
        private boolean stopCalled = false;

        @Override
        public void stop() {
            stopCalled = true;
            super.stop();
        }

        public boolean isStopCalled() {
            return stopCalled;
        }
    }

    /**
     * Subclass of {@link ContextBase} that deliberately throws a
     * {@link RuntimeException} from {@code stop()}.  This allows us to verify
     * that {@code ShutdownHookBase.stop()} does not swallow unchecked
     * exceptions.
     */
    private static class FaultyContextBase extends ContextBase {
        @Override
        public void stop() {
            super.stop(); // keep the normal state changes
            throw new IllegalStateException("forced failure");
        }
    }

    /**
     * A very small {@link Context} implementation that is **not** a
     * {@link ContextBase}.  All methods are stubbed with simple no‑op
     * implementations because the test only cares about the type check
     * performed inside {@code ShutdownHookBase.stop()}.
     */
    private static class SimpleContext implements Context {
        @Override public StatusManager getStatusManager() { return null; }
        @Override public Object getObject(String key) { return null; }
        @Override public void putObject(String key, Object value) {}
        @Override public String getProperty(String key) { return null; }
        @Override public void putProperty(String key, String value) {}
        @Override public java.util.Map<String, String> getCopyOfPropertyMap() { return null; }
        @Override public String getName() { return null; }
        @Override public void setName(String name) {}
        @Override public long getBirthTime() { return 0L; }
        @Override public java.util.concurrent.locks.ReentrantLock getConfigurationLock() { return null; }
        @Override public java.util.concurrent.ScheduledExecutorService getScheduledExecutorService() { return null; }
        @Override public java.util.concurrent.ExecutorService getExecutorService() { return null; }
        @Override public java.util.concurrent.ExecutorService getAlternateExecutorService() { return null; }
        @Override public void register(ch.qos.logback.core.spi.LifeCycle component) {}
        @Override public void addScheduledFuture(java.util.concurrent.ScheduledFuture<?> scheduledFuture) {}
        @Override public ch.qos.logback.core.spi.SequenceNumberGenerator getSequenceNumberGenerator() { return null; }
        @Override public void setSequenceNumberGenerator(ch.qos.logback.core.spi.SequenceNumberGenerator sequenceNumberGenerator) {}
        @Override public void addConfigurationEventListener(ch.qos.logback.core.spi.ConfigurationEventListener listener) {}
        @Override public void removeConfigurationEventListener(ch.qos.logback.core.spi.ConfigurationEventListener listener) {}
        @Override public void fireConfigurationEvent(ch.qos.logback.core.spi.ConfigurationEvent configurationEvent) {}
    }

    // -------------------------------------------------------------------------
    // 1. Public constructor
    // -------------------------------------------------------------------------

    @Test
    public void testPublicConstructorCreatesInstance() {
        ShutdownHookBase hook = new TestShutdownHook();
        assertNotNull("Constructor should create a non‑null instance", hook);
    }

    // -------------------------------------------------------------------------
    // 2. Normal stop() when a ContextBase is attached
    // -------------------------------------------------------------------------

    @Test
    public void testStopInvokesContextBaseStop() {
        RecordingContextBase ctx = new RecordingContextBase();
        // start the context to have a meaningful state change
        ctx.start();
        assertTrue("ContextBase should be started before stop()", ctx.isStarted());

        TestShutdownHook hook = new TestShutdownHook();
        hook.setContext(ctx);

        hook.invokeStop();

        assertTrue("ContextBase.stop() should have been called", ctx.isStopCalled());
        assertFalse("After stop, ContextBase should report not started", ctx.isStarted());
    }

    // -------------------------------------------------------------------------
    // 3. Edge case: context is null
    // -------------------------------------------------------------------------

    @Test
    public void testStopWithNullContextDoesNotThrow() {
        TestShutdownHook hook = new TestShutdownHook();
        // Explicitly set a null context (the default is also null)
        hook.setContext(null);

        // The method should complete without throwing any exception
        try {
            hook.invokeStop();
        } catch (Exception e) {
            fail("stop() should not throw when context is null, but threw: " + e);
        }
    }

    // -------------------------------------------------------------------------
    // 4. Edge case: context is not a ContextBase
    // -------------------------------------------------------------------------

    @Test
    public void testStopWithNonContextBaseDoesNotAttemptStop() {
        SimpleContext simpleCtx = new SimpleContext();

        TestShutdownHook hook = new TestShutdownHook();
        hook.setContext(simpleCtx);

        // No exception should be thrown and nothing special happens.
        // We simply verify that the call returns normally.
        try {
            hook.invokeStop();
        } catch (Exception e) {
            fail("stop() should not fail for a Context that is not a ContextBase" +
                 " (exception: " + e + ")");
        }
    }

    // -------------------------------------------------------------------------
    // 5. Exception handling – RuntimeException from ContextBase.stop()
    // -------------------------------------------------------------------------

    @Test(expected = IllegalStateException.class)
    public void testStopPropagatesRuntimeExceptionFromContextBase() {
        FaultyContextBase faultyCtx = new FaultyContextBase();

        TestShutdownHook hook = new TestShutdownHook();
        hook.setContext(faultyCtx);

        // The IllegalStateException thrown by FaultyContextBase.stop()
        // must propagate out of ShutdownHookBase.stop().
        hook.invokeStop();
    }

    // -------------------------------------------------------------------------
    // 6. Verify that an informational status is added
    // -------------------------------------------------------------------------

    @Test
    public void testStopAddsInfoStatusMessage() {
        // ContextAwareBase stores statuses in its StatusManager.
        // We use a fresh ContextBase (which provides a default StatusManager)
        // to be able to inspect the recorded statuses.
        ContextBase ctx = new ContextBase();

        TestShutdownHook hook = new TestShutdownHook();
        hook.setContext(ctx);

        // Before invoking stop() there should be no statuses.
        assertEquals("Pre‑condition: no statuses", 0, hook.getStatusManager().getCount());

        hook.invokeStop();

        // After stop() we expect at least one status (the info message).
        assertTrue("An info status should have been added after stop()",
                hook.getStatusManager().getCount() >= 1);

        // The first status message should contain the expected text.
        String expectedMsg = "Logback context being closed via shutdown hook";
        assertTrue("The info status should contain the shutdown message",
                hook.getStatusManager().getCopyOfStatusList()
                        .stream()
                        .anyMatch(s -> s.getMessage() != null && s.getMessage().contains(expectedMsg)));
    }
}
