// ###Test START##
package ch.qos.logback.core.hook;
import ch.qos.logback.core.status.StatusManager;


import ch.qos.logback.core.Context;
import ch.qos.logback.core.ContextBase;
import org.junit.Test;
import static org.junit.Assert.*;

public class ShutdownHookBaseTest {

    /**
     * Minimal concrete implementation of the abstract class.
     * The {@code run()} method simply forwards to the protected {@code stop()}.
     */
    private static class TestHook extends ShutdownHookBase implements Runnable {
        @Override
        public void run() {
            // expose the protected stop() for the test
            stop();
        }

        /** Helper to call stop() directly (used by some tests). */
        void invokeStop() {
            stop();
        }
    }

    /** Helper that creates a fresh TestHook with a fresh ContextBase. */
    private TestHook createHookWithContext() {
        TestHook hook = new TestHook();
        ContextBase ctx = new ContextBase();
        ctx.start();                 // make the context started so we can observe stop()
        hook.setContext(ctx);
        return hook;
    }

    /* --------------------------------------------------------------
     * 1. Constructor & basic inheritance test
     * -------------------------------------------------------------- */
    @Test
    public void testConstructorCreatesInstance() {
        TestHook hook = new TestHook();
        assertNotNull("Hook instance should be created", hook);
    }

    /* --------------------------------------------------------------
     * 2. setContext / getContext basic contract
     * -------------------------------------------------------------- */
    @Test
    public void testSetAndGetContext() {
        TestHook hook = new TestHook();
        ContextBase ctx = new ContextBase();
        hook.setContext(ctx);
        assertSame("The context returned by getContext() must be the one set", ctx, hook.getContext());
    }

    /* --------------------------------------------------------------
     * 3. stop() with a proper ContextBase – should stop the context
     * -------------------------------------------------------------- */
    @Test
    public void testStopStopsContextBase() {
        TestHook hook = createHookWithContext();
        ContextBase ctx = (ContextBase) hook.getContext();

        assertTrue("Context must be started before stop()", ctx.isStarted());

        // invoke the protected stop() via the public helper
        hook.invokeStop();

        assertFalse("After stop() the ContextBase must be stopped", ctx.isStarted());
    }

    /* --------------------------------------------------------------
     * 4. run() delegates to stop() – same effect as test 3
     * -------------------------------------------------------------- */
    @Test
    public void testRunDelegatesToStop() {
        TestHook hook = createHookWithContext();
        ContextBase ctx = (ContextBase) hook.getContext();

        hook.run();   // calls stop() internally

        assertFalse("Context must be stopped after run()", ctx.isStarted());
    }

    /* --------------------------------------------------------------
     * 5. stop() when no context has been set (null) – must not NPE
     * -------------------------------------------------------------- */
    @Test
    public void testStopWithNullContextDoesNotThrow() {
        TestHook hook = new TestHook();   // no context set -> getContext() returns null

        // The method should simply return without throwing any exception.
        // If an exception is thrown the test will fail automatically.
        hook.invokeStop();
    }

    /* --------------------------------------------------------------
     * 6. stop() called multiple times – must be safe / idempotent
     * -------------------------------------------------------------- */
    @Test
    public void testMultipleStopsAreIdempotent() {
        TestHook hook = createHookWithContext();
        ContextBase ctx = (ContextBase) hook.getContext();

        // first stop – stops the context
        hook.invokeStop();
        assertFalse("Context should be stopped after first stop()", ctx.isStarted());

        // second stop – must not throw and context stays stopped
        hook.invokeStop();
        assertFalse("Context must stay stopped after second stop()", ctx.isStarted());
    }

    /* --------------------------------------------------------------
     * 7. stop() when the attached context is NOT a ContextBase
     *    (uses a tiny stub implementation of Context)
     * -------------------------------------------------------------- */
    @Test
    public void testStopWithNonContextBaseDoesNothing() {
        TestHook hook = new TestHook();

        // Minimal stub that implements Context but is NOT a ContextBase.
        Context stubContext = new Context() {
            @Override public StatusManager getStatusManager() { return null; }
            @Override public Object getObject(String key) { return null; }
            @Override public void putObject(String key, Object value) {}
            @Override public String getProperty(String key) { return null; }
            @Override public void putProperty(String key, String value) {}
            @Override public java.util.Map<String,String> getCopyOfPropertyMap() { return null; }
            @Override public String getName() { return null; }
            @Override public void setName(String name) {}
            @Override public long getBirthTime() { return 0L; }
            @Override public java.util.concurrent.locks.ReentrantLock getConfigurationLock() { return new java.util.concurrent.locks.ReentrantLock(); }
            @Override public java.util.concurrent.ScheduledExecutorService getScheduledExecutorService() { return null; }
            @Override public java.util.concurrent.ExecutorService getExecutorService() { return null; }
            @Override public java.util.concurrent.ExecutorService getAlternateExecutorService() { return null; }
            @Override public void register(ch.qos.logback.core.spi.LifeCycle component) {}
            @Override public void addScheduledFuture(java.util.concurrent.ScheduledFuture<?> scheduledFuture) {}
            @Override public ch.qos.logback.core.spi.SequenceNumberGenerator getSequenceNumberGenerator() { return null; }
            @Override public void setSequenceNumberGenerator(ch.qos.logback.core.spi.SequenceNumberGenerator sequenceNumberGenerator) {}
            @Override public void addConfigurationEventListener(ch.qos.logback.core.spi.ConfigurationEventListener listener) {}
            @Override public void fireConfigurationEvent(ch.qos.logback.core.spi.ConfigurationEvent configurationEvent) {}
        };

        hook.setContext(stubContext);

        // The call must complete without ClassCastException or any other exception.
        hook.invokeStop();
    }

    /* --------------------------------------------------------------
     * 8. addInfo does not throw (basic sanity check)
     * -------------------------------------------------------------- */
    @Test
    public void testAddInfoDoesNotThrow() {
        TestHook hook = new TestHook();
        // The method simply forwards to the underlying StatusManager;
        // we only verify that calling it does not raise an exception.
        hook.addInfo("testing addInfo");
    }
}
// ###Test END##
