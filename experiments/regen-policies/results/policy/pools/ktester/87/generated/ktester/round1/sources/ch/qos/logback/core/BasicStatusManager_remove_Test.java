import ch.qos.logback.core.status.Status;
import ch.qos.logback.core.status.StatusListener;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import java.lang.reflect.Field;
import java.util.List;
import java.util.concurrent.*;
import java.util.concurrent.atomic.AtomicBoolean;
import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(MockitoExtension.class)
class BasicStatusManager_remove_Test {

    /**
     * Instance under test
     */
//     private BasicStatusManager bsm;

    /**
     * Mocked listener used in the tests
     */
    @Mock
    private StatusListener mockListener;

    /**
     * Another mock listener, useful for “not‑present” removal scenarios
     */
    @Mock
    private StatusListener otherMockListener;

    class LocalEqualListener implements StatusListener {

        @Override
        public void addStatusEvent(Status status) {
            // no‑op
        }

        @Override
        public boolean isResetResistant() {
            return false;
        }

        @Override
        public boolean equals(Object o) {
            // equal to any other StatusListener that is not a LocalEqualListener
            return (o instanceof StatusListener) && !(o instanceof LocalEqualListener);
        }

        @Override
        public int hashCode() {
            return 42;
        }
    }

    /**
     * Listener whose {@code equals} method returns {@code true} for any other
     * {@link StatusListener} that is *not* an {@code EqualListener}.
     */
    class EqualListener implements StatusListener {

        @Override
        public void addStatusEvent(Status status) {
            // no‑op
        }

        @Override
        public boolean isResetResistant() {
            return false;
        }

        @Override
        public boolean equals(Object o) {
            // equal to any other StatusListener that is not an EqualListener
            return (o instanceof StatusListener) && !(o instanceof EqualListener);
        }

        @Override
        public int hashCode() {
            return 42;
        }
    }

    /**
     * Listener whose {@code equals} method throws a runtime exception.
     */
    class FaultyListener implements StatusListener {

        @Override
        public void addStatusEvent(Status status) {
            // no‑op
        }

        @Override
        public boolean isResetResistant() {
            return false;
        }

        @Override
        public boolean equals(Object o) {
            throw new IllegalStateException("equals failure");
        }

        @Override
        public int hashCode() {
            return 1;
        }
    }

//     class LocalEqualListener implements StatusListener {

        @Override
        public void addStatusEvent(Status status) {
            // no‑op
        }

        @Override
        public boolean isResetResistant() {
            return false;
        }

        @Override
        public boolean equals(Object o) {
            // equal to any other StatusListener that is not a LocalEqualListener
            return (o instanceof StatusListener) && !(o instanceof LocalEqualListener);
        }

        @Override
        public int hashCode() {
            return 42;
        }
    }

    // no‑op for the test
    @BeforeEach
    void setupBeforeEach() {
        // Fresh manager for every test to avoid cross‑test interference.
//         bsm = new BasicStatusManager();
    }

    /**
     * Helper to gain reflective access to the private {@code statusListenerList} field
     */
//     private static List<StatusListener> getStatusListenerList(BasicStatusManager manager) throws Exception {
//         Field f = BasicStatusManager.class.getDeclaredField("statusListenerList");
//         f.setAccessible(true);
//         @SuppressWarnings("unchecked")
//         List<StatusListener> list = (List<StatusListener>) f.get(manager);
//         return list;
//     }

    @Test
    void removeExistingListener() {
        // given: a listener that has been added to the manager
        assertTrue(bsm.add(mockListener), "Listener should be added successfully");
        List<StatusListener> beforeRemoval = bsm.getCopyOfStatusListenerList();
        assertEquals(1, beforeRemoval.size(), "Exactly one listener should be present before removal");
        // when: the same listener is removed
        bsm.remove(mockListener);
        // then: the internal list must be empty
        List<StatusListener> afterRemoval = bsm.getCopyOfStatusListenerList();
        assertNotNull(afterRemoval, "Returned list must never be null");
        assertEquals(0, afterRemoval.size(), "Listener list should be empty after removal");
    }

    @Test
    void removeListenerNotPresentLeavesListUnchanged() {
        // given: a manager that already contains a different listener
        assertTrue(bsm.add(otherMockListener), "Other listener should be added successfully");
        List<StatusListener> initialList = bsm.getCopyOfStatusListenerList();
        assertEquals(1, initialList.size(), "One listener should be present initially");
        // when: we attempt to remove a listener that was never added
        bsm.remove(mockListener);
        // then: the original listener remains untouched
        List<StatusListener> finalList = bsm.getCopyOfStatusListenerList();
        assertEquals(1, finalList.size(), "Listener list size must remain unchanged");
        assertSame(otherMockListener, finalList.get(0), "The existing listener should be the same instance");
    }

    @Test
    void removeNullListenerIsNoOp() {
        // given: an empty manager
        assertTrue(bsm.getCopyOfStatusListenerList().isEmpty(), "Listener list should start empty");
        // when: remove is called with null (the method does not guard against null,
        // but List.remove(null) is a valid no‑op in Java)
        bsm.remove(null);
        // then: still empty and no exception thrown
        List<StatusListener> after = bsm.getCopyOfStatusListenerList();
        assertTrue(after.isEmpty(), "Listener list must stay empty after removing null");
    }

    @Test
    void removeNullListenerWhenNullPresent() throws Exception {
        // given: inject a null entry into the internal list via reflection
        List<StatusListener> internal = getStatusListenerList(bsm);
        internal.add(null);
        // also add a real listener for sanity check
        internal.add(mockListener);
        assertEquals(2, bsm.getCopyOfStatusListenerList().size(), "Setup list should contain null and a listener");
        // when
        bsm.remove(null);
        // then
        List<StatusListener> after = bsm.getCopyOfStatusListenerList();
        assertEquals(1, after.size(), "Null entry should be removed, size decreased by 1");
        assertSame(mockListener, after.get(0), "Remaining element must be the original non‑null listener");
    }

    @Test
    void removeNullListenerWhenNoNullPresent() throws Exception {
        // given: list contains only a non‑null listener
        assertTrue(bsm.add(mockListener), "Add a regular listener");
        assertEquals(1, bsm.getCopyOfStatusListenerList().size());
        // when
        bsm.remove(null);
        // then
        List<StatusListener> after = bsm.getCopyOfStatusListenerList();
        assertEquals(1, after.size(), "List size must stay unchanged when null not present");
        assertSame(mockListener, after.get(0));
    }

    @Test
    void removeFromEmptyListIsNoOp() {
        // given an empty manager
        assertTrue(bsm.getCopyOfStatusListenerList().isEmpty());
        // when
        bsm.remove(mockListener);
        // then
        assertTrue(bsm.getCopyOfStatusListenerList().isEmpty(), "Empty list remains empty after removal attempt");
    }

    @Test
    void removeDuplicateListenerRemovesOnlyFirstOccurrence() throws Exception {
        // given: inject the same listener twice (duplicates are allowed via reflection)
        List<StatusListener> internal = getStatusListenerList(bsm);
        internal.add(mockListener);
        internal.add(mockListener);
        assertEquals(2, bsm.getCopyOfStatusListenerList().size());
        // when
        bsm.remove(mockListener);
        // then
        List<StatusListener> after = bsm.getCopyOfStatusListenerList();
        assertEquals(1, after.size(), "Only one occurrence should be removed");
        assertSame(mockListener, after.get(0), "Remaining element must still be the same listener instance");
    }

    @Test
    void removeListenerEqualByEqualsSemantics() throws Exception {
        // given: a listener whose equals returns true for a different instance
        class LocalEqualListener implements StatusListener {

            @Override
            public void addStatusEvent(Status status) {
                // no‑op
            }

            @Override
            public boolean isResetResistant() {
                return false;
            }

            @Override
            public boolean equals(Object o) {
                // equal to any other StatusListener that is not a LocalEqualListener
                return (o instanceof StatusListener) && !(o instanceof LocalEqualListener);
            }

            @Override
            public int hashCode() {
                return 42;
            }
        }
        StatusListener listenerA = new LocalEqualListener();
        // a different instance that should be considered equal to listenerA
        StatusListener listenerEqual = new StatusListener() {

            @Override
            public void addStatusEvent(Status status) {
                // no‑op
            }

            @Override
            public boolean isResetResistant() {
                return false;
            }
        };
        // inject listenerA directly
        List<StatusListener> internal = getStatusListenerList(bsm);
        internal.add(listenerA);
        assertEquals(1, bsm.getCopyOfStatusListenerList().size());
        // when: remove with a different instance that is considered equal
        bsm.remove(listenerEqual);
        // then
        assertTrue(bsm.getCopyOfStatusListenerList().isEmpty(), "Listener considered equal should be removed, leaving the list empty");
    }

    @Test
    void removeAfterClearIsNoOp() {
        // given: add a listener then clear the manager
        assertTrue(bsm.add(mockListener), "Add listener before clear");
        bsm.clear();
        assertTrue(bsm.getCopyOfStatusListenerList().isEmpty(), "List should be empty after clear");
        // when
        bsm.remove(mockListener);
        // then
        assertTrue(bsm.getCopyOfStatusListenerList().isEmpty(), "Removal after clear must remain a no‑op and not throw");
    }

    @Test
    void removeConcurrentModificationDoesNotThrow() throws Exception {
        // given: start a thread that continuously adds listeners
        ExecutorService executor = Executors.newSingleThreadExecutor();
        CountDownLatch startLatch = new CountDownLatch(1);
        CountDownLatch stopLatch = new CountDownLatch(1);
        AtomicBoolean running = new AtomicBoolean(true);
        Runnable adder = () -> {
            try {
                startLatch.countDown();
                while (running.get()) {
                    bsm.add(otherMockListener);
                }
            } finally {
                stopLatch.countDown();
            }
        };
        executor.submit(adder);
        // ensure adder is running
        startLatch.await();
        // also add the target listener we will try to remove
        assertTrue(bsm.add(mockListener), "Target listener added before concurrent removal");
        // when: invoke remove while another thread may be adding
        assertDoesNotThrow(() -> bsm.remove(mockListener), "remove() must not throw even under concurrent adds");
        // then: after stopping the adder thread, the list should no longer contain mockListener
        running.set(false);
        stopLatch.await(2, TimeUnit.SECONDS);
        executor.shutdownNow();
        List<StatusListener> finalList = bsm.getCopyOfStatusListenerList();
        assertFalse(finalList.contains(mockListener), "Target listener should have been removed");
        // we cannot assert exact size because concurrent adds may have happened
    }

    @Test
    void removeListenerWithEqualsThrowingRuntimeException() throws Exception {
        // given: a listener whose equals throws
        StatusListener faultyListener = new FaultyListener();
        // inject into list via reflection
        List<StatusListener> internal = getStatusListenerList(bsm);
        internal.add(faultyListener);
        assertEquals(1, bsm.getCopyOfStatusListenerList().size());
        // when / then: removal should propagate the exception
        IllegalStateException thrown = assertThrows(IllegalStateException.class, () -> bsm.remove(faultyListener), "Exception from equals should propagate");
        assertEquals("equals failure", thrown.getMessage());
    }
}