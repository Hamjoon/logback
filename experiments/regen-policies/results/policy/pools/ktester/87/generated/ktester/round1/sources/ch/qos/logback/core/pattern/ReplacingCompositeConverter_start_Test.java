package ch.qos.logback.core.pattern;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.*;
import java.util.*;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import java.util.regex.PatternSyntaxException;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class ReplacingCompositeConverter_start_Test {

    /**
     * When {@code getOptionList()} returns {@code null} the converter must log an error
     * and must not become started.
     */
    @Test
    void start_whenOptionListIsNull_addsErrorAndDoesNotStart() {
        // Arrange
        @SuppressWarnings("unchecked")
        ReplacingCompositeConverter<Object> converter = spy(new ReplacingCompositeConverter<>());
        doReturn(null).when(converter).getOptionList();
        // Act
        converter.start();
        // Assert
        verify(converter).addError("at least two options are expected whereas you have declared none");
        assertFalse(converter.isStarted(), "converter should not be started");
    }

    /**
     * When the option list contains fewer than two entries the converter must log a
     * descriptive error and must not become started.
     */
    @Test
    void start_whenOptionListHasLessThanTwoElements_addsErrorAndDoesNotStart() {
        // Arrange
        List<String> opts = Collections.singletonList("onlyOne");
        @SuppressWarnings("unchecked")
        ReplacingCompositeConverter<Object> converter = spy(new ReplacingCompositeConverter<>());
        doReturn(opts).when(converter).getOptionList();
        // Act
        converter.start();
        // Assert
        String expectedMessage = "at least two options are expected whereas you have declared only 1as [onlyOne]";
        verify(converter).addError(expectedMessage);
        assertFalse(converter.isStarted(), "converter should not be started");
    }

    /**
     * With a valid option list (at least two elements) the converter must initialise
     * its internal fields, compile the pattern and delegate to {@code super.start()}.
     */
    @Test
    void start_withValidOptions_initialisesFieldsAndStarts() {
        // Arrange
        List<String> opts = Arrays.asList("foo.*", "BAR");
        @SuppressWarnings("unchecked")
        ReplacingCompositeConverter<Object> converter = spy(new ReplacingCompositeConverter<>());
        doReturn(opts).when(converter).getOptionList();
        // Act
        converter.start();
        // Assert – internal state
        assertEquals("foo.*", converter.regex, "regex field should be the first option");
        assertNotNull(converter.pattern, "pattern should be compiled");
        assertEquals("foo.*", converter.pattern.pattern(), "compiled pattern must match the regex");
        assertEquals("BAR", converter.replacement, "replacement field should be the second option");
        // Assert – lifecycle
        assertTrue(converter.isStarted(), "converter should be started after a successful start");
    }

    /**
     * With exactly two valid options the converter must initialise its fields,
     * compile the pattern and become started.
     */
    @Test
    void start_withValidTwoOptions_initialisesFieldsAndStarts() {
        // Arrange
        List<String> opts = Arrays.asList("foo.*", "BAR");
        @SuppressWarnings("unchecked")
        ReplacingCompositeConverter<Object> converter = spy(new ReplacingCompositeConverter<>());
        doReturn(opts).when(converter).getOptionList();
        // Act
        converter.start();
        // Assert – internal state
        assertEquals("foo.*", converter.regex, "regex field should be the first option");
        assertNotNull(converter.pattern, "pattern should be compiled");
        assertEquals("foo.*", converter.pattern.pattern(), "compiled pattern must match the regex");
        assertEquals("BAR", converter.replacement, "replacement field should be the second option");
        // Assert – lifecycle
        assertTrue(converter.isStarted(), "converter should be started after a successful start");
    }

    /**
     * When more than two options are supplied only the first two are used.
     */
    @Test
    void start_withMoreThanTwoOptions_ignoresExtraOptions() {
        // Arrange
        List<String> opts = Arrays.asList("\\d+", "NUMBER", "extra", "ignored");
        @SuppressWarnings("unchecked")
        ReplacingCompositeConverter<Object> converter = spy(new ReplacingCompositeConverter<>());
        doReturn(opts).when(converter).getOptionList();
        // Act
        converter.start();
        // Assert – only first two options are considered
        assertEquals("\\d+", converter.regex, "regex should be the first option");
        assertEquals("NUMBER", converter.replacement, "replacement should be the second option");
        assertNotNull(converter.pattern, "pattern must be compiled from the first option");
        assertEquals("\\d+", converter.pattern.pattern());
        // Lifecycle
        assertTrue(converter.isStarted(), "converter should start successfully");
    }

    /**
     * A {@code null} regex (first option) leads to {@link NullPointerException}
     * from {@code Pattern.compile(null)}. The method must not invoke {@code super.start()}.
     */
    @Test
    void start_withNullRegex_throwsNullPointerExceptionAndDoesNotStart() {
        // Arrange
        List<String> opts = Arrays.asList(null, "rep");
        @SuppressWarnings("unchecked")
        ReplacingCompositeConverter<Object> converter = spy(new ReplacingCompositeConverter<>());
        doReturn(opts).when(converter).getOptionList();
        // Act & Assert
        assertThrows(NullPointerException.class, converter::start, "Pattern.compile(null) should throw NullPointerException");
        // Verify that start() never succeeded
        assertFalse(converter.isStarted(), "converter should not be started");
        verify(converter, never()).addError(anyString());
    }

    /**
     * An invalid regular‑expression syntax causes {@link PatternSyntaxException}
     * to be thrown. The converter must not start.
     */
    @Test
    void start_withInvalidRegex_throwsPatternSyntaxExceptionAndDoesNotStart() {
        // Arrange
        List<String> opts = Arrays.asList("[unclosed", "rep");
        @SuppressWarnings("unchecked")
        ReplacingCompositeConverter<Object> converter = spy(new ReplacingCompositeConverter<>());
        doReturn(opts).when(converter).getOptionList();
        // Act & Assert
        assertThrows(PatternSyntaxException.class, converter::start, "Invalid regex should cause PatternSyntaxException");
        assertFalse(converter.isStarted(), "converter should not be started");
        verify(converter, never()).addError(anyString());
    }

    /**
     * A {@code null} replacement (second option) is accepted; the field is set to {@code null}
     * and the converter starts normally.
     */
    @Test
    void start_withNullReplacement_startsSuccessfully() {
        // Arrange
        List<String> opts = Arrays.asList("foo", null);
        @SuppressWarnings("unchecked")
        ReplacingCompositeConverter<Object> converter = spy(new ReplacingCompositeConverter<>());
        doReturn(opts).when(converter).getOptionList();
        // Act
        converter.start();
        // Assert
        assertEquals("foo", converter.regex);
        assertEquals("foo", converter.pattern.pattern());
        assertNull(converter.replacement, "replacement should be null");
        assertTrue(converter.isStarted(), "converter should start even with null replacement");
    }

    /**
     * An empty regex string is legal; it matches the empty input.
     */
    @Test
    void start_withEmptyRegex_startsSuccessfully() {
        // Arrange
        List<String> opts = Arrays.asList("", "empty");
        @SuppressWarnings("unchecked")
        ReplacingCompositeConverter<Object> converter = spy(new ReplacingCompositeConverter<>());
        doReturn(opts).when(converter).getOptionList();
        // Act
        converter.start();
        // Assert
        assertEquals("", converter.regex);
        assertEquals("", converter.pattern.pattern());
        assertEquals("empty", converter.replacement);
        assertTrue(converter.isStarted(), "converter should start with empty regex");
    }

    /**
     * An empty replacement string is accepted and stored as {@code ""}.
     */
    @Test
    void start_withEmptyReplacement_startsSuccessfully() {
        // Arrange
        List<String> opts = Arrays.asList("\\w+", "");
        @SuppressWarnings("unchecked")
        ReplacingCompositeConverter<Object> converter = spy(new ReplacingCompositeConverter<>());
        doReturn(opts).when(converter).getOptionList();
        // Act
        converter.start();
        // Assert
        assertEquals("\\w+", converter.regex);
        assertEquals("\\w+", converter.pattern.pattern());
        assertEquals("", converter.replacement, "replacement should be empty string");
        assertTrue(converter.isStarted(), "converter should start with empty replacement");
    }
}