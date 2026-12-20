package ch.qos.logback.core.util;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.spi.ContextAwareBase;
import ch.qos.logback.core.spi.PropertyContainer;
import ch.qos.logback.core.status.StatusManager;
import ch.qos.logback.core.status.Status;
import ch.qos.logback.core.spi.LifeCycle;
import ch.qos.logback.core.spi.SequenceNumberGenerator;
import ch.qos.logback.core.spi.ConfigurationEventListener;
import ch.qos.logback.core.spi.ConfigurationEvent;

import org.junit.After;
import org.junit.Before;
import org.junit.Test;

import java.security.Permission;
import java.util.Map;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.ScheduledFuture;
import java.util.concurrent.locks.ReentrantLock;

import static org.junit.Assert.*;

public class InterruptUtilTest {

    /** Simple stub implementation of the {@link Context} interface. */
    private static class SimpleContext implements Context {

        @Override
        public StatusManager getStatusManager() {
            return new SimpleStatusManager();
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

    /** Minimal {@link StatusManager} implementation – only needed because the
     *  {@link ContextAwareBase} hierarchy expects one. */
    private static class SimpleStatusManager implements StatusManager {
        @Override
        public void add(Status status) {
            // no‑op for the purpose of the test
        }

        @Override
        public int getCount() {
            return 0;
        }

        @Override
        public int getCountForLevel(int level) {
            return 0;
        }

        @Override
        public java.util.List<Status> getCopyOfStatusList() {
            return java.util.Collections.emptyList();
        }

        @Override
        public void addInfo(String msg) {
        }

        @Override
        public void addInfo(String msg, Throwable ex) {
        }

        @Override
        public void addWarn(String msg) {
        }

        @Override
        public void addWarn(String msg, Throwable ex) {
        }

        @Override
        public void addError(String msg) {
        }

        @Override
        public void addError(String msg, Throwable ex) {
        }
    }

    /** Subclass of {@link InterruptUtil} that records calls to {@code addError}. */
    private static class TestableInterruptUtil extends InterruptUtil {
        String errorMessage;
        Throwable errorThrowable;

        public TestableInterruptUtil(Context context) {
            super(context);
        }

        @Override
        public void addError(String msg, Throwable ex) {
            this.errorMessage = msg;
            this.errorThrowable = ex;
        }
    }

    /** A SecurityManager that throws {@link SecurityException} when a thread
     *  tries to obtain the "modifyThread" runtime permission (which is what
     *  {@code Thread.interrupt()} checks). */
    private static class DenyingSecurityManager extends SecurityManager {
        @Override
        public void checkPermission(Permission perm) {
            // allow everything else
        }

        @Override
        public void checkPermission(Permission perm, Object context) {
            // allow everything else
        }

        @Override
        public void checkAccess(Thread t) {
            // When Thread.interrupt() is called it eventually checks this permission.
            // We simulate denial by throwing a SecurityException.
            throw new SecurityException("Thread modification not allowed");
        }
    }

    private SecurityManager originalSecurityManager;

    @Before
    public void saveSecurityManager() {
        originalSecurityManager = System.getSecurityManager();
    }

    @After
    public void restoreSecurityManagerAndClearInterrupt() {
        System.setSecurityManager(originalSecurityManager);
        // Ensure the test thread is not left interrupted for subsequent tests.
        Thread.interrupted(); // clears the flag if set
    }

    @Test
    public void testMaskInterruptFlagWhenPreviouslyInterrupted() {
        // Arrange: interrupt the current thread before constructing the util.
        Thread.currentThread().interrupt();
        assertTrue("Thread should be interrupted before constructing InterruptUtil",
                Thread.currentThread().isInterrupted());

        InterruptUtil iu = new InterruptUtil(new SimpleContext());

        // Act: mask the flag – it should be cleared because the thread was previously interrupted.
        iu.maskInterruptFlag();

        // Assert: the interrupt status must now be cleared.
        assertFalse("Interrupt flag should be cleared after maskInterruptFlag()", Thread.currentThread().isInterrupted());

        // Act: unmask – this should restore the flag.
        iu.unmaskInterruptFlag();

        // Assert: the flag is set again.
        assertTrue("Interrupt flag should be restored after unmaskInterruptFlag()", Thread.currentThread().isInterrupted());

        // Cleanup for other tests.
        Thread.interrupted(); // clear
    }

    @Test
    public void testMaskInterruptFlagWhenNotPreviouslyInterrupted() {
        // Ensure the thread is not interrupted.
        Thread.interrupted(); // clears any pending flag
        assertFalse(Thread.currentThread().isInterrupted());

        InterruptUtil iu = new InterruptUtil(new SimpleContext());

        // Act: mask – nothing should happen.
        iu.maskInterruptFlag();

        // Assert: still not interrupted.
        assertFalse("Interrupt flag must remain cleared when no prior interrupt", Thread.currentThread().isInterrupted());

        // Act: unmask – also should do nothing.
        iu.unmaskInterruptFlag();

        // Assert: still not interrupted.
        assertFalse("Interrupt flag must remain cleared after unmaskInterruptFlag when no prior interrupt",
                Thread.currentThread().isInterrupted());
    }

    @Test
    public void testUnmaskInterruptFlagHandlesSecurityException() {
        // Arrange: interrupt the thread so that previouslyInterrupted == true.
        Thread.currentThread().interrupt();
        assertTrue(Thread.currentThread().isInterrupted());

        // Install a SecurityManager that denies thread modification.
        System.setSecurityManager(new DenyingSecurityManager());

        TestableInterruptUtil iu = new TestableInterruptUtil(new SimpleContext());

        // Act: attempt to unmask – it should catch SecurityException and invoke addError.
        iu.unmaskInterruptFlag();

        // Assert: addError must have been called.
        assertNotNull("addError should have been invoked", iu.errorMessage);
        assertNotNull("Throwable passed to addError should not be null", iu.errorThrowable);
        assertTrue("Throwable should be a SecurityException",
                iu.errorThrowable instanceof SecurityException);
        assertTrue("Error message should contain context about interrupt failure",
                iu.errorMessage.toLowerCase().contains("interrupt"));

        // The interrupt flag should still be cleared because the interrupt attempt failed.
        assertFalse("Interrupt flag must remain cleared after failed unmaskInterruptFlag",
                Thread.currentThread().isInterrupted());

        // Cleanup: clear interrupt flag (already cleared) and restore SecurityManager.
        Thread.interrupted(); // just in case
    }

    @Test
    public void testUnmaskInterruptFlagDoesNotCallAddErrorWhenNoException() {
        // Arrange: interrupt the thread so that previouslyInterrupted == true.
        Thread.currentThread().interrupt();
        assertTrue(Thread.currentThread().isInterrupted());

        // No custom SecurityManager – default allows interrupt.
        TestableInterruptUtil iu = new TestableInterruptUtil(new SimpleContext());

        // Act: unmask – should succeed without calling addError.
        iu.unmaskInterruptFlag();

        // Assert: no error recorded.
        assertNull("addError should NOT be called when interrupt succeeds", iu.errorMessage);
        assertNull("Throwable should be null when no error occurs", iu.errorThrowable);

        // The interrupt flag must be set again.
        assertTrue("Interrupt flag should be set after successful unmaskInterruptFlag",
                Thread.currentThread().isInterrupted());

        // Cleanup.
        Thread.interrupted(); // clear
    }
}
