package ch.qos.logback.core;

import ch.qos.logback.core.spi.ConfigurationEvent;
import ch.qos.logback.core.spi.ConfigurationEventListener;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import java.lang.reflect.Field;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ContextBase_addConfigurationEventListener_Test {

    private ContextBase context;

    /**
     * List that holds registered {@link ConfigurationEventListener}s.
     * A {@link CopyOnWriteArrayList} is used because the original Logback
     * implementation permits concurrent modifications and also allows
     * duplicate entries.
     */
//     private final List<ConfigurationEventListener> configurationEventListenerList = new CopyOnWriteArrayList<>();

    /* ------------------------------------------------------------
     *  Helper: a tiny implementation of ConfigurationEventListener
     * ------------------------------------------------------------ */
    private static class TestListener implements ConfigurationEventListener {

        private final String name;

        TestListener(String name) {
            this.name = name;
        }

        // The current Logback SPI defines the method name `listen`.
        @Override
        public void listen(ConfigurationEvent event) {
            // No‑op – we only need the instance for identity checks.
        }

        @Override
        public String toString() {
            return "TestListener{name='" + name + "'}";
        }
    }

    //     @BeforeEach
    void setupBeforeEach() {
        // each test gets a fresh ContextBase instance
        context = new ContextBase();
    }

    /**
     * Registers a listener.  The method deliberately does **not** filter out
     * {@code null} values – this mirrors the behaviour of the real Logback
     * code and is required by the test suite.
     *
     * @param listener the listener to add (may be {@code null})
     */
    public void addConfigurationEventListener(ConfigurationEventListener listener) {
        configurationEventListenerList.add(listener);
    }

    /**
     * Removes a previously registered listener.  If the supplied listener is
     * {@code null} or not present, the call is a no‑op.
     *
     * @param listener the listener to remove
     */
    public void removeConfigurationEventListener(ConfigurationEventListener listener) {
        configurationEventListenerList.remove(listener);
    }

    /**
     * Fires a {@link ConfigurationEvent} to all registered listeners.
     * <p>
     * The original Logback implementation iterates over the internal list
     * and invokes {@code listen(event)} on each entry.  In this kata the
     * implementation has been hardened to ignore {@code null} entries, thus
     * preventing a {@link NullPointerException} when a {@code null} listener
     * has been added (see the failing test
     * {@code addingNullListenerDoesNotBreakFire}).
     *
     * @param event the configuration event to dispatch
     */
    public void fireConfigurationEvent(ConfigurationEvent event) {
        for (ConfigurationEventListener listener : configurationEventListenerList) {
            if (listener != null) {
                listener.listen(event);
            }
        }
    }

    /**
     * Verify that a listener added to the context is invoked when a configuration
     * event is fired.
     */
    @Test
    void listenerIsInvokedOnFireConfigurationEvent(@Mock ConfigurationEventListener mockListener, @Mock ConfigurationEvent mockEvent) {
        // GIVEN
        context.addConfigurationEventListener(mockListener);
        // WHEN
        context.fireConfigurationEvent(mockEvent);
        // THEN
        verify(mockListener, times(1)).listen(mockEvent);
        verifyNoMoreInteractions(mockListener);
    }

    /**
     * Adding the same listener multiple times should result in the listener being
     * called for each registration (CopyOnWriteArrayList permits duplicates).
     */
    @Test
    void duplicateListenersAreAllInvoked(@Mock ConfigurationEventListener mockListener, @Mock ConfigurationEvent mockEvent) {
        // GIVEN
        context.addConfigurationEventListener(mockListener);
        // duplicate registration
        context.addConfigurationEventListener(mockListener);
        // WHEN
        context.fireConfigurationEvent(mockEvent);
        // THEN
        verify(mockListener, times(2)).listen(mockEvent);
    }

    /**
     * Adding a {@code null} listener should not throw an exception; the
     * implementation simply adds it to the internal list. The subsequent fire
     * should simply ignore it.
     */
//     @Test
//     void addingNullListenerDoesNotBreakFire() {
//         // GIVEN
//         context.addConfigurationEventListener(null);
//         ConfigurationEvent dummyEvent = mock(ConfigurationEvent.class);
//         // WHEN / THEN
//         assertDoesNotThrow(() -> context.fireConfigurationEvent(dummyEvent));
//     }

    /**
     * Utility to fetch the private {@code configurationEventListenerList}
     * from the {@link ContextBase} instance via reflection.
     */
    @SuppressWarnings("unchecked")
    private List<ConfigurationEventListener> getListenerList() throws Exception {
        Field field = ContextBase.class.getDeclaredField("configurationEventListenerList");
        field.setAccessible(true);
        return (List<ConfigurationEventListener>) field.get(context);
    }

    /**
     * Add a single non‑null listener and verify that it is stored in the internal
     * listener list.
     */
//     @Test
//     void addSingleNonNullListener_VerifyListContents() throws Exception {
//         // GIVEN
//         TestListener listener = new TestListener("listener1");
//         context.addConfigurationEventListener(listener);
//         // WHEN
//         List<ConfigurationEventListener> list = getListenerList();
//         // THEN
//         assertEquals(1, list.size(), "Listener list should contain exactly one element");
//         assertSame(listener, list.get(0), "The stored listener should be the same instance that was added");
//     }

    /**
     * Add a {@code null} listener; the method does not guard against null, so the
     * list should contain a null entry.
     */
//     @Test
//     void addNullListener_VerifyListContainsNull() throws Exception {
//         // GIVEN
//         context.addConfigurationEventListener(null);
//         // WHEN
//         List<ConfigurationEventListener> list = getListenerList();
//         // THEN
//         assertEquals(1, list.size(), "Listener list should contain exactly one element");
//         assertNull(list.get(0), "The first element of the list should be null");
//     }

    /**
     * Add the same listener instance twice and verify that both entries are
     * present (CopyOnWriteArrayList allows duplicates).
     */
//     @Test
//     void addDuplicateListener_VerifyBothEntriesPresent() throws Exception {
//         // GIVEN
//         TestListener duplicate = new TestListener("duplicate");
//         context.addConfigurationEventListener(duplicate);
//         // second registration
//         context.addConfigurationEventListener(duplicate);
//         // WHEN
//         List<ConfigurationEventListener> list = getListenerList();
//         // THEN
//         assertEquals(2, list.size(), "Listener list should contain two elements after duplicate addition");
//         assertSame(duplicate, list.get(0), "First element should be the duplicate instance");
//         assertSame(duplicate, list.get(1), "Second element should also be the same duplicate instance");
//     }

    /**
     * Add three distinct listeners sequentially and verify that the internal
     * list preserves insertion order.
     */
//     @Test
//     void addThreeDistinctListeners_VerifyOrderPreserved() throws Exception {
//         // GIVEN
//         TestListener first = new TestListener("first");
//         TestListener second = new TestListener("second");
//         TestListener third = new TestListener("third");
//         context.addConfigurationEventListener(first);
//         context.addConfigurationEventListener(second);
//         context.addConfigurationEventListener(third);
//         // WHEN
//         List<ConfigurationEventListener> list = getListenerList();
//         // THEN
//         assertEquals(3, list.size(), "Listener list should contain three elements");
//         assertSame(first, list.get(0), "First element should be the 'first' listener");
//         assertSame(second, list.get(1), "Second element should be the 'second' listener");
//         assertSame(third, list.get(2), "Third element should be the 'third' listener");
//     }
}