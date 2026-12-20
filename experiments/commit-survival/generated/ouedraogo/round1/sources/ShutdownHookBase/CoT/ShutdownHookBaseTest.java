package ch.qos.logback.core.hook;
import ch.qos.logback.core.spi.ConfigurationEvent;
import ch.qos.logback.core.spi.ConfigurationEventListener;
import ch.qos.logback.core.spi.LifeCycle;
import ch.qos.logback.core.spi.SequenceNumberGenerator;


import ch.qos.logback.core.Context;
import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.CoreConstants;
import ch.qos.logback.core.spi.ContextAwareBase;
import ch.qos.logback.core.spi.ContextAware;
import ch.qos.logback.core.status.StatusManager;
import ch.qos.logback.core.status.Status;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.Collections;
import java.util.Map;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.ScheduledFuture;

/**
 * Unit tests for {@link ShutdownHookBase}.
 *
 * The tests cover:
 * <ul>
 *   <li>All public methods (including inherited ones) – basic invocation tests.</li>
 *   <li>Protected {@code stop()} method – normal behaviour, null context, and non‑ContextBase context.</li>
 *   <li>Edge‑case handling such as a {@code null} context or a context that does not extend {@link ContextBase}.</li>
 * </ul>
 *
 * The test class creates a concrete subclass of {@link ShutdownHookBase}
 * (named {@code TestShutdownHook}) so that the protected {@code stop()}
 * method can be exercised.
 */
public class ShutdownHookBaseTest {

    /**
     * Concrete subclass used only for testing. It exposes the protected
     * {@code stop()} method via a public wrapper and provides a no‑op
     * {@code run()} implementation required by {@link ShutdownHook}.
     */
    private static class TestShutdownHook extends ShutdownHookBase {
        @Override
        public void run() {
            // no‑op for testing
        }

        /** Expose the protected stop() method for testing. */
        public void invokeStop() {
            super.stop();
        }
    }

    /**
     * Minimal {@link Context} implementation that does NOT extend
     * {@link ContextBase}. All methods return harmless default values.
     * This is used to verify that {@code stop()} safely ignores a
     * non‑ContextBase context.
     */
    private static class DummyContext implements Context {

        @Override public StatusManager getStatusManager() { return null; }
        @Override public Object getObject(String key) { return null; }
        @Override public void putObject(String key, Object value) { }
        @Override public String getProperty(String key) { return null; }
        @Override public void putProperty(String key, String value) { }
        @Override public Map<String, String> getCopyOfPropertyMap() { return Collections.emptyMap(); }
        @Override public String getName() { return "dummy"; }
        @Override public void setName(String name) { }
        @Override public long getBirthTime() { return 0L; }
        @Override public Object getConfigurationLock() { return new Object(); }
        @Override public ScheduledExecutorService getScheduledExecutorService() { return null; }
        @Override public ExecutorService getExecutorService() { return null; }
        @Override public ExecutorService getAlternateExecutorService() { return null; }
        @Override public void register(LifeCycle component) { }
        @Override public void addScheduledFuture(ScheduledFuture<?> scheduledFuture) { }
        @Override public SequenceNumberGenerator getSequenceNumberGenerator() { return null; }
        @Override public void setSequenceNumberGenerator(SequenceNumberGenerator sequenceNumberGenerator) { }
        @Override public void addConfigurationEventListener(ConfigurationEventListener listener) { }
        @Override public void fireConfigurationEvent(ConfigurationEvent configurationEvent) { }
    }

    // -----------------------------------------------------------------------
    //  PUBLIC API LIST (inherited + declared)
    // -----------------------------------------------------------------------
    //
    // From ContextAwareBase (public):
    //   void setContext(Context context)
    //   Context getContext()
    //   StatusManager getStatusManager()
    //   void addStatus(Status status)
    //   void addInfo(String msg)
    //   void addInfo(String msg, Throwable ex)
    //   void addWarn(String msg)
    //   void addWarn(String msg, Throwable ex)
    //   void addError(String msg)
    //   void addError(String msg, Throwable ex)
    //
    // From ShutdownHook (public):
    //   void run()
    //
    // Declared in ShutdownHookBase:
    //   protected void stop()
    //
    // -----------------------------------------------------------------------

    // -----------------------------------------------------------------------
    //  BASIC FUNCTIONALITY TESTS FOR PUBLIC METHODS
    // -----------------------------------------------------------------------

    @Test
    public void testSetAndGetContext() {
        TestShutdownHook hook = new TestShutdownHook();
        ContextBase ctx = new ContextBase();
        hook.setContext(ctx);
        assertSame("The context returned by getContext() should be the one that was set.",
                ctx, hook.getContext());
    }

    @Test
    public void testAddInfoDoesNotThrow() {
        TestShutdownHook hook = new TestShutdownHook();
        // No context is required for this call – we only verify that no
        // exception bubbles up.
        hook.addInfo("testAddInfoDoesNotThrow");
    }

    @Test
    public void testAddWarnDoesNotThrow() {
        TestShutdownHook hook = new TestShutdownHook();
        hook.addWarn("testAddWarnDoesNotThrow");
    }

    @Test
    public void testAddErrorDoesNotThrow() {
        TestShutdownHook hook = new TestShutdownHook();
        hook.addError("testAddErrorDoesNotThrow");
    }

    @Test
    public void testRunIsImplemented() {
        TestShutdownHook hook = new TestShutdownHook();
        // The concrete subclass provides a no‑op implementation; the test
        // simply ensures that invoking run() does not throw.
        hook.run();
    }

    // -----------------------------------------------------------------------
    //  TESTS FOR PROTECTED stop() METHOD
    // -----------------------------------------------------------------------

    @Test
    public void testStopWithContextBaseStopsContext() {
        TestShutdownHook hook = new TestShutdownHook();
        ContextBase ctx = new ContextBase();
        // Start the context so that stop() will have an observable effect.
        ctx.start();
        assertTrue("ContextBase should be started before invoking stop().", ctx.isStarted());

        hook.setContext(ctx);
        hook.invokeStop();

        assertFalse("After invoking stop(), the ContextBase should be stopped.", ctx.isStarted());
    }

    @Test
    public void testStopWhenContextIsNullDoesNotThrow() {
        TestShutdownHook hook = new TestShutdownHook();
        // Do NOT set a context – getContext() will return null.
        // The method should handle this gracefully.
        hook.invokeStop(); // should not raise NullPointerException
    }

    @Test
    public void testStopWithNonContextBaseDoesNotThrow() {
        TestShutdownHook hook = new TestShutdownHook();
        DummyContext dummy = new DummyContext();
        hook.setContext(dummy);
        // The stop() method should simply skip the instanceof block
        // and complete without throwing.
        hook.invokeStop();
    }

    // -----------------------------------------------------------------------
    //  EDGE‑CASE / EXCEPTION SCENARIOS
    // -----------------------------------------------------------------------

    @Test
    public void testAddInfoWithThrowableDoesNotThrow() {
        TestShutdownHook hook = new TestShutdownHook();
        RuntimeException ex = new RuntimeException("sample");
        // Verify that the overloaded method accepts a throwable.
        hook.addInfo("message with exception", ex);
    }

    @Test
    public void testAddWarnWithThrowableDoesNotThrow() {
        TestShutdownHook hook = new TestShutdownHook();
        IllegalArgumentException ex = new IllegalArgumentException("bad arg");
        hook.addWarn("warn with exception", ex);
    }

    @Test
    public void testAddErrorWithThrowableDoesNotThrow() {
        TestShutdownHook hook = new TestShutdownHook();
        IllegalStateException ex = new IllegalStateException("illegal state");
        hook.addError("error with exception", ex);
    }
}
