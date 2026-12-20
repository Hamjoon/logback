package ch.qos.logback.core.rolling.helper;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.ContextBase;
import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.*;
import java.lang.reflect.Field;
import java.util.stream.Stream;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class FileNamePattern_escapeRightParantesis_Test {

    private Context context;

    @BeforeEach
    void setupBeforeEach() {
        // a fresh Context for each test case
        context = new ContextBase();
    }

    private static Stream<Arguments> normalReplacementProvider() {
        return Stream.of(Arguments.of("Pattern contains a single right parenthesis – any input string", "anyString", "abc\\)def"), Arguments.of("Input argument ignored – different input string", "differentInput", "abc\\)def"));
    }

    private static Stream<Arguments> nullPatternProvider() {
        return Stream.of(Arguments.of("Internal pattern is null – input argument also null", null), Arguments.of("Internal pattern is null – non‑null input argument", "anyString"));
    }

    /**
     * Verify that a pattern containing a single right parenthesis is escaped
     * correctly.
     */
    @Test
    void escapeSingleRightParenthesis() {
        String originalPattern = "foo)";
        FileNamePattern fnp = new FileNamePattern(originalPattern, context);
        // direct invocation of the package‑private method
        String escaped = fnp.escapeRightParantesis(originalPattern);
        assertEquals("foo\\)", escaped, "Single ')' should be escaped");
        // the original pattern stored inside the instance must stay unchanged
        assertEquals(originalPattern, fnp.getPattern(), "Original pattern field must not be mutated");
    }

    /**
     * Verify that multiple right parentheses are all escaped.
     */
    @Test
    void escapeMultipleRightParentheses() {
        String originalPattern = "a)bc)d)";
        FileNamePattern fnp = new FileNamePattern(originalPattern, context);
        String escaped = fnp.escapeRightParantesis(originalPattern);
        assertEquals("a\\)bc\\)d\\)", escaped, "All ')' characters should be escaped");
    }

    /**
     * Verify that a pattern without any right parenthesis is returned unchanged.
     */
    @Test
    void escapeNoRightParenthesis() {
        String originalPattern = "no-parenthesis-here";
        FileNamePattern fnp = new FileNamePattern(originalPattern, context);
        String escaped = fnp.escapeRightParantesis(originalPattern);
        assertEquals(originalPattern, escaped, "Pattern without ')' should be unchanged");
    }

    /**
     * Ensure that the method does not depend on the (unused) input argument.
     * Passing a different string should still escape the instance's pattern.
     */
    @Test
    void ignoreInputArgument() {
        String pattern = "test)";
        FileNamePattern fnp = new FileNamePattern(pattern, context);
        // Pass a completely different string – the method should still operate
        // on the instance's internal pattern, not on the argument.
        String escaped = fnp.escapeRightParantesis("irrelevant");
        assertEquals("test\\)", escaped, "Method should escape the instance's pattern irrespective of the argument");
    }

    /**
     * Normal replacement cases – the internal pattern is "abc)def". The supplied
     * argument is ignored, therefore both test rows produce the same result.
     */
    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("normalReplacementProvider")
    void escapeRightParenthesis_normalReplacement(String description, String inputArgument, String expected) {
        // Arrange: pattern containing a single right parenthesis
        String internalPattern = "abc)def";
        FileNamePattern fnp = new FileNamePattern(internalPattern, context);
        // Act
        String result = fnp.escapeRightParantesis(inputArgument);
        // Assert
        assertEquals(expected, result, description);
        // Verify that the internal pattern itself is unchanged
        assertEquals(internalPattern, fnp.getPattern(), "The instance's pattern field must remain unchanged");
    }

    /**
     * Cases where the internal {@code pattern} field is {@code null}. According
     * to the implementation, invoking {@code replace} on a {@code null}
     * reference throws a {@link NullPointerException}. The test verifies that
     * this exception is thrown irrespective of the supplied argument.
     */
    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("nullPatternProvider")
    void escapeRightParenthesis_nullPattern(String description, String inputArgument) throws Exception {
        // Arrange: create an instance with a non‑null pattern first, then force it to null
        FileNamePattern fnp = new FileNamePattern("doesNotMatter", context);
        // Use reflection to set the private field 'pattern' to null
        Field patternField = FileNamePattern.class.getDeclaredField("pattern");
        patternField.setAccessible(true);
        patternField.set(fnp, null);
        // Act & Assert
        assertThrows(NullPointerException.class, () -> fnp.escapeRightParantesis(inputArgument), description);
    }
}