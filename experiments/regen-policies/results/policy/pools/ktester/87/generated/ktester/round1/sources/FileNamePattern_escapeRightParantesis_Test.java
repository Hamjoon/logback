package ch.qos.logback.core.rolling.helper;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import ch.qos.logback.core.Context;
import ch.qos.logback.core.ContextBase;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.stream.Stream;

@ExtendWith(MockitoExtension.class)
class FileNamePattern_escapeRightParantesis_Test {

    private static Context context;

    private FileNamePattern fileNamePattern;

    @BeforeAll
    static void setupBeforeAll() {
        // a simple Context implementation provided by Logback
        context = new ContextBase();
    }

    @BeforeEach
    void setupBeforeEach() {
        // initialise with a harmless pattern; we will overwrite the field in each test
        fileNamePattern = new FileNamePattern("placeholder", context);
    }

    @AfterEach
    void teardownAfterEach() {
        fileNamePattern = null;
    }

    @AfterAll
    static void teardownAfterAll() {
        // nothing special to clean up for the Context
        context = null;
    }

    /**
     * Provides a stream of arguments representing the different scenarios
     * described in the JSON test specification.
     *
     * Each {@link Arguments} consists of:
     *   1. {@code pattern} – the internal pattern string to set on the instance.
     *   2. {@code argument} – the value passed to {@code escapeRightParantesis}.
     *   3. {@code expectedResult} – the expected escaped string (null when an
     *      exception is expected).
     *   4. {@code expectException} – {@code true} if a {@link NullPointerException}
     *      is expected.
     */
    private static Stream<Arguments> escapeRightParenthesisCases() {
        return Stream.of(// 1. pattern == null → NPE
        Arguments.of(null, "anyString", null, true), // 2. No right parenthesis → unchanged
        Arguments.of("abc", "ignored", "abc", false), // 3. Single right parenthesis
        Arguments.of("a)bc", "doesNotMatter", "a\\)bc", false), // 4. Multiple right parentheses, pattern ")a)"
        Arguments.of(")a)", "xyz", "\\)a\\)", false), // 5. Already escaped right parenthesis plus a raw one: "a\\)b)"
        Arguments.of("a\\)b)", "unused", "a\\\\)b\\)", false), // 6. Simple case with argument null
        Arguments.of("test)", null, "test\\)", false), // 7. Mixed left/right parentheses: "(((abc)))"
        Arguments.of("(((abc)))", "differentInput", "(((abc\\)\\)\\))", false), // 8. Unicode characters surrounding a right parenthesis
        Arguments.of("α)β", "irrelevant", "α\\)β", false), // 9. Argument null but pattern still processed (duplicate of 6, kept for completeness)
        Arguments.of("test)", null, "test\\)", false));
    }

    @Test
    void shouldReturnUnchangedStringWhenNoRightParenthesisPresent() {
        // GIVEN
        fileNamePattern.pattern = "noParenthesisHere";
        // WHEN
        String escaped = fileNamePattern.escapeRightParantesis("anyInput");
        // THEN
        assertEquals("noParenthesisHere", escaped, "Pattern without ')' should be returned unchanged");
    }

    @Test
    void shouldEscapeSingleRightParenthesis() {
        // GIVEN
        fileNamePattern.pattern = "abc)def";
        // WHEN
        String escaped = fileNamePattern.escapeRightParantesis("ignored");
        // THEN
        assertEquals("abc\\)def", escaped, "A single ')' should be escaped as '\\)'");
    }

    @Test
    void shouldEscapeMultipleRightParentheses() {
        // GIVEN
        fileNamePattern.pattern = ")start)middle)end)";
        // WHEN
        String escaped = fileNamePattern.escapeRightParantesis(null);
        // THEN
        assertEquals("\\)start\\)middle\\)end\\)", escaped, "All ')' characters must be escaped");
    }

    @Test
    void shouldNotUseMethodArgumentWhenEscaping() {
        // GIVEN
        fileNamePattern.pattern = "foo)bar";
        String bogusArgument = "this)should)not)matter";
        // WHEN
        String escaped = fileNamePattern.escapeRightParantesis(bogusArgument);
        // THEN
        assertEquals("foo\\)bar", escaped, "Result must be based solely on the instance's pattern field, not on the argument");
    }

    @Test
    void shouldEscapeAlreadyEscapedParenthesesAgain() {
        // GIVEN
        fileNamePattern.pattern = "already\\)escaped)";
        // WHEN
        String escaped = fileNamePattern.escapeRightParantesis("");
        // THEN
        // The existing "\)" stays as is, the trailing ')' gets escaped
        assertEquals("already\\)escaped\\)", escaped, "Existing escaped sequences should remain unchanged while new ')' are escaped");
    }

    @ParameterizedTest(name = "[{index}] pattern=''{0}'' argument=''{1}'' → expected=''{2}''")
    @MethodSource("escapeRightParenthesisCases")
    void shouldEscapeRightParenthesesAccordingToSpecification(String pattern, String argument, String expectedResult, boolean expectException) {
        // Arrange: set the internal pattern field
        fileNamePattern.pattern = pattern;
        // Act & Assert
        if (expectException) {
            assertThrows(NullPointerException.class, () -> fileNamePattern.escapeRightParantesis(argument), "When pattern is null a NullPointerException must be thrown");
        } else {
            String actual = fileNamePattern.escapeRightParantesis(argument);
            assertEquals(expectedResult, actual, () -> String.format("Escaping failed for pattern='%s' and argument='%s'", pattern, argument));
        }
    }
}
