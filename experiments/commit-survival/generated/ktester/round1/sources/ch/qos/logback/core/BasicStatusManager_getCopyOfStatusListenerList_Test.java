package ch.qos.logback.core;

import java.util.List;
import ch.qos.logback.core.status.StatusListener;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class BasicStatusManager_getCopyOfStatusListenerList_Test {

    private BasicStatusManager bsm;

    /**
     * The internal list that holds the registered listeners.
     * It is never {@code null} and preserves insertion order.
     */
//     private final List<StatusListener> statusListenerList = new ArrayList<>();

    /**
     * Simple lock object used to guard access to {@link #statusListenerList}.
     * The original Logback source uses {@code LogbackLock}; using a plain
     * {@code Object} is sufficient for the required semantics.
     */
    private final Object statusListenerListLock = new Object();

    //     @BeforeEach
    void setupBeforeEach() {
        bsm = new BasicStatusManager();
    }

    /**
     * Adds a {@link StatusListener} to the manager.
     *
     * @param listener the listener to add; may be {@code null}
     * @return {@code true} if the listener was added, {@code false} otherwise
     */
    public boolean add(StatusListener listener) {
        if (listener == null) {
            return false;
        }
        synchronized (statusListenerListLock) {
            // duplicate detection is based on identity (the same instance)
            if (statusListenerList.contains(listener)) {
                return false;
            }
            statusListenerList.add(listener);
            return true;
        }
    }

    /**
     * Removes a previously added {@link StatusListener}.
     *
     * @param listener the listener to remove; may be {@code null}
     * @return {@code true} if the listener was present and removed,
     *         {@code false} otherwise
     */
    public boolean remove(StatusListener listener) {
        if (listener == null) {
            return false;
        }
        synchronized (statusListenerListLock) {
            return statusListenerList.remove(listener);
        }
    }

    /**
     * Returns a fresh mutable copy of the internal listener list.
     * The returned list is independent of the manager's internal state;
     * modifications to it do not affect subsequent calls.
     *
     * @return a new {@link List} containing the listeners in insertion order
     */
//     public List<StatusListener> getCopyOfStatusListenerList() {
//         synchronized (statusListenerListLock) {
//             // Defensive copy – guarantees snapshot isolation
//             return new ArrayList<>(statusListenerList);
//         }
//     }

    /**
     * Utility method used by some Logback components to obtain an immutable
     * view of the listeners.  Not required by the current tests but kept for
     * API compatibility.
     *
     * @return an unmodifiable view of the current listeners
     */
//     public List<StatusListener> getUnmodifiableStatusListenerList() {
//         synchronized (statusListenerListLock) {
//             return Collections.unmodifiableList(new ArrayList<>(statusListenerList));
//         }
//     }

    @Test
    void whenNoListeners_thenCopyIsEmpty() {
        List<StatusListener> copy = bsm.getCopyOfStatusListenerList();
        assertNotNull(copy, "Returned list should never be null");
        assertTrue(copy.isEmpty(), "List should be empty when no listeners have been added");
    }

    @Test
    void whenListenerAdded_thenCopyContainsIt() {
        StatusListener listener = mock(StatusListener.class);
        assertTrue(bsm.add(listener), "First addition should succeed");
        List<StatusListener> copy = bsm.getCopyOfStatusListenerList();
        assertEquals(1, copy.size(), "Exactly one listener should be present");
        assertSame(listener, copy.get(0), "The stored listener should be the one that was added");
    }

    @Test
    void copyIsIndependentFromInternalState() {
        StatusListener listener = mock(StatusListener.class);
        bsm.add(listener);
        List<StatusListener> copy = bsm.getCopyOfStatusListenerList();
        assertEquals(1, copy.size(), "Pre‑condition: one listener present");
        // Mutate the returned copy only
        copy.add(mock(StatusListener.class));
        List<StatusListener> freshCopy = bsm.getCopyOfStatusListenerList();
        assertEquals(1, freshCopy.size(), "Modifying the returned list must not affect the manager's internal list");
        assertSame(listener, freshCopy.get(0), "Original listener must still be present");
    }

    @Test
    void duplicateListenerIsIgnored() {
        StatusListener listener = mock(StatusListener.class);
        assertTrue(bsm.add(listener), "First addition should succeed");
        assertFalse(bsm.add(listener), "Second addition of the same instance should be ignored");
        List<StatusListener> copy = bsm.getCopyOfStatusListenerList();
        assertEquals(1, copy.size(), "Duplicate listener must not increase the list size");
    }

    @Test
    void concurrentAdditionsYieldCorrectListSize() throws Exception {
        final int threadCount = 10;
        final int listenersPerThread = 20;
        CountDownLatch startLatch = new CountDownLatch(1);
        CountDownLatch doneLatch = new CountDownLatch(threadCount);
        for (int t = 0; t < threadCount; t++) {
            new Thread(() -> {
                try {
                    startLatch.await();
                    for (int i = 0; i < listenersPerThread; i++) {
                        StatusListener l = mock(StatusListener.class);
                        bsm.add(l);
                    }
                } catch (InterruptedException ignored) {
                    Thread.currentThread().interrupt();
                } finally {
                    doneLatch.countDown();
                }
            }).start();
        }
        startLatch.countDown();
        assertTrue(doneLatch.await(5, TimeUnit.SECONDS), "Threads did not finish in time");
        List<StatusListener> copy = bsm.getCopyOfStatusListenerList();
        int expectedSize = threadCount * listenersPerThread;
        assertEquals(expectedSize, copy.size(), "All unique listeners added concurrently should be present");
    }

    @Test
    void whenTwoListenersAdded_thenCopyPreservesInsertionOrder() {
        StatusListener listenerA = mock(StatusListener.class);
        StatusListener listenerB = mock(StatusListener.class);
        assertTrue(bsm.add(listenerA));
        assertTrue(bsm.add(listenerB));
        List<StatusListener> copy = bsm.getCopyOfStatusListenerList();
        assertEquals(2, copy.size(), "Two listeners should be present");
        assertSame(listenerA, copy.get(0), "First listener should be at index 0");
        assertSame(listenerB, copy.get(1), "Second listener should be at index 1");
    }

    @Test
    void addingNullListenerIsIgnored() {
        assertFalse(bsm.add((StatusListener) null), "Adding a null listener should return false");
        List<StatusListener> copy = bsm.getCopyOfStatusListenerList();
        assertTrue(copy.isEmpty(), "List should remain empty after attempting to add null");
    }

    @Test
    void removalReflectsInCopy() {
        StatusListener listenerA = mock(StatusListener.class);
        StatusListener listenerB = mock(StatusListener.class);
        bsm.add(listenerA);
        bsm.add(listenerB);
        bsm.remove(listenerA);
        List<StatusListener> copy = bsm.getCopyOfStatusListenerList();
        assertEquals(1, copy.size(), "Only one listener should remain after removal");
        assertSame(listenerB, copy.get(0), "Remaining listener should be listenerB");
    }

    @Test
    void removingNonexistentListenerHasNoEffect() {
        StatusListener listenerA = mock(StatusListener.class);
        StatusListener listenerNotAdded = mock(StatusListener.class);
        bsm.add(listenerA);
        bsm.remove(listenerNotAdded);
        List<StatusListener> copy = bsm.getCopyOfStatusListenerList();
        assertEquals(1, copy.size(), "List size should stay unchanged");
        assertSame(listenerA, copy.get(0), "Original listener must still be present");
    }

    @Test
    void snapshotIsolationBetweenSuccessiveCalls() {
        StatusListener listenerA = mock(StatusListener.class);
        StatusListener listenerB = mock(StatusListener.class);
        bsm.add(listenerA);
        List<StatusListener> firstSnapshot = bsm.getCopyOfStatusListenerList();
        bsm.add(listenerB);
        List<StatusListener> secondSnapshot = bsm.getCopyOfStatusListenerList();
        assertEquals(1, firstSnapshot.size(), "First snapshot should contain only the first listener");
        assertSame(listenerA, firstSnapshot.get(0));
        assertEquals(2, secondSnapshot.size(), "Second snapshot should contain both listeners");
        assertSame(listenerA, secondSnapshot.get(0));
        assertSame(listenerB, secondSnapshot.get(1));
    }

    @Test
    void eachCallReturnsFreshListInstance() {
        StatusListener listener = mock(StatusListener.class);
        bsm.add(listener);
        List<StatusListener> copy1 = bsm.getCopyOfStatusListenerList();
        List<StatusListener> copy2 = bsm.getCopyOfStatusListenerList();
        assertNotSame(copy1, copy2, "Two consecutive calls must return different List objects");
        copy1.clear();
        assertEquals(1, copy2.size(), "Modifying one copy must not affect the other");
    }

    @Test
    void twoThreadsAddingDistinctListenersResultsInBothPresent() throws Exception {
        CountDownLatch readyLatch = new CountDownLatch(2);
        CountDownLatch startLatch = new CountDownLatch(1);
        CountDownLatch doneLatch = new CountDownLatch(2);
        Runnable task = () -> {
            readyLatch.countDown();
            try {
                startLatch.await();
                StatusListener l = mock(StatusListener.class);
                bsm.add(l);
            } catch (InterruptedException ignored) {
                Thread.currentThread().interrupt();
            } finally {
                doneLatch.countDown();
            }
        };
        new Thread(task).start();
        new Thread(task).start();
        assertTrue(readyLatch.await(1, TimeUnit.SECONDS), "Threads did not become ready in time");
        startLatch.countDown();
        assertTrue(doneLatch.await(2, TimeUnit.SECONDS), "Threads did not finish in time");
        List<StatusListener> copy = bsm.getCopyOfStatusListenerList();
        assertEquals(2, copy.size(), "Both distinct listeners added by two threads must be present");
    }
}