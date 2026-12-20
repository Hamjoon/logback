package ch.qos.logback.core.util;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.status.Status;
import ch.qos.logback.core.status.StatusManager;
import org.junit.After;
import org.junit.Before;
import org.junit.Test;

import java.security.Permission;
import java.util.Collections;
import java.util.Map;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.ScheduledFuture;
import java.util.concurrent.locks.ReentrantLock;

import static org.junit.Assert.*;

public class InterruptUtilTest {

    /** A very small stub implementation of the Context interface that only
     *  supplies a StatusManager (which we can mock) and returns harmless defaults
     *  for the remaining methods. */
    private static class StubContext implements Context {
        private final StatusManager statusManager;

        StubContext(StatusManager statusManager) {
            this.statusManager = statusManager;
        }

        @Override public StatusManager getStatusManager() { return statusManager; }
        @Override public Object getObject(String key) { return null; }
        @Override public void putObject(String key, Object value) { /* no‑op */ }
        @Override public String getProperty(String key) { return null; }
        @Override public void putProperty(String key, String value) { /* no‑op */ }
        @Override public Map<String, String> getCopyOfPropertyMap() { return Collections.emptyMap(); }
        @Override public String getName() { return "stub"; }
        @Override public void setName(String name) { /* no‑op */ }
        @Override public long getBirthTime() { return System.currentTimeMillis(); }
        @Override public ReentrantLock getConfigurationLock() { return new ReentrantLock(); }
        @Override public ScheduledExecutorService getScheduledExecutorService() { return null; }
        @Override public ExecutorService getExecutorService() { return null; }
        @Override public ExecutorService getAlternateExecutorService() { return null; }
        @Override public void register(ch.qos.logback.core.spi.LifeCycle component) { /* no‑op */ }
        @Override public void addScheduledFuture(ScheduledFuture<?> scheduledFuture) { /* no‑op */ }
        @Override public ch.qos.logback.core.spi.SequenceNumberGenerator getSequenceNumberGenerator() { return null; }
        @Override public void setSequenceNumberGenerator(ch.qos.logback.core.spi.SequenceNumberGenerator sequenceNumberGenerator) { /* no‑op */ }
        @Override public void addConfigurationEventListener(ch.qos.logback.core.spi.ConfigurationEventListener listener) { /* no‑op */ }
        @Override public void removeConfigurationEventListener(ch.qos.logback.core.spi.ConfigurationEventListener listener) { /* no‑op */ }
        @Override public void fireConfigurationEvent(ch.qos.logback.core.spi.ConfigurationEvent configurationEvent) { /* no‑op */ }
    }

    /** Simple SecurityManager that throws a SecurityException when a thread tries to
     *  modify its interrupt status (i.e., when Thread.interrupt() is called). */
    private static class InterruptBlockingSecurityManager extends SecurityManager {
        @Override public void checkPermission(Permission perm) {
            // allow everything else
        }
        @Override public void checkPermission(Permission perm, Object context) {
            // allow everything else
        }
        @Override public void checkAccess(Thread t) {
            // called by Thread.interrupt()
            throw new SecurityException("Interrupt not permitted by test SecurityManager");
        }
    }

    private SecurityManager originalSecurityManager;

    @Before
    public void setUp() {
        // Preserve the original SecurityManager so we can restore it later.
        originalSecurityManager = System.getSecurityManager();
    }

    @After
    public void tearDown() {
        // Restore the original SecurityManager irrespective of test outcome.
        System.setSecurityManager(originalSecurityManager);
        // Ensure the current thread is not left in an interrupted state for other tests.
        Thread.interrupted(); // clears the flag
    }

    /** -----------------------------------------------------------------
     *  1. List of public methods (including signatures) of InterruptUtil
     *  -----------------------------------------------------------------
     *
     *  public InterruptUtil(Context context)
     *  public void maskInterruptFlag()
     *  public void unmaskInterruptFlag()
     *
     *  ----------------------------------------------------------------- */

    /** --------------------------------------------------------------
     *  2. Basic functionality tests
     *  -------------------------------------------------------------- */

    @Test
    public void testMaskAndUnmaskWhenThreadWasNotInterruptedInitially() {
        // Ensure the thread starts clean
        Thread.interrupted(); // clear any previous flag

        // Mock a StatusManager – we do not expect any error to be logged in this scenario.
        StatusManager mockStatusManager = org.mockito.Mockito.mock(StatusManager.class);
        Context ctx = new StubContext(mockStatusManager);

        InterruptUtil iu = new InterruptUtil(ctx);

        // At this point the thread is *not* interrupted and previouslyInterrupted == false
        assertFalse(Thread.currentThread().isInterrupted());

        // maskInterruptFlag should do nothing
        iu.maskInterruptFlag();
        assertFalse(Thread.currentThread().isInterrupted());

        // unmaskInterruptFlag should also do nothing
        iu.unmaskInterruptFlag();
        assertFalse(Thread.currentThread().isInterrupted());

        // No error should have been added to the StatusManager
        org.mockito.Mockito.verify(mockStatusManager, org.mockito.Mockito.never()).add(org.mockito.Mockito.any(Status.class));
    }

    @Test
    public void testMaskAndUnmaskWhenThreadWasInterruptedInitially() {
        // Ensure a clean state first
        Thread.interrupted(); // clear flag

        // Interrupt the current thread *before* constructing InterruptUtil
        Thread.currentThread().interrupt();
        assertTrue(Thread.currentThread().isInterrupted());

        // Mock a StatusManager – no error expected in the happy path
        StatusManager mockStatusManager = org.mockito.Mockito.mock(StatusManager.class);
        Context ctx = new StubContext(mockStatusManager);

        InterruptUtil iu = new InterruptUtil(ctx);

        // maskInterruptFlag should clear the flag because previouslyInterrupted == true
        iu.maskInterruptFlag();
        assertFalse(Thread.currentThread().isInterrupted());

        // After masking, calling mask again must still leave the flag cleared
        iu.maskInterruptFlag();
        assertFalse(Thread.currentThread().isInterrupted());

        // unmaskInterruptFlag should restore the interrupt flag
        iu.unmaskInterruptFlag();
        assertTrue(Thread.currentThread().isInterrupted());

        // Cleanup: clear the flag for the next test
        Thread.interrupted();

        // No error should have been logged
        org.mockito.Mockito.verify(mockStatusManager, org.mockito.Mockito.never()).add(org.mockito.Mockito.any(Status.class));
    }

    /** --------------------------------------------------------------
     *  3. Edge‑case / exception handling tests
     *  -------------------------------------------------------------- */

    @Test
    public void testUnmaskInterruptFlagHandlesSecurityException() {
        // Ensure the thread is not interrupted at the moment of construction
        Thread.interrupted();

        // Interrupt the thread *before* constructing the instance so that
        // previouslyInterrupted becomes true.
        Thread.currentThread().interrupt();
        assertTrue(Thread.currentThread().isInterrupted());

        // Prepare a mock StatusManager to capture the error message added by addError(...)
        StatusManager mockStatusManager = org.mockito.Mockito.mock(StatusManager.class);
        Context ctx = new StubContext(mockStatusManager);

        InterruptUtil iu = new InterruptUtil(ctx);

        // Clear the flag now – maskInterruptFlag will do it (previouslyInterrupted == true)
        iu.maskInterruptFlag();
        assertFalse(Thread.currentThread().isInterrupted());

        // Install the restrictive SecurityManager that throws on Thread.interrupt()
        System.setSecurityManager(new InterruptBlockingSecurityManager());

        // Invoke unmaskInterruptFlag – it should catch the SecurityException and call addError()
        iu.unmaskInterruptFlag();

        // Verify that addError was called exactly once with a message containing the expected text.
        org.mockito.Mockito.verify(mockStatusManager, org.mockito.Mockito.times(1))
                .add(org.mockito.Mockito.argThat((Status s) ->
                        s.getMessage() != null && s.getMessage().contains("Failed to interrupt current thread")));

        // The thread's interrupt flag should still be cleared because the interrupt attempt failed
        assertFalse(Thread.currentThread().isInterrupted());
    }

    @Test
    public void testMaskInterruptFlagDoesNothingWhenPreviouslyInterruptedIsFalseEvenIfThreadIsInterruptedLater() {
        // Start with a clean thread
        Thread.interrupted();

        // Construct InterruptUtil while the thread is *not* interrupted
        StatusManager mockStatusManager = org.mockito.Mockito.mock(StatusManager.class);
        Context ctx = new StubContext(mockStatusManager);
        InterruptUtil iu = new InterruptUtil(ctx);

        // Interrupt the thread *after* construction
        Thread.currentThread().interrupt();
        assertTrue(Thread.currentThread().isInterrupted());

        // maskInterruptFlag should NOT clear the flag because previouslyInterrupted == false
        iu.maskInterruptFlag();
        assertTrue(Thread.currentThread().isInterrupted());

        // unmaskInterruptFlag should also leave the flag untouched
        iu.unmaskInterruptFlag();
        assertTrue(Thread.currentThread().isInterrupted());

        // Cleanup
        Thread.interrupted();
    }
}
