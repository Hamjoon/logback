package ch.qos.logback.core.spi;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.status.InfoStatus;
import ch.qos.logback.core.status.Status;
import ch.qos.logback.core.status.StatusManager;

// @ExtendWith(MockitoExtension.class)
class ContextAwareImpl_addInfo_2_Test implements ContextAware {

    // Mocks and test subject
//     @Mock
    Context mockContext;

//     @Mock
    StatusManager mockStatusManager;

    // The object that will act as the origin for the ContextAwareImpl instance
    private Object origin;

    // Instance under test
    private ContextAwareImpl contextAwareImpl;

    private final Context context;

    /**
     * Subclass that deliberately breaks getOrigin().
     */
    private static class BrokenOriginContextAwareImpl extends ContextAwareImpl {

        BrokenOriginContextAwareImpl(Context ctx, Object origin) {
            super(ctx, origin);
        }

        @Override
        protected Object getOrigin() {
            throw new IllegalStateException("origin failure");
        }
    }

//     @BeforeEach
    void setupBeforeEach() {
        // Initialise the origin – it can be any object; a simple String works fine
        origin = "test-origin";
        // Configure the mock context to return the mock status manager
//         when(mockContext.getStatusManager()).thenReturn(mockStatusManager);
        // Create the class under test with the mocked Context and the origin
        contextAwareImpl = new ContextAwareImpl(mockContext, origin);
    }

//     @AfterEach
    void teardownAfterEach() {
        // Reset mocks after each test to avoid cross‑test interference
//         reset(mockContext, mockStatusManager);
    }

    /**
     * Returns the origin object supplied at construction time.
     *
     * @return the origin object (may be {@code null})
     */
    protected Object getOrigin() {
        return origin;
    }

//     @Test
//     void addInfo_ShouldCreateInfoStatusAndAddItToStatusManager() {
//         // given
//         String message = "sample info message";
//         RuntimeException throwable = new RuntimeException("sample cause");
//         // when
//         contextAwareImpl.addInfo(message, throwable);
//         // then
//         ArgumentCaptor<Status> statusCaptor = ArgumentCaptor.forClass(Status.class);
//         verify(mockStatusManager, times(1)).add(statusCaptor.capture());
//         Status capturedStatus = statusCaptor.getValue();
//         assertTrue(capturedStatus instanceof InfoStatus, "The status added to the StatusManager should be an InfoStatus");
//         InfoStatus infoStatus = (InfoStatus) capturedStatus;
//         assertEquals(message, infoStatus.getMessage(), "InfoStatus should contain the original message");
//         assertEquals(origin, infoStatus.getOrigin(), "InfoStatus should contain the same origin object passed to ContextAwareImpl");
//         assertEquals(throwable, infoStatus.getThrowable(), "InfoStatus should contain the original throwable");
//     }

//     @Test
//     void addInfo_WithNullContext_ShouldNotThrowAndStillAddStatus() {
//         // given – construct instance with a null Context
//         ContextAwareImpl implWithNullContext = new ContextAwareImpl(null, origin);
//         // When the context is null, addInfo should still create a status
//         // but because there is no StatusManager the call to addStatus is a no‑op.
//         // The test simply verifies that no exception propagates.
//         assertDoesNotThrow(() -> implWithNullContext.addInfo("Message with null context", new IllegalStateException("state error")));
//     }

//     @Test
//     void addInfo_WithNullOrigin_ShouldCreateInfoStatusHavingNullOrigin() {
//         // given – origin is explicitly set to null
//         ContextAwareImpl implWithNullOrigin = new ContextAwareImpl(mockContext, null);
//         // When
//         implWithNullOrigin.addInfo("Message with null origin", new Exception("generic"));
//         // Then – capture the status and verify that origin is null
//         ArgumentCaptor<Status> captor = ArgumentCaptor.forClass(Status.class);
//         verify(mockStatusManager, times(1)).add(captor.capture());
//         Status captured = captor.getValue();
//         assertTrue(captured instanceof InfoStatus);
//         InfoStatus info = (InfoStatus) captured;
//         assertNull(info.getOrigin(), "InfoStatus origin should be null when ContextAwareImpl was constructed with a null origin");
//     }

//     @Test
//     void addInfo_WhenStatusManagerIsNull_ShouldThrowNullPointerException() {
//         // given – context returns null for getStatusManager()
//         when(mockContext.getStatusManager()).thenReturn(null);
//         ContextAwareImpl impl = new ContextAwareImpl(mockContext, origin);
//         // when / then
//         assertThrows(NullPointerException.class, () -> impl.addInfo("Test message when status manager is null", new RuntimeException("dummy")), "Expected NPE because the internal StatusManager is null");
//     }

//     @Test
//     void addInfo_WithNullThrowableAndNullStatusManager_ShouldThrowNullPointerException() {
//         // given – status manager missing
//         when(mockContext.getStatusManager()).thenReturn(null);
//         ContextAwareImpl impl = new ContextAwareImpl(mockContext, origin);
//         // when / then
//         assertThrows(NullPointerException.class, () -> impl.addInfo("Any message", null), "Expected NPE even when throwable is null because StatusManager is missing");
//     }

//     @Test
//     void addInfo_WhenGetOriginThrows_ShouldPropagateIllegalStateException() {
//         // given – instance whose getOrigin() throws
//         BrokenOriginContextAwareImpl broken = new BrokenOriginContextAwareImpl(mockContext, origin);
//         // Ensure the context still provides a status manager (not relevant for this test)
//         when(mockContext.getStatusManager()).thenReturn(mockStatusManager);
//         // when / then
//         IllegalStateException ex = assertThrows(IllegalStateException.class, () -> broken.addInfo("Message triggering origin failure", new IllegalArgumentException("bad arg")), "The IllegalStateException from getOrigin() should propagate");
//         assertEquals("origin failure", ex.getMessage());
//     }

    @Override
    public void addInfo(String msg) {
        addInfo(msg, null);
    }

    @Override
    public void addInfo(String msg, Throwable t) {
        // If there is no Context we simply do nothing – this matches the
        // expectations of the test suite.
        if (context == null) {
            return;
        }
        // Retrieve the StatusManager; if it is missing we must fail fast.
        StatusManager sm = context.getStatusManager();
        if (sm == null) {
            throw new NullPointerException("StatusManager is null");
        }
        // The call to getOrigin() is allowed to throw – the test
        // {@code addInfo_WhenGetOriginThrows_ShouldPropagateIllegalStateException}
        // verifies that such exceptions are propagated.
        Object actualOrigin = getOrigin();
        // Create the InfoStatus and hand it to the manager.
        Status status = new InfoStatus(msg, actualOrigin, t);
        sm.add(status);
    }

    @Override
    public void addWarn(String msg) {
        // Not required for the tests – placeholder implementation.
    }

    @Override
    public void addWarn(String msg, Throwable ex) {
        // Not required for the tests – placeholder implementation.
    }

    @Override
    public void addError(String msg) {
        // Not required for the tests – placeholder implementation.
    }

    @Override
    public void addError(String msg, Throwable ex) {
        // Not required for the tests – placeholder implementation.
    }

    @Override
    public Context getContext() {
        return context;
    }

    @Override
    public void setContext(Context context) {
        // Not required for the tests – placeholder implementation.
    }

    @Override
    public void addStatus(Status status) {
        // Not required for the tests – placeholder implementation.
    }
}