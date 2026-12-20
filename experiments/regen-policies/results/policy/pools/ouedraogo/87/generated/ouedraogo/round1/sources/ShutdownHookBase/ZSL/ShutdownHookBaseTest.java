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
 * The tests exercise the protected {@code stop()} method via a concrete
 * subclass defined inside the test class.  The behaviour verified is:
 *
 * <ul>
 *   <li>The method does not throw when the {@link Context} is {@code null}.</li>
 *   <li>If the context is an instance of {@link ContextBase}, its {@code stop()}
 *       method is invoked (the {@code isStarted()} flag becomes {@code false}).</li>
 *   <li>The method safely ignores a context that is not a {@code ContextBase}
 *       (no {@code ClassCastException} is thrown).</li>
 * </ul>
 *
 * No external mocking frameworks are used; real objects are created
 * using the public constructors supplied by the library.
 */
public class ShutdownHookBaseTest {

    /**
     * Minimal concrete implementation of {@link ShutdownHookBase}
     * that exposes the protected {@code stop()} method for testing.
     */
    private static class TestShutdownHook extends ShutdownHookBase {
        /** expose protected stop() */
        void invokeStop() {
            stop();
        }

        /** required by {@link ShutdownHook} – no‑op for the tests */
        @Override
        public void run() {
            // intentionally empty
        }
    }

    /**
     * Verify that {@code stop()} does nothing (and certainly does not
     * throw) when the associated {@link Context} is {@code null}.
     */
    @Test
    public void stopDoesNotThrowWhenContextIsNull() {
        TestShutdownHook hook = new TestShutdownHook();
        // explicitly set a null context
        hook.setContext(null);

        // The call must complete without throwing any exception.
        hook.invokeStop();

        // After invocation the context should still be null.
        assertNull("Context should remain null after stop()", hook.getContext());
    }

    /**
     * When the context is a {@link ContextBase}, {@code stop()} must
     * delegate to {@code ContextBase.stop()} which clears the started flag.
     */
    @Test
    public void stopInvokesContextBaseStop() {
        // Prepare a started ContextBase
        ContextBase context = new ContextBase();
        context.start();               // ContextBase implements LifeCycle; start() sets started flag
        assertTrue("ContextBase should be started before stop()", context.isStarted());

        // Associate the context with the hook
        TestShutdownHook hook = new TestShutdownHook();
        hook.setContext(context);

        // Invoke the protected stop() method
        hook.invokeStop();

        // After stop(), the ContextBase must be stopped.
        assertFalse("ContextBase should be stopped after hook.stop()", context.isStarted());
    }

    /**
     * Ensure that a non‑{@code ContextBase} {@link Context} does not cause
     * a {@code ClassCastException} and that the method simply returns.
     *
     * The test uses a lightweight custom implementation of {@link Context}
     * that provides the minimal contract required for the test.
     */
    @Test
    public void stopSafelyIgnoresNonContextBase() {
        // Minimal Context implementation – only the methods used by
        // ShutdownHookBase are required (none in this case).
        Context nonBaseContext = new Context() {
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
            @Override public void register(LifeCycle component) {}
            @Override public void addScheduledFuture(java.util.concurrent.ScheduledFuture<?> scheduledFuture) {}
            @Override public SequenceNumberGenerator getSequenceNumberGenerator() { return null; }
            @Override public void setSequenceNumberGenerator(SequenceNumberGenerator sequenceNumberGenerator) {}
            @Override public void addConfigurationEventListener(ConfigurationEventListener listener) {}
            @Override public void fireConfigurationEvent(ConfigurationEvent configurationEvent) {}
        };

        TestShutdownHook hook = new TestShutdownHook();
        hook.setContext(nonBaseContext);

        // The call must complete without throwing any exception.
        hook.invokeStop();

        // The context reference should remain unchanged.
        assertSame("Context should be the same instance after stop()", nonBaseContext, hook.getContext());
    }
}
