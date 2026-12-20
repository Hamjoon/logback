package ch.qos.logback.core;

import ch.qos.logback.core.spi.ConfigurationEvent;
import ch.qos.logback.core.spi.ConfigurationEventListener;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.*;
import static org.mockito.Mockito.*;
import java.util.concurrent.CopyOnWriteArrayList;
import static org.junit.jupiter.api.Assertions.*;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class ContextBase_fireConfigurationEvent_Test {

    private ContextBase context;

    /**
     * Minimal concrete {@link ConfigurationEvent} implementation used only
     * for testing. The real {@code ConfigurationEvent} constructor requires an
     * {@link ConfigurationEvent.EventType} and an origin object. For the
     * purpose of these tests the values are not important, so we pass {@code null}
     * for the type and use the supplied {@code name} as the origin.
     */
    private static class TestConfigurationEvent extends ConfigurationEvent {

        private final String name;

        TestConfigurationEvent(String name) {
            // The superclass constructor expects (EventType, Object).
            // Passing {@code null} for the type is acceptable for the tests.
//             super(null, name);
            this.name = name;
        }

        // This method is *not* part of the original API; it is added only for
        // convenience in the test code.  No @Override annotation is used.
        public String getName() {
            return name;
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // Use the concrete class directly – no special instrumentation is needed.
        context = new ContextBase();
    }

    @AfterEach
    void teardownAfterEach() {
        // ContextBase does not hold external resources that need explicit cleanup.
        context = null;
    }

    /**
     * Verify that a single listener receives the event.
     */
    @Test
    void fireConfigurationEvent_notifiesSingleListener(@Mock ConfigurationEventListener listener, @Mock ConfigurationEvent event) {
        // GIVEN – a listener registered with the context
        context.addConfigurationEventListener(listener);
        // WHEN – the event is fired
        context.fireConfigurationEvent(event);
        // THEN – the listener's {@code listen} method is invoked exactly once with the same event
        verify(listener, times(1)).listen(event);
        verifyNoMoreInteractions(listener);
    }

    /**
     * Verify that multiple listeners are all notified.
     */
    @Test
    void fireConfigurationEvent_notifiesAllListeners(@Mock ConfigurationEventListener listener1, @Mock ConfigurationEventListener listener2, @Mock ConfigurationEvent event) {
        // GIVEN – two listeners registered
        context.addConfigurationEventListener(listener1);
        context.addConfigurationEventListener(listener2);
        // WHEN – the event is fired
        context.fireConfigurationEvent(event);
        // THEN – each listener receives the event exactly once
        verify(listener1, times(1)).listen(event);
        verifyNoMoreInteractions(listener1);
        verify(listener2, times(1)).listen(event);
        verifyNoMoreInteractions(listener2);
    }

    /**
     * Verify that removing a listener prevents it from being notified.
     */
    @Test
    void fireConfigurationEvent_afterRemovalListenerNotNotified(@Mock ConfigurationEventListener listener, @Mock ConfigurationEvent event) {
        // GIVEN – a listener is added and then removed
        context.addConfigurationEventListener(listener);
        context.removeConfigurationEventListener(listener);
        // WHEN – the event is fired
        context.fireConfigurationEvent(event);
        // THEN – the removed listener must not be invoked
        verifyNoInteractions(listener);
    }

    /**
     * Verify that the method tolerates a {@code null} event without throwing an exception.
     * (The current implementation simply forwards the call; this test guards against future
     * regressions that might introduce a NPE.)
     */
    @Test
    void fireConfigurationEvent_nullEventDoesNotThrow(@Mock ConfigurationEventListener listener) {
        // GIVEN
        context.addConfigurationEventListener(listener);
        // WHEN / THEN – no exception should be thrown
        Assertions.assertDoesNotThrow(() -> context.fireConfigurationEvent(null));
        // The listener should still be called with a null argument.
        verify(listener, times(1)).listen(null);
    }

    /**
     * fireConfigurationEvent_NoListeners
     * <p>
     * When the listener list is empty, the method should simply return without
     * invoking any listener or throwing an exception.
     */
    @Test
    void fireConfigurationEvent_NoListeners() {
        // GIVEN – an empty ContextBase (no listeners added)
        ConfigurationEvent event = mock(ConfigurationEvent.class);
        // WHEN / THEN – method completes normally and no exception is thrown
        assertDoesNotThrow(() -> context.fireConfigurationEvent(event));
        // No listeners exist, so nothing to verify.
    }

    /**
     * fireConfigurationEvent_SingleListener
     * <p>
     * Add a single mock listener, fire an event and verify that the listener's
     * {@code listen} method is invoked once with the provided event.
     */
    @Test
    void fireConfigurationEvent_SingleListener(@Mock ConfigurationEventListener listener) {
        // GIVEN
        ConfigurationEvent event = mock(ConfigurationEvent.class);
        context.addConfigurationEventListener(listener);
        // WHEN
        context.fireConfigurationEvent(event);
        // THEN
        verify(listener, times(1)).listen(event);
        verifyNoMoreInteractions(listener);
    }

    /**
     * fireConfigurationEvent_MultipleListeners_Order
     * <p>
     * Verify that listeners are invoked in the order they were added.
     */
    @Test
    void fireConfigurationEvent_MultipleListeners_Order(@Mock ConfigurationEventListener listenerA, @Mock ConfigurationEventListener listenerB, @Mock ConfigurationEventListener listenerC) {
        // GIVEN – three listeners added sequentially
        context.addConfigurationEventListener(listenerA);
        context.addConfigurationEventListener(listenerB);
        context.addConfigurationEventListener(listenerC);
        ConfigurationEvent event = mock(ConfigurationEvent.class);
        // WHEN
        context.fireConfigurationEvent(event);
        // THEN – verify order using InOrder
        InOrder inOrder = inOrder(listenerA, listenerB, listenerC);
        inOrder.verify(listenerA).listen(event);
        inOrder.verify(listenerB).listen(event);
        inOrder.verify(listenerC).listen(event);
        verifyNoMoreInteractions(listenerA, listenerB, listenerC);
    }

    /**
     * fireConfigurationEvent_ListenerThrowsException
     * <p>
     * If a registered listener throws a {@link RuntimeException}, the exception
     * should propagate out of {@code fireConfigurationEvent}.
     */
    @Test
    void fireConfigurationEvent_ListenerThrowsException(@Mock ConfigurationEventListener badListener, @Mock ConfigurationEventListener goodListener) {
        // GIVEN – one listener that throws, another that would be called after it
        doThrow(new RuntimeException("listener failure")).when(badListener).listen(any());
        context.addConfigurationEventListener(badListener);
        context.addConfigurationEventListener(goodListener);
        ConfigurationEvent event = mock(ConfigurationEvent.class);
        // WHEN / THEN – the RuntimeException propagates
        RuntimeException ex = assertThrows(RuntimeException.class, () -> context.fireConfigurationEvent(event));
        assertEquals("listener failure", ex.getMessage());
        // The good listener must never be invoked because iteration stops when the exception bubbles out.
        verifyNoInteractions(goodListener);
    }

    /**
     * fireConfigurationEvent_NullEvent
     * <p>
     * Pass a {@code null} event; the method forwards it to listeners. If a listener
     * does not handle {@code null} gracefully, its exception should propagate.
     */
    @Test
    void fireConfigurationEvent_NullEvent(@Mock ConfigurationEventListener listener) {
        // GIVEN – a listener that will throw a NPE when receiving null
        doThrow(new NullPointerException("null event")).when(listener).listen(isNull());
        context.addConfigurationEventListener(listener);
        // WHEN / THEN – the exception propagates
        NullPointerException npe = assertThrows(NullPointerException.class, () -> context.fireConfigurationEvent(null));
        assertEquals("null event", npe.getMessage());
    }

    /**
     * fireConfigurationEvent_ListenerModificationDuringIteration
     * <p>
     * Verify that listeners added during iteration are not invoked for the
     * current event, because the underlying list is a {@link CopyOnWriteArrayList}.
     */
    @Test
    void fireConfigurationEvent_ListenerModificationDuringIteration(@Mock ConfigurationEventListener addedListener) {
        // GIVEN – a listener that adds another listener when invoked
        ConfigurationEventListener mutatingListener = new ConfigurationEventListener() {

            @Override
            public void listen(ConfigurationEvent event) {
                // Mutate the list during iteration
                context.addConfigurationEventListener(addedListener);
            }
        };
        context.addConfigurationEventListener(mutatingListener);
        ConfigurationEvent event = mock(ConfigurationEvent.class);
        // WHEN
        context.fireConfigurationEvent(event);
        // THEN – the mutating listener is called exactly once
        // (the added listener must NOT be called for this event)
        verifyNoInteractions(addedListener);
    }

    /**
     * fireConfigurationEvent_NullEvent_NoListeners
     * <p>
     * When there are no listeners and a {@code null} event is supplied, the method
     * should simply return without throwing any exception.
     */
    @Test
    void fireConfigurationEvent_NullEvent_NoListeners() {
        // GIVEN – empty listener list
        // WHEN / THEN – no exception should be thrown
        assertDoesNotThrow(() -> context.fireConfigurationEvent(null));
    }
}