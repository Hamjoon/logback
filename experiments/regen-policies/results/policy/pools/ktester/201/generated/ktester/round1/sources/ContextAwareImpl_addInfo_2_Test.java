package ch.qos.logback.core.spi;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.status.InfoStatus;
import ch.qos.logback.core.status.Status;
import ch.qos.logback.core.status.StatusManager;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.*;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.stream.Stream;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class ContextAwareImpl_addInfo_2_Test {

    // Mocks and test subject
    @Mock
    Context mockContext;

    @Mock
    StatusManager mockStatusManager;

    // The object that will act as the origin for the ContextAwareImpl instance
    private Object origin;

    // Instance under test
    private ContextAwareImpl contextAwareImpl;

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

    @BeforeEach
    void setupBeforeEach() {
        // Initialise the origin – it can be any object; a simple String works fine
        origin = "test-origin";
        // Configure the mock context to return the mock status manager
        when(mockContext.getStatusManager()).thenReturn(mockStatusManager);
        // Create the class under test with the mocked Context and the origin
        contextAwareImpl = new ContextAwareImpl(mockContext, origin);
    }

    @AfterEach
    void teardownAfterEach() {
        // Reset mocks after each test to avoid cross‑test interference
        reset(mockContext, mockStatusManager);
    }

    /**
     * Supplies the normal‑case scenarios described in the JSON.
     */
//     private static Stream<NormalCase> normalCasesProvider() {
//         return Stream.of(new NormalCase("Standard case: non‑null message and non‑null throwable", "Normal operation completed", new IllegalArgumentException("invalid argument")), new NormalCase("Message without exception (null throwable)", "Message without exception", null), new NormalCase("Null message, non‑null throwable", null, new NullPointerException("null pointer")), new NormalCase("Both message and throwable are null", null, null), new NormalCase("Very long message (1000+ chars)", "Very long message " + "x".repeat(1000), new RuntimeException("big error")));
//     }

    @Test
    void addInfo_ShouldCreateInfoStatusAndAddItToStatusManager() {
        // given
        String message = "sample info message";
        RuntimeException throwable = new RuntimeException("sample cause");
        // when
        contextAwareImpl.addInfo(message, throwable);
        // then
        ArgumentCaptor<Status> statusCaptor = ArgumentCaptor.forClass(Status.class);
        verify(mockStatusManager, times(1)).add(statusCaptor.capture());
        Status capturedStatus = statusCaptor.getValue();
        assertTrue(capturedStatus instanceof InfoStatus, "The status added to the StatusManager should be an InfoStatus");
        InfoStatus infoStatus = (InfoStatus) capturedStatus;
        assertEquals(message, infoStatus.getMessage(), "InfoStatus should contain the original message");
        assertEquals(origin, infoStatus.getOrigin(), "InfoStatus should contain the same origin object passed to ContextAwareImpl");
        assertEquals(throwable, infoStatus.getThrowable(), "InfoStatus should contain the original throwable");
    }

//     @ParameterizedTest(name = "[{index}] {0}")
//     @MethodSource("normalCasesProvider")
//     void addInfo_NormalCases_ShouldCreateInfoStatusAndAddItToStatusManager(NormalCase tc) {
//         // ------------------------------------------------------------- //
//         // given
//         // ------------------------------------------------------------- //
//         String message = tc.msg();
//         Throwable throwable = tc.ex();
//         // ------------------------------------------------------------- //
//         // when
//         // ------------------------------------------------------------- //
//         contextAwareImpl.addInfo(message, throwable);
//         // ------------------------------------------------------------- //
//         // then – capture the Status that was handed to the StatusManager
//         // ------------------------------------------------------------- //
//         ArgumentCaptor<Status> statusCaptor = ArgumentCaptor.forClass(Status.class);
//         verify(mockStatusManager, times(1)).add(statusCaptor.capture());
//         Status captured = statusCaptor.getValue();
//         assertTrue(captured instanceof InfoStatus, "The status added to the StatusManager should be an InfoStatus");
//         InfoStatus info = (InfoStatus) captured;
//         assertEquals(message, info.getMessage(), "InfoStatus should contain the original message");
//         assertEquals(origin, info.getOrigin(), "InfoStatus should contain the origin supplied at construction");
//         assertEquals(throwable, info.getThrowable(), "InfoStatus should contain the original throwable (may be null)");
//     }

    @Test
    void addInfo_WithNullContext_ShouldNotThrowAndStillAddStatus() {
        // given – construct instance with a null Context
        ContextAwareImpl implWithNullContext = new ContextAwareImpl(null, origin);
        // When the context is null, addInfo should still create a status
        // but because there is no StatusManager the call to addStatus is a no‑op.
        // The test simply verifies that no exception propagates.
        assertDoesNotThrow(() -> implWithNullContext.addInfo("Message with null context", new IllegalStateException("state error")));
    }

    @Test
    void addInfo_WithNullOrigin_ShouldCreateInfoStatusHavingNullOrigin() {
        // given – origin is explicitly set to null
        ContextAwareImpl implWithNullOrigin = new ContextAwareImpl(mockContext, null);
        // When
        implWithNullOrigin.addInfo("Message with null origin", new Exception("generic"));
        // Then – capture the status and verify that origin is null
        ArgumentCaptor<Status> captor = ArgumentCaptor.forClass(Status.class);
        verify(mockStatusManager, times(1)).add(captor.capture());
        Status captured = captor.getValue();
        assertTrue(captured instanceof InfoStatus);
        InfoStatus info = (InfoStatus) captured;
        assertNull(info.getOrigin(), "InfoStatus origin should be null when ContextAwareImpl was constructed with a null origin");
    }

    @Test
    void addInfo_WhenStatusManagerIsNull_ShouldThrowNullPointerException() {
        // given – context returns null for getStatusManager()
        when(mockContext.getStatusManager()).thenReturn(null);
        ContextAwareImpl impl = new ContextAwareImpl(mockContext, origin);
        // when / then
        assertThrows(NullPointerException.class, () -> impl.addInfo("Test message when status manager is null", new RuntimeException("dummy")), "Expected NPE because the internal StatusManager is null");
    }

    @Test
    void addInfo_WithNullThrowableAndNullStatusManager_ShouldThrowNullPointerException() {
        // given – status manager missing
        when(mockContext.getStatusManager()).thenReturn(null);
        ContextAwareImpl impl = new ContextAwareImpl(mockContext, origin);
        // when / then
        assertThrows(NullPointerException.class, () -> impl.addInfo("Any message", null), "Expected NPE even when throwable is null because StatusManager is missing");
    }

    @Test
    void addInfo_WhenGetOriginThrows_ShouldPropagateIllegalStateException() {
        // given – instance whose getOrigin() throws
        BrokenOriginContextAwareImpl broken = new BrokenOriginContextAwareImpl(mockContext, origin);
        // Ensure the context still provides a status manager (not relevant for this test)
        when(mockContext.getStatusManager()).thenReturn(mockStatusManager);
        // when / then
        IllegalStateException ex = assertThrows(IllegalStateException.class, () -> broken.addInfo("Message triggering origin failure", new IllegalArgumentException("bad arg")), "The IllegalStateException from getOrigin() should propagate");
        assertEquals("origin failure", ex.getMessage());
    }
}