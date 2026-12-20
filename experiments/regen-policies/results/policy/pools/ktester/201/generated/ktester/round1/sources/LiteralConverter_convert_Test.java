package ch.qos.logback.core.pattern;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.junit.jupiter.MockitoExtension;
import java.lang.reflect.Field;
import java.util.stream.Stream;
import static org.junit.jupiter.params.provider.Arguments.arguments;

@ExtendWith(MockitoExtension.class)
class LiteralConverter_convert_Test {

    // Instance under test
    private LiteralConverter<Object> literalConverter;

    // Sample literal used for all tests
    private static final String SAMPLE_LITERAL = "fixedLiteral";

    @BeforeEach
    void setupBeforeEach() {
        // The LiteralConverter class provides a constructor that accepts the literal value.
        // Initialise the instance with the sample literal so that the basic tests (which
        // do not override the field via reflection) receive the expected value.
        literalConverter = new LiteralConverter<>(SAMPLE_LITERAL);
    }

    @AfterEach
    void teardownAfterEach() {
        // Help GC and ensure no accidental state leakage between tests
        literalConverter = null;
    }

    /**
     * Supplies the arguments for {@link #convertReturnsLiteral(Object, String, String, String)}.
     *
     * <p>Each {@code Arguments} entry corresponds to one test case defined in the
     * JSON specification.</p>
     *
     * @return a stream of test arguments
     */
    static Stream<org.junit.jupiter.params.provider.Arguments> convertReturnsLiteralProvider() {
        // 100‑character repetitive string
        String longLiteral = "a".repeat(100);
        return Stream.of(// 1. Literal is null, input is null → expect null
        arguments(null, null, null, "Literal is null; convert should return null for null input"), // 2. Literal is null, input is a non‑null object → expect null
        arguments("anyObject", null, null, "Literal is null; convert should return null for a non‑null input"), // 3. Literal is empty string, input is empty string → expect empty string
        arguments("", "", "", "Literal is empty; convert should return empty string for empty input"), // 4. Regular message literal, integer input
        arguments(123, "Hello, World!", "Hello, World!", "Literal contains a regular message; convert should ignore integer input"), // 5. Same literal, String input
        arguments("sample", "Hello, World!", "Hello, World!", "Literal unchanged for a String input"), // 6. Same literal, generic Object input
        arguments(new Object(), "Hello, World!", "Hello, World!", "Literal unchanged when a generic Object instance is supplied"), // 7. Literal with leading/trailing spaces, null input
        arguments(null, "   leading and trailing spaces   ", "   leading and trailing spaces   ", "Literal with whitespace must be preserved exactly"), // 8. Literal containing Unicode symbols, String input
        arguments("unicode", "✓✔✕✖", "✓✔✕✖", "Literal includes Unicode symbols; they must be returned unchanged"), // 9. Very long literal (100 characters), arbitrary input
        arguments("large", longLiteral, longLiteral, "Long literal should be returned without truncation"), // 10. Custom literal, custom object placeholder input
        arguments("customObject", "CustomLiteral", "CustomLiteral", "Specific literal must be returned irrespective of custom object input"));
    }

    @Test
    void convert_ShouldReturnLiteral_ForNonNullInput() {
        // given
        // any non‑null object
        Object input = new Object();
        // when
        String result = literalConverter.convert(input);
        // then
        assertEquals(SAMPLE_LITERAL, result, "convert should return the literal irrespective of the input object");
    }

    @Test
    void convert_ShouldReturnLiteral_ForNullInput() {
        // given
        // null input should be ignored
        Object input = null;
        // when
        String result = literalConverter.convert(input);
        // then
        assertEquals(SAMPLE_LITERAL, result, "convert should return the literal even when the input is null");
    }

    @Test
    void convert_ShouldReturnLiteral_ForDifferentGenericTypes() {
        // given
        LiteralConverter<String> stringConverter = new LiteralConverter<>("stringLiteral");
        LiteralConverter<Integer> intConverter = new LiteralConverter<>("intLiteral");
        // when
        String stringResult = stringConverter.convert("anyString");
        String intResult = intConverter.convert(12345);
        // then
        assertAll(() -> assertEquals("stringLiteral", stringResult, "String‑typed converter must return its literal"), () -> assertEquals("intLiteral", intResult, "Integer‑typed converter must return its literal"));
    }

    /**
     * Verifies that {@link LiteralConverter#convert(Object)} returns the configured
     * {@code literal} value for a wide range of inputs and literal contents.
     *
     * @param input       the argument supplied to {@code convert}
     * @param literalVal the value to be stored in the {@code literal} field
     * @param expected    the expected return value from {@code convert}
     * @param description a short description used as the assertion message
     */
    @ParameterizedTest(name = "{index}: {3}")
    @MethodSource("convertReturnsLiteralProvider")
    void convertReturnsLiteral(Object input, String literalVal, String expected, String description) throws Exception {
        // -----------------------------------------------------------------
        // Arrange – inject the desired literal into the instance under test
        // -----------------------------------------------------------------
        Field literalField = LiteralConverter.class.getDeclaredField("literal");
        literalField.setAccessible(true);
        literalField.set(literalConverter, literalVal);
        // -----------------------------------------------------------------
        // Act
        // -----------------------------------------------------------------
        String result = literalConverter.convert(input);
        // -----------------------------------------------------------------
        // Assert
        // -----------------------------------------------------------------
        assertEquals(expected, result, description);
    }
}
