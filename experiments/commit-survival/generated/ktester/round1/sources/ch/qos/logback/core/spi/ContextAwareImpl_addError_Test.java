import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;
import java.util.stream.Stream;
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

@ExtendWith(MockitoExtension.class)
class ContextAwareImpl_addError_Test {

    // ----- Mocks & test subject ------------------------------------------------
    @Mock
//     Context mockContext;

    @Mock
//     StatusManager mockStatusManager;

    // a simple origin object – could be any non‑null reference
    private final Object origin = new Object();

//     ContextAwareImpl contextAware;

    /**
     * a simple non‑null origin object used in most tests
     */
    private final Object defaultOrigin = new Object();

    class CustomOrigin {
    }

    @BeforeEach
    void setupBeforeEach() {
        // Wire the mock Context to return the mock StatusManager
        when(mockContext.getStatusManager()).thenReturn(mockStatusManager);
        // Create the class under test with the (shared) origin
//         contextAware = new ContextAwareImpl(mockContext, defaultOrigin);
    }

    @AfterEach
    void teardownAfterEach() {
        // Reset interactions so each test starts with a clean slate
        clearInvocations(mockContext, mockStatusManager);
    }

    /**
     * Creates a {@link ContextAwareImpl} (or a subclass) with a custom origin.
     */
//     private ContextAwareImpl createWithOrigin(Object origin) {
//         return new ContextAwareImpl(mockContext, origin);
//     }

    /**
     * Creates a {@link ContextAwareImpl} that overrides {@code getOrigin()} to throw the supplied exception.
     */
//     private ContextAwareImpl createWithFaultyOrigin(RuntimeException ex) {
//         return new ContextAwareImpl(mockContext, defaultOrigin) {
// 
//             @Override
//             protected Object getOrigin() {
//                 throw ex;
//             }
//         };
//     }

    /**
     * Creates a {@link ContextAwareImpl} that overrides {@code addStatus(Status)} to throw the supplied exception.
     */
//     private ContextAwareImpl createWithFaultyAddStatus(RuntimeException ex) {
//         return new ContextAwareImpl(mockContext, defaultOrigin) {
// 
//             @Override
//             public void addStatus(Status status) {
//                 throw ex;
//             }
//         };
//     }

    private static Stream<Arguments> messageVariations() {
        String longString = "a".repeat(10_000);
        return Stream.of(Arguments.of(""), Arguments.of("   "), Arguments.of("Line1\nLine2\tTabbed"), Arguments.of("Unicode test – 測試 🚀"), Arguments.of(longString));
    }

//     @Test
//     void addError_ShouldCreateErrorStatusAndAddItToStatusManager() {
//         // given
//         String errorMessage = "something went wrong";
//         // when
//         contextAware.addError(errorMessage);
//         // then
//         ArgumentCaptor<Status> statusCaptor = ArgumentCaptor.forClass(Status.class);
//         verify(mockStatusManager, times(1)).add(statusCaptor.capture());
//         Status capturedStatus = statusCaptor.getValue();
//         assertTrue(capturedStatus instanceof ErrorStatus, "The status added to the manager should be an ErrorStatus");
//         // verify the content of the ErrorStatus
//         assertEquals(errorMessage, capturedStatus.getMessage(), "ErrorStatus message must match the supplied message");
//         assertEquals(origin, capturedStatus.getOrigin(), "ErrorStatus origin must be the same object passed to the constructor");
//     }

//     @Test
//     void addError_NullMessage_ShouldWrapInErrorStatusWithNullMessage() {
//         contextAware.addError(null);
//         ArgumentCaptor<Status> captor = ArgumentCaptor.forClass(Status.class);
//         verify(mockStatusManager).add(captor.capture());
//         Status status = captor.getValue();
//         assertTrue(status instanceof ErrorStatus);
//         assertNull(status.getMessage(), "Message should be null when input is null");
//         assertEquals(defaultOrigin, status.getOrigin());
//     }

//     @Test
//     void addError_NullOrigin_ShouldCreateErrorStatusWithNullOrigin() {
//         // Override getOrigin() to return null
//         ContextAwareImpl impl = new ContextAwareImpl(mockContext, defaultOrigin) {
// 
//             @Override
//             protected Object getOrigin() {
//                 return null;
//             }
//         };
//         impl.addError("Missing origin");
//         ArgumentCaptor<Status> captor = ArgumentCaptor.forClass(Status.class);
//         verify(mockStatusManager).add(captor.capture());
//         Status status = captor.getValue();
//         assertTrue(status instanceof ErrorStatus);
//         assertEquals("Missing origin", status.getMessage());
//         assertNull(status.getOrigin(), "Origin should be null as overridden");
//     }

//     @Test
//     void addError_EmptyMessage_ShouldForwardWithoutException() {
//         assertDoesNotThrow(() -> contextAware.addError("Empty message"));
//         // Verify forwarding
//         ArgumentCaptor<Status> captor = ArgumentCaptor.forClass(Status.class);
//         verify(mockStatusManager).add(captor.capture());
//         assertEquals("Empty message", captor.getValue().getMessage());
//     }

//     @ParameterizedTest(name = "[{index}] msg=''{0}''")
//     @MethodSource("messageVariations")
//     void addError_MessageVariations_ShouldForwardExactMessage(String message) {
//         contextAware.addError(message);
//         ArgumentCaptor<Status> captor = ArgumentCaptor.forClass(Status.class);
//         verify(mockStatusManager).add(captor.capture());
//         Status status = captor.getValue();
//         assertEquals(message, status.getMessage(), "The ErrorStatus must contain the exact message supplied");
//         assertEquals(defaultOrigin, status.getOrigin(), "Origin must be the default non‑null object");
//     }

//     @Test
//     void addError_CustomOriginObject_ShouldBeStoredUnchanged() {
//         // custom POJO as origin
//         CustomOrigin customOrigin = new CustomOrigin();
//         ContextAwareImpl impl = new ContextAwareImpl(mockContext, customOrigin);
//         impl.addError("Origin is a custom object");
//         ArgumentCaptor<Status> captor = ArgumentCaptor.forClass(Status.class);
//         verify(mockStatusManager).add(captor.capture());
//         Status status = captor.getValue();
//         assertEquals(customOrigin, status.getOrigin(), "The origin stored in ErrorStatus must be the custom POJO instance");
//     }

//     @Test
//     void addError_MockedOrigin_ShouldPassExactMockReference() {
//         Object mockOrigin = mock(Object.class);
//         ContextAwareImpl impl = new ContextAwareImpl(mockContext, mockOrigin);
//         impl.addError("Origin is a mock");
//         ArgumentCaptor<Status> captor = ArgumentCaptor.forClass(Status.class);
//         verify(mockStatusManager).add(captor.capture());
//         assertSame(mockOrigin, captor.getValue().getOrigin(), "The origin must be the exact mock object supplied");
//     }

//     @Test
//     void addError_NullContextNonNullOrigin_ShouldNotThrow() {
//         // Context is null – constructor permits it for this test
//         ContextAwareImpl impl = new ContextAwareImpl(null, defaultOrigin);
//         // Spy to verify addStatus is still invoked
//         ContextAwareImpl spy = spy(impl);
//         spy.addError("Null context, non‑null origin");
//         verify(spy, times(1)).addStatus(any(ErrorStatus.class));
//     }

//     @Test
//     void addError_NoStatusManager_ShouldNotThrowEvenIfManagerIsNull() {
//         // Context returns null for getStatusManager()
//         when(mockContext.getStatusManager()).thenReturn(null);
//         // Use a spy to verify that addStatus is still called (the internal manager is absent)
//         ContextAwareImpl spy = spy(new ContextAwareImpl(mockContext, defaultOrigin));
//         assertDoesNotThrow(() -> spy.addError("No StatusManager"));
//         verify(spy, times(1)).addStatus(any(ErrorStatus.class));
//     }

//     @Test
//     void addError_GetOriginThrowsNullPointerException_ShouldPropagate() {
//         RuntimeException npe = new NullPointerException("origin NPE");
//         ContextAwareImpl impl = createWithFaultyOrigin(npe);
//         assertThrows(NullPointerException.class, () -> impl.addError("any message"));
//     }

//     @Test
//     void addError_GetOriginThrowsIllegalStateException_WithNullMessage_ShouldPropagate() {
//         RuntimeException ise = new IllegalStateException("origin ISE");
//         ContextAwareImpl impl = createWithFaultyOrigin(ise);
//         assertThrows(IllegalStateException.class, () -> impl.addError(null));
//     }

//     @Test
//     void addError_AddStatusThrowsIllegalStateException_ShouldPropagate() {
//         RuntimeException ise = new IllegalStateException("addStatus ISE");
//         ContextAwareImpl impl = createWithFaultyAddStatus(ise);
//         assertThrows(IllegalStateException.class, () -> impl.addError("trigger exception"));
//     }

//     @Test
//     void addError_AddStatusThrowsRuntimeException_ForEmptyMessage_ShouldPropagate() {
//         RuntimeException rte = new RuntimeException("generic failure");
//         ContextAwareImpl impl = createWithFaultyAddStatus(rte);
//         assertThrows(RuntimeException.class, () -> impl.addError(""));
//     }
}