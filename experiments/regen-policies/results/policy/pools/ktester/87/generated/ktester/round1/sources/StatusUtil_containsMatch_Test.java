package ch.qos.logback.core.status;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.*;
import java.util.*;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.regex.PatternSyntaxException;
import java.util.stream.Stream;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class StatusUtil_containsMatch_Test {

    @Mock
    StatusManager // mocked dependency
    mockStatusManager;

    // the class under test – constructed with the mocked manager
    StatusUtil statusUtil;

    // a reusable list that the mocked manager will return
    List<Status> statusList;

    @BeforeEach
    void setupBeforeEach() {
        // initialise the list that the mock will return
        statusList = new ArrayList<>();
        // stub the manager to return our mutable list
        when(mockStatusManager.getCopyOfStatusList()).thenReturn(statusList);
        // create the util with the mocked manager
        statusUtil = new StatusUtil(mockStatusManager);
    }

    @AfterEach
    void teardownAfterEach() {
        // Reset the mock after each test to avoid cross‑test interference
        reset(mockStatusManager);
    }

    /**
     * When the status list is empty the method must return {@code false}
     * regardless of the supplied level/regex.
     */
    @Test
    void emptyListShouldReturnFalse() {
        long threshold = 0L;
        int level = Status.INFO;
        String regex = ".*";
        boolean result = statusUtil.containsMatch(threshold, level, regex);
        assertFalse(result, "Empty status list should never match");
        verify(mockStatusManager, times(1)).getCopyOfStatusList();
    }

    /**
     * A status with the requested level and a message that matches the regex
     * (lookingAt) should cause the method to return {@code true}.
     */
    @Test
    void matchingStatusShouldReturnTrue() {
        Status matchingStatus = mock(Status.class);
        when(matchingStatus.getLevel()).thenReturn(Status.WARN);
        when(matchingStatus.getMessage()).thenReturn("XML parsing error at line 10");
        statusList.add(matchingStatus);
        long threshold = 0L;
        int level = Status.WARN;
        String regex = "XML parsing.*";
        boolean result = statusUtil.containsMatch(threshold, level, regex);
        assertTrue(result, "Should find a matching status");
        verify(matchingStatus, atLeastOnce()).getLevel();
        verify(matchingStatus, atLeastOnce()).getMessage();
    }

    /**
     * If a status has a different level than the one we are looking for,
     * the method must ignore it and return {@code false}.
     */
    @Test
    void differentLevelShouldBeIgnored() {
        Status status = mock(Status.class);
        // not the level we ask for
        when(status.getLevel()).thenReturn(Status.ERROR);
        // this stubbing is not exercised – mark it lenient
        lenient().when(status.getMessage()).thenReturn("XML parsing failed");
        statusList.add(status);
        long threshold = 0L;
        int level = Status.WARN;
        String regex = "XML parsing.*";
        boolean result = statusUtil.containsMatch(threshold, level, regex);
        assertFalse(result, "Status with a different level must not match");
        verify(status, atLeastOnce()).getLevel();
        // getMessage should never be called because the level check fails first
        verify(status, never()).getMessage();
    }

    /**
     * When the level matches but the message does not satisfy the regex,
     * the method must return {@code false}.
     */
    @Test
    void levelMatchesButRegexDoesNot() {
        Status status = mock(Status.class);
        when(status.getLevel()).thenReturn(Status.INFO);
        when(status.getMessage()).thenReturn("some unrelated message");
        statusList.add(status);
        long threshold = 0L;
        int level = Status.INFO;
        String regex = "XML parsing.*";
        boolean result = statusUtil.containsMatch(threshold, level, regex);
        assertFalse(result, "Regex mismatch should lead to false");
        verify(status, atLeastOnce()).getLevel();
        verify(status, atLeastOnce()).getMessage();
    }

    // --------------------------------------------------------------------- //
    @Test
    void matchFoundWhenStatusIsNewerThanThreshold() {
        Status status = mock(Status.class);
        when(status.getLevel()).thenReturn(2);
        when(status.getMessage()).thenReturn("Error occurred");
        statusList.add(status);
        long threshold = 1000L;
        int level = 2;
        String regex = "Error.*";
        try (MockedStatic<StatusUtil> mocked = mockStatic(StatusUtil.class)) {
            mocked.when(() -> StatusUtil.filterStatusListByTimeThreshold(anyList(), eq(threshold))).thenAnswer(invocation -> invocation.getArgument(0));
            boolean result = statusUtil.containsMatch(threshold, level, regex);
            assertTrue(result, "Expected true because a matching, recent status exists");
        }
        verify(status, atLeastOnce()).getLevel();
        verify(status, atLeastOnce()).getMessage();
    }

    // --------------------------------------------------------------------- //
    @Test
    void noMatchWhenAllStatusesHaveDifferentLevel() {
        for (int i = 0; i < 3; i++) {
            Status s = mock(Status.class);
            when(s.getLevel()).thenReturn(2);
            // not exercised – lenient
            lenient().when(s.getMessage()).thenReturn("Warn something " + i);
            statusList.add(s);
        }
        long threshold = 0L;
        // looking for WARN (1) but statuses are ERROR (2)
        int level = 1;
        String regex = "Warn.*";
        boolean result = statusUtil.containsMatch(threshold, level, regex);
        assertFalse(result, "No status has the requested level, should return false");
    }

    // --------------------------------------------------------------------- //
    @Test
    void noMatchWhenRegexDoesNotMatchMessage() {
        Status status = mock(Status.class);
        when(status.getLevel()).thenReturn(2);
        when(status.getMessage()).thenReturn("Error: something went wrong");
        statusList.add(status);
        long threshold = 0L;
        int level = 2;
        String regex = "^Fatal";
        boolean result = statusUtil.containsMatch(threshold, level, regex);
        assertFalse(result, "Message does not start with 'Fatal', should return false");
    }

    // --------------------------------------------------------------------- //
    @Test
    void patternSyntaxExceptionIsPropagated() {
        Status status = mock(Status.class);
        when(status.getLevel()).thenReturn(2);
        // not exercised – lenient
        lenient().when(status.getMessage()).thenReturn("Error");
        statusList.add(status);
        long threshold = 0L;
        int level = 2;
        String regex = "[unclosed";
        assertThrows(PatternSyntaxException.class, () -> statusUtil.containsMatch(threshold, level, regex), "PatternSyntaxException should be thrown for invalid regex");
    }

    // --------------------------------------------------------------------- //
    @Test
    void olderStatusIsFilteredOutByThreshold() {
        Status oldStatus = mock(Status.class);
        when(oldStatus.getLevel()).thenReturn(2);
        // not exercised – lenient
        lenient().when(oldStatus.getMessage()).thenReturn("Error happened");
        statusList.add(oldStatus);
        long threshold = 2000L;
        int level = 2;
        String regex = "Error.*";
        try (MockedStatic<StatusUtil> mocked = mockStatic(StatusUtil.class)) {
            mocked.when(() -> StatusUtil.filterStatusListByTimeThreshold(anyList(), eq(threshold))).thenReturn(Collections.emptyList());
            boolean result = statusUtil.containsMatch(threshold, level, regex);
            assertFalse(result, "Filtered‑out status should lead to false");
        }
    }

    // --------------------------------------------------------------------- //
    @Test
    void nullRegexThrowsNullPointerException() {
        Status status = mock(Status.class);
        when(status.getLevel()).thenReturn(2);
        // not exercised – lenient
        lenient().when(status.getMessage()).thenReturn("Error");
        statusList.add(status);
        long threshold = 0L;
        int level = 2;
        String regex = null;
        assertThrows(NullPointerException.class, () -> statusUtil.containsMatch(threshold, level, regex), "Passing null regex must result in NPE");
    }

    // --------------------------------------------------------------------- //
    @Test
    void nullMessageInStatusCausesNPE() {
        Status status = mock(Status.class);
        when(status.getLevel()).thenReturn(2);
        when(status.getMessage()).thenReturn(null);
        statusList.add(status);
        long threshold = 0L;
        int level = 2;
        String regex = "Error.*";
        assertThrows(NullPointerException.class, () -> statusUtil.containsMatch(threshold, level, regex), "Matcher on a null message should throw NPE");
    }

    // --------------------------------------------------------------------- //
    @Test
    void negativeThresholdDoesNotFilterAnything() {
        Status status = mock(Status.class);
        when(status.getLevel()).thenReturn(1);
        when(status.getMessage()).thenReturn("Warn: something");
        statusList.add(status);
        // negative – should keep all entries
        long threshold = -100L;
        int level = 1;
        String regex = "Warn.*";
        boolean result = statusUtil.containsMatch(threshold, level, regex);
        assertTrue(result, "Negative threshold should not filter out matching status");
    }

    // --------------------------------------------------------------------- //
    @Test
    void statusExactlyOnThresholdIsKept() {
        Status status = mock(Status.class);
        when(status.getLevel()).thenReturn(3);
        when(status.getMessage()).thenReturn("Info: all good");
        statusList.add(status);
        long threshold = 5000L;
        int level = 3;
        String regex = "Info.*";
        try (MockedStatic<StatusUtil> mocked = mockStatic(StatusUtil.class)) {
            mocked.when(() -> StatusUtil.filterStatusListByTimeThreshold(anyList(), eq(threshold))).thenAnswer(invocation -> invocation.getArgument(0));
            boolean result = statusUtil.containsMatch(threshold, level, regex);
            assertTrue(result, "Status on the exact threshold boundary must be considered");
        }
    }

    // --------------------------------------------------------------------- //
    @Test
    void anyMessageMatchesWildcardRegex() {
        Status status = mock(Status.class);
        when(status.getLevel()).thenReturn(2);
        when(status.getMessage()).thenReturn("Anything at all");
        statusList.add(status);
        long threshold = 0L;
        int level = 2;
        String regex = ".*";
        boolean result = statusUtil.containsMatch(threshold, level, regex);
        assertTrue(result, "Wildcard regex should match any message");
    }

    // --------------------------------------------------------------------- //
    @Test
    void iteratesUntilFirstMatchingStatusFound() {
        // first status: correct level but non‑matching message
        Status first = mock(Status.class);
        when(first.getLevel()).thenReturn(2);
        when(first.getMessage()).thenReturn("Info: not critical");
        // second status: matches both level and regex
        Status second = mock(Status.class);
        when(second.getLevel()).thenReturn(2);
        when(second.getMessage()).thenReturn("Critical failure in module X");
        statusList.add(first);
        statusList.add(second);
        long threshold = 0L;
        int level = 2;
        String regex = "Critical.*";
        boolean result = statusUtil.containsMatch(threshold, level, regex);
        assertTrue(result, "Method should return true when a later entry matches");
        verify(first, atLeastOnce()).getLevel();
        // level matches, so getMessage *is* called – we verify it was accessed
        verify(first, atLeastOnce()).getMessage();
        verify(second, atLeastOnce()).getLevel();
        verify(second, atLeastOnce()).getMessage();
    }

    // --------------------------------------------------------------------- //
    @Test
    void returnsFalseWhenRequestedLevelIsAbsent() {
        for (int lvl : new int[] { 1, 2 }) {
            Status s = mock(Status.class);
            when(s.getLevel()).thenReturn(lvl);
            // not exercised – lenient
            lenient().when(s.getMessage()).thenReturn("Error something");
            statusList.add(s);
        }
        long threshold = 0L;
        // not present
        int level = 5;
        String regex = "Error.*";
        boolean result = statusUtil.containsMatch(threshold, level, regex);
        assertFalse(result, "No status with level 5 – should return false");
    }

    // --------------------------------------------------------------------- //
    @Test
    void regexEscapedSpecialCharsMatchesLiterally() {
        Status status = mock(Status.class);
        when(status.getLevel()).thenReturn(2);
        when(status.getMessage()).thenReturn("[Error] disk full");
        statusList.add(status);
        long threshold = 0L;
        int level = 2;
        String regex = "\\Q[Error]\\E.*";
        boolean result = statusUtil.containsMatch(threshold, level, regex);
        assertTrue(result, "Escaped regex should match the literal text");
    }

    // --------------------------------------------------------------------- //
    @Test
    void nullStatusManagerCausesNPE() throws Exception {
        StatusUtil util = new StatusUtil(mockStatusManager);
        java.lang.reflect.Field smField = StatusUtil.class.getDeclaredField("sm");
        smField.setAccessible(true);
        smField.set(util, null);
        long threshold = 0L;
        int level = 2;
        String regex = ".*";
        assertThrows(NullPointerException.class, () -> util.containsMatch(threshold, level, regex), "Calling containsMatch with a null StatusManager should NPE");
    }

    // --------------------------------------------------------------------- //
    @Test
    void nullListReturnedFromManagerLeadsToNPE() {
        when(mockStatusManager.getCopyOfStatusList()).thenReturn(null);
        long threshold = 0L;
        int level = 1;
        String regex = "Info.*";
        assertThrows(NullPointerException.class, () -> statusUtil.containsMatch(threshold, level, regex), "Null list from manager should cause NPE inside filter method");
    }

    // --------------------------------------------------------------------- //
    @Test
    void nullElementInStatusListCausesNPE() {
        statusList.add(null);
        long threshold = 0L;
        int level = 3;
        String regex = "Warn.*";
        assertThrows(NullPointerException.class, () -> statusUtil.containsMatch(threshold, level, regex), "Iterating over a null status element should NPE");
    }

    // --------------------------------------------------------------------- //
    @Test
    void filterMethodThrowsIllegalArgumentExceptionIsPropagated() {
        Status status = mock(Status.class);
        when(status.getLevel()).thenReturn(2);
        // not exercised – lenient
        lenient().when(status.getMessage()).thenReturn("Error");
        statusList.add(status);
        long threshold = -1L;
        int level = 2;
        String regex = "Error.*";
        try (MockedStatic<StatusUtil> mocked = mockStatic(StatusUtil.class)) {
            mocked.when(() -> StatusUtil.filterStatusListByTimeThreshold(anyList(), eq(threshold))).thenThrow(new IllegalArgumentException("negative threshold not allowed"));
            assertThrows(IllegalArgumentException.class, () -> statusUtil.containsMatch(threshold, level, regex), "IllegalArgumentException from filter method must propagate");
        }
    }
}
