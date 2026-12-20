package ch.qos.logback.core.util;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.spi.ContextAwareBase;
import ch.qos.logback.core.spi.PropertyContainer;
import ch.qos.logback.core.spi.LifeCycle;
import ch.qos.logback.core.spi.SequenceNumberGenerator;
import ch.qos.logback.core.spi.ConfigurationEventListener;
import ch.qos.logback.core.spi.ConfigurationEvent;
import ch.qos.logback.core.status.StatusManager;
import org.junit.Test;

import java.util.Collections;
import java.util.Map;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.ReentrantLock;
import java.util.concurrent.ScheduledFuture;
import java.util.concurrent.atomic.AtomicReference;

import static org.junit.Assert.*;

public class InterruptUtilTest {

    /**
     * Minimal {@link Context} implementation needed for the tests.
     */
    private static class SimpleContext implements Context {

        private final ReentrantLock configurationLock = new ReentrantLock();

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
            return Collections.emptyMap();
        }

        @Override
        public String getName() {
            return "simple";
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
            return configurationLock;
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

    /**
     * Subclass of {@link InterruptUtil} that records calls to {@code addError}.
     */
    private static class RecordingInterruptUtil extends InterruptUtil {

        private final AtomicReference<String> errorMessage = new AtomicReference<>();
        private final AtomicReference<Throwable> errorThrowable = new AtomicReference<>();

        public RecordingInterruptUtil(Context context) {
            super(context);
        }

        @Override
        public void addError(String msg, Throwable ex) {
            errorMessage.set(msg);
            errorThrowable.set(ex);
            // keep default behaviour (which would forward to the status manager) – not needed for the test
        }

        public String getRecordedMessage() {
            return errorMessage.get();
        }

        public Throwable getRecordedThrowable() {
            return errorThrowable.get();
        }
    }

    /**
     * Helper that guarantees the current thread is *not* interrupted before the
     * supplied {@code runnable} runs and restores the original interrupt state
     * afterwards.
     */
    private void withClearInterrupt(Runnable runnable) {
        boolean wasInterrupted = Thread.interrupted(); // clears flag
        try {
            runnable.run();
        } finally {
            // restore the original state (if it was set)
            if (wasInterrupted) {
                Thread.currentThread().interrupt();
            } else {
                Thread.interrupted(); // ensure cleared
            }
        }
    }

    @Test
    public void testMaskAndUnmaskWhenPreviouslyInterrupted() {
        withClearInterrupt(() -> {
            // Arrange: set interrupt flag **before** constructing the util
            Thread.currentThread().interrupt();
            assertTrue("Thread should be interrupted before construction", Thread.currentThread().isInterrupted());

            InterruptUtil iu = new InterruptUtil(new SimpleContext());

            // Act: mask the flag – should clear it because previouslyInterrupted == true
            iu.maskInterruptFlag();
            assertFalse("Interrupt flag must be cleared after maskInterruptFlag()", Thread.currentThread().isInterrupted());

            // Act: unmask – should re‑set the flag
            iu.unmaskInterruptFlag();
            assertTrue("Interrupt flag must be set again after unmaskInterruptFlag()", Thread.currentThread().isInterrupted());

            // Clean up: clear for next tests
            Thread.interrupted();
        });
    }

    @Test
    public void testMaskAndUnmaskWhenNotPreviouslyInterrupted() {
        withClearInterrupt(() -> {
            // Ensure thread is *not* interrupted before constructing the util
            assertFalse("Thread must start non‑interrupted", Thread.currentThread().isInterrupted());

            InterruptUtil iu = new InterruptUtil(new SimpleContext());

            // Act: mask – should leave the flag untouched (still false)
            iu.maskInterruptFlag();
            assertFalse("Interrupt flag must remain clear after maskInterruptFlag()", Thread.currentThread().isInterrupted());

            // Act: unmask – should also leave flag untouched
            iu.unmaskInterruptFlag();
            assertFalse("Interrupt flag must remain clear after unmaskInterruptFlag()", Thread.currentThread().isInterrupted());
        });
    }

    @Test
    public void testUnmaskHandlesSecurityExceptionAndReportsError() {
        // Save original security manager so we can restore it afterwards
        SecurityManager originalSm = System.getSecurityManager();

        // Security manager that throws SecurityException on any thread‑access check
        SecurityManager throwingSm = new SecurityManager() {
            @Override
            public void checkAccess(Thread t) {
                throw new SecurityException("interrupt not allowed");
            }

            @Override
            public void checkPermission(java.security.Permission perm) {
                // allow everything else
            }
        };

        try {
            System.setSecurityManager(throwingSm);

            withClearInterrupt(() -> {
                // Set interrupt flag before constructing so that previouslyInterrupted == true
                Thread.currentThread().interrupt();
                assertTrue(Thread.currentThread().isInterrupted());

                // Construct a RecordingInterruptUtil so we can capture the error call
                RecordingInterruptUtil iu = new RecordingInterruptUtil(new SimpleContext());

                // Clear the flag via maskInterruptFlag (the code will call Thread.interrupted())
                iu.maskInterruptFlag();
                assertFalse(Thread.currentThread().isInterrupted());

                // Now invoke unmaskInterruptFlag – this will attempt to interrupt and trigger
                // the SecurityException we installed.
                iu.unmaskInterruptFlag();

                // Verify that addError was called with the expected message and exception type
                assertEquals("Failed to interrupt current thread", iu.getRecordedMessage());
                assertNotNull("Throwable should be recorded", iu.getRecordedThrowable());
                assertTrue("Recorded throwable must be a SecurityException",
                        iu.getRecordedThrowable() instanceof SecurityException);

                // Because the interrupt failed, the thread must still be non‑interrupted
                assertFalse("Thread must remain non‑interrupted after failed unmask", Thread.currentThread().isInterrupted());
            });
        } finally {
            // Restore original security manager and clear any lingering interrupt flag
            System.setSecurityManager(originalSm);
            Thread.interrupted(); // ensure flag cleared for subsequent tests
        }
    }

    @Test
    public void testConstructorStoresContext() {
        SimpleContext ctx = new SimpleContext();
        InterruptUtil iu = new InterruptUtil(ctx);
        assertSame("Context passed to constructor must be retrievable via getContext()", ctx, iu.getContext());
    }
}
