package ch.qos.logback.core.recovery;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.OutputStream;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.mock;

@ExtendWith(MockitoExtension.class)
class ResilientOutputStreamBase_addRecoveryListener_Test {

    private TestResilientOutputStreamBase resilientOs;

    @Mock
    private RecoveryListener mockListener;

    /**
     * concrete implementation used only for testing
     */
    private static class TestResilientOutputStreamBase extends ResilientOutputStreamBase {

        TestResilientOutputStreamBase(OutputStream delegate) {
            this.os = delegate;
        }

        @Override
        String getDescription() {
            return "test-output-stream";
        }

        @Override
        OutputStream openNewOutputStream() throws IOException {
            // For the purpose of these tests we never actually open a new stream.
            // Returning the same delegate is sufficient.
            return os;
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // Use a simple ByteArrayOutputStream as the underlying stream – it never throws.
        OutputStream delegate = new ByteArrayOutputStream();
        resilientOs = new TestResilientOutputStreamBase(delegate);
    }

    @Test
    void addRecoveryListener_shouldStoreListenerInList() {
        // GIVEN – the resilient output stream is freshly created (see @BeforeEach)
        // WHEN
        resilientOs.addRecoveryListener(mockListener);
        // THEN – the internal list must contain the listener we added.
        // The list is package‑private, therefore we can access it directly from the test class.
        assertEquals(1, resilientOs.recoveryListeners.size(), "Recovery listener list should contain exactly one element after addition");
        assertSame(mockListener, resilientOs.recoveryListeners.get(0), "The stored listener must be the same instance that was added");
    }

    @Test
    void addRecoveryListener_multipleCalls_accumulatesListeners() {
        // GIVEN
        RecoveryListener secondListener = mock(RecoveryListener.class);
        // WHEN
        resilientOs.addRecoveryListener(mockListener);
        resilientOs.addRecoveryListener(secondListener);
        // THEN
        assertEquals(2, resilientOs.recoveryListeners.size(), "Recovery listener list should contain two elements after two additions");
        assertTrue(resilientOs.recoveryListeners.contains(mockListener), "First listener should be present in the list");
        assertTrue(resilientOs.recoveryListeners.contains(secondListener), "Second listener should be present in the list");
    }

    /**
     * Adding the same listener instance multiple times is allowed – the list will contain duplicates.
     */
    @Test
    void addRecoveryListener_duplicateListeners_areBothStored() {
        // WHEN
        resilientOs.addRecoveryListener(mockListener);
        // duplicate addition
        resilientOs.addRecoveryListener(mockListener);
        // THEN
        assertEquals(2, resilientOs.recoveryListeners.size(), "List should contain two entries when the same listener is added twice");
        assertSame(mockListener, resilientOs.recoveryListeners.get(0));
        assertSame(mockListener, resilientOs.recoveryListeners.get(1));
    }

    /**
     * Adding a {@code null} listener does not throw; the list simply stores a {@code null} entry.
     * This behaviour is defined by the underlying {@link java.util.List#add(Object)} contract.
     */
    @Test
    void addRecoveryListener_nullListener_isStoredAsNull() {
        // WHEN
        resilientOs.addRecoveryListener(null);
        // THEN
        assertEquals(1, resilientOs.recoveryListeners.size(), "List size should be 1 after adding a null listener");
        assertNull(resilientOs.recoveryListeners.get(0), "The stored element should be null");
    }

    /**
     * Ensure that after adding listeners, {@link #removeRecoveryListener(RecoveryListener)} correctly
     * removes a specific listener while leaving others untouched. This indirectly validates that the
     * internal list behaves as expected after {@code addRecoveryListener}.
     */
    @Test
    void addAndRemoveRecoveryListener_combinationWorks() {
        // GIVEN
        RecoveryListener secondListener = mock(RecoveryListener.class);
        resilientOs.addRecoveryListener(mockListener);
        resilientOs.addRecoveryListener(secondListener);
        // WHEN
        resilientOs.removeRecoveryListener(mockListener);
        // THEN
        assertEquals(1, resilientOs.recoveryListeners.size(), "After removal, only one listener should remain");
        assertSame(secondListener, resilientOs.recoveryListeners.get(0), "The remaining listener should be the one that was not removed");
    }
}
