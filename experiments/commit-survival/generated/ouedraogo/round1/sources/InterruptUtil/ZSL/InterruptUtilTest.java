package ch.qos.logback.core.util;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.status.Status;
import ch.qos.logback.core.status.StatusManager;
import org.junit.After;
import org.junit.Before;
import org.junit.Test;

import java.util.*;
import java.util.concurrent.*;

import static org.junit.Assert.*;

public class InterruptUtilTest {

    // -----------------------------------------------------------------------
    // Simple test doubles for the Logback interfaces
    // -----------------------------------------------------------------------

    /** Minimal {@link Status} implementation that stores a message and an optional throwable. */
    private static class SimpleStatus implements Status {
        private final String message;
        private final Throwable throwable;

        SimpleStatus(String message, Throwable throwable) {
            this.message = message;
            this.throwable = throwable;
        }

        @Override public String getMessage() { return message; }
        @Override public Throwable getThrowable() { return throwable; }
        @Override public Level getLevel() { return Level.ERROR; }
        @Override public long getTimestamp() { return System.currentTimeMillis(); }
        @Override public String toString() { return message; }
    }

    /** Minimal {@link StatusManager} that records added {@link Status} objects. */
    private static class SimpleStatusManager implements StatusManager {
        private final List<Status> statuses = new ArrayList<>();

        @Override public void add(Status status) { statuses.add(status); }

        // The remaining methods are not needed for the tests – provide no‑op
        // implementations so that the class compiles against the interface.
        @Override public List<Status> getCopyOfStatusList() { return new ArrayList<>(statuses); }
        @Override public void addInfo(String msg) { add(new SimpleStatus(msg, null)); }
        @Override public void addInfo(String msg, Throwable ex) { add(new SimpleStatus(msg, ex)); }
        @Override public void addWarn(String msg) { add(new SimpleStatus(msg, null)); }
        @Override public void addWarn(String msg, Throwable ex) { add(new SimpleStatus(msg, ex)); }
        @Override public void addError(String msg) { add(new SimpleStatus(msg, null)); }
        @Override public void addError(String msg, Throwable ex) { add(new SimpleStatus(msg, ex)); }
        @Override public void clear() { statuses.clear(); }
        @Override public boolean contains(Status status) { return statuses.contains(status); }
    }

    /** Minimal {@link Context} implementation that supplies a {@link SimpleStatusManager}. */
    private static class SimpleContext implements Context {
        private final SimpleStatusManager statusManager = new SimpleStatusManager();

        @Override public StatusManager getStatusManager() { return statusManager; }

        // The rest of the Context API is irrelevant for the tests – return safe defaults.
        @Override public Object getObject(String key) { return null; }
        @Override public void putObject(String key, Object value) {}
        @Override public String getProperty(String key) { return null; }
        @Override public void putProperty(String key, String value) {}
        @Override public Map<String, String> getCopyOfPropertyMap() { return Collections.emptyMap(); }
        @Override public String getName() { return "simple-context"; }
        @Override public void setName(String name) {}
        @Override public long getBirthTime() { return System.currentTimeMillis(); }
        @Override public Object getConfigurationLock() { return new Object(); }
        @Override public ScheduledExecutorService getScheduledExecutorService() { return null; }
        @Override public ExecutorService getExecutorService() { return null; }
        @Override public ExecutorService getAlternateExecutorService() { return null; }
        @Override public void register(ch.qos.logback.core.spi.LifeCycle component) {}
        @Override public void addScheduledFuture(ScheduledFuture<?> scheduledFuture) {}
        @Override public ch.qos.logback.core.spi.SequenceNumberGenerator getSequenceNumberGenerator() { return null; }
        @Override public void setSequenceNumberGenerator(ch.qos.logback.core.spi.SequenceNumberGenerator sequenceNumberGenerator) {}
        @Override public void addConfigurationEventListener(ch.qos.logback.core.spi.ConfigurationEventListener listener) {}
        @Override public void fireConfigurationEvent(ch.qos.logback.core.spi.ConfigurationEvent configurationEvent) {}
    }

    // -----------------------------------------------------------------------
    // Helpers for dealing with the thread interrupt flag
    // -----------------------------------------------------------------------

    /** Clears the interrupt flag of the current thread, ignoring the boolean result. */
    private static void clearInterruptFlag() {
        Thread.interrupted(); // static method clears the flag
    }

    /** Returns true if the current thread is interrupted, without clearing the flag. */
    private static boolean isInterrupted() {
        return Thread.currentThread().isInterrupted();
    }

    // -----------------------------------------------------------------------
    // SecurityManager used to provoke a SecurityException from Thread.interrupt()
    // -----------------------------------------------------------------------

    private static class NoInterruptSecurityManager extends SecurityManager {
        @Override public void checkAccess(Thread t) {
            if (t == Thread.currentThread()) {
                throw new SecurityException("interrupt not allowed by test security manager");
            }
        }
        // All other checks are no‑ops – the default implementation of SecurityManager
        // already throws a NullPointerException if a check method is not overridden,
        // so we provide empty bodies for the ones we do not need.
        @Override public void checkPermission(java.security.Permission perm) {}
        @Override public void checkPermission(java.security.Permission perm, Object context) {}
    }

    private SecurityManager originalSecurityManager;

    @Before
    public void setUp() {
        // Ensure a clean interrupt state before each test.
        clearInterruptFlag();
        // Preserve the original security manager so we can restore it later.
        originalSecurityManager = System.getSecurityManager();
    }

    @After
    public void tearDown() {
        // Clean up: clear the interrupt flag and restore any custom security manager.
        clearInterruptFlag();
        System.setSecurityManager(originalSecurityManager);
    }

    // -----------------------------------------------------------------------
    // Test cases
    // -----------------------------------------------------------------------

    /** When the thread is *not* previously interrupted, maskInterruptFlag() must leave the flag untouched. */
    @Test
    public void testMaskDoesNothingWhenNotPreviouslyInterrupted() {
        assertFalse("pre‑condition: thread must not be interrupted", isInterrupted());

        SimpleContext ctx = new SimpleContext();
        InterruptUtil util = new InterruptUtil(ctx);

        // maskInterruptFlag should be a no‑op
        util.maskInterruptFlag();

        assertFalse("interrupt flag should remain cleared after maskInterruptFlag()", isInterrupted());

        // unmaskInterruptFlag should also be a no‑op
        util.unmaskInterruptFlag();

        assertFalse("interrupt flag should remain cleared after unmaskInterruptFlag()", isInterrupted());
    }

    /** When the thread *was* previously interrupted, maskInterruptFlag() must clear the flag. */
    @Test
    public void testMaskClearsPreviouslyInterruptedFlag() {
        // Simulate a previously‑interrupted thread
        Thread.currentThread().interrupt();
        assertTrue("pre‑condition: thread must be interrupted", isInterrupted());

        SimpleContext ctx = new SimpleContext();
        InterruptUtil util = new InterruptUtil(ctx);

        // maskInterruptFlag should clear the flag
        util.maskInterruptFlag();

        assertFalse("interrupt flag must be cleared after maskInterruptFlag()", isInterrupted());

        // unmaskInterruptFlag should restore the flag
        util.unmaskInterruptFlag();

        assertTrue("interrupt flag must be restored after unmaskInterruptFlag()", isInterrupted());

        // Clean up for subsequent tests
        clearInterruptFlag();
    }

    /** When a SecurityException occurs while restoring the flag, an error status must be recorded. */
    @Test
    public void testUnmaskHandlesSecurityExceptionAndLogsError() {
        // Ensure we start from a clean state
        clearInterruptFlag();

        // 1. Interrupt the current thread so that previouslyInterrupted will be true.
        Thread.currentThread().interrupt();
        assertTrue(isInterrupted());

        // 2. Install the restrictive SecurityManager that throws on interrupt().
        System.setSecurityManager(new NoInterruptSecurityManager());

        SimpleContext ctx = new SimpleContext();
        InterruptUtil util = new InterruptUtil(ctx);

        // 3. Clear the flag *before* calling unmaskInterruptFlag() so that we can observe the effect.
        clearInterruptFlag();
        assertFalse(isInterrupted());

        // 4. Call unmaskInterruptFlag – it should attempt to interrupt, receive a SecurityException,
        //    and record an error via addError().
        util.unmaskInterruptFlag();

        // 5. Verify that the interrupt flag is still cleared (because the interrupt failed).
        assertFalse("interrupt flag must remain cleared after SecurityException", isInterrupted());

        // 6. Verify that an error status was added with the expected message.
        SimpleStatusManager sm = (SimpleStatusManager) ctx.getStatusManager();
        boolean found = sm.getCopyOfStatusList().stream()
                .anyMatch(status -> status.getMessage() != null &&
                        status.getMessage().contains("Failed to interrupt current thread"));
        assertTrue("An error status containing the expected message should have been recorded", found);
    }
}
