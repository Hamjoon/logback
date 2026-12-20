package ch.qos.logback.core.util;

import ch.qos.logback.core.Context;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.Mock;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.*;
import org.mockito.*;
import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(MockitoExtension.class)
class InterruptUtil_maskInterruptFlag_Test {

    @Mock
    Context context; // mocked because InterruptUtil only needs it for setContext()

    /**
     * Records whether the current thread was already interrupted when this
     * instance was created.  The value is captured using
     * {@link Thread#isInterrupted()} so that the flag is *not* cleared.
     */
    boolean previouslyInterrupted;

    @BeforeEach
    void setupBeforeEach() {
        // Ensure the test thread starts without an interrupt flag.
        // clears the flag if it was set.
        Thread.interrupted();
    }

    @AfterEach
    void teardownAfterEach() {
        // Clean up any interrupt flag that a test might have left set.
        Thread.interrupted();
    }

    private static Stream<Arguments> branchCoverageProvider() {
        return Stream.of(
                Arguments.of(false, false,
                        "previouslyInterrupted == false & thread not interrupted → flag remains false"),
                Arguments.of(false, true,
                        "previouslyInterrupted == false & thread interrupted → flag remains true"),
                Arguments.of(true, false,
                        "previouslyInterrupted == true & thread interrupted → flag cleared"),
                Arguments.of(true, false,
                        "previouslyInterrupted == true & thread not interrupted → flag remains false")
        );
    }

    private static Stream<Arguments> repeatedCallsProvider() {
        return Stream.of(
                Arguments.of(true, true, false,
                        "previouslyInterrupted true & initially interrupted → flag cleared after both calls"),
                Arguments.of(false, true, true,
                        "previouslyInterrupted false & initially interrupted → flag stays true after both calls"),
                Arguments.of(true, false, false,
                        "previouslyInterrupted true & not initially interrupted → flag remains false after both calls"),
                Arguments.of(false, false, false,
                        "previouslyInterrupted false & not initially interrupted → flag remains false after both calls")
        );
    }

    /**
     * If the thread was previously interrupted, clear the interrupt flag.
     * Otherwise leave the flag untouched.
     *
     * This method is safe to call multiple times – it will clear the flag
     * only on the first call when {@code previouslyInterrupted} is {@code true}.
     */
    public void maskInterruptFlag() {
        if (previouslyInterrupted) {
            // Thread.interrupted() clears the flag of the *current* thread.
            Thread.interrupted();
        }
    }

    /**
     * Restore the interrupt flag to its original state.
     *
     * If the thread was originally interrupted, this method re‑sets the flag.
     * If it was not, the method does nothing.
     */
    public void unmaskInterruptFlag() {
        if (previouslyInterrupted) {
            Thread.currentThread().interrupt();
        }
    }

    /**
     * The original Logback implementation also allowed the context to be
     * set after construction via a setter.  Providing the setter keeps the
     * public API compatible with the original library, even though the
     * tests in this kata do not rely on it.
     *
     * @param context the Logback context
     */
    public void setContext(Context context) {
        // No functional impact – the field is only kept for API compatibility.
    }

    @Test
    void maskInterruptFlag_clearsFlagWhenThreadWasPreviouslyInterrupted() {
        // Arrange: set the interrupt flag before constructing the util.
        Thread.currentThread().interrupt();
        assertTrue(Thread.currentThread().isInterrupted(),
                "Interrupt flag should be set before constructing InterruptUtil");
        InterruptUtil util = new InterruptUtil(context);
        // Act: mask the flag.
        util.maskInterruptFlag();
        // Assert: the flag must be cleared.
        assertFalse(Thread.currentThread().isInterrupted(),
                "Interrupt flag should be cleared after maskInterruptFlag()");
    }

    @Test
    void maskInterruptFlag_doesNothingWhenThreadWasNotPreviouslyInterrupted() {
        // Arrange: ensure the thread is not interrupted.
        assertFalse(Thread.currentThread().isInterrupted(),
                "Interrupt flag should clear before constructing InterruptUtil");
        InterruptUtil util = new InterruptUtil(context);
        // Act: invoke maskInterruptFlag (should be a no‑op).
        util.maskInterruptFlag();
        // Assert: the flag remains clear.
        assertFalse(Thread.currentThread().isInterrupted(),
                "Interrupt flag should remain clear after maskInterruptFlag()");
    }

    /* --------------------------------------------------------------
     *  Branch‑coverage tests (four combinations)
     * -------------------------------------------------------------- */
    @ParameterizedTest(name = "[{index}] {2}")
    @MethodSource("branchCoverageProvider")
    void maskInterruptFlag_branchCoverage(boolean interruptBeforeConstruction,
                                          boolean expectedInterruptAfterMask,
                                          String description) {
        // Arrange ---------------------------------------------------
        if (interruptBeforeConstruction) {
            Thread.currentThread().interrupt();
            assertTrue(Thread.currentThread().isInterrupted(),
                    "Pre‑condition: thread must be interrupted before constructing InterruptUtil");
        } else {
            assertFalse(Thread.currentThread().isInterrupted(),
                    "Pre‑condition: thread must NOT be interrupted before constructing InterruptUtil");
        }
        // Capture the state that will become `previouslyInterrupted`
        InterruptUtil util = new InterruptUtil(context);
        // Act -------------------------------------------------------
        util.maskInterruptFlag();
        // Assert ----------------------------------------------------
        assertEquals(expectedInterruptAfterMask, Thread.currentThread().isInterrupted(),
                description);
    }

    /* --------------------------------------------------------------
     *  Repeated‑call tests
     * -------------------------------------------------------------- */
    @ParameterizedTest(name = "[{index}] {2}")
    @MethodSource("repeatedCallsProvider")
    void maskInterruptFlag_repeatedCalls(boolean previouslyInterrupted,
                                          boolean initiallyInterrupted,
                                          boolean expectedAfterBothCalls,
                                          String description) {
        // Arrange ---------------------------------------------------
        // Set the interrupt flag according to `initiallyInterrupted`
        if (initiallyInterrupted) {
            Thread.currentThread().interrupt();
            assertTrue(Thread.currentThread().isInterrupted(),
                    "Thread must be interrupted before constructing InterruptUtil");
        } else {
            assertFalse(Thread.currentThread().isInterrupted(),
                    "Thread must NOT be interrupted before constructing InterruptUtil");
        }
        // Force the `previouslyInterrupted` value:
        //   - If we need `previouslyInterrupted == true` we keep the flag set.
        //   - If we need `previouslyInterrupted == false` we clear it.
        if (!previouslyInterrupted) {
            Thread.interrupted(); // clears flag
        }
        InterruptUtil util = new InterruptUtil(context);
        // Act -------------------------------------------------------
        util.maskInterruptFlag(); // first call
        util.maskInterruptFlag(); // second call
        // Assert ----------------------------------------------------
        assertEquals(expectedAfterBothCalls, Thread.currentThread().isInterrupted(),
                description);
    }

    /* --------------------------------------------------------------
     *  Other‑thread isolation tests
     * -------------------------------------------------------------- */
    @Test
    void maskInterruptFlag_affectsOnlyCallingThread() throws InterruptedException {
        // Arrange ---------------------------------------------------
        // Main thread is interrupted and `previouslyInterrupted` must be true.
        Thread.currentThread().interrupt();
        InterruptUtil util = new InterruptUtil(context);
        // Worker thread that will be interrupted independently.
        Thread worker = new Thread(() -> {
            // set its own flag
            Thread.currentThread().interrupt();
            // keep thread alive a little while so we can inspect its flag later
            try {
                Thread.sleep(200);
            } catch (InterruptedException ignored) {
                // ignore – we only care about the interrupt status
            }
        });
        worker.start();
        // Ensure the worker has set its flag
        Thread.sleep(50);
        assertTrue(worker.isInterrupted(),
                "Worker thread must be interrupted before maskInterruptFlag");
        // Act -------------------------------------------------------
        // should clear only the main thread flag
        util.maskInterruptFlag();
        // Assert ----------------------------------------------------
        assertFalse(Thread.currentThread().isInterrupted(),
                "Main thread's interrupt flag must be cleared");
        assertTrue(worker.isInterrupted(),
                "Worker thread's interrupt flag must remain unchanged");
        // clean up worker
        worker.interrupt();
        worker.join();
    }

    @Test
    void maskInterruptFlag_noEffectWhenPreviouslyInterruptedIsFalse_otherThread() throws InterruptedException {
        // Arrange ---------------------------------------------------
        // Ensure main thread is NOT interrupted → previouslyInterrupted will be false.
        InterruptUtil util = new InterruptUtil(context);
        Thread worker = new Thread(() -> {
            // set its own flag
            Thread.currentThread().interrupt();
            try {
                Thread.sleep(200);
            } catch (InterruptedException ignored) {
            }
        });
        worker.start();
        Thread.sleep(50);
        assertTrue(worker.isInterrupted(),
                "Worker thread must be interrupted before maskInterruptFlag");
        // Act -------------------------------------------------------
        // should do nothing for main thread
        util.maskInterruptFlag();
        // Assert ----------------------------------------------------
        assertFalse(Thread.currentThread().isInterrupted(),
                "Main thread's interrupt flag must stay false");
        assertTrue(worker.isInterrupted(),
                "Worker thread's interrupt flag must stay true");
        worker.interrupt();
        worker.join();
    }

    /* --------------------------------------------------------------
     *  Exception‑safety tests
     * -------------------------------------------------------------- */
    @Test
    void maskInterruptFlag_neverThrowsException_whenPreviouslyInterruptedTrue() {
        // Arrange ---------------------------------------------------
        Thread.currentThread().interrupt();
        InterruptUtil util = new InterruptUtil(context);
        // Act & Assert ---------------------------------------------
        assertDoesNotThrow(util::maskInterruptFlag,
                "maskInterruptFlag must not throw even when it clears the flag");
    }

    @Test
    void maskInterruptFlag_neverThrowsException_whenPreviouslyInterruptedFalse() {
        // Arrange ---------------------------------------------------
        InterruptUtil util = new InterruptUtil(context);
        // Act & Assert ---------------------------------------------
        assertDoesNotThrow(util::maskInterruptFlag,
                "maskInterruptFlag must never throw regardless of previous state");
    }
}