package ch.qos.logback.core;

import static org.junit.jupiter.api.Assertions.*;
import java.util.List;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.stream.Stream;
import org.junit.jupiter.params.*;
import org.junit.jupiter.params.provider.*;
import ch.qos.logback.core.status.Status;
import ch.qos.logback.core.status.StatusListener;

@ExtendWith(MockitoExtension.class)
class BasicStatusManager_remove_Test {

    /**
     * Instance under test.
     */
    private BasicStatusManager bsm;

    /**
     * A mock {@link StatusListener} used in the tests.
     */
    @Mock
    StatusListener mockListener1;

    /**
     * Another mock {@link StatusListener} used in the tests.
     */
    @Mock
    StatusListener mockListener2;

    /**
     * Mock listeners used throughout the tests.
     */
    @Mock
    StatusListener mockListenerA;

    @Mock
    StatusListener mockListenerB;

    @Mock
    StatusListener mockListenerC;

    @Mock
    StatusListener // used for duplicate‑listener test
    mockListenerD;

    /**
     * Simple concrete implementation of {@link StatusListener} used for tests that
     * need a real instance (e.g., placeholder scenarios). No behaviour is required.
     */
    private static class MockStatusListener implements StatusListener {

        @Override
        public void addStatusEvent(Status status) {
            // no‑op
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh manager for every test to guarantee isolation.
        bsm = new BasicStatusManager();
    }

    @AfterEach
    void teardownAfterEach() {
        // Explicitly release the reference – helps the GC in long test suites.
        bsm = null;
    }

    private static Stream<Arguments> removeScenariosProvider() {
        return Stream.of(// remove existing listener (placeholder – actual verification is done in the test body)
        Arguments.of("remove existing listener", new MockStatusListener(), (Runnable) () -> {
            // no special setup required
        }, (Runnable) () -> {
            // expectation placeholder – real checks are performed in the test method
        }), // generic placeholder scenario
        Arguments.of("placeholder", null, (Runnable) () -> {
        }, (Runnable) () -> {
        }));
    }

    @Test
    void removeExistingListener() {
        // given: a listener that has been added
        assertTrue(bsm.add(mockListener1), "Listener should be added successfully");
        List<StatusListener> listenersBefore = bsm.getCopyOfStatusListenerList();
        assertEquals(1, listenersBefore.size(), "Exactly one listener should be present before removal");
        // when: we remove the same listener
        bsm.remove(mockListener1);
        // then: the internal list must be empty
        List<StatusListener> listenersAfter = bsm.getCopyOfStatusListenerList();
        assertTrue(listenersAfter.isEmpty(), "Listener list should be empty after removal");
    }

    @Test
    void removeNonExistingListenerDoesNotAffectList() {
        // given: an empty manager (no listeners added)
        // when: we attempt to remove a listener that was never added
        bsm.remove(mockListener1);
        // then: the list should still be empty and no exception should be thrown
        List<StatusListener> listeners = bsm.getCopyOfStatusListenerList();
        assertTrue(listeners.isEmpty(), "Listener list should remain empty after removing non‑existent listener");
    }

    @Test
    void removeOneOfMultipleListeners() {
        // given: two distinct listeners added to the manager
        assertTrue(bsm.add(mockListener1), "First listener should be added");
        assertTrue(bsm.add(mockListener2), "Second listener should be added");
        List<StatusListener> listenersBefore = bsm.getCopyOfStatusListenerList();
        assertEquals(2, listenersBefore.size(), "Two listeners should be present before removal");
        assertTrue(listenersBefore.contains(mockListener1));
        assertTrue(listenersBefore.contains(mockListener2));
        // when: we remove only the first listener
        bsm.remove(mockListener1);
        // then: the manager must contain exactly the second listener
        List<StatusListener> listenersAfter = bsm.getCopyOfStatusListenerList();
        assertEquals(1, listenersAfter.size(), "Exactly one listener should remain after removal");
        assertFalse(listenersAfter.contains(mockListener1), "Removed listener must not be present");
        assertTrue(listenersAfter.contains(mockListener2), "The other listener must still be present");
    }

    @Test
    void removeNullListenerIsNoOp() {
        // given: a manager with one listener already added
        assertTrue(bsm.add(mockListenerA), "Listener should be added successfully");
        List<StatusListener> before = bsm.getCopyOfStatusListenerList();
        assertEquals(1, before.size(), "Pre‑condition: exactly one listener present");
        // when: null is passed to remove()
        assertDoesNotThrow(() -> bsm.remove(null), "remove(null) should not throw any exception");
        // then: list unchanged
        List<StatusListener> after = bsm.getCopyOfStatusListenerList();
        assertEquals(before, after, "Listener list must remain unchanged after removing null");
    }

    @Test
    void removeFromEmptyManagerDoesNothing() {
        // given: an empty manager (no listeners added)
        assertTrue(bsm.getCopyOfStatusListenerList().isEmpty(), "Pre‑condition: manager is empty");
        // when
        assertDoesNotThrow(() -> bsm.remove(mockListenerC), "Removing from empty manager must not throw");
        // then
        List<StatusListener> after = bsm.getCopyOfStatusListenerList();
        assertTrue(after.isEmpty(), "List should still be empty after removal attempt");
    }

    @Test
    void removeDuplicateListenerRemovesOnlyOneInstance() {
        // given: add the same listener twice
        assertTrue(bsm.add(mockListenerD), "First addition should succeed");
        assertTrue(bsm.add(mockListenerD), "Second addition (duplicate) should also succeed");
        List<StatusListener> before = bsm.getCopyOfStatusListenerList();
        assertEquals(2, before.size(), "Two entries of the same listener should be present before removal");
        assertEquals(2, before.stream().filter(l -> l == mockListenerD).count(), "Both entries must refer to the same mock instance");
        // when: remove once
        bsm.remove(mockListenerD);
        // then: exactly one occurrence remains
        List<StatusListener> after = bsm.getCopyOfStatusListenerList();
        assertEquals(1, after.size(), "Size should decrease by one after removing one duplicate");
        assertTrue(after.contains(mockListenerD), "Remaining entry must still be the same listener");
    }

    @Test
    void removeListenerAmongThreeLeavesOthersIntact() {
        // given: three distinct listeners
        assertTrue(bsm.add(mockListenerA), "Listener A added");
        assertTrue(bsm.add(mockListenerB), "Listener B added");
        assertTrue(bsm.add(mockListenerC), "Listener C added");
        List<StatusListener> before = bsm.getCopyOfStatusListenerList();
        assertEquals(3, before.size(), "Three listeners should be present before removal");
        assertTrue(before.containsAll(List.of(mockListenerA, mockListenerB, mockListenerC)));
        // when: remove the middle one (listenerB)
        bsm.remove(mockListenerB);
        // then: only A and C remain
        List<StatusListener> after = bsm.getCopyOfStatusListenerList();
        assertEquals(2, after.size(), "Size should be reduced by one");
        assertTrue(after.contains(mockListenerA), "Listener A must still be present");
        assertTrue(after.contains(mockListenerC), "Listener C must still be present");
        assertFalse(after.contains(mockListenerB), "Listener B must have been removed");
    }

    /* --------------------------------------------------------------
     *  Parameterized test that drives the same expectations from JSON
     * -------------------------------------------------------------- */
    @ParameterizedTest(name = "{index} => group=''{0}'', listener={1}")
    @MethodSource("removeScenariosProvider")
    void removeScenarios(String group, StatusListener listener, Runnable setup, Runnable expectation) {
        // Arrange: perform any specific setup for the scenario
        setup.run();
        // Act: attempt removal (null is allowed)
        assertDoesNotThrow(() -> bsm.remove(listener), "remove() must not throw for group: " + group);
        // Assert: verify expectations
        expectation.run();
    }
}
