package ch.qos.logback.core.subst;

import ch.qos.logback.core.CoreConstants;
import ch.qos.logback.core.spi.ScanException;
import org.junit.Test;

import java.util.ArrayList;
import java.util.List;

import static org.junit.Assert.*;

public class TokenizerTest {

    /** --------------------------------------------------------------------
     *  Helper utilities
     *  ----------------------------------------------------------------- */
    private static List<Token> literals(String... texts) {
        List<Token> list = new ArrayList<>();
        for (String t : texts) {
            list.add(new Token(Token.Type.LITERAL, t));
        }
        return list;
    }

    private static void assertTokenListEquals(List<Token> expected, List<Token> actual) {
        assertEquals("Token list size differs", expected.size(), actual.size());
        for (int i = 0; i < expected.size(); i++) {
            Token exp = expected.get(i);
            Token act = actual.get(i);
            assertEquals("Token at index " + i + " differs", exp, act);
        }
    }

    /** --------------------------------------------------------------------
     *  Public method list (extracted from the source)
     *
     *  1. public Tokenizer(String pattern)
     *  2. public List<Token> tokenize() throws ScanException
     *  ----------------------------------------------------------------- */

    /** --------------------------------------------------------------------
     *  Basic functionality tests – one test per public method
     *  ----------------------------------------------------------------- */

    @Test
    public void testConstructorCreatesObject() {
        String pattern = "sample";
        Tokenizer tokenizer = new Tokenizer(pattern);
        assertNotNull(tokenizer);
    }

    @Test
    public void testTokenizeSimpleLiteral() throws ScanException {
        String pattern = "plainText";
        Tokenizer tokenizer = new Tokenizer(pattern);
        List<Token> tokens = tokenizer.tokenize();

        List<Token> expected = literals("plainText");
        assertTokenListEquals(expected, tokens);
    }

    /** --------------------------------------------------------------------
     *  Edge‑case & exception tests
     *  ----------------------------------------------------------------- */

    @Test(expected = NullPointerException.class)
    public void testConstructorWithNullPatternThrowsNPE() {
        new Tokenizer(null);
    }

    @Test
    public void testEmptyPatternReturnsEmptyList() throws ScanException {
        Tokenizer tokenizer = new Tokenizer("");
        List<Token> tokens = tokenizer.tokenize();
        assertTrue(tokens.isEmpty());
    }

    @Test
    public void testPatternEndingWithColonAddsColonToLiteral() throws ScanException {
        Tokenizer tokenizer = new Tokenizer("foo:");
        List<Token> tokens = tokenizer.tokenize();

        List<Token> expected = literals("foo:");
        assertTokenListEquals(expected, tokens);
    }

    @Test
    public void testPatternEndingWithDollarAddsDollarToLiteral() throws ScanException {
        Tokenizer tokenizer = new Tokenizer("foo$");
        List<Token> tokens = tokenizer.tokenize();

        List<Token> expected = literals("foo$");
        assertTokenListEquals(expected, tokens);
    }

    @Test
    public void testSimpleVariableWithoutBracesIsTreatedAsLiteral() throws ScanException {
        Tokenizer tokenizer = new Tokenizer("$var");
        List<Token> tokens = tokenizer.tokenize();

        List<Token> expected = literals("$var");
        assertTokenListEquals(expected, tokens);
    }

    @Test
    public void testStartTokenWithOpeningBrace() throws ScanException {
        Tokenizer tokenizer = new Tokenizer("${");
        List<Token> tokens = tokenizer.tokenize();

        List<Token> expected = new ArrayList<>();
        expected.add(Token.START_TOKEN);
        assertTokenListEquals(expected, tokens);
    }

    @Test
    public void testDefaultSeparatorToken() throws ScanException {
        Tokenizer tokenizer = new Tokenizer("prefix:-");
        List<Token> tokens = tokenizer.tokenize();

        List<Token> expected = new ArrayList<>();
        expected.addAll(literals("prefix"));
        expected.add(Token.DEFAULT_SEP_TOKEN);
        assertTokenListEquals(expected, tokens);
    }

    @Test
    public void testCurlyBraceTokensAreRecognised() throws ScanException {
        Tokenizer tokenizer = new Tokenizer("a{b}");
        List<Token> tokens = tokenizer.tokenize();

        List<Token> expected = new ArrayList<>();
        expected.addAll(literals("a"));
        expected.add(Token.CURLY_LEFT_TOKEN);
        expected.addAll(literals("b"));
        expected.add(Token.CURLY_RIGHT_TOKEN);
        assertTokenListEquals(expected, tokens);
    }

    @Test
    public void testComplexPatternWithAllFeatures() throws ScanException {
        // pattern: ${name:-defaultValue}
        String pattern = "${name:-defaultValue}";
        Tokenizer tokenizer = new Tokenizer(pattern);
        List<Token> tokens = tokenizer.tokenize();

        List<Token> expected = new ArrayList<>();
        // START_TOKEN for "${"
        expected.add(Token.START_TOKEN);
        // literal "name"
        expected.addAll(literals("name"));
        // DEFAULT_SEP_TOKEN for ":-"
        expected.add(Token.DEFAULT_SEP_TOKEN);
        // literal "defaultValue"
        expected.addAll(literals("defaultValue"));
        // CURLY_RIGHT_TOKEN for "}"
        expected.add(Token.CURLY_RIGHT_TOKEN);

        assertTokenListEquals(expected, tokens);
    }

    @Test
    public void testDefaultValueStateWithColonAndNonSpecialChar() throws ScanException {
        // pattern "key:val" – colon should become part of the next literal
        Tokenizer tokenizer = new Tokenizer("key:val");
        List<Token> tokens = tokenizer.tokenize();

        List<Token> expected = new ArrayList<>();
        expected.addAll(literals("key"));
        expected.addAll(literals(":val"));
        assertTokenListEquals(expected, tokens);
    }

    @Test
    public void testMultipleLiteralsAndTokensMixed() throws ScanException {
        // pattern "pre${var}mid:-suf"
        String pattern = "pre${var}mid:-suf";
        Tokenizer tokenizer = new Tokenizer(pattern);
        List<Token> tokens = tokenizer.tokenize();

        List<Token> expected = new ArrayList<>();
        expected.addAll(literals("pre"));
        expected.add(Token.START_TOKEN);
        expected.addAll(literals("var"));
        expected.add(Token.CURLY_RIGHT_TOKEN);
        expected.addAll(literals("mid"));
        expected.add(Token.DEFAULT_SEP_TOKEN);
        expected.addAll(literals("suf"));
        assertTokenListEquals(expected, tokens);
    }

    /** --------------------------------------------------------------------
     *  Additional sanity checks – ensuring internal state transitions
     *  ----------------------------------------------------------------- */

    @Test
    public void testConsecutiveDollarSignsProduceLiterals() throws ScanException {
        Tokenizer tokenizer = new Tokenizer("$$$");
        List<Token> tokens = tokenizer.tokenize();

        // "$$" becomes literal "$$", third "$" becomes start state without following char,
        // thus trailing "$" is added as literal.
        List<Token> expected = literals("$$$");
        assertTokenListEquals(expected, tokens);
    }

    @Test
    public void testColonFollowedByDashProducesDefaultSeparatorToken() throws ScanException {
        Tokenizer tokenizer = new Tokenizer("a:-");
        List<Token> tokens = tokenizer.tokenize();

        List<Token> expected = new ArrayList<>();
        expected.addAll(literals("a"));
        expected.add(Token.DEFAULT_SEP_TOKEN);
        assertTokenListEquals(expected, tokens);
    }
}
