package ch.qos.logback.core.model;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.Arguments;
import java.lang.reflect.Field;
import java.util.stream.Stream;
import static org.junit.jupiter.params.provider.Arguments.arguments;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.api.extension.ExtendWith;

@ExtendWith(MockitoExtension.class)
class Model_addText_Test {

    private Model model;

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh Model instance for each test
        model = new Model();
    }

    private static Stream<Arguments> provideInitialNullCases() {
        return Stream.of(// single non‑null string
        arguments(new String[] { "Hello" }, "Hello"), // single null argument (should stay null)
        arguments(new String[] { null }, null), // two non‑null strings – concatenation
        arguments(new String[] { "First", "Second" }, "FirstSecond"));
    }

    private static Stream<Arguments> provideInitialNonNullCases() {
        return Stream.of(arguments(new String[] { "World" }, "ExistingWorld"), arguments(new String[] { null }, "Existingnull"), arguments(new String[] { "A", "B", "C" }, "ExistingABC"));
    }

    @Test
    @DisplayName("addText should set bodyText when it is initially null")
    void testAddTextWhenBodyTextIsNull() {
        // given
        assertNull(model.getBodyText(), "Precondition: bodyText should be null");
        // when
        model.addText("first");
        // then
        assertEquals("first", model.getBodyText(), "addText should assign the supplied text when bodyText is null");
    }

    @Test
    @DisplayName("addText should concatenate when bodyText is already set")
    void testAddTextWhenBodyTextIsNotNull() {
        // given
        model.addText("first");
        assertEquals("first", model.getBodyText());
        // when
        model.addText("second");
        // then
        assertEquals("firstsecond", model.getBodyText(), "addText should concatenate the new text to the existing bodyText");
    }

    @Test
    @DisplayName("addText should handle null argument gracefully")
    void testAddTextWithNullArgument() {
        // given
        model.addText("initial");
        assertEquals("initial", model.getBodyText());
        // when
        model.addText(null);
        // then
        // In Java, string concatenation with null results in the literal "null"
        assertEquals("initialnull", model.getBodyText(), "Appending null should result in the literal \"null\" being added");
    }

    @Test
    @DisplayName("addText on a fresh model with null argument should keep bodyText null")
    void testAddTextNullWhenBodyTextIsNull() {
        // given
        assertNull(model.getBodyText());
        // when
        model.addText(null);
        // then
        // According to the implementation, if bodyText is null we assign the argument (null)
        assertNull(model.getBodyText(), "When bodyText is null and the argument is null, bodyText should remain null");
    }

    @ParameterizedTest(name = "{index} ⇒ inputs={0}, expected={1}")
    @MethodSource("provideInitialNullCases")
    @DisplayName("addText – initial bodyText is null")
    void testAddTextInitialNull(String[] inputs, String expected) {
        // given – bodyText is null by default
        assertNull(model.getBodyText(), "Precondition: bodyText should be null");
        // when – apply each input sequentially
        for (String txt : inputs) {
            model.addText(txt);
        }
        // then
        assertEquals(expected, model.getBodyText(), "After the sequence of addText calls the bodyText should match");
    }

    @ParameterizedTest(name = "{index} ⇒ inputs={0}, expected={1}")
    @MethodSource("provideInitialNonNullCases")
    @DisplayName("addText – initial bodyText is non‑null")
    void testAddTextInitialNonNull(String[] inputs, String expected) {
        // given – set an initial value
        model.bodyText = "Existing";
        // when
        for (String txt : inputs) {
            model.addText(txt);
        }
        // then
        assertEquals(expected, model.getBodyText(), "Concatenation should start from the existing bodyText");
    }

    @Test
    @DisplayName("addText – empty string when bodyText is null")
    void testAddTextEmptyWhenNull() {
        // given
        assertNull(model.getBodyText());
        // when
        model.addText("");
        // then
        assertEquals("", model.getBodyText(), "Adding an empty string to a null bodyText results in an empty string");
    }

    @Test
    @DisplayName("addText – empty string when bodyText is non‑null")
    void testAddTextEmptyWhenNonNull() {
        // given
        model.bodyText = "Existing";
        // when
        model.addText("");
        // then
        assertEquals("Existing", model.getBodyText(), "Appending an empty string should leave the existing text unchanged");
    }

    @Test
    @DisplayName("addText – empty string followed by non‑empty")
    void testAddTextEmptyThenNonEmpty() {
        // given
        // bodyText becomes ""
        model.addText("");
        // when
        model.addText("X");
        // then
        assertEquals("X", model.getBodyText(), "After adding an empty string, a subsequent non‑empty string should become the bodyText");
    }

    @Test
    @DisplayName("addText – single space when bodyText is null")
    void testAddTextSingleSpace() {
        model.addText(" ");
        assertEquals(" ", model.getBodyText(), "A single space should be stored exactly");
    }

    @Test
    @DisplayName("addText – space + tab concatenated to existing text")
    void testAddTextSpaceTab() {
        model.bodyText = "Pre";
        model.addText(" \t");
        assertEquals("Pre \t", model.getBodyText(), "Whitespace characters should concatenate correctly");
    }

    @Test
    @DisplayName("addText – newline character when bodyText is null")
    void testAddTextNewline() {
        model.addText("\n");
        assertEquals("\n", model.getBodyText(), "Newline character should be stored as is");
    }

    @Test
    @DisplayName("addText – Windows line break concatenated")
    void testAddTextWindowsLineBreak() {
        model.bodyText = "Line";
        model.addText("\r\n");
        assertEquals("Line\r\n", model.getBodyText(), "Windows‑style line break should concatenate correctly");
    }

    @Test
    @DisplayName("addText – Japanese greeting when bodyText is null")
    void testAddTextJapanese() {
        model.addText("こんにちは");
        assertEquals("こんにちは", model.getBodyText(), "Unicode characters should be stored unchanged");
    }

    @Test
    @DisplayName("addText – emoji concatenated to existing text")
    void testAddTextEmoji() {
        model.bodyText = "Emoji";
        model.addText("😀");
        assertEquals("Emoji😀", model.getBodyText(), "Emoji should concatenate correctly");
    }

    @Test
    @DisplayName("addText – null then non‑null should assign the non‑null value")
    void testAddTextNullThenNonNull() {
        // first call with null – bodyText stays null
        model.addText(null);
        assertNull(model.getBodyText());
        // second call with non‑null – should assign directly (no \"null\" prefix)
        model.addText("Data");
        assertEquals("Data", model.getBodyText(), "After a null that left bodyText null, a non‑null call should set the value");
    }

    @Test
    @DisplayName("addText – multiple null arguments concatenate literal \"null\"")
    void testAddTextMultipleNullsAfterNonNull() {
        model.bodyText = "Base";
        model.addText(null);
        model.addText(null);
        assertEquals("Basenullnull", model.getBodyText(), "Each null argument should be concatenated as the literal string \"null\"");
    }

    @Test
    @DisplayName("addText – large string appended to existing bodyText")
    void testAddTextLargeString() {
        // given – initialise with a short prefix
        model.bodyText = "Existing";
        // generate a large string of 10,000 'a's
        StringBuilder sb = new StringBuilder(10_000);
        for (int i = 0; i < 10_000; i++) {
            sb.append('a');
        }
        String large = sb.toString();
        // when
        model.addText(large);
        // then
        assertEquals("Existing" + large, model.getBodyText(), "Appending a very large string must not truncate or corrupt the result");
        assertEquals(10_008, model.getBodyText().length(), "Length should be prefix (8) + 10,000");
    }

    @Test
    @DisplayName("addText should not affect tag or lineNumber")
    void testAddTextOtherFieldsUnchanged() {
        // given – set other fields
        model.tag = "tag1";
        model.lineNumber = 5;
        // explicit for clarity
        model.bodyText = null;
        // when
        model.addText("text");
        // then
        assertEquals("text", model.getBodyText(), "bodyText should be set to the supplied text");
        assertEquals("tag1", model.getTag(), "tag must remain unchanged");
        assertEquals(5, model.getLineNumber(), "lineNumber must remain unchanged");
    }
}