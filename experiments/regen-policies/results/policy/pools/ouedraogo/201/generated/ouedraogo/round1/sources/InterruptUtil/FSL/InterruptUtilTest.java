package ch.qos.logback.core.util;
import ch.qos.logback.core.spi.ConfigurationEvent;
import ch.qos.logback.core.spi.ConfigurationEventListener;
import ch.qos.logback.core.spi.LifeCycle;
import ch.qos.logback.core.spi.SequenceNumberGenerator;
import ch.qos.logback.core.status.StatusManager;


import ch.qos.logback.core.Context;
import ch.qos.logback.core.spi.StatusManager;
import ch.qos.logback.core.status.Status;
import org.junit.After;
import org.junit.Before;
import org.junit.Test;

import java.util.*;
import java.util.concurrent.*;

import static org.junit.Assert.*;

public class InterruptUtilTest {

    /** -----------------------------------------------------------------------
     *  Minimal stub implementations of Logback's Context and StatusManager.
     *  They provide just enough behaviour for the tests to compile and run.
     *  --------------------------------------------------------------------- */
    private static class DummyStatusManager implements StatusManager {

        private final List<Status> statusList = new ArrayList<>();

        @Override
        public void add(Status status) {
            statusList.add(status);
        }

        @Override
        public List<Status> getCopyOfStatusList() {
            return new ArrayList<>(statusList);
        }

        // The real interface contains many more methods; we implement the ones
        // that are required for compilation with empty bodies.
        @Override public void addInfo(String msg) {}
        @Override public void addInfo(String msg, Throwable ex) {}
        @Override public void addWarn(String msg) {}
        @Override public void addWarn(String msg, Throwable ex) {}
        @Override public void addError(String msg) {}
        @Override public void addError(String msg, Throwable ex) {}
    }

    private static class DummyContext implements Context {

        private final DummyStatusManager statusManager = new DummyStatusManager();
        private final Map<String, String> properties = new HashMap<>();
        private final Map<String, Object> objects = new HashMap<>();

        @Override public StatusManager getStatusManager() { return statusManager; }
        @Override public Object getObject(String key) { return objects.get(key); }
        @Override public void putObject(String key, Object value) { objects.put(key, value); }
        @Override public String getProperty(String key) { return properties.get(key); }
        @Override public void putProperty(String key, String value) { properties.put(key, value); }
        @Override public Map<String, String> getCopyOfPropertyMap() { return new HashMap<>(properties); }
        @Override public String getName() { return "dummy"; }
        @Override public void setName(String name) { /* no‑op */ }
        @Override public long getBirthTime() { return System.currentTimeMillis(); }
        @Override public ReentrantLock getConfigurationLock() { return new ReentrantLock(); }
        @Override public ScheduledExecutorService getScheduledExecutorService() { return Executors.newSingleThreadScheduledExecutor(); }
        @Override public ExecutorService getExecutorService() { return Executors.newSingleThreadExecutor(); }
        @Override public ExecutorService getAlternateExecutorService() { return null; }
        @Override public void register(LifeCycle component) {}
        @Override public void addScheduledFuture(ScheduledFuture<?> scheduledFuture) {}
        @Override public SequenceNumberGenerator getSequenceNumberGenerator() { return null; }
        @Override public void setSequenceNumberGenerator(SequenceNumberGenerator sequenceNumberGenerator) {}
        @Override public void addConfigurationEventListener(ConfigurationEventListener listener) {}
        @Override public void removeConfigurationEventListener(ConfigurationEventListener listener) {}
        @Override public void fireConfigurationEvent(ConfigurationEvent configurationEvent) {}
    }

    private SecurityManager originalSecurityManager;

    @Before
    public void setUp() {
        // Preserve the original security manager so we can restore it later.
        originalSecurityManager = System.getSecurityManager();
    }

    @After
    public void tearDown() {
        // Restore the original security manager after each test.
        System.setSecurityManager(originalSecurityManager);
    }

    /** ---------------------------------------------------------------
     *  1. When the current thread is already interrupted before the
     *     InterruptUtil instance is created, maskInterruptFlag() must
     *     clear the flag and unmaskInterruptFlag() must restore it.
     *  --------------------------------------------------------------- */
    @Test
    public void testMaskAndUnmaskWhenPreviouslyInterrupted() {
        // Ensure the thread starts in a non‑interrupted state.
        Thread.interrupted(); // clear any previous flag

        // Interrupt the current thread *before* creating the utility.
        Thread.currentThread().interrupt();
        assertTrue("Thread must be interrupted before construction", Thread.currentThread().isInterrupted());

        InterruptUtil iu = new InterruptUtil(new DummyContext());

        // maskInterruptFlag should clear the interrupt status.
        iu.maskInterruptFlag();
        assertFalse("maskInterruptFlag should have cleared the interrupt flag", Thread.currentThread().isInterrupted());

        // unmaskInterruptFlag should set the interrupt status again.
        iu.unmaskInterruptFlag();
        assertTrue("unmaskInterruptFlag should restore the interrupt flag", Thread.currentThread().isInterrupted());

        // Clean up for other tests.
        Thread.interrupted();
    }

    /** ---------------------------------------------------------------
     *  2. When the thread was **not** interrupted at construction time,
     *     both maskInterruptFlag() and unmaskInterruptFlag() must leave
     *     the interrupt status unchanged.
     *  --------------------------------------------------------------- */
    @Test
    public void testMaskAndUnmaskWhenNotPreviouslyInterrupted() {
        // Guarantee a clean state.
        Thread.interrupted();

        assertFalse("Thread must start non‑interrupted", Thread.currentThread().isInterrupted());

        InterruptUtil iu = new InterruptUtil(new DummyContext());

        // Neither method should modify the interrupt flag.
        iu.maskInterruptFlag();
        assertFalse("maskInterruptFlag must not set interrupt flag", Thread.currentThread().isInterrupted());

        iu.unmaskInterruptFlag();
        assertFalse("unmaskInterruptFlag must not set interrupt flag", Thread.currentThread().isInterrupted());
    }

    /** ---------------------------------------------------------------
     *  3. If a SecurityException is thrown while trying to re‑interrupt the
     *     thread, unmaskInterruptFlag() must catch it and report the error
     *     via addError() (which ultimately stores a Status in the
     *     StatusManager). The test installs a SecurityManager that denies
     *     thread interruption and then verifies that no exception propagates.
     *  --------------------------------------------------------------- */
    @Test
    public void testUnmaskInterruptFlagHandlesSecurityException() {
        // Install a SecurityManager that throws SecurityException on thread access.
        System.setSecurityManager(new SecurityManager() {
            @Override public void checkPermission(java.security.Permission perm) {
                // allow everything else
            }

            @Override public void checkAccess(Thread t) {
                throw new SecurityException("Interrupt not allowed");
            }
        });

        // Make sure the current thread is *not* interrupted before construction.
        Thread.interrupted();

        DummyContext ctx = new DummyContext();
        InterruptUtil iu = new InterruptUtil(ctx);

        // Because the thread was not previously interrupted, unmaskInterruptFlag()
        // will *not* attempt to call Thread.interrupt() and therefore no SecurityException.
        // To force the path, we need a previouslyInterrupted == true.
        // We'll create a new instance after explicitly interrupting the thread.
        Thread.currentThread().interrupt();
        assertTrue(Thread.currentThread().isInterrupted());

        InterruptUtil iuSec = new InterruptUtil(ctx);
        // maskInterruptFlag will clear the flag (because previouslyInterrupted == true)
        iuSec.maskInterruptFlag();
        assertFalse(Thread.currentThread().isInterrupted());

        // Now call unmaskInterruptFlag – it will try to re‑interrupt and hit the
        // SecurityException. The method must swallow the exception.
        iuSec.unmaskInterruptFlag();

        // Verify that no exception escaped and that the thread is still not interrupted.
        assertFalse("Thread should remain non‑interrupted after SecurityException handling",
                Thread.currentThread().isInterrupted());

        // The error should have been recorded in the dummy StatusManager.
        List<Status> recorded = ctx.getStatusManager().getCopyOfStatusList();
        boolean foundError = recorded.stream()
                .anyMatch(s -> s.getMessage() != null && s.getMessage().contains("Failed to interrupt current thread"));
        assertTrue("An error status should have been added for the SecurityException", foundError);

        // Clean up: clear interrupt flag and restore security manager in @After.
        Thread.interrupted();
    }
}
