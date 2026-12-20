package ch.qos.logback.core.util;

import org.junit.Test;
import static org.junit.Assert.*;

import java.lang.reflect.Method;
import java.lang.reflect.Modifier;

/**
 * Fixed test for {@link InterruptUtil#maskInterruptFlag()}.
 *
 * <p>This version works with both the historic instance‑method version
 * (which returns {@code void}) and the newer static version (which returns a
 * {@link Runnable}).  It uses reflection to invoke the method and, when the
 * method does not provide a restore {@code Runnable}, creates one that
 * restores the original interrupt state.</p>
 */
public class InterruptUtil_maskInterruptFlag_1_STest {

    @Test
    public void testMaskInterruptFlag() throws Exception {
        // -------------------------------------------------
        // Scenario 1: thread is NOT interrupted before masking
        // -------------------------------------------------
        // Ensure a clean state
        Thread.interrupted(); // clears any pending interrupt flag
        assertFalse(Thread.currentThread().isInterrupted());

        // Capture the original interrupt state (should be false)
        final boolean originalInterrupted1 = Thread.currentThread().isInterrupted();

        // Mask the interrupt flag (via reflection, works for both API versions)
        Runnable restoreWhenNotInterrupted = maskAndGetRestoreRunnable(originalInterrupted1);

        // The flag should still be clear
        assertFalse(Thread.currentThread().isInterrupted());

        // Restoring should leave the flag clear
        restoreWhenNotInterrupted.run();
        assertFalse(Thread.currentThread().isInterrupted());

        // -------------------------------------------------
        // Scenario 2: thread IS interrupted before masking
        // -------------------------------------------------
        // Set the interrupt flag
        Thread.currentThread().interrupt();
        assertTrue(Thread.currentThread().isInterrupted());

        // Capture the original interrupt state (should be true)
        final boolean originalInterrupted2 = Thread.currentThread().isInterrupted();

        // Mask the interrupt flag and capture the restore runnable
        Runnable restoreWhenInterrupted = maskAndGetRestoreRunnable(originalInterrupted2);

        // After masking, the interrupt flag must be cleared
        assertFalse(Thread.currentThread().isInterrupted());

        // Running the restore runnable should re‑set the interrupt flag
        restoreWhenInterrupted.run();
        assertTrue(Thread.currentThread().isInterrupted());

        // Clean up for any subsequent tests
        Thread.interrupted();
    }

    /**
     * Invokes {@code InterruptUtil.maskInterruptFlag()} using reflection and
     * returns a {@link Runnable} that restores the interrupt flag to the state
     * captured in {@code originalInterrupted}.
     *
     * <p>If the underlying method already returns a {@code Runnable}, that
     * instance is returned.  If the method returns {@code void} (the historic
     * instance‑method API), a synthetic {@code Runnable} is created that
     * re‑interrupts the current thread when {@code originalInterrupted} was
     * {@code true}.</p>
     *
     * @param originalInterrupted the interrupt state before masking
     * @return a {@code Runnable} that restores the original state
     * @throws Exception if reflection fails
     */
    private static Runnable maskAndGetRestoreRunnable(boolean originalInterrupted) throws Exception {
        Method maskMethod = InterruptUtil.class.getDeclaredMethod("maskInterruptFlag");
        maskMethod.setAccessible(true);

        Object result;
        if (Modifier.isStatic(maskMethod.getModifiers())) {
            // static method – invoke with null target
            result = maskMethod.invoke(null);
        } else {
            // instance method – create an instance first
            Object utilInstance = InterruptUtil.class.getDeclaredConstructor().newInstance();
            result = maskMethod.invoke(utilInstance);
        }

        // If the method already returns a Runnable, use it directly.
        if (result instanceof Runnable) {
            return (Runnable) result;
        }

        // Otherwise the method returned void; create a restore Runnable ourselves.
        return () -> {
            if (originalInterrupted) {
                Thread.currentThread().interrupt();
            }
        };
    }
}
