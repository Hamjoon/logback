package ch.qos.logback.core.util;
import ch.qos.logback.core.status.StatusManager;


import ch.qos.logback.core.Context;
import ch.qos.logback.core.spi.ContextAwareBase;
import ch.qos.logback.core.spi.StatusManager;
import ch.qos.logback.core.spi.LifeCycle;
import ch.qos.logback.core.spi.SequenceNumberGenerator;
import ch.qos.logback.core.spi.ConfigurationEventListener;
import ch.qos.logback.core.spi.ConfigurationEvent;
import org.junit.Test;

import java.util.Collections;
import java.util.Map;
import java.util.concurrent.*;

import static org.junit.Assert.*;

public class InterruptUtilTest {

    /** -----------------------------------------------------------------------
     *  Minimal stub implementation of {@link Context}.  All methods return
     *  harmless defaults – the tests only need a non‑null Context instance.
     * ----------------------------------------------------------------------- */
    private static class DummyContext implements Context {

        @Override public StatusManager getStatusManager() { return null; }

        @Override public Object getObject(String key) { return null; }

        @Override public void putObject(String key, Object value) {}

        @Override public String getProperty(String key) { return null; }

        @Override public void putProperty(String key, String value) {}

        @Override public Map<String, String> getCopyOfPropertyMap() {
            return Collections.emptyMap();
        }

        @Override public String getName() { return ""; }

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

    /** -----------------------------------------------------------------------
     *  Subclass of {@link InterruptUtil} that captures calls to {@code addError}.
     * ----------------------------------------------------------------------- */
    private static class TestableInterruptUtil extends InterruptUtil {
        String errorMessage;
        Throwable errorCause;

        TestableInterruptUtil(Context ctx) {
            super(ctx);
        }

        @Override
        public void addError(String msg, Throwable ex) {
            this.errorMessage = msg;
            this.errorCause = ex;
        }
    }

    /** -----------------------------------------------------------------------
     *  Helper thread that throws a {@link SecurityException} when {@code interrupt}
     *  is invoked.  Used to verify the error‑handling path of {@code unmaskInterruptFlag}.
     * ----------------------------------------------------------------------- */
    private static class SecurityThread extends Thread {
        private final Runnable task;

        SecurityThread(Runnable task) {
            this.task = task;
        }

        @Override
        public void interrupt() {
            throw new SecurityException("Interrupt not allowed");
        }

        @Override
        public void run() {
            task.run();
        }
    }

    /** --------------------------------------------------------------
     *  1. maskInterruptFlag – thread NOT previously interrupted:
     *  The method must **not** clear the flag.
     * -------------------------------------------------------------- */
    @Test
    public void testMaskInterruptFlagWhenNotPreviouslyInterrupted() throws Exception {
        // Ensure the current thread starts in a non‑interrupted state
        Thread.interrupted(); // clear any stray flag
        assertFalse(Thread.currentThread().isInterrupted());

        InterruptUtil util = new InterruptUtil(new DummyContext());

        // Interrupt after construction – previouslyInterrupted is false
        Thread.currentThread().interrupt();
        assertTrue(Thread.currentThread().isInterrupted());

        // maskInterruptFlag should do nothing
        util.maskInterruptFlag();
        assertTrue("Interrupt flag must stay set", Thread.currentThread().isInterrupted());

        // clean up for other tests
        Thread.interrupted();
    }

    /** --------------------------------------------------------------
     *  2. maskInterruptFlag – thread WAS previously interrupted:
     *  The method must clear the flag.
     * -------------------------------------------------------------- */
    @Test
    public void testMaskInterruptFlagWhenPreviouslyInterrupted() throws Exception {
        // Set interrupt flag BEFORE constructing the util
        Thread.currentThread().interrupt();
        assertTrue(Thread.currentThread().isInterrupted());

        InterruptUtil util = new InterruptUtil(new DummyContext());

        // maskInterruptFlag should clear it
        util.maskInterruptFlag();
        assertFalse("Interrupt flag must be cleared", Thread.currentThread().isInterrupted());
    }

    /** --------------------------------------------------------------
     *  3. unmaskInterruptFlag – restores the flag when it was previously set.
     * -------------------------------------------------------------- */
    @Test
    public void testUnmaskInterruptFlagRestoresInterrupt() throws Exception {
        // Start with interrupt flag set
        Thread.currentThread().interrupt();
        assertTrue(Thread.currentThread().isInterrupted());

        InterruptUtil util = new InterruptUtil(new DummyContext());

        // mask clears it
        util.maskInterruptFlag();
        assertFalse(Thread.currentThread().isInterrupted());

        // unmask must set it again
        util.unmaskInterruptFlag();
        assertTrue("Interrupt flag must be restored", Thread.currentThread().isInterrupted());

        // clean up
        Thread.interrupted();
    }

    /** --------------------------------------------------------------
     *  4. unmaskInterruptFlag – does nothing when the thread was not
     *     previously interrupted.
     * -------------------------------------------------------------- */
    @Test
    public void testUnmaskInterruptFlagWhenNotPreviouslyInterrupted() throws Exception {
        // Ensure we start clean
        Thread.interrupted();
        assertFalse(Thread.currentThread().isInterrupted());

        InterruptUtil util = new InterruptUtil(new DummyContext());

        // No prior interrupt, so unmask must leave the flag untouched
        util.unmaskInterruptFlag();
        assertFalse(Thread.currentThread().isInterrupted());
    }

    /** --------------------------------------------------------------
     *  5. unmaskInterruptFlag – handles SecurityException and records an error.
     * -------------------------------------------------------------- */
    @Test
    public void testUnmaskInterruptFlagHandlesSecurityException() throws Exception {
        final CountDownLatch latch = new CountDownLatch(1);
        final TestableInterruptUtil[] holder = new TestableInterruptUtil[1];

        // The task executed inside the SecurityThread
        Runnable task = () -> {
            // The thread is already interrupted (required for the util to try to re‑interrupt)
            Thread.currentThread().interrupt();

            // Construct the testable util
            holder[0] = new TestableInterruptUtil(new DummyContext());

            // This call will trigger the overridden interrupt() that throws SecurityException
            holder[0].unmaskInterruptFlag();

            latch.countDown();
        };

        Thread t = new SecurityThread(task);
        t.start();

        // Wait for the worker thread to finish
        latch.await(5, TimeUnit.SECONDS);

        TestableInterruptUtil util = holder[0];
        assertNotNull("Util instance must have been created", util);
        assertNotNull("addError must have been called", util.errorMessage);
        assertNotNull("addError must have received the exception", util.errorCause);
        assertTrue("Exception must be a SecurityException",
                util.errorCause instanceof SecurityException);
        assertTrue("Error message should contain hint about interrupt failure",
                util.errorMessage.contains("Failed to interrupt current thread"));
    }
}
