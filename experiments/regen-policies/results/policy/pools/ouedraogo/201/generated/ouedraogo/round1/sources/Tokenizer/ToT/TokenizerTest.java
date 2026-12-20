package ch.qos.logback.core.subst;

import ch.qos.logback.core.CoreConstants;
import ch.qos.logback.core.spi.ScanException;
import org.junit.Test;

import java.util.ArrayList;
import java.util.List;

import static org.junit.Assert.*;

public class TokenizerTest {

    /**
     * Helper that tokenizes the supplied pattern and returns the list of tokens.
     */
    private List<Token> tokenize(String pattern) throws ScanException {
        return new Tokenizer(pattern).tokenize();
    }

    /**
     * Helper that builds a list containing only literal tokens.
     */
    private List<Token> literals(String... parts) {
        List<Token> list = new ArrayList<>();
        for (String part : parts) {
            list.add(new Token(Token.Type.LITERAL, part));
        }
        return list;
    }

    /**
     * 1️⃣  Simple literal – no special characters.
     *
     * Input: "plainText"
     * Expected: one LITERAL token with payload "plainText".
     */
    @Test
    public void testLiteralOnly() throws ScanException {
        List<Token> expected = literals("plainText");
        assertEquals(expected, tokenize("plainText"));
    }

    /**
     * 2️⃣  Variable start token – "${".
     *
     * Input: "prefix${var}"
     * Expected tokens:
     *   LITERAL "prefix"
     *   START_TOKEN (represents "$")
     *   CURLY_LEFT_TOKEN ("{")
     *   LITERAL "var"
     *   CURLY_RIGHT_TOKEN ("}")
     */
    @Test
    public void testVariableStartAndBraces() throws ScanException {
        List<Token> expected = new ArrayList<>();
        expected.addAll(literals("prefix"));
        expected.add(Token.START_TOKEN);          // the '$' that begins a variable
        expected.add(Token.CURLY_LEFT_TOKEN);     // the '{' after the '$'
        expected.addAll(literals("var"));
        expected.add(Token.CURLY_RIGHT_TOKEN);    // closing '}'
        assertEquals(expected, tokenize("prefix${var}"));
    }

    /**
     * 3️⃣  Default value separator handling.
     *
     * Input: "${var:-def}"
     * Expected tokens:
     *   START_TOKEN, CURLY_LEFT_TOKEN, LITERAL "var",
     *   DEFAULT_SEP_TOKEN (the ':' after '-'), LITERAL "def", CURLY_RIGHT_TOKEN
     *
     * The parser treats “:-” as a colon that switches to DEFAULT_VAL_STATE,
     * then the dash is emitted as DEFAULT_SEP_TOKEN, after which the remainder
     * becomes a literal.
     */
    @Test
    public void testDefaultValueSeparator() throws ScanException {
        List<Token> expected = new ArrayList<>();
        expected.add(Token.START_TOKEN);
        expected.add(Token.CURLY_LEFT_TOKEN);
        expected.addAll(literals("var"));
        expected.add(Token.DEFAULT_SEP_TOKEN);    // the dash after colon
        expected.addAll(literals("def"));
        expected.add(Token.CURLY_RIGHT_TOKEN);
        assertEquals(expected, tokenize("${var:-def}"));
    }

    /**
     * 4️⃣  Trailing colon (LOGBACK‑1140). The colon at the end of the pattern
     * must be turned into a literal ':' token.
     *
     * Input: "abc:"
     * Expected: LITERAL "abc:" (single token)
     */
    @Test
    public void testTrailingColonBecomesLiteral() throws ScanException {
        List<Token> expected = literals("abc:");
        assertEquals(expected, tokenize("abc:"));
    }

    /**
     * 5️⃣  Trailing dollar (LOGBACK‑1149). The dollar at the end of the pattern
     * must be emitted as a literal '$' token.
     *
     * Input: "xyz$"
     * Expected: LITERAL "xyz$"
     */
    @Test
    public void testTrailingDollarBecomesLiteral() throws ScanException {
        List<Token> expected = literals("xyz$");
        assertEquals(expected, tokenize("xyz$"));
    }

    /**
     * 6️⃣  Empty pattern – should produce an empty token list.
     */
    @Test
    public void testEmptyPattern() throws ScanException {
        List<Token> expected = new ArrayList<>();
        assertEquals(expected, tokenize(""));
    }

    /**
     * 7️⃣  Mixed literals, escaped dollars and colons inside literals.
     *
     * Input: "a$${b}:c"
     * Explanation:
     *   - "a" literal
     *   - "$$" -> first '$' switches to START_STATE, second '$' is treated as literal
     *   - "{b}" becomes CURLY_LEFT, LITERAL "b", CURLY_RIGHT
     *   - ':' switches to DEFAULT_VAL_STATE, but because the next character is 'c' (not '-', '$', or '{')
     *     it is turned into a literal ":c"
     *
     * Expected token sequence:
     *   LITERAL "a$"
     *   START_TOKEN
     *   CURLY_LEFT_TOKEN
     *   LITERAL "b"
     *   CURLY_RIGHT_TOKEN
     *   LITERAL ":c"
     */
    @Test
    public void testComplexMixedPattern() throws ScanException {
        List<Token> expected = new ArrayList<>();
        expected.addAll(literals("a$"));
        expected.add(Token.START_TOKEN);
        expected.add(Token.CURLY_LEFT_TOKEN);
        expected.addAll(literals("b"));
        expected.add(Token.CURLY_RIGHT_TOKEN);
        expected.addAll(literals(":c"));
        assertEquals(expected, tokenize("a$${b}:c"));
    }

    /**
     * 8️⃣  Default value state where the colon is followed by a dash.
     *
     * Input: "${var:-}"
     * Expected tokens:
     *   START_TOKEN, CURLY_LEFT_TOKEN, LITERAL "var", DEFAULT_SEP_TOKEN,
     *   LITERAL "" (nothing after dash), CURLY_RIGHT_TOKEN
     *
     * The empty default part should *not* generate an extra literal token;
     * only the dash token appears.
     */
    @Test
    public void testDefaultValueWithEmptyDefault() throws ScanException {
        List<Token> expected = new ArrayList<>();
        expected.add(Token.START_TOKEN);
        expected.add(Token.CURLY_LEFT_TOKEN);
        expected.addAll(literals("var"));
        expected.add(Token.DEFAULT_SEP_TOKEN);
        // No literal after dash because the buffer stays empty.
        expected.add(Token.CURLY_RIGHT_TOKEN);
        assertEquals(expected, tokenize("${var:-}"));
    }

    /**
     * 9️⃣  Verify that {@code addLiteralToken} never adds an empty literal.
     *
     * This is indirectly tested by the pattern "${:}" – after the colon the
     * parser switches to DEFAULT_VAL_STATE, sees a '}' which triggers the
     * default case, causing a literal ':' to be added. The ':' is the only
     * payload; there must be no empty literal token before it.
     */
    @Test
    public void testNoEmptyLiteralAdded() throws ScanException {
        List<Token> expected = new ArrayList<>();
        expected.add(Token.START_TOKEN);
        expected.add(Token.CURLY_LEFT_TOKEN);
        // The colon becomes a literal token (":") – no preceding empty token.
        expected.addAll(literals(":"));
        expected.add(Token.CURLY_RIGHT_TOKEN);
        assertEquals(expected, tokenize("${:}"));
    }

    /**
     * 10️⃣  Verify that a literal containing only special characters is captured
     * correctly when they are escaped by the state machine.
     *
     * Input: "$${$${}"
     * Expected token sequence:
     *   LITERAL "$"          (first '$' starts START_STATE, second '$' becomes literal)
     *   START_TOKEN          (third '$' starts another variable)
     *   CURLY_LEFT_TOKEN     (the following '{')
     *   LITERAL "$"          (literal dollar after the start)
     *   CURLY_LEFT_TOKEN     (final '{')
     */
    @Test
    public void testEscapedSpecialCharacters() throws ScanException {
        List<Token> expected = new ArrayList<>();
        expected.addAll(literals("$"));
        expected.add(Token.START_TOKEN);
        expected.add(Token.CURLY_LEFT_TOKEN);
        expected.addAll(literals("$"));
        expected.add(Token.CURLY_LEFT_TOKEN);
        assertEquals(expected, tokenize("$${$${}"));
    }
}
