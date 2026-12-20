package ch.qos.logback.core.status;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.*;
import java.util.*;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.*;
import java.util.regex.PatternSyntaxException;
import java.util.stream.Stream;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class StatusUtil_matchCount_Test {

    @Mock
    StatusManager mockStatusManager;

    @InjectMocks
    StatusUtil // will be constructed with the mocked StatusManager
    statusUtil;

    List<Status> statusList;

    @BeforeEach
    void setupBeforeEach() {
        // Prepare a mutable list that will be returned by the mock
        statusList = new ArrayList<>();
        // Use lenient stubbing so that tests which do not interact with the mock
        // (e.g., tests that pass a null regex or use a null StatusManager) do not
        // trigger UnnecessaryStubbingException.
        lenient().when(mockStatusManager.getCopyOfStatusList()).thenReturn(statusList);
        // create the object under test using the constructor that accepts a StatusManager
        statusUtil = new StatusUtil(mockStatusManager);
    }

    @AfterEach
    void teardownAfterEach() {
        // Clear interactions to avoid cross‑test interference
        clearInvocations(mockStatusManager);
        statusList.clear();
    }

    /**
     * Helper to create a Status mock with a specific message.
     */
    private Status mockStatusWithMessage(String message) {
        Status s = mock(Status.class);
        when(s.getMessage()).thenReturn(message);
        return s;
    }

    private static Stream<Arguments> basicMatchingProvider() {
        return // regex, expectedCount, description
        Stream.// regex, expectedCount, description
        of(Arguments.of("^Error", 2, "Two messages start with 'Error' (case‑sensitive)"), Arguments.of("^WARN", 0, "No message starts with 'WARN'"), Arguments.of(".*good$", 1, "Only 'Info: all good' ends with 'good' – leading '.*' allows lookingAt to succeed"), Arguments.of(".*", 3, "Wildcard matches every non‑null message"), Arguments.of("^$", 0, "Empty‑string regex does not match any non‑empty messages"));
    }

    @Test
    void matchCount_WithEmptyStatusList_ReturnsZero() {
        // Given: statusList is empty (already true from setup)
        // When
        int result = statusUtil.matchCount(".*");
        // Then
        assertEquals(0, result, "Empty status list should yield count 0");
        verify(mockStatusManager).getCopyOfStatusList();
    }

    @Test
    void matchCount_NoStatusMatchesRegex_ReturnsZero() {
        statusList.add(mockStatusWithMessage("alpha"));
        statusList.add(mockStatusWithMessage("beta"));
        statusList.add(mockStatusWithMessage("gamma"));
        int result = statusUtil.matchCount("^delta.*");
        assertEquals(0, result);
    }

    @Test
    void matchCount_SomeStatusesMatchRegex_ReturnsCorrectCount() {
        statusList.add(mockStatusWithMessage("error: something went wrong"));
        statusList.add(mockStatusWithMessage("info: all good"));
        statusList.add(mockStatusWithMessage("error: another failure"));
        statusList.add(mockStatusWithMessage("warning: watch out"));
        int result = statusUtil.matchCount("^error:.*");
        assertEquals(2, result, "Two status messages start with 'error:'");
    }

    @Test
    void matchCount_RegexMatchesPartialButNotFromStart_ReturnsZeroBecauseLookingAt() {
        statusList.add(mockStatusWithMessage("this is an error"));
        statusList.add(mockStatusWithMessage("error at start"));
        int result = statusUtil.matchCount("error");
        // Matcher.lookingAt() requires the match at the beginning of the string
        assertEquals(1, result, "Only the second message starts with 'error'");
    }

    @Test
    void matchCount_ComplexRegex_ReturnsExpectedCount() {
        statusList.add(mockStatusWithMessage("2021-12-01 12:00:00 INFO Starting"));
        statusList.add(mockStatusWithMessage("2021-12-01 12:01:00 WARN Disk low"));
        statusList.add(mockStatusWithMessage("2021-12-01 12:02:00 INFO Running"));
        int result = statusUtil.matchCount("^\\d{4}-\\d{2}-\\d{2} \\d{2}:\\d{2}:\\d{2} INFO.*");
        assertEquals(2, result);
    }

    @ParameterizedTest(name = "[{index}] regex=''{0}'' → expected={1} – {2}")
    @MethodSource("basicMatchingProvider")
    void matchCount_BasicScenarios(String regex, int expected, String _desc) {
        statusList.add(mockStatusWithMessage("Error initializing"));
        statusList.add(mockStatusWithMessage("Error: null pointer"));
        statusList.add(mockStatusWithMessage("Info: all good"));
        int result = statusUtil.matchCount(regex);
        assertEquals(expected, result);
    }

    @Test
    void matchCount_NullRegex_ThrowsNullPointerException() {
        assertThrows(NullPointerException.class, () -> statusUtil.matchCount(null), "Pattern.compile(null) should throw NullPointerException");
    }

    @Test
    void matchCount_EmptyRegex_MatchesAll() {
        statusList.add(mockStatusWithMessage("Error initializing"));
        statusList.add(mockStatusWithMessage("Error: null pointer"));
        statusList.add(mockStatusWithMessage("Info: all good"));
        int result = statusUtil.matchCount("");
        assertEquals(3, result, "Empty regex matches the start of any non‑null string");
    }

    @Test
    void matchCount_EmptyStatusList_ReturnsZero_ForAnyRegex() {
        int result = statusUtil.matchCount(".*");
        assertEquals(0, result);
    }

    @Test
    void matchCount_RegexMatchesEmptyMessage() {
        statusList.add(mockStatusWithMessage(""));
        statusList.add(mockStatusWithMessage("non‑empty"));
        statusList.add(mockStatusWithMessage("also non‑empty"));
        int result = statusUtil.matchCount("^$");
        assertEquals(1, result, "Only the empty message matches '^$'");
    }

    @Test
    void matchCount_InvalidRegex_ThrowsPatternSyntaxException() {
        assertThrows(PatternSyntaxException.class, () -> statusUtil.matchCount("(unclosed"), "Malformed regex should cause PatternSyntaxException");
    }

    @Test
    void matchCount_NullStatusManager_ThrowsNullPointerException() {
        // Create an instance with a null StatusManager (using the constructor that accepts a StatusManager)
        StatusUtil su = new StatusUtil((StatusManager) null);
        assertThrows(NullPointerException.class, () -> su.matchCount(".*"), "Calling matchCount when sm is null should throw NPE");
    }

    @Test
    void matchCount_StatusMessageIsNull_ThrowsNullPointerException() {
        Status nullMessageStatus = mock(Status.class);
        when(nullMessageStatus.getMessage()).thenReturn(null);
        statusList.add(nullMessageStatus);
        assertThrows(NullPointerException.class, () -> statusUtil.matchCount(".*"), "Matcher.matcher(null) should throw NPE");
    }

    @Test
    void matchCount_GoodDollar_NotAnchoredAtStart_ReturnsZero() {
        statusList.add(mockStatusWithMessage("Info: all good"));
        int result = statusUtil.matchCount("good$");
        assertEquals(0, result, "lookingAt requires match from index 0; 'good$' does not match at start");
    }

    @Test
    void matchCount_CaseSensitiveMismatch_ReturnsZero() {
        statusList.add(mockStatusWithMessage("Error initializing"));
        int result = statusUtil.matchCount("^error");
        assertEquals(0, result, "Regex is case‑sensitive; lower‑case '^error' does not match capitalized message");
    }

    @Test
    void matchCount_UnicodeRegex_MatchesUnicodeMessage() {
        statusList.add(mockStatusWithMessage("Ошибка при инициализации"));
        statusList.add(mockStatusWithMessage("Error initializing"));
        int result = statusUtil.matchCount("^Ошибка");
        assertEquals(1, result, "Unicode regex should match the corresponding Unicode message");
    }

    @Test
    void matchCount_StatusManagerReturnsNullList_ThrowsNullPointerException() {
        when(mockStatusManager.getCopyOfStatusList()).thenReturn(null);
        assertThrows(NullPointerException.class, () -> statusUtil.matchCount(".*"), "Iterating over a null list should throw NPE");
    }

    @Test
    void matchCount_ListContainsNullElement_ThrowsNullPointerException() {
        statusList.add(null);
        assertThrows(NullPointerException.class, () -> statusUtil.matchCount(".*"), "Calling getMessage() on a null Status should throw NPE");
    }
}
