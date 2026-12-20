package ch.qos.logback.core.hook;
import ch.qos.logback.core.spi.ConfigurationEvent;
import ch.qos.logback.core.spi.ConfigurationEventListener;
import ch.qos.logback.core.spi.LifeCycle;
import ch.qos.logback.core.spi.SequenceNumberGenerator;
import ch.qos.logback.core.status.StatusManager;


import ch.qos.logback.core.Context;
import ch.qos.logback.core.ContextBase;
import org.junit.Test;
import static org.junit.Assert.*;

/**
 * Comprehensive JUnit‑4 test suite for {@link ShutdownHookBase}.
 *
 * The suite covers:
 * <ul>
 *   <li>Normal behaviour when the attached {@link Context} is a {@link ContextBase}
 *       (the context must be stopped).</li>
 *   <li>Behaviour when the attached {@link Context} is *not* a {@link ContextBase}
 *       (the method must simply return without throwing).</li>
 *   <li>Behaviour when no context has been set (null context).</li>
 *   <li>Verification that the protected {@code stop()} method can be invoked
 *       safely from a concrete subclass.</li>
 * </ul>
 *
 * No external mocking framework is used – all objects are real instances
 * constructed from the public APIs supplied in the problem statement.
 */
public class ShutdownHookBaseTest {

    /**
     * Minimal concrete implementation of the abstract {@link ShutdownHookBase}
     * that makes the protected {@code stop()} method accessible for tests.
     */
    private static class TestShutdownHook extends ShutdownHookBase {
        @Override
        public void run() {
            // No‑op – not needed for the tests.
        }

        /** Exposes the protected {@code stop()} method for testing. */
        public void invokeStop() {
            super.stop();
        }
    }

    /**
     * A dummy {@link Context} implementation that does **not** extend
     * {@link ContextBase}. All methods return neutral values; the only
     * requirement is to satisfy the interface contract so that the
     * {@code instanceof ContextBase} check evaluates to {@code false}.
     */
    private static class DummyContext implements Context {

        @Override public StatusManager getStatusManager() { return null; }
        @Override public Object getObject(String key) { return null; }
        @Override public void putObject(String key, Object value) { }
        @Override public String getProperty(String key) { return null; }
        @Override public void putProperty(String key, String value) { }
        @Override public java.util.Map<String, String> getCopyOfPropertyMap() { return java.util.Collections.emptyMap(); }
        @Override public String getName() { return null; }
        @Override public void setName(String name) { }
        @Override public long getBirthTime() { return 0L; }
        @Override public Object getConfigurationLock() { return new Object(); }
        @Override public java.util.concurrent.ScheduledExecutorService getScheduledExecutorService() { return null; }
        @Override public java.util.concurrent.ExecutorService getExecutorService() { return null; }
        @Override public java.util.concurrent.ExecutorService getAlternateExecutorService() { return null; }
        @Override public void register(LifeCycle component) { }
        @Override public void addScheduledFuture(java.util.concurrent.ScheduledFuture<?> scheduledFuture) { }
        @Override public SequenceNumberGenerator getSequenceNumberGenerator() { return null; }
        @Override public void setSequenceNumberGenerator(SequenceNumberGenerator sequenceNumberGenerator) { }
        @Override public void addConfigurationEventListener(ConfigurationEventListener listener) { }
        @Override public void fireConfigurationEvent(ConfigurationEvent configurationEvent) { }
    }

    /**
     * Test that {@code stop()} stops a {@link ContextBase} attached to the hook.
     * <p>
     * Steps:
     * <ol>
     *   <li>Create a {@link ContextBase} and start it (so {@code isStarted()} returns {@code true}).</li>
     *   <li>Attach the context to a concrete {@link TestShutdownHook} instance.</li>
     *   <li>Invoke {@code invokeStop()}.</li>
     *   <li>Assert that the context has been stopped.</li>
     * </ol>
     * </p>
     */
    @Test
    public void stop_WithContextBase_StopsTheContext() {
        // Arrange
        ContextBase context = new ContextBase();
        context.start();                     // make sure it is started
        assertTrue("pre‑condition: context must be started", context.isStarted());

        TestShutdownHook hook = new TestShutdownHook();
        hook.setContext(context);            // attach the ContextBase

        // Act
        hook.invokeStop();

        // Assert
        assertFalse("ContextBase should have been stopped by stop()", context.isStarted());
    }

    /**
     * Test that {@code stop()} does **not** throw nor attempt to stop when the
     * attached context does not extend {@link ContextBase}.
     * <p>
     * The dummy context implements {@link Context} but is a plain Java object,
     * therefore the {@code instanceof ContextBase} check evaluates to {@code false}.
     * The method should simply return without side effects.
     * </p>
     */
    @Test
    public void stop_WithNonContextBase_DoesNothing() {
        // Arrange
        DummyContext dummy = new DummyContext();

        TestShutdownHook hook = new TestShutdownHook();
        hook.setContext(dummy);               // attach a non‑ContextBase context

        // Act & Assert – the call must not throw any exception.
        try {
            hook.invokeStop();
        } catch (Exception e) {
            fail("stop() should not throw when context is not a ContextBase, but got: " + e);
        }
        // No further state to verify; the absence of an exception is the success criterion.
    }

    /**
     * Test that {@code stop()} safely handles a {@code null} context.
     * The method contains an {@code instanceof} check which is safe for {@code null},
     * therefore no {@link NullPointerException} should be thrown.
     */
    @Test
    public void stop_WithNullContext_DoesNothing() {
        // Arrange
        TestShutdownHook hook = new TestShutdownHook(); // no context is set (null)

        // Act & Assert – should complete without exception.
        try {
            hook.invokeStop();
        } catch (Exception e) {
            fail("stop() should tolerate a null context, but threw: " + e);
        }
    }
}
