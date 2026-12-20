package ch.qos.logback.core.model;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.Arguments;
import org.mockito.junit.jupiter.MockitoExtension;
import java.lang.reflect.Field;
import java.util.stream.Stream;
import org.junit.jupiter.api.extension.ExtendWith;

@ExtendWith(MockitoExtension.class)
class Model_addText_Test {

    private Model model;

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh Model instance before each test
        model = new Model();
    }

    @AfterEach
    void teardownAfterEach() {
        // Help GC and ensure no accidental state leakage
        model = null;
    }

    private static Stream<Arguments> provideNullInitialBodyTextCases() {
        return Stream.of(// bodytext = "hello"
        Arguments.of("hello", "hello"), // bodytext = null  → should stay null
        Arguments.of(null, null), // bodytext = "" (empty string)
        Arguments.of("", ""));
    }

    private static Stream<Arguments> provideNonNullInitialBodyTextCases() {
        return Stream.of(// initial "foo", add "bar" → "foobar"
        Arguments.of("foo", "bar", "foobar"), // initial "foo", add null → "foonull"
        Arguments.of("foo", null, "foonull"), // initial "foo", add "" → "foo"
        Arguments.of("foo", "", "foo"), // initial "" (empty), add "test" → "test"
        Arguments.of("", "test", "test"), // initial Unicode "αβ", add "γδ" → "αβγδ"
        Arguments.of("αβ", "γδ", "αβγδ"));
    }

    /**
     * Sets the {@code bodyText} field of a {@link Model} instance using reflection.
     * This method works even if the field visibility changes in the future.
     *
     * @param target the Model instance whose field should be set
     * @param value  the value to assign (may be {@code null})
     */
    private static void setBodyTextViaReflection(Model target, String value) {
        try {
            Field field = Model.class.getDeclaredField("bodyText");
            field.setAccessible(true);
            field.set(target, value);
        } catch (NoSuchFieldException | IllegalAccessException e) {
            throw new RuntimeException("Unable to set bodyText via reflection", e);
        }
    }

    /**
     * Formats a string (or {@code null}) for readable assertion messages.
     *
     * @param s the string to format
     * @return a readable representation, e.g. {@code "null"} or {@code "\"text\""}
     */
    private static String formatForMessage(String s) {
        return s == null ? "null" : ("\"" + s + "\"");
    }

    @Test
    @DisplayName("addText should initialise bodyText when it is null")
    void addText_initialisesBodyText() {
        // given
        assertNull(model.getBodyText(), "Pre‑condition: bodyText should be null");
        // when
        model.addText("hello");
        // then
        assertEquals("hello", model.getBodyText(), "addText should set bodyText to the supplied string when it was previously null");
    }

    @Test
    @DisplayName("addText should concatenate to existing bodyText")
    void addText_concatenatesWhenAlreadySet() {
        // given
        model.addText("first");
        assertEquals("first", model.getBodyText(), "Pre‑condition: bodyText should contain the first fragment");
        // when
        model.addText("second");
        // then
        assertEquals("firstsecond", model.getBodyText(), "addText should append the new fragment to the existing bodyText");
    }

    @Test
    @DisplayName("addText should handle null argument gracefully")
    void addText_withNullArgument() {
        // given
        model.addText("initial");
        assertEquals("initial", model.getBodyText());
        // when
        model.addText(null);
        // then
        // String concatenation with null yields the literal "null" appended
        assertEquals("initialnull", model.getBodyText(), "When a null argument is supplied, it should be concatenated as the string \"null\"");
    }

    /**
     * Test scenarios where the model's {@code bodyText} is initially {@code null}.
     *
     * @param input    the argument passed to {@code addText}
     * @param expected the expected value of {@code getBodyText()} after the call
     */
    @ParameterizedTest(name = "[{index}] addText(nullBody, input={0}) → expected=\"{1}\"")
    @MethodSource("provideNullInitialBodyTextCases")
    void addText_whenInitialBodyTextIsNull(String input, String expected) {
        // Pre‑condition: bodyText is null (the fresh Model satisfies this)
        assertNull(model.getBodyText());
        // Exercise
        model.addText(input);
        // Verify
        assertEquals(expected, model.getBodyText(), () -> "With initial bodyText == null, adding " + formatForMessage(input) + " should result in bodyText == " + formatForMessage(expected));
    }

    /**
     * Test scenarios where the model already contains a non‑null {@code bodyText}.
     *
     * @param initial   the initial value of {@code bodyText} before calling {@code addText}
     * @param input     the argument passed to {@code addText}
     * @param expected  the expected value of {@code getBodyText()} after the call
     */
    @ParameterizedTest(name = "[{index}] addText(initial=\"{0}\", input={1}) → expected=\"{2}\"")
    @MethodSource("provideNonNullInitialBodyTextCases")
    void addText_whenInitialBodyTextIsNonNull(String initial, String input, String expected) {
        // Arrange: set the initial bodyText (direct field access, same package)
        setBodyTextViaReflection(model, initial);
        assertEquals(initial, model.getBodyText(), () -> "Pre‑condition failed: bodyText should be \"" + initial + "\"");
        // Act
        model.addText(input);
        // Assert
        assertEquals(expected, model.getBodyText(), () -> "Starting with \"" + initial + "\", adding " + formatForMessage(input) + " should yield \"" + expected + "\"");
    }
}