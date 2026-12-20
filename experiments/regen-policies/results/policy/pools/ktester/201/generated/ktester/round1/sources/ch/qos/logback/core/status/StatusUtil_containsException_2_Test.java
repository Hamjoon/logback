package ch.qos.logback.core.status;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.*;
import static org.mockito.Mockito.*;
import java.util.*;
import static org.junit.jupiter.api.Assertions.*;
import java.util.regex.PatternSyntaxException;
import java.io.IOException;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class StatusUtil_containsException_2_Test {

    @Mock
    StatusManager // mocked dependency of StatusUtil
    statusManager;

    @InjectMocks
    StatusUtil // instance under test, injected with the mock above
    statusUtil;

    // reusable mock status objects
    @Mock
    Status status1;

    @Mock
    Status status2;

    @BeforeEach
    void setupBeforeEach() {
        // Mockito injects the mock StatusManager into StatusUtil automatically.
        // Ensure the mock is clean before each test.
        reset(statusManager, status1, status2);
    }

    /**
     * When the status list is empty the method must return {@code false}.
     */
    @Test
    void containsExceptionEmptyListReturnsFalse() {
        when(statusManager.getCopyOfStatusList()).thenReturn(Collections.emptyList());
        boolean result = statusUtil.containsException(RuntimeException.class, null);
        assertFalse(result, "Empty status list should not contain any exception");
    }

    /**
     * Direct throwable matches the requested exception type and regex is {@code null}.
     */
    @Test
    void containsExceptionDirectMatchWithoutRegexReturnsTrue() {
        RuntimeException ex = new RuntimeException("boom");
        when(status1.getThrowable()).thenReturn(ex);
        when(statusManager.getCopyOfStatusList()).thenReturn(List.of(status1));
        boolean result = statusUtil.containsException(RuntimeException.class, null);
        assertTrue(result, "Direct throwable of matching type should be found");
    }

    /**
     * Direct throwable matches the requested exception type and the message matches the regex.
     */
    @Test
    void containsExceptionDirectMatchWithMatchingRegexReturnsTrue() {
        IllegalArgumentException ex = new IllegalArgumentException("invalid argument: foo");
        when(status1.getThrowable()).thenReturn(ex);
        when(statusManager.getCopyOfStatusList()).thenReturn(List.of(status1));
        boolean result = statusUtil.containsException(IllegalArgumentException.class, "invalid.*foo");
        assertTrue(result, "Message should match the supplied regex");
    }

    /**
     * Direct throwable matches the type but the message does not match the regex.
     */
    @Test
    void containsExceptionDirectMatchWithNonMatchingRegexReturnsFalse() {
        IllegalStateException ex = new IllegalStateException("state is bad");
        when(status1.getThrowable()).thenReturn(ex);
        when(statusManager.getCopyOfStatusList()).thenReturn(List.of(status1));
        boolean result = statusUtil.containsException(IllegalStateException.class, "good.*");
        assertFalse(result, "Message does not match the regex, should return false");
    }

    /**
     * The throwable chain contains a matching cause; regex is {@code null}.
     */
    @Test
    void containsExceptionCauseMatchWithoutRegexReturnsTrue() {
        Exception root = new Exception("root");
        NullPointerException cause = new NullPointerException("null pointer");
        // root -> cause
        root.initCause(cause);
        when(status1.getThrowable()).thenReturn(root);
        when(statusManager.getCopyOfStatusList()).thenReturn(List.of(status1));
        boolean result = statusUtil.containsException(NullPointerException.class, null);
        assertTrue(result, "Cause of throwable matches the requested exception type");
    }

    /**
     * The throwable chain contains a matching cause and its message matches the regex.
     */
    @Test
    void containsExceptionCauseMatchWithMatchingRegexReturnsTrue() {
        Exception wrapper = new Exception("wrapper");
        IllegalArgumentException cause = new IllegalArgumentException("bad arg 123");
        wrapper.initCause(cause);
        when(status1.getThrowable()).thenReturn(wrapper);
        when(statusManager.getCopyOfStatusList()).thenReturn(List.of(status1));
        boolean result = statusUtil.containsException(IllegalArgumentException.class, "bad arg \\d+");
        assertTrue(result, "Cause message matches the supplied regex");
    }

    /**
     * Multiple statuses: only one of them contains the matching exception.
     */
    @Test
    void containsExceptionMultipleStatusesOnlyOneMatches() {
        // status1: no throwable
        when(status1.getThrowable()).thenReturn(null);
        // status2: contains matching exception
        IllegalStateException ex = new IllegalStateException("state error");
        when(status2.getThrowable()).thenReturn(ex);
        when(statusManager.getCopyOfStatusList()).thenReturn(List.of(status1, status2));
        boolean result = statusUtil.containsException(IllegalStateException.class, null);
        assertTrue(result, "Method should return true when any status contains the exception");
    }

    /**
     * No status contains the requested exception type.
     */
    @Test
    void containsExceptionNoMatchingExceptionReturnsFalse() {
        // Two statuses with unrelated exceptions
        when(status1.getThrowable()).thenReturn(new IllegalArgumentException("arg"));
        when(status2.getThrowable()).thenReturn(new NullPointerException("null"));
        when(statusManager.getCopyOfStatusList()).thenReturn(List.of(status1, status2));
        boolean result = statusUtil.containsException(RuntimeException.class, null);
        assertFalse(result, "No status contains RuntimeException, should return false");
    }

    @Test
    void containsExceptionStatusWithNullThrowableReturnsFalse() {
        when(status1.getThrowable()).thenReturn(null);
        when(statusManager.getCopyOfStatusList()).thenReturn(List.of(status1));
        boolean result = statusUtil.containsException(IllegalArgumentException.class, null);
        assertFalse(result, "Status with null throwable should be ignored and return false");
    }

    @Test
    void containsExceptionMessageNullWithNonNullRegexReturnsFalse() {
        // message == null
        NullPointerException ex = new NullPointerException(null);
        when(status1.getThrowable()).thenReturn(ex);
        when(statusManager.getCopyOfStatusList()).thenReturn(List.of(status1));
        boolean result = statusUtil.containsException(NullPointerException.class, ".*null.*");
        assertFalse(result, "Null message should not match any non‑null regex");
    }

    @Test
    void containsExceptionEmptyRegexMatchesEmptyMessageReturnsTrue() {
        // empty message
        Exception ex = new Exception("");
        when(status1.getThrowable()).thenReturn(ex);
        when(statusManager.getCopyOfStatusList()).thenReturn(List.of(status1));
        boolean result = statusUtil.containsException(Exception.class, "");
        assertTrue(result, "Empty regex should match empty message");
    }

    @Test
    void containsExceptionSubclassDoesNotMatchExactTypeReturnsFalse() {
        java.io.IOException ioEx = new java.io.IOException("io error");
        when(status1.getThrowable()).thenReturn(ioEx);
        when(statusManager.getCopyOfStatusList()).thenReturn(List.of(status1));
        // The method uses Class#getName().equals, so subclass should not match.
        boolean result = statusUtil.containsException(Exception.class, null);
        assertFalse(result, "Subclass should not be considered a match for the exact type");
    }

    @Test
    void containsExceptionNullExceptionTypeThrowsNPE() {
        RuntimeException ex = new RuntimeException("boom");
        when(status1.getThrowable()).thenReturn(ex);
        when(statusManager.getCopyOfStatusList()).thenReturn(List.of(status1));
        assertThrows(NullPointerException.class, () -> statusUtil.containsException(null, null), "Passing null as exceptionType must throw NullPointerException");
    }

    @Test
    void containsExceptionMalformedRegexThrowsPatternSyntaxException() {
        IllegalArgumentException ex = new IllegalArgumentException("bad");
        when(status1.getThrowable()).thenReturn(ex);
        when(statusManager.getCopyOfStatusList()).thenReturn(List.of(status1));
        assertThrows(PatternSyntaxException.class, () -> statusUtil.containsException(IllegalArgumentException.class, "*unclosed["), "Malformed regex should propagate PatternSyntaxException");
    }

    @Test
    void containsExceptionNullStatusManagerThrowsNPE() throws Exception {
        // Remove the injected mock by setting the field to null via reflection
        java.lang.reflect.Field smField = StatusUtil.class.getDeclaredField("sm");
        smField.setAccessible(true);
        smField.set(statusUtil, null);
        // Even though we don't need a status list, the method will attempt to call sm.getCopyOfStatusList()
        assertThrows(NullPointerException.class, () -> statusUtil.containsException(Exception.class, null), "Calling containsException with a null StatusManager should throw NullPointerException");
    }

    @Test
    void containsExceptionCauseMatchWithRegexReturnsTrue() {
        Exception top = new Exception("top");
        IOException cause = new IOException("disk is full");
        top.initCause(cause);
        when(status1.getThrowable()).thenReturn(top);
        when(statusManager.getCopyOfStatusList()).thenReturn(List.of(status1));
        boolean result = statusUtil.containsException(IOException.class, "disk.*full");
        assertTrue(result, "Cause exception with matching message should be detected");
    }

    @Test
    void containsExceptionCauseMatchWithNullRegexReturnsTrue() {
        Exception top = new Exception("top");
        java.sql.SQLException cause = new java.sql.SQLException("sql error");
        top.initCause(cause);
        when(status1.getThrowable()).thenReturn(top);
        when(statusManager.getCopyOfStatusList()).thenReturn(List.of(status1));
        boolean result = statusUtil.containsException(java.sql.SQLException.class, null);
        assertTrue(result, "Cause exception matches type and null regex should return true");
    }
}