package ch.qos.logback.core.model;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.stream.Stream;
import org.junit.jupiter.api.extension.ExtendWith;

@ExtendWith(MockitoExtension.class)
class Model_addText_Test {

    private Model model;

    @BeforeEach
    void setupBeforeEach() {
        model = new Model();
    }

    @AfterEach
    void teardownAfterEach() {
        // Help GC – not strictly required but keeps the pattern consistent
        model = null;
    }

    /**
     * Supplies the arguments for {@link #shouldAddTextWhenBodyTextInitiallyNull(String, String)}.
     *
     * @return a stream of {@link Arguments} representing the three scenarios.
     */
    private static Stream<Arguments> provideAddTextInitiallyNullCases() {
        return Stream.of(// non‑null string
        Arguments.of("hello", "hello"), // null argument
        Arguments.of(null, null), // empty string
        Arguments.of("", ""));
    }

    @Test
    void shouldSetBodyTextWhenInitiallyNull() {
        // given
        assertNull(model.getBodyText(), "Pre‑condition: bodyText should be null");
        // when
        model.addText("first");
        // then
        assertEquals("first", model.getBodyText(), "addText should set bodyText when it was previously null");
    }

    @Test
    void shouldAppendBodyTextWhenAlreadyPresent() {
        // given
        model.addText("first");
        assertEquals("first", model.getBodyText());
        // when
        model.addText("second");
        // then
        assertEquals("firstsecond", model.getBodyText(), "addText should concatenate the new text to the existing bodyText");
    }

    @Test
    void shouldHandleNullParameterWhenBodyTextIsNull() {
        // given
        assertNull(model.getBodyText());
        // when
        model.addText(null);
        // then
        assertNull(model.getBodyText(), "If bodyText is null and the argument is null, bodyText should remain null");
    }

    @Test
    void shouldHandleNullParameterWhenBodyTextIsNotNull() {
        // given
        model.addText("prefix");
        assertEquals("prefix", model.getBodyText());
        // when
        model.addText(null);
        // then
        assertEquals("prefixnull", model.getBodyText(), "When bodyText is already set, concatenating a null argument should result in the string \"null\" being appended");
    }

    /**
     * Parameterised test that covers the three cases where {@code bodyText}
     * is initially {@code null}:
     * <ul>
     *   <li>adding a non‑null string ("hello") → bodyText becomes "hello"</li>
     *   <li>adding {@code null} → bodyText stays {@code null}</li>
     *   <li>adding an empty string ("") → bodyText becomes an empty string</li>
     * </ul>
     *
     * @param input    the argument passed to {@link Model#addText(String)}
     * @param expected the expected state of {@link Model#getBodyText()} after the call
     */
    @ParameterizedTest(name = "[{index}] addText({0}) ⇒ expected bodyText: {1}")
    @MethodSource("provideAddTextInitiallyNullCases")
    void shouldAddTextWhenBodyTextInitiallyNull(String input, String expected) {
        // pre‑condition: the model starts with a null bodyText
        assertNull(model.getBodyText(), "Pre‑condition: bodyText must be null before the call");
        // act
        model.addText(input);
        // assert
        assertEquals(expected, model.getBodyText(), () -> "After addText(" + String.valueOf(input) + "), bodyText should be " + String.valueOf(expected));
    }
}