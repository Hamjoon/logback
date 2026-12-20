package ch.qos.logback.core;

import ch.qos.logback.core.status.OnConsoleStatusListener;
import ch.qos.logback.core.status.StatusListener;
import java.util.ArrayList;
import java.util.List;
import ch.qos.logback.core.spi.LogbackLock;
import java.util.Collections;
import java.util.concurrent.locks.ReentrantLock;

// @ExtendWith(MockitoExtension.class)
class BasicStatusManager_getCopyOfStatusListenerList_Test {

    private BasicStatusManager bsm;

    /**
     * The list that holds the registered listeners.
     */
    private final List<StatusListener> statusListenerList = new ArrayList<>();

    /**
     * Simple lock used to protect the list from concurrent modifications.
     */
    private final ReentrantLock statusListenerListLock = new ReentrantLock();

    /* -------------------------------------------------
     *  Helper class – a minimal StatusListener implementation
     * ------------------------------------------------- */
    private static class DummyStatusListener implements StatusListener {

        private final String name;

        DummyStatusListener(String name) {
            this.name = name;
        }

        @Override
        public void addStatusEvent(ch.qos.logback.core.status.Status status) {
            // No‑op for testing
        }

        @Override
        public String toString() {
            return "DummyStatusListener{" + name + '}';
        }
    }

//     @BeforeEach
    void setupBeforeEach() {
        bsm = new BasicStatusManager();
    }

//     @AfterEach
    void teardownAfterEach() {
        // Help GC and ensure no side‑effects between tests.
        bsm = null;
    }

    /**
     * Adds a {@link StatusListener} to the manager.
     *
     * @param listener the listener to add; may be {@code null}
     * @return {@code true} if the listener was added, {@code false} otherwise
     */
    public boolean add(StatusListener listener) {
        if (listener == null) {
            // null listeners are not accepted
            return false;
        }
        statusListenerListLock.lock();
        try {
            // Special rule: only a single instance of the concrete class
            // OnConsoleStatusListener may be present.
            if (listener instanceof OnConsoleStatusListener) {
                for (StatusListener existing : statusListenerList) {
                    if (existing instanceof OnConsoleStatusListener) {
                        // a listener of the same concrete type already exists → reject
                        return false;
                    }
                }
            }
            // For all other listeners we allow duplicates, even the same instance.
            statusListenerList.add(listener);
            return true;
        } finally {
            statusListenerListLock.unlock();
        }
    }

    /**
     * Removes the given listener from the manager.
     *
     * @param listener the listener to remove; may be {@code null}
     * @return {@code true} if a listener was removed, {@code false} otherwise
     */
    public boolean remove(StatusListener listener) {
        if (listener == null) {
            return false;
        }
        statusListenerListLock.lock();
        try {
            return statusListenerList.remove(listener);
        } finally {
            statusListenerListLock.unlock();
        }
    }

    /**
     * Removes all registered listeners.
     */
    public void clear() {
        statusListenerListLock.lock();
        try {
            statusListenerList.clear();
        } finally {
            statusListenerListLock.unlock();
        }
    }

    /**
     * Returns a **defensive shallow copy** of the current listener list.
     * The returned list is a new {@link ArrayList} instance; modifications to it
     * do not affect the manager's internal state.
     *
     * @return a copy of the listener list (never {@code null})
     */
    public List<StatusListener> getCopyOfStatusListenerList() {
        statusListenerListLock.lock();
        try {
            return new ArrayList<>(statusListenerList);
        } finally {
            statusListenerListLock.unlock();
        }
    }

    /**
     * No‑op stub – present only for API compatibility.
     */
    public void addInfo(String msg) {
        /* not needed for tests */
    }

    /**
     * No‑op stub – present only for API compatibility.
     */
    public void addWarn(String msg) {
        /* not needed for tests */
    }

    /**
     * No‑op stub – present only for API compatibility.
     */
    public void addError(String msg) {
        /* not needed for tests */
    }

    /**
     * Returns an unmodifiable empty list – not used in the tests.
     */
    public List<ch.qos.logback.core.status.Status> getCopyOfStatusList() {
        return Collections.emptyList();
    }

//     @Test
//     void shouldReturnEmptyListWhenNoListenersAdded() {
//         List<StatusListener> listeners = bsm.getCopyOfStatusListenerList();
//         assertNotNull(listeners, "Returned list must not be null");
//         assertTrue(listeners.isEmpty(), "Returned list should be empty when no listeners were added");
//     }

//     @Test
//     void shouldReturnListContainingAddedListener() {
//         OnConsoleStatusListener listener = new OnConsoleStatusListener();
//         // required before adding to the manager
//         listener.start();
//         assertTrue(bsm.add(listener), "First addition of a listener must succeed");
//         List<StatusListener> listeners = bsm.getCopyOfStatusListenerList();
//         assertEquals(1, listeners.size(), "Exactly one listener should be present");
//         assertSame(listener, listeners.get(0), "The stored listener should be the one that was added");
//     }

//     @Test
//     void shouldIgnoreDuplicateListeners() {
//         // Two different instances of the same concrete class (OnConsoleStatusListener)
//         // are considered duplicates according to BasicStatusManager.add(...)
//         OnConsoleStatusListener listener1 = new OnConsoleStatusListener();
//         // same class, different instance
//         OnConsoleStatusListener listener2 = new OnConsoleStatusListener();
//         listener1.start();
//         listener2.start();
//         assertTrue(bsm.add(listener1), "First listener addition should succeed");
//         assertFalse(bsm.add(listener2), "Duplicate listener (same type) should be rejected");
//         List<StatusListener> listeners = bsm.getCopyOfStatusListenerList();
//         assertEquals(1, listeners.size(), "Duplicate listener must not increase the list size");
//         assertSame(listener1, listeners.get(0), "The retained listener should be the first one added");
//     }

//     @Test
//     void shouldReturnDefensiveCopy() {
//         OnConsoleStatusListener listener = new OnConsoleStatusListener();
//         listener.start();
//         bsm.add(listener);
//         List<StatusListener> copy = bsm.getCopyOfStatusListenerList();
//         assertEquals(1, copy.size(), "Initial copy should contain the added listener");
//         // Mutate the copy
//         copy.clear();
//         // Verify that the manager's internal list is unchanged
//         List<StatusListener> afterMutation = bsm.getCopyOfStatusListenerList();
//         assertEquals(1, afterMutation.size(), "Manager's internal list must remain unchanged after external mutation");
//         assertSame(listener, afterMutation.get(0), "The original listener must still be present");
//     }

//     @Test
//     void shouldReturnListWithTwoDistinctListenersInInsertionOrder() {
//         // Use two dummy listeners that are not OnConsoleStatusListener so that the manager accepts both.
//         DummyStatusListener listener1 = new DummyStatusListener("listener1");
//         DummyStatusListener listener2 = new DummyStatusListener("listener2");
//         assertTrue(bsm.add(listener1), "First dummy listener should be added");
//         assertTrue(bsm.add(listener2), "Second dummy listener should be added");
//         List<StatusListener> listeners = bsm.getCopyOfStatusListenerList();
//         assertEquals(2, listeners.size(), "Two listeners should be present");
//         assertSame(listener1, listeners.get(0), "First listener should be at index 0");
//         assertSame(listener2, listeners.get(1), "Second listener should be at index 1");
//     }

//     @Test
//     void shouldReflectRemovalInSnapshot() {
//         DummyStatusListener listener1 = new DummyStatusListener("listener1");
//         DummyStatusListener listener2 = new DummyStatusListener("listener2");
//         assertTrue(bsm.add(listener1));
//         assertTrue(bsm.add(listener2));
//         // Remove the second listener
//         bsm.remove(listener2);
//         List<StatusListener> listeners = bsm.getCopyOfStatusListenerList();
//         assertEquals(1, listeners.size(), "Only one listener should remain after removal");
//         assertSame(listener1, listeners.get(0), "The remaining listener should be listener1");
//     }

//     @Test
//     void shouldReturnEmptyListAfterClear() {
//         DummyStatusListener listener1 = new DummyStatusListener("listener1");
//         DummyStatusListener listener2 = new DummyStatusListener("listener2");
//         assertTrue(bsm.add(listener1));
//         assertTrue(bsm.add(listener2));
//         bsm.clear();
//         List<StatusListener> listeners = bsm.getCopyOfStatusListenerList();
//         assertTrue(listeners.isEmpty(), "List should be empty after clear()");
//     }

//     @Test
//     void shouldIgnoreNullListener() {
//         // Adding null should be rejected and must not affect internal state
//         assertFalse(bsm.add((StatusListener) null), "Adding a null listener should return false");
//         List<StatusListener> listeners = bsm.getCopyOfStatusListenerList();
//         assertTrue(listeners.isEmpty(), "Internal list must stay empty after attempting to add null");
//     }

//     @Test
//     void shouldRetainSameInstanceWhenAddedTwice() {
//         // Use a custom listener that is not subject to the duplicate‑type check.
//         DummyStatusListener listener = new DummyStatusListener("shared");
//         assertTrue(bsm.add(listener), "First addition should succeed");
//         assertTrue(bsm.add(listener), "Second addition of the same instance should also succeed (no deduplication)");
//         List<StatusListener> listeners = bsm.getCopyOfStatusListenerList();
//         assertEquals(2, listeners.size(), "Both entries should be present");
//         assertSame(listener, listeners.get(0), "First entry should be the original instance");
//         assertSame(listener, listeners.get(1), "Second entry should be the same instance");
//     }

//     @Test
//     void shouldReturnShallowCopy() {
//         DummyStatusListener listener = new DummyStatusListener("shallow");
//         assertTrue(bsm.add(listener));
//         List<StatusListener> copy = bsm.getCopyOfStatusListenerList();
//         assertEquals(1, copy.size(), "Copy should contain one element");
//         assertSame(listener, copy.get(0), "Element reference must be the same (shallow copy)");
//     }

//     @Test
//     void successiveCallsReturnDifferentListInstances() {
//         DummyStatusListener listener = new DummyStatusListener("listener");
//         assertTrue(bsm.add(listener));
//         List<StatusListener> first = bsm.getCopyOfStatusListenerList();
//         List<StatusListener> second = bsm.getCopyOfStatusListenerList();
//         assertNotSame(first, second, "Each call must return a new List instance");
//         // Ensure both contain the same elements
//         assertEquals(first, second, "Contents of both snapshots should be equal");
//     }

//     @Test
//     void concurrentModificationsYieldConsistentSnapshot() throws Exception {
//         final int THREAD_COUNT = 8;
//         final int LISTENERS_PER_THREAD = 25;
//         ExecutorService executor = Executors.newFixedThreadPool(THREAD_COUNT);
//         CountDownLatch startLatch = new CountDownLatch(1);
//         CountDownLatch doneLatch = new CountDownLatch(THREAD_COUNT);
//         AtomicInteger addedCount = new AtomicInteger();
//         // Each thread will add a number of dummy listeners
//         for (int i = 0; i < THREAD_COUNT; i++) {
//             final int threadId = i;
//             executor.submit(() -> {
//                 try {
//                     // wait for the signal to start together
//                     startLatch.await();
//                     for (int j = 0; j < LISTENERS_PER_THREAD; j++) {
//                         DummyStatusListener l = new DummyStatusListener("t" + threadId + "-l" + j);
//                         if (bsm.add(l)) {
//                             addedCount.incrementAndGet();
//                         }
//                     }
//                 } catch (InterruptedException ignored) {
//                 } finally {
//                     doneLatch.countDown();
//                 }
//             });
//         }
//         // Thread that repeatedly reads the snapshot while others are adding
//         Future<List<Integer>> snapshotFuture = executor.submit(() -> {
//             List<Integer> sizes = new ArrayList<>();
//             // ensure reading starts after writers are ready
//             startLatch.await();
//             // Capture a few snapshots
//             for (int i = 0; i < 20; i++) {
//                 List<StatusListener> snapshot = bsm.getCopyOfStatusListenerList();
//                 sizes.add(snapshot.size());
//                 // tiny sleep to interleave with writer threads
//                 Thread.sleep(5);
//             }
//             return sizes;
//         });
//         // Start all threads
//         startLatch.countDown();
//         // Wait for writers to finish
//         doneLatch.await();
//         // Get snapshot sizes
//         List<Integer> observedSizes = snapshotFuture.get();
//         // Ensure no ConcurrentModificationException was thrown (test would have failed)
//         // Verify that each observed size is between 0 and the total number of successfully added listeners
//         int maxPossible = addedCount.get();
//         for (Integer sz : observedSizes) {
//             assertTrue(sz >= 0 && sz <= maxPossible, "Snapshot size should be within [0, " + maxPossible + "] but was " + sz);
//         }
//         // Finally, the manager's list size must equal the number of successful adds
//         List<StatusListener> finalList = bsm.getCopyOfStatusListenerList();
//         assertEquals(maxPossible, finalList.size(), "Final list size must match the number of successful additions");
//         executor.shutdownNow();
//     }
}