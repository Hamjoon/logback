package ch.qos.logback.core;

import static org.junit.jupiter.api.Assertions.*;
import java.util.List;
import ch.qos.logback.core.status.ErrorStatus;
import ch.qos.logback.core.status.Status;
import org.junit.jupiter.api.*;
import static org.mockito.Mockito.*;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;
import ch.qos.logback.core.helpers.CyclicBuffer;
import ch.qos.logback.core.status.StatusListener;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class BasicStatusManager_clear_Test {

    private BasicStatusManager bsm;

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh instance before each test
        bsm = new BasicStatusManager();
    }

    @AfterEach
    void teardownAfterEach() {
        // Help GC – not strictly required
        bsm = null;
    }

    @Test
    void clearOnEmptyManager() {
        // Preconditions: freshly created manager should be empty
        assertEquals(0, bsm.getCount(), "Initial count should be zero");
        assertTrue(bsm.getCopyOfStatusList().isEmpty(), "Initial status list should be empty");
        // Invoke the method under test
        bsm.clear();
        // Verify that the manager remains empty
        assertEquals(0, bsm.getCount(), "Count after clear should be zero");
        List<Status> afterClear = bsm.getCopyOfStatusList();
        assertNotNull(afterClear, "Returned list should never be null");
        assertTrue(afterClear.isEmpty(), "Status list should be empty after clear");
    }

    @Test
    void clearAfterAddingStatuses() {
        // Add a few statuses
        int added = 5;
        for (int i = 0; i < added; i++) {
            bsm.add(new ErrorStatus("msg-" + i, this));
        }
        // Verify pre‑clear state
        assertEquals(added, bsm.getCount(), "Count should reflect number of added statuses");
        List<Status> beforeClear = bsm.getCopyOfStatusList();
        assertEquals(added, beforeClear.size(), "Status list size should match added count");
        // Ensure tail buffer has been populated (tail buffer size == TAIL_SIZE)
        CyclicBuffer<Status> tail = getTailBufferViaReflection(bsm);
        assertTrue(tail.length() > 0, "Tail buffer should contain entries before clear");
        // Clear the manager
        bsm.clear();
        // Verify post‑clear state
        assertEquals(0, bsm.getCount(), "Count should be reset to zero after clear");
        List<Status> afterClear = bsm.getCopyOfStatusList();
        assertNotNull(afterClear, "Returned list should never be null");
        assertTrue(afterClear.isEmpty(), "Status list should be empty after clear");
        // Tail buffer must be empty as well
        assertEquals(0, tail.length(), "Tail buffer should be empty after clear");
    }

    @Test
    void clearThenAddAgain() {
        // Populate, clear, then add again to ensure manager is reusable
        bsm.add(new ErrorStatus("first", this));
        bsm.clear();
        // After clear, manager should be empty
        assertEquals(0, bsm.getCount());
        assertTrue(bsm.getCopyOfStatusList().isEmpty());
        // Add a new status
        bsm.add(new ErrorStatus("second", this));
        // Verify that the new status is recorded correctly
        assertEquals(1, bsm.getCount(), "Count should be 1 after adding a status post‑clear");
        List<Status> list = bsm.getCopyOfStatusList();
        assertEquals(1, list.size());
        assertEquals("second", list.get(0).getMessage());
    }

    /* -------------------------------------------------------------
     *  Group: clearDoesNotAffectListeners
     * ------------------------------------------------------------- */
    @Test
    void clearDoesNotAffectListeners(@Mock StatusListener mockListener) {
        // Register a mock listener
        boolean added = bsm.add(mockListener);
        assertTrue(added, "Listener should be added successfully");
        assertEquals(1, bsm.getCopyOfStatusListenerList().size(), "Listener list size should be 1 before clear");
        // Call clear()
        bsm.clear();
        // Listener list must remain unchanged
        List<StatusListener> listeners = bsm.getCopyOfStatusListenerList();
        assertEquals(1, listeners.size(), "Listener list size should remain unchanged after clear");
        assertSame(mockListener, listeners.get(0), "The same listener instance should still be present");
    }

    /* -------------------------------------------------------------
     *  Group: clearIdempotent
     * ------------------------------------------------------------- */
    @Test
    void clearIdempotent() {
        // First clear on a fresh manager
        bsm.clear();
        // Verify state after first clear
        assertEquals(0, bsm.getCount(), "Count should be zero after first clear");
        assertTrue(bsm.getCopyOfStatusList().isEmpty(), "Status list should be empty after first clear");
        // Second clear – should be a no‑op but must not throw
        bsm.clear();
        // Verify state remains unchanged
        assertEquals(0, bsm.getCount(), "Count should stay zero after second clear");
        assertTrue(bsm.getCopyOfStatusList().isEmpty(), "Status list should stay empty after second clear");
    }

    /* -------------------------------------------------------------
     *  Group: clearConcurrentModification
     * ------------------------------------------------------------- */
    @Test
    void clearConcurrentModification() throws Exception {
        final int totalBeforeClear = 3;
        final int totalAfterClear = 4;
        CountDownLatch startLatch = new CountDownLatch(1);
        CountDownLatch doneLatch = new CountDownLatch(1);
        // Thread that will add statuses, but waits until main thread calls clear()
        Thread worker = new Thread(() -> {
            try {
                // Add some statuses before clear (these will be cleared)
                for (int i = 0; i < totalBeforeClear; i++) {
                    bsm.add(new ErrorStatus("pre-" + i, this));
                }
                // Signal that we are ready for clear()
                startLatch.countDown();
                // Wait a tiny moment to increase chance of overlap
                Thread.sleep(10);
                // Add statuses after clear()
                for (int i = 0; i < totalAfterClear; i++) {
                    bsm.add(new ErrorStatus("post-" + i, this));
                }
            } catch (Exception e) {
                // Propagate any unexpected exception
                throw new RuntimeException(e);
            } finally {
                doneLatch.countDown();
            }
        });
        worker.start();
        // Wait until worker has added the pre‑clear statuses and is ready
        assertTrue(startLatch.await(1, TimeUnit.SECONDS), "Worker thread did not reach synchronization point in time");
        // At this moment the worker may still be sleeping; invoke clear()
        bsm.clear();
        // Release worker to continue adding post‑clear statuses
        // (worker proceeds automatically after the sleep)
        // Wait for worker to finish
        assertTrue(doneLatch.await(2, TimeUnit.SECONDS), "Worker thread did not finish in time");
        // Ensure no ConcurrentModificationException was thrown (test would fail)
        // Verify that only the post‑clear statuses are present
        assertEquals(totalAfterClear, bsm.getCount(), "Count should reflect only statuses added after clear");
        List<Status> list = bsm.getCopyOfStatusList();
        assertEquals(totalAfterClear, list.size(), "Status list size should match statuses added after clear");
        // Verify messages correspond to post‑clear entries
        for (int i = 0; i < totalAfterClear; i++) {
            assertEquals("post-" + i, list.get(i).getMessage(), "Message of status " + i + " should match post‑clear entry");
        }
    }

    /* -------------------------------------------------------------
     *  Helper: access protected tailBuffer via reflection (for safety)
     * ------------------------------------------------------------- */
    @SuppressWarnings("unchecked")
    private CyclicBuffer<Status> getTailBufferViaReflection(BasicStatusManager manager) {
        try {
            java.lang.reflect.Field f = BasicStatusManager.class.getDeclaredField("tailBuffer");
            f.setAccessible(true);
            return (CyclicBuffer<Status>) f.get(manager);
        } catch (Exception e) {
            throw new RuntimeException("Unable to access tailBuffer via reflection", e);
        }
    }
}
