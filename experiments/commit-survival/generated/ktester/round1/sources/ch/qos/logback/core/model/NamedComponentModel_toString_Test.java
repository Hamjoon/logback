package ch.qos.logback.core.model;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.Arguments;
import java.util.stream.Stream;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.api.extension.ExtendWith;

@ExtendWith(MockitoExtension.class)
class NamedComponentModel_toString_Test {

    /**
     * Instance under test.
     */
    private NamedComponentModel model;

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh instance for each test.
        model = new NamedComponentModel();
        // Initialise fields that participate in the toString output.
        // These fields are package‑private (or protected) in the superclass,
        // so they are directly accessible from this test class.
        model.name = "myComponent";
        model.className = "ch.qos.logback.core.SomeClass";
        model.tag = "someTag";
        model.bodyText = "some body text";
    }

    @AfterEach
    void teardownAfterEach() {
        // Explicitly drop the reference – helps the GC in larger suites.
        model = null;
    }

    /**
     * Test cases where all fields have a concrete value (including empty,
     *  special characters, emojis, very long strings, etc.).
     */
    private static Stream<Arguments> representationTestCases() {
        return Stream.of(// All fields null
        Arguments.of("All fields are null – verifies literal \"null\" for each property", null, null, null, null, "NamedComponentModel [name=null, className=null, tag=null, bodyText=null]"), // Typical non‑null values
        Arguments.of("Typical non‑null values – correct order and content", "myComponent", "com.example.MyClass", "componentTag", "some body text", "NamedComponentModel [name=myComponent, className=com.example.MyClass, tag=componentTag, bodyText=some body text]"), // Empty strings
        Arguments.of("All fields empty strings – no extra spaces or \"null\"", "", "", "", "", "NamedComponentModel [name=, className=, tag=, bodyText=]"), // Special characters (quotes, newlines, carriage returns)
        Arguments.of("Fields contain special characters – no escaping performed", "Comp\"Quote", "com.example.Class\"Name", "tag\"With\"Quotes", "Line1\nLine2\r\nLine3", "NamedComponentModel [name=Comp\"Quote, className=com.example.Class\"Name, tag=tag\"With\"Quotes, bodyText=Line1\nLine2\r\nLine3]"), // Literal string "null"
        Arguments.of("Fields contain the literal string \"null\" – distinguishes from actual null", "null", "null", "null", "null", "NamedComponentModel [name=null, className=null, tag=null, bodyText=null]"), // Emoji characters
        Arguments.of("Fields contain Unicode emoji characters – UTF‑8 handling", "Component🧪", "com.example.🚀", "🔖tag", "Emoji 😊 test", "NamedComponentModel [name=Component🧪, className=com.example.🚀, tag=🔖tag, bodyText=Emoji 😊 test]"), // Very long string (1000+ 'a's) for name, others null
        Arguments.of("Very long name string with other fields null – performance / overflow check", generateLongString('a', 1200), null, null, null, "NamedComponentModel [name=" + generateLongString('a', 1200) + ", className=null, tag=null, bodyText=null]"), // Punctuation characters
        Arguments.of("Fields contain punctuation characters – commas, brackets, equals, braces", "Name,With,Commas", "Class[Bracket]", "Tag=Equals", "Body{Curly}", "NamedComponentModel [name=Name,With,Commas, className=Class[Bracket], tag=Tag=Equals, bodyText=Body{Curly}]"), // Control characters (non‑printable)
        Arguments.of("Fields contain control characters – verbatim inclusion", "\u0001ControlChar", "Class\u0002", "\u0003", "Body\u0004Text", "NamedComponentModel [name=\u0001ControlChar, className=Class\u0002, tag=\u0003, bodyText=Body\u0004Text]"), // Leading/trailing/multiple internal spaces
        Arguments.of("Fields contain leading, trailing and multiple internal spaces – preserved exactly", "  leading", "trailing  ", "  both  ", "inner  space", "NamedComponentModel [name=  leading, className=trailing  , tag=  both  , bodyText=inner  space]"));
    }

    /**
     * Test cases where a mixture of nulls and special values appear.
     */
    private static Stream<Arguments> mixedNullSpecialTestCases() {
        return Stream.of(// Name null, others non‑null
        Arguments.of("Name is null while other fields have typical values", null, "com.example.MyClass", "componentTag", "some body", "NamedComponentModel [name=null, className=com.example.MyClass, tag=componentTag, bodyText=some body]"), // className null, others set
        Arguments.of("className is null while other fields are set", "myComponent", null, "componentTag", "some body", "NamedComponentModel [name=myComponent, className=null, tag=componentTag, bodyText=some body]"), // tag null, others set
        Arguments.of("tag is null while other fields are non‑null", "myComponent", "com.example.MyClass", null, "some body", "NamedComponentModel [name=myComponent, className=com.example.MyClass, tag=null, bodyText=some body]"), // bodyText null, others set
        Arguments.of("bodyText is null while other fields contain values", "myComponent", "com.example.MyClass", "componentTag", null, "NamedComponentModel [name=myComponent, className=com.example.MyClass, tag=componentTag, bodyText=null]"), // Combination of empty string, null, space and tab
        Arguments.of("Combination of empty string, explicit space, tab character and null – whitespace handling", "", null, " ", "\tTabbed", "NamedComponentModel [name=, className=null, tag= , bodyText=\tTabbed]"));
    }

    /**
     * Generates a {@code String} consisting of {@code length} repetitions of
     * the supplied character. Used for the very‑long‑string test case.
     *
     * @param ch     the character to repeat
     * @param length the desired length
     * @return the generated string
     */
    private static String generateLongString(char ch, int length) {
        StringBuilder sb = new StringBuilder(length);
        for (int i = 0; i < length; i++) {
            sb.append(ch);
        }
        return sb.toString();
    }

    @Test
    void toString_ShouldReturnFormattedString() {
        // GIVEN – the model is already populated in @BeforeEach
        // WHEN
        String result = model.toString();
        // THEN
        String expected = "NamedComponentModel [name=myComponent, className=ch.qos.logback.core.SomeClass, tag=someTag, bodyText=some body text]";
        assertEquals(expected, result);
    }

    @Test
    void toString_ShouldHandleNullFieldsGracefully() {
        // GIVEN – set some fields to null
        model.name = null;
        model.className = null;
        model.tag = null;
        model.bodyText = null;
        // WHEN
        String result = model.toString();
        // THEN – the string concatenation will produce the literal "null" for each field
        String expected = "NamedComponentModel [name=null, className=null, tag=null, bodyText=null]";
        assertEquals(expected, result);
    }

    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("representationTestCases")
    void toString_RepresentationTests(String description, String name, String className, String tag, String bodyText, String expected) {
        // GIVEN – fields are set according to the test case
        model.name = name;
        model.className = className;
        model.tag = tag;
        model.bodyText = bodyText;
        // WHEN
        String result = model.toString();
        // THEN
        assertEquals(expected, result, description);
    }

    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("mixedNullSpecialTestCases")
    void toString_MixedNullSpecialTests(String description, String name, String className, String tag, String bodyText, String expected) {
        // GIVEN – fields are set according to the test case
        model.name = name;
        model.className = className;
        model.tag = tag;
        model.bodyText = bodyText;
        // WHEN
        String result = model.toString();
        // THEN
        assertEquals(expected, result, description);
    }
}