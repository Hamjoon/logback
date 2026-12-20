package ch.qos.logback.core.pattern.parser;
import ch.qos.logback.core.pattern.util.RestrictedEscapeUtil;


import ch.qos.logback.core.CoreConstants;
import ch.qos.logback.core.pattern.util.IEscapeUtil;
import ch.qos.logback.core.pattern.util.RegularEscapeUtil;
import ch.qos.logback.core.spi.ScanException;
import org.junit.Test;

import java.util.List;
import java.util.ArrayList;

import static org.junit.Assert.*;

public class TokenStreamTest {

    /**
     * Helper that tokenizes a pattern using the default {@link RegularEscapeUtil}
     * and returns the resulting token list.
     */
    private List<Token> tokenize(String pattern) throws ScanException {
        TokenStream ts = new TokenStream(pattern);
        return ts.tokenize();
    }

    /**
     * Verify that a pattern consisting only of literal characters results
     * in a single LITERAL token containing the whole pattern.
     */
    @Test
    public void testLiteralOnly() throws Exception {
        List<Token> tokens = tokenize("plainText123");
        assertEquals(1, tokens.size());

        Token t = tokens.get(0);
        assertEquals(Token.LITERAL, t.getType());
        assertEquals("plainText123", t.getValue());
    }

    /**
     * Verify that escaped percent, left‑parenthesis and right‑parenthesis
     * characters are treated as literals and do not trigger token state changes.
     */
    @Test
    public void testEscapedSpecialChars() throws Exception {
        // pattern: a\%b\)c\{d
        // The backslash escapes %, ), and { (the curly left is also escapable)
        List<Token> tokens = tokenize("a\\%b\\)c\\{d");
        assertEquals(1, tokens.size());

        Token t = tokens.get(0);
        assertEquals(Token.LITERAL, t.getType());
        // Expected literal after processing escapes: a%b)c{d
        assertEquals("a%b)c{d", t.getValue());
    }

    /**
     * Verify handling of a simple format modifier followed by a simple keyword.
     * Pattern: %d   (percent → format modifier, then identifier 'd')
     */
    @Test
    public void testFormatModifierAndSimpleKeyword() throws Exception {
        List<Token> tokens = tokenize("%d");
        assertEquals(2, tokens.size());

        // First token must be the percent token that starts a conversion
        Token percent = tokens.get(0);
        assertEquals(Token.PERCENT_TOKEN.getType(), percent.getType());

        // Second token must be a simple keyword with value "d"
        Token keyword = tokens.get(1);
        assertEquals(Token.SIMPLE_KEYWORD, keyword.getType());
        assertEquals("d", keyword.getValue());
    }

    /**
     * Verify that a left parenthesis after a format modifier creates a
     * BARE_COMPOSITE_KEYWORD token and switches back to literal state.
     * Pattern: %d(
     */
    @Test
    public void testCompositeKeywordBareToken() throws Exception {
        List<Token> tokens = tokenize("%d(");
        assertEquals(2, tokens.size());

        // % token
        Token percent = tokens.get(0);
        assertEquals(Token.PERCENT_TOKEN.getType(), percent.getType());

        // BARE_COMPOSITE_KEYWORD token (the '(' itself)
        Token bareComposite = tokens.get(1);
        assertEquals(Token.BARE_COMPOSITE_KEYWORD_TOKEN.getType(), bareComposite.getType());
    }

    /**
     * Verify that a keyword followed by an option block (curly braces) is
     * processed without throwing an exception. The exact content of the option
     * block is delegated to {@link OptionTokenizer}; we only assert that the
     * token list contains the expected keyword token and that tokenisation
     * completes successfully.
     *
     * Pattern: %msg{foo}
     */
    @Test
    public void testKeywordWithOption() throws Exception {
        // The concrete behaviour of OptionTokenizer is not part of this test;
        // we only need to ensure that tokenisation does not fail and that the
        // keyword token appears before any option handling.
        List<Token> tokens = tokenize("%msg{foo}");
        // Expected tokens:
        // 1) PERCENT_TOKEN
        // 2) SIMPLE_KEYWORD "msg"
        // 3) OPTION token(s) – the exact number depends on OptionTokenizer,
        //    but there must be at least one token after the keyword.
        assertTrue(tokens.size() >= 2);
        assertEquals(Token.PERCENT_TOKEN.getType(), tokens.get(0).getType());
        Token keyword = tokens.get(1);
        assertEquals(Token.SIMPLE_KEYWORD, keyword.getType());
        assertEquals("msg", keyword.getValue());
    }

    /**
     * Verify that an unexpected end of pattern while the parser is in the
     * OPTION_STATE results in a {@link ScanException}.
     * Pattern: %msg{
     */
    @Test(expected = ScanException.class)
    public void testUnexpectedEndInOptionStateThrows() throws Exception {
        tokenize("%msg{");
    }

    /**
     * Verify that a pattern consisting of a single escape character does not
     * produce any tokens and does not throw an exception.
     * The escape method will attempt to read a following character, find none,
     * and silently ignore it.
     */
    @Test
    public void testLoneEscapeCharacterProducesNoTokens() throws Exception {
        List<Token> tokens = tokenize("\\");
        assertTrue("Expected an empty token list", tokens.isEmpty());
    }

    /**
     * Verify that a right parenthesis occurring in literal state creates a
     * RIGHT_PARENTHESIS token and that the following character is processed
     * correctly (including handling of an escaped percent after the parenthesis).
     *
     * Pattern: abc)\\%def
     */
    @Test
    public void testRightParenthesisAndFollowingEscape() throws Exception {
        List<Token> tokens = tokenize("abc)\\%def");
        // Expected token sequence:
        // 1) LITERAL "abc"
        // 2) RIGHT_PARENTHESIS_TOKEN
        // 3) LITERAL "%def"   (because the escaped percent becomes a literal)
        assertEquals(3, tokens.size());

        Token t0 = tokens.get(0);
        assertEquals(Token.LITERAL, t0.getType());
        assertEquals("abc", t0.getValue());

        Token t1 = tokens.get(1);
        assertEquals(Token.RIGHT_PARENTHESIS_TOKEN.getType(), t1.getType());

        Token t2 = tokens.get(2);
        assertEquals(Token.LITERAL, t2.getType());
        assertEquals("%def", t2.getValue());
    }

    /**
     * Verify that the {@code escape} method works correctly when an escape
     * character is followed by a character that is not in the allowed set.
     * The character should be appended as‑is.
     *
     * Pattern: a\\xb   (the second backslash escapes 'x', which is not a
     * special char, so the result should be "axxb")
     */
    @Test
    public void testEscapeWithNonSpecialChar() throws Exception {
        List<Token> tokens = tokenize("a\\xb");
        assertEquals(1, tokens.size());
        Token t = tokens.get(0);
        assertEquals(Token.LITERAL, t.getType());
        // After processing: a + x + b -> "axb"
        assertEquals("axb", t.getValue());
    }

    /**
     * Verify that using a custom {@link IEscapeUtil} (here {@link RestrictedEscapeUtil})
     * does not affect the overall tokenisation of a simple pattern.
     */
    @Test
    public void testCustomEscapeUtil() throws Exception {
        IEscapeUtil restricted = new RestrictedEscapeUtil();
        TokenStream ts = new TokenStream("%d{foo}", restricted);
        List<Token> tokens = ts.tokenize();

        // The pattern is still valid; we only check that tokenisation succeeds.
        assertTrue(tokens.size() >= 2);
        assertEquals(Token.PERCENT_TOKEN.getType(), tokens.get(0).getType());
    }

    /**
     * Verify that an illegal (null or empty) pattern results in an
     * {@link IllegalArgumentException} as per the constructor contract.
     */
    @Test(expected = IllegalArgumentException.class)
    public void testNullPatternThrows() {
        new TokenStream(null);
    }

    @Test(expected = IllegalArgumentException.class)
    public void testEmptyPatternThrows() {
        new TokenStream("");
    }
}
