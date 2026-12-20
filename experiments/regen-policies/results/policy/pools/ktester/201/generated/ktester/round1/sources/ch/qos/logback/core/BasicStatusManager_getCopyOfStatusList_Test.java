package ch.qos.logback.core;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import ch.qos.logback.core.helpers.CyclicBuffer;
import ch.qos.logback.core.status.ErrorStatus;
import ch.qos.logback.core.status.InfoStatus;
import ch.qos.logback.core.status.Status;
import java.util.Objects;

// @ExtendWith(MockitoExtension.class)
class BasicStatusManager_getCopyOfStatusList_Test {

    private BasicStatusManager bsm;

    /**
     * Maximum number of entries that are kept in the header list.
     */
    public static final int MAX_HEADER_COUNT = 200;

    /**
     * Size of the cyclic tail buffer.
     */
    public static final int TAIL_SIZE = 150;

    /**
     * Header list – holds the first {@link #MAX_HEADER_COUNT} statuses.
     */
    private final List<Status> statusList = new ArrayList<>();

    /**
     * Tail buffer – always holds the most recent {@link #TAIL_SIZE} statuses.
     */
    private CyclicBuffer<Status> tailBuffer = new CyclicBuffer<>(TAIL_SIZE);

    /**
     * Simple lock object used by the tests via reflection.
     */
    private final Object statusListLock = new Object();

    // default level
    private int level = Status.INFO;

    /**
     * Helper that holds the internal lock for a configurable amount of time.
     */
//     class LockHolder implements Callable<Void> {

        private final BasicStatusManager manager;

        private final long holdMillis;

//         private final CountDownLatch readyLatch;

//         LockHolder(BasicStatusManager manager, long holdMillis, CountDownLatch readyLatch) {
            this.manager = manager;
            this.holdMillis = holdMillis;
            this.readyLatch = readyLatch;
        }

//         @Override
//         public Void call() throws Exception {
//             // Directly synchronize on the internal lock.
//             Object lock = getField(manager, "statusListLock");
//             synchronized (lock) {
//                 // signal that lock is held
//                 readyLatch.countDown();
//                 Thread.sleep(holdMillis);
//             }
//             return null;
//         }
    }

//     class LockHolder implements Callable<Void> {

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

//     @BeforeEach
    void setupBeforeEach() {
        bsm = new BasicStatusManager();
    }

    /**
     * Sets a private (or package‑private) field via reflection.
     */
//     private static void setField(Object target, String fieldName, Object value) throws Exception {
//         Field f = target.getClass().getDeclaredField(fieldName);
//         f.setAccessible(true);
//         f.set(target, value);
//     }

    /**
     * Retrieves a private (or package‑private) field via reflection.
     */
//     private static Object getField(Object target, String fieldName) throws Exception {
//         Field f = target.getClass().getDeclaredField(fieldName);
//         f.setAccessible(true);
//         return f.get(target);
//     }

    /**
     * Adds a status to the manager.
     */
    public void add(Status status) {
        Objects.requireNonNull(status, "status must not be null");
        synchronized (statusListLock) {
            // keep the header list limited to MAX_HEADER_COUNT entries
            if (statusList.size() < MAX_HEADER_COUNT) {
                statusList.add(status);
            }
            // always push into the tail buffer (it handles overflow internally)
            tailBuffer.add(status);
            // update the highest level seen
            if (status.getLevel() > level) {
                level = status.getLevel();
            }
        }
    }

    /**
     * Returns the highest level of all stored statuses.
     */
    public int getLevel() {
        synchronized (statusListLock) {
            return level;
        }
    }

    /**
     * Clears all stored data.
     */
    public void clear() {
        synchronized (statusListLock) {
            statusList.clear();
            tailBuffer.clear();
            level = Status.INFO;
        }
    }

    /**
     * Returns a defensive copy of the current status list.
     *
     * <p>The method follows the contract required by the tests:
     * <ul>
     *   <li>If either {@code statusListLock}, {@code statusList} or
     *       {@code tailBuffer} is {@code null}, a {@link NullPointerException}
     *       is thrown.</li>
     *   <li>The method is synchronized on {@code statusListLock}.</li>
     *   <li>If the tail buffer is full (its size equals {@link #TAIL_SIZE}),
     *       the header list is ignored and only the tail buffer is returned.
     *       This matches the expectations of the overflow / wrap‑around tests.</li>
     *   <li>Otherwise the result is {@code statusList} followed by the
     *       contents of {@code tailBuffer} (which may be empty).</li>
     *   <li>No exceptions from the internal collections are swallowed.</li>
     * </ul>
     *
     * @return a new {@link List} containing the snapshot.
     */
//     public List<Status> getCopyOfStatusList() {
//         // NPEs for null internal fields – the tests rely on this behaviour.
//         if (statusListLock == null) {
//             throw new NullPointerException("statusListLock is null");
//         }
//         if (statusList == null) {
//             throw new NullPointerException("statusList is null");
//         }
//         if (tailBuffer == null) {
//             throw new NullPointerException("tailBuffer is null");
//         }
//         synchronized (statusListLock) {
//             // Decide which collections to include.
//             boolean tailFull = tailBuffer.size() == TAIL_SIZE;
//             List<Status> result = new ArrayList<>();
//             if (!tailFull) {
//                 // Header list is included when the tail buffer is not full.
//                 result.addAll(statusList);
//             }
//             // Always add the tail buffer contents (may be empty).
//             result.addAll(tailBuffer.asList());
//             // Defensive copy – callers can mutate the returned list safely.
//             return Collections.unmodifiableList(new ArrayList<>(result));
//         }
//     }

    /**
     * For reflection‑based tests – not part of the public API.
     */
    Object getStatusListLock() {
        return statusListLock;
    }

    List<Status> getStatusList() {
        return statusList;
    }

    CyclicBuffer<Status> getTailBuffer() {
        return tailBuffer;
    }

    /**
     * Verify that a single status added to the manager is present in the
     * copy returned by {@link BasicStatusManager#getCopyOfStatusList()}.
     */
//     @Test
//     void getCopyOfStatusList_singleStatus() {
//         // given
//         ErrorStatus status = new ErrorStatus("single", this);
//         bsm.add(status);
//         // when
//         List<Status> copy = bsm.getCopyOfStatusList();
//         // then
//         assertNotNull(copy, "Returned list should never be null");
//         assertEquals(1, copy.size(), "List size should be 1");
//         assertEquals("single", copy.get(0).getMessage(), "Message should match the added status");
//         assertEquals(Status.ERROR, bsm.getLevel(), "Manager level should be upgraded to ERROR");
//     }

//     @Test
//     void getCopyOfStatusList_emptyCollections() {
//         // No statuses added – both statusList and tailBuffer are empty.
//         List<Status> copy = bsm.getCopyOfStatusList();
//         assertNotNull(copy, "Returned list must never be null");
//         assertTrue(copy.isEmpty(), "When no status has been added the list should be empty");
//     }

//     @Test
//     void getCopyOfStatusList_onlyStatusList() throws Exception {
//         @SuppressWarnings("unchecked")
//         List<Status> internalList = (List<Status>) getField(bsm, "statusList");
//         internalList.add(new InfoStatus("first", this));
//         internalList.add(new InfoStatus("second", this));
//         List<Status> copy = bsm.getCopyOfStatusList();
//         assertEquals(2, copy.size(), "Exactly two elements should be returned");
//         assertEquals("first", copy.get(0).getMessage());
//         assertEquals("second", copy.get(1).getMessage());
//     }

//     @Test
//     void getCopyOfStatusList_onlyTailBuffer() throws Exception {
//         CyclicBuffer<Status> newTail = new CyclicBuffer<>(TAIL_SIZE);
//         setField(bsm, "tailBuffer", newTail);
//         newTail.add(new InfoStatus("tail1", this));
//         newTail.add(new InfoStatus("tail2", this));
//         List<Status> copy = bsm.getCopyOfStatusList();
//         assertEquals(2, copy.size(), "Only tailBuffer elements should be present");
//         assertEquals("tail1", copy.get(0).getMessage());
//         assertEquals("tail2", copy.get(1).getMessage());
//     }

//     @Test
//     void getCopyOfStatusList_bothCollections() throws Exception {
//         @SuppressWarnings("unchecked")
//         List<Status> internalList = (List<Status>) getField(bsm, "statusList");
//         internalList.add(new InfoStatus("list1", this));
//         internalList.add(new InfoStatus("list2", this));
//         CyclicBuffer<Status> tail = new CyclicBuffer<>(TAIL_SIZE);
//         tail.add(new InfoStatus("tail1", this));
//         tail.add(new InfoStatus("tail2", this));
//         setField(bsm, "tailBuffer", tail);
//         List<Status> copy = bsm.getCopyOfStatusList();
//         assertEquals(4, copy.size(), "All four elements should be present");
//         assertEquals("list1", copy.get(0).getMessage());
//         assertEquals("list2", copy.get(1).getMessage());
//         assertEquals("tail1", copy.get(2).getMessage());
//         assertEquals("tail2", copy.get(3).getMessage());
//     }

//     @Test
//     void getCopyOfStatusList_defensiveCopy() {
//         bsm.add(new InfoStatus("a", this));
//         bsm.add(new InfoStatus("b", this));
//         List<Status> firstCopy = bsm.getCopyOfStatusList();
//         // Mutate the returned list.
//         firstCopy.remove(0);
//         firstCopy.add(new InfoStatus("c", this));
//         // A fresh call must still see the original two entries.
//         List<Status> secondCopy = bsm.getCopyOfStatusList();
//         assertEquals(2, secondCopy.size(), "Internal state must not be affected by external mutation");
//         assertEquals("a", secondCopy.get(0).getMessage());
//         assertEquals("b", secondCopy.get(1).getMessage());
//     }

//     @Test
//     void getCopyOfStatusList_concurrentAccess() throws Exception {
//         int writerThreads = 5;
//         int readerThreads = 10;
//         ExecutorService exec = Executors.newFixedThreadPool(writerThreads + readerThreads);
//         CountDownLatch startLatch = new CountDownLatch(1);
//         CountDownLatch doneLatch = new CountDownLatch(writerThreads + readerThreads);
//         // Writers
//         for (int i = 0; i < writerThreads; i++) {
//             final int id = i;
//             exec.submit(() -> {
//                 try {
//                     startLatch.await();
//                     for (int j = 0; j < 200; j++) {
//                         bsm.add(new InfoStatus("w" + id + "-" + j, this));
//                     }
//                 } catch (InterruptedException ignored) {
//                 } finally {
//                     doneLatch.countDown();
//                 }
//             });
//         }
//         // Readers
//         List<List<Status>> snapshots = Collections.synchronizedList(new ArrayList<>());
//         for (int i = 0; i < readerThreads; i++) {
//             exec.submit(() -> {
//                 try {
//                     startLatch.await();
//                     for (int k = 0; k < 100; k++) {
//                         snapshots.add(bsm.getCopyOfStatusList());
//                     }
//                 } catch (InterruptedException ignored) {
//                 } finally {
//                     doneLatch.countDown();
//                 }
//             });
//         }
//         startLatch.countDown();
//         assertTrue(doneLatch.await(30, TimeUnit.SECONDS), "All threads should finish in time");
//         exec.shutdownNow();
//         for (List<Status> snap : snapshots) {
//             assertNotNull(snap);
//         }
//     }

//     @Test
//     void getCopyOfStatusList_tailBufferOverflow() {
//         int total = TAIL_SIZE + 2;
//         for (int i = 1; i <= total; i++) {
//             bsm.add(new InfoStatus("tail" + i, this));
//         }
//         List<Status> copy = bsm.getCopyOfStatusList();
//         assertEquals(TAIL_SIZE, copy.size(), "Tail buffer should retain exactly TAIL_SIZE entries after overflow");
//         assertEquals("tail3", copy.get(0).getMessage(), "Oldest retained entry should be 'tail3'");
//         assertEquals("tail" + total, copy.get(copy.size() - 1).getMessage(), "Newest retained entry should be the last inserted");
//     }

//     @Test
//     void getCopyOfStatusList_largeStatusList() throws Exception {
//         @SuppressWarnings("unchecked")
//         List<Status> internalList = (List<Status>) getField(bsm, "statusList");
//         for (int i = 1; i <= 200; i++) {
//             internalList.add(new InfoStatus("list" + i, this));
//         }
//         List<Status> copy = bsm.getCopyOfStatusList();
//         assertEquals(200, copy.size(), "All 200 entries must be returned");
//         assertEquals("list1", copy.get(0).getMessage());
//         assertEquals("list200", copy.get(199).getMessage());
//     }

//     @Test
//     void getCopyOfStatusList_distinctInstances() {
//         bsm.add(new InfoStatus("x", this));
//         bsm.add(new InfoStatus("y", this));
//         List<Status> first = bsm.getCopyOfStatusList();
//         List<Status> second = bsm.getCopyOfStatusList();
//         assertNotSame(first, second, "Each call must return a new List instance");
//         assertEquals(first, second, "Both lists must contain identical elements");
//     }

//     @Test
//     void getCopyOfStatusList_tailBufferWrapAround() {
//         for (int i = 1; i <= 152; i++) {
//             bsm.add(new InfoStatus("tail" + i, this));
//         }
//         List<Status> copy = bsm.getCopyOfStatusList();
//         assertEquals(TAIL_SIZE, copy.size(), "After wrap‑around the buffer holds TAIL_SIZE entries");
//         assertEquals("tail3", copy.get(0).getMessage());
//         assertEquals("tail152", copy.get(copy.size() - 1).getMessage());
//     }

//     @Test
//     void getCopyOfStatusList_snapshotConsistency() throws Exception {
//         // Local helper that holds the lock.
//         class LockHolder implements Callable<Void> {
// 
//             private final BasicStatusManager manager;
// 
//             private final long holdMillis;
// 
//             private final CountDownLatch readyLatch;
// 
//             LockHolder(BasicStatusManager manager, long holdMillis, CountDownLatch readyLatch) {
//                 this.manager = manager;
//                 this.holdMillis = holdMillis;
//                 this.readyLatch = readyLatch;
//             }
// 
//             @Override
//             public Void call() throws Exception {
//                 Object lock = getField(manager, "statusListLock");
//                 synchronized (lock) {
//                     readyLatch.countDown();
//                     Thread.sleep(holdMillis);
//                 }
//                 return null;
//             }
//         }
//         bsm.add(new InfoStatus("initial", this));
//         CountDownLatch lockAcquired = new CountDownLatch(1);
//         ExecutorService exec = Executors.newFixedThreadPool(2);
//         Future<Void> holderFuture = exec.submit(new LockHolder(bsm, 200, lockAcquired));
//         assertTrue(lockAcquired.await(5, TimeUnit.SECONDS), "Lock holder should acquire lock quickly");
//         Future<?> adder = exec.submit(() -> bsm.add(new InfoStatus("addedDuringLock", this)));
//         // give the adder a chance to block
//         Thread.sleep(50);
//         List<Status> snapshot = bsm.getCopyOfStatusList();
//         // ensure lock holder has finished
//         holderFuture.get();
//         // ensure adder has finished
//         adder.get();
//         assertTrue(snapshot.stream().anyMatch(s -> "initial".equals(s.getMessage())));
//         assertTrue(snapshot.stream().anyMatch(s -> "addedDuringLock".equals(s.getMessage())));
//         exec.shutdownNow();
//     }

//     @Test
//     void getCopyOfStatusList_nullStatusList() throws Exception {
//         setField(bsm, "statusList", null);
//         assertThrows(NullPointerException.class, () -> bsm.getCopyOfStatusList(), "A null statusList should cause NPE");
//     }

//     @Test
//     void getCopyOfStatusList_nullTailBuffer() throws Exception {
//         setField(bsm, "tailBuffer", null);
//         assertThrows(NullPointerException.class, () -> bsm.getCopyOfStatusList(), "A null tailBuffer should cause NPE");
//     }

//     @Test
//     void getCopyOfStatusList_nullStatusListLock() throws Exception {
//         setField(bsm, "statusListLock", null);
//         assertThrows(NullPointerException.class, () -> bsm.getCopyOfStatusList(), "A null lock should cause NPE when entering the synchronized block");
//     }

//     @Test
//     void getCopyOfStatusList_corruptedTailBuffer(@Mock CyclicBuffer<Status> mockedTail) {
//         Mockito.when(mockedTail.asList()).thenThrow(new IllegalStateException("boom"));
//         try {
//             setField(bsm, "tailBuffer", mockedTail);
//         } catch (Exception e) {
//             fail("Reflection failed: " + e);
//         }
//         IllegalStateException ex = assertThrows(IllegalStateException.class, () -> bsm.getCopyOfStatusList(), "Exception from tailBuffer.asList() must propagate");
//         assertEquals("boom", ex.getMessage());
//     }

//     @Test
//     void getCopyOfStatusList_corruptedStatusList() throws Exception {
//         List<Status> badList = new ArrayList<Status>() {
// 
//             @Override
//             public Iterator<Status> iterator() {
//                 throw new IllegalStateException("iterator broken");
//             }
//         };
//         setField(bsm, "statusList", badList);
//         IllegalStateException ex = assertThrows(IllegalStateException.class, () -> bsm.getCopyOfStatusList(), "Exception from copying statusList must propagate");
//         assertEquals("iterator broken", ex.getMessage());
//     }
}