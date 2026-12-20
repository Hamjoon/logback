package ch.qos.logback.core.util;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.spi.PropertyContainer;
import ch.qos.logback.core.spi.LifeCycle;
import ch.qos.logback.core.spi.SequenceNumberGenerator;
import ch.qos.logback.core.spi.ConfigurationEventListener;
import ch.qos.logback.core.spi.ConfigurationEvent;
import ch.qos.logback.core.status.StatusManager;
import org.junit.After;
import org.junit.Test;

import java.lang.reflect.Field;
import java.util.Collections;
import java.util.Map;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.ReentrantLock;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.ScheduledFuture;

import static org.junit.Assert.*;

public class InterruptUtilTest {

    /**
     * Minimal concrete implementation of {@link Context}.  All methods return
     * harmless defaults because {@link InterruptUtil} only needs a non‑null
     * instance for the constructor and for possible error reporting.
     */
    private static class MinimalContext implements Context, PropertyContainer {

        private String name;

        @Override public void setContext(Context context) { /* no‑op */ }

        @Override public Context getContext() { return this; }

        @Override public StatusManager getStatusManager() { return null; }

        @Override public Object getObject(String key) { return null; }

        @Override public void putObject(String key, Object value) { /* no‑op */ }

        @Override public String getProperty(String key) { return null; }

        @Override public void putProperty(String key, String value) { /* no‑op */ }

        @Override public Map<String, String> getCopyOfPropertyMap() { return Collections.emptyMap(); }

        @Override public String getName() { return name; }

        @Override public void setName(String name) { this.name = name; }

        @Override public long getBirthTime() { return 0L; }

        @Override public ReentrantLock getConfigurationLock() { return new ReentrantLock(); }

        @Override public ScheduledExecutorService getScheduledExecutorService() { return null; }

        @Override public ExecutorService getExecutorService() { return null; }

        @Override public ExecutorService getAlternateExecutorService() { return null; }

        @Override public void register(LifeCycle component) { /* no‑op */ }

        @Override public void addScheduledFuture(ScheduledFuture<?> scheduledFuture) { /* no‑op */ }

        @Override public SequenceNumberGenerator getSequenceNumberGenerator() { return null; }

        @Override public void setSequenceNumberGenerator(SequenceNumberGenerator sequenceNumberGenerator) { /* no‑op */ }

        @Override public void addConfigurationEventListener(ConfigurationEventListener listener) { /* no‑op */ }

        @Override public void removeConfigurationEventListener(ConfigurationEventListener listener) { /* no‑op */ }

        @Override public void fireConfigurationEvent(ConfigurationEvent configurationEvent) { /* no‑op */ }
    }

    /** Clears the interrupt flag after every test to avoid side‑effects. */
    @After
    public void clearInterrupt() {
        // Thread.interrupted() clears the flag and returns the previous state.
        Thread.interrupted();
    }

    /**
     * When the thread is already interrupted before the {@link InterruptUtil}
     * instance is created, {@code previouslyInterrupted} is {@code true}.
     * <p>
     * In this situation {@code maskInterruptFlag()} must clear the flag and
     * {@code unmaskInterruptFlag()} must restore it.
     */
    @Test
    public void testMaskAndUnmaskWhenPreviouslyInterrupted() throws Exception {
        // Arrange: interrupt the current thread before creating the util
        Thread.currentThread().interrupt();
        assertTrue("pre‑condition: thread must be interrupted", Thread.currentThread().isInterrupted());

        InterruptUtil util = new InterruptUtil(new MinimalContext());

        // Verify that the private field reflects the constructor logic
        Field f = InterruptUtil.class.getDeclaredField("previouslyInterrupted");
        f.setAccessible(true);
        assertTrue("previouslyInterrupted should be true", (Boolean) f.get(util));

        // Act: mask should clear the flag
        util.maskInterruptFlag();
        assertFalse("maskInterruptFlag should have cleared the interrupt flag",
                Thread.currentThread().isInterrupted());

        // Act: unmask should restore the flag
        util.unmaskInterruptFlag();
        assertTrue("unmaskInterruptFlag should have re‑set the interrupt flag",
                Thread.currentThread().isInterrupted());
    }

    /**
     * When the thread is **not** interrupted before construction,
     * {@code previouslyInterrupted} is {@code false}.
     * <p>
     * In this case both {@code maskInterruptFlag()} and {@code unmaskInterruptFlag()}
     * must leave the interrupt flag untouched.
     */
    @Test
    public void testMaskAndUnmaskWhenNotPreviouslyInterrupted() throws Exception {
        // Ensure the thread starts in a non‑interrupted state
        Thread.interrupted(); // clear any stray flag
        assertFalse("pre‑condition: thread must NOT be interrupted", Thread.currentThread().isInterrupted());

        InterruptUtil util = new InterruptUtil(new MinimalContext());

        // Verify private field
        Field f = InterruptUtil.class.getDeclaredField("previouslyInterrupted");
        f.setAccessible(true);
        assertFalse("previouslyInterrupted should be false", (Boolean) f.get(util));

        // Interrupt the thread AFTER the util has been created
        Thread.currentThread().interrupt();
        assertTrue("thread should now be interrupted", Thread.currentThread().isInterrupted());

        // maskInterruptFlag must NOT clear the flag because previouslyInterrupted == false
        util.maskInterruptFlag();
        assertTrue("maskInterruptFlag must NOT clear the flag when previouslyInterrupted is false",
                Thread.currentThread().isInterrupted());

        // unmaskInterruptFlag must also NOT modify the flag
        util.unmaskInterruptFlag();
        assertTrue("unmaskInterruptFlag must NOT modify the flag when previouslyInterrupted is false",
                Thread.currentThread().isInterrupted());
    }

    /**
     * Verify that the constructor stores the current interrupt status exactly once.
     * The value must not change even if the thread’s interrupt flag changes later.
     */
    @Test
    public void testPreviouslyInterruptedIsCapturedAtConstructionTime() throws Exception {
        // Thread not interrupted at construction time
        Thread.interrupted();
        InterruptUtil util = new InterruptUtil(new MinimalContext());

        Field f = InterruptUtil.class.getDeclaredField("previouslyInterrupted");
        f.setAccessible(true);
        assertFalse((Boolean) f.get(util));

        // Change interrupt status afterwards
        Thread.currentThread().interrupt();
        assertTrue(Thread.currentThread().isInterrupted());

        // The stored flag must still be false
        assertFalse((Boolean) f.get(util));
    }
}
