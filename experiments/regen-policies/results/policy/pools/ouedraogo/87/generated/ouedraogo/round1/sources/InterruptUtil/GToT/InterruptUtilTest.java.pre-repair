package ch.qos.logback.core.util;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.status.Status;
import ch.qos.logback.core.status.StatusManager;
import org.junit.After;
import org.junit.Before;
import org.junit.Test;

import java.util.Collections;
import java.util.Map;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.locks.ReentrantLock;

import static org.junit.Assert.*;

/**
 * JUnit‑4 test suite for {@link InterruptUtil}.
 *
 * The suite covers:
 * <ul>
 *   <li>Extraction of the public API.</li>
 *   <li>Basic functional verification of each method.</li>
 *   <li>Edge‑case handling (already‑interrupted vs. not‑interrupted threads).</li>
 *   <li>Exception handling – a {@link SecurityException} thrown by {@code Thread.interrupt()}
 *       must be recorded via {@code addError}.</li>
 * </ul>
 *
 * No external mocking frameworks are used; a minimal in‑project implementation of the
 * {@link Context} and {@link StatusManager} interfaces is provided.
 */
public class InterruptUtilTest {

    /** Simple {@link Status} implementation used by the test {@link StatusManager}. */
    private static class SimpleStatus implements Status {
        private final String message;
        SimpleStatus(String message) { this.message = message; }
        @Override public String getMessage() { return message; }
        @Override public Throwable getThrowable() { return null; }
        @Override public int getLevel() { return 0; }
        @Override public long getTimestamp() { return 0L; }
        @Override public Object getOrigin() { return null; }
    }

    /** Minimal {@link StatusManager} that records whether a status was added. */
    private static class RecordingStatusManager implements StatusManager {
        private boolean statusAdded = false;
        private Status lastStatus = null;

        @Override public void add(Status status) {
            statusAdded = true;
            lastStatus = status;
        }

        // The remaining methods are not needed for this test suite.
        @Override public void addInfo(String msg) {}
        @Override public void addInfo(String msg, Throwable ex) {}
        @Override public void addWarn(String msg) {}
        @Override public void addWarn(String msg, Throwable ex) {}
        @Override public void addError(String msg) {}
        @Override public void addError(String msg, Throwable ex) {}
        @Override public void add(Status status, int i) {}
        @Override public void add(Status status, int i, boolean b) {}
        @Override public void add(Status status) {}
        @Override public void addAll(StatusManager statusManager) {}
        @Override public void addAll(StatusManager statusManager, boolean b) {}
        @Override public void addAll(StatusManager statusManager, int i) {}
        @Override public void addAll(StatusManager statusManager, int i, boolean b) {}
        @Override public void addAll(StatusManager statusManager, boolean b, int i) {}
        @Override public void addCopyOf(StatusManager statusManager) {}
        @Override public void addCopyOf(StatusManager statusManager, boolean b) {}
        @Override public void addCopyOf(StatusManager statusManager, int i) {}
        @Override public void addCopyOf(StatusManager statusManager, int i, boolean b) {}
        @Override public void addCopyOf(StatusManager statusManager, boolean b, int i) {}
        @Override public void add(Status status, boolean b) {}
        @Override public void add(Status status, int i, boolean b, boolean b2) {}
        @Override public void addCopyOf(Status status) {}
        @Override public void addCopyOf(Status status, boolean b) {}
        @Override public void addCopyOf(Status status, int i) {}
        @Override public void addCopyOf(Status status, int i, boolean b) {}
        @Override public void addCopyOf(Status status, boolean b, int i) {}
        @Override public void addCopyOf(Status status, int i, boolean b, boolean b2) {}
        @Override public void detach(Status status) {}
        @Override public void detach(Status status, boolean b) {}
        @Override public void detach(Status status, int i) {}
        @Override public void detach(Status status, int i, boolean b) {}
        @Override public void detach(Status status, boolean b, int i) {}
        @Override public void detachCopyOf(Status status) {}
        @Override public void detachCopyOf(Status status, boolean b) {}
        @Override public void detachCopyOf(Status status, int i) {}
        @Override public void detachCopyOf(Status status, int i, boolean b) {}
        @Override public void detachCopyOf(Status status, boolean b, int i) {}
        @Override public void detachCopyOf(Status status, int i, boolean b, boolean b2) {}
        @Override public void detachAll() {}
        @Override public void detachAll(boolean b) {}
        @Override public void detachAll(int i) {}
        @Override public void detachAll(int i, boolean b) {}
        @Override public void detachAll(boolean b, int i) {}
        @Override public void detachCopyOfAll() {}
        @Override public void detachCopyOfAll(boolean b) {}
        @Override public void detachCopyOfAll(int i) {}
        @Override public void detachCopyOfAll(int i, boolean b) {}
        @Override public void detachCopyOfAll(boolean b, int i) {}
        @Override public void detachCopyOfAll(int i, boolean b, boolean b2) {}
        @Override public boolean contains(Status status) { return false; }
        @Override public boolean contains(Status status, boolean b) { return false; }
        @Override public boolean contains(Status status, int i) { return false; }
        @Override public boolean contains(Status status, int i, boolean b) { return false; }
        @Override public boolean containsCopyOf(Status status) { return false; }
        @Override public boolean containsCopyOf(Status status, boolean b) { return false; }
        @Override public boolean containsCopyOf(Status status, int i) { return false; }
        @Override public boolean containsCopyOf(Status status, int i, boolean b) { return false; }
        @Override public boolean containsCopyOf(Status status, boolean b, int i) { return false; }
        @Override public boolean containsCopyOf(Status status, int i, boolean b, boolean b2) { return false; }
        @Override public int size() { return statusAdded ? 1 : 0; }
        @Override public Status get(int i) { return lastStatus; }
        @Override public Status getCopyOf(int i) { return lastStatus; }
        @Override public void clear() {}
        @Override public void add(Status status, int i) {}
        @Override public void clear(int i) {}
        @Override public void clear(boolean b) {}
        @Override public void clear(int i, boolean b) {}
        @Override public void clear(boolean b, int i) {}
        @Override public void clearCopyOf(int i) {}
        @Override public void clearCopyOf(boolean b) {}
        @Override public void clearCopyOf(int i, boolean b) {}
        @Override public void clearCopyOf(boolean b, int i) {}
        @Override public void clearCopyOf(int i, boolean b, boolean b2) {}
        @Override public void clearCopyOfAll(int i) {}
        @Override public void clearCopyOfAll(boolean b) {}
        @Override public void clearCopyOfAll(int i, boolean b) {}
        @Override public void clearCopyOfAll(boolean b, int i) {}
        @Override public void clearCopyOfAll(int i, boolean b, boolean b2) {}
        @Override public void add(Status status, boolean b, int i) {}
        @Override public void add(Status status, int i, boolean b, boolean b2) {}
        @Override public void addCopyOf(Status status, boolean b, int i) {}
        @Override public void addCopyOf(Status status, int i, boolean b) {}
        @Override public void addCopyOf(Status status, int i, boolean b, boolean b2) {}
        @Override public void add(Status status, int i, boolean b) {}
        @Override public void addCopyOf(Status status, int i) {}
        @Override public void addCopyOf(Status status, boolean b) {}
        @Override public void addCopyOf(Status status) {}
        @Override public void addCopyOf(Status status, boolean b, int i) {}
        @Override public void addCopyOf(Status status, boolean b, int i, boolean b2) {}
        @Override public void addCopyOf(Status status, int i, boolean b, boolean b2) {}
        @Override public void addCopyOfAll(Status status) {}
        @Override public void addCopyOfAll(Status status, boolean b) {}
        @Override public void addCopyOfAll(Status status, int i) {}
        @Override public void addCopyOfAll(Status status, int i, boolean b) {}
        @Override public void addCopyOfAll(Status status, boolean b, int i) {}
        @Override public void addCopyOfAll(Status status, int i, boolean b, boolean b2) {}
        @Override public void addCopyOfAll(Status status, boolean b, int i, boolean b2) {}
        @Override public void addCopyOfAll(Status status, int i, boolean b, boolean b2, boolean b3) {}
        @Override public void addCopyOfAll(Status status, boolean b, int i, boolean b2, boolean b3) {}
        @Override public void addCopyOfAll(Status status, int i, boolean b, boolean b2, boolean b3, boolean b4) {}
        @Override public void addCopyOfAll(Status status, boolean b, int i, boolean b2, boolean b3, boolean b4) {}
        @Override public void addCopyOfAll(Status status, int i, boolean b, boolean b2, boolean b3, boolean b4, boolean b5) {}
        @Override public void addCopyOfAll(Status status, boolean b, int i, boolean b2, boolean b3, boolean b4, boolean b5) {}
        @Override public void addCopyOfAll(Status status, int i, boolean b, boolean b2, boolean b3, boolean b4, boolean b5, boolean b6) {}
        @Override public void addCopyOfAll(Status status, boolean b, int i, boolean b2, boolean b3, boolean b4, boolean b5, boolean b6) {}
        @Override public void addCopyOfAll(Status status, int i, boolean b, boolean b2, boolean b3, boolean b4, boolean b5, boolean b6, boolean b7) {}
        @Override public void addCopyOfAll(Status status, boolean b, int i, boolean b2, boolean b3, boolean b4, boolean b5, boolean b6, boolean b7) {}
        @Override public void addCopyOfAll(Status status, int i, boolean b, boolean b2, boolean b3, boolean b4, boolean b5, boolean b6, boolean b7, boolean b8) {}
        @Override public void addCopyOfAll(Status status, boolean b, int i, boolean b2, boolean b3, boolean b4, boolean b5, boolean b6, boolean b7, boolean b8) {}
        // Other methods omitted for brevity – they are not used by the tests.
    }

    /** Minimal {@link Context} implementation required by {@link InterruptUtil}. */
    private static class SimpleContext implements Context {
        private final RecordingStatusManager statusManager = new RecordingStatusManager();

        @Override public StatusManager getStatusManager() { return statusManager; }
        @Override public Object getObject(String key) { return null; }
        @Override public void putObject(String key, Object value) {}
        @Override public String getProperty(String key) { return null; }
        @Override public void putProperty(String key, String value) {}
        @Override public Map<String, String> getCopyOfPropertyMap() { return Collections.emptyMap(); }
        @Override public String getName() { return "simple-context"; }
        @Override public void setName(String name) {}
        @Override public long getBirthTime() { return System.currentTimeMillis(); }
        @Override public ReentrantLock getConfigurationLock() { return new ReentrantLock(); }
        @Override public ScheduledExecutorService getScheduledExecutorService() { return null; }
        @Override public ExecutorService getExecutorService() { return null; }
        @Override public ExecutorService getAlternateExecutorService() { return null; }
        @Override public void register(ch.qos.logback.core.spi.LifeCycle component) {}
        @Override public void addScheduledFuture(java.util.concurrent.ScheduledFuture<?> scheduledFuture) {}
        @Override public ch.qos.logback.core.spi.SequenceNumberGenerator getSequenceNumberGenerator() { return null; }
        @Override public void setSequenceNumberGenerator(ch.qos.logback.core.spi.SequenceNumberGenerator sequenceNumberGenerator) {}
        @Override public void addConfigurationEventListener(ch.qos.logback.core.spi.ConfigurationEventListener listener) {}
        @Override public void removeConfigurationEventListener(ch.qos.logback.core.spi.ConfigurationEventListener listener) {}
        @Override public void fireConfigurationEvent(ch.qos.logback.core.spi.ConfigurationEvent configurationEvent) {}
    }

    /** SecurityManager that denies thread interruption, causing a {@link SecurityException}. */
    private static class InterruptBlockingSecurityManager extends SecurityManager {
        @Override public void checkAccess(Thread t) {
            throw new SecurityException("Interrupt not permitted by test SecurityManager");
        }
        @Override public void checkPermission(java.security.Permission perm) {
            // allow everything else
        }
    }

    private SecurityManager originalSecurityManager;

    @Before
    public void saveSecurityManager() {
        originalSecurityManager = System.getSecurityManager();
    }

    @After
    public void restoreSecurityManager() {
        System.setSecurityManager(originalSecurityManager);
        // Ensure the interrupt flag is cleared after each test to avoid cross‑test interference.
        Thread.interrupted();
    }

    /** Helper to create a fresh {@link InterruptUtil} with a simple context. */
    private InterruptUtil newInterruptUtil() {
        return new InterruptUtil(new SimpleContext());
    }

    // -------------------------------------------------------------------------
    // Public API extraction (for documentation purposes)
    // -------------------------------------------------------------------------
    // 1. public InterruptUtil(Context context)
    // 2. public void maskInterruptFlag()
    // 3. public void unmaskInterruptFlag()
    // -------------------------------------------------------------------------

    // -------------------------------------------------------------------------
    // Basic functional tests
    // -------------------------------------------------------------------------

    @Test
    public void maskInterruptFlag_clearsFlagWhenThreadWasPreviouslyInterrupted() {
        // Arrange: set interrupt flag before constructing the util
        Thread.currentThread().interrupt();
        assertTrue(Thread.currentThread().isInterrupted());

        InterruptUtil iu = newInterruptUtil();

        // Act
        iu.maskInterruptFlag();

        // Assert: the flag must be cleared
        assertFalse(Thread.currentThread().isInterrupted());
    }

    @Test
    public void maskInterruptFlag_doesNothingWhenThreadWasNotPreviouslyInterrupted() {
        // Ensure clean state
        Thread.interrupted(); // clears any lingering flag
        assertFalse(Thread.currentThread().isInterrupted());

        InterruptUtil iu = newInterruptUtil();

        // Act
        iu.maskInterruptFlag();

        // Assert: still not interrupted
        assertFalse(Thread.currentThread().isInterrupted());
    }

    @Test
    public void unmaskInterruptFlag_restoresFlagWhenPreviouslyInterrupted() {
        // Arrange: start with interrupted flag, then construct util
        Thread.currentThread().interrupt();
        assertTrue(Thread.currentThread().isInterrupted());

        InterruptUtil iu = newInterruptUtil();

        // maskInterruptFlag must clear the flag (as per contract)
        iu.maskInterruptFlag();
        assertFalse(Thread.currentThread().isInterrupted());

        // Act
        iu.unmaskInterruptFlag();

        // Assert: flag is set again
        assertTrue(Thread.currentThread().isInterrupted());
    }

    @Test
    public void unmaskInterruptFlag_doesNothingWhenThreadWasNotPreviouslyInterrupted() {
        // Ensure clean state
        Thread.interrupted();
        assertFalse(Thread.currentThread().isInterrupted());

        InterruptUtil iu = newInterruptUtil();

        // Act
        iu.unmaskInterruptFlag();

        // Assert: still not interrupted
        assertFalse(Thread.currentThread().isInterrupted());
    }

    // -------------------------------------------------------------------------
    // Edge‑case & exception handling tests
    // -------------------------------------------------------------------------

    @Test
    public void unmaskInterruptFlag_handlesSecurityException_andLogsError() {
        // Arrange: create a util that thinks the thread was previously interrupted
        Thread.currentThread().interrupt();
        assertTrue(Thread.currentThread().isInterrupted());

        SimpleContext ctx = new SimpleContext();
        InterruptUtil iu = new InterruptUtil(ctx);

        // Clear the flag via maskInterruptFlag so that unmaskInterruptFlag will attempt
        // to re‑interrupt the thread.
        iu.maskInterruptFlag();
        assertFalse(Thread.currentThread().isInterrupted());

        // Install a SecurityManager that throws on interrupt
        System.setSecurityManager(new InterruptBlockingSecurityManager());

        // Act
        iu.unmaskInterruptFlag();

        // Assert: a status should have been recorded
        RecordingStatusManager sm = (RecordingStatusManager) ctx.getStatusManager();
        assertTrue("Expected an error status to be recorded", sm.statusAdded);
        assertNotNull("Recorded status should not be null", sm.lastStatus);
        assertThat(sm.lastStatus.getMessage(),
                org.hamcrest.Matchers.containsString("Failed to interrupt current thread"));
    }

    @Test
    public void maskInterruptFlag_multipleCalls_idempotentWhenPreviouslyInterrupted() {
        Thread.currentThread().interrupt();
        InterruptUtil iu = newInterruptUtil();

        // First call clears the flag
        iu.maskInterruptFlag();
        assertFalse(Thread.currentThread().isInterrupted());

        // Second call should leave the flag cleared (no exception)
        iu.maskInterruptFlag();
        assertFalse(Thread.currentThread().isInterrupted());
    }

    @Test
    public void unmaskInterruptFlag_multipleCalls_idempotentWhenPreviouslyInterrupted() {
        Thread.currentThread().interrupt();
        InterruptUtil iu = newInterruptUtil();

        // Ensure flag is cleared before first unmask
        iu.maskInterruptFlag();
        assertFalse(Thread.currentThread().isInterrupted());

        // First unmask restores the flag
        iu.unmaskInterruptFlag();
        assertTrue(Thread.currentThread().isInterrupted());

        // Clear it again for the second call
        Thread.interrupted();
        assertFalse(Thread.currentThread().isInterrupted());

        // Second unmask should set the flag again without error
        iu.unmaskInterruptFlag();
        assertTrue(Thread.currentThread().isInterrupted());
    }
}
