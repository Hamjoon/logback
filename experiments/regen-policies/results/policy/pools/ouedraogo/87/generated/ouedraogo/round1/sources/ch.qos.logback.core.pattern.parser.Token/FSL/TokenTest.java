package ch.qos.logback.core.pattern.parser;

import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;

public class TokenTest {

    /* -------------------------------------------------
     *  Constructor and getter tests
     * ------------------------------------------------- */

    @Test
    public void constructorWithOnlyType_setsFieldsCorrectly() {
        Token t = new Token(Token.PERCENT);
        assertEquals(Token.PERCENT, t.getType());
        assertNull(t.getValue());
        assertNull(t.getOptionsList());
    }

    @Test
    public void constructorWithTypeAndValue_setsFieldsCorrectly() {
        Token t = new Token(Token.SIMPLE_KEYWORD, "hello");
        assertEquals(Token.SIMPLE_KEYWORD, t.getType());
        assertEquals("hello", t.getValue());
        assertNull(t.getOptionsList());
    }

    @Test
    public void constructorWithTypeAndOptionsList_setsFieldsCorrectly() {
        List<String> opts = Arrays.asList("opt1", "opt2");
        Token t = new Token(Token.OPTION, opts);
        assertEquals(Token.OPTION, t.getType());
        assertNull(t.getValue());
        assertSame(opts, t.getOptionsList());
    }

    @Test
    public void fullConstructor_setsAllFieldsCorrectly() {
        List<String> opts = Collections.singletonList("only");
        Token t = new Token(Token.COMPOSITE_KEYWORD, "comp", opts);
        assertEquals(Token.COMPOSITE_KEYWORD, t.getType());
        assertEquals("comp", t.getValue());
        assertSame(opts, t.getOptionsList());
    }

    /* -------------------------------------------------
     *  toString() tests for all known token types
     * ------------------------------------------------- */

    @Test
    public void toStringShowsPercentTokenWithoutValue() {
        Token t = new Token(Token.PERCENT);
        assertEquals("Token(%)", t.toString());
    }

    @Test
    public void toStringShowsLiteralTokenWithValue() {
        Token t = new Token(Token.LITERAL, "abc");
        assertEquals("Token(LITERAL, \"abc\")", t.toString());
    }

    @Test
    public void toStringShowsFormatModifierWithoutValue() {
        Token t = new Token(Token.FORMAT_MODIFIER);
        assertEquals("Token(FormatModifier)", t.toString());
    }

    @Test
    public void toStringShowsOptionWithValue() {
        Token t = new Token(Token.OPTION, "opt");
        assertEquals("Token(OPTION, \"opt\")", t.toString());
    }

    @Test
    public void toStringShowsSimpleKeywordWithoutValue() {
        Token t = new Token(Token.SIMPLE_KEYWORD);
        assertEquals("Token(SIMPLE_KEYWORD)", t.toString());
    }

    @Test
    public void toStringShowsCompositeKeywordWithValue() {
        Token t = new Token(Token.COMPOSITE_KEYWORD, "comp");
        assertEquals("Token(COMPOSITE_KEYWORD, \"comp\")", t.toString());
    }

    @Test
    public void toStringShowsRightParenthesisToken() {
        Token t = new Token(Token.RIGHT_PARENTHESIS);
        assertEquals("Token(RIGHT_PARENTHESIS)", t.toString());
    }

    @Test
    public void toStringHandlesUnknownTypeGracefully() {
        // Choose a type that is not handled in the switch
        int unknownType = 9999;
        Token t = new Token(unknownType, "x");
        assertEquals("Token(UNKNOWN, \"x\")", t.toString());

        Token t2 = new Token(unknownType);
        assertEquals("Token(UNKNOWN)", t2.toString());
    }

    /* -------------------------------------------------
     *  equals() and hashCode() contract tests
     * ------------------------------------------------- */

    @Test
    public void equalsIsReflexive() {
        Token t = new Token(Token.LITERAL, "same");
        assertTrue(t.equals(t));
    }

    @Test
    public void equalsIsSymmetricAndTransitive() {
        Token a = new Token(Token.SIMPLE_KEYWORD, "kw");
        Token b = new Token(Token.SIMPLE_KEYWORD, "kw");
        Token c = new Token(Token.SIMPLE_KEYWORD, "kw");

        // symmetric
        assertTrue(a.equals(b));
        assertTrue(b.equals(a));

        // transitive
        assertTrue(a.equals(b));
        assertTrue(b.equals(c));
        assertTrue(a.equals(c));
    }

    @Test
    public void equalsReturnsFalseForDifferentType() {
        Token t1 = new Token(Token.LITERAL, "val");
        Token t2 = new Token(Token.FORMAT_MODIFIER, "val");
        assertFalse(t1.equals(t2));
    }

    @Test
    public void equalsReturnsFalseForDifferentValue() {
        Token t1 = new Token(Token.LITERAL, "one");
        Token t2 = new Token(Token.LITERAL, "two");
        assertFalse(t1.equals(t2));
    }

    @Test
    public void equalsHandlesNullValueCorrectly() {
        Token t1 = new Token(Token.PERCENT);
        Token t2 = new Token(Token.PERCENT);
        assertTrue(t1.equals(t2));

        Token t3 = new Token(Token.PERCENT, "not-null");
        assertFalse(t1.equals(t3));
    }

    @Test
    public void equalsReturnsFalseForDifferentClass() {
        Token token = new Token(Token.LITERAL, "x");
        assertFalse(token.equals("some string"));
    }

    @Test
    public void hashCodeConsistentWithEquals() {
        Token t1 = new Token(Token.COMPOSITE_KEYWORD, "comp");
        Token t2 = new Token(Token.COMPOSITE_KEYWORD, "comp");
        assertEquals(t1.hashCode(), t2.hashCode());

        Token t3 = new Token(Token.COMPOSITE_KEYWORD, "different");
        assertNotEquals(t1.hashCode(), t3.hashCode());
    }

    @Test
    public void hashCodeConsidersNullValue() {
        Token t1 = new Token(Token.PERCENT);
        Token t2 = new Token(Token.PERCENT);
        assertEquals(t1.hashCode(), t2.hashCode());
    }

    /* -------------------------------------------------
     *  Static token instances sanity checks
     * ------------------------------------------------- */

    @Test
    public void eofTokenHasCorrectTypeAndValue() {
        Token eof = Token.EOF_TOKEN;
        assertEquals(Token.EOF, eof.getType());
        assertEquals("EOF", eof.getValue());
        assertNull(eof.getOptionsList());
        assertEquals("Token(UNKNOWN, \"EOF\")", eof.toString()); // EOF is not in the switch, falls to UNKNOWN
    }

    @Test
    public void rightParenthesisStaticTokenIsCorrect() {
        Token rp = Token.RIGHT_PARENTHESIS_TOKEN;
        assertEquals(Token.RIGHT_PARENTHESIS, rp.getType());
        assertNull(rp.getValue());
        assertEquals("Token(RIGHT_PARENTHESIS)", rp.toString());
    }

    @Test
    public void bareCompositeKeywordStaticTokenIsCorrect() {
        Token bare = Token.BARE_COMPOSITE_KEYWORD_TOKEN;
        assertEquals(Token.COMPOSITE_KEYWORD, bare.getType());
        assertEquals("BARE", bare.getValue());
        assertEquals("Token(COMPOSITE_KEYWORD, \"BARE\")", bare.toString());
    }

    @Test
    public void percentStaticTokenIsCorrect() {
        Token pct = Token.PERCENT_TOKEN;
        assertEquals(Token.PERCENT, pct.getType());
        assertNull(pct.getValue());
        assertEquals("Token(%)", pct.toString());
    }

    /* -------------------------------------------------
     *  Options list handling
     * ------------------------------------------------- */

    @Test
    public void tokenWithOptionsListReturnsSameListInstance() {
        List<String> opts = Arrays.asList("a", "b", "c");
        Token t = new Token(Token.OPTION, opts);
        assertSame(opts, t.getOptionsList());
        // Ensure the list is not modified through the token (Token is immutable in this test)
        assertThat(t.getOptionsList(), contains("a", "b", "c"));
    }
}
