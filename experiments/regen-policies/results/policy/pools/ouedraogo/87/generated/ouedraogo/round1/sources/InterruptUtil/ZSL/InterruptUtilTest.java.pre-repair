package ch.qos.logback.core.util;

import ch.qos.logback.core.Context;
import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.CoreMatchers.containsString;
import static org.hamcrest.MatcherAssert.assertThat;

/**
 * Comprehensive tests for {@link InterruptUtil}.
 *
 * The tests cover the three possible execution paths:
 * <ul>
 *   <li>the current thread was already interrupted when the {@code InterruptUtil}
 *       instance was created – the interrupt flag must be cleared by {@code maskInterruptFlag()}
 *       and restored by {@code unmaskInterruptFlag()};</li>
 *   <li>the current thread was *not* interrupted when the instance was created – both
 *       methods must be no‑ops;</li>
 *   <li>the case where {@code Thread.interrupt()} throws a {@link SecurityException};
 *       the exception must be caught and an error recorded via {@code addError(...)}.</li>
 * </ul>
 *
 * A concrete {@code Context} implementation is not required for the behaviour under test,
 * therefore {@code null} is passed to the constructor.
 */
public class InterruptUtilTest {

    private SecurityManager originalSecurityManager;

    @Before
    public void setUp() {
        // Ensure a clean interrupt state before each test.
        Thread.interrupted(); // clears the flag if set
        originalSecurityManager = System.getSecurityManager();
    }

    @After
    public void tearDown() {
        // Clean up any interrupt flag that may have been left set.
        Thread.interrupted();
        // Restore the original security manager (if any).
        System.setSecurityManager(originalSecurityManager);
    }

    /**
     * When the thread is already interrupted at construction time,
     * {@code maskInterruptFlag()} must clear the flag and {@code unmaskInterruptFlag()}
     * must set it again.
     */
    @Test
    public void testMaskAndUnmaskWhenThreadInitiallyInterrupted() {
        // Arrange: interrupt the current thread *before* creating the util.
        Thread.currentThread().interrupt();
        assertTrue(Thread.currentThread().isInterrupted());

        InterruptUtil util = new InterruptUtil(null);

        // Act: mask the interrupt flag.
        util.maskInterruptFlag();

        // Assert: the flag must be cleared.
        assertFalse(Thread.currentThread().isInterrupted());

        // Act: unmask – the flag should be restored.
        util.unmaskInterruptFlag();

        // Assert: the thread is interrupted again.
        assertTrue(Thread.currentThread().isInterrupted());

        // Clean up for other tests.
        Thread.interrupted();
    }

    /**
     * When the thread is *not* interrupted at construction time,
     * both methods must leave the interrupt flag untouched.
     */
    @Test
    public void testMaskAndUnmaskWhenThreadNotInitiallyInterrupted() {
        assertFalse(Thread.currentThread().isInterrupted());

        InterruptUtil util = new InterruptUtil(null);

        // mask should be a no‑op.
        util.maskInterruptFlag();
        assertFalse(Thread.currentThread().isInterrupted());

        // unmask should also be a no‑op.
        util.unmaskInterruptFlag();
        assertFalse(Thread.currentThread().isInterrupted());
    }

    /**
     * Sub‑class that captures calls to {@code addError(...)} so that we can
     * verify that a {@link SecurityException} is handled correctly.
     */
    private static class TestInterruptUtil extends InterruptUtil {
        String errorMessage;
        Throwable errorThrowable;

        TestInterruptUtil(Context ctx) {
            super(ctx);
        }

        @Override
        public void addError(String msg, Throwable ex) {
            this.errorMessage = msg;
            this.errorThrowable = ex;
        }

        @Override
        public void addError(String msg) {
            this.errorMessage = msg;
        }
    }

    /**
     * Simulates a security manager that forbids thread interruption.
     * The {@code SecurityException} thrown by {@code Thread.interrupt()}
     * must be caught inside {@code unmaskInterruptFlag()} and reported via
     * {@code addError(...)}.
     */
    @Test
    public void testUnmaskInterruptSecurityException() {
        // Install a restrictive security manager.
        System.setSecurityManager(new SecurityManager() {
            @Override
            public void checkAccess(Thread t) {
                throw new SecurityException("Interrupt not allowed by test SecurityManager");
            }
        });

        // Arrange: interrupt the thread *before* creating the util so that
        // previouslyInterrupted becomes true.
        Thread.currentThread().interrupt();
        assertTrue(Thread.currentThread().isInterrupted());

        TestInterruptUtil util = new TestInterruptUtil(null);

        // mask should clear the flag (the util knows it was previously interrupted).
        util.maskInterruptFlag();
        assertFalse(Thread.currentThread().isInterrupted());

        // Act: unmask – this will attempt to call Thread.interrupt()
        // which our SecurityManager will reject.
        util.unmaskInterruptFlag();

        // The interrupt flag must remain cleared because the attempt failed.
        assertFalse(Thread.currentThread().isInterrupted());

        // Verify that an error was recorded with the expected message and exception.
        assertNotNull("addError should have been called", util.errorMessage);
        assertThat(util.errorMessage, containsString("Failed to interrupt current thread"));
        assertNotNull("The caught exception should be stored", util.errorThrowable);
        assertTrue(util.errorThrowable instanceof SecurityException);
    }
}
