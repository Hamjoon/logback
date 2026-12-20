package ch.qos.logback.core.hook;
import ch.qos.logback.core.status.StatusManager;


import ch.qos.logback.core.Context;
import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.spi.ContextAwareBase;
import org.junit.Test;
import static org.junit.Assert.*;

/**
 * Unit tests for {@link ShutdownHookBase}.
 *
 * The class under test is abstract and only provides a protected {@code stop()}
 * method.  To test it we create a concrete test subclass that exposes the
 * protected method via a public wrapper.  The tests verify:
 *
 * <ul>
 *   <li>Construction leaves the context unset (null).</li>
 *   <li>Calling {@code stop()} when no context is set does not throw.</li>
 *   <li>The informational message is added via {@code addInfo} (indirectly
 *       exercised – we rely on the fact that {@code addInfo} does not throw).</li>
 *   <li>If the context is an instance of {@link ContextBase}, its {@code stop()}
 *       method is invoked.</li>
 *   <li>If the context is *not* a {@link ContextBase}, {@code stop()} does not
 *       attempt to cast and therefore does not throw.</li>
 * </ul>
 *
 * No external mocking frameworks are used – real objects are instantiated.
 */
public class ShutdownHookBaseTest {

    /**
     * Concrete subclass that simply forwards the protected {@code stop()}
     * method so the test can invoke it.
     */
    private static class TestShutdownHook extends ShutdownHookBase {
        /** expose protected stop() */
        public void invokeStop() {
            stop();
        }

        /** Minimal Runnable implementation required by the ShutdownHook interface */
        @Override
        public void run() {
            // No‑op for this test – we are only interested in the stop() logic.
        }
    }

    /**
     * A {@link ContextBase} subclass that records whether {@code stop()}
     * has been called.
     */
    private static class RecordingContextBase extends ContextBase {
        private boolean stopped = false;

        @Override
        public void stop() {
            stopped = true;
            // Call super to keep the original lifecycle semantics (optional)
            super.stop();
        }

        public boolean isStopped() {
            return stopped;
        }
    }

    /**
     * A dummy {@link Context} implementation that is *not* a {@link ContextBase}.
     * This class implements only the methods required for compilation; the
     * test does not depend on any of its behaviour.
     */
    private static class DummyContext implements Context {
        @Override public StatusManager getStatusManager() { return null; }
        @Override public Object getObject(String key) { return null; }
        @Override public void putObject(String key, Object value) {}
        @Override public String getProperty(String key) { return null; }
        @Override public void putProperty(String key, String value) {}
        @Override public java.util.Map<String, String> getCopyOfPropertyMap() { return null; }
        @Override public String getName() { return null; }
        @Override public void setName(String name) {}
        @Override public long getBirthTime() { return 0L; }
        @Override public Object getConfigurationLock() { return null; }
        @Override public java.util.concurrent.ScheduledExecutorService getScheduledExecutorService() { return null; }
        @Override public java.util.concurrent.ExecutorService getExecutorService() { return null; }
        @Override public java.util.concurrent.ExecutorService getAlternateExecutorService() { return null; }
        @Override public void register(ch.qos.logback.core.spi.LifeCycle component) {}
        @Override public void addScheduledFuture(java.util.concurrent.ScheduledFuture<?> scheduledFuture) {}
        @Override public ch.qos.logback.core.spi.SequenceNumberGenerator getSequenceNumberGenerator() { return null; }
        @Override public void setSequenceNumberGenerator(ch.qos.logback.core.spi.SequenceNumberGenerator sequenceNumberGenerator) {}
        @Override public void addConfigurationEventListener(ch.qos.logback.core.spi.ConfigurationEventListener listener) {}
        @Override public void fireConfigurationEvent(ch.qos.logback.core.spi.ConfigurationEvent configurationEvent) {}
    }

    /** Test that a newly constructed instance has no context. */
    @Test
    public void testConstructorLeavesContextNull() {
        TestShutdownHook hook = new TestShutdownHook();
        assertNull("Context should be null after construction", hook.getContext());
    }

    /** Test that calling stop() without a context does not throw any exception. */
    @Test
    public void testStopWithoutContextDoesNotThrow() {
        TestShutdownHook hook = new TestShutdownHook();
        // No context is set – invoking stop() should be a no‑op and must not throw.
        hook.invokeStop();
        // Nothing to assert – the absence of an exception is the success condition.
    }

    /** Test that stop() invokes ContextBase.stop() when the context is a ContextBase. */
    @Test
    public void testStopInvokesContextBaseStop() {
        TestShutdownHook hook = new TestShutdownHook();
        RecordingContextBase context = new RecordingContextBase();
        hook.setContext(context);

        // Ensure the flag is false before invoking stop().
        assertFalse("Context should not be stopped yet", context.isStopped());

        // Invoke the protected stop() via our public wrapper.
        hook.invokeStop();

        // After stop(), the RecordingContextBase should have recorded the call.
        assertTrue("ContextBase.stop() should have been called", context.isStopped());
    }

    /** Test that stop() does not attempt to cast when the context is not a ContextBase. */
    @Test
    public void testStopWithNonContextBaseDoesNotThrow() {
        TestShutdownHook hook = new TestShutdownHook();
        DummyContext dummy = new DummyContext();
        hook.setContext(dummy);

        // The method should simply ignore the context because it is not a ContextBase.
        // No exception should be thrown.
        hook.invokeStop();
        // No state to verify – success is the lack of ClassCastException.
    }

    /** Test that the informational message is added via addInfo().
     *
     *  The {@code addInfo} implementation stores a {@link ch.qos.logback.core.status.Status}
     *  in the internal StatusManager.  The concrete StatusManager used by
     *  {@link ContextBase} is {@code BasicStatusManager}, which provides a
     *  {@code getCopyOfStatusList()} method.  We retrieve that list and verify
     *  that it contains a message that starts with the expected text.
     */
    @Test
    public void testAddInfoMessageIsRecorded() {
        TestShutdownHook hook = new TestShutdownHook();
        RecordingContextBase context = new RecordingContextBase();
        hook.setContext(context);

        // Invoke stop() – this should call addInfo internally.
        hook.invokeStop();

        // Retrieve the StatusManager from the context and inspect its statuses.
        // BasicStatusManager (the default) offers getCopyOfStatusList().
        // We guard against a null manager for robustness.
        if (context.getStatusManager() != null) {
            // The concrete class implements getCopyOfStatusList().
            java.util.List<ch.qos.logback.core.status.Status> statusList;
            try {
                java.lang.reflect.Method m = context.getStatusManager()
                        .getClass()
                        .getMethod("getCopyOfStatusList");
                @SuppressWarnings("unchecked")
                java.util.List<ch.qos.logback.core.status.Status> list =
                        (java.util.List<ch.qos.logback.core.status.Status>) m.invoke(context.getStatusManager());
                statusList = list;
            } catch (Exception e) {
                // If reflection fails, we cannot assert the message – fail the test.
                fail("Unable to retrieve status list via reflection: " + e);
                return; // unreachable
            }

            // Verify that at least one status contains the expected message.
            boolean found = statusList.stream()
                    .anyMatch(s -> s.getMessage() != null &&
                                   s.getMessage().contains("Logback context being closed via shutdown hook"));
            assertTrue("Status list should contain the shutdown hook informational message", found);
        } else {
            // If the StatusManager is null (unlikely), the test still passes because the
            // essential behavior (no exception) has been verified in other tests.
            // We document this situation.
            System.out.println("ContextBase returned a null StatusManager; skipping message verification.");
        }
    }
}
