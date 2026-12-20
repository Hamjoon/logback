package ch.qos.logback.core.spi;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.status.StatusManager;
import ch.qos.logback.core.status.WarnStatus;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import java.util.ArrayList;

@ExtendWith(MockitoExtension.class)
class ContextAwareImpl_addWarn_Test {

    @Mock
    Context mockContext;

    @Mock
    StatusManager mockStatusManager;

    private ContextAwareImpl contextAwareImpl;

    private Object origin;

    @BeforeEach
    void setupBeforeEach() {
        // Common fixture: a non‑null context and a simple origin object
        origin = new Object();
        // The stub is used by most tests, but not by the `addWarn_nullContext` test.
        // Mark it as lenient to avoid UnnecessaryStubbingException.
        lenient().when(mockContext.getStatusManager()).thenReturn(mockStatusManager);
        contextAwareImpl = new ContextAwareImpl(mockContext, origin);
    }

    @Test
    void addWarn_ShouldCreateWarnStatusAndAddItToStatusManager() {
        // given
        String warningMessage = "test warning";
        // when
        contextAwareImpl.addWarn(warningMessage);
        // then
        ArgumentCaptor<WarnStatus> captor = ArgumentCaptor.forClass(WarnStatus.class);
        verify(mockStatusManager, times(1)).add(captor.capture());
        WarnStatus capturedStatus = captor.getValue();
        assertNotNull(capturedStatus, "WarnStatus should not be null");
        assertEquals(warningMessage, capturedStatus.getMessage(), "Message should be propagated");
        assertSame(origin, capturedStatus.getOrigin(), "Origin should be the one supplied to the ContextAwareImpl");
    }

    /**
     * Basic happy‑path test (already provided) **
     */
    @Test
    void addWarn_basic() {
        // given
        String warningMessage = "Simple warning";
        // when
        contextAwareImpl.addWarn(warningMessage);
        // then
        ArgumentCaptor<WarnStatus> captor = ArgumentCaptor.forClass(WarnStatus.class);
        verify(mockStatusManager, times(1)).add(captor.capture());
        WarnStatus capturedStatus = captor.getValue();
        assertNotNull(capturedStatus, "WarnStatus should not be null");
        assertEquals(warningMessage, capturedStatus.getMessage(), "Message should be propagated");
        assertSame(origin, capturedStatus.getOrigin(), "Origin should be the one supplied to the ContextAwareImpl");
    }

    /**
     * Null message – the WarnStatus should contain a null message **
     */
    @Test
    void addWarn_nullMessage() {
        // given
        String warningMessage = null;
        // when
        contextAwareImpl.addWarn(warningMessage);
        // then
        ArgumentCaptor<WarnStatus> captor = ArgumentCaptor.forClass(WarnStatus.class);
        verify(mockStatusManager, times(1)).add(captor.capture());
        WarnStatus capturedStatus = captor.getValue();
        assertNotNull(capturedStatus, "WarnStatus should not be null even when message is null");
        assertNull(capturedStatus.getMessage(), "Message stored in WarnStatus must be null");
        assertSame(origin, capturedStatus.getOrigin(), "Origin should still be the supplied non‑null origin");
    }

    /**
     * Empty string message – should be passed through unchanged **
     */
    @Test
    void addWarn_emptyMessage() {
        // given
        String warningMessage = "";
        // when
        contextAwareImpl.addWarn(warningMessage);
        // then
        ArgumentCaptor<WarnStatus> captor = ArgumentCaptor.forClass(WarnStatus.class);
        verify(mockStatusManager, times(1)).add(captor.capture());
        WarnStatus capturedStatus = captor.getValue();
        assertNotNull(capturedStatus);
        assertEquals("", capturedStatus.getMessage(), "Empty message must be preserved in WarnStatus");
        assertSame(origin, capturedStatus.getOrigin());
    }

    /**
     * Null Context – the method should silently do nothing (no exception, no add) **
     */
    @Test
    void addWarn_nullContext() {
        // given: a ContextAwareImpl with a null Context but a valid origin
        contextAwareImpl = new ContextAwareImpl(null, origin);
        // when
        assertDoesNotThrow(() -> contextAwareImpl.addWarn("Warning with no context"));
        // then
        // No interaction with any StatusManager because there is none
        verifyNoInteractions(mockStatusManager);
    }

    /**
     * Null origin – WarnStatus should be created with a null origin **
     */
    @Test
    void addWarn_nullOrigin() {
        // given: origin set to null
        contextAwareImpl = new ContextAwareImpl(mockContext, null);
        when(mockContext.getStatusManager()).thenReturn(mockStatusManager);
        String warningMessage = "Warning with null origin";
        // when
        contextAwareImpl.addWarn(warningMessage);
        // then
        ArgumentCaptor<WarnStatus> captor = ArgumentCaptor.forClass(WarnStatus.class);
        verify(mockStatusManager, times(1)).add(captor.capture());
        WarnStatus capturedStatus = captor.getValue();
        assertNotNull(capturedStatus);
        assertEquals(warningMessage, capturedStatus.getMessage());
        assertNull(capturedStatus.getOrigin(), "Origin inside WarnStatus must be null when ContextAwareImpl was constructed with null origin");
    }

    /**
     * Complex origin object (e.g., a collection) – reference must be preserved **
     */
    @Test
    void addWarn_originIsComplexObject() {
        // given: a complex object as origin
        ArrayList<String> complexOrigin = new ArrayList<>();
        complexOrigin.add("elem");
        contextAwareImpl = new ContextAwareImpl(mockContext, complexOrigin);
        when(mockContext.getStatusManager()).thenReturn(mockStatusManager);
        String warningMessage = "Complex origin test";
        // when
        contextAwareImpl.addWarn(warningMessage);
        // then
        ArgumentCaptor<WarnStatus> captor = ArgumentCaptor.forClass(WarnStatus.class);
        verify(mockStatusManager, times(1)).add(captor.capture());
        WarnStatus capturedStatus = captor.getValue();
        assertNotNull(capturedStatus);
        assertEquals(warningMessage, capturedStatus.getMessage());
        assertSame(complexOrigin, capturedStatus.getOrigin(), "The exact origin instance must be retained in WarnStatus");
    }

    /**
     * StatusManager throws – the exception must propagate unchanged **
     */
    @Test
    void addWarn_statusManagerThrows() {
        // given: configure the mock StatusManager to throw
        doThrow(new IllegalStateException("StatusManager failure")).when(mockStatusManager).add(any(WarnStatus.class));
        String warningMessage = "Trigger exception";
        // when / then
        IllegalStateException thrown = assertThrows(IllegalStateException.class, () -> contextAwareImpl.addWarn(warningMessage), "addWarn should propagate RuntimeException from StatusManager.add");
        assertEquals("StatusManager failure", thrown.getMessage());
    }
}
