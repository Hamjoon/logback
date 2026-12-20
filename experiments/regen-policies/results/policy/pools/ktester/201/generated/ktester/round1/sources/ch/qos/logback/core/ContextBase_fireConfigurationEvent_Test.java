package ch.qos.logback.core;

import ch.qos.logback.core.spi.ConfigurationEvent;
import ch.qos.logback.core.spi.ConfigurationEventListener;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.*;
import static org.mockito.Mockito.*;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class ContextBase_fireConfigurationEvent_Test {

    private ContextBase context;

    @Mock
    private ConfigurationEventListener listener1;

    @Mock
    private ConfigurationEventListener listener2;

    @Mock
    private ConfigurationEvent configurationEvent;

    @BeforeEach
    void setupBeforeEach() {
        // ContextBase has a no‑arg constructor that only calls initCollisionMaps()
        context = new ContextBase();
        // Register mock listeners for the default scenario
        context.addConfigurationEventListener(listener1);
        context.addConfigurationEventListener(listener2);
    }

    @AfterEach
    void teardownAfterEach() {
        // Clear listeners to avoid cross‑test interference
        context.removeConfigurationEventListener(listener1);
        context.removeConfigurationEventListener(listener2);
    }

    @Test
    void fireConfigurationEvent_notifiesAllListeners() {
        // When
        context.fireConfigurationEvent(configurationEvent);
        // Then each registered listener should receive exactly one call with the same event
        verify(listener1, times(1)).listen(configurationEvent);
        verify(listener2, times(1)).listen(configurationEvent);
        verifyNoMoreInteractions(listener1, listener2);
    }

    @Test
    void fireConfigurationEvent_withNoListeners_isNoOp() {
        // Remove all listeners to test the no‑listener scenario
        context.removeConfigurationEventListener(listener1);
        context.removeConfigurationEventListener(listener2);
        // No exception should be thrown
        Assertions.assertDoesNotThrow(() -> context.fireConfigurationEvent(configurationEvent));
        // Verify that no interaction happened (listeners are already removed)
        verifyNoInteractions(listener1, listener2);
    }

    @Test
    void fireConfigurationEvent_nullEvent_listenerThrowsNPE() {
        // Simulate a listener that dereferences the null event and throws NPE
        doThrow(new NullPointerException("event is null")).when(listener1).listen(null);
        // The NPE should propagate out of fireConfigurationEvent
        Assertions.assertThrows(NullPointerException.class, () -> context.fireConfigurationEvent(null));
        // Verify that the throwing listener was invoked exactly once
        verify(listener1, times(1)).listen(null);
        // The second listener should never be called because the exception aborts the loop
        verifyNoInteractions(listener2);
    }

    @Test
    void fireConfigurationEvent_nonNullEvent_listenerThrowsRuntimeException() {
        // Configure listener1 to throw an IllegalStateException when its listen method is invoked
        doThrow(new IllegalStateException("listener failure")).when(listener1).listen(configurationEvent);
        // The IllegalStateException must propagate out of fireConfigurationEvent
        Assertions.assertThrows(IllegalStateException.class, () -> context.fireConfigurationEvent(configurationEvent));
        // Verify that the throwing listener was called once
        verify(listener1, times(1)).listen(configurationEvent);
        // Verify that listener2 never receives the event (exception stops iteration)
        verifyNoInteractions(listener2);
    }

    @Test
    void fireConfigurationEvent_noListeners_withNonNullEvent_isNoOp() {
        // Ensure the context has no listeners
        context.removeConfigurationEventListener(listener1);
        context.removeConfigurationEventListener(listener2);
        // No exception should be thrown when firing a non‑null event
        Assertions.assertDoesNotThrow(() -> context.fireConfigurationEvent(configurationEvent));
        // Since listeners are removed, there must be no interactions
        verifyNoInteractions(listener1, listener2);
    }
}
