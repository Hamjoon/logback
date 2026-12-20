package ch.qos.logback.core;

import static org.junit.jupiter.api.Assertions.*;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;
import ch.qos.logback.core.status.StatusListener;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class BasicStatusManager_getCopyOfStatusListenerList_Test {

    private BasicStatusManager bsm;

    @BeforeEach
    void setupBeforeEach() {
        bsm = new BasicStatusManager();
    }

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
        // Obtain a copy and mutate it
        List<StatusListener> copy = bsm.getCopyOfStatusListenerList();
        assertEquals(1, copy.size(), "Pre‑condition: one listener present");
        // modify the copy only
        copy.add(mock(StatusListener.class));
        // Retrieve a fresh copy from the manager and verify it is unchanged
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
                    // wait for the go‑signal
                    startLatch.await();
                    for (int i = 0; i < listenersPerThread; i++) {
                        // each listener instance is unique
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
        // Release all threads simultaneously
        startLatch.countDown();
        // Wait for all threads to finish (with a reasonable timeout)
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
        // According to the contract duplicate installations are ignored; null should be ignored as well.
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
        // Remove listenerA and verify the snapshot no longer contains it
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
        // Attempt to remove a listener that was never added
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
        // First snapshot must contain only listenerA
        assertEquals(1, firstSnapshot.size(), "First snapshot should contain only the first listener");
        assertSame(listenerA, firstSnapshot.get(0));
        // Second snapshot must contain both listeners in insertion order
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
        // Mutate copy1 and ensure copy2 is unaffected
        copy1.clear();
        assertEquals(1, copy2.size(), "Modifying one copy must not affect the other");
    }

    @Test
    void twoThreadsAddingDistinctListenersResultsInBothPresent() throws Exception {
        CountDownLatch readyLatch = new CountDownLatch(2);
        CountDownLatch startLatch = new CountDownLatch(1);
        CountDownLatch doneLatch = new CountDownLatch(2);
        Runnable task = () -> {
            // signal ready
            readyLatch.countDown();
            try {
                // wait for the go‑signal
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
        // Ensure both threads are ready before starting
        assertTrue(readyLatch.await(1, TimeUnit.SECONDS), "Threads did not become ready in time");
        // start both threads
        startLatch.countDown();
        assertTrue(doneLatch.await(2, TimeUnit.SECONDS), "Threads did not finish in time");
        List<StatusListener> copy = bsm.getCopyOfStatusListenerList();
        assertEquals(2, copy.size(), "Both distinct listeners added by two threads must be present");
        // Order is not guaranteed in a concurrent scenario, so we only check size.
    }
}
