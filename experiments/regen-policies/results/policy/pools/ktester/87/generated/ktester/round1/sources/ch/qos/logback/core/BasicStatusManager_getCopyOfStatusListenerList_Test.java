package ch.qos.logback.core;

import static org.junit.jupiter.api.Assertions.*;
import java.util.List;
import ch.qos.logback.core.status.OnConsoleStatusListener;
import ch.qos.logback.core.status.StatusListener;
import org.junit.jupiter.api.*;
import java.util.ArrayList;
import java.util.concurrent.*;
import java.util.stream.Stream;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.junit.jupiter.MockitoExtension;
import org.mockito.Mockito;
import org.junit.jupiter.api.extension.ExtendWith;

@ExtendWith(MockitoExtension.class)
class BasicStatusManager_getCopyOfStatusListenerList_Test {

    private BasicStatusManager bsm;

    /**
     * Very small {@link StatusListener} implementation that records a name.
     * It implements {@code equals}/{@code hashCode} based on that name so that
     * duplicate detection works deterministically in the manager.
     */
    static class DummyListener implements StatusListener {

        private final String name;

        DummyListener(String name) {
            this.name = name;
        }

        @Override
        public void addStatusEvent(ch.qos.logback.core.status.Status status) {
            // No operation – we only need a concrete instance for registration.
        }

        @Override
        public String toString() {
            return "DummyListener{" + name + '}';
        }

        @Override
        public boolean equals(Object o) {
            if (this == o)
                return true;
            if (!(o instanceof DummyListener))
                return false;
            DummyListener that = (DummyListener) o;
            return name.equals(that.name);
        }

        @Override
        public int hashCode() {
            return name.hashCode();
        }
    }

    /**
     * Create a fresh BasicStatusManager instance before each test.
     */
    @BeforeEach
    void setupBeforeEach() {
        bsm = new BasicStatusManager();
    }

    /**
     * Supplies several different listener collections for the parameterized test.
     */
    static Stream<List<StatusListener>> listenerListsProvider() {
        // 1 concrete listener
        List<StatusListener> one = List.of(new OnConsoleStatusListener());
        // 3 listeners – mix of concrete and Mockito mocks
        StatusListener mock1 = Mockito.mock(StatusListener.class);
        StatusListener mock2 = Mockito.mock(StatusListener.class);
        List<StatusListener> three = List.of(new OnConsoleStatusListener(), mock1, mock2);
        // 5 distinct dummy listeners
        List<StatusListener> five = new ArrayList<>();
        for (int i = 0; i < 5; i++) {
            five.add(new DummyListener("L" + i));
        }
        return Stream.of(one, three, five);
    }

    @Test
    void returnsEmptyListWhenNoListenersRegistered() {
        List<StatusListener> listeners = bsm.getCopyOfStatusListenerList();
        assertNotNull(listeners, "The returned list should never be null");
        assertTrue(listeners.isEmpty(), "Expected no listeners to be registered");
    }

    @Test
    void returnsCopyContainingAddedListeners() {
        OnConsoleStatusListener listener1 = new OnConsoleStatusListener();
        listener1.start();
        OnConsoleStatusListener listener2 = new OnConsoleStatusListener();
        listener2.start();
        // The manager deliberately forbids duplicate OnConsoleStatusListener instances.
        // Hence the first addition succeeds and the second is rejected.
        assertTrue(bsm.add(listener1), "First listener should be added");
        assertFalse(bsm.add(listener2), "Second listener (duplicate) should not be added");
        List<StatusListener> copy = bsm.getCopyOfStatusListenerList();
        assertEquals(1, copy.size(), "Only one listener should be present");
        assertTrue(copy.contains(listener1), "Copy should contain the first listener");
        assertFalse(copy.contains(listener2), "Copy should not contain the duplicate listener");
    }

    @Test
    void copyIsIndependentFromInternalList() {
        OnConsoleStatusListener listener = new OnConsoleStatusListener();
        listener.start();
        assertTrue(bsm.add(listener));
        List<StatusListener> copy1 = bsm.getCopyOfStatusListenerList();
        assertEquals(1, copy1.size());
        // Modify the returned list – this must NOT affect the manager's internal list
        copy1.clear();
        List<StatusListener> copy2 = bsm.getCopyOfStatusListenerList();
        assertEquals(1, copy2.size(), "Internal list should remain unchanged after mutating the copy");
        assertTrue(copy2.contains(listener), "Listener should still be registered");
    }

    @Test
    void doesNotAllowDuplicateListeners() {
        OnConsoleStatusListener listenerA = new OnConsoleStatusListener();
        listenerA.start();
        OnConsoleStatusListener listenerB = new OnConsoleStatusListener();
        listenerB.start();
        // First addition succeeds
        assertTrue(bsm.add(listenerA));
        // Second addition of a different instance that is considered equal should fail.
        // OnConsoleStatusListener overrides equals() to compare class type, so adding a
        // second instance is treated as a duplicate.
        assertFalse(bsm.add(listenerB), "Duplicate listener should not be added");
        List<StatusListener> listeners = bsm.getCopyOfStatusListenerList();
        assertEquals(1, listeners.size(), "Only one listener should be present after attempting duplicate add");
    }

    @ParameterizedTest(name = "add {0} listeners and verify order")
    @MethodSource("listenerListsProvider")
    void returnsCopyWithAllListenersInInsertionOrder(List<StatusListener> toAdd) {
        // add each listener, asserting successful addition
        for (StatusListener l : toAdd) {
            assertTrue(bsm.add(l), "Listener should be added");
        }
        List<StatusListener> copy = bsm.getCopyOfStatusListenerList();
        assertEquals(toAdd.size(), copy.size(), "Copy size must match number of added listeners");
        // Verify order is the same as insertion order
        assertIterableEquals(toAdd, copy, "Listeners must appear in the order they were added");
    }

    @Test
    void concurrentAdditionsDoNotCauseConcurrentModificationException() throws Exception {
        int writerThreads = 4;
        int listenersPerThread = 25;
        ExecutorService executor = Executors.newFixedThreadPool(writerThreads + 1);
        CountDownLatch startLatch = new CountDownLatch(1);
        CountDownLatch doneLatch = new CountDownLatch(writerThreads);
        // -------- writer tasks ------------------------------------------------
        for (int i = 0; i < writerThreads; i++) {
            final int threadId = i;
            executor.submit(() -> {
                try {
                    // wait until all threads are ready
                    startLatch.await();
                    for (int j = 0; j < listenersPerThread; j++) {
                        bsm.add(new DummyListener("T" + threadId + "-L" + j));
                    }
                } catch (InterruptedException ignored) {
                } finally {
                    doneLatch.countDown();
                }
                return null;
            });
        }
        // -------- reader task --------------------------------------------------
        Future<List<StatusListener>> readerFuture = executor.submit(() -> {
            // synchronize start with writers
            startLatch.await();
            List<StatusListener> snapshot = null;
            // Repeatedly obtain a snapshot while writers are active.
            for (int i = 0; i < 20; i++) {
                // must never throw CME
                snapshot = bsm.getCopyOfStatusListenerList();
                // small pause to increase interleaving
                Thread.sleep(10);
            }
            return snapshot;
        });
        // Start everything at once
        startLatch.countDown();
        // Wait for writers to finish (with a generous timeout)
        assertTrue(doneLatch.await(5, TimeUnit.SECONDS), "Writer threads should finish within the timeout");
        // Verify the reader completed without exception and that the final snapshot
        // contains at least the number of listeners we added.
        List<StatusListener> finalSnapshot = readerFuture.get(2, TimeUnit.SECONDS);
        int expectedMin = writerThreads * listenersPerThread;
        assertTrue(finalSnapshot.size() >= expectedMin, "Final snapshot should contain at least the listeners that were added");
        // Ensure no exception was thrown inside the reader task.
        assertDoesNotThrow(() -> readerFuture.get(), "Reading while writing must not throw any exception");
        executor.shutdownNow();
    }
}
