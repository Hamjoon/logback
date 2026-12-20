package ch.qos.logback.core.status;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.CoreConstants;
import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.*;
import java.lang.reflect.Field;
import java.util.stream.Stream;
import static org.mockito.Mockito.*;

class StatusUtil_containsMatch_3_Test {

    private Context context;

    private StatusUtil statusUtil;

    @BeforeEach
    void setupBeforeEach() {
        // Fresh ContextBase for every test – the embedded StatusManager starts empty
        context = new ContextBase();
        statusUtil = new StatusUtil(context);
    }

    private static Stream<Arguments> basicDelegationProvider() {
        return Stream.of(// null regex → IllegalArgumentException
        Arguments.of(2, null, IllegalArgumentException.class), // empty regex → true (any message matches)
        Arguments.of(0, "", true));
    }

    private static Stream<Arguments> levelFilteringProvider() {
        return Stream.of(// no status ≥ level 5
        Arguments.of(5, ".*", false), // INFO level includes INFO message
        Arguments.of(0, "INFO", true), // WARN level includes WARN message
        Arguments.of(1, "WARN", true), // ERROR level excludes WARN
        Arguments.of(2, "WARN", false));
    }

    private static Stream<Arguments> regexSpecificsProvider() {
        return Stream.of(// case‑sensitive mismatch
        Arguments.of(0, "error", false), // exact case match
        Arguments.of(0, "Error", true), // escaped plus
        Arguments.of(0, "a\\+b", true), // wildcard with trailing literal
        Arguments.of(1, "WARN.*details", true), // anchors – message has extra text
        Arguments.of(0, "^INFO$", false));
    }

    /**
     * Verify that {@code containsMatch(int, String)} returns {@code true}
     * when a status with a level equal to or higher than the supplied level
     * matches the supplied regular expression.
     */
    @Test
    void shouldReturnTrueWhenMatchFoundAtOrAboveLevel() {
        // arrange – add an ERROR status whose message matches the regex
        String msg = "database connection failed";
        context.getStatusManager().add(new ErrorStatus(msg, this));
        // act
        boolean result = statusUtil.containsMatch(Status.ERROR, "database.*failed");
        // assert
        assertTrue(result, "Expected containsMatch to find a matching ERROR status");
    }

    /**
     * Verify that {@code containsMatch(int, String)} returns {@code false}
     * when a matching status exists but its level is lower than the required level.
     */
    @Test
    void shouldReturnFalseWhenMatchExistsButLevelTooLow() {
        // arrange – add an INFO status that matches the regex
        String msg = "startup complete";
        context.getStatusManager().add(new InfoStatus(msg, this));
        // act – ask for a match at WARN level (INFO is lower)
        boolean result = statusUtil.containsMatch(Status.WARN, "startup.*");
        // assert
        assertFalse(result, "Expected containsMatch to ignore a matching INFO status when WARN level is required");
    }

    /**
     * Verify that {@code containsMatch(int, String)} returns {@code false}
     * when no status message matches the supplied regular expression.
     */
    @Test
    void shouldReturnFalseWhenNoMessageMatchesRegex() {
        // arrange – add an ERROR status with a message that does NOT match the regex
        context.getStatusManager().add(new ErrorStatus("disk full", this));
        // act
        boolean result = statusUtil.containsMatch(Status.ERROR, "out of memory");
        // assert
        assertFalse(result, "Expected containsMatch to return false when no status matches the regex");
    }

    /**
     * Verify that {@code containsMatch(int, String)} works correctly when the
     * underlying list contains a reset marker (which should be ignored for matching).
     */
    @Test
    void shouldIgnoreResetMarkerDuringMatchSearch() {
        // arrange – add a reset marker and then a matching WARN status
        context.getStatusManager().add(new InfoStatus(CoreConstants.RESET_MSG_PREFIX, this));
        context.getStatusManager().add(new WarnStatus("configuration warning", this));
        // act
        boolean result = statusUtil.containsMatch(Status.WARN, "configuration.*");
        // assert
        assertTrue(result, "Expected containsMatch to find the WARN status despite the presence of a reset marker");
    }

    /**
     * 1. Basic delegation & null handling **
     */
    @ParameterizedTest(name = "[{index}] level={0}, regex={1} → expect {2}")
    @MethodSource("basicDelegationProvider")
    void testBasicDelegationAndNullHandling(int level, String regex, Object expected) {
        // Arrange: the default fixture adds a single INFO status ("INFO") automatically
        // (ContextBase creates a StatusManager with no entries; we add one INFO status here)
        context.getStatusManager().add(new InfoStatus("INFO", this));
        if (expected instanceof Class) {
            // Expect an exception
            Class<? extends Throwable> exClass = (Class<? extends Throwable>) expected;
            assertThrows(exClass, () -> statusUtil.containsMatch(level, regex));
        } else {
            // Expect a boolean result
            boolean result = statusUtil.containsMatch(level, regex);
            assertEquals(expected, result);
        }
    }

    /**
     * 2. Level filtering behavior **
     */
    @ParameterizedTest(name = "[{index}] level={0}, regex={1} → {2}")
    @MethodSource("levelFilteringProvider")
    void testLevelFilteringBehavior(int level, String regex, boolean expected) {
        // Populate manager with one INFO, one WARN, one ERROR status
        context.getStatusManager().add(new InfoStatus("INFO message", this));
        context.getStatusManager().add(new WarnStatus("WARN something details", this));
        context.getStatusManager().add(new ErrorStatus("ERROR occurred", this));
        boolean result = statusUtil.containsMatch(level, regex);
        assertEquals(expected, result);
    }

    /**
     * 3. Regex matching specifics **
     */
    @ParameterizedTest(name = "[{index}] level={0}, regex={1} → {2}")
    @MethodSource("regexSpecificsProvider")
    void testRegexMatchingSpecifics(int level, String regex, boolean expected) {
        // Add messages required for the specific cases
        // INFO level
        context.getStatusManager().add(new InfoStatus("Error occurred", this));
        // WARN level
        context.getStatusManager().add(new WarnStatus("WARN something details", this));
        // literal plus
        context.getStatusManager().add(new InfoStatus("a+b", this));
        boolean result = statusUtil.containsMatch(level, regex);
        assertEquals(expected, result);
    }

    /**
     * 4. Empty status list handling **
     */
    @Test
    void testEmptyStatusListReturnsFalse() {
        // No statuses are added – manager is empty
        boolean result = statusUtil.containsMatch(0, ".*");
        assertFalse(result, "When the StatusManager is empty any regex should yield false");
    }

    /**
     * 5. Invalid level handling **
     */
    @Test
    void testNegativeLevelThrowsIllegalArgumentException() {
        assertThrows(IllegalArgumentException.class, () -> statusUtil.containsMatch(-1, ".*"), "Negative level values must cause IllegalArgumentException");
    }

    /**
     * 6. Malformed regex handling **
     */
    @Test
    void testMalformedRegexPropagatesPatternSyntaxException() {
        assertThrows(java.util.regex.PatternSyntaxException.class, () -> statusUtil.containsMatch(0, "[unclosed"), "A syntactically invalid regex should throw PatternSyntaxException");
    }

    /**
     * 7. Null StatusManager handling **
     */
    @Test
    void testNullStatusManagerThrowsNullPointerException() throws Exception {
        // Construct a StatusUtil via reflection and force its sm field to null
        StatusUtil su = new StatusUtil(context);
        Field smField = StatusUtil.class.getDeclaredField("sm");
        smField.setAccessible(true);
        smField.set(su, null);
        assertThrows(NullPointerException.class, () -> su.containsMatch(0, ".*"), "When sm is null a NullPointerException should be thrown");
    }

    /**
     * 8. Null message in stored Status handling **
     */
    @Test
    void testNullMessageInStatusThrowsNullPointerException() {
        // Mock a Status with a null message and a valid level (INFO)
        Status nullMsgStatus = mock(Status.class);
        when(nullMsgStatus.getMessage()).thenReturn(null);
        when(nullMsgStatus.getLevel()).thenReturn(Status.INFO);
        // Add the mocked status to the manager
        context.getStatusManager().add(nullMsgStatus);
        // The matcher will be invoked with a null CharSequence → NPE
        assertThrows(NullPointerException.class, () -> statusUtil.containsMatch(0, ".*"), "A status with a null message should cause NullPointerException during matching");
    }
}
