package ch.qos.logback.core.util;

import ch.qos.logback.core.Context;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;

@ExtendWith(MockitoExtension.class)
class InterruptUtil_maskInterruptFlag_Test {

    @Mock
    Context // mock Context – no real behaviour required
    mockContext;

    @BeforeEach
    void setupBeforeEach() {
        if (Thread.currentThread().isInterrupted()) {
            // clears the flag
            Thread.interrupted();
        }
    }

    @AfterEach
    void teardownAfterEach() {
        if (Thread.currentThread().isInterrupted()) {
            // clears the flag
            Thread.interrupted();
        }
    }

    @Test
    @DisplayName("maskInterruptFlag clears the interrupt flag when it was previously set")
    void testMaskInterruptFlagWhenPreviouslyInterruptedClearsFlag() {
        // GIVEN: the current thread is interrupted before creating InterruptUtil
        Thread.currentThread().interrupt();
        assertTrue(Thread.currentThread().isInterrupted(), "Pre‑condition: thread must be interrupted before constructing InterruptUtil");
        // WHEN: constructing InterruptUtil (captures previouslyInterrupted = true) and calling maskInterruptFlag
        InterruptUtil interruptUtil = new InterruptUtil(mockContext);
        interruptUtil.maskInterruptFlag();
        // THEN: the interrupt flag must be cleared
        assertFalse(Thread.currentThread().isInterrupted(), "Interrupt flag should be cleared after maskInterruptFlag() when previously interrupted");
    }

    @Test
    @DisplayName("maskInterruptFlag does nothing when the thread was not previously interrupted")
    void testMaskInterruptFlagWhenNotPreviouslyInterruptedDoesNothing() {
        // GIVEN: the current thread is NOT interrupted
        assertFalse(Thread.currentThread().isInterrupted(), "Pre‑condition: thread must NOT be interrupted before constructing InterruptUtil");
        // WHEN: constructing InterruptUtil (captures previouslyInterrupted = false) and calling maskInterruptFlag
        InterruptUtil interruptUtil = new InterruptUtil(mockContext);
        interruptUtil.maskInterruptFlag();
        // THEN: the interrupt flag should remain cleared
        assertFalse(Thread.currentThread().isInterrupted(), "Interrupt flag should remain cleared after maskInterruptFlag() when not previously interrupted");
    }

    /**
     * Parameterized test that executes all four scenarios.
     *
     * <p>Each scenario is set up by manipulating the interrupt flag before construction
     * and (optionally) after construction, before invoking {@code maskInterruptFlag()}.
     *
     * @param scenario the logical branch to test
     */
//     @ParameterizedTest(name = "{index} ⇒ {0}")
//     @EnumSource(Scenario.class)
//     @DisplayName("maskInterruptFlag branch coverage")
//     void testMaskInterruptFlagBranches(Scenario scenario) {
//         // --------------------------------------------------------------
//         // GIVEN – arrange the thread interrupt state to obtain the desired
//         //         value of the private final field `previouslyInterrupted`.
//         // --------------------------------------------------------------
//         switch(scenario) {
//             case PREV_INTERRUPTED_NOT_NOW:
//             case PREV_INTERRUPTED_AND_NOW:
//                 Thread.currentThread().interrupt();
//                 assertTrue(Thread.currentThread().isInterrupted(), "Pre‑condition: thread must be interrupted before construction");
//                 break;
//             case NOT_PREV_NOT_NOW:
//             case NOT_PREV_BUT_NOW:
//                 assertFalse(Thread.currentThread().isInterrupted(), "Pre‑condition: thread must NOT be interrupted before construction");
//                 break;
//         }
//         // Construct the object – the constructor captures the current interrupt status.
//         InterruptUtil interruptUtil = new InterruptUtil(mockContext);
//         // The constructor clears the flag via Thread.interrupted().
//         assertFalse(Thread.currentThread().isInterrupted(), "Constructor should have cleared the interrupt flag");
//         // --------------------------------------------------------------
//         // WHEN – optionally re‑interrupt the thread before calling maskInterruptFlag()
//         // --------------------------------------------------------------
//         switch(scenario) {
//             case PREV_INTERRUPTED_NOT_NOW:
//                 // keep flag cleared
//                 break;
//             case PREV_INTERRUPTED_AND_NOW:
//                 Thread.currentThread().interrupt();
//                 assertTrue(Thread.currentThread().isInterrupted(), "Thread must be interrupted before maskInterruptFlag() call");
//                 break;
//             case NOT_PREV_NOT_NOW:
//                 // keep flag cleared
//                 break;
//             case NOT_PREV_BUT_NOW:
//                 Thread.currentThread().interrupt();
//                 assertTrue(Thread.currentThread().isInterrupted(), "Thread must be interrupted before maskInterruptFlag() call");
//                 break;
//         }
//         // --------------------------------------------------------------
//         // CALL the method under test
//         // --------------------------------------------------------------
//         interruptUtil.maskInterruptFlag();
//         // --------------------------------------------------------------
//         // THEN – verify final interrupt flag state
//         // --------------------------------------------------------------
//         switch(scenario) {
//             case PREV_INTERRUPTED_NOT_NOW:
//                 // previouslyInterrupted == true → maskInterruptFlag() clears the flag (already cleared)
//                 assertFalse(Thread.currentThread().isInterrupted(), "Interrupt flag should remain cleared when previouslyInterrupted=true and thread not interrupted at call");
//                 break;
//             case PREV_INTERRUPTED_AND_NOW:
//                 // previouslyInterrupted == true → maskInterruptFlag() clears the flag even if set
//                 assertFalse(Thread.currentThread().isInterrupted(), "Interrupt flag must be cleared when previouslyInterrupted=true even if thread was interrupted at call");
//                 break;
//             case NOT_PREV_NOT_NOW:
//                 // previouslyInterrupted == false → method does nothing, flag stays false
//                 assertFalse(Thread.currentThread().isInterrupted(), "Interrupt flag should stay cleared when previouslyInterrupted=false and thread not interrupted at call");
//                 break;
//             case NOT_PREV_BUT_NOW:
//                 // previouslyInterrupted == false → method does nothing, flag stays true
//                 assertTrue(Thread.currentThread().isInterrupted(), "Interrupt flag must remain set when previouslyInterrupted=false and thread is interrupted at call");
//                 break;
//         }
//     }
}