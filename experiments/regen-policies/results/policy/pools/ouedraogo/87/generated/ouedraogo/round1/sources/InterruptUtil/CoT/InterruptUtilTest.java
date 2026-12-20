package ch.qos.logback.core.util;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.status.Status;
import ch.qos.logback.core.status.StatusManager;
import org.junit.After;
import org.junit.Before;
import org.junit.Test;

import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.ScheduledFuture;
import java.util.concurrent.locks.ReentrantLock;

import static org.junit.Assert.*;

public class InterruptUtilTest {

    /** -------------------------------------------------------------
     *  Helper classes
     *  -------------------------------------------------------------
     */

    /**
     * Minimal {@link Context} implementation required for constructing
     * {@link InterruptUtil}. All methods return harmless defaults.
     */
    private static class SimpleContext implements Context {

        @Override
        public StatusManager getStatusManager() {
            return new NoOpStatusManager();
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
            return Collections.emptyMap();
        }

        @Override
        public String getName() {
            return "simple-context";
        }

        @Override
        public void setName(String name) {
            // no‑op
        }

        @Override
        public long getBirthTime() {
            return System.currentTimeMillis();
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
        public void register(ch.qos.logback.core.spi.LifeCycle component) {
            // no‑op
        }

        @Override
        public void addScheduledFuture(ScheduledFuture<?> scheduledFuture) {
            // no‑op
        }

        @Override
        public ch.qos.logback.core.spi.SequenceNumberGenerator getSequenceNumberGenerator() {
            return null;
        }

        @Override
        public void setSequenceNumberGenerator(ch.qos.logback.core.spi.SequenceNumberGenerator sequenceNumberGenerator) {
            // no‑op
        }

        @Override
        public void addConfigurationEventListener(ch.qos.logback.core.spi.ConfigurationEventListener listener) {
            // no‑op
        }

        @Override
        public void removeConfigurationEventListener(ch.qos.logback.core.spi.ConfigurationEventListener listener) {
            // no‑op
        }

        @Override
        public void fireConfigurationEvent(ch.qos.logback.core.spi.ConfigurationEvent configurationEvent) {
            // no‑op
        }
    }

    /**
     * No‑op {@link StatusManager}. All methods are empty – we only need an
     * instance so that {@link ContextAwareBase#addError(String,Throwable)} does
     * not throw a {@link NullPointerException}.
     */
    private static class NoOpStatusManager implements StatusManager {

        @Override
        public void add(Status status) {
            // no‑op
        }

        @Override
        public List<Status> getCopyOfStatusList() {
            return Collections.emptyList();
        }

        @Override
        public List<Status> getCopyOfFilteredList(ch.qos.logback.core.status.StatusFilter filter) {
            return Collections.emptyList();
        }

        @Override
        public List<Status> getCopyOfStatusList(int max) {
            return Collections.emptyList();
        }

        @Override
        public void addInfo(String msg) {
            // no‑op
        }

        @Override
        public void addInfo(String msg, Throwable ex) {
            // no‑op
        }

        @Override
        public void addWarn(String msg) {
            // no‑op
        }

        @Override
        public void addWarn(String msg, Throwable ex) {
            // no‑op
        }

        @Override
        public void addError(String msg) {
            // no‑op
        }

        @Override
        public void addError(String msg, Throwable ex) {
            // no‑op
        }
    }

    /**
     * SecurityManager that throws {@link SecurityException} whenever a thread
     * tries to be interrupted via {@link Thread#interrupt()}.
     */
    private static class InterruptBlockingSecurityManager extends SecurityManager {
        @Override
        public void checkAccess(Thread t) {
            // Throw only for interrupt attempts on the current thread.
            if (t == Thread.currentThread()) {
                throw new SecurityException("Interrupt not allowed by test security manager");
            }
        }

        // All other checks are delegated to the parent (or allowed).
        @Override
        public void checkPermission(java.security.Permission perm) {
            // allow everything else
        }
    }

    /** -------------------------------------------------------------
     *  Test fixtures
     *  -------------------------------------------------------------
     */

    private Context context;

    @Before
    public void setUp() {
        context = new SimpleContext();
    }

    @After
    public void tearDown() {
        // Ensure the interrupt flag is cleared after each test to avoid
        // cross‑test contamination.
        Thread.interrupted(); // clears flag if set
        // Restore the original security manager (if any)
        System.setSecurityManager(null);
    }

    /** -------------------------------------------------------------
     *  Public methods of InterruptUtil (extracted)
     *  -------------------------------------------------------------
     *
     *  1. public InterruptUtil(Context context)
     *  2. public void maskInterruptFlag()
     *  3. public void unmaskInterruptFlag()
     *
     */

    /** -------------------------------------------------------------
     *  Basic functionality tests
     *  -------------------------------------------------------------
     */

    @Test
    public void testConstructorWhenThreadNotInterrupted() {
        // Pre‑condition: thread is *not* interrupted
        assertFalse(Thread.currentThread().isInterrupted());

        InterruptUtil iu = new InterruptUtil(context);

        // maskInterruptFlag should NOT clear anything because previouslyInterrupted == false
        iu.maskInterruptFlag();
        assertFalse(Thread.currentThread().isInterrupted());

        // unmaskInterruptFlag should do nothing as well
        iu.unmaskInterruptFlag();
        assertFalse(Thread.currentThread().isInterrupted());
    }

    @Test
    public void testMaskInterruptFlagClearsWhenPreviouslyInterrupted() {
        // Arrange: interrupt the thread *before* constructing the util
        Thread.currentThread().interrupt();
        assertTrue(Thread.currentThread().isInterrupted());

        InterruptUtil iu = new InterruptUtil(context);
        // At this point, previouslyInterrupted == true, flag is still set

        // Act: mask should clear the flag
        iu.maskInterruptFlag();

        // Assert: flag cleared
        assertFalse(Thread.currentThread().isInterrupted());
    }

    @Test
    public void testUnmaskInterruptFlagRestoresWhenPreviouslyInterrupted() {
        // Arrange: start with an interrupted thread
        Thread.currentThread().interrupt();
        assertTrue(Thread.currentThread().isInterrupted());

        InterruptUtil iu = new InterruptUtil(context);
        // Clear the flag via mask so that we can observe unmask restoring it
        iu.maskInterruptFlag();
        assertFalse(Thread.currentThread().isInterrupted());

        // Act: unmask should re‑interrupt the thread
        iu.unmaskInterruptFlag();

        // Assert: flag is set again
        assertTrue(Thread.currentThread().isInterrupted());
    }

    @Test
    public void testUnmaskInterruptFlagDoesNothingWhenNeverInterrupted() {
        // Ensure thread is not interrupted
        assertFalse(Thread.currentThread().isInterrupted());

        InterruptUtil iu = new InterruptUtil(context);
        iu.unmaskInterruptFlag();

        // Should remain not interrupted
        assertFalse(Thread.currentThread().isInterrupted());
    }

    /** -------------------------------------------------------------
     *  Edge‑case / exception handling tests
     *  -------------------------------------------------------------
     */

    @Test
    public void testUnmaskInterruptFlagHandlesSecurityException() {
        // Arrange: thread is initially interrupted so that previouslyInterrupted == true
        Thread.currentThread().interrupt();
        assertTrue(Thread.currentThread().isInterrupted());

        InterruptUtil iu = new InterruptUtil(context);
        // Clear the flag so that unmask will attempt to re‑interrupt
        iu.maskInterruptFlag();
        assertFalse(Thread.currentThread().isInterrupted());

        // Install a SecurityManager that forbids interrupt()
        SecurityManager originalSM = System.getSecurityManager();
        System.setSecurityManager(new InterruptBlockingSecurityManager());

        try {
            // Act: this call should catch SecurityException internally
            iu.unmaskInterruptFlag();

            // Assert: no exception propagates and the thread is still NOT interrupted
            // (because the interrupt attempt was blocked)
            assertFalse(Thread.currentThread().isInterrupted());
        } finally {
            // Restore original security manager to avoid side effects on other tests
            System.setSecurityManager(originalSM);
        }
    }

    @Test
    public void testMaskInterruptFlagDoesNotThrowWhenPreviouslyInterruptedIsFalse() {
        // Ensure the current thread is NOT interrupted before construction
        Thread.interrupted(); // clear any stray flag
        assertFalse(Thread.currentThread().isInterrupted());

        InterruptUtil iu = new InterruptUtil(context);
        // This should be a no‑op and must not throw
        iu.maskInterruptFlag();

        // Verify flag state unchanged
        assertFalse(Thread.currentThread().isInterrupted());
    }

    @Test
    public void testMaskInterruptFlagIsIdempotent() {
        // Arrange: interrupt the thread, create util, mask once
        Thread.currentThread().interrupt();
        InterruptUtil iu = new InterruptUtil(context);
        iu.maskInterruptFlag(); // clears flag
        assertFalse(Thread.currentThread().isInterrupted());

        // Act: call mask again – should stay cleared and not affect anything
        iu.maskInterruptFlag();

        // Assert: still not interrupted
        assertFalse(Thread.currentThread().isInterrupted());
    }

    @Test
    public void testUnmaskInterruptFlagIsIdempotentWhenPreviouslyInterruptedFalse() {
        // Thread not interrupted, util records previouslyInterrupted == false
        assertFalse(Thread.currentThread().isInterrupted());
        InterruptUtil iu = new InterruptUtil(context);

        // First unmask – no effect
        iu.unmaskInterruptFlag();
        assertFalse(Thread.currentThread().isInterrupted());

        // Second unmask – still no effect
        iu.unmaskInterruptFlag();
        assertFalse(Thread.currentThread().isInterrupted());
    }
}
