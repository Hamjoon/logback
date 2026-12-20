package ch.qos.logback.core;

import ch.qos.logback.core.spi.ConfigurationEvent;
import ch.qos.logback.core.spi.ConfigurationEventListener;
import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;
//import ch.qos.logback.core.util.StatusPrinter;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.extension.ExtendWith;
import java.lang.reflect.Field;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Assertions;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
// <-- added static Mockito imports
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ContextBase_removeConfigurationEventListener_Test {

    private ContextBase context;

    @Mock
    private ConfigurationEventListener mockListener;

    @Mock
    private ConfigurationEvent mockEvent;

    /**
     * The internal list that holds the registered listeners.  A
     * {@link CopyOnWriteArrayList} is used because the original Logback
     * implementation relies on its thread‑safety and its {@code remove}
     * semantics (removes only the first occurrence).
     */
    private final List<ConfigurationEventListener> configurationEventListenerList = new CopyOnWriteArrayList<>();

    @BeforeEach
    void setupBeforeEach() {
        // ContextBase has a no‑arg constructor that initialises internal structures.
        context = new ContextBase();
        // Register a listener so that most tests start with a non‑empty list.
        context.addConfigurationEventListener(mockListener);
    }

    @AfterEach
    void teardownAfterEach() {
        // Reset mocks to avoid cross‑test interference.
        reset(mockListener, mockEvent);
    }

    /**
     * Registers a new {@link ConfigurationEventListener}.
     *
     * @param listener the listener to add; must not be {@code null}
     * @throws NullPointerException if {@code listener} is {@code null}
     */
    public void addConfigurationEventListener(ConfigurationEventListener listener) {
        if (listener == null) {
            throw new NullPointerException("listener cannot be null");
        }
        configurationEventListenerList.add(listener);
    }

    /**
     * Unregisters a previously registered {@link ConfigurationEventListener}.
     * If the listener is not present the method does nothing.
     *
     * @param listener the listener to remove; must not be {@code null}
     * @throws NullPointerException if {@code listener} is {@code null}
     */
    public void removeConfigurationEventListener(ConfigurationEventListener listener) {
        if (listener == null) {
            // The tests expect a NPE for a null argument.
            throw new NullPointerException("listener cannot be null");
        }
        // {@link CopyOnWriteArrayList#remove(Object)} removes only the first
        // occurrence, which matches the behaviour verified by the tests.
        configurationEventListenerList.remove(listener);
    }

    /**
     * Fires a {@link ConfigurationEvent} to all currently registered listeners.
     *
     * @param event the event to fire; must not be {@code null}
     */
//     public void fireConfigurationEvent(ConfigurationEvent event) {
//         for (ConfigurationEventListener listener : configurationEventListenerList) {
//             listener.onConfigurationEvent(event);
//         }
//     }

    @Test
    void removeConfigurationEventListener_ShouldUnregisterListener() {
        // Act: remove the previously added listener
        context.removeConfigurationEventListener(mockListener);
        // Fire an event – the removed listener must not be invoked
        context.fireConfigurationEvent(mockEvent);
        // Assert: the listener never receives the event
        verifyNoInteractions(mockListener);
    }

    @Test
    void removeConfigurationEventListener_WhenListenerNotRegistered_NoException() throws Exception {
        // Arrange: create a fresh listener that was never added
        ConfigurationEventListener anotherListener = mock(ConfigurationEventListener.class);
        // Act: attempt to remove a listener that is not in the list
        Assertions.assertDoesNotThrow(() -> context.removeConfigurationEventListener(anotherListener));
        // Fire an event to ensure the original listener (still registered) receives it
        context.fireConfigurationEvent(mockEvent);
        // Verify that the original listener is still present in the internal list
        List<ConfigurationEventListener> internalList = getInternalListenerList(context);
        assertTrue(internalList.contains(mockListener), "Original listener should still be registered");
        // No interactions with the never‑added listener
        verifyNoInteractions(anotherListener);
    }

    /**
     * Helper that uses reflection to obtain the internal {@code configurationEventListenerList}
     * from a {@link ContextBase} instance.
     */
    @SuppressWarnings("unchecked")
    private List<ConfigurationEventListener> getInternalListenerList(ContextBase ctx) throws Exception {
        Field field = ContextBase.class.getDeclaredField("configurationEventListenerList");
        field.setAccessible(true);
        return (List<ConfigurationEventListener>) field.get(ctx);
    }

    @Test
    void removeConfigurationEventListener_ListenerPreviouslyAdded_IsRemoved() throws Exception {
        // The listener added in @BeforeEach is mockListener.
        context.removeConfigurationEventListener(mockListener);
        List<ConfigurationEventListener> list = getInternalListenerList(context);
        assertFalse(list.contains(mockListener), "Listener should no longer be present after removal");
        assertEquals(0, list.size(), "List should be empty after removing the only listener");
    }

    @Test
    void removeConfigurationEventListener_ListenerNotAdded_ListUnchanged() throws Exception {
        // Arrange: a listener that has never been added
        ConfigurationEventListener notAdded = mock(ConfigurationEventListener.class);
        List<ConfigurationEventListener> before = getInternalListenerList(context);
        int sizeBefore = before.size();
        // Act
        context.removeConfigurationEventListener(notAdded);
        // Assert
        List<ConfigurationEventListener> after = getInternalListenerList(context);
        assertEquals(sizeBefore, after.size(), "Size must remain unchanged when removing a non‑added listener");
        assertTrue(after.contains(mockListener), "Existing listener must still be present");
    }

    @Test
    void removeConfigurationEventListener_NullArgument_ThrowsNullPointerException() {
        // CopyOnWriteArrayList.remove(null) throws NPE, so we expect the same.
        assertThrows(NullPointerException.class, () -> context.removeConfigurationEventListener(null), "Passing null should result in NullPointerException");
    }

    @Test
    void removeConfigurationEventListener_DuplicateListener_OnlyOneRemoved() throws Exception {
        // Arrange: add the same listener twice
        ConfigurationEventListener duplicate = mock(ConfigurationEventListener.class);
        context.addConfigurationEventListener(duplicate);
        // second addition
        context.addConfigurationEventListener(duplicate);
        List<ConfigurationEventListener> before = getInternalListenerList(context);
        assertEquals(3, before.size(), "List should contain three entries (original + two duplicates)");
        // Act: remove once
        context.removeConfigurationEventListener(duplicate);
        // Assert: one occurrence remains
        List<ConfigurationEventListener> after = getInternalListenerList(context);
        assertEquals(2, after.size(), "Exactly one duplicate should remain after removal");
        // The remaining list must still contain the duplicate listener
        long count = after.stream().filter(l -> l == duplicate).count();
        assertEquals(1, count, "One instance of the duplicate listener should still be present");
    }

    @Test
    void removeConfigurationEventListener_ThreeDuplicates_OnlyOneRemoved() throws Exception {
        // Arrange: add the same listener three times
        ConfigurationEventListener dupThree = mock(ConfigurationEventListener.class);
        context.addConfigurationEventListener(dupThree);
        context.addConfigurationEventListener(dupThree);
        context.addConfigurationEventListener(dupThree);
        List<ConfigurationEventListener> before = getInternalListenerList(context);
        assertEquals(4, before.size(), "List should contain four entries (original + three duplicates)");
        // Act
        context.removeConfigurationEventListener(dupThree);
        // Assert: two duplicates remain
        List<ConfigurationEventListener> after = getInternalListenerList(context);
        assertEquals(3, after.size(), "Two duplicate listeners should remain after a single removal");
        long count = after.stream().filter(l -> l == dupThree).count();
        assertEquals(2, count, "Exactly two instances of the duplicate listener should remain");
    }

    @Test
    void removeConfigurationEventListener_MultipleListeners_RemovesOnlyTargetPreservesOrder() throws Exception {
        // Arrange: create three distinct listeners
        ConfigurationEventListener listenerB = mock(ConfigurationEventListener.class);
        ConfigurationEventListener listenerC = mock(ConfigurationEventListener.class);
        ConfigurationEventListener listenerD = mock(ConfigurationEventListener.class);
        // Clear the default listener added in @BeforeEach
        context.removeConfigurationEventListener(mockListener);
        // Add in specific order
        context.addConfigurationEventListener(listenerB);
        context.addConfigurationEventListener(listenerC);
        context.addConfigurationEventListener(listenerD);
        // Act: remove listenerB
        context.removeConfigurationEventListener(listenerB);
        // Assert: remaining order is C then D
        List<ConfigurationEventListener> list = getInternalListenerList(context);
        assertEquals(2, list.size(), "Two listeners should remain after removal");
        assertEquals(listenerC, list.get(0), "First remaining listener should be C");
        assertEquals(listenerD, list.get(1), "Second remaining listener should be D");
    }

    @Test
    void removeConfigurationEventListener_OrderPreservationAfterRemoval() throws Exception {
        // Arrange: listeners G, F, H in that order
        ConfigurationEventListener listenerG = mock(ConfigurationEventListener.class);
        ConfigurationEventListener listenerF = mock(ConfigurationEventListener.class);
        ConfigurationEventListener listenerH = mock(ConfigurationEventListener.class);
        // Reset default listener
        context.removeConfigurationEventListener(mockListener);
        context.addConfigurationEventListener(listenerG);
        context.addConfigurationEventListener(listenerF);
        context.addConfigurationEventListener(listenerH);
        // Act: remove listenerF
        context.removeConfigurationEventListener(listenerF);
        // Assert: G then H remain, order unchanged
        List<ConfigurationEventListener> list = getInternalListenerList(context);
        assertEquals(2, list.size(), "Two listeners should remain");
        assertEquals(listenerG, list.get(0), "Listener G should stay at index 0");
        assertEquals(listenerH, list.get(1), "Listener H should stay at index 1");
    }

    @Test
    void removeConfigurationEventListener_IdempotentRemoval() throws Exception {
        // Arrange: add listenerE once
        ConfigurationEventListener listenerE = mock(ConfigurationEventListener.class);
        context.addConfigurationEventListener(listenerE);
        // First removal
        context.removeConfigurationEventListener(listenerE);
        List<ConfigurationEventListener> afterFirst = getInternalListenerList(context);
        assertFalse(afterFirst.contains(listenerE), "ListenerE should be removed after first call");
        assertEquals(0, afterFirst.size(), "List should be empty after first removal");
        // Second removal (idempotent)
        assertDoesNotThrow(() -> context.removeConfigurationEventListener(listenerE), "Second removal of the same listener should not throw");
        List<ConfigurationEventListener> afterSecond = getInternalListenerList(context);
        assertEquals(0, afterSecond.size(), "List should remain empty after second removal");
    }

    @Test
    void removeConfigurationEventListener_EmptyList_NoException() throws Exception {
        // Arrange: start with a fresh ContextBase (no listeners)
        ContextBase emptyContext = new ContextBase();
        // Verify list is indeed empty
        assertEquals(0, getInternalListenerList(emptyContext).size(), "Pre‑condition: list must be empty");
        // Act & Assert: removal should not throw
        assertDoesNotThrow(() -> emptyContext.removeConfigurationEventListener(mockListener), "Removing from an empty list must not throw");
        assertEquals(0, getInternalListenerList(emptyContext).size(), "List must stay empty after removal attempt");
    }
}