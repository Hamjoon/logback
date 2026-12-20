package ch.qos.logback.core.status;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.*;
import java.util.regex.PatternSyntaxException;
import java.util.stream.Stream;
import org.junit.jupiter.params.provider.Arguments;

@ExtendWith(MockitoExtension.class)
class StatusUtil_matchCount_Test {

    // -------------------------------------------------------------------------
    @Mock
    StatusManager // injected by Mockito
    mockStatusManager;

    // the class we are testing
    StatusUtil statusUtil;

    @BeforeEach
    void setupBeforeEach() {
        // Build the object under test using the mocked manager.
        // The constructor that accepts a StatusManager exists in the production code.
        statusUtil = new StatusUtil(mockStatusManager);
    }

    @AfterEach
    void teardownAfterEach() {
        // Reset interactions with the mock to keep each test isolated.
        reset(mockStatusManager);
    }

    private static Stream<Arguments> regexCountProvider() {
        return Stream.of(Arguments.of("^Error", 1), Arguments.of("^Info", 1), Arguments.of("^Warning", 1), Arguments.of(".*", 3), Arguments.of("^NonExisting", 0));
    }

    @Test
    void matchCount_shouldReturnNumberOfStatusesMatchingRegex() {
        // given
        Status s1 = mock(Status.class);
        Status s2 = mock(Status.class);
        Status s3 = mock(Status.class);
        when(s1.getMessage()).thenReturn("error: something failed");
        when(s2.getMessage()).thenReturn("warning: be careful");
        when(s3.getMessage()).thenReturn("error: another failure");
        List<Status> statusList = Arrays.asList(s1, s2, s3);
        when(mockStatusManager.getCopyOfStatusList()).thenReturn(statusList);
        // when
        int result = statusUtil.matchCount("^error");
        // then
        assertEquals(2, result, "Two status messages start with \"error\"");
    }

    @Test
    void matchCount_shouldReturnZeroWhenNoStatusMatchesRegex() {
        // given
        Status s1 = mock(Status.class);
        Status s2 = mock(Status.class);
        when(s1.getMessage()).thenReturn("info: all good");
        when(s2.getMessage()).thenReturn("debug: details");
        when(mockStatusManager.getCopyOfStatusList()).thenReturn(Arrays.asList(s1, s2));
        // when
        int result = statusUtil.matchCount("^error");
        // then
        assertEquals(0, result, "No status message starts with \"error\"");
    }

    @Test
    void matchCount_shouldUseMatcherLookingAtBehaviour() {
        // given – a regex that matches the beginning of a message
        Status s1 = mock(Status.class);
        Status s2 = mock(Status.class);
        when(s1.getMessage()).thenReturn("InfoStatus: started");
        when(s2.getMessage()).thenReturn("SomeInfoStatus: later");
        when(mockStatusManager.getCopyOfStatusList()).thenReturn(Arrays.asList(s1, s2));
        // when – regex that looks for "Info" at the start
        int result = statusUtil.matchCount("^Info");
        // then – only the first status matches because Matcher.lookingAt() checks the start
        assertEquals(1, result, "Only the first status message starts with \"Info\"");
    }

    @Test
    void matchCount_matchingMessages_group() {
        // Status list: "Error initializing", "Error loading config", "Info startup"
        Status s1 = mock(Status.class);
        Status s2 = mock(Status.class);
        Status s3 = mock(Status.class);
        when(s1.getMessage()).thenReturn("Error initializing");
        when(s2.getMessage()).thenReturn("Error loading config");
        when(s3.getMessage()).thenReturn("Info startup");
        when(mockStatusManager.getCopyOfStatusList()).thenReturn(Arrays.asList(s1, s2, s3));
        int result = statusUtil.matchCount("^Error");
        assertEquals(2, result, "Two messages start with \"Error\"");
    }

    @Test
    void matchCount_nonMatchingMessages_group() {
        // Status list: "Info start", "Debug details", "Error failure"
        Status s1 = mock(Status.class);
        Status s2 = mock(Status.class);
        Status s3 = mock(Status.class);
        when(s1.getMessage()).thenReturn("Info start");
        when(s2.getMessage()).thenReturn("Debug details");
        when(s3.getMessage()).thenReturn("Error failure");
        when(mockStatusManager.getCopyOfStatusList()).thenReturn(Arrays.asList(s1, s2, s3));
        int result = statusUtil.matchCount("^WARN");
        assertEquals(0, result, "No message starts with \"WARN\"");
    }

    @Test
    void matchCount_emptyStatusList_group() {
        when(mockStatusManager.getCopyOfStatusList()).thenReturn(Collections.emptyList());
        int result = statusUtil.matchCount(".*");
        assertEquals(0, result, "Empty list should yield count 0");
    }

    @Test
    void matchCount_invalidRegexPattern_group() {
        // Pattern.compile should throw PatternSyntaxException before any iteration.
        assertThrows(PatternSyntaxException.class, () -> statusUtil.matchCount("*invalid["), "Invalid regex must cause PatternSyntaxException");
    }

    @Test
    void matchCount_nullStatusManager_group() {
        // Construct a StatusUtil with a null manager.
        StatusUtil suWithNullManager = new StatusUtil((StatusManager) null);
        assertThrows(NullPointerException.class, () -> suWithNullManager.matchCount(".*"), "Calling matchCount with null StatusManager should throw NPE");
    }

    @Test
    void matchCount_emptyRegexMatchesAll_group() {
        // List of three messages
        Status s1 = mock(Status.class);
        Status s2 = mock(Status.class);
        Status s3 = mock(Status.class);
        when(s1.getMessage()).thenReturn("Error initializing");
        when(s2.getMessage()).thenReturn("Info startup");
        when(s3.getMessage()).thenReturn("Warning low memory");
        when(mockStatusManager.getCopyOfStatusList()).thenReturn(Arrays.asList(s1, s2, s3));
        int result = statusUtil.matchCount("");
        assertEquals(3, result, "Empty regex matches every message");
    }

    @Test
    void matchCount_nullRegex_group() {
        assertThrows(NullPointerException.class, () -> statusUtil.matchCount(null), "Passing null regex should result in NPE from Pattern.compile");
    }

    @Test
    void matchCount_statusWithNullMessage_group() {
        Status s = mock(Status.class);
        when(s.getMessage()).thenReturn(null);
        when(mockStatusManager.getCopyOfStatusList()).thenReturn(Collections.singletonList(s));
        assertThrows(NullPointerException.class, () -> statusUtil.matchCount("^Error"), "Matcher.matcher(null) should throw NPE");
    }

    @Test
    void matchCount_regexMatchesEntireMessage_group() {
        Status s1 = mock(Status.class);
        Status s2 = mock(Status.class);
        Status s3 = mock(Status.class);
        when(s1.getMessage()).thenReturn("Info startup");
        when(s2.getMessage()).thenReturn("Info shutdown");
        when(s3.getMessage()).thenReturn("Error failure");
        when(mockStatusManager.getCopyOfStatusList()).thenReturn(Arrays.asList(s1, s2, s3));
        int result = statusUtil.matchCount("^Info startup$");
        assertEquals(1, result, "Only the exact message should match");
    }

    @Test
    void matchCount_caseSensitivity_group() {
        // Messages are capitalised "Error ..."
        Status s1 = mock(Status.class);
        Status s2 = mock(Status.class);
        when(s1.getMessage()).thenReturn("Error initializing");
        when(s2.getMessage()).thenReturn("Error loading config");
        when(mockStatusManager.getCopyOfStatusList()).thenReturn(Arrays.asList(s1, s2));
        int result = statusUtil.matchCount("^error");
        assertEquals(0, result, "Regex is case‑sensitive by default");
    }

    @Test
    void matchCount_regexWithDigits_group() {
        // Messages with leading year digits
        Status s1 = mock(Status.class);
        Status s2 = mock(Status.class);
        Status s3 = mock(Status.class);
        when(s1.getMessage()).thenReturn("2021-01-01 start");
        when(s2.getMessage()).thenReturn("2022-12-31 end");
        when(s3.getMessage()).thenReturn("Info startup");
        when(mockStatusManager.getCopyOfStatusList()).thenReturn(Arrays.asList(s1, s2, s3));
        int result = statusUtil.matchCount("^\\d{4}");
        assertEquals(2, result, "Four leading digits should match first two messages");
    }

    @Test
    void matchCount_nullStatusElementInList_group() {
        Status s1 = mock(Status.class);
        Status s2 = mock(Status.class);
        when(s1.getMessage()).thenReturn("First");
        when(s2.getMessage()).thenReturn("Second");
        // List contains a null element in the middle
        List<Status> list = Arrays.asList(s1, null, s2);
        when(mockStatusManager.getCopyOfStatusList()).thenReturn(list);
        assertThrows(NullPointerException.class, () -> statusUtil.matchCount(".*"), "Iterating over a null element should throw NPE");
    }

    @Test
    void matchCount_nullStatusList_group() {
        // getCopyOfStatusList returns null
        when(mockStatusManager.getCopyOfStatusList()).thenReturn(null);
        assertThrows(NullPointerException.class, () -> statusUtil.matchCount(".*"), "Iterating over a null collection should throw NPE");
    }

    @Test
    void matchCount_statusGetMessageThrowsException_group() {
        Status s = mock(Status.class);
        when(s.getMessage()).thenThrow(new IllegalStateException("boom"));
        when(mockStatusManager.getCopyOfStatusList()).thenReturn(Collections.singletonList(s));
        IllegalStateException ex = assertThrows(IllegalStateException.class, () -> statusUtil.matchCount(".*"), "Exception from getMessage() must propagate");
        assertEquals("boom", ex.getMessage());
    }

    /**
     * Demonstrates a parameterized test for several simple regex / expected count pairs.
     */
    @ParameterizedTest(name = "{index} => regex=''{0}'', expected={1}")
    @MethodSource("regexCountProvider")
    void matchCount_parameterizedExamples(String regex, int expected) {
        // Prepare a fixed status list
        Status s1 = mock(Status.class);
        Status s2 = mock(Status.class);
        Status s3 = mock(Status.class);
        when(s1.getMessage()).thenReturn("Error initializing");
        when(s2.getMessage()).thenReturn("Info startup");
        when(s3.getMessage()).thenReturn("Warning low memory");
        when(mockStatusManager.getCopyOfStatusList()).thenReturn(Arrays.asList(s1, s2, s3));
        int result = statusUtil.matchCount(regex);
        assertEquals(expected, result);
    }
}
