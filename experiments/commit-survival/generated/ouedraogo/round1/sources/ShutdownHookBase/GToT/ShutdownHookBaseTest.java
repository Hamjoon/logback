package ch.qos.logback.core.hook;
import ch.qos.logback.core.status.StatusManager;


import ch.qos.logback.core.Context;
import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.spi.LifeCycle;
import ch.qos.logback.core.spi.SequenceNumberGenerator;
import ch.qos.logback.core.spi.ConfigurationEventListener;
import ch.qos.logback.core.spi.ConfigurationEvent;
import org.junit.Test;

import java.util.Collections;
import java.util.Map;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.ScheduledFuture;

import static org.junit.Assert.*;

/**
 * Comprehensive JUnit‑4 test suite for {@link ShutdownHookBase}.
 *
 * <p>The tests cover:
 * <ul>
 *   <li>Public API extraction (constructor only – the class is abstract).</li>
 *   <li>Basic functionality of the protected {@code stop()} method via a concrete test subclass.</li>
 *   <li>Edge‑case handling:
 *       <ul>
 *         <li>When the associated {@link Context} is {@code null}.</li>
 *         <li>When the associated {@link Context} is not an instance of {@link ContextBase}.</li>
 *       </ul>
 *   </li>
 * </ul>
 *
 * <p>No mocking frameworks are used; all objects are real instances constructed from the
 * public APIs supplied in the prompt.</p>
 */
public class ShutdownHookBaseTest {

    /**
     * Concrete subclass that makes the protected {@code stop()} method accessible for testing.
     */
    private static class TestShutdownHook extends ShutdownHookBase {
        @Override
        public void run() {
            // No‑op implementation – required because {@link ShutdownHookBase} is abstract.
        }

        /** Expose the protected {@code stop()} method for the test suite. */
        public void invokeStop() {
            super.stop();
        }
    }

    /**
     * Minimal {@link Context} implementation that is **not** a {@link ContextBase}.
     * All methods return benign defaults; the class exists solely to exercise the
     * {@code instanceof ContextBase} check inside {@link ShutdownHookBase#stop()}.
     */
    private static class DummyContext implements Context {

        @Override public StatusManager getStatusManager() { return null; }
        @Override public Object getObject(String key) { return null; }
        @Override public void putObject(String key, Object value) {}
        @Override public String getProperty(String key) { return null; }
        @Override public void putProperty(String key, String value) {}
        @Override public Map<String, String> getCopyOfPropertyMap() { return Collections.emptyMap(); }
        @Override public String getName() { return null; }
        @Override public void setName(String name) {}
        @Override public long getBirthTime() { return 0L; }
        @Override public Object getConfigurationLock() { return new Object(); }
        @Override public ScheduledExecutorService getScheduledExecutorService() { return null; }
        @Override public ExecutorService getExecutorService() { return null; }
        @Override public ExecutorService getAlternateExecutorService() { return null; }
        @Override public void register(LifeCycle component) {}
        @Override public void addScheduledFuture(ScheduledFuture<?> scheduledFuture) {}
        @Override public SequenceNumberGenerator getSequenceNumberGenerator() { return null; }
        @Override public void setSequenceNumberGenerator(SequenceNumberGenerator sequenceNumberGenerator) {}
        @Override public void addConfigurationEventListener(ConfigurationEventListener listener) {}
        @Override public void fireConfigurationEvent(ConfigurationEvent configurationEvent) {}
    }

    /**
     * Test that {@code stop()} logs an informational message and delegates to
     * {@link ContextBase#stop()} when the attached context is a {@link ContextBase}
     * instance.
     */
    @Test
    public void testStopInvokesContextBaseStop() {
        // Arrange
        TestShutdownHook hook = new TestShutdownHook();
        ContextBase ctx = new ContextBase();
        ctx.setName("test-context");
        ctx.start();                     // bring the context into the STARTED state
        assertTrue("Pre‑condition: context must be started", ctx.isStarted());

        hook.setContext(ctx);

        // Act
        hook.invokeStop();

        // Assert
        assertFalse("Context should be stopped after invoking stop()", ctx.isStarted());
        // The informational message is added via ContextAwareBase.addInfo().
        // ContextBase forwards status messages to its StatusManager; we only verify that
        // no exception was thrown and the state change occurred.
    }

    /**
     * Verify that invoking {@code stop()} with a {@code null} context does **not**
     * throw a {@link NullPointerException} and simply returns.
     */
    @Test
    public void testStopWithNullContextDoesNotThrow() {
        // Arrange
        TestShutdownHook hook = new TestShutdownHook();
        hook.setContext(null);

        // Act & Assert – no exception should be thrown.
        hook.invokeStop();
    }

    /**
     * Verify that invoking {@code stop()} when the attached context is **not**
     * an instance of {@link ContextBase} does not attempt to call {@code stop()}
     * on it and does not throw.
     */
    @Test
    public void testStopWithNonContextBaseDoesNothing() {
        // Arrange
        TestShutdownHook hook = new TestShutdownHook();
        DummyContext dummy = new DummyContext();
        hook.setContext(dummy);

        // Act & Assert – the method should complete silently.
        hook.invokeStop();
    }
}
