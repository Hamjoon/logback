package ch.qos.logback.core.joran.event;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.xml.sax.Locator;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.stream.Stream;

@ExtendWith(MockitoExtension.class)
class BodyEvent_getText_Test {

    @Mock
    Locator // mock used for the constructor – its behaviour is irrelevant for getText()
    locator;

    /**
     * Supplies the test data for {@link #getText_behaviour(String, String)}.
     *
     * @return a stream of {@link Arguments} where each argument consists of
     *         (rawText, expectedResult)
     */
    static Stream<Arguments> provideTextScenarios() {
        return Stream.of(// null case – should return null
        Arguments.of(null, null), // leading and trailing whitespace should be trimmed
        Arguments.of("  hello  ", "hello"), // empty string remains empty after trimming
        Arguments.of("", ""), // string that is only whitespace becomes empty after trim
        Arguments.of("   ", ""), // internal spaces are preserved (no leading/trailing whitespace)
        Arguments.of("a b", "a b"));
    }

    /**
     * Verify that {@code getText()} returns a trimmed string when the underlying text contains
     * leading and/or trailing whitespace.
     */
    @Test
    void getText_returnsTrimmedString_whenTextHasWhitespace() {
        // given
        String rawText = "   hello world   ";
        BodyEvent bodyEvent = new BodyEvent(rawText, locator);
        // when
        String result = bodyEvent.getText();
        // then
        assertEquals("hello world", result, "The returned string should be trimmed of leading and trailing whitespace");
    }

    /**
     * Verify that {@code getText()} returns {@code null} when the underlying text is {@code null}.
     */
    @Test
    void getText_returnsNull_whenTextIsNull() {
        // given
        BodyEvent bodyEvent = new BodyEvent(null, locator);
        // when
        String result = bodyEvent.getText();
        // then
        assertNull(result, "When the internal text field is null, getText() should return null");
    }

    /**
     * Verify that an empty string is returned unchanged (still empty) after trimming.
     */
    @Test
    void getText_returnsEmptyString_whenTextIsEmpty() {
        // given
        BodyEvent bodyEvent = new BodyEvent("", locator);
        // when
        String result = bodyEvent.getText();
        // then
        assertEquals("", result, "An empty string should remain empty after trimming");
    }

    /**
     * Parameterized test that verifies {@link BodyEvent#getText()} behaviour for a variety of inputs.
     *
     * <p>The supplied arguments represent the following cases:
     * <ul>
     *   <li>{@code null} → {@code null}</li>
     *   <li>String with leading/trailing whitespace → trimmed string</li>
     *   <li>Empty string → empty string</li>
     *   <li>String consisting only of whitespace → empty string after trimming</li>
     *   <li>String with internal spaces only → unchanged</li>
     * </ul>
     *
     * @param rawText   the value passed to the {@code BodyEvent} constructor
     * @param expected  the expected result from {@code getText()}
     */
    @ParameterizedTest(name = "[{index}] raw=''{0}'' → expected=''{1}''")
    @MethodSource("provideTextScenarios")
    void getText_behaviour(String rawText, String expected) {
        // given
        BodyEvent bodyEvent = new BodyEvent(rawText, locator);
        // when
        String result = bodyEvent.getText();
        // then
        assertEquals(expected, result, () -> String.format("For input \"%s\" expected \"%s\" but got \"%s\"", rawText, expected, result));
    }
}
