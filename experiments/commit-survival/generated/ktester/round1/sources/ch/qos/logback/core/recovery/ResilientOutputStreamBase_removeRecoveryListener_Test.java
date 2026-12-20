package ch.qos.logback.core.recovery;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import java.io.ByteArrayOutputStream;
import java.io.OutputStream;
import java.lang.reflect.Field;
import java.util.List;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ResilientOutputStreamBase_removeRecoveryListener_Test {

    /**
     * instance of a concrete subclass of the abstract base class
     */
    private ResilientOutputStreamBase resilientStream;

    /**
     * a mock listener that will be added and then removed
     */
    @Mock
    private RecoveryListener mockListener;

    /**
     * A generic mock listener – additional mocks are created inside tests when needed
     */
    @Mock
    private RecoveryListener genericMockListener;

    /**
     * Minimal concrete implementation required to instantiate the abstract class.
     * All abstract methods are given trivial implementations sufficient for the
     * purpose of these unit tests.
     */
    private static class TestResilientOutputStreamBase extends ResilientOutputStreamBase {

        @Override
        String getDescription() {
            return "TestResilientOutputStreamBase";
        }

        @Override
        OutputStream openNewOutputStream() {
            // a simple in‑memory stream – no I/O errors are simulated here
            return new ByteArrayOutputStream();
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // create a minimal concrete implementation of the abstract class
        resilientStream = new TestResilientOutputStreamBase();
        // the mockListener is injected by MockitoExtension
    }

    @Test
    void removeRecoveryListener_shouldRemovePreviouslyAddedListener() throws Exception {
        // GIVEN – a listener that has been registered
        resilientStream.addRecoveryListener(genericMockListener);
        assertTrue(getRecoveryListeners(resilientStream).contains(genericMockListener), "listener must be present after addRecoveryListener");
        // WHEN – the listener is removed
        resilientStream.removeRecoveryListener(genericMockListener);
        // THEN – it is no longer present in the internal list
        assertFalse(getRecoveryListeners(resilientStream).contains(genericMockListener), "listener must have been removed by removeRecoveryListener");
    }

    @Test
    void removeRecoveryListener_whenListenerNotRegistered_shouldDoNothing() throws Exception {
        // GIVEN – the internal list is empty
        assertTrue(getRecoveryListeners(resilientStream).isEmpty(), "pre‑condition: listener list should be empty");
        // WHEN – we attempt to remove a listener that was never added
        resilientStream.removeRecoveryListener(genericMockListener);
        // THEN – no exception is thrown and the list stays empty
        assertTrue(getRecoveryListeners(resilientStream).isEmpty(), "list must remain empty after removing a non‑registered listener");
    }

    /**
     * Uses reflection to obtain the package‑private {@code recoveryListeners} list
     * from the {@link ResilientOutputStreamBase} instance.
     */
    @SuppressWarnings("unchecked")
    private static List<RecoveryListener> getRecoveryListeners(ResilientOutputStreamBase instance) throws Exception {
        Field field = ResilientOutputStreamBase.class.getDeclaredField("recoveryListeners");
        field.setAccessible(true);
        return (List<RecoveryListener>) field.get(instance);
    }

    @Test
    void removeRecoveryListener_multipleListeners_removeOneLeavesOthers() throws Exception {
        // GIVEN – two distinct listeners added
        RecoveryListener listenerA = mock(RecoveryListener.class);
        RecoveryListener listenerB = mock(RecoveryListener.class);
        resilientStream.addRecoveryListener(listenerA);
        resilientStream.addRecoveryListener(listenerB);
        List<RecoveryListener> listBefore = getRecoveryListeners(resilientStream);
        assertEquals(2, listBefore.size(), "both listeners should be present before removal");
        assertTrue(listBefore.contains(listenerA));
        assertTrue(listBefore.contains(listenerB));
        // WHEN – listenerA is removed
        resilientStream.removeRecoveryListener(listenerA);
        // THEN – only listenerB remains
        List<RecoveryListener> listAfter = getRecoveryListeners(resilientStream);
        assertEquals(1, listAfter.size(), "list size should decrease by one");
        assertFalse(listAfter.contains(listenerA), "listenerA must be removed");
        assertTrue(listAfter.contains(listenerB), "listenerB must remain");
    }

    @Test
    void removeRecoveryListener_listenerNeverAdded_listUnchanged() throws Exception {
        // GIVEN – only listenerA is added
        RecoveryListener listenerA = mock(RecoveryListener.class);
        RecoveryListener listenerC = mock(RecoveryListener.class);
        resilientStream.addRecoveryListener(listenerA);
        List<RecoveryListener> listBefore = getRecoveryListeners(resilientStream);
        assertEquals(1, listBefore.size());
        assertTrue(listBefore.contains(listenerA));
        // WHEN – attempt to remove listenerC (never added)
        resilientStream.removeRecoveryListener(listenerC);
        // THEN – list is unchanged
        List<RecoveryListener> listAfter = getRecoveryListeners(resilientStream);
        assertEquals(1, listAfter.size(), "list size should stay the same");
        assertTrue(listAfter.contains(listenerA), "original listener must still be present");
        assertFalse(listAfter.contains(listenerC), "non‑added listener must not appear");
    }

    @Test
    void removeRecoveryListener_nullWhenListEmpty_shouldDoNothing() throws Exception {
        // GIVEN – an empty list
        assertTrue(getRecoveryListeners(resilientStream).isEmpty(), "pre‑condition: list should be empty");
        // WHEN – null is passed to removeRecoveryListener
        resilientStream.removeRecoveryListener(null);
        // THEN – no exception and list remains empty
        assertTrue(getRecoveryListeners(resilientStream).isEmpty(), "list must remain empty after removing null from empty list");
    }

    @Test
    void removeRecoveryListener_nullWhenNullWasAdded_shouldRemoveNullEntry() throws Exception {
        // GIVEN – a null entry added via addRecoveryListener(null)
        resilientStream.addRecoveryListener(null);
        List<RecoveryListener> listBefore = getRecoveryListeners(resilientStream);
        assertEquals(1, listBefore.size(), "list should contain the null entry");
        assertNull(listBefore.get(0), "the stored element must be null");
        // WHEN – removeRecoveryListener(null) is called
        resilientStream.removeRecoveryListener(null);
        // THEN – the null entry is removed and list becomes empty
        List<RecoveryListener> listAfter = getRecoveryListeners(resilientStream);
        assertTrue(listAfter.isEmpty(), "list should be empty after removing the null entry");
    }

    @Test
    void removeRecoveryListener_nonNullFromEmptyList_shouldBeNoOp() throws Exception {
        // GIVEN – empty list
        assertTrue(getRecoveryListeners(resilientStream).isEmpty(), "pre‑condition: list should be empty");
        // WHEN – attempt to remove a non‑null listener from the empty list
        RecoveryListener listenerD = mock(RecoveryListener.class);
        resilientStream.removeRecoveryListener(listenerD);
        // THEN – no exception and list stays empty
        assertTrue(getRecoveryListeners(resilientStream).isEmpty(), "list must remain empty after removing a non‑registered listener from empty list");
    }
}
