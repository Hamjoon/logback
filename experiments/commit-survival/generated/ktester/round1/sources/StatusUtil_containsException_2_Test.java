package ch.qos.logback.core.status;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.*;
import static org.mockito.Mockito.*;
import java.util.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import java.lang.reflect.Field;
import java.util.regex.PatternSyntaxException;
import java.io.IOException;
import org.mockito.junit.jupiter.MockitoExtension;
// Additional imports required for the test code
import ch.qos.logback.core.Context;

@ExtendWith(MockitoExtension.class)
class StatusUtil_containsException_2_Test {

    @Mock
    StatusManager // mocked dependency
    statusManager;

    // class under test
    StatusUtil statusUtil;

    /**
     * Common test data used by several test cases.
     */
    private static final Class<IllegalArgumentException> EX_TYPE = IllegalArgumentException.class;

    private static final String MATCHING_MESSAGE = "invalid argument supplied";

    private static final String NON_MATCHING_MESSAGE = "something else";

    @BeforeEach
    void setupBeforeEach() {
        // StatusUtil is created with the mocked StatusManager.
        statusUtil = new StatusUtil(statusManager);
    }

    @AfterEach
    void teardownAfterEach() {
        // Reset the mock after each test to avoid cross‑test interference.
        reset(statusManager);
    }

    /**
     * When the status list is empty the method must return {@code false}
     * regardless of the supplied parameters.
     */
    @Test
    void shouldReturnFalseWhenNoStatusPresent() {
        when(statusManager.getCopyOfStatusList()).thenReturn(Collections.emptyList());
        boolean result = statusUtil.containsException(EX_TYPE, null);
        assertFalse(result, "Expected false when there are no statuses");
    }

    /**
     * The method should return {@code true} when a status contains a throwable
     * whose class matches the requested exception type and the regex argument
     * is {@code null}.
     */
    @Test
    void shouldReturnTrueWhenExceptionMatchesAndRegexIsNull() {
        // Build a status whose throwable is an IllegalArgumentException.
        Status status = mock(Status.class);
        IllegalArgumentException iae = new IllegalArgumentException(MATCHING_MESSAGE);
        when(status.getThrowable()).thenReturn(iae);
        when(statusManager.getCopyOfStatusList()).thenReturn(List.of(status));
        boolean result = statusUtil.containsException(EX_TYPE, null);
        assertTrue(result, "Expected true when exception type matches and regex is null");
    }

    /**
     * The method should return {@code true} when the exception type matches and
     * the supplied regular expression matches the throwable's message.
     */
    @Test
    void shouldReturnTrueWhenExceptionMatchesAndRegexMatchesMessage() {
        Status status = mock(Status.class);
        IllegalArgumentException iae = new IllegalArgumentException(MATCHING_MESSAGE);
        when(status.getThrowable()).thenReturn(iae);
        when(statusManager.getCopyOfStatusList()).thenReturn(List.of(status));
        // Regex that matches the message exactly.
        String regex = "invalid argument.*";
        boolean result = statusUtil.containsException(EX_TYPE, regex);
        assertTrue(result, "Expected true when regex matches the exception message");
    }

    /**
     * The method should return {@code false} when the exception type matches
     * but the regular expression does not match the throwable's message.
     */
    @Test
    void shouldReturnFalseWhenExceptionMatchesButRegexDoesNotMatchMessage() {
        Status status = mock(Status.class);
        IllegalArgumentException iae = new IllegalArgumentException(MATCHING_MESSAGE);
        when(status.getThrowable()).thenReturn(iae);
        when(statusManager.getCopyOfStatusList()).thenReturn(List.of(status));
        // Regex that does not match the message.
        String regex = "different.*";
        boolean result = statusUtil.containsException(EX_TYPE, regex);
        assertFalse(result, "Expected false when regex does not match the exception message");
    }

    /**
     * The method must walk the cause chain of the throwable. If any cause
     * matches the requested exception type (and optionally the regex) the
     * method should return {@code true}.
     */
    @Test
    void shouldReturnTrueWhenMatchingExceptionIsInCauseChain() {
        Status status = mock(Status.class);
        // Build a cause chain: RuntimeException -> IllegalArgumentException
        IllegalArgumentException leaf = new IllegalArgumentException(MATCHING_MESSAGE);
        RuntimeException middle = new RuntimeException("wrapper", leaf);
        Exception top = new Exception("top", middle);
        when(status.getThrowable()).thenReturn(top);
        when(statusManager.getCopyOfStatusList()).thenReturn(List.of(status));
        // Regex that matches the leaf message.
        String regex = "invalid argument.*";
        boolean result = statusUtil.containsException(EX_TYPE, regex);
        assertTrue(result, "Expected true when a matching exception appears in the cause chain");
    }

    /**
     * If none of the statuses contain a throwable of the requested type,
     * the method must return {@code false}.
     */
    @Test
    void shouldReturnFalseWhenNoMatchingExceptionFound() {
        Status status1 = mock(Status.class);
        Status status2 = mock(Status.class);
        when(status1.getThrowable()).thenReturn(new NullPointerException("null"));
        when(status2.getThrowable()).thenReturn(new IllegalStateException("state"));
        when(statusManager.getCopyOfStatusList()).thenReturn(List.of(status1, status2));
        boolean result = statusUtil.containsException(EX_TYPE, null);
        assertFalse(result, "Expected false when no throwable matches the requested exception type");
    }

    @Test
    void shouldReturnTrueWhenExceptionMatchesAndRegexIsNull_JsonCase() {
        // JSON case: IllegalArgumentException with null regex → true
        Status status = mock(Status.class);
        when(status.getThrowable()).thenReturn(new IllegalArgumentException(MATCHING_MESSAGE));
        when(statusManager.getCopyOfStatusList()).thenReturn(List.of(status));
        boolean result = statusUtil.containsException(IllegalArgumentException.class, null);
        assertTrue(result);
    }

    @Test
    void shouldReturnTrueWhenExceptionMatchesAndRegexMatchesMessage_JsonCase() {
        // JSON case: IllegalStateException with matching regex → true
        Status status = mock(Status.class);
        IllegalStateException ise = new IllegalStateException("state transition failed");
        when(status.getThrowable()).thenReturn(ise);
        when(statusManager.getCopyOfStatusList()).thenReturn(List.of(status));
        boolean result = statusUtil.containsException(IllegalStateException.class, "state.*failed");
        assertTrue(result);
    }

    @Test
    void shouldReturnFalseWhenRegexDoesNotMatchMessage_JsonCase() {
        // JSON case: IllegalStateException with non‑matching regex → false
        Status status = mock(Status.class);
        IllegalStateException ise = new IllegalStateException("state transition failed");
        when(status.getThrowable()).thenReturn(ise);
        when(statusManager.getCopyOfStatusList()).thenReturn(List.of(status));
        boolean result = statusUtil.containsException(IllegalStateException.class, "different.*pattern");
        assertFalse(result);
    }

    @Test
    void shouldThrowNPEWhenExceptionTypeIsNull() {
        // JSON case: null exceptionType → NullPointerException
        when(statusManager.getCopyOfStatusList()).thenReturn(Collections.emptyList());
        assertThrows(NullPointerException.class, () -> statusUtil.containsException(null, null));
    }

    @Test
    void shouldReturnFalseWhenThrowableIsNull() {
        // JSON case: status.getThrowable() returns null → false
        Status status = mock(Status.class);
        when(status.getThrowable()).thenReturn(null);
        when(statusManager.getCopyOfStatusList()).thenReturn(List.of(status));
        boolean result = statusUtil.containsException(Exception.class, null);
        assertFalse(result);
    }

    @Test
    void shouldReturnTrueWhenExceptionInCauseChainMatches() {
        // JSON case: RuntimeException cause chain contains IllegalArgumentException → true
        Status status = mock(Status.class);
        IllegalArgumentException leaf = new IllegalArgumentException("bad argument");
        RuntimeException wrapper = new RuntimeException("wrapper", leaf);
        when(status.getThrowable()).thenReturn(wrapper);
        when(statusManager.getCopyOfStatusList()).thenReturn(List.of(status));
        boolean result = statusUtil.containsException(IllegalArgumentException.class, null);
        assertTrue(result);
    }

    @Test
    void shouldReturnTrueWhenCauseChainMatchesAndRegexMatches() {
        // JSON case: cause chain contains IllegalArgumentException with matching regex → true
        Status status = mock(Status.class);
        IllegalArgumentException leaf = new IllegalArgumentException("bad argument");
        RuntimeException wrapper = new RuntimeException("wrapper", leaf);
        when(status.getThrowable()).thenReturn(wrapper);
        when(statusManager.getCopyOfStatusList()).thenReturn(List.of(status));
        boolean result = statusUtil.containsException(IllegalArgumentException.class, "bad.*");
        assertTrue(result);
    }

    @Test
    void shouldReturnFalseWhenCauseChainMatchesButRegexDoesNot() {
        // JSON case: cause chain contains IllegalArgumentException but regex does not match → false
        Status status = mock(Status.class);
        IllegalArgumentException leaf = new IllegalArgumentException("bad argument");
        RuntimeException wrapper = new RuntimeException("wrapper", leaf);
        when(status.getThrowable()).thenReturn(wrapper);
        when(statusManager.getCopyOfStatusList()).thenReturn(List.of(status));
        boolean result = statusUtil.containsException(IllegalArgumentException.class, "missing.*");
        assertFalse(result);
    }

    @Test
    void shouldReturnTrueWhenMatchingExceptionIsLaterInList() {
        // JSON case: first status non‑matching, second status matches → true
        Status s1 = mock(Status.class);
        Status s2 = mock(Status.class);
        when(s1.getThrowable()).thenReturn(new IllegalStateException("state"));
        when(s2.getThrowable()).thenReturn(new NullPointerException("null"));
        when(statusManager.getCopyOfStatusList()).thenReturn(List.of(s1, s2));
        boolean result = statusUtil.containsException(NullPointerException.class, null);
        assertTrue(result);
    }

    @Test
    void shouldReturnFalseWhenNoStatusesMatchRequestedException() {
        // JSON case: list of statuses, none match requested type → false
        Status s1 = mock(Status.class);
        Status s2 = mock(Status.class);
        when(s1.getThrowable()).thenReturn(new IllegalStateException("state"));
        when(s2.getThrowable()).thenReturn(new IOException("io"));
        when(statusManager.getCopyOfStatusList()).thenReturn(List.of(s1, s2));
        boolean result = statusUtil.containsException(NullPointerException.class, null);
        assertFalse(result);
    }

    @ParameterizedTest(name = "[{index}] regex=''{0}'' → expected={1}")
    @CsvSource({ // empty regex matches any non‑null message
    // pattern '.*' matches any non‑null message
    "'', true", // pattern '.*' with null message should cause NPE inside checkRegexMatch
    "'.*', true", // we will handle the NPE expectation separately
    "'.*', false" })
    void regexEdgeCases(String regex, boolean expected) {
        Status status = mock(Status.class);
        RuntimeException rex = new RuntimeException("any message");
        when(status.getThrowable()).thenReturn(rex);
        when(statusManager.getCopyOfStatusList()).thenReturn(List.of(status));
        if (regex.equals(".*") && !expected) {
            // Simulate null message to trigger NPE
            RuntimeException rexNull = new RuntimeException((String) null);
            when(status.getThrowable()).thenReturn(rexNull);
            assertThrows(NullPointerException.class, () -> statusUtil.containsException(RuntimeException.class, regex));
        } else {
            boolean result = statusUtil.containsException(RuntimeException.class, regex);
            assertEquals(expected, result);
        }
    }

    @Test
    void shouldReturnTrueWhenExceptionMatchesAndRegexIsNull_RegexEdgeCase() {
        // JSON case: RuntimeException with null regex → true (message may be null)
        Status status = mock(Status.class);
        RuntimeException rex = new RuntimeException((String) null);
        when(status.getThrowable()).thenReturn(rex);
        when(statusManager.getCopyOfStatusList()).thenReturn(List.of(status));
        boolean result = statusUtil.containsException(RuntimeException.class, null);
        assertTrue(result);
    }

    @Test
    void shouldReturnTrueWhenExceptionMatchesAndRegexIsNull_MixedNullThrowable() {
        // JSON case: list contains null throwable then matching exception
        Status s1 = mock(Status.class);
        Status s2 = mock(Status.class);
        when(s1.getThrowable()).thenReturn(null);
        when(s2.getThrowable()).thenReturn(new IllegalStateException("state"));
        when(statusManager.getCopyOfStatusList()).thenReturn(List.of(s1, s2));
        boolean result = statusUtil.containsException(IllegalStateException.class, null);
        assertTrue(result);
    }

    @Test
    void shouldThrowNPEWhenStatusManagerIsNull() throws Exception {
        // JSON case: StatusUtil.sm is null → NullPointerException
        StatusUtil utilWithNullSm = new StatusUtil((StatusManager) null);
        // Use reflection to ensure the private field is indeed null (defensive)
        Field smField = StatusUtil.class.getDeclaredField("sm");
        smField.setAccessible(true);
        assertNull(smField.get(utilWithNullSm));
        assertThrows(NullPointerException.class, () -> utilWithNullSm.containsException(RuntimeException.class, null));
    }

    @Test
    void shouldThrowNPEWhenStatusListIsNull() {
        // JSON case: getCopyOfStatusList() returns null → NullPointerException
        when(statusManager.getCopyOfStatusList()).thenReturn(null);
        assertThrows(NullPointerException.class, () -> statusUtil.containsException(IllegalArgumentException.class, null));
    }

    @Test
    void shouldThrowNPEWhenStatusElementIsNull() {
        // JSON case: list contains a null element → NullPointerException
        when(statusManager.getCopyOfStatusList()).thenReturn(Arrays.asList((Status) null));
        assertThrows(NullPointerException.class, () -> statusUtil.containsException(IllegalStateException.class, null));
    }

    @Test
    void shouldThrowPatternSyntaxExceptionForInvalidRegex() {
        // JSON case: invalid regex pattern → PatternSyntaxException
        Status status = mock(Status.class);
        RuntimeException rex = new RuntimeException("any");
        when(status.getThrowable()).thenReturn(rex);
        when(statusManager.getCopyOfStatusList()).thenReturn(List.of(status));
        assertThrows(PatternSyntaxException.class, () -> statusUtil.containsException(RuntimeException.class, "[unclosed"));
    }

    @Test
    void shouldThrowNPEWhenThrowableMessageIsNullAndRegexIsProvided() {
        // JSON case: throwable message null + non‑null regex → NullPointerException
        Status status = mock(Status.class);
        RuntimeException rex = new RuntimeException((String) null);
        when(status.getThrowable()).thenReturn(rex);
        when(statusManager.getCopyOfStatusList()).thenReturn(List.of(status));
        assertThrows(NullPointerException.class, () -> statusUtil.containsException(RuntimeException.class, ".*"));
    }
}
