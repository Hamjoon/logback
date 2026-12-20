import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.*;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import java.io.IOException;
import java.util.List;
import ch.qos.logback.core.status.Status;
import ch.qos.logback.core.status.ErrorStatus;

@ExtendWith(MockitoExtension.class)
class ContextAwareImpl_addError_2_Test {

    @Mock
//     Context mockContext;

    @Mock
//     StatusManager mockStatusManager;

    // a simple, non‑null origin object – it can be anything
    private final Object origin = new Object();

    // system under test
//     private ContextAwareImpl contextAwareImpl;

//     class CustomOriginContextAware extends ContextAwareImpl {

//         CustomOriginContextAware(Context ctx) {
            super(ctx, null);
        }

//         @Override
//         protected Object getOrigin() {
//             return customOrigin;
//         }
    }

//     class CustomOriginContextAware extends ContextAwareImpl {

        CustomOriginContextAware(Context ctx) {
            super(ctx, null);
        }

        @Override
        protected Object getOrigin() {
            return customOrigin;
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // By default the mock context returns a mock status manager
        when(mockContext.getStatusManager()).thenReturn(mockStatusManager);
        // Create the instance under test with a non‑null origin
//         contextAwareImpl = new ContextAwareImpl(mockContext, origin);
    }

    @AfterEach
    void teardownAfterEach() {
        // Reset mocks to avoid cross‑test interference
        reset(mockContext, mockStatusManager);
    }

    @Test
    void addError_shouldCreateErrorStatusWithCorrectMessageOriginAndThrowable_andAddItToStatusManager() {
        // given
        String expectedMessage = "Something went wrong";
        Throwable expectedThrowable = new IllegalArgumentException("bad argument");
        // when
        contextAwareImpl.addError(expectedMessage, expectedThrowable);
        // then
        ArgumentCaptor<Status> statusCaptor = ArgumentCaptor.forClass(Status.class);
        verify(mockStatusManager, times(1)).add(statusCaptor.capture());
        Status capturedStatus = statusCaptor.getValue();
        assertTrue(capturedStatus instanceof ErrorStatus, "Captured status should be an ErrorStatus");
        ErrorStatus errorStatus = (ErrorStatus) capturedStatus;
        assertEquals(expectedMessage, errorStatus.getMessage(), "ErrorStatus message mismatch");
        assertEquals(origin, errorStatus.getOrigin(), "ErrorStatus origin mismatch");
        assertEquals(expectedThrowable, errorStatus.getThrowable(), "ErrorStatus throwable mismatch");
    }

    /**
     * Message is null while throwable is present.
     */
    @Test
    void addError_nullMessage_nonNullThrowable() {
        // given
        String msg = null;
        Throwable ex = new NullPointerException("null pointer");
        // when
        contextAwareImpl.addError(msg, ex);
        // then
        ArgumentCaptor<Status> captor = ArgumentCaptor.forClass(Status.class);
        verify(mockStatusManager).add(captor.capture());
        ErrorStatus status = (ErrorStatus) captor.getValue();
        assertNull(status.getMessage(), "Message should be null");
        assertEquals(ex, status.getThrowable());
        assertEquals(origin, status.getOrigin());
    }

    /**
     * Throwable is null while message is present.
     */
    @Test
    void addError_nonNullMessage_nullThrowable() {
        // given
        String msg = "Just a message";
        Throwable ex = null;
        // when
        contextAwareImpl.addError(msg, ex);
        // then
        ArgumentCaptor<Status> captor = ArgumentCaptor.forClass(Status.class);
        verify(mockStatusManager).add(captor.capture());
        ErrorStatus status = (ErrorStatus) captor.getValue();
        assertEquals(msg, status.getMessage());
        assertNull(status.getThrowable(), "Throwable should be null");
        assertEquals(origin, status.getOrigin());
    }

    /**
     * Both parameters are null.
     */
    @Test
    void addError_nullMessage_nullThrowable() {
        // given
        String msg = null;
        Throwable ex = null;
        // when
        contextAwareImpl.addError(msg, ex);
        // then
        ArgumentCaptor<Status> captor = ArgumentCaptor.forClass(Status.class);
        verify(mockStatusManager).add(captor.capture());
        ErrorStatus status = (ErrorStatus) captor.getValue();
        assertNull(status.getMessage());
        assertNull(status.getThrowable());
        assertEquals(origin, status.getOrigin());
    }

    /**
     * Origin is explicitly set to null (via constructor) – the created
     * ErrorStatus must contain a null origin.
     */
//     @Test
//     void addError_originIsNull() {
//         // given – create a ContextAwareImpl with a null origin
//         ContextAwareImpl implWithNullOrigin = new ContextAwareImpl(mockContext, null);
//         String msg = "Origin is null test";
//         Throwable ex = new RuntimeException("runtime");
//         // when
//         implWithNullOrigin.addError(msg, ex);
//         // then
//         ArgumentCaptor<Status> captor = ArgumentCaptor.forClass(Status.class);
//         verify(mockStatusManager).add(captor.capture());
//         ErrorStatus status = (ErrorStatus) captor.getValue();
//         assertEquals(msg, status.getMessage());
//         assertEquals(ex, status.getThrowable());
//         assertNull(status.getOrigin(), "Origin should be null");
//     }

    /**
     * Context's StatusManager is null – addError should silently return
     * without throwing NPE and without invoking add().
     */
    @Test
    void addError_noStatusManager() {
        // given – make the context return null for getStatusManager()
        when(mockContext.getStatusManager()).thenReturn(null);
        String msg = "No status manager";
        Throwable ex = new Exception("no manager");
        // when – should not throw
        assertDoesNotThrow(() -> contextAwareImpl.addError(msg, ex));
        // then – verify that add() was never called
        verifyNoInteractions(mockStatusManager);
    }

    /**
     * Empty string message with a non‑null throwable.
     */
    @Test
    void addError_emptyMessage_nonNullThrowable() {
        // given
        String msg = "";
        Throwable ex = new IllegalStateException("illegal state");
        // when
        contextAwareImpl.addError(msg, ex);
        // then
        ArgumentCaptor<Status> captor = ArgumentCaptor.forClass(Status.class);
        verify(mockStatusManager).add(captor.capture());
        ErrorStatus status = (ErrorStatus) captor.getValue();
        assertEquals("", status.getMessage());
        assertEquals(ex, status.getThrowable());
        assertEquals(origin, status.getOrigin());
    }

    /**
     * Message containing control characters (newline, tab) with a null throwable.
     */
    @Test
    void addError_messageWithControlChars_nullThrowable() {
        // given
        String msg = "Line1\nLine2\tTabbed";
        Throwable ex = null;
        // when
        contextAwareImpl.addError(msg, ex);
        // then
        ArgumentCaptor<Status> captor = ArgumentCaptor.forClass(Status.class);
        verify(mockStatusManager).add(captor.capture());
        ErrorStatus status = (ErrorStatus) captor.getValue();
        assertEquals(msg, status.getMessage());
        assertNull(status.getThrowable());
        assertEquals(origin, status.getOrigin());
    }

    /**
     * Using a checked exception (IOException) as the throwable.
     */
    @Test
    void addError_checkedException() {
        // given
        String msg = "IO failure";
        Throwable ex = new IOException("disk error");
        // when
        contextAwareImpl.addError(msg, ex);
        // then
        ArgumentCaptor<Status> captor = ArgumentCaptor.forClass(Status.class);
        verify(mockStatusManager).add(captor.capture());
        ErrorStatus status = (ErrorStatus) captor.getValue();
        assertEquals(msg, status.getMessage());
        assertEquals(ex, status.getThrowable());
        assertEquals(origin, status.getOrigin());
    }

    /**
     * Subclass overrides getOrigin() to return a custom object.
     */
//     @Test
//     void addError_customOriginViaSubclass() {
//         // given – custom origin object
//         StringBuilder customOrigin = new StringBuilder("origin");
//         // subclass that returns the custom origin
//         class CustomOriginContextAware extends ContextAwareImpl {
// 
//             CustomOriginContextAware(Context ctx) {
//                 super(ctx, null);
//             }
// 
//             @Override
//             protected Object getOrigin() {
//                 return customOrigin;
//             }
//         }
//         ContextAwareImpl customImpl = new CustomOriginContextAware(mockContext);
//         String msg = "Custom origin test";
//         Throwable ex = new RuntimeException("runtime");
//         // when
//         customImpl.addError(msg, ex);
//         // then
//         ArgumentCaptor<Status> captor = ArgumentCaptor.forClass(Status.class);
//         verify(mockStatusManager).add(captor.capture());
//         ErrorStatus status = (ErrorStatus) captor.getValue();
//         assertEquals(msg, status.getMessage());
//         assertEquals(ex, status.getThrowable());
//         assertEquals(customOrigin, status.getOrigin());
//     }

    /**
     * When the StatusManager throws a RuntimeException, addError should let it propagate.
     */
    @Test
    void addError_statusManagerThrowsException() {
        // given
        String msg = "Exception from manager";
        Throwable ex = new Exception("inner");
        doThrow(new RuntimeException("manager failure")).when(mockStatusManager).add(any(Status.class));
        // when / then
        RuntimeException thrown = assertThrows(RuntimeException.class, () -> contextAwareImpl.addError(msg, ex));
        assertEquals("manager failure", thrown.getMessage());
    }

    /**
     * Invoke addError twice and verify that two ErrorStatus objects are added in order.
     */
    @Test
    void addError_twoSequentialCalls_preservesOrder() {
        // given
        String msg1 = "First call";
        Throwable ex1 = new IllegalArgumentException("first");
        String msg2 = "Second call";
        Throwable ex2 = new IllegalArgumentException("second");
        // when
        contextAwareImpl.addError(msg1, ex1);
        contextAwareImpl.addError(msg2, ex2);
        // then
        ArgumentCaptor<Status> captor = ArgumentCaptor.forClass(Status.class);
        verify(mockStatusManager, times(2)).add(captor.capture());
        List<Status> captured = captor.getAllValues();
        assertEquals(2, captured.size());
        ErrorStatus first = (ErrorStatus) captured.get(0);
        ErrorStatus second = (ErrorStatus) captured.get(1);
        assertEquals(msg1, first.getMessage());
        assertEquals(ex1, first.getThrowable());
        assertEquals(msg2, second.getMessage());
        assertEquals(ex2, second.getThrowable());
        // both must have the same origin
        assertEquals(origin, first.getOrigin());
        assertEquals(origin, second.getOrigin());
    }
}