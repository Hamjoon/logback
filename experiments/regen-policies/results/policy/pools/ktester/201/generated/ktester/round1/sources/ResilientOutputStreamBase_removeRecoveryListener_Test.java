package ch.qos.logback.core.recovery;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.OutputStream;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.List;
import java.util.stream.Stream;
import ch.qos.logback.core.Context;

@ExtendWith(MockitoExtension.class)
class ResilientOutputStreamBase_removeRecoveryListener_Test {

    private DummyResilientOutputStreamBase resilient;

    /**
     * Concrete implementation of the abstract class for testing purposes.
     */
    private static class DummyResilientOutputStreamBase extends ResilientOutputStreamBase {

        @Override
        public Context getContext() {
            return null;
        }

        @Override
        String getDescription() {
            return "dummy";
        }

        @Override
        OutputStream openNewOutputStream() throws IOException {
            // a harmless in‑memory stream
            return new ByteArrayOutputStream();
        }
    }

    /**
     * Simple {@link RecoveryListener} implementation that overrides {@code equals}.
     */
    private static class EqualityRecoveryListener implements RecoveryListener {

        private final String id;

        EqualityRecoveryListener(String id) {
            this.id = id;
        }

        @Override
        public boolean equals(Object o) {
            // All instances with the same id are considered equal.
            if (this == o)
                return true;
            if (o == null || getClass() != o.getClass())
                return false;
            EqualityRecoveryListener that = (EqualityRecoveryListener) o;
            return id.equals(that.id);
        }

        @Override
        public int hashCode() {
            return id.hashCode();
        }

        // -----------------------------------------------------------------
        // RecoveryListener requires this method; we provide a no‑op
        // implementation because the test does not need any behaviour.
        // -----------------------------------------------------------------
        @Override
        public void recoveryOccured() {
            // no‑op for test purposes
        }

        // -----------------------------------------------------------------
        // RecoveryListener also requires handling of failures; we provide a
        // no‑op implementation for the test.
        // -----------------------------------------------------------------
        @Override
        public void newFailure(IOException e) {
            // no‑op for test purposes
        }
    }

    /**
     * Helper holder for parameterized test data.
     */
    private static class RemovalScenario {

        // just for readability in test name
        final String listenerName;

        final boolean preAdd;

        final int expectedSizeAfterRemoval;

        final int expectedSizeBeforeRemoval;

        final String description;

        RemovalScenario(String listenerName, boolean preAdd, int expectedSizeBeforeRemoval, int expectedSizeAfterRemoval, String description) {
            this.listenerName = listenerName;
            this.preAdd = preAdd;
            this.expectedSizeBeforeRemoval = expectedSizeBeforeRemoval;
            this.expectedSizeAfterRemoval = expectedSizeAfterRemoval;
            this.description = description;
        }

        @Override
        public String toString() {
            return listenerName == null ? "nullListener" : listenerName;
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        resilient = new DummyResilientOutputStreamBase();
    }

    private static Stream<RemovalScenario> removalScenarios() {
        return Stream.of(// listener already added → removal succeeds
        new RemovalScenario("listenerA", true, 1, 0, "listenerA was added and should be removed"), // listener never added → removal is a no‑op
        new RemovalScenario("listenerB", false, 0, 0, "listenerB was never added"), // null listener never added → removal is a no‑op
        new RemovalScenario(null, false, 0, 0, "null listener never added"));
    }

    @Test
    void shouldRemovePreviouslyAddedRecoveryListener() {
        // given
        RecoveryListener listener = mock(RecoveryListener.class);
        resilient.addRecoveryListener(listener);
        assertTrue(resilient.recoveryListeners.contains(listener), "Listener should have been added before removal");
        // when
        resilient.removeRecoveryListener(listener);
        // then
        assertFalse(resilient.recoveryListeners.contains(listener), "Listener should have been removed");
    }

    @Test
    void removingNonExistingListenerShouldNotThrowException() {
        // given
        RecoveryListener existing = mock(RecoveryListener.class);
        RecoveryListener nonExisting = mock(RecoveryListener.class);
        resilient.addRecoveryListener(existing);
        assertTrue(resilient.recoveryListeners.contains(existing));
        // when / then
        assertDoesNotThrow(() -> resilient.removeRecoveryListener(nonExisting), "Removing a listener that was never added should not throw");
        // ensure the existing listener is still present
        assertTrue(resilient.recoveryListeners.contains(existing));
    }

    @Test
    void removeNullListenerWhenListIsEmptyShouldDoNothing() {
        // List is empty by default
        assertTrue(resilient.recoveryListeners.isEmpty());
        // Act & Assert – no exception and list stays empty
        assertDoesNotThrow(() -> resilient.removeRecoveryListener(null));
        assertTrue(resilient.recoveryListeners.isEmpty(), "List should remain empty after attempting to remove null");
    }

    @Test
    void removeNullListenerWhenNullWasAdded() {
        // Add a null entry via the public API
        resilient.addRecoveryListener(null);
        assertEquals(1, resilient.recoveryListeners.size());
        assertTrue(resilient.recoveryListeners.contains(null));
        // Remove the null entry
        resilient.removeRecoveryListener(null);
        assertFalse(resilient.recoveryListeners.contains(null), "Null entry should have been removed");
        assertEquals(0, resilient.recoveryListeners.size(), "List size should be 0 after removing the null entry");
    }

    @Test
    void removeOneOfDuplicateListenersOnlyDecrementsSizeByOne() {
        RecoveryListener dup = mock(RecoveryListener.class);
        // Add the same listener twice
        resilient.addRecoveryListener(dup);
        resilient.addRecoveryListener(dup);
        assertEquals(2, resilient.recoveryListeners.size(), "Two identical listeners should be present");
        // Remove once
        resilient.removeRecoveryListener(dup);
        assertEquals(1, resilient.recoveryListeners.size(), "Only one occurrence should be removed");
        assertTrue(resilient.recoveryListeners.contains(dup), "One duplicate should still remain");
    }

    @Test
    void removeMultipleDistinctListenersSequentially() {
        RecoveryListener d = mock(RecoveryListener.class);
        RecoveryListener e = mock(RecoveryListener.class);
        RecoveryListener f = mock(RecoveryListener.class);
        // Add three distinct listeners
        resilient.addRecoveryListener(d);
        resilient.addRecoveryListener(e);
        resilient.addRecoveryListener(f);
        assertEquals(List.of(d, e, f), resilient.recoveryListeners, "Initial order should be D, E, F");
        // Remove D
        resilient.removeRecoveryListener(d);
        assertEquals(List.of(e, f), resilient.recoveryListeners, "After removing D, only E and F should remain");
        // Remove E
        resilient.removeRecoveryListener(e);
        assertEquals(List.of(f), resilient.recoveryListeners, "After removing E, only F should remain");
    }

    @Test
    void removeListenerTwiceFirstCallSucceedsSecondIsNoOp() {
        RecoveryListener g = mock(RecoveryListener.class);
        resilient.addRecoveryListener(g);
        assertTrue(resilient.recoveryListeners.contains(g));
        // First removal – should succeed
        resilient.removeRecoveryListener(g);
        assertFalse(resilient.recoveryListeners.contains(g), "Listener G should be removed after first call");
        int sizeAfterFirst = resilient.recoveryListeners.size();
        // Second removal – should be a no‑op and not throw
        assertDoesNotThrow(() -> resilient.removeRecoveryListener(g));
        assertEquals(sizeAfterFirst, resilient.recoveryListeners.size(), "List size must stay unchanged after second removal attempt");
    }

    @Test
    void removeFromInitiallyEmptyListShouldBeGraceful() {
        // Ensure list is empty
        assertTrue(resilient.recoveryListeners.isEmpty());
        RecoveryListener h = mock(RecoveryListener.class);
        // Attempt removal
        assertDoesNotThrow(() -> resilient.removeRecoveryListener(h));
        assertTrue(resilient.recoveryListeners.isEmpty(), "List should remain empty after removal attempt");
    }

    @Test
    void removeListenerWhenTwoEqualButDistinctInstancesExist() {
        // Two distinct objects that are equal according to equals()
        EqualityRecoveryListener i1 = new EqualityRecoveryListener("I");
        // same id => equals true
        EqualityRecoveryListener i2 = new EqualityRecoveryListener("I");
        resilient.addRecoveryListener(i1);
        resilient.addRecoveryListener(i2);
        assertEquals(2, resilient.recoveryListeners.size(), "Both listeners should be added even though they are equal");
        // Remove i1 – List.remove uses equals, so the first matching element (i1) is removed
        resilient.removeRecoveryListener(i1);
        assertEquals(1, resilient.recoveryListeners.size(), "Only one element should remain after removal");
        assertTrue(resilient.recoveryListeners.contains(i2), "The second equal listener should still be present");
    }

    @ParameterizedTest(name = "{index}: {0}")
    @MethodSource("removalScenarios")
    void parameterizedRemovalTest(RemovalScenario scenario) {
        // Arrange
        RecoveryListener listener = scenario.listenerName == null ? null : mock(RecoveryListener.class);
        if (scenario.preAdd) {
            resilient.addRecoveryListener(listener);
        }
        int sizeBefore = resilient.recoveryListeners.size();
        // Act
        assertDoesNotThrow(() -> resilient.removeRecoveryListener(listener));
        // Assert
        int expectedSize = scenario.preAdd ? sizeBefore - 1 : sizeBefore;
        assertEquals(expectedSize, resilient.recoveryListeners.size(), scenario.description);
    }
}
