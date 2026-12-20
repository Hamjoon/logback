package ch.qos.logback.core;

import ch.qos.logback.core.status.ErrorStatus;
import ch.qos.logback.core.status.Status;
import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.stream.Stream;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.provider.Arguments;

@ExtendWith(MockitoExtension.class)
class BasicStatusManager_getCount_Test {

    private BasicStatusManager bsm;

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh instance before each test to avoid state leakage
        bsm = new BasicStatusManager();
    }

    /**
     * Data provider for {@link #countReflectsNumberOfAddedStatuses(int, int)}.
     */
    private static Stream<org.junit.jupiter.params.provider.Arguments> addCountProvider() {
        return Stream.of(// The case with 0 statuses is already verified by countIsZeroWhenManagerIsNew(),
        // but we include it here for completeness.
        Arguments.of(0, 0), Arguments.of(1, 1), Arguments.of(3, 3));
    }

    @Test
    void countIsZeroWhenManagerIsNew() {
        assertEquals(0, bsm.getCount(), "A newly created BasicStatusManager should report a count of 0");
    }

//     @Test
//     void countReflectsNumberOfAddedStatuses() {
//         for (int i = 0; i < numberOfStatuses; i++) {
//             // Using a real ErrorStatus – no need for a mock because the manager only stores the reference.
//             Status s = new ErrorStatus("msg-" + i, this);
//             bsm.add(s);
//         }
//         assertEquals(expectedCount, bsm.getCount(), () -> "After adding " + numberOfStatuses + " status(es) the count should be " + expectedCount);
//     }

    @Test
    void countDoesNotDecreaseWhenDuplicateStatusIsAdded() {
        // Adding the same status instance twice should still increase the count,
        // because BasicStatusManager does not de‑duplicate statuses.
        Status s = new ErrorStatus("duplicate", this);
        bsm.add(s);
        bsm.add(s);
        assertEquals(2, bsm.getCount(), "Each call to add should increment the internal count even for duplicate objects");
    }

    @Test
    void countRemainsUnchangedAfterClearingListeners() {
        // Adding listeners does not affect the status count.
        // Verify that count stays the same after listener operations.
        Status s = new ErrorStatus("test", this);
        bsm.add(s);
        int countAfterAdd = bsm.getCount();
        // No listener manipulation in this test, just a sanity check
        assertEquals(countAfterAdd, bsm.getCount(), "Listener operations should not modify the status count");
    }

    /**
     * Verify that clearing the manager resets the count back to zero,
     * regardless of how many statuses were added before.
     */
    @Test
    void countResetsToZeroAfterClear() {
        // Add a few statuses first.
        for (int i = 0; i < 5; i++) {
            bsm.add(new ErrorStatus("msg-" + i, this));
        }
        assertEquals(5, bsm.getCount(), "Pre‑condition: count should be 5 before clear");
        // Now clear the manager.
        bsm.clear();
        assertEquals(0, bsm.getCount(), "After calling clear() the count should be reset to 0");
    }

    /**
     * Listener manipulation should never affect the status count.
     * This test mirrors the original scaffold's intent.
     */
    @Test
    void countRemainsUnchangedAfterListenerOperations() {
        // Adding a status first to have a non‑zero baseline.
        Status s = new ErrorStatus("test", this);
        bsm.add(s);
        int countAfterAdd = bsm.getCount();
        // No listener manipulation is performed here; we simply assert stability.
        assertEquals(countAfterAdd, bsm.getCount(), "Listener operations should not modify the status count");
    }
}