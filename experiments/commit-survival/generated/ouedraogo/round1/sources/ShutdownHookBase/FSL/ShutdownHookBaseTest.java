package ch.qos.logback.core.hook;
import ch.qos.logback.core.status.StatusManager;


import ch.qos.logback.core.Context;
import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.CoreConstants;
import ch.qos.logback.core.spi.ContextAwareBase;
import ch.qos.logback.core.spi.StatusManager;
import org.junit.Test;

import java.util.Collections;
import java.util.Map;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.ScheduledFuture;
import java.util.concurrent.atomic.AtomicLong;

import static org.junit.Assert.*;

public class ShutdownHookBaseTest {

    /**
     * Concrete subclass of the abstract {@link ShutdownHookBase} used only for testing.
     * It exposes the protected {@code stop()} method via a public wrapper.
     */
    private static class TestShutdownHook extends ShutdownHookBase implements Runnable {
        @Override
        public void run() {
            // No‑op – we are only interested in the {@code stop()} behaviour.
        }

        /** Calls the protected {@code stop()} method of the super class. */
        void invokeStop() {
            super.stop();
        }
    }

    /**
     * Minimal {@link Context} implementation that is **not** a {@link ContextBase}.
     * All methods are stubbed because {@code ShutdownHookBase.stop()} only checks
     * the runtime type of the context; it never invokes any other method.
     */
    private static class MinimalContext implements Context {

        @Override
        public StatusManager getStatusManager() {
            return null;
        }

        @Override
        public Object getObject(String key) {
            return null;
        }

        @Override
        public void putObject(String key, Object value) {
            // no‑op
        }

        @Override
        public String getProperty(String key) {
            return null;
        }

        @Override
        public void putProperty(String key, String value) {
            // no‑op
        }

        @Override
        public Map<String, String> getCopyOfPropertyMap() {
            return Collections.emptyMap();
        }

        @Override
        public String getName() {
            return "minimal";
        }

        @Override
        public void setName(String name) {
            // no‑op
        }

        @Override
        public long getBirthTime() {
            return System.currentTimeMillis();
        }

        @Override
        public Object getConfigurationLock() {
            return new Object();
        }

        @Override
        public ScheduledExecutorService getScheduledExecutorService() {
            return null;
        }

        @Override
        public ExecutorService getExecutorService() {
            return null;
        }

        @Override
        public ExecutorService getAlternateExecutorService() {
            return null;
        }

        @Override
        public void register(ch.qos.logback.core.spi.LifeCycle component) {
            // no‑op
        }

        @Override
        public void addScheduledFuture(ScheduledFuture<?> scheduledFuture) {
            // no‑op
        }

        @Override
        public ch.qos.logback.core.spi.SequenceNumberGenerator getSequenceNumberGenerator() {
            return null;
        }

        @Override
        public void setSequenceNumberGenerator(ch.qos.logback.core.spi.SequenceNumberGenerator sequenceNumberGenerator) {
            // no‑op
        }

        @Override
        public void addConfigurationEventListener(ch.qos.logback.core.spi.ConfigurationEventListener listener) {
            // no‑op
        }

        @Override
        public void fireConfigurationEvent(ch.qos.logback.core.spi.ConfigurationEvent configurationEvent) {
            // no‑op
        }
    }

    /**
     * Verify that when the hook's context is a {@link ContextBase}, the
     * {@code stop()} method of the context is invoked and the context is
     * transitioned to the stopped state.
     */
    @Test
    public void testStopInvokesContextBaseStop() {
        // Arrange
        ContextBase contextBase = new ContextBase();
        // start the context so that {@code stop()} will have an observable effect
        contextBase.start();
        assertTrue("pre‑condition: ContextBase must be started", contextBase.isStarted());

        TestShutdownHook hook = new TestShutdownHook();
        hook.setContext(contextBase);

        // Act
        hook.invokeStop();

        // Assert
        assertFalse("ContextBase should be stopped after invoking hook.stop()", contextBase.isStarted());

        // The hook should have logged an INFO message; we cannot inspect the exact
        // message without relying on internal StatusManager implementation, but we
        // can assert that a StatusManager instance exists (non‑null) after the call.
        StatusManager sm = hook.getStatusManager();
        assertNotNull("StatusManager should be non‑null after stop()", sm);
    }

    /**
     * Verify that when the hook's context is **not** a {@link ContextBase}
     * (for example a custom {@link MinimalContext}), the {@code stop()} method
     * does **not** throw any exception and simply adds the INFO message.
     */
    @Test
    public void testStopWithNonContextBaseDoesNotFail() {
        // Arrange
        MinimalContext minimalContext = new MinimalContext();
        TestShutdownHook hook = new TestShutdownHook();
        hook.setContext(minimalContext);

        // Act & Assert – the call must complete without throwing
        try {
            hook.invokeStop();
        } catch (Exception e) {
            fail("stop() should not throw when context is not a ContextBase, but got: " + e);
        }

        // Verify that a StatusManager is still present (the INFO message was added)
        assertNotNull("StatusManager should be non‑null even with a MinimalContext", hook.getStatusManager());
    }

    /**
     * Verify that invoking {@code stop()} when the hook has no context set
     * (i.e. {@code getContext()} returns {@code null}) does not result in a
     * {@link NullPointerException}.
     */
    @Test
    public void testStopWithNullContextIsSafe() {
        // Arrange
        TestShutdownHook hook = new TestShutdownHook();
        hook.setContext(null); // explicit, though the default is already null

        // Act & Assert – ensure no exception is thrown
        try {
            hook.invokeStop();
        } catch (Exception e) {
            fail("stop() should handle a null context gracefully, but threw: " + e);
        }

        // StatusManager must still be available
        assertNotNull("StatusManager should be non‑null after stop() with null context", hook.getStatusManager());
    }

    /**
     * Ensure that calling {@code stop()} multiple times is idempotent:
     * the first call stops the {@link ContextBase}, subsequent calls should
     * not cause any unexpected side effects or exceptions.
     */
    @Test
    public void testStopIsIdempotent() {
        // Arrange
        ContextBase contextBase = new ContextBase();
        contextBase.start();
        TestShutdownHook hook = new TestShutdownHook();
        hook.setContext(contextBase);

        // First invocation – should stop the context
        hook.invokeStop();
        assertFalse("ContextBase should be stopped after first invocation", contextBase.isStarted());

        // Second invocation – should be a no‑op and must not throw
        try {
            hook.invokeStop();
        } catch (Exception e) {
            fail("Second invocation of stop() should not throw, but got: " + e);
        }

        // Context remains stopped
        assertFalse("ContextBase should remain stopped after second invocation", contextBase.isStarted());
    }
}
