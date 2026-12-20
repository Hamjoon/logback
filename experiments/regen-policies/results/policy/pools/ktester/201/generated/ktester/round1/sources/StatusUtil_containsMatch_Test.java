package ch.qos.logback.core.status;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.*;
import static org.mockito.Mockito.*;
import java.util.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.Arguments;
import java.lang.reflect.Field;
import java.util.stream.Stream;
import java.util.regex.PatternSyntaxException;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class StatusUtil_containsMatch_Test {

    @Mock
    StatusManager // mocked dependency
    mockStatusManager;

    // class under test
    StatusUtil statusUtil;

    @BeforeEach
    void setupBeforeEach() {
        // Initialise the class under test with the mocked manager.
        // The real StatusUtil has a constructor that accepts a StatusManager.
        statusUtil = new StatusUtil(mockStatusManager);
    }

    @AfterEach
    void teardownAfterEach() {
        // Reset interactions after each test to avoid cross‑test contamination.
        reset(mockStatusManager);
    }

    /**
     * Helper to create a mock {@link Status} with the given level and message.
     */
    private Status mockStatus(int level, String message) {
        Status s = mock(Status.class);
        when(s.getLevel()).thenReturn(level);
        // The message may not be used in every test (e.g., when the level does not match),
        // so we declare this stub as lenient to avoid UnnecessaryStubbingException.
        lenient().when(s.getMessage()).thenReturn(message);
        // The timestamp is not relevant for a threshold of 0, but we provide a
        // deterministic value to avoid accidental NPEs inside the filter implementation.
        when(s.getTimestamp()).thenReturn(System.currentTimeMillis());
        return s;
    }

    /**
     * Supplies arguments for {@link #shouldReturnExpectedResultForBasicScenarios}.
     */
    private static Stream<Arguments> basicScenariosProvider() {
        StatusUtil_containsMatch_Test helper = new StatusUtil_containsMatch_Test();
        // 1. Empty list → false
        List<Status> empty = Collections.emptyList();
        // 2. One matching status (level 2, message "Error while processing") → true
        List<Status> oneMatch = Collections.singletonList(helper.mockStatus(2, "Error while processing"));
        // 3. Same status but regex does not match → false
        // (reuse oneMatch)
        // 4. Level mismatch (requested 3, status level 2) → false
        // (reuse oneMatch)
        // 5. Three statuses, one of them matches level 2 and regex "Info.*" → true
        List<Status> threeStatuses = Arrays.asList(helper.mockStatus(1, "Debug"), helper.mockStatus(2, "Info start"), helper.mockStatus(2, "Other"));
        return Stream.of(Arguments.of(empty, 2, ".*", false, "Status list is empty; method should return false regardless of level or regex."), Arguments.of(oneMatch, 2, "Error.*", true, "One status with level 2 and message \"Error while processing\" is present. The regex matches at the start of the message, so the method returns true."), Arguments.of(oneMatch, 2, "Warning.*", false, "One status with level 2 and message \"Error while processing\" is present. The regex does not match the message, therefore the method returns false."), Arguments.of(oneMatch, 3, "Error.*", false, "One status with level 2 (different from requested level 3) and matching message is present. Since the level does not match, the method returns false."), Arguments.of(threeStatuses, 2, "Info.*", true, "Three statuses are present: (level=1, msg=\"Debug\"), (level=2, msg=\"Info start\"), (level=2, msg=\"Other\"). The second status matches both level and regex (lookingAt), so the method returns true."));
    }

    @Test
    void shouldReturnTrueWhenAStatusMatchesLevelAndRegex() {
        // given
        Status matchingStatus = mockStatus(Status.ERROR, "XML parsing failed at line 10");
        Status otherStatus = mockStatus(Status.INFO, "some info");
        List<Status> list = Arrays.asList(otherStatus, matchingStatus);
        when(mockStatusManager.getCopyOfStatusList()).thenReturn(list);
        // when
        boolean result = statusUtil.containsMatch(0L, Status.ERROR, "^XML parsing");
        // then
        assertTrue(result, "Method should return true when a status of the requested level matches the regex");
    }

    @Test
    void shouldReturnFalseWhenNoStatusHasTheRequestedLevel() {
        // given
        Status infoStatus = mockStatus(Status.INFO, "XML parsing failed");
        List<Status> list = Collections.singletonList(infoStatus);
        when(mockStatusManager.getCopyOfStatusList()).thenReturn(list);
        // when
        boolean result = statusUtil.containsMatch(0L, Status.ERROR, "XML parsing");
        // then
        assertFalse(result, "Method should return false when no status with the requested level is present");
    }

    @Test
    void shouldReturnFalseWhenLevelMatchesButRegexDoesNot() {
        // given
        Status errorStatus = mockStatus(Status.ERROR, "Database connection lost");
        List<Status> list = Collections.singletonList(errorStatus);
        when(mockStatusManager.getCopyOfStatusList()).thenReturn(list);
        // when
        boolean result = statusUtil.containsMatch(0L, Status.ERROR, "^XML parsing");
        // then
        assertFalse(result, "Method should return false when the level matches but the message does not satisfy the regex");
    }

    @Test
    void shouldReturnFalseWhenStatusListIsEmpty() {
        // given
        when(mockStatusManager.getCopyOfStatusList()).thenReturn(Collections.emptyList());
        // when
        boolean result = statusUtil.containsMatch(0L, Status.ERROR, ".*");
        // then
        assertFalse(result, "Method should return false for an empty status list");
    }

    @Test
    void shouldIgnoreStatusesWithDifferentLevelEvenIfRegexMatches() {
        // given
        Status infoMatching = mockStatus(Status.INFO, "XML parsing error");
        Status errorNonMatching = mockStatus(Status.ERROR, "Something else");
        List<Status> list = Arrays.asList(infoMatching, errorNonMatching);
        when(mockStatusManager.getCopyOfStatusList()).thenReturn(list);
        // when
        boolean result = statusUtil.containsMatch(0L, Status.ERROR, "^XML parsing");
        // then
        assertFalse(result, "Method should ignore statuses whose level does not equal the requested level");
    }

    /**
     * Parameterised test covering the basic scenarios described in the JSON test cases.
     */
    @ParameterizedTest(name = "{index}: {4}")
    @MethodSource("basicScenariosProvider")
    void shouldReturnExpectedResultForBasicScenarios(List<Status> statusList, int level, String regex, boolean expected, String description) {
        // given
        when(mockStatusManager.getCopyOfStatusList()).thenReturn(statusList);
        // when
        boolean result = statusUtil.containsMatch(0L, level, regex);
        // then
        assertEquals(expected, result, description);
    }

    /**
     * When the internal {@code sm} field is {@code null}, a {@link NullPointerException}
     * should be thrown while trying to call {@code sm.getCopyOfStatusList()}.
     */
    @Test
    void shouldThrowNPEWhenStatusManagerIsNull() throws Exception {
        // given – create a StatusUtil instance and force its 'sm' field to null via reflection
        StatusUtil su = new StatusUtil(mockStatusManager);
        Field smField = StatusUtil.class.getDeclaredField("sm");
        smField.setAccessible(true);
        smField.set(su, null);
        // when / then
        assertThrows(NullPointerException.class, () -> su.containsMatch(0L, 2, ".*"), "Expected NullPointerException when StatusUtil.sm is null");
    }

    /**
     * When {@link StatusManager#getCopyOfStatusList()} returns {@code null},
     * the subsequent call to {@code filterStatusListByTimeThreshold} receives a null
     * list and triggers a {@link NullPointerException}.
     */
    @Test
    void shouldThrowNPEWhenStatusListFromManagerIsNull() {
        // given
        when(mockStatusManager.getCopyOfStatusList()).thenReturn(null);
        // when / then
        assertThrows(NullPointerException.class, () -> statusUtil.containsMatch(0L, 2, ".*"), "Expected NullPointerException when StatusManager returns a null list");
    }

    /**
     * Passing a {@code null} regex to {@code Pattern.compile} must result in a
     * {@link NullPointerException}.
     */
    @Test
    void shouldThrowNPEWhenRegexIsNull() {
        // given
        when(mockStatusManager.getCopyOfStatusList()).thenReturn(Collections.emptyList());
        // when / then
        assertThrows(NullPointerException.class, () -> statusUtil.containsMatch(0L, 2, null), "Pattern.compile(null) should throw NullPointerException");
    }

    /**
     * An invalid regular expression should cause {@link PatternSyntaxException}
     * to be thrown by {@code Pattern.compile}.
     */
    @Test
    void shouldThrowPatternSyntaxExceptionForInvalidRegex() {
        // given
        when(mockStatusManager.getCopyOfStatusList()).thenReturn(Collections.emptyList());
        // when / then
        assertThrows(PatternSyntaxException.class, () -> statusUtil.containsMatch(0L, 2, "[unclosed"), "Invalid regex should trigger PatternSyntaxException");
    }

    /**
     * If a {@link Status} in the filtered list has a {@code null} message,
     * {@code Matcher#lookingAt()} will throw a {@link NullPointerException}
     * because {@code Pattern.matcher(null)} is illegal.
     */
    @Test
    void shouldThrowNPEWhenStatusMessageIsNull() {
        // given – a status with level 2 and a null message
        Status statusWithNullMsg = mock(Status.class);
        when(statusWithNullMsg.getLevel()).thenReturn(2);
        when(statusWithNullMsg.getMessage()).thenReturn(null);
        when(statusWithNullMsg.getTimestamp()).thenReturn(System.currentTimeMillis());
        when(mockStatusManager.getCopyOfStatusList()).thenReturn(Collections.singletonList(statusWithNullMsg));
        // when / then
        assertThrows(NullPointerException.class, () -> statusUtil.containsMatch(0L, 2, ".*"), "Matcher lookingAt on a null message should throw NullPointerException");
    }
}
