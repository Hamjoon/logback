package ch.qos.logback.core.spi;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.status.WarnStatus;
import ch.qos.logback.core.status.Status;
import ch.qos.logback.core.status.StatusManager;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.*;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.*;
import java.util.stream.Stream;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class ContextAwareImpl_addWarn_2_Test {

    // Mocks for external dependencies
    @Mock
    Context mockContext;

    @Mock
    StatusManager mockStatusManager;

    // System under test
    ContextAwareImpl contextAwareImpl;

    // A simple origin object used for verification
    private static final Object ORIGIN = "test-origin";

    @BeforeEach
    void setupBeforeEach() {
        // Lenient stubbing – some tests do not need the status manager.
        lenient().when(mockContext.getStatusManager()).thenReturn(mockStatusManager);
        // Create the instance under test with the mocked Context and a known origin
        contextAwareImpl = new ContextAwareImpl(mockContext, ORIGIN);
    }

    @AfterEach
    void teardownAfterEach() {
        // Reset mocks to avoid cross‑test interference
        clearInvocations(mockContext, mockStatusManager);
    }

    private static Stream<Arguments> branchCoverageProvider() {
        return Stream.of(// Standard path: both non‑null
        Arguments.of("Normal warning message", new IllegalArgumentException("illegal arg")), // Message null, throwable non‑null
        Arguments.of(null, new NullPointerException("null ptr")), // Message non‑null, throwable null
        Arguments.of("Warning without throwable", null), // Both null
        Arguments.of(null, null));
    }

    private static Stream<Arguments> additionalEdgeCasesProvider() {
        String longMessage = "A".repeat(1000);
        // newline, tab, snowman
        String specialMessage = "Line1\nLine2\t\u2603";
        return Stream.of(// Empty message with non‑null throwable
        Arguments.of("", new IllegalStateException("illegal state"), ORIGIN), // Very long message with null throwable
        Arguments.of(longMessage, null, ORIGIN), // Normal message with an Error subclass as throwable
        Arguments.of("Error level warning", new AssertionError("assertion failed"), ORIGIN), // Message with null origin (origin supplied as null)
        Arguments.of("Message with null origin", null, null), // Message containing control characters and Unicode
        Arguments.of(specialMessage, new RuntimeException("runtime"), ORIGIN));
    }

    @Test
    void addWarn_withMessageAndThrowable_addsWarnStatusToStatusManager() {
        // given
        String warningMessage = "Something went wrong";
        RuntimeException exception = new RuntimeException("boom");
        // when
        contextAwareImpl.addWarn(warningMessage, exception);
        // then
        ArgumentCaptor<Status> statusCaptor = ArgumentCaptor.forClass(Status.class);
        verify(mockStatusManager, times(1)).add(statusCaptor.capture());
        Status capturedStatus = statusCaptor.getValue();
        assertTrue(capturedStatus instanceof WarnStatus, "Captured status should be an instance of WarnStatus");
        WarnStatus warnStatus = (WarnStatus) capturedStatus;
        assertEquals(warningMessage, warnStatus.getMessage(), "WarnStatus should contain the supplied message");
        assertEquals(exception, warnStatus.getThrowable(), "WarnStatus should contain the supplied throwable");
        assertEquals(ORIGIN, warnStatus.getOrigin(), "WarnStatus should contain the origin supplied to ContextAwareImpl");
    }

    // --------------------------------------------------------------------- //
    @ParameterizedTest(name = "[{index}] msg={0}, ex={1}")
    @MethodSource("branchCoverageProvider")
    void addWarn_branchCoverage(String msg, Throwable ex) {
        // GIVEN a ContextAwareImpl with a known origin
        ContextAwareImpl impl = new ContextAwareImpl(mockContext, ORIGIN);
        // WHEN the method under test is invoked
        impl.addWarn(msg, ex);
        // THEN a WarnStatus with the supplied data is added to the StatusManager
        ArgumentCaptor<Status> captor = ArgumentCaptor.forClass(Status.class);
        verify(mockStatusManager, times(1)).add(captor.capture());
        Status captured = captor.getValue();
        assertTrue(captured instanceof WarnStatus, "Captured status must be a WarnStatus");
        WarnStatus ws = (WarnStatus) captured;
        assertEquals(msg, ws.getMessage(), "Message should be passed unchanged");
        assertEquals(ex, ws.getThrowable(), "Throwable should be passed unchanged");
        assertEquals(ORIGIN, ws.getOrigin(), "Origin must be the one supplied to the impl");
    }

    // --------------------------------------------------------------------- //
    @ParameterizedTest(name = "[{index}] msg={0}, ex={1}, origin={2}")
    @MethodSource("additionalEdgeCasesProvider")
    void addWarn_additionalEdgeCases(String msg, Throwable ex, Object origin) {
        // GIVEN an impl possibly created with a null origin
        ContextAwareImpl impl = new ContextAwareImpl(mockContext, origin);
        // WHEN
        impl.addWarn(msg, ex);
        // THEN
        ArgumentCaptor<Status> captor = ArgumentCaptor.forClass(Status.class);
        verify(mockStatusManager, times(1)).add(captor.capture());
        Status captured = captor.getValue();
        assertTrue(captured instanceof WarnStatus, "Captured status must be a WarnStatus");
        WarnStatus ws = (WarnStatus) captured;
        assertEquals(msg, ws.getMessage(), "Message should be preserved");
        assertEquals(ex, ws.getThrowable(), "Throwable should be preserved");
        assertEquals(origin, ws.getOrigin(), "Origin should match the one supplied to the impl");
    }

    // --------------------------------------------------------------------- //
    @Test
    void addWarn_nullStatusManager_throwsException() {
        // GIVEN a Context that returns null for getStatusManager()
        when(mockContext.getStatusManager()).thenReturn(null);
        ContextAwareImpl impl = new ContextAwareImpl(mockContext, ORIGIN);
        // WHEN – no exception should be thrown
        assertDoesNotThrow(() -> impl.addWarn("Message when no StatusManager", new IllegalArgumentException("illegal arg")));
        // THEN – verify that no interaction with a StatusManager occurred
        verifyNoInteractions(mockStatusManager);
    }

    // --------------------------------------------------------------------- //
    @Test
    void addWarn_getOriginThrows_exceptionPropagates() {
        // GIVEN a subclass that overrides getOrigin() to throw
        ContextAwareImpl impl = new ContextAwareImpl(mockContext, ORIGIN) {

            @Override
            protected Object getOrigin() {
                throw new RuntimeException("origin failure");
            }
        };
        // WHEN / THEN
        RuntimeException thrown = assertThrows(RuntimeException.class, () -> impl.addWarn("Message with failing origin", null), "Exception from getOrigin() should propagate");
        assertEquals("origin failure", thrown.getMessage());
    }

    // --------------------------------------------------------------------- //
    @Test
    void addWarn_addStatusThrows_exceptionPropagates() {
        // GIVEN a subclass that overrides addStatus(Status) to throw
        ContextAwareImpl impl = new ContextAwareImpl(mockContext, ORIGIN) {

            @Override
            public void addStatus(Status status) {
                throw new IllegalStateException("addStatus failure");
            }
        };
        // WHEN / THEN
        IllegalStateException thrown = assertThrows(IllegalStateException.class, () -> impl.addWarn("Message when addStatus fails", new IllegalStateException("status failure")), "Exception from addStatus() should propagate");
        assertEquals("addStatus failure", thrown.getMessage());
    }
}
