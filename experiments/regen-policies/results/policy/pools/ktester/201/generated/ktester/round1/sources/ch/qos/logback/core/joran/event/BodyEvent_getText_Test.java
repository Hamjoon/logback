package ch.qos.logback.core.joran.event;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.xml.sax.Locator;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.stream.Stream;

@ExtendWith(MockitoExtension.class)
class BodyEvent_getText_Test {

    @Mock
    Locator // mock provided by MockitoExtension
    locator;

    /**
     * Supplies the test data for {@link #getText_behaviourAccordingToSpecification}.
     *
     * <p>The data mirrors the JSON test cases provided in the task description.</p>
     */
    private static Stream<Arguments> provideGetTextCases() {
        return Stream.of(// Null input – should return null (no trimming)
        Arguments.of(null, null, "When the internal `text` field is null, getText() should return null (no trimming is performed)."), // Empty string – trim() yields empty string
        Arguments.of("", "", "Empty string should be returned unchanged; trim() on an empty string yields an empty string."), // No surrounding whitespace – unchanged
        Arguments.of("hello", "hello", "String without surrounding whitespace is returned unchanged after trimming."), // Leading and trailing spaces – removed
        Arguments.of("  hello  ", "hello", "Leading and trailing spaces are removed by trim(), so the method should return the trimmed value."), // String of only spaces – becomes empty string
        Arguments.of("   ", "", "A string consisting solely of whitespace is trimmed to an empty string."), // Mixed whitespace characters (tabs, newlines) – trimmed
        Arguments.of("\t\n  mixed \t\n", "mixed", "All Unicode whitespace characters (spaces, tabs, newlines) are removed from both ends by trim(), leaving the core content."), // Internal whitespace only – unchanged
        Arguments.of("he llo", "he llo", "String contains internal whitespace only; trim() should not affect internal spaces, so the original string is returned unchanged."), // Non‑breaking spaces (U+00A0) – not trimmed
        Arguments.of("\u00A0hello\u00A0", "\u00A0hello\u00A0", "String is padded with non‑breaking spaces (U+00A0) which are not considered whitespace by String.trim(). The method should return the original string unchanged."), // Leading/trailing spaces with internal space – trimmed correctly
        Arguments.of("  a b  ", "a b", "Leading and trailing regular spaces are removed, but the internal space between characters is preserved after trimming."), // Newline in the middle – unchanged
        Arguments.of("line1\nline2", "line1\nline2", "String contains a newline character in the middle but no surrounding whitespace; trim() leaves the string unchanged."), // Long text with mixed leading/trailing whitespace – all trimmed
        Arguments.of("\t   very long text with spaces at both ends   \n", "very long text with spaces at both ends", "A longer string with a mixture of tabs, spaces, and a newline at the ends; all leading/trailing whitespace should be removed while the core content remains intact."));
    }

    @Test
    void getText_returnsTrimmedString_whenTextIsNonNull() {
        // given
        String rawText = "   some text with spaces   ";
        BodyEvent event = new BodyEvent(rawText, locator);
        // when
        String result = event.getText();
        // then
        assertEquals("some text with spaces", result, "getText() should trim leading and trailing whitespace");
    }

    @Test
    void getText_returnsNull_whenTextIsNull() {
        // given
        BodyEvent event = new BodyEvent(null, locator);
        // when
        String result = event.getText();
        // then
        assertNull(result, "getText() should return null when the underlying text field is null");
    }

    /**
     * Parameterized test that iterates over all cases defined in the JSON
     * specification. Each {@link Arguments} entry contains:
     * <ul>
     *   <li>the initial text supplied to the {@code BodyEvent} constructor,</li>
     *   <li>the expected result of {@code getText()},</li>
     *   <li>a description used as the test name.</li>
     * </ul>
     */
    @ParameterizedTest(name = "{2}")
    @MethodSource("provideGetTextCases")
    void getText_behaviourAccordingToSpecification(String initialText, String expected, String description) {
        // given
        BodyEvent event = new BodyEvent(initialText, locator);
        // when
        String result = event.getText();
        // then
        if (expected == null) {
            assertNull(result, description);
        } else {
            assertEquals(expected, result, description);
        }
    }
}
