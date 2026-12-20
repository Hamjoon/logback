package ch.qos.logback.core.status;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.*;
import java.util.regex.PatternSyntaxException;
import java.util.stream.Stream;

@ExtendWith(MockitoExtension.class)
class StatusUtil_containsMatch_2_Test {

    @Mock
    StatusManager // mocked dependency
    sm;

    // class under test
    StatusUtil statusUtil;

    @BeforeEach
    void setupBeforeEach() {
        // create a fresh instance for each test
        statusUtil = new StatusUtil(sm);
    }

    // ---------- Positive matches ----------
    private static Stream<Arguments> positiveMatchProvider() {
        return Stream.of(// regex, first status message, expected true (immediate return)
        Arguments.of("^Error", "Error initializing component", true), // regex, first message (non‑matching), expected true, later messages that match
        Arguments.of("^WARN", "Info message", true, "WARN something happened"));
    }

    // ---------- Negative matches ----------
    private static Stream<Arguments> negativeMatchProvider() {
        return Stream.of(Arguments.of("^NotPresent", Arrays.asList("Info", "Warning", "Error")), Arguments.of(".*", Collections.singletonList("anything")));
    }

    @Test
    void containsMatchReturnsFalseWhenStatusListIsEmpty() {
        // given
        when(sm.getCopyOfStatusList()).thenReturn(new ArrayList<>());
        // when
        boolean result = statusUtil.containsMatch("anyRegex");
        // then
        assertFalse(result);
        verify(sm).getCopyOfStatusList();
    }

    @Test
    void containsMatchReturnsTrueWhenAStatusMessageMatchesRegexAtStart() {
        // given
        Status matchingStatus = mock(Status.class);
        when(matchingStatus.getMessage()).thenReturn("testMessage");
        List<Status> list = new ArrayList<>();
        list.add(matchingStatus);
        when(sm.getCopyOfStatusList()).thenReturn(list);
        // when
        boolean result = statusUtil.containsMatch("test");
        // then
        assertTrue(result);
        verify(sm).getCopyOfStatusList();
    }

    @Test
    void containsMatchReturnsFalseWhenNoMessageMatchesRegex() {
        // given
        Status status1 = mock(Status.class);
        when(status1.getMessage()).thenReturn("alpha");
        Status status2 = mock(Status.class);
        when(status2.getMessage()).thenReturn("beta");
        List<Status> list = new ArrayList<>();
        list.add(status1);
        list.add(status2);
        when(sm.getCopyOfStatusList()).thenReturn(list);
        // when
        boolean result = statusUtil.containsMatch("gamma");
        // then
        assertFalse(result);
        verify(sm).getCopyOfStatusList();
    }

    @Test
    void containsMatchUsesLookingAtSoOnlyPrefixMatchesAreConsidered() {
        // given
        Status status = mock(Status.class);
        // The word "test" appears, but not at the beginning
        when(status.getMessage()).thenReturn("some test message");
        List<Status> list = new ArrayList<>();
        list.add(status);
        when(sm.getCopyOfStatusList()).thenReturn(list);
        // when
        boolean result = statusUtil.containsMatch("test");
        // then
        // lookingAt() should return false because "test" is not at the start
        assertFalse(result);
        verify(sm).getCopyOfStatusList();
    }

    @ParameterizedTest(name = "[{index}] regex=''{0}'' expects true")
    @MethodSource("positiveMatchProvider")
    void containsMatchPositiveMatches(String regex, String firstMsg, boolean expected, String... laterMsgs) {
        // Build list: first message (non‑matching optional) + later messages that contain a match
        List<Status> list = new ArrayList<>();
        Status first = mock(Status.class);
        when(first.getMessage()).thenReturn(firstMsg);
        list.add(first);
        for (String msg : laterMsgs) {
            Status s = mock(Status.class);
            when(s.getMessage()).thenReturn(msg);
            list.add(s);
        }
        when(sm.getCopyOfStatusList()).thenReturn(list);
        boolean result = statusUtil.containsMatch(regex);
        assertEquals(expected, result);
        verify(sm).getCopyOfStatusList();
    }

    @ParameterizedTest(name = "[{index}] regex=''{0}'' expects false (except permissive pattern)")
    @MethodSource("negativeMatchProvider")
    void containsMatchNegativeMatches(String regex, List<String> messages) {
        List<Status> list = new ArrayList<>();
        for (String msg : messages) {
            Status s = mock(Status.class);
            when(s.getMessage()).thenReturn(msg);
            list.add(s);
        }
        when(sm.getCopyOfStatusList()).thenReturn(list);
        boolean result = statusUtil.containsMatch(regex);
        // For the permissive pattern ".*" we expect true, otherwise false
        boolean expected = ".*".equals(regex);
        assertEquals(expected, result);
        verify(sm).getCopyOfStatusList();
    }

    @Test
    @DisplayName("Edge case – empty status list returns false even with permissive regex")
    void edgeCaseEmptyStatusList() {
        when(sm.getCopyOfStatusList()).thenReturn(new ArrayList<>());
        boolean result = statusUtil.containsMatch(".*");
        assertFalse(result);
        verify(sm).getCopyOfStatusList();
    }

    @Test
    @DisplayName("Error handling – invalid regex propagates PatternSyntaxException")
    void errorInvalidRegex() {
        when(sm.getCopyOfStatusList()).thenReturn(Collections.emptyList());
        assertThrows(PatternSyntaxException.class, () -> statusUtil.containsMatch("[unclosed"));
        verify(sm).getCopyOfStatusList();
    }

    @Test
    @DisplayName("Error handling – null StatusManager leads to NullPointerException")
    void errorNullStatusManager() {
        // Construct StatusUtil with a null manager (cast to resolve ambiguous constructor)
        StatusUtil utilWithNullSm = new StatusUtil((StatusManager) null);
        assertThrows(NullPointerException.class, () -> utilWithNullSm.containsMatch(".*"));
    }

    @Test
    @DisplayName("Anchoring – pattern without caret matches start via lookingAt")
    void anchoringStartMatchWithoutCaret() {
        Status s = mock(Status.class);
        when(s.getMessage()).thenReturn("Error initializing component");
        when(sm.getCopyOfStatusList()).thenReturn(Collections.singletonList(s));
        boolean result = statusUtil.containsMatch("Error");
        assertTrue(result);
        verify(sm).getCopyOfStatusList();
    }

    @Test
    @DisplayName("Anchoring – pattern without caret does not match when word is not at start")
    void anchoringNonStartMatch() {
        Status s = mock(Status.class);
        when(s.getMessage()).thenReturn("Unexpected Error occurred");
        when(sm.getCopyOfStatusList()).thenReturn(Collections.singletonList(s));
        boolean result = statusUtil.containsMatch("Error");
        assertFalse(result);
        verify(sm).getCopyOfStatusList();
    }

    @Test
    @DisplayName("Case sensitivity – lower‑case pattern does not match capitalised message")
    void caseSensitivityMismatch() {
        Status s = mock(Status.class);
        when(s.getMessage()).thenReturn("Error something");
        when(sm.getCopyOfStatusList()).thenReturn(Collections.singletonList(s));
        boolean result = statusUtil.containsMatch("^error");
        assertFalse(result);
        verify(sm).getCopyOfStatusList();
    }

    @Test
    @DisplayName("Case sensitivity – inline flag makes pattern case‑insensitive")
    void caseSensitivityWithFlag() {
        Status s = mock(Status.class);
        when(s.getMessage()).thenReturn("Error something");
        when(sm.getCopyOfStatusList()).thenReturn(Collections.singletonList(s));
        boolean result = statusUtil.containsMatch("(?i)^error");
        assertTrue(result);
        verify(sm).getCopyOfStatusList();
    }

    @Test
    @DisplayName("Empty regex pattern matches any message (lookingAt succeeds)")
    void emptyRegexMatchesAnyMessage() {
        Status s = mock(Status.class);
        when(s.getMessage()).thenReturn("Anything");
        when(sm.getCopyOfStatusList()).thenReturn(Collections.singletonList(s));
        boolean result = statusUtil.containsMatch("");
        assertTrue(result);
        verify(sm).getCopyOfStatusList();
    }

    @Test
    @DisplayName("Null message handling – Pattern.matcher(null) throws NullPointerException")
    void nullMessageThrowsNPE() {
        Status s = mock(Status.class);
        when(s.getMessage()).thenReturn(null);
        when(sm.getCopyOfStatusList()).thenReturn(Collections.singletonList(s));
        assertThrows(NullPointerException.class, () -> statusUtil.containsMatch(".*"));
        verify(sm).getCopyOfStatusList();
    }

    @Test
    @DisplayName("Null status element in list triggers NullPointerException")
    void nullStatusElementInList() {
        List<Status> list = new ArrayList<>();
        // deliberately insert null
        list.add(null);
        when(sm.getCopyOfStatusList()).thenReturn(list);
        assertThrows(NullPointerException.class, () -> statusUtil.containsMatch(".*"));
        verify(sm).getCopyOfStatusList();
    }

    @Test
    @DisplayName("Unicode characters – regex \\p{L}+ matches Cyrillic prefix")
    void unicodeCharactersMatch() {
        Status s = mock(Status.class);
        // "Error in the system" in Russian
        when(s.getMessage()).thenReturn("Ошибка в системе");
        when(sm.getCopyOfStatusList()).thenReturn(Collections.singletonList(s));
        boolean result = statusUtil.containsMatch("^\\p{L}+");
        assertTrue(result);
        verify(sm).getCopyOfStatusList();
    }

    @Test
    @DisplayName("Whitespace anchoring – leading spaces required but not present")
    void whitespaceAnchoringFails() {
        Status s = mock(Status.class);
        when(s.getMessage()).thenReturn("Error without leading space");
        when(sm.getCopyOfStatusList()).thenReturn(Collections.singletonList(s));
        boolean result = statusUtil.containsMatch("^\\s+Error");
        assertFalse(result);
        verify(sm).getCopyOfStatusList();
    }

    @Test
    @DisplayName("Error handling – null regex argument throws NullPointerException")
    void nullRegexThrowsNPE() {
        when(sm.getCopyOfStatusList()).thenReturn(Collections.emptyList());
        assertThrows(NullPointerException.class, () -> statusUtil.containsMatch(null));
        verify(sm).getCopyOfStatusList();
    }

    @Test
    @DisplayName("Error handling – StatusManager returns null list causing NPE")
    void nullStatusListFromManager() {
        when(sm.getCopyOfStatusList()).thenReturn(null);
        assertThrows(NullPointerException.class, () -> statusUtil.containsMatch(".*"));
        verify(sm).getCopyOfStatusList();
    }

    @Test
    @DisplayName("Error handling – StatusManager throws unchecked exception which propagates")
    void statusManagerThrowsRuntimeException() {
        when(sm.getCopyOfStatusList()).thenThrow(new IllegalStateException("boom"));
        IllegalStateException ex = assertThrows(IllegalStateException.class, () -> statusUtil.containsMatch(".*"));
        assertEquals("boom", ex.getMessage());
        verify(sm).getCopyOfStatusList();
    }

    @Test
    @DisplayName("Error handling – Status#getMessage() throws RuntimeException which propagates")
    void statusGetMessageThrowsRuntimeException() {
        Status s = mock(Status.class);
        when(s.getMessage()).thenThrow(new RuntimeException("message failure"));
        when(sm.getCopyOfStatusList()).thenReturn(Collections.singletonList(s));
        RuntimeException ex = assertThrows(RuntimeException.class, () -> statusUtil.containsMatch(".*"));
        assertEquals("message failure", ex.getMessage());
        verify(sm).getCopyOfStatusList();
    }
}
