**Public methods of `ShutdownHookBase`**

| Access | Return type | Method signature |
|--------|-------------|------------------|
| `public` | `ShutdownHookBase()` | `ShutdownHookBase()` |
| (inherited from `ShutdownHook` / `Runnable`) | `void` | `run()` *(abstract, not implemented in this class)* |
| (inherited from `ContextAware`) | `void` | `setContext(Context context)` |
| (inherited from `ContextAware`) | `Context` | `getContext()` |
| (inherited from `ContextAware`) | `void` | `addStatus(Status status)` |
| (inherited from `ContextAware`) | `void` | `addInfo(String msg)` |
| (inherited from `ContextAware`) | `void` | `addInfo(String msg, Throwable ex)` |
| (inherited from `ContextAware`) | `void` | `addWarn(String msg)` |
| (inherited from `ContextAware`) | `void` | `addWarn(String msg, Throwable ex)` |
| (inherited from `ContextAware`) | `void` | `addError(String msg)` |
| (inherited from `ContextAware`) | `void` | `addError(String msg, Throwable ex)` |

*Note*: `ShutdownHookBase` defines a **protected** method `void stop()` which is the core logic to be tested via a concrete subclass.

---

**JUnit 4 Test Cases for `ShutdownHookBase`**

package ch.qos.logback.core.hook;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.spi.ContextAwareBase;
import ch.qos.logback.core.status.StatusManager;
import org.junit.Test;

import static org.junit.Assert.*;

/**
 * Comprehensive tests for {@link ShutdownHookBase}.
 *
 * The tests cover:
 * 1. Construction of the abstract base class via a concrete test subclass.
 * 2. Normal behaviour of {@code stop()} when a {@link ContextBase} is attached.
 * 3. Behaviour when a non‑{@link ContextBase} {@link Context} implementation is attached.
 * 4. Behaviour when no context (null) is attached.
 * 5. Idempotency of {@code stop()} on an already stopped {@link ContextBase}.
 *
 * All tests are written with JUnit 4 and avoid any external mocking frameworks,
 * using only real objects provided by the Logback core API.
 */
public class ShutdownHookBaseTest {

    /**
     * Minimal concrete subclass that exposes the protected {@code stop()} method.
     */
    private static class TestShutdownHook extends ShutdownHookBase {
        /** expose protected stop() */
        void invokeStop() {
            super.stop();
        }
    }

    /**
     * A very small {@link Context} implementation that is *not* a {@link ContextBase}.
     * Only the methods required for the test are implemented; the rest throw
     * {@link UnsupportedOperationException}.
     */
    private static class DummyContext implements Context {

        private StatusManager statusManager = new StatusManager() {
            // Use the default no‑op implementation; all methods are optional for this test.
        };

        @Override public StatusManager getStatusManager() { return statusManager; }
        @Override public Object getObject(String key) { return null; }
        @Override public void putObject(String key, Object value) { /* no‑op */ }
        @Override public String getProperty(String key) { return null; }
        @Override public void putProperty(String key, String value) { /* no‑op */ }
        @Override public java.util.Map<String, String> getCopyOfPropertyMap() { return java.util.Collections.emptyMap(); }
        @Override public String getName() { return "DummyContext"; }
        @Override public void setName(String name) { /* no‑op */ }
        @Override public long getBirthTime() { return System.currentTimeMillis(); }
        @Override public java.util.concurrent.locks.ReentrantLock getConfigurationLock() { return new java.util.concurrent.locks.ReentrantLock(); }
        @Override public java.util.concurrent.ScheduledExecutorService getScheduledExecutorService() { return null; }
        @Override public java.util.concurrent.ExecutorService getExecutorService() { return null; }
        @Override public java.util.concurrent.ExecutorService getAlternateExecutorService() { return null; }
        @Override public void register(ch.qos.logback.core.spi.LifeCycle component) { /* no‑op */ }
        @Override public void addScheduledFuture(java.util.concurrent.ScheduledFuture<?> scheduledFuture) { /* no‑op */ }
        @Override public ch.qos.logback.core.spi.SequenceNumberGenerator getSequenceNumberGenerator() { return null; }
        @Override public void setSequenceNumberGenerator(ch.qos.logback.core.spi.SequenceNumberGenerator sequenceNumberGenerator) { /* no‑op */ }
        @Override public void addConfigurationEventListener(ch.qos.logback.core.spi.ConfigurationEventListener listener) { /* no‑op */ }
        @Override public void removeConfigurationEventListener(ch.qos.logback.core.spi.ConfigurationEventListener listener) { /* no‑op */ }
        @Override public void fireConfigurationEvent(ch.qos.logback.core.spi.ConfigurationEvent configurationEvent) { /* no‑op */ }
        // The remaining default methods from PropertyContainer are not needed for these tests.
    }

    /* --------------------------------------------------------------------- */
    /* 1. Constructor test                                                    */
    /* --------------------------------------------------------------------- */
    @Test
    public void testConstructorCreatesInstance() {
        TestShutdownHook hook = new TestShutdownHook();
        assertNotNull("ShutdownHook instance should be created", hook);
    }

    /* --------------------------------------------------------------------- */
    /* 2. stop() with a ContextBase – should stop the context                */
    /* --------------------------------------------------------------------- */
    @Test
    public void testStopWithContextBaseStopsContext() {
        // Prepare a started ContextBase
        ContextBase ctx = new ContextBase();
        ctx.start();               // puts the context into the STARTED state
        assertTrue("ContextBase should be started before stop()", ctx.isStarted());

        // Attach the context to the hook
        TestShutdownHook hook = new TestShutdownHook();
        hook.setContext(ctx);

        // Invoke the protected stop() through the test subclass
        hook.invokeStop();

        // Verify that the context has been stopped
        assertFalse("ContextBase should be stopped after hook.stop()", ctx.isStarted());
    }

    /* --------------------------------------------------------------------- */
    /* 3. stop() with a non‑ContextBase implementation – no exception       */
    /* --------------------------------------------------------------------- */
    @Test
    public void testStopWithNonContextBaseDoesNotThrow() {
        DummyContext dummy = new DummyContext();

        TestShutdownHook hook = new TestShutdownHook();
        hook.setContext(dummy);

        // The call must complete without throwing any RuntimeException
        try {
            hook.invokeStop();
        } catch (Exception e) {
            fail("stop() should not throw when context is not a ContextBase, but threw: " + e);
        }
    }

    /* --------------------------------------------------------------------- */
    /* 4. stop() when no context is set – should be a no‑op                  */
    /* --------------------------------------------------------------------- */
    @Test
    public void testStopWithNullContextDoesNotThrow() {
        TestShutdownHook hook = new TestShutdownHook();
        // No context is set; getContext() will return null

        try {
            hook.invokeStop();
        } catch (Exception e) {
            fail("stop() should handle null context gracefully, but threw: " + e);
        }
    }

    /* --------------------------------------------------------------------- */
    /* 5. Idempotent stop() on an already stopped ContextBase                */
    /* --------------------------------------------------------------------- */
    @Test
    public void testStopIdempotentWhenContextAlreadyStopped() {
        ContextBase ctx = new ContextBase();
        ctx.start();
        ctx.stop();                // bring the context to the STOPPED state
        assertFalse("ContextBase should be stopped before invoking hook.stop()", ctx.isStarted());

        TestShutdownHook hook = new TestShutdownHook();
        hook.setContext(ctx);

        // Second stop should not cause an exception and the state stays stopped
        hook.invokeStop();
        assertFalse("ContextBase should remain stopped after a second stop()", ctx.isStarted());
    }
}

