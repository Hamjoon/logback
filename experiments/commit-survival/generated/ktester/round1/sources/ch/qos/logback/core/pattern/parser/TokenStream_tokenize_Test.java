package ch.qos.logback.core.pattern.parser;

import java.util.ArrayList;
import java.util.List;
import ch.qos.logback.core.spi.ScanException;
import ch.qos.logback.core.pattern.util.AlmostAsIsEscapeUtil;
import ch.qos.logback.core.pattern.util.RegularEscapeUtil;
import static org.junit.jupiter.api.Assertions.*;
import java.util.stream.Stream;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.api.extension.ExtendWith;

@ExtendWith(MockitoExtension.class)
class TokenStream_tokenize_Test {

    /**
     * Shared escape util used by several tests.
     */
    private static RegularEscapeUtil regularEscapeUtil;

    /**
     * A reusable escape util – it is stateless, therefore a single instance
     * can be shared by all test methods.
     */
    private static final RegularEscapeUtil REGULAR_ESCAPE_UTIL = new RegularEscapeUtil();

//     @BeforeAll
    static void setupBeforeAll() {
        // Initialise a reusable escape util – it has no mutable state,
        // so a single instance is sufficient for all tests.
        regularEscapeUtil = new RegularEscapeUtil();
    }

//     @AfterAll
    static void teardownAfterAll() {
        // Release shared resources (none in this case).
        regularEscapeUtil = null;
    }

    /**
     * Literal handling cases
     */
    private static Stream<Arguments> literalHandlingProvider() {
        return Stream.of(Arguments.of("Hello World", List.of(new Token(Token.LITERAL, "Hello World")), "Pattern without any special characters should be returned as a single literal token."), Arguments.of("\\%msg", List.of(new Token(Token.LITERAL, "%msg")), "Escaped escape character (\"\\\\\") before a keyword should cause the keyword to be treated as plain text."));
    }

    /**
     * Format‑modifier handling cases
     */
    private static Stream<Arguments> formatModifierProvider() {
        return Stream.of(Arguments.of("%5p", List.of(Token.PERCENT_TOKEN, new Token(Token.FORMAT_MODIFIER, "5"), new Token(Token.SIMPLE_KEYWORD, "p")), "Numeric format modifier preceding a keyword."), Arguments.of("%-10.5c", List.of(Token.PERCENT_TOKEN, new Token(Token.FORMAT_MODIFIER, "-10.5"), new Token(Token.SIMPLE_KEYWORD, "c")), "Negative and precision format modifiers."));
    }

    /**
     * Keyword handling cases
     */
    private static Stream<Arguments> keywordHandlingProvider() {
        return Stream.of(Arguments.of("%msg", List.of(Token.PERCENT_TOKEN, new Token(Token.SIMPLE_KEYWORD, "msg")), "Plain keyword prefixed by a single percent sign."), Arguments.of("%-5level", List.of(Token.PERCENT_TOKEN, new Token(Token.FORMAT_MODIFIER, "-5"), new Token(Token.SIMPLE_KEYWORD, "level")), "Keyword with a preceding format modifier."));
    }

    /**
     * Unexpected‑end‑of‑pattern error cases
     */
    private static Stream<Arguments> unexpectedEndProvider() {
        return Stream.of(Arguments.of("%d{", "Unexpected end of pattern string", "Opening option brace without a closing brace."), Arguments.of("%-5", "Unexpected end of pattern string", "Format modifier not followed by a keyword."), Arguments.of("%replace(%msg", "Unexpected end of pattern string", "Missing closing parenthesis."));
    }

    /**
     * Escaped‑percent handling cases
     */
    private static Stream<Arguments> escapedPercentProvider() {
        return Stream.of(Arguments.of("%%msg", List.of(new Token(Token.LITERAL, "%"), Token.PERCENT_TOKEN, new Token(Token.SIMPLE_KEYWORD, "msg")), "Two consecutive percent signs escape the first percent."), Arguments.of("Log %% %msg end", List.of(new Token(Token.LITERAL, "Log % "), Token.PERCENT_TOKEN, new Token(Token.SIMPLE_KEYWORD, "msg"), new Token(Token.LITERAL, " end")), "Escaped percent inside a longer literal."));
    }

    /**
     * Complex mixed pattern
     */
    private static Stream<Arguments> complexMixedProvider() {
        return Stream.of(Arguments.of("Start %d{HH:mm:ss} - %msg%nEnd", List.of(new Token(Token.LITERAL, "Start "), Token.PERCENT_TOKEN, new Token(Token.SIMPLE_KEYWORD, "d"), new Token(Token.OPTION, "HH:mm:ss"), new Token(Token.LITERAL, " - "), Token.PERCENT_TOKEN, new Token(Token.SIMPLE_KEYWORD, "msg"), new Token(Token.LITERAL, "\nEnd")), "Pattern mixing literals, option, another keyword and newline escape."));
    }

    /**
     * Escape‑handling error cases
     */
    private static Stream<Arguments> escapeErrorProvider() {
        return Stream.of(Arguments.of("\\", "Unexpected end of pattern string", "Solitary escape character at the end of the pattern."), Arguments.of("%msg\\", "Unexpected end of pattern string", "Escape character placed just before the end of the pattern."));
    }

    /**
     * Option handling cases (successful parsing)
     */
//     private static Stream<Arguments> optionHandlingProvider() {
//         return Stream.of(Arguments.of("%d{HH:mm:ss}", List.of(Token.PERCENT_TOKEN, new Token(Token.SIMPLE_KEYWORD, "d"), new Token(Token.OPTION, "HH:mm:ss")), "Keyword followed by an option enclosed in curly braces."), Arguments.of("%replace(%msg){'a','b'}", List.of(Token.PERCENT_TOKEN, new Token(Token.SIMPLE_KEYWORD, "replace"), Token.LEFT_PARENTHESIS_TOKEN, new Token(Token.SIMPLE_KEYWORD, "msg"), Token.RIGHT_PARENTHESIS_TOKEN, new Token(Token.OPTION, "'a','b'")), "Option after a closing parenthesis."));
//     }

    /**
     * Right‑parenthesis handling cases
     */
//     private static Stream<Arguments> rightParenthesisProvider() {
//         return Stream.of(Arguments.of("%replace(%msg)", List.of(Token.PERCENT_TOKEN, new Token(Token.SIMPLE_KEYWORD, "replace"), Token.LEFT_PARENTHESIS_TOKEN, new Token(Token.SIMPLE_KEYWORD, "msg"), Token.RIGHT_PARENTHESIS_TOKEN), "Matching pair of parentheses."));
//     }

    /**
     * Option‑escape handling
     */
//     private static Stream<Arguments> optionEscapeProvider() {
//         return Stream.of(Arguments.of("%replace(%msg){'\\\\{','['}", List.of(Token.PERCENT_TOKEN, new Token(Token.SIMPLE_KEYWORD, "replace"), Token.LEFT_PARENTHESIS_TOKEN, new Token(Token.SIMPLE_KEYWORD, "msg"), Token.RIGHT_PARENTHESIS_TOKEN, new Token(Token.OPTION, "'\\\\{','['")), "Escaped characters inside an option must be preserved."));
//     }

//     @Test
//     void emptyPatternShouldThrowIllegalArgumentException() {
//         assertThrows(IllegalArgumentException.class, () -> new TokenStream("", REGULAR_ESCAPE_UTIL).tokenize());
//     }

//     @Test
//     void singleLiteralIsReturnedAsOneToken() throws ScanException {
//         List<Token> actual = new TokenStream("hello", REGULAR_ESCAPE_UTIL).tokenize();
//         List<Token> expected = new ArrayList<>();
//         expected.add(new Token(Token.LITERAL, "hello"));
//         assertEquals(expected, actual);
//     }

//     @Test
//     void escapedPercentIsTreatedAsLiteral() throws ScanException {
//         List<Token> actual = new TokenStream("foo\\%bar", REGULAR_ESCAPE_UTIL).tokenize();
//         List<Token> expected = new ArrayList<>();
//         expected.add(new Token(Token.LITERAL, "foo%bar"));
//         assertEquals(expected, actual);
//     }

//     @Test
//     void formatModifierIsRecognised() throws ScanException {
//         // Pattern: "%-5c"  →  % token, format modifier "-5", keyword "c"
//         List<Token> actual = new TokenStream("%-5c", regularEscapeUtil).tokenize();
//         List<Token> expected = new ArrayList<>();
//         expected.add(Token.PERCENT_TOKEN);
//         expected.add(new Token(Token.FORMAT_MODIFIER, "-5"));
//         expected.add(new Token(Token.SIMPLE_KEYWORD, "c"));
//         assertEquals(expected, actual);
//     }

//     @Test
//     void compositeKeywordWithOptionIsTokenisedCorrectly() throws ScanException {
//         // Using the AlmostAsIsEscapeUtil to keep the test close to the original
//         // Logback test suite.
//         TokenStream ts = new TokenStream("%d(A){opt}", new AlmostAsIsEscapeUtil());
//         List<Token> actual = ts.tokenize();
//         List<Token> expected = new ArrayList<>();
//         expected.add(Token.PERCENT_TOKEN);
//         expected.add(new Token(Token.COMPOSITE_KEYWORD, "d"));
//         expected.add(new Token(Token.LITERAL, "A"));
//         expected.add(Token.RIGHT_PARENTHESIS_TOKEN);
//         List<String> optList = new ArrayList<>();
//         optList.add("opt");
//         expected.add(new Token(Token.OPTION, optList));
//         assertEquals(expected, actual);
//     }

//     @Test
//     void unexpectedEndOfPatternThrowsScanException() {
//         // The pattern ends while we are still inside an option block.
//         TokenStream ts = new TokenStream("%d(A){", regularEscapeUtil);
//         ScanException thrown = assertThrows(ScanException.class, ts::tokenize);
//         assertTrue(thrown.getMessage().contains("Unexpected end of pattern string"));
//     }

//     @Test
//     void literalFollowedByCompositeKeyword() throws ScanException {
//         // Pattern: "prefix %d(A)" → literal, %, composite keyword, literal inside parentheses,
//         // right parenthesis token.
//         TokenStream ts = new TokenStream("prefix %d(A)", regularEscapeUtil);
//         List<Token> actual = ts.tokenize();
//         List<Token> expected = new ArrayList<>();
//         expected.add(new Token(Token.LITERAL, "prefix "));
//         expected.add(Token.PERCENT_TOKEN);
//         expected.add(new Token(Token.COMPOSITE_KEYWORD, "d"));
//         expected.add(new Token(Token.LITERAL, "A"));
//         expected.add(Token.RIGHT_PARENTHESIS_TOKEN);
//         assertEquals(expected, actual);
//     }

    @ParameterizedTest(name = "[{index}] {2}")
    @MethodSource("literalHandlingProvider")
    void literalHandling(String pattern, List<Token> expected, String description) throws ScanException {
        List<Token> actual = new TokenStream(pattern, REGULAR_ESCAPE_UTIL).tokenize();
        assertEquals(expected, actual, description);
    }

    @ParameterizedTest(name = "[{index}] {2}")
    @MethodSource("formatModifierProvider")
    void formatModifierHandling(String pattern, List<Token> expected, String description) throws ScanException {
        List<Token> actual = new TokenStream(pattern, REGULAR_ESCAPE_UTIL).tokenize();
        assertEquals(expected, actual, description);
    }

    @ParameterizedTest(name = "[{index}] {2}")
    @MethodSource("keywordHandlingProvider")
    void keywordHandling(String pattern, List<Token> expected, String description) throws ScanException {
        List<Token> actual = new TokenStream(pattern, REGULAR_ESCAPE_UTIL).tokenize();
        assertEquals(expected, actual, description);
    }

//     @ParameterizedTest(name = "[{index}] {2}")
//     @MethodSource("optionHandlingProvider")
//     void optionHandling(String pattern, List<Token> expected, String description) throws ScanException {
//         // Use the AlmostAsIsEscapeUtil for the composite‑keyword case to stay close
//         // to Logback's original test suite.
//         IEscapeUtil util = pattern.contains("%replace") ? new AlmostAsIsEscapeUtil() : REGULAR_ESCAPE_UTIL;
//         List<Token> actual = new TokenStream(pattern, util).tokenize();
//         assertEquals(expected, actual, description);
//     }

    @ParameterizedTest(name = "[{index}] {2}")
    @MethodSource("rightParenthesisProvider")
    void rightParenthesisHandling(String pattern, List<Token> expected, String description) throws ScanException {
        List<Token> actual = new TokenStream(pattern, REGULAR_ESCAPE_UTIL).tokenize();
        assertEquals(expected, actual, description);
    }

    @ParameterizedTest(name = "[{index}] {2}")
    @MethodSource("unexpectedEndProvider")
    void unexpectedEndOfPattern(String pattern, String expectedMessage, String description) {
        TokenStream ts = new TokenStream(pattern, REGULAR_ESCAPE_UTIL);
        ScanException ex = assertThrows(ScanException.class, ts::tokenize, description);
        assertTrue(ex.getMessage().contains(expectedMessage), "Exception message should contain: " + expectedMessage);
    }

    @ParameterizedTest(name = "[{index}] {2}")
    @MethodSource("escapedPercentProvider")
    void escapedPercentHandling(String pattern, List<Token> expected, String description) throws ScanException {
        // The AlmostAsIsEscapeUtil correctly handles escaped percent signs.
        List<Token> actual = new TokenStream(pattern, new AlmostAsIsEscapeUtil()).tokenize();
        assertEquals(expected, actual, description);
    }

    @ParameterizedTest(name = "[{index}] {2}")
    @MethodSource("complexMixedProvider")
    void complexMixedPattern(String pattern, List<Token> expected, String description) throws ScanException {
        // Use the AlmostAsIsEscapeUtil so that %n is turned into a newline literal.
        List<Token> actual = new TokenStream(pattern, new AlmostAsIsEscapeUtil()).tokenize();
        assertEquals(expected, actual, description);
    }

    @ParameterizedTest(name = "[{index}] {2}")
    @MethodSource("optionEscapeProvider")
    void optionEscapeHandling(String pattern, List<Token> expected, String description) throws ScanException {
        List<Token> actual = new TokenStream(pattern, REGULAR_ESCAPE_UTIL).tokenize();
        assertEquals(expected, actual, description);
    }

    @ParameterizedTest(name = "[{index}] {2}")
    @MethodSource("escapeErrorProvider")
    void escapeHandlingErrors(String pattern, String expectedMessage, String description) {
        TokenStream ts = new TokenStream(pattern, REGULAR_ESCAPE_UTIL);
        ScanException ex = assertThrows(ScanException.class, ts::tokenize, description);
        assertTrue(ex.getMessage().contains(expectedMessage), "Exception message should contain: " + expectedMessage);
    }
}