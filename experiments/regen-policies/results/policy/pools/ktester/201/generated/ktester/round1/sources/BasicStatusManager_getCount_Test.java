package ch.qos.logback.core;

import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.*;
import ch.qos.logback.core.status.ErrorStatus;
import ch.qos.logback.core.status.Status;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class BasicStatusManager_getCount_Test {

    private BasicStatusManager bsm;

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

    @Test
    void initialCountIsZero() {
        assertEquals(0, bsm.getCount(), "A newly created BasicStatusManager should report a count of 0");
    }

    @Test
    void countIncrementsWhenStatusesAreAdded() {
        int additions = 5;
        for (int i = 0; i < additions; i++) {
            Status s = new ErrorStatus("msg-" + i, this);
            bsm.add(s);
        }
        assertEquals(additions, bsm.getCount(), "Count should equal the number of added Status objects");
    }

    @Test
    void countResetsAfterClear() {
        // Populate the manager first.
        for (int i = 0; i < 3; i++) {
            bsm.add(new ErrorStatus("msg-" + i, this));
        }
        assertEquals(3, bsm.getCount(), "Pre‑condition: count should be 3 before clear");
        // Clear the manager.
        bsm.clear();
        assertEquals(0, bsm.getCount(), "After clear() the count should be reset to 0");
    }

    /**
     * {@code initialCount} – verify that a new manager starts with count 0.
     */
    @Test
    void initialCount() {
        assertEquals(0, bsm.getCount(), "A newly created BasicStatusManager should report a count of 0");
    }

    /**
     * {@code countAfterAddSingleStatus} – adding one status should set count to 1.
     */
    @Test
    void countAfterAddSingleStatus() {
        Status s = new ErrorStatus("single", this);
        bsm.add(s);
        assertEquals(1, bsm.getCount(), "After adding one non‑null Status object, getCount() should return 1");
    }

    /**
     * {@code countAfterMultipleAdds} – adding five statuses should result in count 5.
     */
    @Test
    void countAfterMultipleAdds() {
        int additions = 5;
        for (int i = 0; i < additions; i++) {
            bsm.add(new ErrorStatus("msg-" + i, this));
        }
        assertEquals(additions, bsm.getCount(), "After adding five Status objects sequentially, getCount() should reflect the total number added (5)");
    }

    /**
     * {@code countAfterClear} – clear() must reset the counter to 0.
     */
    @Test
    void countAfterClear() {
        // Populate the manager first.
        for (int i = 0; i < 3; i++) {
            bsm.add(new ErrorStatus("msg-" + i, this));
        }
        assertEquals(3, bsm.getCount(), "Pre‑condition: count should be 3 before clear()");
        // Clear the manager.
        bsm.clear();
        assertEquals(0, bsm.getCount(), "After clear() the count should be reset to 0");
    }

    /**
     * {@code countAfterAddNullStatus} – adding null must be ignored and leave count unchanged.
     */
    @Test
    void countAfterAddNullStatus() {
        // should be a no‑op, not throw
        // cast resolves ambiguity between add(Status) and add(StatusListener)
        bsm.add((Status) null);
        assertEquals(0, bsm.getCount(), "Adding a null Status should be ignored and must not increment the count");
    }

    /**
     * {@code countAfterAddSameStatusMultipleTimes} – the same instance added repeatedly increments the count each time.
     */
    @Test
    void countAfterAddSameStatusMultipleTimes() {
        Status sameStatus = new ErrorStatus("duplicate", this);
        int repetitions = 3;
        for (int i = 0; i < repetitions; i++) {
            bsm.add(sameStatus);
        }
        assertEquals(repetitions, bsm.getCount(), "Adding the same Status instance three times should increase the count each time (count = 3)");
    }
}
