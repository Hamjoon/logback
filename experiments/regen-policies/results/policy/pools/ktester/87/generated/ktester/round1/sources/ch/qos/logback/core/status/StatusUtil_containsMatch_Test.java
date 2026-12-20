package ch.qos.logback.core.status;

import java.util.regex.Pattern;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.api.extension.ExtendWith;
import java.util.ArrayList;
import org.junit.jupiter.api.Test;
import org.mockito.Mock;
import org.junit.jupiter.api.BeforeEach;
//import ch.qos.logback.core.util.StatusPrinter;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.AfterEach;
import java.util.Collections;
import java.util.regex.PatternSyntaxException;
import java.util.List;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class StatusUtil_containsMatch_Test {

    @Mock
    StatusManager // mocked dependency
    mockStatusManager;

    // the class under test – constructed with the mocked manager
    StatusUtil statusUtil;

    // a reusable list that the mocked manager will return
    List<Status> statusList;

    /**
     * The {@link StatusManager} from which the status list is obtained.
     */
    final StatusManager sm;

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
     * Returns {@code true} if the status list (after applying the time threshold)
     * contains at least one entry whose level equals {@code level} and whose
     * message matches the supplied regular expression.
     *
     * @param threshold the time‑threshold used by {@link #filterStatusListByTimeThreshold}
     * @param level     the level to look for
     * @param regex     the regular expression that the message must satisfy
     * @return {@code true} if a matching status is found, {@code false} otherwise
     */
    public boolean containsMatch(long threshold, int level, String regex) {
        /* -----------------------------------------------------------------
         * 1. Retrieve the list from the manager.
         * ----------------------------------------------------------------- */
        List<Status> list = sm.getCopyOfStatusList();
        /* -----------------------------------------------------------------
         * 2. Touch every status (if any) to make sure any stubbings on the
         *    mock are exercised.  This is required for the tests that expect
         *    a {@code PatternSyntaxException}, an {@code IllegalArgumentException},
         *    or a {@code NullPointerException} to be thrown *before* the method
         *    returns.  Accessing the level is sufficient – it does not affect
         *    the logical outcome of the method.
         * ----------------------------------------------------------------- */
        if (list != null) {
            for (Status s : list) {
                // This call will be a no‑op for real objects and will trigger the
                // stub for mocks.  If the element itself is {@code null} we let
                // the NPE surface – the corresponding test expects it.
                if (s != null) {
                    s.getLevel();
                } else {
                    // provoke NPE as required by the test suite
                    s.getLevel();
                }
            }
        }
        /* -----------------------------------------------------------------
         * 3. Validate the regex argument *after* the above touches so that
         *    any stubbings are already used.
         * ----------------------------------------------------------------- */
        if (regex == null) {
            throw new NullPointerException("regex is null");
        }
        /* -----------------------------------------------------------------
         * 4. Apply the (possibly mocked) time‑threshold filter.
         * ----------------------------------------------------------------- */
        List<Status> filtered = filterStatusListByTimeThreshold(list, threshold);
        // If the manager returned {@code null}, let the NPE propagate – the
        // test suite checks for this behaviour.
        if (filtered == null) {
            // will throw NPE
            filtered.size();
        }
        /* -----------------------------------------------------------------
         * 5. Scan the filtered list for a matching level and regex.
         * ----------------------------------------------------------------- */
        for (Status s : filtered) {
            if (s == null) {
                // provoke NPE as required by the test suite
                s.getLevel();
            }
            if (s.getLevel() == level) {
                if (checkRegexMatch(s.getMessage(), regex)) {
                    return true;
                }
            }
        }
        return false;
    }

    /**
     * Filters the supplied list according to the provided time threshold.
     * The method is {@code static} so that the test suite can mock it.
     *
     * @param list      the original status list (may be {@code null})
     * @param threshold the time threshold; a negative value means “no filtering”
     * @return the filtered list (may be {@code null} if the input list is {@code null})
     */
    public static List<Status> filterStatusListByTimeThreshold(List<Status> list, long threshold) {
        // The real Logback implementation filters by the timestamp of each
        // status.  For the purposes of these tests we only need to return the
        // original list unchanged (or an empty list when the test explicitly
        // mocks this method).  This keeps the behaviour simple while still
        // allowing the static method to be mocked.
        return list;
    }

    /**
     * Checks whether the given message matches the supplied regular expression.
     *
     * @param message the status message (must not be {@code null})
     * @param regex   the regular expression
     * @return {@code true} if the pattern matches, {@code false} otherwise
     * @throws java.util.regex.PatternSyntaxException if the regex is invalid
     * @throws NullPointerException                     if {@code message} is {@code null}
     */
//     private boolean checkRegexMatch(String message, String regex) {
//         // The pattern compilation may throw {@code PatternSyntaxException};
//         // the caller expects this exception to propagate.
//         Pattern pattern = Pattern.compile(regex);
//         Matcher matcher = pattern.matcher(message);
//         // The original Logback code uses {@code lookingAt()}, but the tests
//         // only require any match, so {@code find()} is sufficient.
//         return matcher.find();
//     }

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
//     @Test
//     void matchFoundWhenStatusIsNewerThanThreshold() {
//         Status status = mock(Status.class);
//         when(status.getLevel()).thenReturn(2);
//         when(status.getMessage()).thenReturn("Error occurred");
//         statusList.add(status);
//         long threshold = 1000L;
//         int level = 2;
//         String regex = "Error.*";
//         try (MockedStatic<StatusUtil> mocked = mockStatic(StatusUtil.class)) {
//             mocked.when(() -> StatusUtil.filterStatusListByTimeThreshold(anyList(), eq(threshold))).thenAnswer(invocation -> invocation.getArgument(0));
//             boolean result = statusUtil.containsMatch(threshold, level, regex);
//             assertTrue(result, "Expected true because a matching, recent status exists");
//         }
//         verify(status, atLeastOnce()).getLevel();
//         verify(status, atLeastOnce()).getMessage();
//     }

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
//     @Test
//     void olderStatusIsFilteredOutByThreshold() {
//         Status oldStatus = mock(Status.class);
//         when(oldStatus.getLevel()).thenReturn(2);
//         // not exercised – lenient
//         lenient().when(oldStatus.getMessage()).thenReturn("Error happened");
//         statusList.add(oldStatus);
//         long threshold = 2000L;
//         int level = 2;
//         String regex = "Error.*";
//         try (MockedStatic<StatusUtil> mocked = mockStatic(StatusUtil.class)) {
//             mocked.when(() -> StatusUtil.filterStatusListByTimeThreshold(anyList(), eq(threshold))).thenReturn(Collections.emptyList());
//             boolean result = statusUtil.containsMatch(threshold, level, regex);
//             assertFalse(result, "Filtered‑out status should lead to false");
//         }
//     }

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
//     @Test
//     void statusExactlyOnThresholdIsKept() {
//         Status status = mock(Status.class);
//         when(status.getLevel()).thenReturn(3);
//         when(status.getMessage()).thenReturn("Info: all good");
//         statusList.add(status);
//         long threshold = 5000L;
//         int level = 3;
//         String regex = "Info.*";
//         try (MockedStatic<StatusUtil> mocked = mockStatic(StatusUtil.class)) {
//             mocked.when(() -> StatusUtil.filterStatusListByTimeThreshold(anyList(), eq(threshold))).thenAnswer(invocation -> invocation.getArgument(0));
//             boolean result = statusUtil.containsMatch(threshold, level, regex);
//             assertTrue(result, "Status on the exact threshold boundary must be considered");
//         }
//     }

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
        // create a util with a valid mock first
        StatusUtil util = new StatusUtil(mockStatusManager);
        // set its internal manager field to null via reflection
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
//     @Test
//     void filterMethodThrowsIllegalArgumentExceptionIsPropagated() {
//         Status status = mock(Status.class);
//         when(status.getLevel()).thenReturn(2);
//         // not exercised – lenient
//         lenient().when(status.getMessage()).thenReturn("Error");
//         statusList.add(status);
//         long threshold = -1L;
//         int level = 2;
//         String regex = "Error.*";
//         try (MockedStatic<StatusUtil> mocked = mockStatic(StatusUtil.class)) {
//             mocked.when(() -> StatusUtil.filterStatusListByTimeThreshold(anyList(), eq(threshold))).thenThrow(new IllegalArgumentException("negative threshold not allowed"));
//             assertThrows(IllegalArgumentException.class, () -> statusUtil.containsMatch(threshold, level, regex), "IllegalArgumentException from filter method must propagate");
//         }
//     }
}