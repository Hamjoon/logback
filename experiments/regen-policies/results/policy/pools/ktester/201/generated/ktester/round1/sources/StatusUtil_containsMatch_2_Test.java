package ch.qos.logback.core.status;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.*;
import static org.mockito.Mockito.*;
import java.util.ArrayList;
import java.util.List;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import java.lang.reflect.Constructor;
import java.util.regex.PatternSyntaxException;
import java.util.stream.Stream;
import org.junit.jupiter.params.provider.Arguments;
import org.mockito.junit.jupiter.MockitoExtension;
import org.mockito.junit.jupiter.MockitoSettings;
import org.mockito.quality.Strictness;

@ExtendWith(MockitoExtension.class)
@MockitoSettings(strictness = Strictness.LENIENT)
class StatusUtil_containsMatch_2_Test {

    @Mock
    StatusManager mockStatusManager;

    // The class under test
    StatusUtil statusUtil;

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh instance of StatusUtil for each test,
        // injecting the mocked StatusManager.
        statusUtil = new StatusUtil(mockStatusManager);
    }

    @AfterEach
    void teardownAfterEach() {
        // Reset mocks to avoid interference between tests
        clearInvocations(mockStatusManager);
    }

    /**
     * Supplies test data for {@link #shouldReturnExpectedResultForVariousRegex}.
     *
     * Each entry contains:
     * <ul>
     *   <li>regex to test</li>
     *   <li>expected boolean result</li>
     *   <li>list of status messages that the mocked manager will return</li>
     * </ul>
     */
    private static Stream<Arguments> provideRegexAndExpected() {
        return Stream.of(// matches at the beginning – should be true
        Arguments.of("^Error", true, List.of("Error while processing", "Info: all good")), // regex without ^ – still matches at start of second message
        Arguments.of("Error", true, List.of("Info: all good", "Error occurred")), // matches third element only
        Arguments.of("^WARN", true, List.of("Info", "Debug", "WARN: disk space low")), // empty string message matches "^$"
        Arguments.of("^$", true, List.of("Something", "")), // no message starts with "warning" – should be false
        Arguments.of("warning", false, List.of("Info: all good", "Error: problem")), // empty status list – false
        Arguments.of(".*", false, List.of()));
    }

    /**
     * When the status list contains a message that starts with the given regex,
     * {@code containsMatch} should return {@code true}.
     */
    @Test
    void shouldReturnTrueWhenMessageMatchesRegex() {
        // given
        String regex = "hello.*";
        Status matchingStatus = mock(Status.class);
        when(matchingStatus.getMessage()).thenReturn("hello world");
        List<Status> statusList = new ArrayList<>();
        statusList.add(matchingStatus);
        when(mockStatusManager.getCopyOfStatusList()).thenReturn(statusList);
        // when
        boolean result = statusUtil.containsMatch(regex);
        // then
        assertTrue(result, "Expected containsMatch to return true for a matching message");
        // sanity check that the manager was consulted
        verify(mockStatusManager).getCopyOfStatusList();
    }

    /**
     * When none of the status messages match the regex, the method should return {@code false}.
     */
    @Test
    void shouldReturnFalseWhenNoMessageMatchesRegex() {
        // given
        String regex = "error\\d+";
        Status status1 = mock(Status.class);
        Status status2 = mock(Status.class);
        when(status1.getMessage()).thenReturn("info: all good");
        when(status2.getMessage()).thenReturn("warning: something odd");
        List<Status> statusList = new ArrayList<>();
        statusList.add(status1);
        statusList.add(status2);
        when(mockStatusManager.getCopyOfStatusList()).thenReturn(statusList);
        // when
        boolean result = statusUtil.containsMatch(regex);
        // then
        assertFalse(result, "Expected containsMatch to return false when no message matches the regex");
        verify(mockStatusManager).getCopyOfStatusList();
    }

    /**
     * An empty status list should also result in {@code false}.
     */
    @Test
    void shouldReturnFalseForEmptyStatusList() {
        // given
        String regex = ".*";
        when(mockStatusManager.getCopyOfStatusList()).thenReturn(new ArrayList<>());
        // when
        boolean result = statusUtil.containsMatch(regex);
        // then
        assertFalse(result, "Expected containsMatch to return false for an empty status list");
        verify(mockStatusManager).getCopyOfStatusList();
    }

    /**
     * Parameterised test that verifies the boolean result of {@code containsMatch}
     * for a variety of regular expressions and status‑message setups.
     */
    @ParameterizedTest(name = "{index} ⇒ regex=''{0}'', expected={1}")
    @MethodSource("provideRegexAndExpected")
    void shouldReturnExpectedResultForVariousRegex(String regex, boolean expected, List<String> messages) {
        // -----------------------------------------------------------------
        // GIVEN – a list of Status objects whose messages are defined by the
        // test data provider.
        // -----------------------------------------------------------------
        List<Status> statusList = new ArrayList<>();
        for (String msg : messages) {
            Status status = mock(Status.class);
            // Use lenient stubbing so that unused stubs (e.g., when the first
            // status already matches) do not trigger UnnecessaryStubbingException.
            lenient().when(status.getMessage()).thenReturn(msg);
            statusList.add(status);
        }
        when(mockStatusManager.getCopyOfStatusList()).thenReturn(statusList);
        // -----------------------------------------------------------------
        // WHEN
        // -----------------------------------------------------------------
        boolean result = statusUtil.containsMatch(regex);
        // -----------------------------------------------------------------
        // THEN
        // -----------------------------------------------------------------
        assertEquals(expected, result, () -> "containsMatch returned unexpected result for regex '" + regex + "'");
        verify(mockStatusManager).getCopyOfStatusList();
    }

    /**
     * When {@code StatusUtil.sm} is {@code null}, a {@link NullPointerException}
     * should be thrown when the method tries to invoke {@code sm.getCopyOfStatusList()}.
     */
    @Test
    void shouldThrowNpeWhenStatusManagerIsNull() throws Exception {
        // -----------------------------------------------------------------
        // GIVEN – construct a StatusUtil instance with a null StatusManager.
        // -----------------------------------------------------------------
        Constructor<StatusUtil> ctor = StatusUtil.class.getDeclaredConstructor(StatusManager.class);
        ctor.setAccessible(true);
        // Pass null so the internal 'sm' field stays null.
        StatusUtil utilWithNullSm = ctor.newInstance((StatusManager) null);
        // -----------------------------------------------------------------
        // WHEN / THEN
        // -----------------------------------------------------------------
        assertThrows(NullPointerException.class, () -> utilWithNullSm.containsMatch("any"), "Expected NullPointerException when StatusUtil.sm is null");
    }

    /**
     * An invalid regular expression should cause {@link PatternSyntaxException}
     * to be thrown before any interaction with {@code StatusManager}.
     */
    @Test
    void shouldThrowPatternSyntaxExceptionForInvalidRegex() {
        // -----------------------------------------------------------------
        // GIVEN – a syntactically incorrect regex
        // -----------------------------------------------------------------
        String invalidRegex = "[unclosed";
        // -----------------------------------------------------------------
        // WHEN / THEN
        // -----------------------------------------------------------------
        assertThrows(PatternSyntaxException.class, () -> statusUtil.containsMatch(invalidRegex), "Expected PatternSyntaxException for an invalid regex");
        // No interaction with the mock manager should have happened
        verifyNoInteractions(mockStatusManager);
    }

    /**
     * Passing {@code null} as the regex argument should result in a
     * {@link NullPointerException} from {@link Pattern#compile(String)}.
     */
    @Test
    void shouldThrowNpeWhenRegexIsNull() {
        // -----------------------------------------------------------------
        // GIVEN – null regex
        // -----------------------------------------------------------------
        String nullRegex = null;
        // -----------------------------------------------------------------
        // WHEN / THEN
        // -----------------------------------------------------------------
        assertThrows(NullPointerException.class, () -> statusUtil.containsMatch(nullRegex), "Expected NullPointerException when regex argument is null");
        verifyNoInteractions(mockStatusManager);
    }
}
