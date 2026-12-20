package ch.qos.logback.core.util;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.status.Status;
import ch.qos.logback.core.status.StatusManager;
import org.junit.After;
import org.junit.Before;
import org.junit.Test;

import java.security.Permission;
import java.util.ArrayList;
import java.util.List;

import static org.junit.Assert.*;

public class InterruptUtilTest {

    /* --------------------------------------------------------------------- */
    /* Helper classes                                                       */
    /* --------------------------------------------------------------------- */

    /** Minimal Context implementation that only supplies a StatusManager. */
    private static class SimpleContext implements Context {
        private final SimpleStatusManager statusManager = new SimpleStatusManager();

        @Override public StatusManager getStatusManager() { return statusManager; }
        @Override public Object getObject(String key) { return null; }
        @Override public void putObject(String key, Object value) {}
        @Override public String getProperty(String key) { return null; }
        @Override public void putProperty(String key, String value) {}
        @Override public java.util.Map<String, String> getCopyOfPropertyMap() { return null; }
        @Override public String getName() { return null; }
        @Override public void setName(String name) {}
        @Override public long getBirthTime() { return 0L; }
        @Override public java.util.concurrent.locks.ReentrantLock getConfigurationLock() { return null; }
        @Override public java.util.concurrent.ScheduledExecutorService getScheduledExecutorService() { return null; }
        @Override public java.util.concurrent.ExecutorService getExecutorService() { return null; }
        @Override public java.util.concurrent.ExecutorService getAlternateExecutorService() { return null; }
        @Override public void register(ch.qos.logback.core.spi.LifeCycle component) {}
        @Override public void addScheduledFuture(java.util.concurrent.ScheduledFuture<?> scheduledFuture) {}
        @Override public ch.qos.logback.core.spi.SequenceNumberGenerator getSequenceNumberGenerator() { return null; }
        @Override public void setSequenceNumberGenerator(ch.qos.logback.core.spi.SequenceNumberGenerator sequenceNumberGenerator) {}
        @Override public void addConfigurationEventListener(ch.qos.logback.core.spi.ConfigurationEventListener listener) {}
        @Override public void removeConfigurationEventListener(ch.qos.logback.core.spi.ConfigurationEventListener listener) {}
        @Override public void fireConfigurationEvent(ch.qos.logback.core.spi.ConfigurationEvent configurationEvent) {}
    }

    /** Very small StatusManager that records every Status added. */
    private static class SimpleStatusManager implements StatusManager {
        private final List<Status> statuses = new ArrayList<>();

        @Override public void add(Status status) { statuses.add(status); }
        // The remaining methods are not needed for the tests.
        @Override public void addInfo(String msg) {}
        @Override public void addInfo(String msg, Throwable ex) {}
        @Override public void addWarn(String msg) {}
        @Override public void addWarn(String msg, Throwable ex) {}
        @Override public void addError(String msg) {}
        @Override public void addError(String msg, Throwable ex) {}
        @Override public int getCount() { return statuses.size(); }
        @Override public List<Status> getCopyOfStatusList() { return new ArrayList<>(statuses); }
        @Override public void add(Status status, int i) {}
    }

    private SimpleContext context;

    /** Preserve the original SecurityManager so we can restore it after the special test. */
    private SecurityManager originalSecurityManager;

    @Before
    public void setUp() {
        context = new SimpleContext();
        // Make sure the test thread starts in a clean (non‑interrupted) state.
        Thread.interrupted(); // clears any pending flag
    }

    @After
    public void tearDown() {
        // Clear interrupt flag for the next test.
        Thread.interrupted();

        // Restore any SecurityManager we may have replaced.
        if (originalSecurityManager != null) {
            System.setSecurityManager(originalSecurityManager);
            originalSecurityManager = null;
        }
    }

    /* --------------------------------------------------------------------- */
    /* 1️⃣ Constructor – indirect verification through later behaviour       */
    /* --------------------------------------------------------------------- */

    @Test
    public void constructor_capturesInterruptState_whenThreadInterrupted() {
        Thread.currentThread().interrupt(); // set flag before construction
        InterruptUtil util = new InterruptUtil(context);

        // mask should clear the flag because previouslyInterrupted == true
        util.maskInterruptFlag();
        assertFalse("Interrupt flag must be cleared after maskInterruptFlag()", Thread.interrupted());

        // unmask must restore the flag
        util.unmaskInterruptFlag();
        assertTrue("Interrupt flag must be restored after unmaskInterruptFlag()", Thread.currentThread().isInterrupted());

        // clean up for other tests
        Thread.interrupted();
    }

    @Test
    public void constructor_capturesInterruptState_whenThreadNotInterrupted() {
        assertFalse("Test thread must start non‑interrupted", Thread.currentThread().isInterrupted());
        InterruptUtil util = new InterruptUtil(context);

        // mask should leave the flag untouched
        util.maskInterruptFlag();
        assertFalse("Interrupt flag must stay cleared after maskInterruptFlag()", Thread.currentThread().isInterrupted());

        // unmask must NOT set the flag because previouslyInterrupted == false
        util.unmaskInterruptFlag();
        assertFalse("Interrupt flag must stay cleared after unmaskInterruptFlag()", Thread.currentThread().isInterrupted());
    }

    /* --------------------------------------------------------------------- */
    /* 2️⃣ maskInterruptFlag() – normal paths                                 */
    /* --------------------------------------------------------------------- */

    @Test
    public void maskInterruptFlag_clearsFlag_whenPreviouslyInterrupted() {
        Thread.currentThread().interrupt();               // set before ctor
        InterruptUtil util = new InterruptUtil(context);

        // At this point the flag is still set (the ctor only *records* the state)
        assertTrue(Thread.currentThread().isInterrupted());

        util.maskInterruptFlag();

        // The call must have cleared the flag
        assertFalse("Interrupt flag should be cleared by maskInterruptFlag()", Thread.currentThread().isInterrupted());

        // clean up
        Thread.interrupted();
    }

    @Test
    public void maskInterruptFlag_doesNothing_whenNotPreviouslyInterrupted() {
        assertFalse("Pre‑condition: thread not interrupted", Thread.currentThread().isInterrupted());
        InterruptUtil util = new InterruptUtil(context);

        util.maskInterruptFlag();

        // Flag must remain cleared
        assertFalse("Interrupt flag must stay cleared when maskInterruptFlag() is called on a non‑interrupted ctor", Thread.currentThread().isInterrupted());
    }

    /* --------------------------------------------------------------------- */
    /* 3️⃣ unmaskInterruptFlag() – normal paths                               */
    /* --------------------------------------------------------------------- */

    @Test
    public void unmaskInterruptFlag_restoresFlag_whenPreviouslyInterrupted() {
        Thread.currentThread().interrupt();               // set before ctor
        InterruptUtil util = new InterruptUtil(context);

        // First clear it with mask (simulating typical usage)
        util.maskInterruptFlag();
        assertFalse(Thread.currentThread().isInterrupted());

        // Now unmask – should re‑set the flag
        util.unmaskInterruptFlag();
        assertTrue("Interrupt flag must be re‑set by unmaskInterruptFlag()", Thread.currentThread().isInterrupted());

        // clean up
        Thread.interrupted();
    }

    @Test
    public void unmaskInterruptFlag_doesNothing_whenNotPreviouslyInterrupted() {
        assertFalse(Thread.currentThread().isInterrupted());
        InterruptUtil util = new InterruptUtil(context);

        util.unmaskInterruptFlag();

        assertFalse("Interrupt flag must stay cleared when unmaskInterruptFlag() is called on a ctor that saw no interrupt", Thread.currentThread().isInterrupted());
    }

    /* --------------------------------------------------------------------- */
    /* 4️⃣ unmaskInterruptFlag() – SecurityException handling                 */
    /* --------------------------------------------------------------------- */

    @Test
    public void unmaskInterruptFlag_handlesSecurityException_andLogsError() {
        // 1️⃣ Arrange – make the thread look “previously interrupted”
        Thread.currentThread().interrupt();
        InterruptUtil util = new InterruptUtil(context);

        // 2️⃣ Clear the flag so that unmask will actually call Thread.interrupt()
        util.maskInterruptFlag();
        assertFalse(Thread.currentThread().isInterrupted());

        // 3️⃣ Install a SecurityManager that rejects interrupt()
        originalSecurityManager = System.getSecurityManager(); // save original
        System.setSecurityManager(new SecurityManager() {
            @Override public void checkPermission(Permission perm) {
                // allow everything else
            }
            @Override public void checkAccess(Thread t) {
                throw new SecurityException("interrupt not allowed");
            }
        });

        // 4️⃣ Act – invoke unmaskInterruptFlag, which should now hit the catch block
        util.unmaskInterruptFlag();

        // 5️⃣ Assert – the flag is still not set (interrupt failed)
        assertFalse("Interrupt flag must remain cleared after SecurityException", Thread.currentThread().isInterrupted());

        // 6️⃣ Verify that an error status was recorded
        SimpleStatusManager sm = (SimpleStatusManager) context.getStatusManager();
        List<Status> errors = sm.getCopyOfStatusList();
        assertFalse("At least one status must have been added", errors.isEmpty());

        boolean found = errors.stream()
                .anyMatch(st -> st.getMessage() != null && st.getMessage().contains("Failed to interrupt current thread"));
        assertTrue("Error message about failing to interrupt must be logged", found);
    }
}
