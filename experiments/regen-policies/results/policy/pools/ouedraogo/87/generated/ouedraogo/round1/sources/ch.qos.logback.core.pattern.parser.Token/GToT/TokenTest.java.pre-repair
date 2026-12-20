package ch.qos.logback.core.pattern.parser;

import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;

/**
 * Comprehensive JUnit‑4 test suite for {@link Token}.
 *
 * The tests cover:
 * <ul>
 *   <li>All public constructors</li>
 *   <li>All public getters</li>
 *   <li>{@code toString()} for known and unknown token types</li>
 *   <li>{@code hashCode()} contract</li>
 *   <li>{@code equals(Object)} semantics, including edge cases</li>
 *   <li>Behaviour of static token instances</li>
 * </ul>
 */
public class TokenTest {

    /* --------------------------------------------------------------------- *
     *  Constructors & basic getters
     * --------------------------------------------------------------------- */

    @Test
    public void testConstructor_typeOnly() {
        Token token = new Token(Token.PERCENT);
        assertEquals(Token.PERCENT, token.getType());
        assertNull(token.getValue());
        assertNull(token.getOptionsList());
    }

    @Test
    public void testConstructor_typeAndValue() {
        String val = "myValue";
        Token token = new Token(Token.SIMPLE_KEYWORD, val);
        assertEquals(Token.SIMPLE_KEYWORD, token.getType());
        assertEquals(val, token.getValue());
        assertNull(token.getOptionsList());
    }

    @Test
    public void testConstructor_typeAndOptions() {
        List<String> opts = Arrays.asList("opt1", "opt2");
        Token token = new Token(Token.OPTION, opts);
        assertEquals(Token.OPTION, token.getType());
        assertNull(token.getValue());
        assertEquals(opts, token.getOptionsList());
    }

    @Test
    public void testConstructor_allFields() {
        List<String> opts = Collections.singletonList("only");
        Token token = new Token(Token.COMPOSITE_KEYWORD, "kw", opts);
        assertEquals(Token.COMPOSITE_KEYWORD, token.getType());
        assertEquals("kw", token.getValue());
        assertEquals(opts, token.getOptionsList());
    }

    /* --------------------------------------------------------------------- *
     *  toString()
     * --------------------------------------------------------------------- */

    @Test
    public void testToString_knownTypes_withoutValue() {
        assertEquals("Token(%)", new Token(Token.PERCENT).toString());
        assertEquals("Token(FormatModifier)", new Token(Token.FORMAT_MODIFIER).toString());
        assertEquals("Token(LITERAL)", new Token(Token.LITERAL).toString());
        assertEquals("Token(OPTION)", new Token(Token.OPTION).toString());
        assertEquals("Token(SIMPLE_KEYWORD)", new Token(Token.SIMPLE_KEYWORD).toString());
        assertEquals("Token(COMPOSITE_KEYWORD)", new Token(Token.COMPOSITE_KEYWORD).toString());
        assertEquals("Token(RIGHT_PARENTHESIS)", new Token(Token.RIGHT_PARENTHESIS).toString());
    }

    @Test
    public void testToString_knownTypes_withValue() {
        assertEquals("Token(%, \"%%\")", new Token(Token.PERCENT, "%%").toString());
        assertEquals("Token(FormatModifier, \"-5\")", new Token(Token.FORMAT_MODIFIER, "-5").toString());
        assertEquals("Token(LITERAL, \"text\")", new Token(Token.LITERAL, "text").toString());
        assertEquals("Token(OPTION, \"opt\")", new Token(Token.OPTION, "opt").toString());
        assertEquals("Token(SIMPLE_KEYWORD, \"kw\")", new Token(Token.SIMPLE_KEYWORD, "kw").toString());
        assertEquals("Token(COMPOSITE_KEYWORD, \"comp\")", new Token(Token.COMPOSITE_KEYWORD, "comp").toString());
        assertEquals("Token(RIGHT_PARENTHESIS, \")\")", new Token(Token.RIGHT_PARENTHESIS, ")").toString());
    }

    @Test
    public void testToString_unknownType() {
        int unknown = 9999;
        Token token = new Token(unknown);
        assertEquals("Token(UNKNOWN)", token.toString());

        Token tokenWithVal = new Token(unknown, "val");
        assertEquals("Token(UNKNOWN, \"val\")", tokenWithVal.toString());
    }

    /* --------------------------------------------------------------------- *
     *  hashCode() & equals()
     * --------------------------------------------------------------------- */

    @Test
    public void testHashCode_consistencyWithEquals() {
        Token t1 = new Token(Token.LITERAL, "same");
        Token t2 = new Token(Token.LITERAL, "same");
        assertEquals(t1, t2);
        assertEquals(t1.hashCode(), t2.hashCode());

        Token t3 = new Token(Token.LITERAL, "different");
        assertNotEquals(t1, t3);
        // hashCode may collide but we verify it is *not* equal in this simple case
        assertNotEquals(t1.hashCode(), t3.hashCode());
    }

    @Test
    public void testEquals_reflexiveAndSymmetric() {
        Token token = new Token(Token.SIMPLE_KEYWORD, "kw");
        assertTrue(token.equals(token)); // reflexive

        Token same = new Token(Token.SIMPLE_KEYWORD, "kw");
        Token anotherSame = new Token(Token.SIMPLE_KEYWORD, "kw");
        assertTrue(token.equals(same));
        assertTrue(same.equals(token)); // symmetric
        assertTrue(same.equals(anotherSame));
    }

    @Test
    public void testEquals_nullAndDifferentClass() {
        Token token = new Token(Token.PERCENT);
        assertFalse(token.equals(null));
        assertFalse(token.equals("not a token"));
    }

    @Test
    public void testEquals_differentTypeOrValue() {
        Token base = new Token(Token.OPTION, "opt");
        Token diffType = new Token(Token.LITERAL, "opt");
        Token diffValue = new Token(Token.OPTION, "other");

        assertFalse(base.equals(diffType));
        assertFalse(base.equals(diffValue));
    }

    @Test
    public void testEquals_ignoresOptionsList() {
        List<String> opts1 = Collections.singletonList("a");
        List<String> opts2 = Collections.singletonList("b");

        Token t1 = new Token(Token.COMPOSITE_KEYWORD, "kw", opts1);
        Token t2 = new Token(Token.COMPOSITE_KEYWORD, "kw", opts2);

        // optionsList is *not* part of equals/hashCode contract
        assertEquals(t1, t2);
        assertEquals(t1.hashCode(), t2.hashCode());
    }

    @Test
    public void testEquals_bothValuesNull() {
        Token t1 = new Token(Token.RIGHT_PARENTHESIS);
        Token t2 = new Token(Token.RIGHT_PARENTHESIS, (String) null);
        assertEquals(t1, t2);
    }

    /* --------------------------------------------------------------------- *
     *  Static token instances
     * --------------------------------------------------------------------- */

    @Test
    public void testStaticTokens_behaviour() {
        // EOF_TOKEN
        assertEquals(Token.EOF, Token.EOF_TOKEN.getType());
        assertEquals("EOF", Token.EOF_TOKEN.getValue());
        assertEquals("Token(UNKNOWN, \"EOF\")", Token.EOF_TOKEN.toString());

        // RIGHT_PARENTHESIS_TOKEN
        assertEquals(Token.RIGHT_PARENTHESIS, Token.RIGHT_PARENTHESIS_TOKEN.getType());
        assertNull(Token.RIGHT_PARENTHESIS_TOKEN.getValue());
        assertEquals("Token(RIGHT_PARENTHESIS)", Token.RIGHT_PARENTHESIS_TOKEN.toString());

        // BARE_COMPOSITE_KEYWORD_TOKEN
        assertEquals(Token.COMPOSITE_KEYWORD, Token.BARE_COMPOSITE_KEYWORD_TOKEN.getType());
        assertEquals("BARE", Token.BARE_COMPOSITE_KEYWORD_TOKEN.getValue());
        assertEquals("Token(COMPOSITE_KEYWORD, \"BARE\")", Token.BARE_COMPOSITE_KEYWORD_TOKEN.toString());

        // PERCENT_TOKEN
        assertEquals(Token.PERCENT, Token.PERCENT_TOKEN.getType());
        assertNull(Token.PERCENT_TOKEN.getValue());
        assertEquals("Token(%)", Token.PERCENT_TOKEN.toString());
    }

    /* --------------------------------------------------------------------- *
     *  Edge cases for extreme type values
     * --------------------------------------------------------------------- */

    @Test
    public void testExtremeTypeValues() {
        // Minimum possible int (not used by library but should be handled)
        Token minInt = new Token(Integer.MIN_VALUE);
        assertEquals(Integer.MIN_VALUE, minInt.getType());
        assertEquals("Token(UNKNOWN)", minInt.toString());

        // Maximum int (EOF is defined as Integer.MAX_VALUE)
        Token maxInt = new Token(Integer.MAX_VALUE);
        assertEquals(Integer.MAX_VALUE, maxInt.getType());
        assertEquals("Token(UNKNOWN)", maxInt.toString());
    }
}
