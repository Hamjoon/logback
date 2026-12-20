package ch.qos.logback.core.spi;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.status.StatusManager;
import ch.qos.logback.core.status.ErrorStatus;
import ch.qos.logback.core.status.Status;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ContextAwareImpl_addError_2_Test {

    // Mocks for external collaborators
    @Mock
    Context mockContext;

    @Mock
    StatusManager mockStatusManager;

    // System under test
    ContextAwareImpl contextAwareImpl;

    // an arbitrary origin object – could be any non‑null reference
    private final Object origin = new Object();

    // a reusable non‑null origin object (same instance as `origin`)
    private final Object defaultOrigin = origin;

    // -----------------------------------------------------------------
    private static class OriginFailingContextAwareImpl extends ContextAwareImpl {

        OriginFailingContextAwareImpl(Context ctx, Object origin) {
            super(ctx, origin);
        }

        @Override
        protected Object getOrigin() {
            throw new RuntimeException("origin NPE");
        }
    }

    // -----------------------------------------------------------------
    private static class CustomException extends RuntimeException {
        CustomException(String msg) {
            super(msg);
        }
    }

    private static class AddStatusFailingContextAwareImpl extends ContextAwareImpl {

        AddStatusFailingContextAwareImpl(Context ctx, Object origin) {
            super(ctx, origin);
        }

        @Override
        public void addStatus(Status status) {
            throw new CustomException("addStatus broken");
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // Stub the context to return the mocked StatusManager
        when(mockContext.getStatusManager()).thenReturn(mockStatusManager);
        // Create the SUT with the mocked Context and a concrete origin
        contextAwareImpl = new ContextAwareImpl(mockContext, origin);
    }

    @AfterEach
    void teardownAfterEach() {
        // Reset interactions after each test to keep them isolated
        reset(mockContext, mockStatusManager);
    }

    // -----------------------------------------------------------------
    private static Stream<Arguments> normalAndNullMessageProvider() {
        return Stream.of(
                Arguments.of("Database connection failed", new RuntimeException("timeout")),
                Arguments.of(null, new IllegalArgumentException("invalid arg")),
                Arguments.of(null, null),
                Arguments.of("Configuration missing", null),
                Arguments.of("", new IllegalStateException("empty")),
                Arguments.of("Ошибка 🚀 – 測試 – \n \t", new RuntimeException("unicode")),
                Arguments.of("Serious error", new AssertionError("assertion failed"))
        );
    }

    @Test
    void addError_withMessageAndThrowable_addsErrorStatusToStatusManager() {
        // given
        String expectedMessage = "Something went wrong";
        Throwable expectedThrowable = new IllegalStateException("boom");
        // when
        contextAwareImpl.addError(expectedMessage, expectedThrowable);
        // then
        ArgumentCaptor<Status> statusCaptor = ArgumentCaptor.forClass(Status.class);
        verify(mockStatusManager, times(1)).add(statusCaptor.capture());
        Status capturedStatus = statusCaptor.getValue();
        assertTrue(capturedStatus instanceof ErrorStatus, "Captured status should be an instance of ErrorStatus");
        ErrorStatus errorStatus = (ErrorStatus) capturedStatus;
        assertEquals(expectedMessage, errorStatus.getMessage(), "ErrorStatus message should match the one supplied");
        assertEquals(expectedThrowable, errorStatus.getThrowable(), "ErrorStatus throwable should be the same instance supplied");
        assertEquals(origin, errorStatus.getOrigin(), "ErrorStatus origin should be the origin supplied to ContextAwareImpl");
    }

    @ParameterizedTest(name = "[{index}] msg=''{0}'' ex=''{1}''")
    @MethodSource("normalAndNullMessageProvider")
    void addError_variousInputs_forwardedToStatusManager(String msg, Throwable ex) {
        // Act
        contextAwareImpl.addError(msg, ex);
        // Assert – one status added, of type ErrorStatus, with the supplied data
        ArgumentCaptor<Status> captor = ArgumentCaptor.forClass(Status.class);
        verify(mockStatusManager, times(1)).add(captor.capture());
        Status status = captor.getValue();
        assertTrue(status instanceof ErrorStatus, "Status should be an instance of ErrorStatus");
        ErrorStatus errorStatus = (ErrorStatus) status;
        assertEquals(msg, errorStatus.getMessage(), "ErrorStatus message must match the supplied message");
        assertSame(ex, errorStatus.getThrowable(), "ErrorStatus throwable must be the exact instance supplied");
        assertEquals(defaultOrigin, errorStatus.getOrigin(), "ErrorStatus origin must be the origin supplied to the SUT");
    }

    // -----------------------------------------------------------------
    @Test
    void addError_withoutContext_doesNotThrow_andDoesNotInteractWithStatusManager() {
        // Arrange – construct SUT with a null context
        contextAwareImpl = new ContextAwareImpl(null, defaultOrigin);
        // Act & Assert – should not throw
        assertDoesNotThrow(() -> contextAwareImpl.addError("Orphan error", new IllegalStateException()));
        // No interaction with any mock because there is no context
        verifyNoInteractions(mockContext, mockStatusManager);
    }

    // -----------------------------------------------------------------
    @Test
    void addError_customOrigin_isPropagatedToErrorStatus() {
        Object customOrigin = new Object();
        contextAwareImpl = new ContextAwareImpl(mockContext, customOrigin);
        contextAwareImpl.addError("Custom origin test", new Exception());
        ArgumentCaptor<Status> captor = ArgumentCaptor.forClass(Status.class);
        verify(mockStatusManager).add(captor.capture());
        ErrorStatus status = (ErrorStatus) captor.getValue();
        assertSame(customOrigin, status.getOrigin(),
                "The origin stored in ErrorStatus must be the custom origin supplied at construction");
    }

    // -----------------------------------------------------------------
    @Test
    void addError_nullOrigin_isAcceptedWhenContextPresent() {
        contextAwareImpl = new ContextAwareImpl(mockContext, null);
        contextAwareImpl.addError("Origin-less error", new NullPointerException());
        ArgumentCaptor<Status> captor = ArgumentCaptor.forClass(Status.class);
        verify(mockStatusManager).add(captor.capture());
        ErrorStatus status = (ErrorStatus) captor.getValue();
        assertNull(status.getOrigin(),
                "When the SUT is constructed with a null origin, the ErrorStatus origin must be null");
    }

    // -----------------------------------------------------------------
    @Test
    void addError_statusManagerNull_throwsNullPointerException() {
        // Arrange – context returns null for getStatusManager()
        when(mockContext.getStatusManager()).thenReturn(null);
        contextAwareImpl = new ContextAwareImpl(mockContext, defaultOrigin);
        // Act & Assert
        assertThrows(NullPointerException.class,
                () -> contextAwareImpl.addError("Missing manager", new RuntimeException("no manager")));
    }

    // -----------------------------------------------------------------
    @Test
    void addError_statusManagerThrowsUnchecked_exceptionPropagates() {
        // Arrange – make mockStatusManager.add(...) throw IllegalStateException
        doThrow(new IllegalStateException("manager failure")).when(mockStatusManager).add(any(Status.class));
        // Act & Assert
        IllegalStateException thrown = assertThrows(IllegalStateException.class,
                () -> contextAwareImpl.addError("Manager failure", new IllegalArgumentException("bad arg")));
        assertEquals("manager failure", thrown.getMessage(),
                "Exception from StatusManager must be propagated unchanged");
    }

    @Test
    void addError_overriddenGetOriginThrows_exceptionPropagates() {
        ContextAwareImpl failing = new OriginFailingContextAwareImpl(mockContext, defaultOrigin);
        RuntimeException thrown = assertThrows(RuntimeException.class,
                () -> failing.addError("Origin failure", new NullPointerException("origin NPE")));
        assertEquals("origin NPE", thrown.getMessage(),
                "Exception thrown by overridden getOrigin must propagate");
    }

    @Test
    void addError_overriddenAddStatusThrows_customExceptionPropagates() {
        ContextAwareImpl failing = new AddStatusFailingContextAwareImpl(mockContext, defaultOrigin);
        CustomException thrown = assertThrows(CustomException.class,
                () -> failing.addError("addStatus failure", new IllegalStateException("addStatus broken")));
        assertEquals("addStatus broken", thrown.getMessage(),
                "Exception thrown by overridden addStatus must propagate");
    }

    // -----------------------------------------------------------------
    @Test
    void addError_multipleCalls_createDistinctStatuses() {
        // First call
        contextAwareImpl.addError("First error", new IllegalStateException("first"));
        // Second call
        contextAwareImpl.addError("Second error", new IllegalStateException("second"));
        // Capture both statuses
        ArgumentCaptor<Status> captor = ArgumentCaptor.forClass(Status.class);
        verify(mockStatusManager, times(2)).add(captor.capture());
        assertEquals(2, captor.getAllValues().size(), "Two statuses should have been added");
        ErrorStatus first = (ErrorStatus) captor.getAllValues().get(0);
        ErrorStatus second = (ErrorStatus) captor.getAllValues().get(1);
        assertEquals("First error", first.getMessage());
        assertEquals("Second error", second.getMessage());
        assertNotSame(first, second, "Each call must create a new ErrorStatus instance");
    }

    // -----------------------------------------------------------------
    @Test
    void addError_emptyMessage_isHandled() {
        contextAwareImpl.addError("", new IllegalStateException("empty"));
        ArgumentCaptor<Status> captor = ArgumentCaptor.forClass(Status.class);
        verify(mockStatusManager).add(captor.capture());
        ErrorStatus status = (ErrorStatus) captor.getValue();
        assertEquals("", status.getMessage(), "Empty string message must be preserved in ErrorStatus");
    }
}