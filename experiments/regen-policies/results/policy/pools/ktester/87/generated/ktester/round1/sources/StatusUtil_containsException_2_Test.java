package ch.qos.logback.core.status;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.*;
import static org.mockito.Mockito.*;
import java.util.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.stream.Stream;
import java.util.regex.PatternSyntaxException;
import org.junit.jupiter.params.provider.Arguments;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class StatusUtil_containsException_2_Test {

    @Mock
    StatusManager mockStatusManager;

    // System under test
    StatusUtil statusUtil;

    @BeforeEach
    void setupBeforeEach() {
        // Initialise the class under test with the mocked StatusManager
        statusUtil = new StatusUtil(mockStatusManager);
    }

    @AfterEach
    void teardownAfterEach() {
        // Reset mocks after each test to avoid cross‑test interference
        reset(mockStatusManager);
    }

    private static Stream<Arguments> basicMatchingProvider() {
        return Stream.of(// 1. single IllegalArgumentException, regex null → true
        Arguments.of(IllegalArgumentException.class, null, List.of(new IllegalArgumentException("boom")), true, "Single IllegalArgumentException with null regex should match"), // 2. IllegalArgumentException with matching message
        Arguments.of(IllegalArgumentException.class, "Invalid.*", List.of(new IllegalArgumentException("Invalid input supplied")), true, "Message matches provided regex"), // 3. IllegalArgumentException with non‑matching message
        Arguments.of(IllegalArgumentException.class, "Wrong.*", List.of(new IllegalArgumentException("Correct input")), false, "Message does not satisfy regex, should return false"), // 4. Cause‑chain contains IllegalArgumentException
        Arguments.of(IllegalArgumentException.class, null, List.of(new RuntimeException("wrapper", new IllegalArgumentException("deep cause"))), true, "Exception present in cause chain should be found"), // 5. No matching exception in a single status
        Arguments.of(IllegalArgumentException.class, null, List.of(new RuntimeException("no match")), false, "Status list has RuntimeException, searched type absent"), // 6. Empty status list – regardless of regex → false
        Arguments.of(IllegalArgumentException.class, ".*", Collections.emptyList(), false, "Empty status list must yield false"), // 7. Throwable message is null, regex non‑null → false
        Arguments.of(IllegalArgumentException.class, ".*", List.of(new IllegalArgumentException((String) null)), false, "Null message should not match any regex"), // 8. Empty regex matches empty message (handled in separate test)
        Arguments.of(IllegalArgumentException.class, "", List.of(new IllegalArgumentException("")), true, "Empty regex should match empty message"));
    }

    /**
     * When the status list is empty the method must return {@code false}.
     */
    @Test
    void shouldReturnFalseWhenStatusListIsEmpty() {
        // given
        when(mockStatusManager.getCopyOfStatusList()).thenReturn(Collections.emptyList());
        // when
        boolean result = statusUtil.containsException(RuntimeException.class, null);
        // then
        assertFalse(result, "Expected false because there are no statuses");
    }

    /**
     * The method should return {@code true} when a status contains an exception of the
     * requested type and the regex argument is {@code null}.
     */
    @Test
    void shouldFindExceptionWhenRegexIsNull() {
        // given
        Throwable ex = new IllegalArgumentException("bad argument");
        Status status = mock(Status.class);
        when(status.getThrowable()).thenReturn(ex);
        when(mockStatusManager.getCopyOfStatusList()).thenReturn(List.of(status));
        // when
        boolean result = statusUtil.containsException(IllegalArgumentException.class, null);
        // then
        assertTrue(result, "Expected true because the exception type matches and regex is null");
    }

    /**
     * The method should return {@code true} when the exception message matches the supplied
     * regular expression.
     */
    @Test
    void shouldMatchExceptionMessageWithRegex() {
        // given
        Throwable ex = new IllegalStateException("State is invalid: code=42");
        Status status = mock(Status.class);
        when(status.getThrowable()).thenReturn(ex);
        when(mockStatusManager.getCopyOfStatusList()).thenReturn(List.of(status));
        // when
        boolean result = statusUtil.containsException(IllegalStateException.class, "code=\\d+");
        // then
        assertTrue(result, "Expected true because the message matches the regex");
    }

    /**
     * The method should return {@code false} when the exception type matches but the
     * message does not satisfy the regular expression.
     */
    @Test
    void shouldReturnFalseWhenMessageDoesNotMatchRegex() {
        // given
        Throwable ex = new IllegalStateException("Unexpected state");
        Status status = mock(Status.class);
        when(status.getThrowable()).thenReturn(ex);
        when(mockStatusManager.getCopyOfStatusList()).thenReturn(List.of(status));
        // when
        boolean result = statusUtil.containsException(IllegalStateException.class, "code=\\d+");
        // then
        assertFalse(result, "Expected false because the message does not match the regex");
    }

    /**
     * The method must walk the cause chain and succeed when a nested cause matches the
     * requested exception type.
     */
    @Test
    void shouldFindExceptionInCauseChain() {
        // given
        Throwable rootCause = new NullPointerException("root");
        Throwable wrapper = new RuntimeException("wrapper", rootCause);
        Status status = mock(Status.class);
        when(status.getThrowable()).thenReturn(wrapper);
        when(mockStatusManager.getCopyOfStatusList()).thenReturn(List.of(status));
        // when
        boolean result = statusUtil.containsException(NullPointerException.class, null);
        // then
        assertTrue(result, "Expected true because a cause in the chain matches the exception type");
    }

    /**
     * The method should return {@code false} when none of the statuses contain an
     * exception of the requested type.
     */
    @Test
    void shouldReturnFalseWhenExceptionTypeNotPresent() {
        // given
        Throwable ex = new IllegalArgumentException("bad argument");
        Status status = mock(Status.class);
        when(status.getThrowable()).thenReturn(ex);
        when(mockStatusManager.getCopyOfStatusList()).thenReturn(List.of(status));
        // when
        boolean result = statusUtil.containsException(IndexOutOfBoundsException.class, null);
        // then
        assertFalse(result, "Expected false because the exception type is not present");
    }

    /**
     * Basic matching scenarios – covers null regex, regex matching,
     * non‑matching regex, cause‑chain discovery, empty status list,
     * and null throwable messages.
     */
    @ParameterizedTest(name = "[{index}] {4}")
    @MethodSource("basicMatchingProvider")
    void basicMatchingScenarios(Class<?> exceptionType, String msgRegex, List<Throwable> throwables, boolean expected, String description) {
        // Build a list of mocked Status objects, each returning the corresponding throwable
        List<Status> mockedStatuses = new ArrayList<>();
        for (Throwable t : throwables) {
            Status s = mock(Status.class);
            when(s.getThrowable()).thenReturn(t);
            mockedStatuses.add(s);
        }
        when(mockStatusManager.getCopyOfStatusList()).thenReturn(mockedStatuses);
        boolean result = statusUtil.containsException(exceptionType, msgRegex);
        assertEquals(expected, result, description);
    }

    /**
     * Sub‑class mismatch – the method uses class‑name equality, therefore a
     * super‑class argument does not match a subclass throwable.
     */
    @Test
    void subclassMismatch() {
        Status s = mock(Status.class);
        when(s.getThrowable()).thenReturn(new IllegalArgumentException("oops"));
        when(mockStatusManager.getCopyOfStatusList()).thenReturn(List.of(s));
        boolean result = statusUtil.containsException(Exception.class, null);
        assertFalse(result, "Superclass Exception should not match IllegalArgumentException");
    }

    /**
     * Multiple statuses where only the last one matches the criteria.
     */
    @Test
    void laterStatusMatches() {
        Status s1 = mock(Status.class);
        when(s1.getThrowable()).thenReturn(new NullPointerException("np"));
        Status s2 = mock(Status.class);
        when(s2.getThrowable()).thenReturn(new IllegalArgumentException("bad"));
        Status s3 = mock(Status.class);
        when(s3.getThrowable()).thenReturn(new IllegalStateException("illegal state occurred"));
        when(mockStatusManager.getCopyOfStatusList()).thenReturn(List.of(s1, s2, s3));
        boolean result = statusUtil.containsException(IllegalStateException.class, ".*state.*");
        assertTrue(result, "Method must continue scanning and succeed on later match");
    }

    /**
     * Empty regex (\"\") matches only an empty message.
     */
    @Test
    void emptyRegexMatchesEmptyMessage() {
        Status s = mock(Status.class);
        when(s.getThrowable()).thenReturn(new IllegalArgumentException(""));
        when(mockStatusManager.getCopyOfStatusList()).thenReturn(List.of(s));
        boolean result = statusUtil.containsException(IllegalArgumentException.class, "");
        assertTrue(result, "Empty regex should match an empty exception message");
    }

    /**
     * Whitespace handling – the regex uses {@code \\s+} to tolerate multiple spaces.
     */
    @Test
    void regexWhitespaceHandling() {
        Status s = mock(Status.class);
        when(s.getThrowable()).thenReturn(new IllegalArgumentException("Invalid   input"));
        when(mockStatusManager.getCopyOfStatusList()).thenReturn(List.of(s));
        boolean result = statusUtil.containsException(IllegalArgumentException.class, "Invalid\\s+input");
        assertTrue(result, "Regex with \\s+ should match message containing multiple spaces");
    }

    /**
     * Malformed regular expression should cause a {@link PatternSyntaxException}
     * to propagate out of {@code containsException}.
     */
    @Test
    void malformedRegexThrowsPatternSyntaxException() {
        Status s = mock(Status.class);
        when(s.getThrowable()).thenReturn(new IllegalArgumentException("any"));
        when(mockStatusManager.getCopyOfStatusList()).thenReturn(List.of(s));
        assertThrows(PatternSyntaxException.class, () -> statusUtil.containsException(IllegalArgumentException.class, "["), "Invalid regex must trigger PatternSyntaxException");
    }

    /**
     * Passing {@code null} as the exception type must result in a
     * {@link NullPointerException} because the implementation dereferences the
     * argument.
     */
    @Test
    void nullExceptionTypeThrowsNullPointerException() {
        Status s = mock(Status.class);
        when(s.getThrowable()).thenReturn(new IllegalArgumentException("msg"));
        when(mockStatusManager.getCopyOfStatusList()).thenReturn(List.of(s));
        assertThrows(NullPointerException.class, () -> statusUtil.containsException(null, null), "Null exception type should cause NullPointerException");
    }

    /**
     * Deep cause chain (three levels) where the innermost cause matches.
     */
    @Test
    void deepCauseChainMatch() {
        Throwable leaf = new IllegalArgumentException("deep");
        Throwable middle = new java.io.IOException("middle", leaf);
        Throwable top = new RuntimeException("top", middle);
        Status s = mock(Status.class);
        when(s.getThrowable()).thenReturn(top);
        when(mockStatusManager.getCopyOfStatusList()).thenReturn(List.of(s));
        boolean result = statusUtil.containsException(IllegalArgumentException.class, null);
        assertTrue(result, "Method must walk three levels of cause chain and find match");
    }

    /**
     * Multiple statuses where none match the requested exception type.
     */
    @Test
    void multipleStatusesNoneMatch() {
        Status s1 = mock(Status.class);
        when(s1.getThrowable()).thenReturn(new NullPointerException("np"));
        Status s2 = mock(Status.class);
        when(s2.getThrowable()).thenReturn(new IllegalStateException("state"));
        Status s3 = mock(Status.class);
        when(s3.getThrowable()).thenReturn(new RuntimeException("run"));
        when(mockStatusManager.getCopyOfStatusList()).thenReturn(List.of(s1, s2, s3));
        boolean result = statusUtil.containsException(IllegalArgumentException.class, ".*");
        assertFalse(result, "No status contains the searched exception type – should return false");
    }

    /**
     * The {@code StatusUtil} instance is created with a {@code null}
     * {@link StatusManager}.  Any call to {@code containsException} must
     * therefore throw a {@link NullPointerException}.
     */
    @Test
    void nullStatusManagerThrowsNullPointerException() {
        // Construct a StatusUtil whose internal 'sm' field is null
        StatusUtil utilWithNullSm = new StatusUtil((StatusManager) null);
        assertThrows(NullPointerException.class, () -> utilWithNullSm.containsException(IllegalArgumentException.class, null), "Calling containsException with a null StatusManager should NPE");
    }
}
