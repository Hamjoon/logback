package ch.qos.logback.core.status;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.*;
import static org.mockito.Mockito.*;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.*;
import java.util.stream.Stream;
import java.util.regex.PatternSyntaxException;
import org.junit.jupiter.params.provider.Arguments;

@ExtendWith(MockitoExtension.class)
class StatusUtil_matchCount_Test {

    // ---------------------------------------------------------------------
    @Mock
    StatusManager // injected by MockitoExtension
    mockStatusManager;

    // the class we are testing
    StatusUtil statusUtil;

    @BeforeEach
    void setupBeforeEach() {
        // The real StatusUtil has a constructor that accepts a StatusManager.
        statusUtil = new StatusUtil(mockStatusManager);
    }

    @AfterEach
    void teardownAfterEach() {
        // Reset the mock to avoid cross‑test interference.
        reset(mockStatusManager);
    }

    // -----------------------------------------------------------------
    private static Stream<Arguments> typicalScenariosProvider() {
        return Stream.of(// regex, expectedCount, description
        Arguments.of("^Error", 2, "Two messages start with \"Error\" (\"Error initializing\", \"Error loading config\")."), Arguments.of("warning$", 0, "lookingAt() checks from the start, so suffix‑only regex matches nothing."), Arguments.of(".*", 3, "Wildcard matches any message; all three statuses are counted."), Arguments.of("^Info", 1, "Exactly one message starts with \"Info\"."));
    }

    @Test
    void matchCount_EmptyStatusList_ReturnsZero() {
        // given
        when(mockStatusManager.getCopyOfStatusList()).thenReturn(new ArrayList<>());
        // when
        int result = statusUtil.matchCount(".*");
        // then
        assertEquals(0, result, "Empty status list should yield a count of 0");
    }

    @Test
    void matchCount_NoMatchingMessages_ReturnsZero() {
        // given
        List<Status> statuses = new ArrayList<>();
        Status s1 = mock(Status.class);
        Status s2 = mock(Status.class);
        when(s1.getMessage()).thenReturn("first message");
        when(s2.getMessage()).thenReturn("second message");
        statuses.add(s1);
        statuses.add(s2);
        when(mockStatusManager.getCopyOfStatusList()).thenReturn(statuses);
        // when
        int result = statusUtil.matchCount("^ERROR.*");
        // then
        assertEquals(0, result, "No status messages start with 'ERROR', count should be 0");
    }

    @Test
    void matchCount_SomeMessagesMatch_ReturnsCorrectCount() {
        // given
        List<Status> statuses = new ArrayList<>();
        Status m1 = mock(Status.class);
        Status m2 = mock(Status.class);
        Status m3 = mock(Status.class);
        Status m4 = mock(Status.class);
        when(m1.getMessage()).thenReturn("ERROR - something failed");
        when(m2.getMessage()).thenReturn("WARN - a warning");
        when(m3.getMessage()).thenReturn("ERROR - another failure");
        when(m4.getMessage()).thenReturn("INFO - just info");
        statuses.add(m1);
        statuses.add(m2);
        statuses.add(m3);
        statuses.add(m4);
        when(mockStatusManager.getCopyOfStatusList()).thenReturn(statuses);
        // when
        int result = statusUtil.matchCount("^ERROR.*");
        // then
        assertEquals(2, result, "Two messages start with 'ERROR', count should be 2");
    }

    @Test
    void matchCount_RegexLookingAtOnlyMatchesFromStart_NotCountedIfLater() {
        // given
        List<Status> statuses = new ArrayList<>();
        Status s1 = mock(Status.class);
        Status s2 = mock(Status.class);
        Status s3 = mock(Status.class);
        // s1 matches from the start, s2 contains the word later, s3 does not contain it
        when(s1.getMessage()).thenReturn("FAILURE at step 1");
        when(s2.getMessage()).thenReturn("Step 2 FAILURE");
        when(s3.getMessage()).thenReturn("All good");
        statuses.add(s1);
        statuses.add(s2);
        statuses.add(s3);
        when(mockStatusManager.getCopyOfStatusList()).thenReturn(statuses);
        // when
        int result = statusUtil.matchCount("^FAILURE.*");
        // then
        // Only s1 should be counted because matcher.lookingAt() requires a match at the beginning
        assertEquals(1, result, "Only the message that starts with 'FAILURE' should be counted");
    }

    @Test
    void matchCount_ComplexRegex_MultipleMatches() {
        // given
        List<Status> statuses = new ArrayList<>();
        Status a = mock(Status.class);
        Status b = mock(Status.class);
        Status c = mock(Status.class);
        Status d = mock(Status.class);
        when(a.getMessage()).thenReturn("2021-12-01 10:00:00 - ERROR - something");
        when(b.getMessage()).thenReturn("2021-12-01 10:01:00 - WARN - something");
        when(c.getMessage()).thenReturn("2021-12-01 10:02:00 - ERROR - other");
        when(d.getMessage()).thenReturn("2021-12-01 10:03:00 - INFO - ok");
        statuses.add(a);
        statuses.add(b);
        statuses.add(c);
        statuses.add(d);
        when(mockStatusManager.getCopyOfStatusList()).thenReturn(statuses);
        // when
        // Regex that looks for a timestamp followed by " - ERROR"
        int result = statusUtil.matchCount("^\\d{4}-\\d{2}-\\d{2} \\d{2}:\\d{2}:\\d{2} - ERROR.*");
        // then
        assertEquals(2, result, "Two status messages match the complex timestamp‑ERROR pattern");
    }

    @ParameterizedTest(name = "[{index}] regex=''{0}'' → expected={1}")
    @MethodSource("typicalScenariosProvider")
    void matchCount_TypicalScenarios(String regex, int expected, String description) {
        // given – three Status objects with the messages described above
        List<Status> statuses = new ArrayList<>();
        Status s1 = mock(Status.class);
        Status s2 = mock(Status.class);
        Status s3 = mock(Status.class);
        when(s1.getMessage()).thenReturn("Error initializing");
        when(s2.getMessage()).thenReturn("Error loading config");
        when(s3.getMessage()).thenReturn("Info start");
        statuses.add(s1);
        statuses.add(s2);
        statuses.add(s3);
        when(mockStatusManager.getCopyOfStatusList()).thenReturn(statuses);
        // when
        int result = statusUtil.matchCount(regex);
        // then
        assertEquals(expected, result, description);
    }

    // -----------------------------------------------------------------
    @Test
    void matchCount_InvalidRegex_ThrowsPatternSyntaxException() {
        // given
        when(mockStatusManager.getCopyOfStatusList()).thenReturn(Collections.emptyList());
        // when / then
        assertThrows(PatternSyntaxException.class, () -> statusUtil.matchCount("[unclosed"), "Malformed regex should cause PatternSyntaxException to propagate");
    }

    @Test
    void matchCount_NullRegex_ThrowsNullPointerException() {
        // given
        when(mockStatusManager.getCopyOfStatusList()).thenReturn(Collections.emptyList());
        // when / then
        assertThrows(NullPointerException.class, () -> statusUtil.matchCount(null), "Passing null to Pattern.compile should result in NullPointerException");
    }

    @Test
    void matchCount_NullStatusManager_ThrowsNullPointerException() {
        // given – create a StatusUtil whose sm field is explicitly set to null
        // Cast null to StatusManager to disambiguate the constructor overloads
        statusUtil = new StatusUtil((StatusManager) null);
        // when / then
        assertThrows(NullPointerException.class, () -> statusUtil.matchCount(".*"), "When sm is null, invoking sm.getCopyOfStatusList() should throw NullPointerException");
    }

    @Test
    void matchCount_StatusMessageIsNull_ThrowsNullPointerException() {
        // given – a status that returns null from getMessage()
        Status nullMsgStatus = mock(Status.class);
        when(nullMsgStatus.getMessage()).thenReturn(null);
        when(mockStatusManager.getCopyOfStatusList()).thenReturn(Collections.singletonList(nullMsgStatus));
        // when / then
        assertThrows(NullPointerException.class, () -> statusUtil.matchCount(".*"), "Matcher.mather(null) should throw NullPointerException and be propagated");
    }
}
