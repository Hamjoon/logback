package ch.qos.logback.core.joran.event;

import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.status.InfoStatus;
import ch.qos.logback.core.status.Status;
import org.junit.jupiter.api.*;
import java.util.List;
import static org.junit.jupiter.api.Assertions.*;
import ch.qos.logback.core.status.ErrorStatus;
import ch.qos.logback.core.spi.ContextAwareImpl;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.*;
import org.mockito.junit.jupiter.MockitoExtension;
import java.lang.reflect.Field;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class SaxEventRecorder_addStatus_Test {

    private ContextBase context;

    private SaxEventRecorder recorder;

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh Context for each test so that status lists do not interfere
        context = new ContextBase();
        recorder = new SaxEventRecorder(context);
    }

    @AfterEach
    void teardownAfterEach() {
        // Clear the status list to avoid side‑effects between tests
        context.getStatusManager().clear();
    }

    /**
     * Helper to replace the final {@code contextAwareImpl} field via reflection.
     */
    private void setContextAwareImpl(SaxEventRecorder target, ContextAwareImpl impl) throws Exception {
        Field f = SaxEventRecorder.class.getDeclaredField("contextAwareImpl");
        f.setAccessible(true);
        // remove final modifier if present (Java 12+ does not require this for reflection)
        f.set(target, impl);
    }

    @Test
    void addStatus_ForwardsStatusToContext() {
        // given – a status instance
        InfoStatus infoStatus = new InfoStatus("test message", this);
        // when – the recorder adds the status
        recorder.addStatus(infoStatus);
        // then – the status should be stored in the context's StatusManager
        List<Status> statusList = context.getStatusManager().getCopyOfStatusList();
        assertEquals(1, statusList.size(), "Exactly one status should have been recorded");
        assertSame(infoStatus, statusList.get(0), "The recorded status should be the same instance that was added");
        assertEquals(Status.INFO, statusList.get(0).getLevel(), "The recorded status level should be INFO");
    }

    @Test
    @DisplayName("addStatus forwards a normal ErrorStatus to Context and stores it")
    void addStatus_normalErrorStatus_isRecordedInContext() {
        // given
        ErrorStatus errorStatus = new ErrorStatus("normal status", recorder);
        // when
        recorder.addStatus(errorStatus);
        // then
        List<Status> statusList = context.getStatusManager().getCopyOfStatusList();
        assertEquals(1, statusList.size(), "Exactly one status should be recorded");
        assertSame(errorStatus, statusList.get(0), "The recorded status must be the same instance");
        assertEquals(Status.ERROR, statusList.get(0).getLevel(), "The recorded status level should be ERROR");
    }

    @Test
    @DisplayName("addStatus with null forwards null to ContextAwareImpl without throwing")
    void addStatus_nullStatus_isForwardedWithoutException(@Mock ContextAwareImpl mockImpl) throws Exception {
        // replace the real impl with a mock
        setContextAwareImpl(recorder, mockImpl);
        // when
        recorder.addStatus(null);
        // then – verify that the mock received exactly one call with null
        verify(mockImpl, times(1)).addStatus(isNull());
    }

    @Test
    @DisplayName("addStatus called multiple times preserves order in Context")
    void addStatus_multipleCalls_preserveOrder() {
        // given
        ErrorStatus first = new ErrorStatus("first", recorder);
        ErrorStatus second = new ErrorStatus("second", recorder);
        // when
        recorder.addStatus(first);
        recorder.addStatus(second);
        // then
        List<Status> statusList = context.getStatusManager().getCopyOfStatusList();
        assertEquals(2, statusList.size(), "Two statuses should be recorded");
        assertSame(first, statusList.get(0), "First status should be first in the list");
        assertSame(second, statusList.get(1), "Second status should be second in the list");
    }

    @Test
    @DisplayName("addStatus forwards a mocked Status instance to ContextAwareImpl")
    void addStatus_mockStatus_isForwarded(@Mock ContextAwareImpl mockImpl, @Mock Status mockStatus) throws Exception {
        // inject the mock impl
        setContextAwareImpl(recorder, mockImpl);
        // when
        recorder.addStatus(mockStatus);
        // then
        verify(mockImpl, times(1)).addStatus(same(mockStatus));
    }

    @Test
    @DisplayName("addStatus throws NullPointerException when internal ContextAwareImpl is null")
    void addStatus_nullContextAwareImpl_throwsNPE() throws Exception {
        // set the internal field to null via reflection
        setContextAwareImpl(recorder, null);
        // when / then
        assertThrows(NullPointerException.class, () -> recorder.addStatus(new ErrorStatus("any", recorder)), "Calling addStatus with a null internal ContextAwareImpl should throw NPE");
    }

    @Test
    @DisplayName("addStatus propagates IllegalArgumentException from ContextAwareImpl")
    void addStatus_contextAwareImplThrowsIllegalArgumentException_propagates(@Mock ContextAwareImpl mockImpl) throws Exception {
        // configure mock to throw
        doThrow(new IllegalArgumentException("illegal argument")).when(mockImpl).addStatus(any());
        // inject mock
        setContextAwareImpl(recorder, mockImpl);
        // when / then
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> recorder.addStatus(new ErrorStatus("illegal", recorder)));
        assertEquals("illegal argument", ex.getMessage());
    }

    @Test
    @DisplayName("addStatus propagates RuntimeException (e.g., NullPointerException) from ContextAwareImpl")
    void addStatus_contextAwareImplThrowsRuntimeException_propagates(@Mock ContextAwareImpl mockImpl) throws Exception {
        // configure mock to throw a RuntimeException
        doThrow(new NullPointerException("runtime NPE")).when(mockImpl).addStatus(any());
        // inject mock
        setContextAwareImpl(recorder, mockImpl);
        // when / then
        NullPointerException ex = assertThrows(NullPointerException.class, () -> recorder.addStatus(new ErrorStatus("runtime", recorder)));
        assertEquals("runtime NPE", ex.getMessage());
    }
}
