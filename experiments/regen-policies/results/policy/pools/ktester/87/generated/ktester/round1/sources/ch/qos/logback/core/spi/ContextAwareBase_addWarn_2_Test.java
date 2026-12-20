package ch.qos.logback.core.spi;

import ch.qos.logback.core.Context;
import java.io.IOException;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import ch.qos.logback.core.status.Status;
import ch.qos.logback.core.status.StatusManager;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.api.BeforeEach;
import java.util.stream.Stream;
import ch.qos.logback.core.status.WarnStatus;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import static org.mockito.ArgumentMatchers.any;

@ExtendWith(MockitoExtension.class)
class ContextAwareBase_addWarn_2_Test {

    private TestableContextAwareBase subject;

    /**
     * The {@link Context} supplied by the user (may be {@code null}).
     */
    private Context context;

    /**
     * Cached origin string used by {@link WarnStatus}.
     */
    private final String origin = ContextAwareBase_addWarn_2_Test.class.getName();

    /* --------------------------------------------------------------------- */
    private static class TestableContextAwareBase extends ContextAwareBase {

        private Status capturedStatus;

        @Override
        public void addStatus(Status status) {
            this.capturedStatus = status;
        }

        Status getCapturedStatus() {
            return capturedStatus;
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        subject = new TestableContextAwareBase();
    }

    /**
     * Supplies the diverse test cases described in the JSON specification.
     */
    private static Stream<Arguments> normalBehaviourProvider() {
        // 1. normal non‑null message & throwable
        Throwable t1 = new RuntimeException("runtime error");
        // 2. null message, non‑null throwable
        Throwable t2 = new IllegalArgumentException("bad arg");
        // 3. non‑null message, null throwable
        // 4. both null
        // 5. empty string message
        Throwable t5 = new NullPointerException();
        // 6. very long message with a chained cause
        Throwable t6 = new Exception("root cause", new IllegalStateException("inner cause"));
        // 7. throwable with suppressed exception
        IOException ioEx = new IOException("io error");
        ioEx.addSuppressed(new IOException("suppressed"));
        Throwable t7 = ioEx;
        return Stream.of(Arguments.of("Simple warning message", t1, "Normal case: non‑null message and non‑null throwable"), Arguments.of(null, t2, "Null message with a valid throwable"), Arguments.of("Warning without throwable", null, "Non‑null message and null throwable"), Arguments.of(null, null, "Both parameters null"), Arguments.of("", t5, "Empty string message should be preserved"), Arguments.of("a".repeat(1000), t6, "Boundary test with a very long message and a throwable that has a cause chain"), Arguments.of("Suppressed exception test", t7, "Throwable with suppressed exceptions should be stored unchanged"));
    }

    @Test
    void addWarn_withMessageAndThrowable_createsCorrectWarnStatus() {
        // GIVEN
        String message = "test warning";
        Throwable cause = new IllegalArgumentException("invalid argument");
        // WHEN
        subject.addWarn(message, cause);
        // THEN
        Status status = subject.getCapturedStatus();
        assertNotNull(status, "addStatus should have been called with a Status");
        assertTrue(status instanceof WarnStatus, "Status should be a WarnStatus");
        WarnStatus warnStatus = (WarnStatus) status;
        assertEquals(message, warnStatus.getMessage(), "Message should be preserved");
        assertEquals(cause, warnStatus.getThrowable(), "Throwable should be preserved");
        assertSame(subject.getDeclaredOrigin(), warnStatus.getOrigin(), "Origin should be the declared origin of the ContextAwareBase instance");
    }

    @Test
    void addWarn_withMessageAndNullThrowable_createsWarnStatusWithNullThrowable() {
        // GIVEN
        String message = "warning without throwable";
        // WHEN
        subject.addWarn(message, null);
        // THEN
        Status status = subject.getCapturedStatus();
        assertNotNull(status, "addStatus should have been called with a Status");
        assertTrue(status instanceof WarnStatus, "Status should be a WarnStatus");
        WarnStatus warnStatus = (WarnStatus) status;
        assertEquals(message, warnStatus.getMessage(), "Message should be preserved");
        assertNull(warnStatus.getThrowable(), "Throwable should be null when passed as null");
        assertSame(subject.getDeclaredOrigin(), warnStatus.getOrigin(), "Origin should be the declared origin of the ContextAwareBase instance");
    }

    /* --------------------------------------------------------------------- */
    @ParameterizedTest(name = "{index}: {2}")
    @MethodSource("normalBehaviourProvider")
    void addWarn_normalBehaviour_createsCorrectWarnStatus(String msg, Throwable ex, String description) {
        // WHEN
        subject.addWarn(msg, ex);
        // THEN
        Status status = subject.getCapturedStatus();
        assertNotNull(status, "addStatus should have been called with a Status");
        assertTrue(status instanceof WarnStatus, "Status should be a WarnStatus");
        WarnStatus warnStatus = (WarnStatus) status;
        assertEquals(msg, warnStatus.getMessage(), "Message should be preserved");
        assertEquals(ex, warnStatus.getThrowable(), "Throwable should be preserved (may be null)");
        assertSame(subject.getDeclaredOrigin(), warnStatus.getOrigin(), "Origin should be the declared origin of the ContextAwareBase instance");
    }

    /* --------------------------------------------------------------------- */
    @Test
    void addWarn_nullStatusManager_throwsNullPointerException() {
        // GIVEN: a plain ContextAwareBase without a Context (hence no StatusManager)
        ContextAwareBase rawSubject = new ContextAwareBase();
        // WHEN / THEN
        assertThrows(NullPointerException.class, () -> rawSubject.addWarn("any message", new RuntimeException("boom")), "When no Context is set, addWarn should propagate NPE from addStatus");
    }

    @Test
    void addWarn_nullStatusManager_withBothParamsNull_throwsNullPointerException() {
        // GIVEN: a plain ContextAwareBase without a Context
        ContextAwareBase rawSubject = new ContextAwareBase();
        // WHEN / THEN
        assertThrows(NullPointerException.class, () -> rawSubject.addWarn(null, null), "Even with null parameters, lack of StatusManager must cause NPE");
    }

    /* --------------------------------------------------------------------- */
    @Test
    void addWarn_statusManagerThrows_propagatesRuntimeException() {
        // GIVEN
        ContextAwareBase rawSubject = new ContextAwareBase();
        // Mock Context and StatusManager
        Context mockContext = mock(Context.class);
        StatusManager mockStatusManager = mock(StatusManager.class);
        when(mockContext.getStatusManager()).thenReturn(mockStatusManager);
        // make add(Status) throw
        doThrow(new RuntimeException("Status manager failure")).when(mockStatusManager).add(any(Status.class));
        rawSubject.setContext(mockContext);
        // WHEN / THEN
        RuntimeException thrown = assertThrows(RuntimeException.class, () -> rawSubject.addWarn("trigger failure", new IllegalStateException("illegal state")), "Exception from StatusManager should be propagated unchanged");
        assertEquals("Status manager failure", thrown.getMessage(), "Exception message must match the one thrown by the mock");
    }

    @Test
    void addWarn_statusManagerThrows_withNullThrowable_propagatesRuntimeException() {
        // GIVEN
        ContextAwareBase rawSubject = new ContextAwareBase();
        Context mockContext = mock(Context.class);
        StatusManager mockStatusManager = mock(StatusManager.class);
        when(mockContext.getStatusManager()).thenReturn(mockStatusManager);
        doThrow(new RuntimeException("Status manager failure")).when(mockStatusManager).add(any(Status.class));
        rawSubject.setContext(mockContext);
        // WHEN / THEN
        RuntimeException thrown = assertThrows(RuntimeException.class, () -> rawSubject.addWarn("null throwable test", null), "Exception from StatusManager should be propagated even when throwable is null");
        assertEquals("Status manager failure", thrown.getMessage(), "Exception message must match the one thrown by the mock");
    }

    /* --------------------------------------------------------------------- */
//     @Override
//     public void setContext(Context context) {
//         this.context = context;
//     }

//     @Override
//     public Context getContext() {
//         return this.context;
//     }

//     @Override
//     public void addStatus(Status status) {
//         // Direct delegation – let NPE propagate if context or status manager is missing.
//         this.context.getStatusManager().add(status);
//     }

//     @Override
//     public void addWarn(String msg, Throwable t) {
//         // Build the WarnStatus and forward it to addStatus().
//         WarnStatus ws = new WarnStatus(msg, t, getDeclaredOrigin());
//         addStatus(ws);
//     }

//     @Override
//     public void addInfo(String msg) {
//         // No‑op – not needed for the tests.
//     }

//     @Override
//     public void addError(String msg) {
//         // No‑op – not needed for the tests.
//     }

//     @Override
//     public void addError(String msg, Throwable ex) {
//         // No‑op – not needed for the tests.
//     }

//     @Override
//     public void addInfo(String msg, Throwable ex) {
//         // No‑op – not needed for the tests.
//     }

//     @Override
//     public void addWarn(String msg) {
//         // No‑op – not needed for the tests.
//     }
}