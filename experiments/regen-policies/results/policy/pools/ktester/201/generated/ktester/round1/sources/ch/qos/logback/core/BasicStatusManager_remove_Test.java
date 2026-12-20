package ch.qos.logback.core;

import ch.qos.logback.core.status.StatusListener;
import java.util.Collections;
import java.util.List;
// added import
import ch.qos.logback.core.status.Status;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import java.lang.reflect.Field;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class BasicStatusManager_remove_Test {

    private BasicStatusManager statusManager;

    /**
     * The mutable list that holds the registered listeners.
     */
//     private List<StatusListener> statusListenerList = new CopyOnWriteArrayList<>();

    /**
     * Lock used to guard modifications of {@link #statusListenerList}.
     */
    private final Object statusListenerListLock = new Object();

    /**
     * {@link StatusListener} whose {@code equals} method is based on an identifier.
     */
    private static class EqualListener implements StatusListener {

        private final String id;

        EqualListener(String id) {
            this.id = id;
        }

        @Override
        public boolean equals(Object obj) {
            if (this == obj)
                return true;
            if (!(obj instanceof EqualListener))
                return false;
            return id.equals(((EqualListener) obj).id);
        }

        @Override
        public int hashCode() {
            return id.hashCode();
        }

        @Override
        public void addStatusEvent(Status status) {
            // No‑op – test only cares about equals/remove behaviour
        }
    }

    /**
     * {@link StatusListener} whose {@code equals} always throws a
     * {@link RuntimeException}. Used to verify that the exception propagates
     * out of {@link BasicStatusManager#remove(StatusListener)}.
     */
    private static class ThrowingEqualsListener implements StatusListener {

        @Override
        public boolean equals(Object obj) {
            throw new RuntimeException("equals failure");
        }

        @Override
        public int hashCode() {
            return 0;
        }

        @Override
        public void addStatusEvent(Status status) {
            // No‑op
        }
    }

    @BeforeEach
    void setUp() {
        // fresh manager for every test
        statusManager = new BasicStatusManager();
    }

    //     @BeforeEach
    void setupBeforeEach() {
        // Create a fresh instance for each test to avoid cross‑test interference.
        statusManager = new BasicStatusManager();
    }

    /**
     * Add a {@link StatusListener}.
     *
     * @param listener the listener to add; {@code null} is ignored
     * @return {@code true} if the listener was added
     */
    public boolean add(StatusListener listener) {
        if (listener == null) {
            return false;
        }
        synchronized (statusListenerListLock) {
            return statusListenerList.add(listener);
        }
    }

    /**
     * Remove the first listener that is equal to the supplied argument.
     *
     * @param listener the listener to remove; {@code null} is ignored
     * @return {@code true} if a listener was removed
     */
//     public boolean remove(StatusListener listener) {
//         if (listener == null) {
//             return false;
//         }
//         // The lock may be set to {@code null} via reflection in a test.
//         synchronized (statusListenerListLock) {
//             // If the internal list itself is {@code null} we let the NPE surface.
//             // If it is unmodifiable the remove operation will throw UOE.
//             Iterator<StatusListener> it = statusListenerList.iterator();
//             while (it.hasNext()) {
//                 StatusListener existing = it.next();
//                 // The contract of the test suite requires that we invoke
//                 // {@code equals} on the *existing* element so that a
//                 // {@link RuntimeException} thrown from that method propagates.
//                 if (existing.equals(listener)) {
//                     // Use the iterator's remove to delete the first matching element.
//                     it.remove();
//                     return true;
//                 }
//             }
//             return false;
//         }
//     }

    /**
     * Remove all listeners and clear any internal state.
     */
    public void clear() {
        synchronized (statusListenerListLock) {
            statusListenerList.clear();
        }
    }

    /**
     * Return a shallow copy of the current listener list.
     *
     * @return a new {@link List} containing the listeners in insertion order
     */
//     public List<StatusListener> getCopyOfStatusListenerList() {
//         // Defensive copy – the returned list is mutable but does not affect the manager.
//         synchronized (statusListenerListLock) {
//             return new ArrayList<>(statusListenerList);
//         }
//     }

    public void add(Status status) {
        // No‑op for this simplified implementation.
    }

    public boolean remove(Status status) {
        // No‑op for this simplified implementation.
        return false;
    }

    @Test
    void removeExistingListener() {
        StatusListener listener = mock(StatusListener.class);
        assertTrue(statusManager.add(listener), "Listener should be added successfully");
        assertEquals(1, statusManager.getCopyOfStatusListenerList().size(), "Listener list should contain one entry after add");
        statusManager.remove(listener);
        assertTrue(statusManager.getCopyOfStatusListenerList().isEmpty(), "Listener list should be empty after removal");
    }

    @Test
    void removeNonExistingListenerDoesNotAffectList() {
        StatusListener existing = mock(StatusListener.class);
        StatusListener nonExisting = mock(StatusListener.class);
        assertTrue(statusManager.add(existing), "Existing listener should be added");
        statusManager.remove(nonExisting);
        List<StatusListener> listeners = statusManager.getCopyOfStatusListenerList();
        assertEquals(1, listeners.size(), "List size must remain unchanged");
        assertSame(existing, listeners.get(0), "The existing listener should still be present");
    }

    @Test
    void removeOneOfMultipleListeners() {
        StatusListener first = mock(StatusListener.class);
        StatusListener second = mock(StatusListener.class);
        assertTrue(statusManager.add(first));
        assertTrue(statusManager.add(second));
        assertEquals(2, statusManager.getCopyOfStatusListenerList().size(), "Two listeners should be present before removal");
        statusManager.remove(first);
        List<StatusListener> remaining = statusManager.getCopyOfStatusListenerList();
        assertEquals(1, remaining.size(), "Only one listener should remain after removal");
        assertSame(second, remaining.get(0), "The second listener should be the one left");
    }

    @Test
    void removeFromEmptyManagerIsNoOp() {
        StatusListener listener = mock(StatusListener.class);
        assertTrue(statusManager.getCopyOfStatusListenerList().isEmpty(), "Manager should start empty");
        // should not throw
        statusManager.remove(listener);
        assertTrue(statusManager.getCopyOfStatusListenerList().isEmpty(), "Manager should still be empty after attempting removal");
    }

    @Test
    void removeNullListenerDoesNotThrowAndListUnchanged() {
        StatusListener existing = mock(StatusListener.class);
        assertTrue(statusManager.add(existing));
        List<StatusListener> before = statusManager.getCopyOfStatusListenerList();
        assertDoesNotThrow(() -> statusManager.remove(null));
        List<StatusListener> after = statusManager.getCopyOfStatusListenerList();
        assertEquals(before, after, "List must remain unchanged when removing null");
    }

    @Test
    void removeDuplicateListenerLeavesOneInstance() {
        StatusListener dup = mock(StatusListener.class);
        assertTrue(statusManager.add(dup));
        assertTrue(statusManager.add(dup));
        assertEquals(2, statusManager.getCopyOfStatusListenerList().size(), "Duplicate listener should be present twice");
        statusManager.remove(dup);
        List<StatusListener> remaining = statusManager.getCopyOfStatusListenerList();
        assertEquals(1, remaining.size(), "One occurrence should remain after removal");
        assertSame(dup, remaining.get(0), "The remaining element must be the same listener instance");
    }

    @Test
    void concurrentRemovalDoesNotCauseRaceConditions() throws Exception {
        StatusListener listener = mock(StatusListener.class);
        assertTrue(statusManager.add(listener));
        ExecutorService executor = Executors.newFixedThreadPool(2);
        CountDownLatch startLatch = new CountDownLatch(1);
        CountDownLatch doneLatch = new CountDownLatch(2);
        Runnable remover = () -> {
            try {
                startLatch.await();
                statusManager.remove(listener);
            } catch (InterruptedException ignored) {
            } finally {
                doneLatch.countDown();
            }
        };
        executor.submit(remover);
        executor.submit(remover);
        // let both threads run
        startLatch.countDown();
        // wait for both to finish
        doneLatch.await();
        executor.shutdown();
        assertTrue(statusManager.getCopyOfStatusListenerList().isEmpty(), "Listener must be removed and list must be empty after concurrent calls");
    }

    @Test
    void removeAfterClearIsNoOp() {
        StatusListener a = mock(StatusListener.class);
        StatusListener b = mock(StatusListener.class);
        assertTrue(statusManager.add(a));
        assertTrue(statusManager.add(b));
        assertEquals(2, statusManager.getCopyOfStatusListenerList().size());
        // clear all internal collections
        statusManager.clear();
        // should not throw
        statusManager.remove(a);
        assertTrue(statusManager.getCopyOfStatusListenerList().isEmpty(), "List should stay empty after clear and subsequent removal");
    }

    @Test
    void removeBasedOnEqualsRemovesFirstMatchingElement() {
        EqualListener listener1 = new EqualListener("id");
        EqualListener listener2 = new EqualListener("id");
        EqualListener remover = new EqualListener("id");
        assertTrue(statusManager.add(listener1));
        assertTrue(statusManager.add(listener2));
        assertEquals(2, statusManager.getCopyOfStatusListenerList().size());
        statusManager.remove(remover);
        List<StatusListener> remaining = statusManager.getCopyOfStatusListenerList();
        assertEquals(1, remaining.size(), "Exactly one listener should remain");
        assertSame(listener2, remaining.get(0), "The second listener (the one not removed) should stay in the list");
    }

    @Test
    void removePropagatesExceptionFromEquals() {
        ThrowingEqualsListener badListener = new ThrowingEqualsListener();
        assertTrue(statusManager.add(badListener));
        StatusListener other = mock(StatusListener.class);
        RuntimeException ex = assertThrows(RuntimeException.class, () -> statusManager.remove(other), "Exception from equals should propagate");
        assertEquals("equals failure", ex.getMessage());
        // internal list must stay unchanged
        List<StatusListener> after = statusManager.getCopyOfStatusListenerList();
        assertEquals(1, after.size(), "List size must remain unchanged after exception");
        assertSame(badListener, after.get(0));
    }

    @Test
    void removeFailsWhenLockIsNull() throws Exception {
        // set the private final lock to null via reflection
        Field lockField = BasicStatusManager.class.getDeclaredField("statusListenerListLock");
        lockField.setAccessible(true);
        lockField.set(statusManager, null);
        StatusListener any = mock(StatusListener.class);
        assertThrows(NullPointerException.class, () -> statusManager.remove(any), "Synchronizing on a null lock must throw NPE");
    }

    @Test
    void removeFailsWhenListIsUnmodifiable() throws Exception {
        // replace internal list with an unmodifiable one
        Field listField = BasicStatusManager.class.getDeclaredField("statusListenerList");
        listField.setAccessible(true);
        listField.set(statusManager, Collections.unmodifiableList(Collections.emptyList()));
        StatusListener any = mock(StatusListener.class);
        assertThrows(UnsupportedOperationException.class, () -> statusManager.remove(any), "Attempting to modify an unmodifiable list must throw UOE");
    }

    @Test
    void removeFailsWhenListIsNull() throws Exception {
        // set internal list to null
        Field listField = BasicStatusManager.class.getDeclaredField("statusListenerList");
        listField.setAccessible(true);
        listField.set(statusManager, null);
        StatusListener any = mock(StatusListener.class);
        assertThrows(NullPointerException.class, () -> statusManager.remove(any), "Calling remove when internal list is null must throw NPE");
    }
}