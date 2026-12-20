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
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.Collections;
import java.util.stream.Stream;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class ContextAwareImpl_addInfo_2_Test {

    @Mock
    private Context mockContext;

    @Mock
    private StatusManager mockStatusManager;

    // the origin object that will be passed to the constructor
    private final Object origin = new Object();

    private ContextAwareImpl contextAwareImpl;

    @BeforeEach
    void setupBeforeEach() {
        // Context returns the mocked StatusManager
        when(mockContext.getStatusManager()).thenReturn(mockStatusManager);
        // Create the instance under test with a non‑null origin
        contextAwareImpl = new ContextAwareImpl(mockContext, origin);
    }

    @AfterEach
    void teardownAfterEach() {
        // Reset mocks to avoid cross‑test interference
        reset(mockContext, mockStatusManager);
    }

    private static Stream<Arguments> typicalUsageProvider() {
        return Stream.of(// non‑null message & non‑null throwable
        Arguments.of("Initialization complete", new IllegalStateException("illegal state")), // non‑null message & null throwable
        Arguments.of("Simple info", null));
    }

    @Test
    void testAddInfoAddsInfoStatusToStatusManager() {
        // GIVEN
        String expectedMessage = "test message";
        Throwable expectedThrowable = new IllegalArgumentException("cause");
        // WHEN
        contextAwareImpl.addInfo(expectedMessage, expectedThrowable);
        // THEN
        // Capture the Status object that was added to the StatusManager
        ArgumentCaptor<Status> statusCaptor = ArgumentCaptor.forClass(Status.class);
        verify(mockStatusManager, times(1)).add(statusCaptor.capture());
        Status capturedStatus = statusCaptor.getValue();
        assertTrue(capturedStatus instanceof InfoStatus, "The captured status should be an instance of InfoStatus");
        InfoStatus infoStatus = (InfoStatus) capturedStatus;
        assertEquals(expectedMessage, infoStatus.getMessage(), "InfoStatus should contain the supplied message");
        assertEquals(expectedThrowable, infoStatus.getThrowable(), "InfoStatus should contain the supplied throwable");
        assertEquals(origin, infoStatus.getOrigin(), "InfoStatus should contain the origin supplied to ContextAwareImpl");
    }

    /* --------------------------------------------------------------
     *  Parameterized tests for the “typical usage” group
     * -------------------------------------------------------------- */
    @ParameterizedTest(name = "[{index}] msg={0}, throwable={1}")
    @MethodSource("typicalUsageProvider")
    void testAddInfoTypicalUsage(String msg, Throwable ex) {
        // WHEN
        contextAwareImpl.addInfo(msg, ex);
        // THEN – capture the Status that was added to the manager
        ArgumentCaptor<Status> captor = ArgumentCaptor.forClass(Status.class);
        verify(mockStatusManager, times(1)).add(captor.capture());
        Status captured = captor.getValue();
        assertTrue(captured instanceof InfoStatus, "Captured status should be an InfoStatus");
        InfoStatus info = (InfoStatus) captured;
        assertEquals(msg, info.getMessage(), "InfoStatus must contain the supplied message");
        assertEquals(ex, info.getThrowable(), "InfoStatus must contain the supplied throwable (may be null)");
        assertEquals(origin, info.getOrigin(), "InfoStatus must contain the origin supplied to ContextAwareImpl");
    }

    /* --------------------------------------------------------------
     *  Edge cases – null message / null origin
     * -------------------------------------------------------------- */
    @Test
    void testAddInfo_NullMessageAndNullThrowable() {
        // GIVEN
        String msg = null;
        Throwable ex = null;
        // WHEN
        contextAwareImpl.addInfo(msg, ex);
        // THEN
        ArgumentCaptor<Status> captor = ArgumentCaptor.forClass(Status.class);
        verify(mockStatusManager, times(1)).add(captor.capture());
        Status captured = captor.getValue();
        assertTrue(captured instanceof InfoStatus);
        InfoStatus info = (InfoStatus) captured;
        assertNull(info.getMessage(), "Message should be null");
        assertNull(info.getThrowable(), "Throwable should be null");
        assertEquals(origin, info.getOrigin(), "Origin must be the default non‑null origin");
    }

    @Test
    void testAddInfo_NullOrigin() {
        // GIVEN – create a ContextAwareImpl with a null origin
        ContextAwareImpl implWithNullOrigin = new ContextAwareImpl(mockContext, null);
        String msg = "Message with null origin";
        Throwable ex = new RuntimeException("runtime");
        // WHEN
        implWithNullOrigin.addInfo(msg, ex);
        // THEN
        ArgumentCaptor<Status> captor = ArgumentCaptor.forClass(Status.class);
        verify(mockStatusManager, times(1)).add(captor.capture());
        Status captured = captor.getValue();
        assertTrue(captured instanceof InfoStatus);
        InfoStatus info = (InfoStatus) captured;
        assertEquals(msg, info.getMessage());
        assertEquals(ex, info.getThrowable());
        assertNull(info.getOrigin(), "Origin should be null when ContextAwareImpl was constructed with null");
    }

    /* --------------------------------------------------------------
     *  Empty message
     * -------------------------------------------------------------- */
    @Test
    void testAddInfo_EmptyMessage() {
        String msg = "";
        Throwable ex = new RuntimeException("empty‑msg‑ex");
        contextAwareImpl.addInfo(msg, ex);
        ArgumentCaptor<Status> captor = ArgumentCaptor.forClass(Status.class);
        verify(mockStatusManager, times(1)).add(captor.capture());
        Status captured = captor.getValue();
        assertTrue(captured instanceof InfoStatus);
        InfoStatus info = (InfoStatus) captured;
        assertEquals(msg, info.getMessage());
        assertEquals(ex, info.getThrowable());
        assertEquals(origin, info.getOrigin());
    }

    /* --------------------------------------------------------------
     *  Throwable with a cause chain
     * -------------------------------------------------------------- */
    @Test
    void testAddInfo_ThrowableWithCauseChain() {
        String msg = "Exception with cause";
        Throwable ex = new Exception("outer", new NullPointerException("inner"));
        contextAwareImpl.addInfo(msg, ex);
        ArgumentCaptor<Status> captor = ArgumentCaptor.forClass(Status.class);
        verify(mockStatusManager, times(1)).add(captor.capture());
        Status captured = captor.getValue();
        assertTrue(captured instanceof InfoStatus);
        InfoStatus info = (InfoStatus) captured;
        assertEquals(msg, info.getMessage());
        assertSame(ex, info.getThrowable(), "The exact exception instance must be retained");
        assertEquals(origin, info.getOrigin());
        // Verify the cause chain is intact
        assertNotNull(info.getThrowable().getCause());
        assertTrue(info.getThrowable().getCause() instanceof NullPointerException);
        assertEquals("inner", info.getThrowable().getCause().getMessage());
    }

    /* --------------------------------------------------------------
     *  Large message (5 000 characters)
     * -------------------------------------------------------------- */
    @Test
    void testAddInfo_LargeMessage() {
        String msg = String.join("", Collections.nCopies(5000, "A"));
        Throwable ex = null;
        contextAwareImpl.addInfo(msg, ex);
        ArgumentCaptor<Status> captor = ArgumentCaptor.forClass(Status.class);
        verify(mockStatusManager, times(1)).add(captor.capture());
        Status captured = captor.getValue();
        assertTrue(captured instanceof InfoStatus);
        InfoStatus info = (InfoStatus) captured;
        assertEquals(5000, info.getMessage().length(), "Message length must be 5000");
        assertEquals(msg, info.getMessage());
        assertNull(info.getThrowable());
        assertEquals(origin, info.getOrigin());
    }

    /* --------------------------------------------------------------
     *  Null origin with empty message
     * -------------------------------------------------------------- */
    @Test
    void testAddInfo_NullOrigin_EmptyMessage() {
        // Create an instance whose origin is null
        ContextAwareImpl impl = new ContextAwareImpl(mockContext, null);
        String msg = "";
        Throwable ex = new IllegalArgumentException("arg");
        impl.addInfo(msg, ex);
        ArgumentCaptor<Status> captor = ArgumentCaptor.forClass(Status.class);
        verify(mockStatusManager, times(1)).add(captor.capture());
        Status captured = captor.getValue();
        assertTrue(captured instanceof InfoStatus);
        InfoStatus info = (InfoStatus) captured;
        assertEquals(msg, info.getMessage());
        assertEquals(ex, info.getThrowable());
        assertNull(info.getOrigin(), "Origin should be null");
    }
}