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
 * Unit tests for {@link ShutdownHookBase}.
 *
 * <p>The class under test is abstract, therefore a simple concrete
 * subclass is defined inside the test file. The tests focus on the
 * protected {@code stop()} method, which is the only behaviour provided
 * by {@code ShutdownHookBase}. The tests verify that:</p>
 *
 * <ul>
 *   <li>The method calls {@code addInfo(String)} – this is exercised indirectly
 *       by ensuring no exception is thrown.</li>
 *   <li>If the associated {@link Context} is an instance of {@link ContextBase},
 *       its {@code stop()} method is invoked.</li>
 *   <li>If the associated {@link Context} is *not* a {@code ContextBase},
 *       the method simply returns without throwing.</li>
 *   <li>The {@code setContext/getContext} contract of the super‑class works.</li>
 * </ul>
 *
 * <p>No external mocking frameworks are used – all collaborators are real
 * concrete classes or minimal hand‑crafted implementations.</p>
 */
public class ShutdownHookBaseTest {

    /**
     * Minimal concrete implementation of {@link ShutdownHookBase}
     * exposing the protected {@code stop()} method for testing.
     */
    private static class TestShutdownHook extends ShutdownHookBase {
        /** expose the protected stop method */
        void invokeStop() {
            super.stop();
        }

        /** required by {@link ShutdownHook} (extends {@link Runnable}) */
        @Override
        public void run() {
            // No‑op for this test
        }
    }

    /**
     * Subclass of {@link ContextBase} that records whether {@code stop()}
     * has been called.
     */
    private static class SpyContextBase extends ContextBase {
        private boolean stopped = false;

        @Override
        public void stop() {
            stopped = true;
            super.stop(); // keep the original lifecycle behaviour
        }

        boolean isStopped() {
            return stopped;
        }
    }

    /**
     * Very small {@link Context} implementation that is *not* a
     * {@link ContextBase}. All methods return harmless defaults.
     */
    private static class SimpleContext implements Context {

        @Override public StatusManager getStatusManager() { return null; }
        @Override public Object getObject(String key) { return null; }
        @Override public void putObject(String key, Object value) { }
        @Override public String getProperty(String key) { return null; }
        @Override public void putProperty(String key, String value) { }
        @Override public java.util.Map<String, String> getCopyOfPropertyMap() { return java.util.Collections.emptyMap(); }
        @Override public String getName() { return "SimpleContext"; }
        @Override public void setName(String name) { }
        @Override public long getBirthTime() { return System.currentTimeMillis(); }
        @Override public java.util.concurrent.locks.ReentrantLock getConfigurationLock() { return new java.util.concurrent.locks.ReentrantLock(); }
        @Override public java.util.concurrent.ScheduledExecutorService getScheduledExecutorService() { return null; }
        @Override public java.util.concurrent.ExecutorService getExecutorService() { return null; }
        @Override public java.util.concurrent.ExecutorService getAlternateExecutorService() { return null; }
        @Override public void register(LifeCycle component) { }
        @Override public void addScheduledFuture(java.util.concurrent.ScheduledFuture<?> scheduledFuture) { }
        @Override public SequenceNumberGenerator getSequenceNumberGenerator() { return null; }
        @Override public void setSequenceNumberGenerator(SequenceNumberGenerator sequenceNumberGenerator) { }
        @Override public void addConfigurationEventListener(ConfigurationEventListener listener) { }
        @Override public void removeConfigurationEventListener(ConfigurationEventListener listener) { }
        @Override public void fireConfigurationEvent(ConfigurationEvent configurationEvent) { }
        @Override public void putProperty(String key, String value) { }
        @Override public void putObject(String key, Object value) { }
    }

    /** --------------------------------------------------------------------- **/
    /** Test that {@code stop()} delegates to {@link ContextBase#stop()}   **/
    /** --------------------------------------------------------------------- **/
    @Test
    public void testStopInvokesContextBaseStop() {
        // Arrange
        SpyContextBase spyContext = new SpyContextBase();
        TestShutdownHook hook = new TestShutdownHook();
        hook.setContext(spyContext);

        // Act
        hook.invokeStop();

        // Assert
        assertTrue("ContextBase.stop() should have been called", spyContext.isStopped());
    }

    /** --------------------------------------------------------------------- **/
    /** Test that {@code stop()} does *not* fail when the context is not a   **/
    /** {@link ContextBase}.                                               **/
    /** --------------------------------------------------------------------- **/
    @Test
    public void testStopWithNonContextBaseDoesNotThrow() {
        // Arrange
        SimpleContext simpleContext = new SimpleContext();
        TestShutdownHook hook = new TestShutdownHook();
        hook.setContext(simpleContext);

        // Act & Assert – no exception should be thrown
        try {
            hook.invokeStop();
        } catch (Exception e) {
            fail("stop() should not throw when context is not a ContextBase, but got: " + e);
        }
    }

    /** --------------------------------------------------------------------- **/
    /** Verify that the inherited ContextAware contract works correctly.   **/
    /** --------------------------------------------------------------------- **/
    @Test
    public void testSetAndGetContext() {
        // Arrange
        ContextBase ctx = new ContextBase();
        TestShutdownHook hook = new TestShutdownHook();

        // Act
        hook.setContext(ctx);
        Context retrieved = hook.getContext();

        // Assert
        assertSame("The context returned by getContext() must be the one set earlier", ctx, retrieved);
    }

    /** --------------------------------------------------------------------- **/
    /** Ensure that the protected {@code stop()} method can be called even   **/
    /** when no context has been set (i.e., the default {@code null} context).**/
    /** --------------------------------------------------------------------- **/
    @Test
    public void testStopWithNullContextDoesNotThrow() {
        // Arrange
        TestShutdownHook hook = new TestShutdownHook(); // context defaults to null

        // Act & Assert – should not raise NullPointerException
        try {
            hook.invokeStop();
        } catch (Exception e) {
            fail("stop() with null context should not throw, but got: " + e);
        }
    }
}
