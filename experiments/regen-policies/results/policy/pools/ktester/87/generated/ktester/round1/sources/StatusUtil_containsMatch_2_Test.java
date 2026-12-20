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
    StatusManager // dependency of StatusUtil
    statusManager;

    @Mock
    Status // individual Status objects returned by the manager
    status1;

    @Mock
    Status status2;

    // class under test
    StatusUtil statusUtil;

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh instance of StatusUtil for each test,
        // injecting the mocked manager via the (assumed) constructor.
        statusUtil = new StatusUtil(statusManager);
    }

    @AfterEach
    void teardownAfterEach() {
        // Reset interactions with the mocks to keep tests independent
        clearInvocations(statusManager, status1, status2);
    }

    /**
     * Supplies the arguments for {@link #testContainsMatch_normalScenarios}.
     *
     * <p>Each argument consists of:
     * <ul>
     *   <li>regex to test</li>
     *   <li>list of status messages returned by the mocked manager</li>
     *   <li>expected boolean result</li>
     *   <li>a short description (used as test name)</li>
     * </ul>
     */
    private static Stream<Arguments> provideRegexMatchingScenarios() {
        return Stream.of(// empty status list – any regex yields false
        Arguments.of(".*", Collections.emptyList(), false, "Empty status list should return false"), // single status matches at start
        Arguments.of("^Error", List.of("Error initializing component"), true, "Single status matches regex at start"), // single status contains word but not at start – lookingAt() is false
        Arguments.of("initialize", List.of("Error initializing component"), false, "Word present but not at start should not match"), // multiple statuses, second one matches
        Arguments.of("^WARN", List.of("INFO: start", "WARN: low memory"), true, "Second status matches regex at start"), // empty message matches "^$"
        Arguments.of("^$", List.of("", "some other message"), true, "Empty message matches empty‑string regex"), // case‑sensitive mismatch
        Arguments.of("^error", List.of("Error occurred"), false, "Case‑sensitive regex does not match capitalised message"), // case‑insensitive match using inline flag
        Arguments.of("(?i)^error", List.of("Error occurred"), true, "Case‑insensitive regex matches message"));
    }

    @Test
    void whenStatusListIsEmpty_thenContainsMatchReturnsFalse() {
        // given
        when(statusManager.getCopyOfStatusList()).thenReturn(Collections.emptyList());
        // when
        boolean result = statusUtil.containsMatch(".*");
        // then
        assertFalse(result, "Empty status list should yield false");
        verify(statusManager).getCopyOfStatusList();
    }

    @Test
    void whenSingleStatusMatchesRegexAtStart_thenContainsMatchReturnsTrue() {
        // given
        when(status1.getMessage()).thenReturn("error occurred while processing");
        when(statusManager.getCopyOfStatusList()).thenReturn(List.of(status1));
        // when
        boolean result = statusUtil.containsMatch("error.*");
        // then
        assertTrue(result, "Status message starting with 'error' should match");
        verify(statusManager).getCopyOfStatusList();
        verify(status1).getMessage();
    }

    @Test
    void whenSingleStatusDoesNotMatchRegexAtStart_thenContainsMatchReturnsFalse() {
        // given
        when(status1.getMessage()).thenReturn("some error happened");
        when(statusManager.getCopyOfStatusList()).thenReturn(List.of(status1));
        // when
        boolean result = statusUtil.containsMatch("error.*");
        // then
        assertFalse(result, "Message not starting with the regex should not match");
        verify(statusManager).getCopyOfStatusList();
        verify(status1).getMessage();
    }

    @Test
    void whenMultipleStatusesOnlySecondMatches_thenContainsMatchReturnsTrue() {
        // given
        when(status1.getMessage()).thenReturn("info: all good");
        when(status2.getMessage()).thenReturn("critical failure detected");
        when(statusManager.getCopyOfStatusList()).thenReturn(Arrays.asList(status1, status2));
        // when
        boolean result = statusUtil.containsMatch("critical.*");
        // then
        assertTrue(result, "Second status matches the regex, should return true");
        verify(statusManager).getCopyOfStatusList();
        verify(status1).getMessage();
        verify(status2).getMessage();
    }

    @Test
    void whenNoStatusMatchesRegex_thenContainsMatchReturnsFalse() {
        // given
        when(status1.getMessage()).thenReturn("info: start");
        when(status2.getMessage()).thenReturn("warning: low memory");
        when(statusManager.getCopyOfStatusList()).thenReturn(Arrays.asList(status1, status2));
        // when
        boolean result = statusUtil.containsMatch("error.*");
        // then
        assertFalse(result, "No status message starts with the regex, should return false");
        verify(statusManager).getCopyOfStatusList();
        verify(status1).getMessage();
        verify(status2).getMessage();
    }

    /* --------------------------------------------------------------
     *  Parameterised tests for the normal (non‑exceptional) scenarios
     * -------------------------------------------------------------- */
    @ParameterizedTest(name = "[{index}] {3}")
    @MethodSource("provideRegexMatchingScenarios")
    void testContainsMatch_normalScenarios(String regex, List<String> statusMessages, boolean expectedResult, String description) {
        // Arrange ----------------------------------------------------
        // Create a mock Status for each message supplied by the test data
        List<Status> mockedStatuses = new ArrayList<>();
        for (String msg : statusMessages) {
            Status mockStatus = mock(Status.class);
            when(mockStatus.getMessage()).thenReturn(msg);
            mockedStatuses.add(mockStatus);
        }
        when(statusManager.getCopyOfStatusList()).thenReturn(mockedStatuses);
        // Act --------------------------------------------------------
        boolean actual = statusUtil.containsMatch(regex);
        // Assert -----------------------------------------------------
        assertEquals(expectedResult, actual, () -> "Regex '" + regex + "' on messages " + statusMessages + " should return " + expectedResult);
        verify(statusManager).getCopyOfStatusList();
        // Verify each status mock was queried exactly once
        mockedStatuses.forEach(s -> verify(s).getMessage());
    }

    @Test
    void whenRegexIsInvalid_thenPatternSyntaxExceptionIsThrown() {
        // Arrange
        when(statusManager.getCopyOfStatusList()).thenReturn(Collections.emptyList());
        // Act & Assert
        assertThrows(PatternSyntaxException.class, () -> statusUtil.containsMatch("["), "Invalid regex should cause Pattern.compile to throw PatternSyntaxException");
        verify(statusManager).getCopyOfStatusList();
    }

    @Test
    void whenRegexIsNull_thenNullPointerExceptionIsThrown() {
        // Arrange
        when(statusManager.getCopyOfStatusList()).thenReturn(Collections.emptyList());
        // Act & Assert
        assertThrows(NullPointerException.class, () -> statusUtil.containsMatch(null), "Passing null regex should result in NullPointerException from Pattern.compile");
        verify(statusManager).getCopyOfStatusList();
    }

    @Test
    void whenStatusManagerIsNull_thenNullPointerExceptionIsThrown() {
        // Create a StatusUtil instance without injecting a manager (sm will be null)
        StatusUtil utilWithNullManager = new StatusUtil((StatusManager) null);
        // Act & Assert
        assertThrows(NullPointerException.class, () -> utilWithNullManager.containsMatch("^anything"), "If internal StatusManager (sm) is null, calling containsMatch should throw NullPointerException");
    }
}
