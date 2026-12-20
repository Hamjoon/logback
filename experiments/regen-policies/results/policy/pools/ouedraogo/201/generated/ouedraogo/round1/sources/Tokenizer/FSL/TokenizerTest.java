package ch.qos.logback.core.subst;

import ch.qos.logback.core.CoreConstants;
import ch.qos.logback.core.spi.ScanException;
import org.junit.Test;

import java.util.ArrayList;
import java.util.List;

import static org.junit.Assert.*;

public class TokenizerTest {

    /** Helper to create a literal token */
    private Token lit(String payload) {
        return new Token(Token.Type.LITERAL, payload);
    }

    /** Helper to compare two token lists */
    private void assertTokenListEquals(List<Token> expected, List<Token> actual) {
        assertEquals("Token list size differs", expected.size(), actual.size());
        for (int i = 0; i < expected.size(); i++) {
            assertEquals("Token at index " + i + " differs", expected.get(i), actual.get(i));
        }
    }

    @Test
    public void testEmptyPatternProducesNoTokens() throws ScanException {
        Tokenizer tokenizer = new Tokenizer("");
        List<Token> tokens = tokenizer.tokenize();
        assertTrue(tokens.isEmpty());
    }

    @Test
    public void testSimpleLiteral() throws ScanException {
        Tokenizer tokenizer = new Tokenizer("plainText");
        List<Token> tokens = tokenizer.tokenize();

        List<Token> expected = new ArrayList<>();
        expected.add(lit("plainText"));

        assertTokenListEquals(expected, tokens);
    }

    @Test
    public void testVariableWithoutDefault() throws ScanException {
        Tokenizer tokenizer = new Tokenizer("${user}");
        List<Token> tokens = tokenizer.tokenize();

        List<Token> expected = new ArrayList<>();
        expected.add(Token.START_TOKEN);
        expected.add(lit("user"));
        expected.add(Token.CURLY_RIGHT_TOKEN);

        assertTokenListEquals(expected, tokens);
    }

    @Test
    public void testVariableWithDefaultSeparator() throws ScanException {
        Tokenizer tokenizer = new Tokenizer("${user:-guest}");
        List<Token> tokens = tokenizer.tokenize();

        List<Token> expected = new ArrayList<>();
        expected.add(Token.START_TOKEN);
        expected.add(lit("user"));
        expected.add(Token.DEFAULT_SEP_TOKEN);
        expected.add(lit("guest"));
        expected.add(Token.CURLY_RIGHT_TOKEN);

        assertTokenListEquals(expected, tokens);
    }

    @Test
    public void testVariableWithDefaultValueNoSeparator() throws ScanException {
        Tokenizer tokenizer = new Tokenizer("${user:defaultUser}");
        List<Token> tokens = tokenizer.tokenize();

        List<Token> expected = new ArrayList<>();
        expected.add(Token.START_TOKEN);
        expected.add(lit("user"));
        // the colon becomes part of the literal default value
        expected.add(lit(":defaultUser"));
        expected.add(Token.CURLY_RIGHT_TOKEN);

        assertTokenListEquals(expected, tokens);
    }

    @Test
    public void testTrailingColonInDefaultValueState() throws ScanException {
        // pattern ends right after a colon, i.e. "${key:"
        Tokenizer tokenizer = new Tokenizer("${key:");
        List<Token> tokens = tokenizer.tokenize();

        List<Token> expected = new ArrayList<>();
        expected.add(Token.START_TOKEN);
        expected.add(lit("key"));
        // EOS handling for DEFAULT_VAL_STATE appends a colon as a literal
        expected.add(lit(":"));

        assertTokenListEquals(expected, tokens);
    }

    @Test
    public void testTrailingDollarInStartState() throws ScanException {
        // pattern ends with a solitary dollar sign
        Tokenizer tokenizer = new Tokenizer("$");
        List<Token> tokens = tokenizer.tokenize();

        List<Token> expected = new ArrayList<>();
        expected.add(lit("$"));

        assertTokenListEquals(expected, tokens);
    }

    @Test
    public void testCurlyBracesOutsideVariable() throws ScanException {
        Tokenizer tokenizer = new Tokenizer("a{b}c");
        List<Token> tokens = tokenizer.tokenize();

        List<Token> expected = new ArrayList<>();
        expected.add(lit("a"));
        expected.add(Token.CURLY_LEFT_TOKEN);
        expected.add(lit("b"));
        expected.add(Token.CURLY_RIGHT_TOKEN);
        expected.add(lit("c"));

        assertTokenListEquals(expected, tokens);
    }

    @Test
    public void testMixedLiteralsAndVariables() throws ScanException {
        Tokenizer tokenizer = new Tokenizer("log-${LEVEL:-INFO}.txt");
        List<Token> tokens = tokenizer.tokenize();

        List<Token> expected = new ArrayList<>();
        expected.add(lit("log-"));
        expected.add(Token.START_TOKEN);
        expected.add(lit("LEVEL"));
        expected.add(Token.DEFAULT_SEP_TOKEN);
        expected.add(lit("INFO"));
        expected.add(Token.CURLY_RIGHT_TOKEN);
        expected.add(lit(".txt"));

        assertTokenListEquals(expected, tokens);
    }

    @Test
    public void testDefaultValueContainingAnotherVariable() throws ScanException {
        // "${outer:${inner}}"
        Tokenizer tokenizer = new Tokenizer("${outer:${inner}}");
        List<Token> tokens = tokenizer.tokenize();

        List<Token> expected = new ArrayList<>();
        expected.add(Token.START_TOKEN);               // outer start
        expected.add(lit("outer"));
        // ':' enters DEFAULT_VAL_STATE, then '$' triggers colon literal and START_STATE
        expected.add(lit(":"));                         // colon added as literal before inner variable
        expected.add(Token.START_TOKEN);               // inner start
        expected.add(lit("inner"));
        expected.add(Token.CURLY_RIGHT_TOKEN);         // close inner
        expected.add(Token.CURLY_RIGHT_TOKEN);         // close outer

        assertTokenListEquals(expected, tokens);
    }

    @Test
    public void testMultipleConsecutiveVariables() throws ScanException {
        Tokenizer tokenizer = new Tokenizer("${a}${b}${c}");
        List<Token> tokens = tokenizer.tokenize();

        List<Token> expected = new ArrayList<>();
        // first variable
        expected.add(Token.START_TOKEN);
        expected.add(lit("a"));
        expected.add(Token.CURLY_RIGHT_TOKEN);
        // second variable
        expected.add(Token.START_TOKEN);
        expected.add(lit("b"));
        expected.add(Token.CURLY_RIGHT_TOKEN);
        // third variable
        expected.add(Token.START_TOKEN);
        expected.add(lit("c"));
        expected.add(Token.CURLY_RIGHT_TOKEN);

        assertTokenListEquals(expected, tokens);
    }

    @Test
    public void testVariableFollowedImmediatelyByLiteralDollar() throws ScanException {
        // pattern "${var}$suffix"
        Tokenizer tokenizer = new Tokenizer("${var}$suffix");
        List<Token> tokens = tokenizer.tokenize();

        List<Token> expected = new ArrayList<>();
        expected.add(Token.START_TOKEN);
        expected.add(lit("var"));
        expected.add(Token.CURLY_RIGHT_TOKEN);
        // the dollar before "suffix" is treated as start of a new variable,
        // but because it is not followed by '{', it becomes a literal "$s..."
        expected.add(lit("$suffix"));

        assertTokenListEquals(expected, tokens);
    }

    @Test
    public void testEscapedDollarIsNotSupportedButHandledAsLiteral() throws ScanException {
        // a literal "$$" should become two literal dollars: "$$"
        Tokenizer tokenizer = new Tokenizer("$$");
        List<Token> tokens = tokenizer.tokenize();

        List<Token> expected = new ArrayList<>();
        // first '$' puts us in START_STATE, second '$' is treated as literal in START_STATE
        expected.add(lit("$"));
        // EOS in START_STATE appends a dollar as literal
        expected.add(lit("$"));

        assertTokenListEquals(expected, tokens);
    }
}
