package ch.qos.logback.core.joran.event;

import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.status.Status;
import ch.qos.logback.core.status.StatusManager;
import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import ch.qos.logback.core.spi.ContextAwareImpl;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.InOrder;
import org.mockito.Mockito;
import org.mockito.junit.jupiter.MockitoExtension;
import java.io.IOException;
import java.lang.reflect.Field;
import java.util.stream.Stream;
import org.junit.jupiter.api.extension.ExtendWith;
import static org.mockito.ArgumentMatchers.*;

@ExtendWith(MockitoExtension.class)
class SaxEventRecorder_addWarn_2_Test {

    private ContextBase context;

//     private StatusChecker statusChecker;

    private SaxEventRecorder recorder;

    /* Helper custom exception used in one of the test cases.               */
    static class MyCustomException extends Exception {

        MyCustomException(String message, Throwable cause) {
            super(message, cause);
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh Context for each test to avoid cross‑test contamination
        context = new ContextBase();
        recorder = new SaxEventRecorder(context);
    }

    @AfterEach
    void teardownAfterEach() {
        // Clear the status list so the next test starts with a clean slate
        StatusManager sm = context.getStatusManager();
        if (sm != null) {
            sm.clear();
        }
        // Nullify references to help GC
        recorder = null;
        context = null;
    }

    /* Helper to replace the private field `contextAwareImpl` with a mock.   */
    private void injectMockContextAwareImpl(ContextAwareImpl mock) throws Exception {
        Field f = SaxEventRecorder.class.getDeclaredField("contextAwareImpl");
        f.setAccessible(true);
        f.set(recorder, mock);
    }

    /* Parameterized delegation tests (no exception expected).             */
    private static Stream<Arguments> delegationProvider() {
        return Stream.of(// normal message + non‑null throwable
        Arguments.of("Test warning message", new IllegalArgumentException("illegal argument")), // null message + non‑null throwable
        Arguments.of(null, new NullPointerException("null pointer")), // non‑null message + null throwable
        Arguments.of("Warning without exception", null), // both null
        Arguments.of(null, null), // empty string message
        Arguments.of("", new IllegalStateException("state error")), // whitespace‑only message
        Arguments.of("   ", null), // very long message
        Arguments.of("Long message " + "x".repeat(1000), new RuntimeException("runtime")), // special characters
        Arguments.of("Special chars !@#$%^&*()", new Exception("checked")));
    }

    @Test
    void addWarn_delegatesToContextAwareImpl_andCreatesWarnStatus() {
        // GIVEN
        String warningMessage = "test warning";
        RuntimeException cause = new RuntimeException("root cause");
        // WHEN
        recorder.addWarn(warningMessage, cause);
        // THEN
        // The highest status level recorded in the context should be WARN
        StatusManager sm = context.getStatusManager();
        assertNotNull(sm, "StatusManager must be present");
        assertFalse(sm.getCopyOfStatusList().isEmpty(), "Status list should not be empty");
        // Verify the recorded status
        var recordedStatus = sm.getCopyOfStatusList().get(0);
        assertEquals(Status.WARN, recordedStatus.getLevel(), "Recorded status level must be WARN");
        assertTrue(recordedStatus.getMessage().contains(warningMessage), "Recorded status message should contain the warning text");
        assertSame(cause, recordedStatus.getThrowable(), "Recorded status should carry the original throwable");
    }

//     @ParameterizedTest(name = "addWarn delegating msg=''{0}'' ex=''{1}''")
//     @MethodSource("delegationProvider")
//     void addWarn_delegatesCorrectly(String msg, Throwable ex) throws Exception {
//         // GIVEN – a Mockito mock for the internal delegate
//         ContextAwareImpl mockDelegate = mock(ContextAwareImpl.class);
//         injectMockContextAwareImpl(mockDelegate);
//         // WHEN
//         recorder.addWarn(msg, ex);
//         // THEN – verify a single delegation with exactly the same arguments
//         verify(mockDelegate, times(1)).addWarn(msg, ex);
//         verifyNoMoreInteractions(mockDelegate);
//     }

    /* Test that a runtime exception thrown by the delegate propagates.      */
//     @Test
//     void addWarn_propagatesRuntimeExceptionFromDelegate() throws Exception {
//         // GIVEN
//         ContextAwareImpl mockDelegate = mock(ContextAwareImpl.class);
//         IllegalStateException toThrow = new IllegalStateException("illegal state");
//         doThrow(toThrow).when(mockDelegate).addWarn(anyString(), any(Throwable.class));
//         injectMockContextAwareImpl(mockDelegate);
//         // WHEN / THEN
//         IllegalStateException ex = assertThrows(IllegalStateException.class, () -> recorder.addWarn("runtime exception test", new IllegalStateException("illegal state")));
//         assertSame(toThrow, ex, "The same exception instance should be propagated");
//     }

    /* Test that an Error thrown by the delegate propagates unchanged.       */
//     @Test
//     void addWarn_propagatesErrorFromDelegate() throws Exception {
//         // GIVEN
//         ContextAwareImpl mockDelegate = mock(ContextAwareImpl.class);
//         OutOfMemoryError toThrow = new OutOfMemoryError("oom");
//         doThrow(toThrow).when(mockDelegate).addWarn(anyString(), any(Throwable.class));
//         injectMockContextAwareImpl(mockDelegate);
//         // WHEN / THEN
//         OutOfMemoryError err = assertThrows(OutOfMemoryError.class, () -> recorder.addWarn("error propagation test", new OutOfMemoryError("oom")));
//         assertSame(toThrow, err, "The same Error instance should be propagated");
//     }

    /* Multiple sequential invocations – order verification.                */
//     @Test
//     void addWarn_multipleInvocationsAreDelegatedInOrder() throws Exception {
//         // GIVEN
//         ContextAwareImpl mockDelegate = mock(ContextAwareImpl.class);
//         injectMockContextAwareImpl(mockDelegate);
//         // WHEN
//         recorder.addWarn("First warning", new IllegalArgumentException("first"));
//         recorder.addWarn("Second warning", null);
//         // THEN – verify order
//         InOrder inOrder = inOrder(mockDelegate);
//         inOrder.verify(mockDelegate).addWarn("First warning", new IllegalArgumentException("first"));
//         inOrder.verify(mockDelegate).addWarn("Second warning", null);
//         verifyNoMoreInteractions(mockDelegate);
//     }

    /* Repeated identical calls – ensure no deduplication.                   */
//     @Test
//     void addWarn_repeatedCallsWithSameArgumentsAreAllDelegated() throws Exception {
//         // GIVEN
//         ContextAwareImpl mockDelegate = mock(ContextAwareImpl.class);
//         IllegalArgumentException ex = new IllegalArgumentException("io1");
//         injectMockContextAwareImpl(mockDelegate);
//         // WHEN
//         recorder.addWarn("Repeated warning", ex);
//         recorder.addWarn("Repeated warning", ex);
//         // THEN
//         verify(mockDelegate, times(2)).addWarn("Repeated warning", ex);
//         verifyNoMoreInteractions(mockDelegate);
//     }

    /* Custom exception instance – ensure exact instance is passed.          */
//     @Test
//     void addWarn_customExceptionIsPassedUnmodified() throws Exception {
//         // GIVEN
//         ContextAwareImpl mockDelegate = mock(ContextAwareImpl.class);
//         MyCustomException customEx = new MyCustomException("custom", new IllegalStateException("cause"));
//         injectMockContextAwareImpl(mockDelegate);
//         // WHEN
//         recorder.addWarn("Custom exception test", customEx);
//         // THEN
//         verify(mockDelegate, times(1)).addWarn("Custom exception test", customEx);
//         verifyNoMoreInteractions(mockDelegate);
//     }

    /* Null internal delegate – expect NullPointerException.                */
    @Test
    void addWarn_nullContextAwareImpl_throwsNPE() throws Exception {
        // GIVEN – force the internal field to null
        Field f = SaxEventRecorder.class.getDeclaredField("contextAwareImpl");
        f.setAccessible(true);
        f.set(recorder, null);
        // WHEN / THEN
        assertThrows(NullPointerException.class, () -> recorder.addWarn("sample message", new Exception("sample")));
    }

    @Test
    void addWarn_nullContextAwareImpl_withNullArgs_throwsNPE() throws Exception {
        // GIVEN – force the internal field to null
        Field f = SaxEventRecorder.class.getDeclaredField("contextAwareImpl");
        f.setAccessible(true);
        f.set(recorder, null);
        // WHEN / THEN
        assertThrows(NullPointerException.class, () -> recorder.addWarn(null, null));
    }
}