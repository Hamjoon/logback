package ch.qos.logback.core.joran.event;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.status.Status;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.*;
import static org.mockito.Mockito.*;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import java.lang.reflect.Field;
import java.util.stream.Stream;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.provider.Arguments;
import ch.qos.logback.core.status.StatusManager;

@ExtendWith(MockitoExtension.class)
class SaxEventRecorder_addError_2_Test {

    @Mock
    Context // mocked Logback context
    mockContext;

    // class under test
    SaxEventRecorder recorder;

    @Mock
    StatusManager // mocked StatusManager obtained from the Context
    mockStatusManager;

    @BeforeEach
    void setupBeforeEach() {
        // The real SaxEventRecorder creates a ContextAwareImpl internally that
        // forwards to the supplied Context.  By passing the mocked Context we can
        // capture the Status objects that are added.
        // Use lenient stubbing because some tests (those that force a NPE) never
        // interact with the StatusManager.
        lenient().when(mockContext.getStatusManager()).thenReturn(mockStatusManager);
        recorder = new SaxEventRecorder(mockContext);
    }

    /**
     * Supplies the various combinations of message / throwable required by the
     * specification.  Each entry corresponds to one of the JSON test cases.
     */
    private static Stream<Arguments> provideDelegationScenarios() {
        return Stream.of(// --- standard delegation tests ---
        Arguments.of("Standard error message", new IllegalArgumentException("bad argument")), Arguments.of(null, new RuntimeException("runtime")), Arguments.of("Error without cause", null), Arguments.of(null, null), // --- edge‑case delegation tests ---
        // empty string
        Arguments.of("", new IllegalStateException("illegal state")), // newline, tab, Unicode snowman
        Arguments.of("Error: \n\t\u2603", new Exception("outer", new NullPointerException("inner"))), // 5 000 a's
        Arguments.of(String.join("", java.util.Collections.nCopies(5000, "a")), null), Arguments.of("Critical assertion failure", new AssertionError("assertion failed")), Arguments.of("IO problem", new java.io.IOException("disk full")));
    }

    @Test
    void addError_ShouldDelegateToContext() {
        // GIVEN
        String expectedMessage = "test error message";
        RuntimeException expectedException = new RuntimeException("root cause");
        // WHEN
        recorder.addError(expectedMessage, expectedException);
        // THEN
        // Verify that the context's StatusManager.add method was invoked exactly once with a Status
        // that contains the supplied message and throwable.
        ArgumentCaptor<Status> statusCaptor = ArgumentCaptor.forClass(Status.class);
        verify(mockStatusManager, times(1)).add(statusCaptor.capture());
        Status capturedStatus = statusCaptor.getValue();
        Assertions.assertNotNull(capturedStatus, "Captured status should not be null");
        Assertions.assertTrue(capturedStatus.getMessage().contains(expectedMessage), "Status message should contain the error message");
        Assertions.assertEquals(expectedException, capturedStatus.getThrowable(), "Status throwable should be the same as the supplied exception");
    }

    /* -------------------------------------------------------------
     *  Parameterised delegation tests
     * ------------------------------------------------------------- */
    @ParameterizedTest(name = "[{index}] msg={0}, ex={1}")
    @MethodSource("provideDelegationScenarios")
    void addError_DelegatesToContextAwareImpl(String msg, Throwable ex) {
        // WHEN
        recorder.addError(msg, ex);
        // THEN
        // ContextAwareImpl.addError creates a Status and forwards it to the Context's StatusManager.
        ArgumentCaptor<Status> statusCaptor = ArgumentCaptor.forClass(Status.class);
        verify(mockStatusManager, times(1)).add(statusCaptor.capture());
        Status captured = statusCaptor.getValue();
        assertNotNull(captured, "A Status must have been created");
        // The message stored in the Status should be exactly the one we passed
        // (including null or empty strings).
        assertEquals(msg, captured.getMessage(), "Status message should match the supplied message");
        // The throwable stored in the Status should be the same instance we passed
        // (including null).
        assertSame(ex, captured.getThrowable(), "Status throwable should be the same instance as supplied");
    }

    /* -------------------------------------------------------------
     *  Null internal ContextAwareImpl handling
     * ------------------------------------------------------------- */
    @Test
    void addError_NullContextAwareImpl_ThrowsNPE() throws Exception {
        // Simulate a recorder whose internal ContextAwareImpl field is null.
        // This situation can only be created via reflection because the
        // constructor always creates a non‑null instance.
        SaxEventRecorder brokenRecorder = new SaxEventRecorder(mockContext);
        Field field = SaxEventRecorder.class.getDeclaredField("contextAwareImpl");
        field.setAccessible(true);
        // force null
        field.set(brokenRecorder, null);
        // Verify that invoking addError results in a NullPointerException.
        assertThrows(NullPointerException.class, () -> brokenRecorder.addError("any message", new RuntimeException("dummy")), "When contextAwareImpl is null, addError should throw NPE");
    }

    @Test
    void addError_NullContextAwareImpl_WithBothNull_ThrowsNPE() throws Exception {
        // Same setup as above but with both arguments null.
        SaxEventRecorder brokenRecorder = new SaxEventRecorder(mockContext);
        Field field = SaxEventRecorder.class.getDeclaredField("contextAwareImpl");
        field.setAccessible(true);
        field.set(brokenRecorder, null);
        assertThrows(NullPointerException.class, () -> brokenRecorder.addError(null, null), "When contextAwareImpl is null, addError should throw NPE even if args are null");
    }
}
