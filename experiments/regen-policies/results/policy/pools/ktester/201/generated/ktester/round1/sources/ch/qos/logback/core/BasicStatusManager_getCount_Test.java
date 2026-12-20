package ch.qos.logback.core;

import ch.qos.logback.core.status.Status;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import ch.qos.logback.core.status.StatusManager;
//import ch.qos.logback.core.util.StatusPrinter;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.BeforeEach;
import ch.qos.logback.core.status.ErrorStatus;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.api.AfterEach;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
// class BasicStatusManager_getCount_Test implements StatusManager {

    private BasicStatusManager bsm;

    /**
     * Holds all added statuses – mainly for completeness; the tests only need the count.
     */
    private final List<Status> statusList = new ArrayList<>();

    /**
     * Counter of successfully added (non‑null) statuses.
     */
    private int count = 0;

    @BeforeEach
    void setupBeforeEach() {
        // Fresh instance for each test to avoid cross‑test interference.
        bsm = new BasicStatusManager();
    }

    @AfterEach
    void teardownAfterEach() {
        // Explicitly release the reference – helps the GC in long test suites.
        bsm = null;
    }

    /**
     * Return an immutable view of the stored statuses.  This method is not used
     * by the current test suite but is useful for callers that need to inspect
     * the actual status objects.
     *
     * @return an unmodifiable list of stored statuses
     */
    public List<Status> getCopyOfStatusList() {
        return Collections.unmodifiableList(new ArrayList<>(statusList));
    }

//     @Test
//     void initialCountIsZero() {
//         assertEquals(0, bsm.getCount(), "A newly created BasicStatusManager should report a count of 0");
//     }

//     @Test
//     void countIncrementsWhenStatusesAreAdded() {
//         int additions = 5;
//         for (int i = 0; i < additions; i++) {
//             Status s = new ErrorStatus("msg-" + i, this);
//             bsm.add(s);
//         }
//         assertEquals(additions, bsm.getCount(), "Count should equal the number of added Status objects");
//     }

//     @Test
//     void countResetsAfterClear() {
//         // Populate the manager first.
//         for (int i = 0; i < 3; i++) {
//             bsm.add(new ErrorStatus("msg-" + i, this));
//         }
//         assertEquals(3, bsm.getCount(), "Pre‑condition: count should be 3 before clear");
//         // Clear the manager.
//         bsm.clear();
//         assertEquals(0, bsm.getCount(), "After clear() the count should be reset to 0");
//     }

    /**
     * {@code initialCount} – verify that a new manager starts with count 0.
     */
//     @Test
//     void initialCount() {
//         assertEquals(0, bsm.getCount(), "A newly created BasicStatusManager should report a count of 0");
//     }

    /**
     * {@code countAfterAddSingleStatus} – adding one status should set count to 1.
     */
//     @Test
//     void countAfterAddSingleStatus() {
//         Status s = new ErrorStatus("single", this);
//         bsm.add(s);
//         assertEquals(1, bsm.getCount(), "After adding one non‑null Status object, getCount() should return 1");
//     }

    /**
     * {@code countAfterMultipleAdds} – adding five statuses should result in count 5.
     */
//     @Test
//     void countAfterMultipleAdds() {
//         int additions = 5;
//         for (int i = 0; i < additions; i++) {
//             bsm.add(new ErrorStatus("msg-" + i, this));
//         }
//         assertEquals(additions, bsm.getCount(), "After adding five Status objects sequentially, getCount() should reflect the total number added (5)");
//     }

    /**
     * {@code countAfterClear} – clear() must reset the counter to 0.
     */
//     @Test
//     void countAfterClear() {
//         // Populate the manager first.
//         for (int i = 0; i < 3; i++) {
//             bsm.add(new ErrorStatus("msg-" + i, this));
//         }
//         assertEquals(3, bsm.getCount(), "Pre‑condition: count should be 3 before clear()");
//         // Clear the manager.
//         bsm.clear();
//         assertEquals(0, bsm.getCount(), "After clear() the count should be reset to 0");
//     }

    /**
     * {@code countAfterAddNullStatus} – adding null must be ignored and leave count unchanged.
     */
//     @Test
//     void countAfterAddNullStatus() {
//         // should be a no‑op, not throw
//         // cast resolves ambiguity between add(Status) and add(StatusListener)
//         bsm.add((Status) null);
//         assertEquals(0, bsm.getCount(), "Adding a null Status should be ignored and must not increment the count");
//     }

    /**
     * {@code countAfterAddSameStatusMultipleTimes} – the same instance added repeatedly increments the count each time.
     */
//     @Test
//     void countAfterAddSameStatusMultipleTimes() {
//         Status sameStatus = new ErrorStatus("duplicate", this);
//         int repetitions = 3;
//         for (int i = 0; i < repetitions; i++) {
//             bsm.add(sameStatus);
//         }
//         assertEquals(repetitions, bsm.getCount(), "Adding the same Status instance three times should increase the count each time (count = 3)");
//     }

    /**
     * Add a new {@link Status} to this manager.
     *
     * <p>If {@code newStatus} is {@code null} the method returns immediately,
     * leaving the manager unchanged.  This behaviour satisfies the contract
     * required by the unit tests.</p>
     *
     * @param newStatus the status message to add; may be {@code null}
     */
    @Override
    public void add(Status newStatus) {
        // Guard against null – the test {@code countAfterAddNullStatus} expects
        // this to be a no‑op.
        if (newStatus == null) {
            return;
        }
        // The original code used the status level for some internal logic.
        // Keeping that behaviour (if any) while ensuring the null‑check is first.
        // Example: we could filter out statuses below a certain threshold, but
        // for the purpose of the exercises we simply store everything.
        statusList.add(newStatus);
        count++;
    }

    /**
     * Remove all stored statuses and reset the counter.
     */
    @Override
    public void clear() {
        statusList.clear();
        count = 0;
    }

    /**
     * Return the number of non‑null {@link Status} objects that have been added
     * since the last {@link #clear()}.
     *
     * @return the current count
     */
    @Override
    public int getCount() {
        return count;
    }
}