package ch.qos.logback.core.hook;
import ch.qos.logback.core.status.StatusManager;


import ch.qos.logback.core.Context;
import ch.qos.logback.core.ContextBase;
import org.junit.Test;

import static org.junit.Assert.*;

public class ShutdownHookBaseTest {

    /**
     * Concrete subclass that exposes the protected {@code stop()} method
     * and captures the message passed to {@code addInfo(String)}.
     */
    private static class TestShutdownHook extends ShutdownHookBase {
        private String lastInfoMessage = null;

        @Override
        public void addInfo(String msg) {
            // capture the message for verification
            lastInfoMessage = msg;
            super.addInfo(msg);
        }

        public String getLastInfoMessage() {
            return lastInfoMessage;
        }

        /** expose the protected stop() for the test */
        public void invokeStop() {
            super.stop();
        }

        /** required by {@link ShutdownHook} */
        @Override
        public void run() {
            // no‑op for this test
        }
    }

    /**
     * A very small {@link Context} implementation that is *not* a {@link ContextBase}.
     * It records whether {@code stop()} would have been called (it never will,
     * because {@code ShutdownHookBase.stop()} only calls {@code stop()} on a
     * {@code ContextBase} instance).
     */
    private static class SimpleContext implements Context {
        private boolean stopped = false;

        public boolean isStopped() {
            return stopped;
        }

        // -----------------------------------------------------------------
        // Minimal implementations – the test never invokes these methods,
        // they exist only to satisfy the compiler.
        // -----------------------------------------------------------------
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
        // PropertyContainer (empty in the current API)
    }

    /** 
     * 1️⃣  Verify that {@code stop()} writes the expected info message
     *    even when no context has been associated with the hook.
     */
    @Test
    public void stopWithoutContextWritesInfoMessage() {
        TestShutdownHook hook = new TestShutdownHook();
        // No context is set
        hook.invokeStop();

        assertEquals("Logback context being closed via shutdown hook",
                hook.getLastInfoMessage());
    }

    /** 
     * 2️⃣  When the context is a {@link ContextBase}, {@code stop()} must
     *    invoke {@code ContextBase.stop()} which transitions the context
     *    from started to stopped.
     */
    @Test
    public void stopWithContextBaseStopsContext() {
        TestShutdownHook hook = new TestShutdownHook();
        ContextBase ctx = new ContextBase();
        ctx.start();                         // make sure it is started
        assertTrue("pre‑condition: context must be started", ctx.isStarted());

        hook.setContext(ctx);
        hook.invokeStop();

        assertEquals("Logback context being closed via shutdown hook",
                hook.getLastInfoMessage());
        assertFalse("ContextBase should be stopped after hook execution", ctx.isStarted());
    }

    /** 
     * 3️⃣  If the associated context is *not* a {@link ContextBase},
     *    the hook must not attempt to cast or call {@code stop()} on it.
     *    The test confirms that no exception is thrown and the custom
     *    context remains unchanged.
     */
    @Test
    public void stopWithNonContextBaseDoesNotFailOrStop() {
        TestShutdownHook hook = new TestShutdownHook();
        SimpleContext simpleCtx = new SimpleContext();

        hook.setContext(simpleCtx);
        hook.invokeStop();   // should be a no‑op besides the info message

        assertEquals("Logback context being closed via shutdown hook",
                hook.getLastInfoMessage());
        // the SimpleContext never gets a stop request
        assertFalse("SimpleContext should never be marked as stopped", simpleCtx.isStopped());
    }
}
