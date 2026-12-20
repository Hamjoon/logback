package ch.qos.logback.core.subst;

import ch.qos.logback.core.CoreConstants;
import ch.qos.logback.core.spi.ScanException;
import org.junit.Test;

import java.util.List;

import static org.junit.Assert.*;

public class TokenizerTest {

    /**
     * Helper that runs the tokenizer and returns the list of tokens.
     */
    private List<Token> tokenize(String pattern) throws ScanException {
        Tokenizer tokenizer = new Tokenizer(pattern);
        return tokenizer.tokenize();
    }

    /**
     * Verify that an empty pattern yields an empty token list.
     */
    @Test
    public void emptyPatternProducesNoTokens() throws Exception {
        List<Token> tokens = tokenize("");
        assertTrue("Expected no tokens for empty pattern", tokens.isEmpty());
    }

    /**
     * Verify that a simple literal string is returned as a single LITERAL token.
     */
    @Test
    public void simpleLiteralIsReturnedAsLiteralToken() throws Exception {
        List<Token> tokens = tokenize("hello world");
        assertEquals(1, tokens.size());
        Token expected = new Token(Token.Type.LITERAL, "hello world");
        assertEquals(expected, tokens.get(0));
    }

    /**
     * Verify that the start token ($\{) is recognised and that the preceding '$' is
     * not part of a literal.
     */
    @Test
    public void startTokenIsRecognised() throws Exception {
        List<Token> tokens = tokenize("${");
        assertEquals(1, tokens.size());
        assertEquals(Token.START_TOKEN, tokens.get(0));
    }

    /**
     * Verify that a literal followed by a start token yields two tokens:
     * a LITERAL token and a START_TOKEN.
     */
    @Test
    public void literalFollowedByStartToken() throws Exception {
        List<Token> tokens = tokenize("prefix${");
        assertEquals(2, tokens.size());
        assertEquals(new Token(Token.Type.LITERAL, "prefix"), tokens.get(0));
        assertEquals(Token.START_TOKEN, tokens.get(1));
    }

    /**
     * Verify handling of the curly left and right tokens.
     */
    @Test
    public void curlyTokensAreReturned() throws Exception {
        List<Token> tokens = tokenize("{abc}");
        // Expected: CURLY_LEFT, LITERAL("abc"), CURLY_RIGHT
        assertEquals(3, tokens.size());
        assertEquals(Token.CURLY_LEFT_TOKEN, tokens.get(0));
        assertEquals(new Token(Token.Type.LITERAL, "abc"), tokens.get(1));
        assertEquals(Token.CURLY_RIGHT_TOKEN, tokens.get(2));
    }

    /**
     * Verify that a trailing '$' is turned into a literal '$' token.
     */
    @Test
    public void trailingDollarBecomesLiteral() throws Exception {
        List<Token> tokens = tokenize("value$");
        // Expected: LITERAL("value$")
        assertEquals(1, tokens.size());
        assertEquals(new Token(Token.Type.LITERAL, "value$"), tokens.get(0));
    }

    /**
     * Verify that a trailing ':' is turned into a literal ':' token
     * (the code appends a colon before creating the literal token).
     */
    @Test
    public void trailingColonBecomesLiteral() throws Exception {
        List<Token> tokens = tokenize("value:");
        // Expected: LITERAL("value:")
        assertEquals(1, tokens.size());
        assertEquals(new Token(Token.Type.LITERAL, "value:"), tokens.get(0));
    }

    /**
     * Verify default value separator handling: "foo:-" should produce a LITERAL("foo")
     * followed by DEFAULT_SEP_TOKEN.
     */
    @Test
    public void defaultSeparatorDashProducesDefaultSepToken() throws Exception {
        List<Token> tokens = tokenize("foo:-");
        // Expected: LITERAL("foo"), DEFAULT_SEP_TOKEN
        assertEquals(2, tokens.size());
        assertEquals(new Token(Token.Type.LITERAL, "foo"), tokens.get(0));
        assertEquals(Token.DEFAULT_SEP_TOKEN, tokens.get(1));
    }

    /**
     * Verify that a colon followed by a dollar sign creates a literal colon
     * and then returns to START_STATE (i.e., the dollar is treated as literal start).
     */
    @Test
    public void colonFollowedByDollarCreatesLiteralColonAndStartsNewLiteral() throws Exception {
        List<Token> tokens = tokenize("a:$b");
        // Expected: LITERAL("a:"), LITERAL("$b")
        assertEquals(2, tokens.size());
        assertEquals(new Token(Token.Type.LITERAL, "a:"), tokens.get(0));
        assertEquals(new Token(Token.Type.LITERAL, "$b"), tokens.get(1));
    }

    /**
     * Verify that a colon followed by a left curly brace creates a literal colon
     * and then a CURLY_LEFT_TOKEN.
     */
    @Test
    public void colonFollowedByCurlyLeftCreatesLiteralColonAndCurlyLeftToken() throws Exception {
        List<Token> tokens = tokenize("a:{");
        // Expected: LITERAL("a:"), CURLY_LEFT_TOKEN
        assertEquals(2, tokens.size());
        assertEquals(new Token(Token.Type.LITERAL, "a:"), tokens.get(0));
        assertEquals(Token.CURLY_LEFT_TOKEN, tokens.get(1));
    }

    /**
     * Verify that a colon followed by any other character creates a literal that
     * includes the colon and that character.
     */
    @Test
    public void colonFollowedByOtherCharCreatesLiteralWithColonAndChar() throws Exception {
        List<Token> tokens = tokenize("a:Z");
        // Expected: LITERAL("a:Z")
        assertEquals(1, tokens.size());
        assertEquals(new Token(Token.Type.LITERAL, "a:Z"), tokens.get(0));
    }

    /**
     * Verify a complex pattern that mixes all token types.
     */
    @Test
    public void complexPatternMixesAllTokens() throws Exception {
        // Pattern explanation:
        // "pre"               -> literal
        // "${"                -> START_TOKEN
        // "name"              -> literal (produced after handling START_STATE)
        // "}"                 -> CURLY_RIGHT_TOKEN
        // ":"                 -> switches to DEFAULT_VAL_STATE
        // "-"                 -> DEFAULT_SEP_TOKEN
        // "default"           -> literal (after DEFAULT_VAL_STATE returns to LITERAL_STATE)
        // "$"                 -> start of new literal (trailing $ becomes literal)
        String pattern = "pre${name}:-default$";
        List<Token> tokens = tokenize(pattern);
        // Expected sequence:
        // LITERAL("pre")
        // START_TOKEN
        // LITERAL("name")
        // CURLY_RIGHT_TOKEN
        // DEFAULT_SEP_TOKEN
        // LITERAL("default$")
        assertEquals(6, tokens.size());
        assertEquals(new Token(Token.Type.LITERAL, "pre"), tokens.get(0));
        assertEquals(Token.START_TOKEN, tokens.get(1));
        assertEquals(new Token(Token.Type.LITERAL, "name"), tokens.get(2));
        assertEquals(Token.CURLY_RIGHT_TOKEN, tokens.get(3));
        assertEquals(Token.DEFAULT_SEP_TOKEN, tokens.get(4));
        // The trailing "$" after "default" becomes a literal dollar.
        assertEquals(new Token(Token.Type.LITERAL, "default$"), tokens.get(5));
    }

    /**
     * Verify that multiple consecutive literal characters are coalesced into a single LITERAL token.
     */
    @Test
    public void consecutiveLiteralsAreCoalesced() throws Exception {
        List<Token> tokens = tokenize("abcde");
        assertEquals(1, tokens.size());
        assertEquals(new Token(Token.Type.LITERAL, "abcde"), tokens.get(0));
    }

    /**
     * Verify that an empty literal buffer does not produce a token.
     * This is exercised by a pattern that contains only special characters that each
     * result in a token without preceding literal text.
     */
    @Test
    public void emptyLiteralBuffersDoNotCreateTokens() throws Exception {
        List<Token> tokens = tokenize("${}");
        // Expected: START_TOKEN, CURLY_RIGHT_TOKEN
        assertEquals(2, tokens.size());
        assertEquals(Token.START_TOKEN, tokens.get(0));
        assertEquals(Token.CURLY_RIGHT_TOKEN, tokens.get(1));
    }

    /**
     * Verify that a pattern containing only a colon produces a literal colon token.
     */
    @Test
    public void soleColonProducesLiteralColon() throws Exception {
        List<Token> tokens = tokenize(":");
        assertEquals(1, tokens.size());
        assertEquals(new Token(Token.Type.LITERAL, ":"), tokens.get(0));
    }

    /**
     * Verify that a pattern containing only a dash does not trigger DEFAULT_SEP_TOKEN
     * because the dash is only meaningful after a colon.
     */
    @Test
    public void soleDashIsJustLiteral() throws Exception {
        List<Token> tokens = tokenize("-");
        assertEquals(1, tokens.size());
        assertEquals(new Token(Token.Type.LITERAL, "-"), tokens.get(0));
    }

    /**
     * Verify that a pattern ending with ":$" results in a literal colon followed by a START_STATE
     * that finally becomes a literal dollar (as per trailing $ handling).
     */
    @Test
    public void colonDollarTrailingPattern() throws Exception {
        List<Token> tokens = tokenize(":$");
        // Expected: LITERAL(":$") because colon puts us in DEFAULT_VAL_STATE,
        // then '$' causes colon to be emitted as literal and state goes to START_STATE,
        // then EOS in START_STATE appends a literal '$'.
        assertEquals(1, tokens.size());
        assertEquals(new Token(Token.Type.LITERAL, ":$"), tokens.get(0));
    }

    /**
     * Verify that a pattern with nested default value separators behaves correctly.
     * Example: "a:b-c" -> literal "a:b-c" because the dash is not preceded by a colon.
     */
    @Test
    public void dashWithoutPrecedingColonIsLiteral() throws Exception {
        List<Token> tokens = tokenize("a:b-c");
        // The first colon puts us in DEFAULT_VAL_STATE, then 'b' causes colon+ 'b' literal.
        // After that we are back to LITERAL_STATE, so the dash is just a literal.
        assertEquals(1, tokens.size());
        assertEquals(new Token(Token.Type.LITERAL, "a:b-c"), tokens.get(0));
    }

    /**
     * Verify that the tokenizer never throws ScanException for any supported input.
     */
    @Test
    public void tokenizerNeverThrowsScanExceptionForValidPatterns() {
        String[] patterns = {
                "", "plain", "${", "}", ":", "-",
                "foo:${bar}", "foo: -", "a:b$c${d}e", ":{", ":$", "$", "$$"
        };
        for (String p : patterns) {
            try {
                List<Token> tokens = tokenize(p);
                assertNotNull("Tokens should not be null for pattern: " + p, tokens);
            } catch (ScanException e) {
                fail("Unexpected ScanException for pattern: " + p + " -> " + e.getMessage());
            }
        }
    }
}
