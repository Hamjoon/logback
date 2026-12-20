package ch.qos.logback.core.pattern;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.*;
import java.util.stream.Stream;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.api.extension.ExtendWith;

// retained from template; no Mockito usage needed
@ExtendWith(MockitoExtension.class)
class LiteralConverter_convert_Test {

    private LiteralConverter<Object> converter;

    private static final String SAMPLE_LITERAL = "sampleLiteral";

    @BeforeEach
    void setupBeforeEach() {
        // Initialise the converter with a known literal before each test
        converter = new LiteralConverter<>(SAMPLE_LITERAL);
    }

    @AfterEach
    void teardownAfterEach() {
        // Clear the reference to help GC (optional)
        converter = null;
    }

    /**
     * Test data for the first group: “LiteralConverter.convert(E) tests”.
     */
    private static Stream<Arguments> literalConverterBasicCases() {
        // large string of 10,000 'x' characters
        String largeString = "x".repeat(10_000);
        return Stream.of(// non‑empty literal
        Arguments.of("Hello World", new Object(), "Hello World", "When the literal field is set to a non‑empty string, convert should return that string regardless of the input object."), // empty literal
        Arguments.of("", 123, "", "When the literal field is an empty string, convert should return an empty string for any input."), // null literal
        Arguments.of(null, null, null, "When the literal field is null, convert should return null irrespective of the supplied argument."), // literal with generic type String
        Arguments.of("SampleLiteral", "sample text", "SampleLiteral", "Verify that convert returns the literal even when the generic type is String."), // literal with generic type Date
        Arguments.of("2023-01-01", new Date(), "2023-01-01", "Verify that convert returns the literal when the generic type is a Date (or any other object)."));
    }

    /**
     * Test data for the second group: “LiteralConverter.convert(E) additional tests”.
     */
    private static Stream<Arguments> literalConverterAdditionalCases() {
        String threeSpaces = "   ";
        String tabNewline = "\t\n";
        String emojis = "🚀✨🌟";
        String escaped = "\"Quoted\\\"String\\\"With\\\\Backslashes\"";
        // will be used as both literal and input.toString()
        String sameAsInput = "sample";
        String largeString = "x".repeat(10_000);
        String literalNullString = "null";
        String emptyString = "";
        String immutableLiteral = "ImmutableLiteral";
        String numericString = "12345";
        return Stream.of(// whitespace literal
        Arguments.of(threeSpaces, null, threeSpaces, "Literal is a string consisting of three spaces; convert should return the exact whitespace string even when the input argument is null."), // control characters
        Arguments.of(tabNewline, "any value", tabNewline, "Literal contains a tab followed by a newline; convert must return these control characters unchanged regardless of the supplied argument."), // Unicode emojis
        Arguments.of(emojis, Integer.valueOf(42), emojis, "Literal includes Unicode emoji characters; verify that convert returns the Unicode string correctly for a non‑null input object."), // escaped quotes and backslashes
        Arguments.of(escaped, new ArrayList<>(), escaped, "Literal contains quotes and backslashes; ensure that convert returns the literal exactly as stored, without interpreting escape sequences."), // literal identical to input's toString()
        Arguments.of(sameAsInput, sameAsInput, sameAsInput, "Literal is set to the same textual content as the input object's toString() result; confirm that convert still returns the literal field and does not derive the value from the argument."), // very large literal
        Arguments.of(largeString, new Object(), largeString, "Literal is a very long string (e.g., 10,000 characters); verify that convert returns the full string without truncation or performance‑related failures."), // literal string "null"
        Arguments.of(literalNullString, null, literalNullString, "Literal is explicitly set to the string \"null\" (not a null reference); convert should return the literal text \"null\" even when the argument is null."), // empty string repeated calls – we will test repeat inside the test method
        Arguments.of(emptyString, Double.valueOf(3.14), emptyString, "Literal is an empty string; test that repeated calls with different non‑null inputs always return the empty string."), // immutable literal – reference equality across calls
        Arguments.of(immutableLiteral, new HashMap<>(), immutableLiteral, "Literal is set once and then convert is called multiple times; verify that the returned value remains the same instance (reference equality) across calls."), // numeric string literal
        Arguments.of(numericString, new StringBuilder("builder"), numericString, "Literal is a numeric string; ensure that convert does not attempt to parse or transform the literal based on the input object's type."));
    }

    @Test
    void convert_ShouldReturnLiteral_IrrespectiveOfInput() {
        // given
        Object anyInput = new Object();
        // when
        String result = converter.convert(anyInput);
        // then
        assertEquals(SAMPLE_LITERAL, result, "convert should return the literal supplied at construction regardless of the input object");
    }

    @Test
    void convert_ShouldReturnLiteral_WhenInputIsNull() {
        // given
        Object nullInput = null;
        // when
        String result = converter.convert(nullInput);
        // then
        assertEquals(SAMPLE_LITERAL, result, "convert should return the literal even when the input argument is null");
    }

    @Test
    void convert_WithDifferentLiteral_ShouldReturnCorrespondingLiteral() {
        // given
        String anotherLiteral = "anotherLiteral";
        LiteralConverter<Object> anotherConverter = new LiteralConverter<>(anotherLiteral);
        Object dummy = "dummy";
        // when
        String result = anotherConverter.convert(dummy);
        // then
        assertEquals(anotherLiteral, result, "convert should return the literal that was provided to the constructor");
    }

    @ParameterizedTest(name = "[{index}] {3}")
    @MethodSource("literalConverterBasicCases")
    void convert_BasicScenarios(String literal, Object input, String expected, String description) {
        // Arrange – create a converter with the supplied literal (may be null)
        LiteralConverter<Object> lc = new LiteralConverter<>(literal);
        // Act
        String result = lc.convert(input);
        // Assert
        assertEquals(expected, result, description);
    }

    @ParameterizedTest(name = "[{index}] {4}")
    @MethodSource("literalConverterAdditionalCases")
    void convert_AdditionalScenarios(String literal, Object input, String expected, String description) {
        // Arrange
        LiteralConverter<Object> lc = new LiteralConverter<>(literal);
        // Act & Assert – most cases are a single call
        String result = lc.convert(input);
        assertEquals(expected, result, description);
        // Special handling for cases that require multiple invocations
        if (Objects.equals(literal, "")) {
            // Empty string – call several times with different inputs
            assertEquals("", lc.convert("first"));
            assertEquals("", lc.convert(42));
            assertEquals("", lc.convert(null));
        } else if (Objects.equals(literal, "ImmutableLiteral")) {
            // Reference equality – the same String instance should be returned each time
            String first = lc.convert(new Object());
            String second = lc.convert(new Object());
            assertSame(first, second, "Converter should return the same String instance for repeated calls.");
        }
    }
}