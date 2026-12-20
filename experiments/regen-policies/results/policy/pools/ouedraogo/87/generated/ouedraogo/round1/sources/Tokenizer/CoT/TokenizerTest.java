package ch.qos.logback.core.subst;

import ch.qos.logback.core.CoreConstants;
import ch.qos.logback.core.spi.ScanException;
import org.junit.Test;

import java.util.List;

import static org.junit.Assert.*;

public class TokenizerTest {

    /**
     * Helper that extracts the payload of a literal token or returns a string
     * representation for non‑literal tokens (START, CURLY_LEFT, etc.).
     */
    private static String tokenToString(Token token) {
        if (token.getClass() == Token.class && token.equals(Token.START_TOKEN)) {
            return "START_TOKEN";
        }
        if (token.equals(Token.CURLY_LEFT_TOKEN)) {
            return "CURLY_LEFT_TOKEN";
        }
        if (token.equals(Token.CURLY_RIGHT_TOKEN)) {
            return "CURLY_RIGHT_TOKEN";
        }
        if (token.equals(Token.DEFAULT_SEP_TOKEN)) {
            return "DEFAULT_SEP_TOKEN";
        }
        // For literal tokens the payload is stored inside the token object.
        // Token overrides equals/hashCode based on type and payload, so we can
        // safely cast to the concrete class and call toString().
        return token.toString();
    }

    /*** --------------------------------------------------------------------
     *  Public method list (extracted from Tokenizer)
     *  -------------------------------------------------------------------*/
    // public Tokenizer(String pattern)
    // public List<Token> tokenize() throws ScanException

    /*** --------------------------------------------------------------------
     *  Basic functionality tests
     *  -------------------------------------------------------------------*/

    @Test
    public void testEmptyPatternProducesNoTokens() throws ScanException {
        Tokenizer tokenizer = new Tokenizer("");
        List<Token> tokens = tokenizer.tokenize();
        assertTrue("Expected empty token list for empty pattern", tokens.isEmpty());
    }

    @Test
    public void testLiteralOnly() throws ScanException {
        Tokenizer tokenizer = new Tokenizer("hello world");
        List<Token> tokens = tokenizer.tokenize();
        assertEquals(1, tokens.size());
        assertEquals(new Token(Token.Type.LITERAL, "hello world"), tokens.get(0));
    }

    @Test
    public void testSimpleVariableStartToken() throws ScanException {
        Tokenizer tokenizer = new Tokenizer("${");
        List<Token> tokens = tokenizer.tokenize();
        // Expected: a single START_TOKEN (the '{' after the '$')
        assertEquals(1, tokens.size());
        assertEquals(Token.START_TOKEN, tokens.get(0));
    }

    @Test
    public void testVariableWithContent() throws ScanException {
        Tokenizer tokenizer = new Tokenizer("prefix${name}suffix");
        List<Token> tokens = tokenizer.tokenize();

        assertEquals(5, tokens.size());
        assertEquals(new Token(Token.Type.LITERAL, "prefix"), tokens.get(0));
        assertEquals(Token.START_TOKEN, tokens.get(1));
        assertEquals(new Token(Token.Type.LITERAL, "name"), tokens.get(2));
        assertEquals(Token.CURLY_RIGHT_TOKEN, tokens.get(3));
        assertEquals(new Token(Token.Type.LITERAL, "suffix"), tokens.get(4));
    }

    @Test
    public void testTrailingDollarIsLiteral() throws ScanException {
        Tokenizer tokenizer = new Tokenizer("abc$");
        List<Token> tokens = tokenizer.tokenize();

        assertEquals(2, tokens.size());
        assertEquals(new Token(Token.Type.LITERAL, "abc"), tokens.get(0));
        // trailing '$' becomes a literal token
        assertEquals(new Token(Token.Type.LITERAL, "$"), tokens.get(1));
    }

    @Test
    public void testTrailingColonIsLiteral() throws ScanException {
        Tokenizer tokenizer = new Tokenizer("abc:");
        List<Token> tokens = tokenizer.tokenize();

        assertEquals(2, tokens.size());
        assertEquals(new Token(Token.Type.LITERAL, "abc"), tokens.get(0));
        // trailing ':' becomes a literal token (LOGBACK‑1140)
        assertEquals(new Token(Token.Type.LITERAL, ":"), tokens.get(1));
    }

    /*** --------------------------------------------------------------------
     *  Edge‑case & state‑transition tests
     *  -------------------------------------------------------------------*/

    @Test
    public void testDefaultSeparatorDash() throws ScanException {
        Tokenizer tokenizer = new Tokenizer("abc:-");
        List<Token> tokens = tokenizer.tokenize();

        assertEquals(2, tokens.size());
        assertEquals(new Token(Token.Type.LITERAL, "abc"), tokens.get(0));
        // '-' after ':' should be emitted as DEFAULT_SEP_TOKEN
        assertEquals(Token.DEFAULT_SEP_TOKEN, tokens.get(1));
    }

    @Test
    public void testColonFollowedByDollar() throws ScanException {
        Tokenizer tokenizer = new Tokenizer("abc:$");
        List<Token> tokens = tokenizer.tokenize();

        assertEquals(3, tokens.size());
        assertEquals(new Token(Token.Type.LITERAL, "abc"), tokens.get(0));
        // ':' is turned into a literal ':' token
        assertEquals(new Token(Token.Type.LITERAL, ":"), tokens.get(1));
        // trailing '$' becomes a literal token
        assertEquals(new Token(Token.Type.LITERAL, "$"), tokens.get(2));
    }

    @Test
    public void testColonFollowedByLeftBrace() throws ScanException {
        Tokenizer tokenizer = new Tokenizer("abc:{");
        List<Token> tokens = tokenizer.tokenize();

        assertEquals(3, tokens.size());
        assertEquals(new Token(Token.Type.LITERAL, "abc"), tokens.get(0));
        // ':' turned into literal ':'
        assertEquals(new Token(Token.Type.LITERAL, ":"), tokens.get(1));
        // '{' becomes a CURLY_LEFT_TOKEN
        assertEquals(Token.CURLY_LEFT_TOKEN, tokens.get(2));
    }

    @Test
    public void testColonFollowedByDashAndExtraLiteral() throws ScanException {
        Tokenizer tokenizer = new Tokenizer("x:-y");
        List<Token> tokens = tokenizer.tokenize();

        // Expected: literal "x", DEFAULT_SEP_TOKEN, literal "y"
        assertEquals(3, tokens.size());
        assertEquals(new Token(Token.Type.LITERAL, "x"), tokens.get(0));
        assertEquals(Token.DEFAULT_SEP_TOKEN, tokens.get(1));
        assertEquals(new Token(Token.Type.LITERAL, "y"), tokens.get(2));
    }

    @Test
    public void testMultipleConsecutiveLiteralsAndTokens() throws ScanException {
        Tokenizer tokenizer = new Tokenizer("a${b}c:${d}-e$f");
        List<Token> tokens = tokenizer.tokenize();

        /*
         * Breakdown:
         *  "a"                 -> LITERAL
         *  "${"                -> START_TOKEN
         *  "b"                 -> LITERAL
         *  "}"                 -> CURLY_RIGHT_TOKEN
         *  "c"                 -> LITERAL
         *  ":"                 -> DEFAULT_VAL_STATE (no token yet)
         *  "${"                -> literal ":" (added) + START_TOKEN
         *  "d"                 -> LITERAL
         *  "}"                 -> CURLY_RIGHT_TOKEN
         *  "-"                 -> DEFAULT_SEP_TOKEN (because we are still in DEFAULT_VAL_STATE after ':')
         *  "e"                 -> LITERAL
         *  "$" (trailing)      -> literal "$"
         */
        assertEquals(11, tokens.size());
        assertEquals(new Token(Token.Type.LITERAL, "a"), tokens.get(0));
        assertEquals(Token.START_TOKEN, tokens.get(1));
        assertEquals(new Token(Token.Type.LITERAL, "b"), tokens.get(2));
        assertEquals(Token.CURLY_RIGHT_TOKEN, tokens.get(3));
        assertEquals(new Token(Token.Type.LITERAL, "c"), tokens.get(4));
        // ':' becomes a literal because it is followed by START_STATE later
        assertEquals(new Token(Token.Type.LITERAL, ":"), tokens.get(5));
        assertEquals(Token.START_TOKEN, tokens.get(6));
        assertEquals(new Token(Token.Type.LITERAL, "d"), tokens.get(7));
        assertEquals(Token.CURLY_RIGHT_TOKEN, tokens.get(8));
        assertEquals(Token.DEFAULT_SEP_TOKEN, tokens.get(9));
        assertEquals(new Token(Token.Type.LITERAL, "e$"), tokens.get(10));
    }

    /*** --------------------------------------------------------------------
     *  Exception handling tests
     *  -------------------------------------------------------------------*/

    @Test(expected = NullPointerException.class)
    public void testConstructorWithNullPatternThrowsNPE() {
        // The constructor accesses pattern.length(), which throws NPE for null.
        new Tokenizer(null);
    }
}
