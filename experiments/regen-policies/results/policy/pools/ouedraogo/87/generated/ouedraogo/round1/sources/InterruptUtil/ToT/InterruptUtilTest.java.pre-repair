package ch.qos.logback.core.util;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.spi.ConfigurationEvent;
import ch.qos.logback.core.spi.ConfigurationEventListener;
import ch.qos.logback.core.spi.LifeCycle;
import ch.qos.logback.core.spi.PropertyContainer;
import ch.qos.logback.core.spi.SequenceNumberGenerator;
import ch.qos.logback.core.status.Status;
import ch.qos.logback.core.status.StatusManager;
import org.junit.After;
import org.junit.Test;

import java.util.Map;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.ScheduledFuture;
import java.util.concurrent.locks.ReentrantLock;

import static org.junit.Assert.*;

public class InterruptUtilTest {

    /**
     * Minimal {@link Context} implementation that satisfies the interface
     * requirements without pulling in any real Logback infrastructure.
     */
    private static class SimpleContext implements Context {

        @Override
        public StatusManager getStatusManager() {
            return null;
        }

        @Override
        public Object getObject(String key) {
            return null;
        }

        @Override
        public void putObject(String key, Object value) {
            // no‑op
        }

        @Override
        public String getProperty(String key) {
            return null;
        }

        @Override
        public void putProperty(String key, String value) {
            // no‑op
        }

        @Override
        public Map<String, String> getCopyOfPropertyMap() {
            return null;
        }

        @Override
        public String getName() {
            return null;
        }

        @Override
        public void setName(String name) {
            // no‑op
        }

        @Override
        public long getBirthTime() {
            return 0L;
        }

        @Override
        public ReentrantLock getConfigurationLock() {
            return new ReentrantLock();
        }

        @Override
        public ScheduledExecutorService getScheduledExecutorService() {
            return null;
        }

        @Override
        public ExecutorService getExecutorService() {
            return null;
        }

        @Override
        public ExecutorService getAlternateExecutorService() {
            return null;
        }

        @Override
        public void register(LifeCycle component) {
            // no‑op
        }

        @Override
        public void addScheduledFuture(ScheduledFuture<?> scheduledFuture) {
            // no‑op
        }

        @Override
        public SequenceNumberGenerator getSequenceNumberGenerator() {
            return null;
        }

        @Override
        public void setSequenceNumberGenerator(SequenceNumberGenerator sequenceNumberGenerator) {
            // no‑op
        }

        @Override
        public void addConfigurationEventListener(ConfigurationEventListener listener) {
            // no‑op
        }

        @Override
        public void removeConfigurationEventListener(ConfigurationEventListener listener) {
            // no‑op
        }

        @Override
        public void fireConfigurationEvent(ConfigurationEvent configurationEvent) {
            // no‑op
        }
    }

    private final SimpleContext context = new SimpleContext();

    /**
     * After each test we make sure the thread's interrupt status is cleared,
     * otherwise a failure in one test could affect the others.
     */
    @After
    public void clearInterruptFlag() {
        // Thread.interrupted() clears the flag and returns the previous state.
        Thread.interrupted();
    }

    /**
     * Verify the behaviour when the thread was NOT previously interrupted.
     * In this case both {@code maskInterruptFlag()} and {@code unmaskInterruptFlag()}
     * must be no‑ops.
     */
    @Test
    public void testMaskAndUnmaskWhenThreadWasNotPreviouslyInterrupted() {
        // Ensure the current thread starts in a non‑interrupted state.
        assertFalse(Thread.currentThread().isInterrupted());

        InterruptUtil iu = new InterruptUtil(context);
        // The field is package‑private, so we can read it directly.
        assertFalse(iu.previouslyInterrupted);

        // maskInterruptFlag should not clear anything (there is nothing to clear)
        iu.maskInterruptFlag();
        assertFalse(Thread.currentThread().isInterrupted());

        // unmaskInterruptFlag should not set the flag
        iu.unmaskInterruptFlag();
        assertFalse(Thread.currentThread().isInterrupted());
    }

    /**
     * Verify that {@code maskInterruptFlag()} clears the interrupt flag
     * *only* when the thread was already interrupted at construction time,
     * and that {@code unmaskInterruptFlag()} restores it.
     */
    @Test
    public void testMaskAndUnmaskWhenThreadWasPreviouslyInterrupted() {
        // Interrupt the current thread BEFORE constructing the utility.
        Thread.currentThread().interrupt();
        assertTrue(Thread.currentThread().isInterrupted());

        InterruptUtil iu = new InterruptUtil(context);
        assertTrue(iu.previouslyInterrupted);

        // maskInterruptFlag must clear the flag.
        iu.maskInterruptFlag();
        assertFalse("Interrupt flag should be cleared after maskInterruptFlag()", Thread.currentThread().isInterrupted());

        // unmaskInterruptFlag must restore the flag.
        iu.unmaskInterruptFlag();
        assertTrue("Interrupt flag should be restored after unmaskInterruptFlag()", Thread.currentThread().isInterrupted());

        // Clean up for the @After method
        Thread.interrupted(); // clear the flag
    }

    /**
     * Ensure that when the thread is *not* previously interrupted, calling
     * {@code maskInterruptFlag()} does **not** clear an interrupt that occurs
     * *after* the {@link InterruptUtil} instance has been created.
     */
    @Test
    public void testMaskDoesNotClearInterruptIfInterruptedAfterConstruction() {
        // Start with a clean thread.
        assertFalse(Thread.currentThread().isInterrupted());

        InterruptUtil iu = new InterruptUtil(context);
        assertFalse(iu.previouslyInterrupted);

        // Interrupt the thread *after* the utility has been created.
        Thread.currentThread().interrupt();
        assertTrue(Thread.currentThread().isInterrupted());

        // maskInterruptFlag should be a no‑op because previouslyInterrupted is false.
        iu.maskInterruptFlag();

        // The interrupt flag must still be set.
        assertTrue("Interrupt flag must remain set when maskInterruptFlag is called on a non‑previously‑interrupted instance",
                Thread.currentThread().isInterrupted());

        // unmaskInterruptFlag should also be a no‑op.
        iu.unmaskInterruptFlag();
        assertTrue(Thread.currentThread().isInterrupted());

        // Clean up for subsequent tests.
        Thread.interrupted();
    }
}
