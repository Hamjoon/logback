package ch.qos.logback.core;

import static ch.qos.logback.core.BasicStatusManager.MAX_HEADER_COUNT;
import static ch.qos.logback.core.BasicStatusManager.TAIL_SIZE;
import static org.junit.jupiter.api.Assertions.*;
import java.util.ArrayList;
import java.util.List;
import ch.qos.logback.core.status.ErrorStatus;
import ch.qos.logback.core.status.Status;
import ch.qos.logback.core.status.StatusUtil;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.Collections;
import java.util.concurrent.*;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.stream.IntStream;

@ExtendWith(MockitoExtension.class)
class BasicStatusManager_getCopyOfStatusList_Test {

    private BasicStatusManager bsm;

    @BeforeEach
    void setupBeforeEach() {
        bsm = new BasicStatusManager();
    }

    @AfterEach
    void teardownAfterEach() {
        bsm = null;
    }

    @Test
    void emptyManagerReturnsEmptyList() {
        List<Status> copy = bsm.getCopyOfStatusList();
        assertNotNull(copy, "The returned list must never be null");
        assertTrue(copy.isEmpty(), "A freshly created manager should return an empty list");
    }

    @Test
    void singleStatusIsReturned() {
        Status s = new ErrorStatus("single‑status", this);
        bsm.add(s);
        List<Status> copy = bsm.getCopyOfStatusList();
        assertNotNull(copy);
        assertEquals(1, copy.size(), "Exactly one status should be present");
        assertEquals("single‑status", copy.get(0).getMessage());
        assertEquals(s, copy.get(0), "The returned status must be the same instance added");
    }

    /**
     * Verifies that the manager keeps the first {@code MAX_HEADER_COUNT}
     * statuses, the last {@code TAIL_SIZE} statuses and discards the
     * intermediate ones.
     */
    @Test
    void headerAndTailBuffersAreCombinedCorrectly() {
        // number of statuses that should be discarded
        int margin = 300;
        int total = MAX_HEADER_COUNT + TAIL_SIZE + margin;
        // Build a list of expected statuses (header + tail)
        List<Status> expected = new ArrayList<>();
        for (int i = 0; i < total; i++) {
            Status s = new ErrorStatus(String.valueOf(i), this);
            bsm.add(s);
            // Capture the first MAX_HEADER_COUNT statuses
            if (i < MAX_HEADER_COUNT) {
                expected.add(s);
            }
            // Capture the last TAIL_SIZE statuses
            if (i >= MAX_HEADER_COUNT + margin) {
                expected.add(s);
            }
        }
        List<Status> actual = bsm.getCopyOfStatusList();
        assertNotNull(actual);
        assertEquals(MAX_HEADER_COUNT + TAIL_SIZE, actual.size(), "The combined size of header and tail buffers must match");
        // Verify order and equality element‑by‑element
        for (int i = 0; i < expected.size(); i++) {
            Status expectedStatus = expected.get(i);
            Status actualStatus = actual.get(i);
            String msg = "Mismatch at index " + i + ": expected '" + expectedStatus.getMessage() + "' but got '" + actualStatus.getMessage() + "'\n" + StatusUtil.diff(expectedStatus, actualStatus);
            assertEquals(expectedStatus, actualStatus, msg);
        }
    }

    @Test
    void onlyStatusListPopulated() {
        // Add two statuses – they will reside in statusList because we are far below MAX_HEADER_COUNT
        Status s1 = new ErrorStatus("status-1", this);
        Status s2 = new ErrorStatus("status-2", this);
        bsm.add(s1);
        bsm.add(s2);
        List<Status> copy = bsm.getCopyOfStatusList();
        assertEquals(2, copy.size(), "Exactly two statuses should be present");
        assertEquals("status-1", copy.get(0).getMessage());
        assertEquals("status-2", copy.get(1).getMessage());
    }

    @Test
    void onlyTailBufferPopulated() {
        // Directly populate the tail buffer (protected field – accessible because test is in same package)
        Status t1 = new ErrorStatus("tail-1", this);
        Status t2 = new ErrorStatus("tail-2", this);
        bsm.tailBuffer.add(t1);
        bsm.tailBuffer.add(t2);
        List<Status> copy = bsm.getCopyOfStatusList();
        assertEquals(2, copy.size(), "Tail buffer entries should be returned");
        assertEquals("tail-1", copy.get(0).getMessage());
        assertEquals("tail-2", copy.get(1).getMessage());
    }

    @Test
    void bothStatusListAndTailBufferPopulated() {
        // Two entries in statusList
        Status sA = new ErrorStatus("status-A", this);
        Status sB = new ErrorStatus("status-B", this);
        bsm.add(sA);
        bsm.add(sB);
        // Three entries directly into tail buffer
        Status tX = new ErrorStatus("tail-X", this);
        Status tY = new ErrorStatus("tail-Y", this);
        bsm.tailBuffer.add(tX);
        bsm.tailBuffer.add(tY);
        List<Status> copy = bsm.getCopyOfStatusList();
        assertEquals(4, copy.size(), "Both collections should be concatenated");
        assertEquals("status-A", copy.get(0).getMessage());
        assertEquals("status-B", copy.get(1).getMessage());
        assertEquals("tail-X", copy.get(2).getMessage());
        assertEquals("tail-Y", copy.get(3).getMessage());
    }

    @Test
    void returnedListIsCopyModificationIsolation() {
        Status only = new ErrorStatus("status-only", this);
        bsm.add(only);
        List<Status> copy = bsm.getCopyOfStatusList();
        // Modify the returned list
        copy.add(new ErrorStatus("extra", this));
        // Manager must still return the original single element
        List<Status> afterModification = bsm.getCopyOfStatusList();
        assertEquals(1, afterModification.size(), "Manager list must be unaffected by external modifications");
        assertEquals("status-only", afterModification.get(0).getMessage());
    }

    @Test
    void threadSafetyConcurrentAccess() throws Exception {
        final int threadCount = 10;
        final int addsPerThread = 200;
        ExecutorService executor = Executors.newFixedThreadPool(threadCount + 1);
        CountDownLatch startLatch = new CountDownLatch(1);
        CountDownLatch doneLatch = new CountDownLatch(threadCount);
        // Workers that add statuses
        for (int i = 0; i < threadCount; i++) {
            final int id = i;
            executor.submit(() -> {
                try {
                    startLatch.await();
                    for (int j = 0; j < addsPerThread; j++) {
                        bsm.add(new ErrorStatus("worker-" + id + "-" + j, this));
                    }
                } catch (InterruptedException ignored) {
                } finally {
                    doneLatch.countDown();
                }
            });
        }
        // Reader thread that repeatedly snapshots the list
        AtomicBoolean readerFailed = new AtomicBoolean(false);
        Future<?> readerFuture = executor.submit(() -> {
            try {
                startLatch.await();
                while (!doneLatch.await(10, TimeUnit.MILLISECONDS)) {
                    // This call must never throw ConcurrentModificationException
                    List<Status> snapshot = bsm.getCopyOfStatusList();
                    // Simple sanity check – the list size should never be negative
                    if (snapshot.size() < 0) {
                        readerFailed.set(true);
                    }
                }
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
        });
        // Start all threads
        startLatch.countDown();
        // Wait for workers to finish
        assertTrue(doneLatch.await(5, TimeUnit.SECONDS), "Workers did not finish in time");
        // Wait for reader to finish
        readerFuture.get(2, TimeUnit.SECONDS);
        executor.shutdownNow();
        assertFalse(readerFailed.get(), "Reader observed an inconsistent state");
    }

    @Test
    void tailBufferOverflowWrapAround() {
        // Add TAIL_SIZE + 3 statuses; they will all go to the tail buffer because we exceed MAX_HEADER_COUNT
        int total = TAIL_SIZE + 3;
        List<Status> all = new ArrayList<>();
        for (int i = 0; i < total; i++) {
            Status s = new ErrorStatus("status-" + i, this);
            bsm.add(s);
            all.add(s);
        }
        // The first three entries should have been overwritten; the tail buffer should contain the last 150
        List<Status> copy = bsm.getCopyOfStatusList();
        // Because we added more than MAX_HEADER_COUNT, the statusList part will contain the first MAX_HEADER_COUNT entries.
        // For this test we are interested only in the tail part – we clear the statusList via reflection to isolate the tail.
        // (Simpler: directly inspect tailBuffer via its asList())
        List<Status> tailAsList = bsm.tailBuffer.asList();
        assertEquals(TAIL_SIZE, tailAsList.size(), "Tail buffer must contain exactly TAIL_SIZE elements after overflow");
        // Verify that the tail contains statuses 3..152 (i.e., the last 150 added)
        for (int i = 0; i < TAIL_SIZE; i++) {
            String expectedMsg = "status-" + (i + 3);
            assertEquals(expectedMsg, tailAsList.get(i).getMessage(), "Tail buffer element mismatch at position " + i);
        }
        // Ensure getCopyOfStatusList also reflects the same tail (plus possible header entries)
        // The total size should be MAX_HEADER_COUNT + TAIL_SIZE
        assertEquals(MAX_HEADER_COUNT + TAIL_SIZE, copy.size(), "Combined size should be header + tail after overflow");
    }

    @Test
    void clearAfterPopulationEmptiesBothCollections() {
        // Populate both statusList and tailBuffer
        bsm.add(new ErrorStatus("status-1", this));
        bsm.add(new ErrorStatus("status-2", this));
        bsm.tailBuffer.add(new ErrorStatus("tail-1", this));
        bsm.tailBuffer.add(new ErrorStatus("tail-2", this));
        // Verify they are present
        assertFalse(bsm.getCopyOfStatusList().isEmpty(), "Pre‑condition: manager should contain elements");
        // Clear and verify emptiness
        bsm.clear();
        List<Status> afterClear = bsm.getCopyOfStatusList();
        assertTrue(afterClear.isEmpty(), "Manager must be empty after clear()");
    }

    @Test
    void eachCallReturnsNewListInstance() {
        bsm.add(new ErrorStatus("status-A", this));
        bsm.add(new ErrorStatus("status-B", this));
        List<Status> list1 = bsm.getCopyOfStatusList();
        List<Status> list2 = bsm.getCopyOfStatusList();
        assertNotSame(list1, list2, "Each invocation must return a distinct List instance");
        // Equality of contents is still expected
        assertEquals(list1, list2, "Contents of both copies should be equal");
    }

    @Test
    void modificationIsolationAfterMultipleCalls() {
        Status sA = new ErrorStatus("status-A", this);
        Status sB = new ErrorStatus("status-B", this);
        bsm.add(sA);
        bsm.add(sB);
        List<Status> copy1 = bsm.getCopyOfStatusList();
        // remove first element from first copy
        copy1.remove(0);
        List<Status> copy2 = bsm.getCopyOfStatusList();
        // add a new element to second copy
        copy2.add(new ErrorStatus("status-C", this));
        // Manager must still contain only the original two statuses
        List<Status> finalCopy = bsm.getCopyOfStatusList();
        assertEquals(2, finalCopy.size(), "Manager must retain original two statuses");
        assertEquals("status-A", finalCopy.get(0).getMessage());
        assertEquals("status-B", finalCopy.get(1).getMessage());
    }

    @Test
    void tailBufferPartiallyFilledWithInterleavedAdds() {
        // Two statuses via normal add (go to statusList)
        Status s1 = new ErrorStatus("status-1", this);
        Status s2 = new ErrorStatus("status-2", this);
        bsm.add(s1);
        bsm.add(s2);
        // Directly add three entries to tail buffer
        Status t1 = new ErrorStatus("tail-1", this);
        Status t2 = new ErrorStatus("tail-2", this);
        Status t3 = new ErrorStatus("tail-3", this);
        bsm.tailBuffer.add(t1);
        bsm.tailBuffer.add(t2);
        bsm.tailBuffer.add(t3);
        List<Status> copy = bsm.getCopyOfStatusList();
        assertEquals(5, copy.size(), "Combined list size must be 5");
        assertEquals("status-1", copy.get(0).getMessage());
        assertEquals("status-2", copy.get(1).getMessage());
        assertEquals("tail-1", copy.get(2).getMessage());
        assertEquals("tail-2", copy.get(3).getMessage());
        assertEquals("tail-3", copy.get(4).getMessage());
    }
}
