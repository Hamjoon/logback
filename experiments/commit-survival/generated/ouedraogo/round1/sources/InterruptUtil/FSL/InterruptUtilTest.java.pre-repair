package ch.qos.logback.core.util;

import org.junit.After;
import org.junit.Before;
import org.junit.Test;

import static org.junit.Assert.*;

public class InterruptUtilTest {

    /**
     * Ensure the current thread is not left in an interrupted state after each test.
     */
    @After
    public void tearDown() {
        // Clear any interrupt flag that might have been set during a test.
        Thread.interrupted();
    }

    /**
     * When the thread is already interrupted at construction time,
     * {@code maskInterruptFlag()} must clear the flag and {@code unmaskInterruptFlag()}
     * must restore it.
     */
    @Test
    public void testMaskAndUnmaskWhenPreviouslyInterrupted() {
        // Arrange: interrupt the current thread **before** creating the util.
        Thread.currentThread().interrupt();
        assertTrue("Thread should be interrupted before construction", Thread.currentThread().isInterrupted());

        // The constructor captures the interrupt status.
        InterruptUtil util = new InterruptUtil(null);

        // Act: mask the flag – this should clear the interrupt status.
        util.maskInterruptFlag();
        assertFalse("Interrupt flag should be cleared after maskInterruptFlag()", Thread.currentThread().isInterrupted());

        // Act: unmask the flag – this should set the interrupt status again.
        util.unmaskInterruptFlag();
        assertTrue("Interrupt flag should be restored after unmaskInterruptFlag()", Thread.currentThread().isInterrupted());
    }

    /**
     * When the thread was **not** interrupted at construction time,
     * {@code maskInterruptFlag()} must leave the flag untouched,
     * even if the thread becomes interrupted later.
     */
    @Test
    public void testMaskWhenNotPreviouslyInterruptedAndLaterInterrupted() {
        // Ensure the thread is clean before construction.
        assertFalse("Pre‑condition: thread must not be interrupted", Thread.currentThread().isInterrupted());

        InterruptUtil util = new InterruptUtil(null);
        assertFalse("previouslyInterrupted should be false", util.previouslyInterrupted);

        // Interrupt the thread *after* construction.
        Thread.currentThread().interrupt();
        assertTrue("Thread should be interrupted before maskInterruptFlag()", Thread.currentThread().isInterrupted());

        // maskInterruptFlag must NOT clear the flag because previouslyInterrupted is false.
        util.maskInterruptFlag();
        assertTrue("Interrupt flag must remain set after maskInterruptFlag() when not previously interrupted",
                Thread.currentThread().isInterrupted());

        // unmaskInterruptFlag must also leave the flag as‑is.
        util.unmaskInterruptFlag();
        assertTrue("Interrupt flag must remain set after unmaskInterruptFlag() when not previously interrupted",
                Thread.currentThread().isInterrupted());
    }

    /**
     * Verify that {@code unmaskInterruptFlag()} does **nothing** when the thread
     * was not previously interrupted, even if the thread is currently not
     * interrupted.
     */
    @Test
    public void testUnmaskWhenNotPreviouslyInterruptedAndThreadNotInterrupted() {
        // Ensure clean state.
        assertFalse(Thread.currentThread().isInterrupted());

        InterruptUtil util = new InterruptUtil(null);
        assertFalse(util.previouslyInterrupted);

        // Neither mask nor unmask should change the interrupt status.
        util.maskInterruptFlag();
        assertFalse(Thread.currentThread().isInterrupted());

        util.unmaskInterruptFlag();
        assertFalse(Thread.currentThread().isInterrupted());
    }

    /**
     * The utility must operate only on the thread that created it.
     * This test spawns a separate thread, interrupts it, and ensures that
     * {@code maskInterruptFlag()} called on an {@code InterruptUtil} created in
     * the main thread does **not** affect the other thread.
     */
    @Test
    public void testMaskDoesNotAffectOtherThreads() throws Exception {
        // Main thread is not interrupted.
        assertFalse(Thread.currentThread().isInterrupted());
        final InterruptUtil util = new InterruptUtil(null);
        assertFalse(util.previouslyInterrupted);

        // Worker thread that will be interrupted.
        final Thread worker = new Thread(() -> {
            Thread.currentThread().interrupt(); // set interrupt flag inside worker
            assertTrue("Worker thread should see its own interrupt flag set", Thread.currentThread().isInterrupted());

            // Call maskInterruptFlag on the *main* thread's util (no effect on this thread)
            util.maskInterruptFlag();

            // The worker's interrupt flag must still be set.
            assertTrue("Worker thread's interrupt flag must remain after util.maskInterruptFlag()", Thread.currentThread().isInterrupted());
        });

        worker.start();
        worker.join();
    }

    /**
     * Verify that {@code maskInterruptFlag()} clears the flag only once.
     * Calling it multiple times should leave the thread in a non‑interrupted state.
     */
    @Test
    public void testRepeatedMaskCalls() {
        // Arrange: interrupt before construction.
        Thread.currentThread().interrupt();
        InterruptUtil util = new InterruptUtil(null);
        assertTrue("Pre‑condition: thread must be interrupted", Thread.currentThread().isInterrupted());

        // First mask clears the flag.
        util.maskInterruptFlag();
        assertFalse(Thread.currentThread().isInterrupted());

        // Subsequent masks must keep it cleared.
        util.maskInterruptFlag();
        util.maskInterruptFlag();
        assertFalse(Thread.currentThread().isInterrupted());
    }

    /**
     * Verify that {@code unmaskInterruptFlag()} restores the flag only once.
     * Multiple calls should keep the thread interrupted.
     */
    @Test
    public void testRepeatedUnmaskCalls() {
        // Arrange: interrupt before construction.
        Thread.currentThread().interrupt();
        InterruptUtil util = new InterruptUtil(null);
        util.maskInterruptFlag(); // clear it
        assertFalse(Thread.currentThread().isInterrupted());

        // First unmask restores the flag.
        util.unmaskInterruptFlag();
        assertTrue(Thread.currentThread().isInterrupted());

        // Subsequent unmasks keep it interrupted (no exception, no side‑effect).
        util.unmaskInterruptFlag();
        util.unmaskInterruptFlag();
        assertTrue(Thread.currentThread().isInterrupted());
    }
}
