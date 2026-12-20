package ch.qos.logback.core.pattern;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.*;
import static org.mockito.Mockito.*;
import java.util.regex.Pattern;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.*;
import java.util.regex.PatternSyntaxException;
import java.util.stream.Stream;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.provider.Arguments;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class ReplacingCompositeConverter_start_Test {

    /**
     * The object under test – a Mockito spy so that we can stub/verify protected methods.
     */
    private ReplacingCompositeConverter<Object> converter;

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh spy for every test method.
        converter = Mockito.spy(new ReplacingCompositeConverter<>());
    }

    @AfterEach
    void teardownAfterEach() {
        // Reset the spy to avoid cross‑test interference.
        Mockito.reset(converter);
    }

    private static Stream<Arguments> insufficientOptionLists() {
        return Stream.of(// empty list
        Arguments.of(Collections.emptyList(), "at least two options are expected whereas you have declared only 0as []]"), // single element list
        Arguments.of(Collections.singletonList("onlyOne"), "at least two options are expected whereas you have declared only 1as [onlyOne]]"));
    }

    @Test
    void start_whenOptionListIsNull_addsErrorAndDoesNotProceed() {
        // GIVEN: getOptionList() returns null.
        doReturn(null).when(converter).getOptionList();
        // WHEN
        converter.start();
        // THEN
        verify(converter, times(1)).addError("at least two options are expected whereas you have declared none");
        assertNull(converter.regex, "regex must stay null");
        assertNull(converter.pattern, "pattern must stay null");
        assertNull(converter.replacement, "replacement must stay null");
    }

    @Test
    void start_whenOptionListHasLessThanTwoOptions_addsErrorAndDoesNotProceed() {
        // GIVEN
        List<String> opts = Collections.singletonList("onlyOne");
        doReturn(opts).when(converter).getOptionList();
        // WHEN
        converter.start();
        // THEN
        String expectedMessage = "at least two options are expected whereas you have declared only 1as [" + opts + "]";
        verify(converter, times(1)).addError(expectedMessage);
        Assertions.assertNull(converter.regex);
        Assertions.assertNull(converter.pattern);
        Assertions.assertNull(converter.replacement);
    }

    @Test
    void start_whenOptionListHasAtLeastTwoOptions_initialisesFieldsAndCallsSuperStart() {
        // GIVEN
        List<String> opts = Arrays.asList("foo.*", "bar");
        doReturn(opts).when(converter).getOptionList();
        // WHEN
        converter.start();
        // THEN
        // Verify that no error was reported.
        verify(converter, never()).addError(anyString());
        // Verify that the fields were populated correctly.
        Assertions.assertEquals("foo.*", converter.regex);
        // Compare the compiled pattern by its pattern string rather than by reference.
        assertEquals("foo.*", converter.pattern.pattern(), "pattern should correspond to the supplied regex");
        Assertions.assertEquals("bar", converter.replacement);
    }

    @Test
    void start_whenOptionListHasExactlyTwoOptions_initialisesFieldsAndCallsSuperStart() {
        // GIVEN
        List<String> opts = Arrays.asList("\\d+", "#NUM#");
        doReturn(opts).when(converter).getOptionList();
        // WHEN
        converter.start();
        // THEN
        verify(converter, never()).addError(anyString());
        assertEquals("\\d+", converter.regex, "regex should be stored");
        assertEquals("\\d+", converter.pattern.pattern(), "pattern should be compiled");
        assertEquals("#NUM#", converter.replacement, "replacement should be stored");
    }

    @Test
    void start_whenOptionListHasMoreThanTwoOptions_usesFirstTwoOnly() {
        // GIVEN
        List<String> opts = Arrays.asList("abc", "XYZ", "extra1", "extra2");
        doReturn(opts).when(converter).getOptionList();
        // WHEN
        converter.start();
        // THEN
        verify(converter, never()).addError(anyString());
        assertEquals("abc", converter.regex, "only the first element should become regex");
        assertEquals("abc", converter.pattern.pattern(), "pattern must correspond to first element");
        assertEquals("XYZ", converter.replacement, "second element should become replacement");
        // No assertions about the ignored elements – they are simply not used.
    }

    @Test
    void start_whenRegexIsInvalid_throwsPatternSyntaxException() {
        // GIVEN
        List<String> opts = Arrays.asList("[unclosed", "rep");
        doReturn(opts).when(converter).getOptionList();
        // WHEN / THEN
        PatternSyntaxException ex = assertThrows(PatternSyntaxException.class, () -> converter.start(), "PatternSyntaxException must be propagated");
        // Verify that the exception message contains the problematic regex.
        assertTrue(ex.getPattern().contains("[unclosed"));
        // No error should be logged because the method aborts with the exception.
        verify(converter, never()).addError(anyString());
    }

    @Test
    void start_whenRegexIsNull_throwsNullPointerException() {
        // GIVEN
        List<String> opts = Arrays.asList(null, "rep");
        doReturn(opts).when(converter).getOptionList();
        // WHEN / THEN
        NullPointerException npe = assertThrows(NullPointerException.class, () -> converter.start(), "NullPointerException must be propagated when regex is null");
        // Ensure that the method did not log an error before failing.
        verify(converter, never()).addError(anyString());
    }
}
