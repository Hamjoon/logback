package ch.qos.logback.core.pattern;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.*;
import static org.mockito.Mockito.*;
import java.util.*;
import java.util.regex.Pattern;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.stream.Stream;
import org.junit.jupiter.params.provider.Arguments;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class ReplacingCompositeConverter_start_Test {

    /**
     * The converter under test – we use a *spy* so we can stub protected methods
     *  (e.g. {@code getOptionList()}) while still exercising the real {@code start()}
     *  implementation.
     */
    private ReplacingCompositeConverter<Object> converter;

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh spy for every test case.
        converter = spy(new ReplacingCompositeConverter<>());
    }

    @AfterEach
    void teardownAfterEach() {
        // Clear any recorded interactions to avoid leakage between tests.
        clearInvocations(converter);
    }

    /**
     * Helper that captures the error message passed to {@code addError}.
     */
    private String captureErrorMessage() {
        ArgumentCaptor<String> captor = ArgumentCaptor.forClass(String.class);
        verify(converter).addError(captor.capture());
        return captor.getValue();
    }

    /**
     * Parameterised happy‑path test. Each entry supplies a two‑element option list,
     * the expected compiled pattern string and the expected replacement.
     */
    private static Stream<Arguments> validOptionProvider() {
        return Stream.of(Arguments.of(Arrays.asList("\\d+", "#"), "\\d+", "#"), Arguments.of(Arrays.asList("[a-z]+", "XYZ"), "[a-z]+", "XYZ"));
    }

    @Test
    void start_whenOptionListIsNull_addsErrorAndDoesNotInitializeFields() {
        // GIVEN: getOptionList() returns null
        doReturn(null).when(converter).getOptionList();
        // WHEN
        converter.start();
        // THEN: appropriate error is logged
        String msg = captureErrorMessage();
        assertTrue(msg.contains("at least two options are expected whereas you have declared none"));
        // fields must stay null
        assertNull(converter.regex);
        assertNull(converter.replacement);
        assertNull(converter.pattern);
        // super.start() must not have been invoked – the converter remains not started
        assertFalse(converter.isStarted(), "Converter should not be started on error path");
    }

    @Test
    void start_whenOptionListHasLessThanTwoElements_addsErrorAndDoesNotInitializeFields() {
        // GIVEN: a list with a single element
        List<String> oneOption = Collections.singletonList("onlyOne");
        doReturn(oneOption).when(converter).getOptionList();
        // WHEN
        converter.start();
        // THEN: an error containing the size and the list content is produced
        String msg = captureErrorMessage();
        assertTrue(msg.contains("at least two options are expected whereas you have declared only 1"));
        assertTrue(msg.contains(oneOption.toString()));
        // fields must stay null
        assertNull(converter.regex);
        assertNull(converter.replacement);
        assertNull(converter.pattern);
    }

    @Test
    void start_whenOptionListHasTwoOrMoreElements_initializesFieldsAndDelegatesToSuper() {
        // GIVEN: a list with at least two entries
        List<String> opts = Arrays.asList("a*b", "REPLACED", "IGNORED");
        doReturn(opts).when(converter).getOptionList();
        // We spy on the parent start() to verify delegation.
        // CompositeConverter.start() is not final, so we can let the real method run.
        // No extra stubbing is required.
        // WHEN
        converter.start();
        // THEN: regex, replacement and compiled pattern are set correctly
        assertEquals("a*b", converter.regex, "regex should be the first option");
        assertEquals("REPLACED", converter.replacement, "replacement should be the second option");
        assertNotNull(converter.pattern, "pattern must be compiled");
        assertEquals(Pattern.compile("a*b").pattern(), converter.pattern.pattern(), "compiled pattern must match the supplied regex");
        // AND: super.start() should have been invoked – we can infer this because the
        // converter becomes 'started' (CompositeConverter inherits ContextAwareBase which
        // provides the isStarted() method). If the class does not expose such a method,
        // the verification that no error was added is sufficient.
        verify(converter, never()).addError(anyString());
    }

    @Test
    void start_whenOptionListHasExactlyTwoElements_ignoresExtraElements() {
        // GIVEN: exactly two options
        List<String> opts = Arrays.asList("foo", "bar");
        doReturn(opts).when(converter).getOptionList();
        // WHEN
        converter.start();
        // THEN: only the first two are used
        assertEquals("foo", converter.regex);
        assertEquals("bar", converter.replacement);
        assertNotNull(converter.pattern);
        verify(converter, never()).addError(anyString());
        assertTrue(converter.isStarted(), "Converter should be started after successful init");
    }

    @Test
    void start_whenOptionListIsEmpty_addsErrorAndDoesNotInitializeFields() {
        // GIVEN: an empty list (size 0)
        List<String> empty = Collections.emptyList();
        doReturn(empty).when(converter).getOptionList();
        // WHEN
        converter.start();
        // THEN: error contains size 0 and the empty list representation
        String msg = captureErrorMessage();
        assertTrue(msg.contains("at least two options are expected whereas you have declared only 0"));
        assertTrue(msg.contains(empty.toString()));
        // fields must stay null
        assertNull(converter.regex);
        assertNull(converter.replacement);
        assertNull(converter.pattern);
        // super.start() must not have been invoked
        assertFalse(converter.isStarted(), "Converter should not be started on error path");
    }

    @Test
    void start_whenOptionListHasOneElement_addsErrorAndDoesNotInitializeFields() {
        // GIVEN: a list with a single element
        List<String> one = Collections.singletonList("onlyOne");
        doReturn(one).when(converter).getOptionList();
        // WHEN
        converter.start();
        // THEN: error mentions size 1 and the list content
        String msg = captureErrorMessage();
        assertTrue(msg.contains("at least two options are expected whereas you have declared only 1"));
        assertTrue(msg.contains(one.toString()));
        // fields must stay null
        assertNull(converter.regex);
        assertNull(converter.replacement);
        assertNull(converter.pattern);
        // super.start() must not have been invoked
        assertFalse(converter.isStarted(), "Converter should not be started on error path");
    }

    @ParameterizedTest
    @MethodSource("validOptionProvider")
    void start_whenOptionListHasAtLeastTwoElements_initialisesFieldsAndDelegatesToSuper(List<String> options, String expectedRegex, String expectedReplacement) {
        // GIVEN
        doReturn(options).when(converter).getOptionList();
        // WHEN
        converter.start();
        // THEN: fields are correctly initialised
        assertEquals(expectedRegex, converter.regex, "regex should be the first option");
        assertEquals(expectedReplacement, converter.replacement, "replacement should be the second option");
        assertNotNull(converter.pattern, "pattern must be compiled");
        assertEquals(Pattern.compile(expectedRegex).pattern(), converter.pattern.pattern(), "compiled pattern must match the supplied regex");
        // No error should have been recorded
        verify(converter, never()).addError(anyString());
        // The converter must be marked as started (super.start() was invoked)
        assertTrue(converter.isStarted(), "Converter should be started after successful init");
    }

    @Test
    void start_whenFirstOptionIsNull_throwsNullPointerException() {
        // GIVEN: first element (regex) is null, second is a valid replacement
        List<String> opts = Arrays.asList(null, "REPLACED");
        doReturn(opts).when(converter).getOptionList();
        // WHEN / THEN: Pattern.compile(null) throws NPE
        assertThrows(NullPointerException.class, () -> converter.start(), "Pattern.compile(null) should throw NullPointerException");
        // Ensure no fields were set and no error was added
        assertNull(converter.regex);
        assertNull(converter.replacement);
        assertNull(converter.pattern);
        verify(converter, never()).addError(anyString());
        assertFalse(converter.isStarted(), "Converter must not be started after exception");
    }
}