package ch.qos.logback.core.util;
import ch.qos.logback.core.spi.ConfigurationEvent;
import ch.qos.logback.core.spi.ConfigurationEventListener;
import ch.qos.logback.core.spi.LifeCycle;
import ch.qos.logback.core.spi.SequenceNumberGenerator;


import ch.qos.logback.core.Context;
import ch.qos.logback.core.spi.ContextAwareBase;
import ch.qos.logback.core.status.StatusManager;
import ch.qos.logback.core.status.Status;
import org.junit.After;
import org.junit.Before;
import org.junit.Test;

import java.util.Collections;
import java.util.Map;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.ScheduledFuture;

import static org.junit.Assert.*;

/**
 * Comprehensive JUnit‑4 test suite for {@link InterruptUtil}.
 *
 * The tests cover:
 * <ul>
 *   <li>Basic behaviour when the current thread is not previously interrupted.</li>
 *   <li>Behaviour when the current thread is already interrupted at construction time
 *       (masking and un‑masking the flag).</li>
 *   <li>Repeated calls to {@code maskInterruptFlag} / {@code unmaskInterruptFlag}.</li>
 *   <li>Handling of a {@link SecurityException} that may be thrown by
 *       {@code Thread.currentThread().interrupt()}.</li>
 * </ul>
 *
 * A minimal {@link Context} implementation is provided inside the test class
 * because {@code InterruptUtil} only needs a context to satisfy the
 * {@link ContextAwareBase} contract – the context itself is not used by the
 * class under test.
 */
public class InterruptUtilTest {

    /** Simple stub implementation of {@link Context}. */
    private static class StubContext implements Context {

        @Override public StatusManager getStatusManager() { return null; }
        @Override public Object getObject(String key) { return null; }
        @Override public void putObject(String key, Object value) { }
        @Override public String getProperty(String key) { return null; }
        @Override public void putProperty(String key, String value) { }
        @Override public Map<String, String> getCopyOfPropertyMap() { return Collections.emptyMap(); }
        @Override public String getName() { return "stub"; }
        @Override public void setName(String name) { }
        @Override public long getBirthTime() { return 0L; }
        @Override public Object getConfigurationLock() { return new Object(); }
        @Override public ScheduledExecutorService getScheduledExecutorService() { return null; }
        @Override public ExecutorService getExecutorService() { return null; }
        @Override public ExecutorService getAlternateExecutorService() { return null; }
        @Override public void register(LifeCycle component) { }
        @Override public void addScheduledFuture(ScheduledFuture<?> scheduledFuture) { }
        @Override public SequenceNumberGenerator getSequenceNumberGenerator() { return null; }
        @Override public void setSequenceNumberGenerator(SequenceNumberGenerator sequenceNumberGenerator) { }
        @Override public void addConfigurationEventListener(ConfigurationEventListener listener) { }
        @Override public void fireConfigurationEvent(ConfigurationEvent configurationEvent) { }
    }

    /** Subclass that records calls to {@code addError} for verification. */
    private static class TestableInterruptUtil extends InterruptUtil {
        private String errorMessage;
        private Throwable errorCause;

        TestableInterruptUtil(Context context) {
            super(context);
        }

        @Override
        public void addError(String msg, Throwable ex) {
            this.errorMessage = msg;
            this.errorCause = ex;
        }

        public String getErrorMessage() {
            return errorMessage;
        }

        public Throwable getErrorCause() {
            return errorCause;
        }
    }

    private Context stubContext;

    @Before
    public void setUp() {
        stubContext = new StubContext();
    }

    @After
    public void tearDown() throws Exception {
        // Ensure the thread is not left in an interrupted state after each test.
        Thread.interrupted(); // clear flag
        // Restore the original security manager if we replaced it.
        if (originalSecurityManager != null) {
            System.setSecurityManager(originalSecurityManager);
            originalSecurityManager = null;
        }
    }

    /** --------------------------------------------------------------------
     *  Public method list (extracted from the class under test)
     *  --------------------------------------------------------------------
     *  1. {@code public InterruptUtil(Context context)}
     *  2. {@code public void maskInterruptFlag()}
     *  3. {@code public void unmaskInterruptFlag()}
     *  --------------------------------------------------------------------
     */

    /** --------------------------------------------------------------------
     *  Basic tests – thread NOT previously interrupted
     *  --------------------------------------------------------------------
     */
    @Test
    public void testMaskAndUnmaskWhenThreadNotInterrupted() {
        // Pre‑condition: current thread must not be interrupted.
        assertFalse(Thread.currentThread().isInterrupted());

        InterruptUtil util = new InterruptUtil(stubContext);

        // maskInterruptFlag should do nothing.
        util.maskInterruptFlag();
        assertFalse(Thread.currentThread().isInterrupted());

        // unmaskInterruptFlag should also do nothing.
        util.unmaskInterruptFlag();
        assertFalse(Thread.currentThread().isInterrupted());
    }

    /** --------------------------------------------------------------------
     *  Edge case – thread IS previously interrupted
     *  --------------------------------------------------------------------
     */
    @Test
    public void testMaskClearsPreviouslySetInterruptFlag() {
        // Interrupt the current thread before constructing the util.
        Thread.currentThread().interrupt();
        assertTrue(Thread.currentThread().isInterrupted());

        InterruptUtil util = new InterruptUtil(stubContext);

        // maskInterruptFlag should clear the flag.
        util.maskInterruptFlag();
        assertFalse(Thread.currentThread().isInterrupted());
    }

    @Test
    public void testUnmaskRestoresInterruptFlagWhenPreviouslyInterrupted() {
        // Interrupt the current thread before constructing the util.
        Thread.currentThread().interrupt();
        assertTrue(Thread.currentThread().isInterrupted());

        InterruptUtil util = new InterruptUtil(stubContext);

        // First clear the flag (mask) – this mimics the typical usage pattern.
        util.maskInterruptFlag();
        assertFalse(Thread.currentThread().isInterrupted());

        // Now unmask – the flag must be set again.
        util.unmaskInterruptFlag();
        assertTrue(Thread.currentThread().isInterrupted());
    }

    /** --------------------------------------------------------------------
     *  Re‑entrancy tests – calling the methods multiple times
     *  --------------------------------------------------------------------
     */
    @Test
    public void testRepeatedMaskCallsDoNotThrow() {
        Thread.currentThread().interrupt(); // set initial state
        InterruptUtil util = new InterruptUtil(stubContext);

        // First mask clears the flag.
        util.maskInterruptFlag();
        assertFalse(Thread.currentThread().isInterrupted());

        // Second mask should be a no‑op and must not re‑set the flag.
        util.maskInterruptFlag();
        assertFalse(Thread.currentThread().isInterrupted());
    }

    @Test
    public void testRepeatedUnmaskCallsAlwaysSetInterrupt() {
        Thread.currentThread().interrupt(); // set initial state
        InterruptUtil util = new InterruptUtil(stubContext);

        // Mask once.
        util.maskInterruptFlag();
        assertFalse(Thread.currentThread().isInterrupted());

        // Unmask – flag becomes true.
        util.unmaskInterruptFlag();
        assertTrue(Thread.currentThread().isInterrupted());

        // Clear it again manually.
        Thread.interrupted();

        // Second unmask – should set it again.
        util.unmaskInterruptFlag();
        assertTrue(Thread.currentThread().isInterrupted());
    }

    /** --------------------------------------------------------------------
     *  SecurityException handling test
     *  --------------------------------------------------------------------
     */
    private SecurityManager originalSecurityManager;

    @Test
    public void testUnmaskHandlesSecurityExceptionAndLogsError() {
        // Install a SecurityManager that forbids thread interruption.
        originalSecurityManager = System.getSecurityManager();
        System.setSecurityManager(new SecurityManager() {
            @Override
            public void checkAccess(Thread t) {
                // Throw SecurityException for any attempt to interrupt a thread.
                throw new SecurityException("interrupt not allowed");
            }

            @Override
            public void checkPermission(java.security.Permission perm) {
                // Allow everything else.
            }
        });

        // Ensure the current thread is interrupted before construction.
        Thread.currentThread().interrupt();
        assertTrue(Thread.currentThread().isInterrupted());

        // Create the testable subclass to capture error logging.
        TestableInterruptUtil util = new TestableInterruptUtil(stubContext);

        // Mask clears the flag.
        util.maskInterruptFlag();
        assertFalse(Thread.currentThread().isInterrupted());

        // Unmask now tries to interrupt and should hit the SecurityManager.
        util.unmaskInterruptFlag();

        // The thread should still not be interrupted because the call failed.
        assertFalse(Thread.currentThread().isInterrupted());

        // Verify that addError was called with the expected message and cause.
        assertEquals("Failed to interrupt current thread", util.getErrorMessage());
        assertNotNull(util.getErrorCause());
        assertTrue(util.getErrorCause() instanceof SecurityException);
    }

    /** --------------------------------------------------------------------
     *  Integration‑style test mimicking the usage example from the Javadoc
     *  --------------------------------------------------------------------
     */
    @Test
    public void testTypicalUsagePattern() throws InterruptedException {
        // Simulate a thread that was already interrupted.
        Thread.currentThread().interrupt();
        assertTrue(Thread.currentThread().isInterrupted());

        InterruptUtil util = new InterruptUtil(stubContext);
        try {
            util.maskInterruptFlag(); // should clear the flag
            assertFalse(Thread.currentThread().isInterrupted());

            // Perform an operation that would normally respect the interrupt flag.
            // Here we simply sleep for a short time; if the flag were set,
            // the sleep would be aborted immediately.
            Thread.sleep(10);
        } finally {
            util.unmaskInterruptFlag(); // should restore the flag
        }

        // After the finally block the thread must be in the interrupted state again.
        assertTrue(Thread.currentThread().isInterrupted());
    }
}
