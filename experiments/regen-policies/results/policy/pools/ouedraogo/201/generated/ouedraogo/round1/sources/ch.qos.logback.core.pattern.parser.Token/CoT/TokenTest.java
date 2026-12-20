package ch.qos.logback.core.pattern.parser;

import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;

public class TokenTest {

    /* ----------------------------------------------------------------------
     *  Public methods extracted from Token
     * ----------------------------------------------------------------------
     *
     *  public Token(int type)
     *  public Token(int type, String value)
     *  public Token(int type, List<String> optionsList)
     *  public Token(int type, String value, List<String> optionsList)
     *
     *  public int getType()
     *  public String getValue()
     *  public List<String> getOptionsList()
     *  public String toString()
     *  public int hashCode()
     *  public boolean equals(Object o)
     *
     * ---------------------------------------------------------------------- */

    /*** Basic getter tests ***/
    @Test
    public void testGetters_typeOnly() {
        Token t = new Token(Token.PERCENT);
        assertEquals(Token.PERCENT, t.getType());
        assertNull(t.getValue());
        assertNull(t.getOptionsList());
    }

    @Test
    public void testGetters_typeAndValue() {
        Token t = new Token(Token.LITERAL, "someLiteral");
        assertEquals(Token.LITERAL, t.getType());
        assertEquals("someLiteral", t.getValue());
        assertNull(t.getOptionsList());
    }

    @Test
    public void testGetters_typeAndOptions() {
        List<String> opts = Arrays.asList("opt1", "opt2");
        Token t = new Token(Token.OPTION, opts);
        assertEquals(Token.OPTION, t.getType());
        assertNull(t.getValue());
        assertEquals(opts, t.getOptionsList());
    }

    @Test
    public void testGetters_allFields() {
        List<String> opts = Collections.singletonList("only");
        Token t = new Token(Token.FORMAT_MODIFIER, "fmt", opts);
        assertEquals(Token.FORMAT_MODIFIER, t.getType());
        assertEquals("fmt", t.getValue());
        assertEquals(opts, t.getOptionsList());
    }

    /*** toString() tests for each known type ***/
    @Test
    public void testToString_percentWithoutValue() {
        Token t = new Token(Token.PERCENT);
        assertEquals("Token(%)", t.toString());
    }

    @Test
    public void testToString_literalWithValue() {
        Token t = new Token(Token.LITERAL, "abc");
        assertEquals("Token(LITERAL, \"abc\")", t.toString());
    }

    @Test
    public void testToString_optionWithoutValue() {
        Token t = new Token(Token.OPTION);
        assertEquals("Token(OPTION)", t.toString());
    }

    @Test
    public void testToString_compositeKeywordWithValue() {
        Token t = new Token(Token.COMPOSITE_KEYWORD, "BARE");
        assertEquals("Token(COMPOSITE_KEYWORD, \"BARE\")", t.toString());
    }

    @Test
    public void testToString_rightParenthesis() {
        Token t = new Token(Token.RIGHT_PARENTHESIS);
        assertEquals("Token(RIGHT_PARENTHESIS)", t.toString());
    }

    @Test
    public void testToString_unknownType() {
        Token t = new Token(9999);
        assertEquals("Token(UNKNOWN)", t.toString());
    }

    @Test
    public void testToString_unknownTypeWithValue() {
        Token t = new Token(9999, "mystery");
        assertEquals("Token(UNKNOWN, \"mystery\")", t.toString());
    }

    /*** equals() and hashCode() contract tests ***/
    @Test
    public void testEquals_reflexive() {
        Token t = new Token(Token.SIMPLE_KEYWORD, "kw");
        assertTrue(t.equals(t));
    }

    @Test
    public void testEquals_symmetric() {
        Token a = new Token(Token.SIMPLE_KEYWORD, "kw");
        Token b = new Token(Token.SIMPLE_KEYWORD, "kw");
        assertTrue(a.equals(b));
        assertTrue(b.equals(a));
    }

    @Test
    public void testEquals_transitive() {
        Token a = new Token(Token.SIMPLE_KEYWORD, "kw");
        Token b = new Token(Token.SIMPLE_KEYWORD, "kw");
        Token c = new Token(Token.SIMPLE_KEYWORD, "kw");
        assertTrue(a.equals(b));
        assertTrue(b.equals(c));
        assertTrue(a.equals(c));
    }

    @Test
    public void testEquals_differentType() {
        Token a = new Token(Token.LITERAL, "val");
        Token b = new Token(Token.OPTION, "val");
        assertFalse(a.equals(b));
    }

    @Test
    public void testEquals_differentValue() {
        Token a = new Token(Token.LITERAL, "val1");
        Token b = new Token(Token.LITERAL, "val2");
        assertFalse(a.equals(b));
    }

    @Test
    public void testEquals_nullValueVsNonNull() {
        Token a = new Token(Token.LITERAL);
        Token b = new Token(Token.LITERAL, "something");
        assertFalse(a.equals(b));
    }

    @Test
    public void testEquals_bothNullValues() {
        Token a = new Token(Token.LITERAL);
        Token b = new Token(Token.LITERAL);
        assertTrue(a.equals(b));
    }

    @Test
    public void testEquals_ignoreOptionsList() {
        List<String> opts1 = Collections.singletonList("opt");
        List<String> opts2 = Arrays.asList("optA", "optB");
        Token a = new Token(Token.OPTION, "val", opts1);
        Token b = new Token(Token.OPTION, "val", opts2);
        assertTrue(a.equals(b));
    }

    @Test
    public void testEquals_notInstanceOfToken() {
        Token t = new Token(Token.LITERAL);
        assertFalse(t.equals("a string"));
    }

    @Test
    public void testHashCode_consistencyWithEquals() {
        Token a = new Token(Token.SIMPLE_KEYWORD, "kw");
        Token b = new Token(Token.SIMPLE_KEYWORD, "kw");
        assertEquals(a.hashCode(), b.hashCode());
    }

    @Test
    public void testHashCode_differentWhenValueDiffers() {
        Token a = new Token(Token.SIMPLE_KEYWORD, "kw1");
        Token b = new Token(Token.SIMPLE_KEYWORD, "kw2");
        assertNotEquals(a.hashCode(), b.hashCode());
    }

    /*** Static token constants tests ***/
    @Test
    public void testStaticEofToken() {
        Token eof = Token.EOF_TOKEN;
        assertEquals(Token.EOF, eof.getType());
        assertEquals("EOF", eof.getValue());
        assertNull(eof.getOptionsList());
        assertEquals("Token(UNKNOWN, \"EOF\")", eof.toString()); // EOF is not in switch, falls to UNKNOWN
    }

    @Test
    public void testStaticRightParenthesisToken() {
        Token rp = Token.RIGHT_PARENTHESIS_TOKEN;
        assertEquals(Token.RIGHT_PARENTHESIS, rp.getType());
        assertNull(rp.getValue());
        assertEquals("Token(RIGHT_PARENTHESIS)", rp.toString());
    }

    @Test
    public void testStaticBareCompositeKeywordToken() {
        Token bare = Token.BARE_COMPOSITE_KEYWORD_TOKEN;
        assertEquals(Token.COMPOSITE_KEYWORD, bare.getType());
        assertEquals("BARE", bare.getValue());
        assertEquals("Token(COMPOSITE_KEYWORD, \"BARE\")", bare.toString());
    }

    @Test
    public void testStaticPercentToken() {
        Token pct = Token.PERCENT_TOKEN;
        assertEquals(Token.PERCENT, pct.getType());
        assertNull(pct.getValue());
        assertEquals("Token(%)", pct.toString());
    }

    /*** Edge case: constructing with empty options list ***/
    @Test
    public void testConstructor_withEmptyOptionsList() {
        List<String> empty = Collections.emptyList();
        Token t = new Token(Token.OPTION, empty);
        assertEquals(empty, t.getOptionsList());
        // equals should ignore the empty list
        Token same = new Token(Token.OPTION);
        assertTrue(t.equals(same));
    }

    /*** Edge case: large integer type (EOF) hash code ***/
    @Test
    public void testHashCode_EofToken() {
        Token eof = Token.EOF_TOKEN;
        int expected = Token.EOF;
        expected = 29 * expected + "EOF".hashCode();
        assertEquals(expected, eof.hashCode());
    }
}
