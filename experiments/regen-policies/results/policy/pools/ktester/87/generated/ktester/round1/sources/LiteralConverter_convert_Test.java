package ch.qos.logback.core.pattern;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import static org.junit.jupiter.api.Assertions.*;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.Arguments;
import java.util.stream.Stream;

@ExtendWith(MockitoExtension.class)
class LiteralConverter_convert_Test {

    private static final String SAMPLE_LITERAL = "testLiteral";

    private LiteralConverter<Object> converter;

    @BeforeEach
    void setupBeforeEach() {
        // Initialise the converter with a non‑null literal for the majority of tests.
        converter = new LiteralConverter<>(SAMPLE_LITERAL);
    }

    @AfterEach
    void teardownAfterEach() {
        // No per‑test cleanup required.
        converter = null;
    }

    /**
     * Supplies the matrix of test data extracted from the JSON description.
     * The order of arguments is: literal, input, expectedResult.
     */
    private static Stream<Arguments> provideConvertScenarios() {
        // used for the “new Object()” cases
        Object anyObject = new Object();
        return Stream.of(// 1. literal = null → always returns null
        Arguments.of(null, null, null), Arguments.of(null, "anyString", null), // 2. literal = empty string → returns empty string for any input
        Arguments.of("", null, ""), Arguments.of("", 12345, ""), // 3. literal = normal non‑empty string
        Arguments.of("Hello, World!", "test", "Hello, World!"), Arguments.of("Hello, World!", anyObject, "Hello, World!"), // 4. literal = whitespace only (spaces, tab, newline)
        Arguments.of("   \t\n   ", "ignored", "   \t\n   "), // 5. literal = special characters with escape sequences
        Arguments.of("Special chars: \n \t \r !@#$%^&*()", null, "Special chars: \n \t \r !@#$%^&*()"), Arguments.of("Special chars: \n \t \r !@#$%^&*()", "any", "Special chars: \n \t \r !@#$%^&*()"));
    }

    @Test
    void convert_returnsLiteralRegardlessOfInput() {
        // given
        Object anyInput = new Object();
        // when
        String result = converter.convert(anyInput);
        // then
        assertEquals(SAMPLE_LITERAL, result, "convert should return the literal supplied at construction");
    }

    @Test
    void convert_ignoresNullInput() {
        // when
        String result = converter.convert(null);
        // then
        assertEquals(SAMPLE_LITERAL, result, "convert should return the literal even when the input is null");
    }

    @Test
    void convert_returnsNullWhenLiteralIsNull() {
        // given a converter whose literal is null
        LiteralConverter<Object> nullLiteralConverter = new LiteralConverter<>(null);
        // when
        String result = nullLiteralConverter.convert(new Object());
        // then
        assertNull(result, "convert should return null when the stored literal is null");
    }

    /**
     * Parameterised test that validates the contract “the input is ignored”.
     * Each row defines:
     *   – the literal stored inside the {@link LiteralConverter}
     *   – the argument passed to {@code convert}
     *   – the expected return value (null or a concrete string)
     */
    @ParameterizedTest(name = "[{index}] literal=''{0}'' input=''{1}'' => expected=''{2}''")
    @MethodSource("provideConvertScenarios")
    void convert_returnsExpectedLiteral(String literal, Object input, String expected) {
        // Arrange – create a fresh converter for the supplied literal
        LiteralConverter<Object> localConverter = new LiteralConverter<>(literal);
        // Act
        String actual = localConverter.convert(input);
        // Assert – handle the null‑expected case separately for clearer diagnostics
        if (expected == null) {
            assertNull(actual, () -> String.format("Expected null when literal is null, but got '%s'", actual));
        } else {
            assertEquals(expected, actual, () -> String.format("Literal='%s', input='%s' – expected '%s' but got '%s'", literal, input, expected, actual));
        }
    }
}
