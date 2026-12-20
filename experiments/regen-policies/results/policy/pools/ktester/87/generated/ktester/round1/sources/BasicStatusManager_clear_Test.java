package ch.qos.logback.core;

import static org.junit.jupiter.api.Assertions.*;
import java.util.List;
import ch.qos.logback.core.status.ErrorStatus;
import ch.qos.logback.core.status.Status;
import org.junit.jupiter.api.*;
import java.lang.reflect.Field;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;
import ch.qos.logback.core.helpers.CyclicBuffer;
import ch.qos.logback.core.status.OnConsoleStatusListener;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class BasicStatusManager_clear_Test {

    private BasicStatusManager bsm;

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh instance before each test to avoid cross‑test contamination
        bsm = new BasicStatusManager();
    }

    @AfterEach
    void teardownAfterEach() {
        // Explicitly release the reference – not strictly required but keeps the pattern clear
        bsm = null;
    }

    /**
     * Adds {@code n} {@link ErrorStatus} objects with distinct messages.
     */
    private void addErrorStatuses(int n) {
        for (int i = 0; i < n; i++) {
            bsm.add(new ErrorStatus("msg-" + i, this));
        }
    }

    /**
     * Returns the current size of the private {@code tailBuffer} via reflection.
     */
    private int getTailBufferSize() throws Exception {
        Field tailField = BasicStatusManager.class.getDeclaredField("tailBuffer");
        tailField.setAccessible(true);
        @SuppressWarnings("unchecked")
        CyclicBuffer<Status> tail = (CyclicBuffer<Status>) tailField.get(bsm);
        // CyclicBuffer exposes a public method called length() in Logback sources.
        // If the implementation changes, fallback to reflection on a "size" method.
        try {
            return (int) tail.getClass().getMethod("length").invoke(tail);
        } catch (NoSuchMethodException e) {
            return (int) tail.getClass().getMethod("size").invoke(tail);
        }
    }

    @Test
    void clearShouldResetCountAndEmptyStatusList() {
        // given: a manager populated with several statuses
        for (int i = 0; i < 10; i++) {
            bsm.add(new ErrorStatus("msg-" + i, this));
        }
        assertEquals(10, bsm.getCount(), "Pre‑condition: count should reflect the number of added statuses");
        List<Status> beforeClear = bsm.getCopyOfStatusList();
        assertEquals(10, beforeClear.size(), "Pre‑condition: status list should contain the added statuses");
        // when: clear is invoked
        bsm.clear();
        // then: count is reset, list is empty, and tail buffer is cleared (indirectly verified via list size)
        assertEquals(0, bsm.getCount(), "Count must be reset to zero after clear()");
        List<Status> afterClear = bsm.getCopyOfStatusList();
        assertNotNull(afterClear, "Returned list should never be null");
        assertTrue(afterClear.isEmpty(), "Status list must be empty after clear()");
    }

    @Test
    void clearDoesNotAffectLevelOrListeners() {
        // given: add a status that raises the level and a listener
        bsm.add(new ErrorStatus("error", this));
        OnConsoleStatusListener listener = new OnConsoleStatusListener();
        listener.start();
        bsm.add(listener);
        int levelBeforeClear = bsm.getLevel();
        int listenerCountBeforeClear = bsm.getCopyOfStatusListenerList().size();
        // when: clear is called
        bsm.clear();
        // then: level and listeners remain unchanged
        assertEquals(levelBeforeClear, bsm.getLevel(), "Clear should not modify the manager's level");
        assertEquals(listenerCountBeforeClear, bsm.getCopyOfStatusListenerList().size(), "Clear should not remove registered listeners");
    }

    /**
     * Group: clearMethodResetsState – basic scenario with several statuses.
     */
    @Test
    void clearMethodResetsState_basicScenario() {
        // given
        addErrorStatuses(10);
        assertEquals(10, bsm.getCount(), "pre‑condition: count must reflect added statuses");
        assertEquals(10, bsm.getCopyOfStatusList().size(), "pre‑condition: status list must contain all added statuses");
        // when
        bsm.clear();
        // then
        assertEquals(0, bsm.getCount(), "count must be reset to zero");
        assertTrue(bsm.getCopyOfStatusList().isEmpty(), "status list must be empty after clear");
        assertDoesNotThrow(() -> assertEquals(0, getTailBufferSize(), "tail buffer must be empty after clear"));
    }

    /**
     * Group: clearMethodResetsState – edge case where manager is already empty.
     */
    @Test
    void clearMethodResetsState_alreadyEmpty() {
        // pre‑condition: freshly created manager has empty state
        assertEquals(0, bsm.getCount());
        assertTrue(bsm.getCopyOfStatusList().isEmpty());
        // when
        bsm.clear();
        // then – still empty and no exception
        assertEquals(0, bsm.getCount(), "count stays zero");
        assertTrue(bsm.getCopyOfStatusList().isEmpty(), "status list stays empty");
        assertDoesNotThrow(() -> assertEquals(0, getTailBufferSize(), "tail buffer stays empty"));
    }

    /**
     * Group: clearMethodResetsState – listeners must survive clear().
     */
    @Test
    void clearMethodResetsState_listenersUnaffected() {
        // given
        bsm.add(new ErrorStatus("error", this));
        OnConsoleStatusListener listener = new OnConsoleStatusListener();
        listener.start();
        // registers the listener
        bsm.add(listener);
        int levelBefore = bsm.getLevel();
        int listenersBefore = bsm.getCopyOfStatusListenerList().size();
        // when
        bsm.clear();
        // then
        assertEquals(levelBefore, bsm.getLevel(), "clear must not modify the manager's level");
        assertEquals(listenersBefore, bsm.getCopyOfStatusListenerList().size(), "registered listeners must remain after clear");
    }

    /**
     * Group: clearAfterTailBufferFull – verify buffer is cleared when full.
     */
    @Test
    void clearAfterTailBufferFull_bufferIsEmptied() throws Exception {
        // given: fill the tail buffer to its capacity (150)
        addErrorStatuses(BasicStatusManager.TAIL_SIZE);
        assertEquals(BasicStatusManager.TAIL_SIZE, getTailBufferSize(), "pre‑condition: tail buffer should be full");
        // when
        bsm.clear();
        // then
        assertEquals(0, bsm.getCount(), "count reset to zero");
        assertTrue(bsm.getCopyOfStatusList().isEmpty(), "status list cleared");
        assertEquals(0, getTailBufferSize(), "tail buffer cleared");
    }

    /**
     * Group: clearIdempotentMultipleCalls – calling clear repeatedly leaves state empty.
     */
    @Test
    void clearIdempotentMultipleCalls_multipleInvocations() throws Exception {
        // given: populate manager first
        addErrorStatuses(5);
        assertEquals(5, bsm.getCount());
        // when & then: invoke clear three times, checking after each call
        for (int i = 0; i < 3; i++) {
            bsm.clear();
            assertEquals(0, bsm.getCount(), "count must be zero after clear #" + (i + 1));
            assertTrue(bsm.getCopyOfStatusList().isEmpty(), "status list empty after clear #" + (i + 1));
            assertEquals(0, getTailBufferSize(), "tail buffer empty after clear #" + (i + 1));
        }
    }

    /**
     * Group: clearResetsCountAfterRepopulation – manager can be reused after clear.
     */
    @Test
    void clearResetsCountAfterRepopulation_canAddAgain() throws Exception {
        // given: populate and clear
        addErrorStatuses(3);
        bsm.clear();
        // when: add a single new status
        bsm.add(new ErrorStatus("new", this));
        // then
        assertEquals(1, bsm.getCount(), "count must be 1 after adding post‑clear");
        List<Status> list = bsm.getCopyOfStatusList();
        assertEquals(1, list.size(), "status list must contain exactly one element");
        assertEquals(1, getTailBufferSize(), "tail buffer must contain exactly one element");
    }

    /**
     * Group: clearDuringConcurrentModification – thread‑safety test.
     */
    @Test
    void clearDuringConcurrentModification_threadSafety() throws Exception {
        final int THREADS = 8;
        // total 240 > TAIL_SIZE to stress the buffer
        final int PER_THREAD = 30;
        ExecutorService executor = Executors.newFixedThreadPool(THREADS + 1);
        CountDownLatch startLatch = new CountDownLatch(1);
        CountDownLatch doneLatch = new CountDownLatch(THREADS + 1);
        // worker that adds statuses
        Runnable adder = () -> {
            try {
                startLatch.await();
                for (int i = 0; i < PER_THREAD; i++) {
                    bsm.add(new ErrorStatus("c-" + Thread.currentThread().getId() + "-" + i, this));
                }
            } catch (InterruptedException ignored) {
            } finally {
                doneLatch.countDown();
            }
        };
        // worker that clears once
        Runnable clearer = () -> {
            try {
                startLatch.await();
                // small random pause to increase interleaving chance
                Thread.sleep(5);
                bsm.clear();
            } catch (Exception e) {
                fail("clear threw unexpected exception: " + e);
            } finally {
                doneLatch.countDown();
            }
        };
        // launch adders
        for (int i = 0; i < THREADS; i++) {
            executor.submit(adder);
        }
        // launch clearer
        executor.submit(clearer);
        // start all threads
        startLatch.countDown();
        // wait for completion
        assertTrue(doneLatch.await(5, TimeUnit.SECONDS), "threads should finish in time");
        executor.shutdownNow();
        // final consistency checks
        int finalCount = bsm.getCount();
        int listSize = bsm.getCopyOfStatusList().size();
        int tailSize = getTailBufferSize();
        assertEquals(finalCount, listSize, "count must equal status list size after concurrent activity");
        assertEquals(finalCount, tailSize, "count must equal tail buffer size after concurrent activity");
        // The count can be 0 (if clear happened after all adds) or >0 (adds after clear)
        assertTrue(finalCount >= 0, "count should never be negative");
    }

    /**
     * Group: clearDoesNotAffectLevelOrConstants – verify unrelated fields stay unchanged.
     */
    @Test
    void clearDoesNotAffectLevelOrConstants() {
        // given: capture initial values
        int levelBefore = bsm.getLevel();
        int maxHeaderBefore = BasicStatusManager.MAX_HEADER_COUNT;
        int tailSizeBefore = BasicStatusManager.TAIL_SIZE;
        // when
        bsm.clear();
        // then
        assertEquals(levelBefore, bsm.getLevel(), "clear must not modify the manager's level");
        assertEquals(maxHeaderBefore, BasicStatusManager.MAX_HEADER_COUNT, "static constant MAX_HEADER_COUNT must remain unchanged");
        assertEquals(tailSizeBefore, BasicStatusManager.TAIL_SIZE, "static constant TAIL_SIZE must remain unchanged");
    }

    /**
     * Group: clearWithNullStatusListLock – force a NPE by null‑ing the lock via reflection.
     */
    @Test
    void clearWithNullStatusListLock_throwsNullPointerException() throws Exception {
        // use reflection to set the final field to null
        Field lockField = BasicStatusManager.class.getDeclaredField("statusListLock");
        lockField.setAccessible(true);
        lockField.set(bsm, null);
        // clear() should now throw NPE when trying to synchronize on a null monitor
        assertThrows(NullPointerException.class, () -> bsm.clear(), "clear() must throw NullPointerException when statusListLock is null");
    }
}
