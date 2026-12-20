package ch.qos.logback.core.hook;
import ch.qos.logback.core.status.StatusManager;


import ch.qos.logback.core.Context;
import ch.qos.logback.core.ContextBase;
import org.junit.Test;

import java.util.ArrayList;
import java.util.List;

import static org.junit.Assert.*;

public class ShutdownHookBaseTest {

    /**
     * Concrete test subclass that exposes the protected {@code stop()} method
     * and captures the informational messages passed to {@code addInfo(String)}.
     */
    private static class TestShutdownHook extends ShutdownHookBase {
        private final List<String> infoMessages = new ArrayList<>();

        /** expose the protected {@code stop()} for the test */
        void invokeStop() {
            super.stop();
        }

        @Override
        public void addInfo(String msg) {
            // capture the message before delegating to the real implementation
            infoMessages.add(msg);
            super.addInfo(msg);
        }

        List<String> getInfoMessages() {
            return infoMessages;
        }
    }

    /**
     * Verify that {@code stop()} adds the expected informational message
     * and stops a {@link ContextBase} instance.
     */
    @Test
    public void testStopStopsContextBaseAndLogsInfo() {
        // create and start a real ContextBase
        ContextBase context = new ContextBase();
        context.start();
        assertTrue("Context should be started before stop()", context.isStarted());

        // instantiate the concrete test hook and associate the context
        TestShutdownHook hook = new TestShutdownHook();
        hook.setContext(context);

        // invoke the protected stop() method
        hook.invokeStop();

        // 1) the informational message must have been recorded
        List<String> infos = hook.getInfoMessages();
        assertEquals("Exactly one info message must be recorded", 1, infos.size());
        assertEquals("Logback context being closed via shutdown hook", infos.get(0));

        // 2) the context must now be stopped
        assertFalse("Context should be stopped after hook invocation", context.isStarted());
    }

    /**
     * Verify that invoking {@code stop()} when no context is set does not
     * throw any exception and still records the informational message.
     */
    @Test
    public void testStopWithNullContextDoesNotThrow() {
        TestShutdownHook hook = new TestShutdownHook();
        // explicitly set a null context
        hook.setContext(null);

        // the call must not raise any exception
        try {
            hook.invokeStop();
        } catch (Exception e) {
            fail("stop() should not throw when context is null, but threw: " + e);
        }

        // the info message should still be recorded
        List<String> infos = hook.getInfoMessages();
        assertEquals("Info message must be recorded even with null context", 1, infos.size());
        assertEquals("Logback context being closed via shutdown hook", infos.get(0));
    }

    /**
     * Verify that {@code stop()} does nothing (apart from logging) when the
     * associated context is *not* an instance of {@link ContextBase}.
     * We use a minimal {@link Context} implementation that is *not* a
     * {@code ContextBase}. Only the methods required by the test are
     * implemented; the rest throw {@link UnsupportedOperationException}
     * because they are never exercised by {@code stop()}.
     */
    @Test
    public void testStopWithNonContextBaseDoesNotAttemptStop() {
        // Minimal non‑ContextBase implementation
        Context nonBaseContext = new Context() {
            @Override public StatusManager getStatusManager() { throw new UnsupportedOperationException(); }
            @Override public Object getObject(String key) { throw new UnsupportedOperationException(); }
            @Override public void putObject(String key, Object value) { throw new UnsupportedOperationException(); }
            @Override public String getProperty(String key) { throw new UnsupportedOperationException(); }
            @Override public void putProperty(String key, String value) { throw new UnsupportedOperationException(); }
            @Override public java.util.Map<String, String> getCopyOfPropertyMap() { throw new UnsupportedOperationException(); }
            @Override public String getName() { throw new UnsupportedOperationException(); }
            @Override public void setName(String name) { throw new UnsupportedOperationException(); }
            @Override public long getBirthTime() { throw new UnsupportedOperationException(); }
            @Override public java.util.concurrent.locks.ReentrantLock getConfigurationLock() { throw new UnsupportedOperationException(); }
            @Override public java.util.concurrent.ScheduledExecutorService getScheduledExecutorService() { throw new UnsupportedOperationException(); }
            @Override public java.util.concurrent.ExecutorService getExecutorService() { throw new UnsupportedOperationException(); }
            @Override public java.util.concurrent.ExecutorService getAlternateExecutorService() { throw new UnsupportedOperationException(); }
            @Override public void register(ch.qos.logback.core.spi.LifeCycle component) { throw new UnsupportedOperationException(); }
            @Override public void addScheduledFuture(java.util.concurrent.ScheduledFuture<?> scheduledFuture) { throw new UnsupportedOperationException(); }
            @Override public ch.qos.logback.core.spi.SequenceNumberGenerator getSequenceNumberGenerator() { throw new UnsupportedOperationException(); }
            @Override public void setSequenceNumberGenerator(ch.qos.logback.core.spi.SequenceNumberGenerator sequenceNumberGenerator) { throw new UnsupportedOperationException(); }
            @Override public void addConfigurationEventListener(ch.qos.logback.core.spi.ConfigurationEventListener listener) { throw new UnsupportedOperationException(); }
            @Override public void removeConfigurationEventListener(ch.qos.logback.core.spi.ConfigurationEventListener listener) { throw new UnsupportedOperationException(); }
            @Override public void fireConfigurationEvent(ch.qos.logback.core.spi.ConfigurationEvent configurationEvent) { throw new UnsupportedOperationException(); }
        };

        TestShutdownHook hook = new TestShutdownHook();
        hook.setContext(nonBaseContext);

        // The stop method should not attempt a cast to ContextBase, thus no ClassCastException
        // and it should simply log the info message.
        hook.invokeStop();

        // Verify that the info message was logged
        List<String> infos = hook.getInfoMessages();
        assertEquals(1, infos.size());
        assertEquals("Logback context being closed via shutdown hook", infos.get(0));
    }
}
