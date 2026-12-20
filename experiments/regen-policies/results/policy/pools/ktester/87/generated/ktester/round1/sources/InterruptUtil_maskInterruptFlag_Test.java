package ch.qos.logback.core.util;

import ch.qos.logback.core.Context;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.stream.Stream;

@ExtendWith(MockitoExtension.class)
class InterruptUtil_maskInterruptFlag_Test {

    @Mock
    Context // mocked because InterruptUtil only needs it for setContext()
    context;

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
        return Stream.of(// previouslyInterrupted == false, thread not interrupted → stays false
        Arguments.of(false, false, "previouslyInterrupted == false & thread not interrupted → flag remains false"), // previouslyInterrupted == false, thread interrupted → stays true
        Arguments.of(true, true, "previouslyInterrupted == false & thread interrupted → flag remains true"), // previouslyInterrupted == true, thread interrupted → cleared
        Arguments.of(true, false, "previouslyInterrupted == true & thread interrupted → flag cleared"), // previouslyInterrupted == true, thread not interrupted → stays false
        Arguments.of(false, false, "previouslyInterrupted == true & thread not interrupted → flag remains false"));
    }

    private static Stream<Arguments> repeatedCallsProvider() {
        return Stream.of(// previouslyInterrupted == true, thread initially interrupted → cleared on first, stays cleared
        Arguments.of(true, true, false, "previouslyInterrupted true & initially interrupted → flag cleared after both calls"), // previouslyInterrupted == false, thread initially interrupted → never cleared
        Arguments.of(false, true, true, "previouslyInterrupted false & initially interrupted → flag stays true after both calls"), // previouslyInterrupted == true, thread not interrupted → stays false
        Arguments.of(true, false, false, "previouslyInterrupted true & not initially interrupted → flag remains false after both calls"), // previouslyInterrupted == false, thread not interrupted → stays false
        Arguments.of(false, false, false, "previouslyInterrupted false & not initially interrupted → flag remains false after both calls"));
    }

    @Test
    void maskInterruptFlag_clearsFlagWhenThreadWasPreviouslyInterrupted() {
        // Arrange: set the interrupt flag before constructing the util.
        Thread.currentThread().interrupt();
        assertTrue(Thread.currentThread().isInterrupted(), "Interrupt flag should be set before constructing InterruptUtil");
        InterruptUtil util = new InterruptUtil(context);
        // Act: mask the flag.
        util.maskInterruptFlag();
        // Assert: the flag must be cleared.
        assertFalse(Thread.currentThread().isInterrupted(), "Interrupt flag should be cleared after maskInterruptFlag()");
    }

    @Test
    void maskInterruptFlag_doesNothingWhenThreadWasNotPreviouslyInterrupted() {
        // Arrange: ensure the thread is not interrupted.
        assertFalse(Thread.currentThread().isInterrupted(), "Interrupt flag should be clear before constructing InterruptUtil");
        InterruptUtil util = new InterruptUtil(context);
        // Act: invoke maskInterruptFlag (should be a no‑op).
        util.maskInterruptFlag();
        // Assert: the flag remains clear.
        assertFalse(Thread.currentThread().isInterrupted(), "Interrupt flag should remain clear after maskInterruptFlag()");
    }

    /* --------------------------------------------------------------
     *  Branch‑coverage tests (four combinations)
     * -------------------------------------------------------------- */
    @ParameterizedTest(name = "[{index}] {2}")
    @MethodSource("branchCoverageProvider")
    void maskInterruptFlag_branchCoverage(boolean interruptBeforeConstruction, boolean expectedInterruptAfterMask, String description) {
        // Arrange ---------------------------------------------------
        if (interruptBeforeConstruction) {
            Thread.currentThread().interrupt();
            assertTrue(Thread.currentThread().isInterrupted(), "Pre‑condition: thread must be interrupted before constructing InterruptUtil");
        } else {
            assertFalse(Thread.currentThread().isInterrupted(), "Pre‑condition: thread must NOT be interrupted before constructing InterruptUtil");
        }
        // Capture the state that will become `previouslyInterrupted`
        InterruptUtil util = new InterruptUtil(context);
        // Act -------------------------------------------------------
        util.maskInterruptFlag();
        // Assert ----------------------------------------------------
        assertEquals(expectedInterruptAfterMask, Thread.currentThread().isInterrupted(), description);
    }

    /* --------------------------------------------------------------
     *  Repeated‑call tests
     * -------------------------------------------------------------- */
    @ParameterizedTest(name = "[{index}] {2}")
    @MethodSource("repeatedCallsProvider")
    void maskInterruptFlag_repeatedCalls(boolean previouslyInterrupted, boolean initiallyInterrupted, boolean expectedAfterBothCalls, String description) {
        // Arrange ---------------------------------------------------
        // Set the interrupt flag according to `initiallyInterrupted`
        if (initiallyInterrupted) {
            Thread.currentThread().interrupt();
            assertTrue(Thread.currentThread().isInterrupted(), "Thread must be interrupted before constructing InterruptUtil");
        } else {
            assertFalse(Thread.currentThread().isInterrupted(), "Thread must NOT be interrupted before constructing InterruptUtil");
        }
        // Force the `previouslyInterrupted` value:
        //   - If we need `previouslyInterrupted == true` we must have the flag set
        //     before construction (already done above).
        //   - If we need `previouslyInterrupted == false` we ensure the flag is cleared
        //     before construction regardless of `initiallyInterrupted`.
        if (!previouslyInterrupted) {
            // clears flag before construction
            Thread.interrupted();
        }
        InterruptUtil util = new InterruptUtil(context);
        // Act -------------------------------------------------------
        // first call
        util.maskInterruptFlag();
        // second call
        util.maskInterruptFlag();
        // Assert ----------------------------------------------------
        assertEquals(expectedAfterBothCalls, Thread.currentThread().isInterrupted(), description);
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
        assertTrue(worker.isInterrupted(), "Worker thread must be interrupted before maskInterruptFlag");
        // Act -------------------------------------------------------
        // should clear only the main thread flag
        util.maskInterruptFlag();
        // Assert ----------------------------------------------------
        assertFalse(Thread.currentThread().isInterrupted(), "Main thread's interrupt flag must be cleared");
        assertTrue(worker.isInterrupted(), "Worker thread's interrupt flag must remain unchanged");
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
        assertTrue(worker.isInterrupted(), "Worker thread must be interrupted before maskInterruptFlag");
        // Act -------------------------------------------------------
        // should do nothing for main thread
        util.maskInterruptFlag();
        // Assert ----------------------------------------------------
        assertFalse(Thread.currentThread().isInterrupted(), "Main thread's interrupt flag must stay false");
        assertTrue(worker.isInterrupted(), "Worker thread's interrupt flag must stay true");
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
        assertDoesNotThrow(util::maskInterruptFlag, "maskInterruptFlag must not throw even when it clears the flag");
    }

    @Test
    void maskInterruptFlag_neverThrowsException_whenPreviouslyInterruptedFalse() {
        // Arrange ---------------------------------------------------
        InterruptUtil util = new InterruptUtil(context);
        // Act & Assert ---------------------------------------------
        assertDoesNotThrow(util::maskInterruptFlag, "maskInterruptFlag must never throw regardless of previous state");
    }
}
