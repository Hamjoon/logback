package ch.qos.logback.core.subst;

import ch.qos.logback.core.CoreConstants;
import ch.qos.logback.core.spi.ScanException;
import org.junit.Test;

import java.util.List;
import java.util.ArrayList;

import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

/**
 * Comprehensive JUnit‑4 test suite for {@link Tokenizer}.
 *
 * The tests are organised as follows:
 *
 * 1. **Public API extraction** – the only public members of {@code Tokenizer}
 *    are the constructor {@code Tokenizer(String)} and the method
 *    {@code List<Token> tokenize() throws ScanException}.
 *
 * 2. **Basic functionality tests** – one test per public method that checks
 *    the “happy‑path” behaviour.
 *
 * 3. **Edge‑case & exception scenarios** – tests that target special input
 *    patterns such as trailing ‘$’, trailing ‘:’, default‑value separators,
 *    nested tokens, and patterns consisting solely of literals.
 *
 * 4. **Full test class** – all individual test methods are merged into this
 *    single file, ready to be executed with JUnit‑4.
 *
 * No mocking framework is required because the implementation does not
 * depend on external collaborators.  All objects are created via their public
 * constructors.
 */
public class TokenizerTest {

    /* --------------------------------------------------------------------- */
    /*  Helper utilities                                                    */
    /* --------------------------------------------------------------------- */

    /**
     * Convenience method that builds a {@link Tokenizer}, runs {@code tokenize()}
     * and returns the resulting list.
     */
    private List<Token> tokenize(String pattern) throws ScanException {
        Tokenizer tokenizer = new Tokenizer(pattern);
        return tokenizer.tokenize();
    }

    /**
     * Creates a literal token (type {@link Token.Type#LITERAL}) with the given
     * payload.  This mirrors the way the {@code Tokenizer} creates literal
     * tokens internally.
     */
    private Token literal(String payload) {
        return new Token(Token.Type.LITERAL, payload);
    }

    /* --------------------------------------------------------------------- */
    /*  1. Public API extraction (documented for clarity)                    */
    /* --------------------------------------------------------------------- */

    // public Tokenizer(String pattern)
    // public List<Token> tokenize() throws ScanException

    /* --------------------------------------------------------------------- */
    /*  2. Basic functionality tests                                        */
    /* --------------------------------------------------------------------- */

    @Test
    public void testEmptyPatternProducesNoTokens() throws ScanException {
        List<Token> tokens = tokenize("");
        assertTrue("Empty pattern should yield an empty token list", tokens.isEmpty());
    }

    @Test
    public void testLiteralOnlyPattern() throws ScanException {
        List<Token> tokens = tokenize("plainText");
        assertThat(tokens, contains(literal("plainText")));
    }

    @Test
    public void testSimpleVariableTokenization() throws ScanException {
        // pattern: ${name}
        List<Token> tokens = tokenize("${name}");
        assertThat(tokens,
                contains(
                        Token.START_TOKEN,
                        literal("name"),
                        Token.CURLY_RIGHT_TOKEN
                ));
    }

    @Test
    public void testVariableWithDefaultValue() throws ScanException {
        // pattern: ${user:-guest}
        List<Token> tokens = tokenize("${user:-guest}");
        assertThat(tokens,
                contains(
                        Token.START_TOKEN,
                        literal("user"),
                        Token.DEFAULT_SEP_TOKEN,
                        literal("guest"),
                        Token.CURLY_RIGHT_TOKEN
                ));
    }

    /* --------------------------------------------------------------------- */
    /*  3. Edge‑case & exception scenarios                                   */
    /* --------------------------------------------------------------------- */

    @Test
    public void testTrailingDollarIsTreatedAsLiteral() throws ScanException {
        // pattern ends with a solitary '$' – should become a literal token
        List<Token> tokens = tokenize("value$");
        assertThat(tokens,
                contains(
                        literal("value$")
                ));
    }

    @Test
    public void testTrailingColonIsTreatedAsLiteral() throws ScanException {
        // pattern ends with ':' – tokenizer appends a ':' before emitting a literal
        List<Token> tokens = tokenize("path:");
        assertThat(tokens,
                contains(
                        literal("path:")
                ));
    }

    @Test
    public void testColonFollowedByDollarInsideDefaultState() throws ScanException {
        // pattern: ${var:$other}
        List<Token> tokens = tokenize("${var:$other}");
        assertThat(tokens,
                contains(
                        Token.START_TOKEN,
                        literal("var"),
                        // ':' becomes a literal because the ':' that started the
                        // DEFAULT_VAL_STATE is consumed, the following '$' triggers
                        // a new START_TOKEN.
                        literal(":"),
                        Token.START_TOKEN,
                        literal("other"),
                        Token.CURLY_RIGHT_TOKEN
                ));
    }

    @Test
    public void testDefaultSeparatorDashProducesDefaultSepToken() throws ScanException {
        // pattern: ${key:-default}
        List<Token> tokens = tokenize("${key:-default}");
        assertThat(tokens,
                contains(
                        Token.START_TOKEN,
                        literal("key"),
                        Token.DEFAULT_SEP_TOKEN,
                        literal("default"),
                        Token.CURLY_RIGHT_TOKEN
                ));
    }

    @Test
    public void testUnmatchedCurlyLeftIsReturnedAsToken() throws ScanException {
        // a solitary '{' is emitted as CURLY_LEFT_TOKEN
        List<Token> tokens = tokenize("{");
        assertThat(tokens,
                contains(Token.CURLY_LEFT_TOKEN));
    }

    @Test
    public void testComplexMixedPattern() throws ScanException {
        // pattern mixing literals, variables, default values and escaped chars
        // "prefix${var1}mid:${var2:-def}$suffix"
        String pattern = "prefix${var1}mid:${var2:-def}$suffix";
        List<Token> tokens = tokenize(pattern);
        assertThat(tokens,
                contains(
                        literal("prefix"),
                        Token.START_TOKEN,
                        literal("var1"),
                        Token.CURLY_RIGHT_TOKEN,
                        literal("mid"),
                        // ':' starts DEFAULT_VAL_STATE, then goes to LITERAL_STATE
                        literal(":"),
                        Token.START_TOKEN,
                        literal("var2"),
                        Token.DEFAULT_SEP_TOKEN,
                        literal("def"),
                        Token.CURLY_RIGHT_TOKEN,
                        literal("$suffix")   // trailing "$" after variable is literal
                ));
    }

    @Test
    public void testPatternWithMultipleAdjacentVariables() throws ScanException {
        // pattern: ${a}${b}
        List<Token> tokens = tokenize("${a}${b}");
        assertThat(tokens,
                contains(
                        Token.START_TOKEN,
                        literal("a"),
                        Token.CURLY_RIGHT_TOKEN,
                        Token.START_TOKEN,
                        literal("b"),
                        Token.CURLY_RIGHT_TOKEN
                ));
    }

    /* --------------------------------------------------------------------- */
    /*  4. No ScanException is thrown by the current implementation, but the */
    /*     signature requires us to declare it.                              */
    /* --------------------------------------------------------------------- */

    @Test
    public void testNoExceptionIsThrownForValidInput() {
        try {
            tokenize("any$valid{pattern}");
        } catch (ScanException e) {
            fail("Tokenizer should not throw ScanException for valid input: " + e.getMessage());
        }
    }
}
