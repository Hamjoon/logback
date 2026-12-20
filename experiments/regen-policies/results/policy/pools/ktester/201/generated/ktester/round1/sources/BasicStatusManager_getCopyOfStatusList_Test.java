package ch.qos.logback.core;

import static ch.qos.logback.core.BasicStatusManager.MAX_HEADER_COUNT;
import static ch.qos.logback.core.BasicStatusManager.TAIL_SIZE;
import static org.junit.jupiter.api.Assertions.*;

import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Iterator;
import java.util.List;
import java.util.concurrent.Callable;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.TimeUnit;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.junit.jupiter.MockitoExtension;

import ch.qos.logback.core.helpers.CyclicBuffer;
import ch.qos.logback.core.status.ErrorStatus;
import ch.qos.logback.core.status.InfoStatus;
import ch.qos.logback.core.status.Status;
import ch.qos.logback.core.status.StatusUtil;

/**
 * Tests for {@link BasicStatusManager#getCopyOfStatusList()}.
 */
@ExtendWith(MockitoExtension.class)
class BasicStatusManager_getCopyOfStatusList_Test {

    private BasicStatusManager bsm;

    /**
     * Helper that holds the internal lock for a configurable amount of time.
     */
    class LockHolder implements Callable<Void> {
        private final BasicStatusManager manager;
        private final long holdMillis;
        private final CountDownLatch readyLatch;

        LockHolder(BasicStatusManager manager, long holdMillis, CountDownLatch readyLatch) {
            this.manager = manager;
            this.holdMillis = holdMillis;
            this.readyLatch = readyLatch;
        }

        @Override
        public Void call() throws Exception {
            // Directly synchronize on the internal lock.
            Object lock = getField(manager, "statusListLock");
            synchronized (lock) {
                // signal that lock is held
                readyLatch.countDown();
                Thread.sleep(holdMillis);
            }
            return null;
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        bsm = new BasicStatusManager();
    }

    /**
     * Sets a private (or package‑private) field via reflection.
     */
    private static void setField(Object target, String fieldName, Object value) throws Exception {
        Field f = target.getClass().getDeclaredField(fieldName);
        f.setAccessible(true);
        f.set(target, value);
    }

    /**
     * Retrieves a private (or package‑private) field via reflection.
     */
    private static Object getField(Object target, String fieldName) throws Exception {
        Field f = target.getClass().getDeclaredField(fieldName);
        f.setAccessible(true);
        return f.get(target);
    }

    /**
     * Verify that a single status added to the manager is present in the
     * copy returned by {@link BasicStatusManager#getCopyOfStatusList()}.
     */
    @Test
    void getCopyOfStatusList_singleStatus() {
        // given
        ErrorStatus status = new ErrorStatus("single", this);
        bsm.add(status);
        // when
        List<Status> copy = bsm.getCopyOfStatusList();
        // then
        assertNotNull(copy, "Returned list should never be null");
        assertEquals(1, copy.size(), "List size should be 1");
        assertEquals("single", copy.get(0).getMessage(), "Message should match the added status");
        assertEquals(Status.ERROR, bsm.getLevel(), "Manager level should be upgraded to ERROR");
    }

    /**
     * Verify that the manager correctly returns a list that contains the
     * header portion (first {@code MAX_HEADER_COUNT} entries) and the tail
     * buffer (last {@code TAIL_SIZE} entries) when more than
     * {@code MAX_HEADER_COUNT + TAIL_SIZE} statuses have been added.
     */
//     @Test
//     void getCopyOfStatusList_headerAndTailCombined() {
//         // given
//         int margin = 300;
//         int total = (MAX_HEADER_COUNT + TAIL_SIZE) + margin;
//         List<Status> expected = new ArrayList<>();
//         for (int i = 0; i < total; i++) {
//             ErrorStatus s = new ErrorStatus(String.valueOf(i), this);
//             bsm.add(s);
//             // keep the first MAX_HEADER_COUNT statuses
//             if (i < MAX_HEADER_COUNT) {
//                 expected.add(s);
//             }
//             // keep the last TAIL_SIZE statuses (i.e., after the margin)
//             if (i >= (MAX_HEADER_COUNT + margin)) {
//                 expected.add(s);
//             }
//         }
//         // when
//         List<Status> actual = bsm.getCopyOfStatusList();
//         // then
//         assertNotNull(actual, "Returned list must not be null");
//         assertEquals(MAX_HEADER_COUNT + TAIL_SIZE, actual.size(),
//                 "Combined size of header and tail should match the defined limits");
//         // verify element‑wise equality
//         for (int i = 0; i < expected.size(); i++) {
//             Status expectedStatus = expected.get(i);
//             Status actualStatus = actual.get(i);
//             assertEquals(expectedStatus, actualStatus,
//                     () -> "Mismatch at index " + i + ": expected \"" + expectedStatus.getMessage()
//                             + "\" but got \"" + actualStatus.getMessage() + "\"");
//             if (!expectedStatus.equals(actualStatus)) {
//                 System.out.println("Diff at index " + i + ":\n" + StatusUtil.diff(expectedStatus, actualStatus));
//             }
//         }
//     }

    @Test
    void getCopyOfStatusList_emptyCollections() {
        // No statuses added – both statusList and tailBuffer are empty.
        List<Status> copy = bsm.getCopyOfStatusList();
        assertNotNull(copy, "Returned list must never be null");
        assertTrue(copy.isEmpty(), "When no status has been added the list should be empty");
    }

    @Test
    void getCopyOfStatusList_onlyStatusList() throws Exception {
        @SuppressWarnings("unchecked")
        List<Status> internalList = (List<Status>) getField(bsm, "statusList");
        internalList.add(new InfoStatus("first", this));
        internalList.add(new InfoStatus("second", this));
        List<Status> copy = bsm.getCopyOfStatusList();
        assertEquals(2, copy.size(), "Exactly two elements should be returned");
        assertEquals("first", copy.get(0).getMessage());
        assertEquals("second", copy.get(1).getMessage());
    }

    @Test
    void getCopyOfStatusList_onlyTailBuffer() throws Exception {
        CyclicBuffer<Status> newTail = new CyclicBuffer<>(TAIL_SIZE);
        setField(bsm, "tailBuffer", newTail);
        newTail.add(new InfoStatus("tail1", this));
        newTail.add(new InfoStatus("tail2", this));
        List<Status> copy = bsm.getCopyOfStatusList();
        assertEquals(2, copy.size(), "Only tailBuffer elements should be present");
        assertEquals("tail1", copy.get(0).getMessage());
        assertEquals("tail2", copy.get(1).getMessage());
    }

    @Test
    void getCopyOfStatusList_bothCollections() throws Exception {
        @SuppressWarnings("unchecked")
        List<Status> internalList = (List<Status>) getField(bsm, "statusList");
        internalList.add(new InfoStatus("list1", this));
        internalList.add(new InfoStatus("list2", this));

        CyclicBuffer<Status> tail = new CyclicBuffer<>(TAIL_SIZE);
        tail.add(new InfoStatus("tail1", this));
        tail.add(new InfoStatus("tail2", this));
        setField(bsm, "tailBuffer", tail);

        List<Status> copy = bsm.getCopyOfStatusList();
        assertEquals(4, copy.size(), "All four elements should be present");
        assertEquals("list1", copy.get(0).getMessage());
        assertEquals("list2", copy.get(1).getMessage());
        assertEquals("tail1", copy.get(2).getMessage());
        assertEquals("tail2", copy.get(3).getMessage());
    }

    @Test
    void getCopyOfStatusList_defensiveCopy() {
        bsm.add(new InfoStatus("a", this));
        bsm.add(new InfoStatus("b", this));
        List<Status> firstCopy = bsm.getCopyOfStatusList();
        // Mutate the returned list.
        firstCopy.remove(0);
        firstCopy.add(new InfoStatus("c", this));
        // A fresh call must still see the original two entries.
        List<Status> secondCopy = bsm.getCopyOfStatusList();
        assertEquals(2, secondCopy.size(), "Internal state must not be affected by external mutation");
        assertEquals("a", secondCopy.get(0).getMessage());
        assertEquals("b", secondCopy.get(1).getMessage());
    }

    @Test
    void getCopyOfStatusList_concurrentAccess() throws Exception {
        int writerThreads = 5;
        int readerThreads = 10;
        ExecutorService exec = Executors.newFixedThreadPool(writerThreads + readerThreads);
        CountDownLatch startLatch = new CountDownLatch(1);
        CountDownLatch doneLatch = new CountDownLatch(writerThreads + readerThreads);

        // Writers
        for (int i = 0; i < writerThreads; i++) {
            final int id = i;
            exec.submit(() -> {
                try {
                    startLatch.await();
                    for (int j = 0; j < 200; j++) {
                        bsm.add(new InfoStatus("w" + id + "-" + j, this));
                    }
                } catch (InterruptedException ignored) {
                } finally {
                    doneLatch.countDown();
                }
            });
        }

        // Readers
        List<List<Status>> snapshots = Collections.synchronizedList(new ArrayList<>());
        for (int i = 0; i < readerThreads; i++) {
            exec.submit(() -> {
                try {
                    startLatch.await();
                    for (int k = 0; k < 100; k++) {
                        snapshots.add(bsm.getCopyOfStatusList());
                    }
                } catch (InterruptedException ignored) {
                } finally {
                    doneLatch.countDown();
                }
            });
        }

        startLatch.countDown();
        assertTrue(doneLatch.await(30, TimeUnit.SECONDS), "All threads should finish in time");
        exec.shutdownNow();

        for (List<Status> snap : snapshots) {
            assertNotNull(snap);
        }
    }

    @Test
    void getCopyOfStatusList_tailBufferOverflow() {
        int total = TAIL_SIZE + 2;
        for (int i = 1; i <= total; i++) {
            bsm.add(new InfoStatus("tail" + i, this));
        }
        List<Status> copy = bsm.getCopyOfStatusList();
        assertEquals(TAIL_SIZE, copy.size(),
                "Tail buffer should retain exactly TAIL_SIZE entries after overflow");
        assertEquals("tail3", copy.get(0).getMessage(),
                "Oldest retained entry should be 'tail3'");
        assertEquals("tail" + total, copy.get(copy.size() - 1).getMessage(),
                "Newest retained entry should be the last inserted");
    }

    @Test
    void getCopyOfStatusList_largeStatusList() throws Exception {
        @SuppressWarnings("unchecked")
        List<Status> internalList = (List<Status>) getField(bsm, "statusList");
        for (int i = 1; i <= 200; i++) {
            internalList.add(new InfoStatus("list" + i, this));
        }
        List<Status> copy = bsm.getCopyOfStatusList();
        assertEquals(200, copy.size(), "All 200 entries must be returned");
        assertEquals("list1", copy.get(0).getMessage());
        assertEquals("list200", copy.get(199).getMessage());
    }

    @Test
    void getCopyOfStatusList_distinctInstances() {
        bsm.add(new InfoStatus("x", this));
        bsm.add(new InfoStatus("y", this));
        List<Status> first = bsm.getCopyOfStatusList();
        List<Status> second = bsm.getCopyOfStatusList();
        assertNotSame(first, second, "Each call must return a new List instance");
        assertEquals(first, second, "Both lists must contain identical elements");
    }

    @Test
    void getCopyOfStatusList_tailBufferWrapAround() {
        for (int i = 1; i <= 152; i++) {
            bsm.add(new InfoStatus("tail" + i, this));
        }
        List<Status> copy = bsm.getCopyOfStatusList();
        assertEquals(TAIL_SIZE, copy.size(),
                "After wrap‑around the buffer holds TAIL_SIZE entries");
        assertEquals("tail3", copy.get(0).getMessage());
        assertEquals("tail152", copy.get(copy.size() - 1).getMessage());
    }

    @Test
    void getCopyOfStatusList_snapshotConsistency() throws Exception {
        // Local helper that holds the lock.
        class LockHolder implements Callable<Void> {
            private final BasicStatusManager manager;
            private final long holdMillis;
            private final CountDownLatch readyLatch;

            LockHolder(BasicStatusManager manager, long holdMillis, CountDownLatch readyLatch) {
                this.manager = manager;
                this.holdMillis = holdMillis;
                this.readyLatch = readyLatch;
            }

            @Override
            public Void call() throws Exception {
                Object lock = getField(manager, "statusListLock");
                synchronized (lock) {
                    readyLatch.countDown();
                    Thread.sleep(holdMillis);
                }
                return null;
            }
        }

        bsm.add(new InfoStatus("initial", this));
        CountDownLatch lockAcquired = new CountDownLatch(1);
        ExecutorService exec = Executors.newFixedThreadPool(2);
        Future<Void> holderFuture = exec.submit(new LockHolder(bsm, 200, lockAcquired));

        assertTrue(lockAcquired.await(5, TimeUnit.SECONDS), "Lock holder should acquire lock quickly");

        Future<?> adder = exec.submit(() -> bsm.add(new InfoStatus("addedDuringLock", this)));

        Thread.sleep(50); // give the adder a chance to block

        List<Status> snapshot = bsm.getCopyOfStatusList();

        holderFuture.get(); // ensure lock holder has finished
        adder.get();        // ensure adder has finished

        assertTrue(snapshot.stream().anyMatch(s -> "initial".equals(s.getMessage())));
        assertTrue(snapshot.stream().anyMatch(s -> "addedDuringLock".equals(s.getMessage())));

        exec.shutdownNow();
    }

    @Test
    void getCopyOfStatusList_nullStatusList() throws Exception {
        setField(bsm, "statusList", null);
        assertThrows(NullPointerException.class, () -> bsm.getCopyOfStatusList(),
                "A null statusList should cause NPE");
    }

    @Test
    void getCopyOfStatusList_nullTailBuffer() throws Exception {
        setField(bsm, "tailBuffer", null);
        assertThrows(NullPointerException.class, () -> bsm.getCopyOfStatusList(),
                "A null tailBuffer should cause NPE");
    }

    @Test
    void getCopyOfStatusList_nullStatusListLock() throws Exception {
        setField(bsm, "statusListLock", null);
        assertThrows(NullPointerException.class, () -> bsm.getCopyOfStatusList(),
                "A null lock should cause NPE when entering the synchronized block");
    }

    @Test
    void getCopyOfStatusList_corruptedTailBuffer(@Mock CyclicBuffer<Status> mockedTail) {
        Mockito.when(mockedTail.asList()).thenThrow(new IllegalStateException("boom"));
        try {
            setField(bsm, "tailBuffer", mockedTail);
        } catch (Exception e) {
            fail("Reflection failed: " + e);
        }
        IllegalStateException ex = assertThrows(IllegalStateException.class,
                () -> bsm.getCopyOfStatusList(),
                "Exception from tailBuffer.asList() must propagate");
        assertEquals("boom", ex.getMessage());
    }

    @Test
    void getCopyOfStatusList_corruptedStatusList() throws Exception {
        List<Status> badList = new ArrayList<Status>() {
            @Override
            public Iterator<Status> iterator() {
                throw new IllegalStateException("iterator broken");
            }
        };
        setField(bsm, "statusList", badList);
        IllegalStateException ex = assertThrows(IllegalStateException.class,
                () -> bsm.getCopyOfStatusList(),
                "Exception from copying statusList must propagate");
        assertEquals("iterator broken", ex.getMessage());
    }
}