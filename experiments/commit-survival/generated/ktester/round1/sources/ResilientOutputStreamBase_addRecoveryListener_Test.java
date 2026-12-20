package ch.qos.logback.core.recovery;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import static org.junit.jupiter.api.Assertions.*;
import org.mockito.*;
import static org.mockito.Mockito.*;
import org.mockito.junit.jupiter.MockitoExtension;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.OutputStream;
import java.util.ArrayList;
import java.util.List;

@ExtendWith(MockitoExtension.class)
class ResilientOutputStreamBase_addRecoveryListener_Test {

    private TestResilientOutputStreamBase resilientOs;

    /**
     * Concrete implementation of the abstract class for testing purposes.
     */
    private static class TestResilientOutputStreamBase extends ResilientOutputStreamBase {

        @Override
        String getDescription() {
            return "TestResilientOutputStreamBase";
        }

        @Override
        OutputStream openNewOutputStream() throws IOException {
            // Return a simple in‑memory stream; the actual content is irrelevant for this test.
            return new ByteArrayOutputStream();
        }
    }

    /**
     * Minimal dummy implementation of {@link RecoveryListener}.
     * The interface defines a callback method {@code recoveryOccured()} and a
     * {@code newFailure(IOException)} method which we simply ignore for the purpose of these tests.
     */
    private static class DummyRecoveryListener implements RecoveryListener {

        @Override
        public void recoveryOccured() {
            // No‑op – the tests do not depend on any behaviour.
        }

        @Override
        public void newFailure(IOException e) {
            // No‑op – the tests do not depend on any behaviour.
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh instance before each test.
        resilientOs = new TestResilientOutputStreamBase();
    }

    @AfterEach
    void teardownAfterEach() {
        // Ensure the stream is closed after each test to avoid resource leaks.
        try {
            resilientOs.close();
        } catch (IOException ignored) {
            // Ignored – not relevant for the current test scenario.
        }
    }

    @Test
    void addRecoveryListener_shouldAddListenerToInternalList() {
        // GIVEN
        RecoveryListener listener = mock(RecoveryListener.class);
        // pre‑condition: the list is empty
        assertTrue(resilientOs.recoveryListeners.isEmpty(), "Recovery listeners list should be empty before adding a listener");
        // WHEN
        resilientOs.addRecoveryListener(listener);
        // THEN
        assertEquals(1, resilientOs.recoveryListeners.size(), "Recovery listeners list should contain exactly one element after addition");
        assertSame(listener, resilientOs.recoveryListeners.get(0), "The listener stored in the list should be the same instance that was added");
    }

    @Test
    void addRecoveryListener_multipleCalls_shouldAccumulateListeners() {
        // GIVEN
        RecoveryListener first = mock(RecoveryListener.class);
        RecoveryListener second = mock(RecoveryListener.class);
        // WHEN
        resilientOs.addRecoveryListener(first);
        resilientOs.addRecoveryListener(second);
        // THEN
        assertEquals(2, resilientOs.recoveryListeners.size(), "Recovery listeners list should contain two elements after adding two listeners");
        assertTrue(resilientOs.recoveryListeners.contains(first), "First listener should be present in the list");
        assertTrue(resilientOs.recoveryListeners.contains(second), "Second listener should be present in the list");
    }

    @Test
    void addRecoveryListener_singleNonNullListener() {
        // GIVEN
        RecoveryListener listener = new DummyRecoveryListener();
        // pre‑condition: list is empty
        assertTrue(resilientOs.recoveryListeners.isEmpty(), "Recovery listeners list should be empty before adding a listener");
        // WHEN
        resilientOs.addRecoveryListener(listener);
        // THEN
        assertEquals(1, resilientOs.recoveryListeners.size(), "List size should be 1 after adding a single listener");
        assertSame(listener, resilientOs.recoveryListeners.get(0), "The stored listener must be the exact instance that was added");
    }

    @Test
    void addRecoveryListener_secondListenerPreservesInsertionOrder() {
        // GIVEN
        RecoveryListener first = mock(RecoveryListener.class);
        RecoveryListener second = mock(RecoveryListener.class);
        // WHEN
        resilientOs.addRecoveryListener(first);
        resilientOs.addRecoveryListener(second);
        // THEN
        assertEquals(2, resilientOs.recoveryListeners.size(), "List size should be 2 after adding two listeners");
        assertSame(first, resilientOs.recoveryListeners.get(0), "First listener should be at index 0");
        assertSame(second, resilientOs.recoveryListeners.get(1), "Second listener should be at index 1");
    }

    @Test
    void addRecoveryListener_nullListenerIsAccepted() {
        // GIVEN
        RecoveryListener nullListener = null;
        // WHEN
        resilientOs.addRecoveryListener(nullListener);
        // THEN
        assertEquals(1, resilientOs.recoveryListeners.size(), "List size should increase even when a null listener is added");
        assertNull(resilientOs.recoveryListeners.get(0), "The stored element must be null");
    }

    @Test
    void addRecoveryListener_duplicateListenerIsStoredTwice() {
        // GIVEN
        RecoveryListener dup = mock(RecoveryListener.class);
        // WHEN
        resilientOs.addRecoveryListener(dup);
        resilientOs.addRecoveryListener(dup);
        // THEN
        assertEquals(2, resilientOs.recoveryListeners.size(), "List size should be 2 after adding the same instance twice");
        assertSame(dup, resilientOs.recoveryListeners.get(0), "First entry should be the duplicate listener");
        assertSame(dup, resilientOs.recoveryListeners.get(1), "Second entry should also be the same duplicate listener");
    }

    @Test
    void addRecoveryListener_growsListFromInitialZeroCapacity() {
        // The internal list is created with capacity 0, therefore the first add forces a resize.
        // Add three listeners to ensure the list grows at least twice.
        RecoveryListener l1 = mock(RecoveryListener.class);
        RecoveryListener l2 = mock(RecoveryListener.class);
        RecoveryListener l3 = mock(RecoveryListener.class);
        resilientOs.addRecoveryListener(l1);
        resilientOs.addRecoveryListener(l2);
        resilientOs.addRecoveryListener(l3);
        assertEquals(3, resilientOs.recoveryListeners.size(), "After three additions the list size must be 3");
        assertEquals(List.of(l1, l2, l3), resilientOs.recoveryListeners, "All listeners must be present in insertion order");
    }

    @Test
    void addRecoveryListener_manyDistinctListenersForceMultipleResizes() {
        // Create 12 distinct mock listeners (default ArrayList capacity is 10)
        List<RecoveryListener> listeners = new ArrayList<>();
        for (int i = 0; i < 12; i++) {
            listeners.add(mock(RecoveryListener.class, "listener" + i));
        }
        // Add them one by one
        listeners.forEach(resilientOs::addRecoveryListener);
        // Verify size and order
        assertEquals(12, resilientOs.recoveryListeners.size(), "List should contain exactly 12 listeners");
        assertEquals(listeners, resilientOs.recoveryListeners, "Insertion order must be preserved after multiple resizes");
    }

    @Test
    void addRecoveryListener_nullThenNonNullOrderIsPreserved() {
        RecoveryListener nullListener = null;
        RecoveryListener listenerA = mock(RecoveryListener.class);
        resilientOs.addRecoveryListener(nullListener);
        resilientOs.addRecoveryListener(listenerA);
        assertEquals(2, resilientOs.recoveryListeners.size(), "List size should be 2 after adding null and a non‑null listener");
        assertNull(resilientOs.recoveryListeners.get(0), "First element must be null");
        assertSame(listenerA, resilientOs.recoveryListeners.get(1), "Second element must be the non‑null listener");
    }

    @Test
    void addRecoveryListener_removeAndAddSequenceWorksCorrectly() {
        RecoveryListener listenerX = mock(RecoveryListener.class);
        RecoveryListener listenerY = mock(RecoveryListener.class);
        RecoveryListener listenerZ = mock(RecoveryListener.class);
        // Add X and Y
        resilientOs.addRecoveryListener(listenerX);
        resilientOs.addRecoveryListener(listenerY);
        // Remove X
        resilientOs.removeRecoveryListener(listenerX);
        // Add Z
        resilientOs.addRecoveryListener(listenerZ);
        // Expected order: Y, Z
        assertEquals(2, resilientOs.recoveryListeners.size(), "After removal and addition the list size should be 2");
        assertSame(listenerY, resilientOs.recoveryListeners.get(0), "First element should be listenerY");
        assertSame(listenerZ, resilientOs.recoveryListeners.get(1), "Second element should be listenerZ");
    }

    @Test
    void addRecoveryListener_duplicateThenNewListener() {
        RecoveryListener duplicate = mock(RecoveryListener.class);
        RecoveryListener newListener = mock(RecoveryListener.class);
        resilientOs.addRecoveryListener(duplicate);
        resilientOs.addRecoveryListener(duplicate);
        resilientOs.addRecoveryListener(newListener);
        assertEquals(3, resilientOs.recoveryListeners.size(), "List size should be 3 after adding two duplicates and a new listener");
        assertSame(duplicate, resilientOs.recoveryListeners.get(0));
        assertSame(duplicate, resilientOs.recoveryListeners.get(1));
        assertSame(newListener, resilientOs.recoveryListeners.get(2));
    }

    @Test
    void addRecoveryListener_multipleNullsFollowedByValidListener() {
        RecoveryListener nullListener1 = null;
        RecoveryListener nullListener2 = null;
        RecoveryListener listenerB = mock(RecoveryListener.class);
        resilientOs.addRecoveryListener(nullListener1);
        resilientOs.addRecoveryListener(nullListener2);
        resilientOs.addRecoveryListener(listenerB);
        assertEquals(3, resilientOs.recoveryListeners.size(), "List size should be 3 after adding two nulls and one valid listener");
        assertNull(resilientOs.recoveryListeners.get(0));
        assertNull(resilientOs.recoveryListeners.get(1));
        assertSame(listenerB, resilientOs.recoveryListeners.get(2));
    }
}
