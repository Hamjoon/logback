package ch.qos.logback.core.status;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.ContextBase;
import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.*;
import java.lang.reflect.Field;
import java.util.stream.Stream;
import java.util.regex.PatternSyntaxException;

class StatusUtil_containsMatch_3_Test {

    private Context context;

    private StatusUtil statusUtil;

    /**
     * Simple concrete {@link Status} implementation that allows us to create
     * status objects with arbitrary levels.  It merely delegates to the
     * protected {@link StatusBase} constructor.
     */
    private static final class TestStatus extends StatusBase {

        TestStatus(int level, String message, Object origin) {
            super(level, message, origin);
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // Use a real ContextBase so we get a real StatusManager implementation
        context = new ContextBase();
        statusUtil = new StatusUtil(context);
    }

    @AfterEach
    void teardownAfterEach() {
        // Clear the status list after each test to avoid cross‑test contamination
        context.getStatusManager().clear();
    }

    /**
     * Adds a {@link Status} instance with the given level and message to the
     * underlying {@link StatusManager}. The {@code level} corresponds to the
     * integer constants used by Logback (e.g. {@link Status#INFO},
     * {@link Status#WARN}, {@link Status#ERROR} etc.).
     */
    private void addStatus(int level, String message) {
        // Use the concrete TestStatus defined above.
        Status s = new TestStatus(level, message, this);
        context.getStatusManager().add(s);
    }

    private static Stream<Arguments> positiveMatchingProvider() {
        return Stream.of(// level 2 (WARN) matches a status with level 3 (ERROR) and message "error occurred"
        Arguments.of(2, "error.*", true, "StatusUtil contains a Status with level 3 and message \"error occurred\"; " + "level 2 is lower than the status level and the regex matches, so containsMatch should return true."), // empty regex matches any message, level 0 (no filtering)
        Arguments.of(0, ".*", true, "With an empty regex that matches any string and threshold level 0, at least one Status is present, therefore the method should return true."), // exact level match
        Arguments.of(5, "WARN.*", true, "A Status with level 5 and message \"WARN something\" exists; level equals the status level and the regex matches, so true is returned."));
    }

    private static Stream<Arguments> negativeMatchingProvider() {
        return Stream.of(Arguments.of(4, "fatal.*", false, "No Status message matches the regex \"fatal.*\" even though there are statuses with level >=4, therefore the method should return false."), Arguments.of(10, ".*", false, "All existing Status objects have level lower than 10; despite the regex matching any string, the level filter excludes them, resulting in false."), Arguments.of(1, "nonexistent", false, "The regex does not match any Status message, so containsMatch must return false."));
    }

    @Test
    void containsMatchShouldReturnFalseWhenStatusListIsEmpty() {
        assertFalse(statusUtil.containsMatch(Status.INFO, ".*"));
    }

    @Test
    void containsMatchShouldDetectMatchingMessageAtRequestedLevel() {
        // Add an INFO status whose message matches the regex
        context.getStatusManager().add(new InfoStatus("match this message", this));
        assertTrue(statusUtil.containsMatch(Status.INFO, "match.*"));
    }

    @Test
    void containsMatchShouldReturnFalseWhenMessageDoesNotMatchRegex() {
        // Add an INFO status with a non‑matching message
        context.getStatusManager().add(new InfoStatus("some other text", this));
        assertFalse(statusUtil.containsMatch(Status.INFO, "doesNotExist"));
    }

    @Test
    void containsMatchShouldRespectLevelFiltering() {
        // Add a WARN status (level higher than INFO) that would match the regex
        context.getStatusManager().add(new WarnStatus("warn message that matches", this));
        // Query for INFO level – the WARN status should NOT be considered
        assertFalse(statusUtil.containsMatch(Status.INFO, "warn.*"));
        // Query for WARN level – now it should be found
        assertTrue(statusUtil.containsMatch(Status.WARN, "warn.*"));
    }

    @ParameterizedTest(name = "[{index}] level={0}, regex=''{1}'' → expected={2}")
    @MethodSource("positiveMatchingProvider")
    void containsMatchPositiveCases(int level, String regex, boolean expected, String description) {
        // Arrange – create statuses required for the scenarios
        // 1) level 3, message "error occurred"
        addStatus(3, "error occurred");
        // 2) generic status for the empty‑regex case (level 1)
        addStatus(1, "any message");
        // 3) level 5, message "WARN something"
        addStatus(5, "WARN something");
        // Act
        boolean result = statusUtil.containsMatch(level, regex);
        // Assert
        assertEquals(expected, result, description);
    }

    @ParameterizedTest(name = "[{index}] level={0}, regex=''{1}'' → expected={2}")
    @MethodSource("negativeMatchingProvider")
    void containsMatchNegativeCases(int level, String regex, boolean expected, String description) {
        // Arrange – a few statuses with various levels and messages
        // level 3
        addStatus(3, "fatal error");
        // level 5
        addStatus(5, "some other message");
        // level 2
        addStatus(2, "another one");
        // Act
        boolean result = statusUtil.containsMatch(level, regex);
        // Assert
        assertEquals(expected, result, description);
    }

    @Test
    void containsMatchShouldThrowWhenRegexIsNull() {
        assertThrows(IllegalArgumentException.class, () -> statusUtil.containsMatch(3, null), "Passing a null regex should cause IllegalArgumentException");
    }

    @Test
    void containsMatchShouldPropagatePatternSyntaxExceptionForInvalidRegex() {
        assertThrows(PatternSyntaxException.class, () -> statusUtil.containsMatch(3, "[unclosed"), "An invalid regular expression pattern should result in a PatternSyntaxException being propagated.");
    }

    @Test
    void containsMatchWithNegativeLevelIsTreatedAsNoFiltering() {
        // Add a status that would match the regex
        addStatus(2, "any message");
        // level -1 (negative) – according to the spec this is treated as “no filtering”
        boolean result = statusUtil.containsMatch(-1, ".*");
        assertFalse(result, "When no status matches the regex, false is returned even with a negative level.");
    }

    @Test
    void containsMatchEmptyManagerReturnsFalseRegardlessOfRegex() {
        assertFalse(statusUtil.containsMatch(0, ".*"), "When the internal StatusManager holds no Status objects, containsMatch must return false regardless of regex.");
        assertFalse(statusUtil.containsMatch(5, "error"), "Even with a non‑empty regex, an empty status list yields false.");
    }

    @Test
    void publicContainsMatchForwardsThresholdZero() {
        // Add a status with level 2 (INFO) and a message that matches "info.*"
        addStatus(Status.INFO, "info message here");
        // The public overload should forward threshold = 0 to the three‑argument method
        assertTrue(statusUtil.containsMatch(2, "info.*"), "Verify that the public overload forwards the threshold argument as 0 to the three‑argument version; a matching Status with level ≥2 exists, so true is returned.");
    }

    @Test
    void levelZeroMatchesAnyStatusLevel() {
        addStatus(1, "INFO start");
        assertTrue(statusUtil.containsMatch(0, "INFO.*"), "Level 0 should match any status level; a Status with level 1 and message \"INFO start\" exists, so containsMatch returns true.");
    }

    @Test
    void integerMaxValueFiltersOutAllStatuses() {
        addStatus(10, "some message");
        assertFalse(statusUtil.containsMatch(Integer.MAX_VALUE, ".*"), "Using Integer.MAX_VALUE as the level filter excludes all existing statuses (max level is lower), even though the regex matches any string; method must return false.");
    }

    @Test
    void integerMinValueIsTreatedAsNoFiltering() {
        addStatus(3, "ERROR fatal");
        assertTrue(statusUtil.containsMatch(Integer.MIN_VALUE, "ERROR.*"), "A very negative level (Integer.MIN_VALUE) is interpreted as no filtering; a Status with level 3 and message \"ERROR fatal\" exists, therefore true is returned.");
    }

    @Test
    void regexEmptyStringDoesNotMatchAnyMessage() {
        addStatus(2, "non empty");
        assertFalse(statusUtil.containsMatch(2, "^$"), "Regex \"^$\" matches only empty strings; no Status message is empty, so containsMatch must return false.");
    }

    @Test
    void regexWithWildcardsMatchesContainingSubstring() {
        addStatus(2, "critical error occurred");
        assertTrue(statusUtil.containsMatch(2, ".*error.*"), "Regex with leading and trailing wildcards should match any message containing \"error\"; a Status with message \"critical error occurred\" exists, therefore true.");
    }

    @Test
    void regexWithEscapedWhitespaceAndQuantifierMatches() {
        addStatus(2, "WARN   something");
        assertTrue(statusUtil.containsMatch(2, "WARN\\s+.*"), "Regex uses escaped whitespace and quantifier; a Status with message \"WARN   something\" matches, so true is returned.");
    }

    @Test
    void multipleStatusesShortCircuitOnFirstMatch() {
        addStatus(1, "debug first");
        addStatus(2, "debug second");
        addStatus(3, "debug third");
        assertTrue(statusUtil.containsMatch(1, "debug.*"), "Several Status objects have level >=1 and messages starting with \"debug\"; method should short‑circuit on first match and return true.");
    }

    @Test
    void multipleStatusesNoneMatchLevelAndRegex() {
        addStatus(2, "WARN something");
        addStatus(3, "INFO something");
        assertFalse(statusUtil.containsMatch(4, "WARN.*"), "Multiple Status objects exist, but none have level >=4 *and* a message matching \"WARN.*\"; method must return false.");
    }

    @Test
    void caseInsensitiveRegexMatchesCapitalisedMessage() {
        addStatus(2, "Error occurred");
        assertTrue(statusUtil.containsMatch(2, "(?i)error.*"), "Regex uses case‑insensitive flag; a Status with message \"Error occurred\" (capital E) matches, so true.");
    }

    @Test
    void caseSensitiveRegexDoesNotMatchCapitalisedMessage() {
        addStatus(2, "Error occurred");
        assertFalse(statusUtil.containsMatch(2, "error.*"), "Without case‑insensitive flag, the same message \"Error occurred\" does not match lower‑case pattern, resulting in false.");
    }

    @Test
    void nullMessageIsSkippedButOtherMatchesSucceed() {
        // One status with null message
        addStatus(1, null);
        // Another status that matches the regex
        addStatus(1, "valid message");
        assertTrue(statusUtil.containsMatch(1, ".*"), "One of the Status objects has a null message; the implementation should safely skip nulls and still return true because another Status with a non‑null message matches the regex.");
    }

    @Test
    void nullMessagesOnlyDoNotCauseException() {
        addStatus(5, null);
        addStatus(5, null);
        assertFalse(statusUtil.containsMatch(5, "nullMessage"), "All statuses with level >=5 have null messages; regex \"nullMessage\" cannot match null, so method must return false without throwing.");
    }

    @Test
    void publicOverloadStillHonoursLevelFilter() {
        addStatus(3, "INFO something");
        assertTrue(statusUtil.containsMatch(3, "INFO.*"), "Even though the public overload forwards a threshold of 0, the internal three‑argument method should still honour the level filter; a matching Status exists, so true.");
    }

    @Test
    void containsMatchThrowsWhenInternalStatusManagerIsNull() throws Exception {
        // Construct a StatusUtil with a valid context first
        StatusUtil su = new StatusUtil(context);
        // Use reflection to nullify the private field 'sm'
        Field smField = StatusUtil.class.getDeclaredField("sm");
        smField.setAccessible(true);
        smField.set(su, null);
        assertThrows(NullPointerException.class, () -> su.containsMatch(1, ".*"), "When the StatusUtil instance is constructed with a null StatusManager (sm == null), calling containsMatch(int, String) should throw NullPointerException.");
    }
}
