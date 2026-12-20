package ch.qos.logback.core.recovery;

import ch.qos.logback.core.Context;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.OutputStream;
import java.util.List;
import static org.junit.jupiter.api.Assertions.*;
import ch.qos.logback.core.status.Status;
import ch.qos.logback.core.spi.ConfigurationEvent;
// use the real ContextBase implementation
import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.spi.ConfigurationEventListener;

@ExtendWith(MockitoExtension.class)
class ResilientOutputStreamBase_addRecoveryListener_Test {

    private TestResilientOutputStreamBase resilientOs;

    @Mock
    private RecoveryListener mockListener1;

    @Mock
    private RecoveryListener mockListener2;

    /**
     * Minimal {@link Context} implementation required only for {@code setContext}.
     */
//     private static class ContextBase implements Context {

        @Override
        public String getName() {
            return "test-context";
        }

        @Override
        public void setName(String name) {
        }

//         @Override
//         public void addObject(String key, Object value) {
//         }

        @Override
        public Object getObject(String key) {
            return null;
        }

//         @Override
//         public void addStatus(Status status) {
//         }

//         @Override
//         public void addInfo(String msg) {
//         }

//         @Override
//         public void addInfo(String msg, Throwable ex) {
//         }

//         @Override
//         public void addWarn(String msg) {
//         }

//         @Override
//         public void addWarn(String msg, Throwable ex) {
//         }

//         @Override
//         public void addError(String msg) {
//         }

//         @Override
//         public void addError(String msg, Throwable ex) {
//         }

//         @Override
//         public void addError(Status status) {
//         }

//         @Override
//         public void addInfo(Status status) {
//         }

//         @Override
//         public void addWarn(Status status) {
//         }

//         @Override
//         public void reset() {
//         }

//         @Override
//         public void start() {
//         }

//         @Override
//         public void stop() {
//         }

//         @Override
//         public boolean isStarted() {
//             return true;
//         }

//         @Override
//         public boolean isStopped() {
//             return false;
//         }

        @Override
        public void fireConfigurationEvent(ConfigurationEvent event) {
            // No‑op for testing
        }
    }

    /**
     * Simple concrete implementation of the abstract class for testing purposes.
     */
    private static class TestResilientOutputStreamBase extends ResilientOutputStreamBase {

        @Override
        String getDescription() {
            return "TestResilientOutputStreamBase";
        }

        @Override
        OutputStream openNewOutputStream() throws IOException {
            // Return a harmless in‑memory stream.
            return new ByteArrayOutputStream();
        }
    }

    /**
     * Minimal {@link RecoveryListener} implementation – all methods are no‑ops.
     */
    private static class DummyRecoveryListener implements RecoveryListener {

//         @Override
//         public void recoverySucceeded() {
//             // no‑op
//         }

//         @Override
//         public void recoveryFailed(IOException ex) {
//             // no‑op
//         }

        @Override
        public void recoveryOccured() {
            // no‑op
        }

        @Override
        public void newFailure(IOException ex) {
            // no‑op
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh instance before each test so that state does not leak.
        resilientOs = new TestResilientOutputStreamBase();
        // Use the real ContextBase implementation.
        resilientOs.setContext(new ContextBase());
    }

    @AfterEach
    void teardownAfterEach() {
        // Clear references to help GC and avoid accidental reuse.
        resilientOs = null;
    }

    @Test
    void addRecoveryListener_shouldStoreListener() {
        // GIVEN – a fresh ResilientOutputStreamBase instance (already prepared in @BeforeEach)
        // WHEN
        resilientOs.addRecoveryListener(mockListener1);
        // THEN
        // package‑private access
        List<RecoveryListener> listeners = resilientOs.recoveryListeners;
        assertNotNull(listeners, "The internal listener list should never be null");
        assertEquals(1, listeners.size(), "Exactly one listener should have been added");
        assertSame(mockListener1, listeners.get(0), "The stored listener should be the one that was added");
    }

    @Test
    void addRecoveryListener_multipleCalls_shouldAccumulateListeners() {
        // GIVEN
        resilientOs.addRecoveryListener(mockListener1);
        // WHEN
        resilientOs.addRecoveryListener(mockListener2);
        // THEN
        List<RecoveryListener> listeners = resilientOs.recoveryListeners;
        assertEquals(2, listeners.size(), "Two listeners should be present after two additions");
        assertTrue(listeners.contains(mockListener1), "First listener should be present");
        assertTrue(listeners.contains(mockListener2), "Second listener should be present");
    }

    @Test
    void addRecoveryListener_nullListener_shouldThrowNullPointerException() {
        // GIVEN / WHEN / THEN
        assertThrows(NullPointerException.class, () -> resilientOs.addRecoveryListener(null), "Adding a null listener should result in NPE");
    }

    @Test
    void addRecoveryListener_singleNonNullListener_storedCorrectly() {
        // GIVEN
        RecoveryListener listener = new DummyRecoveryListener();
        // WHEN
        resilientOs.addRecoveryListener(listener);
        // THEN
        // package‑private access
        List<RecoveryListener> listeners = resilientOs.recoveryListeners;
        assertNotNull(listeners, "Internal listener list must never be null");
        assertEquals(1, listeners.size(), "List size should be 1 after a single addition");
        assertSame(listener, listeners.get(0), "The stored listener must be the one that was added");
    }

    @Test
    void addRecoveryListener_multipleListeners_preserveInsertionOrder() {
        // GIVEN
        RecoveryListener first = new DummyRecoveryListener();
        RecoveryListener second = new DummyRecoveryListener();
        // WHEN
        resilientOs.addRecoveryListener(first);
        resilientOs.addRecoveryListener(second);
        // THEN
        List<RecoveryListener> listeners = resilientOs.recoveryListeners;
        assertEquals(2, listeners.size(), "List size should be 2 after two additions");
        assertSame(first, listeners.get(0), "First listener should be at index 0");
        assertSame(second, listeners.get(1), "Second listener should be at index 1");
    }

    @Test
    void addRecoveryListener_nullListener_isStoredAsNull() {
        // GIVEN / WHEN
        resilientOs.addRecoveryListener(null);
        // THEN
        List<RecoveryListener> listeners = resilientOs.recoveryListeners;
        assertEquals(1, listeners.size(), "List size should increase even when null is added");
        assertNull(listeners.get(0), "The stored element should be null");
    }

    @Test
    void addRecoveryListener_duplicateListener_allowsDuplicates() {
        // GIVEN
        RecoveryListener dup = new DummyRecoveryListener();
        // WHEN
        resilientOs.addRecoveryListener(dup);
        // add the same instance again
        resilientOs.addRecoveryListener(dup);
        // THEN
        List<RecoveryListener> listeners = resilientOs.recoveryListeners;
        assertEquals(2, listeners.size(), "List size should reflect both additions");
        assertSame(dup, listeners.get(0), "First occurrence should be the duplicate instance");
        assertSame(dup, listeners.get(1), "Second occurrence should also be the same instance");
    }

    @Test
    void addRecoveryListener_afterRemoval_singleNewListener() {
        // GIVEN
        RecoveryListener first = new DummyRecoveryListener();
        resilientOs.addRecoveryListener(first);
        // now the list should be empty
        resilientOs.removeRecoveryListener(first);
        RecoveryListener second = new DummyRecoveryListener();
        // WHEN
        resilientOs.addRecoveryListener(second);
        // THEN
        List<RecoveryListener> listeners = resilientOs.recoveryListeners;
        assertEquals(1, listeners.size(), "After removal and a new addition, size must be 1");
        assertSame(second, listeners.get(0), "The list must contain only the newly added listener");
    }

    @Test
    void addRecoveryListener_afterRemoval_twoRemainingListenersInCorrectOrder() {
        // GIVEN
        RecoveryListener l1 = new DummyRecoveryListener();
        RecoveryListener l2 = new DummyRecoveryListener();
        RecoveryListener l3 = new DummyRecoveryListener();
        resilientOs.addRecoveryListener(l1);
        resilientOs.addRecoveryListener(l2);
        // remove the first listener (l1)
        resilientOs.removeRecoveryListener(l1);
        // add a third listener
        resilientOs.addRecoveryListener(l3);
        // WHEN
        List<RecoveryListener> listeners = resilientOs.recoveryListeners;
        // THEN
        assertEquals(2, listeners.size(), "Expected 2 listeners after removal of one and addition of another");
        assertSame(l2, listeners.get(0), "Remaining original listener should stay at index 0");
        assertSame(l3, listeners.get(1), "Newly added listener should be at index 1");
    }
}