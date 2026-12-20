package ch.qos.logback.core.pattern.parser;

import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

import java.util.Arrays;
import java.util.List;

/**
 * Comprehensive JUnit 4 test suite for {@link Token}.
 * Covers constructors, getters, {@code toString()}, {@code hashCode()}, and {@code equals()}.
 */
public class TokenTest {

    // -------------------------------------------------------------------------
    // Constructor & Getter tests
    // -------------------------------------------------------------------------

    @Test
    public void testConstructor_TypeOnly() {
        Token t = new Token(Token.PERCENT);
        assertEquals(Token.PERCENT, t.getType());
        assertNull(t.getValue());
        assertNull(t.getOptionsList());
    }

    @Test
    public void testConstructor_TypeAndValue() {
        Token t = new Token(Token.LITERAL, "hello");
        assertEquals(Token.LITERAL, t.getType());
        assertEquals("hello", t.getValue());
        assertNull(t.getOptionsList());
    }

    @Test
    public void testConstructor_TypeAndOptionsList() {
        List<String> opts = Arrays.asList("opt1", "opt2");
        Token t = new Token(Token.OPTION, opts);
        assertEquals(Token.OPTION, t.getType());
        assertNull(t.getValue());
        assertEquals(opts, t.getOptionsList());
    }

    @Test
    public void testConstructor_AllFields() {
        List<String> opts = Arrays.asList("a", "b");
        Token t = new Token(Token.COMPOSITE_KEYWORD, "COMPOSITE", opts);
        assertEquals(Token.COMPOSITE_KEYWORD, t.getType());
        assertEquals("COMPOSITE", t.getValue());
        assertEquals(opts, t.getOptionsList());
    }

    // -------------------------------------------------------------------------
    // toString() tests
    // -------------------------------------------------------------------------

    @Test
    public void testToString_WithNullValue() {
        Token t = new Token(Token.PERCENT);
        assertEquals("Token(%)", t.toString());

        Token unknown = new Token(999);
        assertEquals("Token(UNKNOWN)", unknown.toString());
    }

    @Test
    public void testToString_WithNonNullValue() {
        Token t = new Token(Token.FORMAT_MODIFIER, "10");
        assertEquals("Token(FormatModifier, \"10\")", t.toString());

        Token t2 = new Token(Token.SIMPLE_KEYWORD, "msg");
        assertEquals("Token(SIMPLE_KEYWORD, \"msg\")", t2.toString());
    }

    @Test
    public void testToString_AllKnownTypes() {
        assertEquals("Token(%)", new Token(Token.PERCENT).toString());
        assertEquals("Token(FormatModifier)", new Token(Token.FORMAT_MODIFIER).toString());
        assertEquals("Token(LITERAL)", new Token(Token.LITERAL).toString());
        assertEquals("Token(OPTION)", new Token(Token.OPTION).toString());
        assertEquals("Token(SIMPLE_KEYWORD)", new Token(Token.SIMPLE_KEYWORD).toString());
        assertEquals("Token(COMPOSITE_KEYWORD)", new Token(Token.COMPOSITE_KEYWORD).toString());
        assertEquals("Token(RIGHT_PARENTHESIS)", new Token(Token.RIGHT_PARENTHESIS).toString());
    }

    // -------------------------------------------------------------------------
    // hashCode() tests
    // -------------------------------------------------------------------------

    @Test
    public void testHashCode_ConsistencyWithEquals() {
        Token a = new Token(Token.LITERAL, "text");
        Token b = new Token(Token.LITERAL, "text");
        Token c = new Token(Token.LITERAL, "different");
        Token d = new Token(Token.PERCENT, "text");

        assertTrue(a.equals(b));
        assertEquals(a.hashCode(), b.hashCode());

        assertFalse(a.equals(c));
        // hashCodes may collide, but we check they are *usually* different
        assertNotEquals(a.hashCode(), c.hashCode());

        assertFalse(a.equals(d));
        assertNotEquals(a.hashCode(), d.hashCode());
    }

    @Test
    public void testHashCode_IgnoresOptionsList() {
        List<String> opts1 = Arrays.asList("x");
        List<String> opts2 = Arrays.asList("y", "z");

        Token t1 = new Token(Token.OPTION, "val", opts1);
        Token t2 = new Token(Token.OPTION, "val", opts2);
        // optionsList is not part of equals/hashCode contract
        assertEquals(t1, t2);
        assertEquals(t1.hashCode(), t2.hashCode());
    }

    // -------------------------------------------------------------------------
    // equals() tests
    // -------------------------------------------------------------------------

    @Test
    public void testEquals_Reflexive() {
        Token t = new Token(Token.SIMPLE_KEYWORD, "kw");
        assertTrue(t.equals(t));
    }

    @Test
    public void testEquals_SymmetricAndTransitive() {
        Token t1 = new Token(Token.COMPOSITE_KEYWORD, "comp");
        Token t2 = new Token(Token.COMPOSITE_KEYWORD, "comp");
        Token t3 = new Token(Token.COMPOSITE_KEYWORD, "comp");

        // symmetric
        assertTrue(t1.equals(t2));
        assertTrue(t2.equals(t1));

        // transitive
        assertTrue(t1.equals(t2));
        assertTrue(t2.equals(t3));
        assertTrue(t1.equals(t3));
    }

    @Test
    public void testEquals_DifferentTypeOrValue() {
        Token t1 = new Token(Token.LITERAL, "same");
        Token t2 = new Token(Token.OPTION, "same");
        Token t3 = new Token(Token.LITERAL, "different");

        assertFalse(t1.equals(t2)); // different type
        assertFalse(t1.equals(t3)); // same type, different value
    }

    @Test
    public void testEquals_NullAndOtherClass() {
        Token t = new Token(Token.PERCENT);
        assertFalse(t.equals(null));
        assertFalse(t.equals("some string"));
    }

    @Test
    public void testEquals_IgnoresOptionsList() {
        List<String> listA = Arrays.asList("a");
        List<String> listB = Arrays.asList("b", "c");

        Token t1 = new Token(Token.OPTION, "val", listA);
        Token t2 = new Token(Token.OPTION, "val", listB);
        Token t3 = new Token(Token.OPTION, "other", listA);

        assertTrue(t1.equals(t2));
        assertFalse(t1.equals(t3));
    }

    // -------------------------------------------------------------------------
    // Static token instances tests
    // -------------------------------------------------------------------------

    @Test
    public void testStaticTokens_EOF() {
        Token eof = Token.EOF_TOKEN;
        assertEquals(Token.EOF, eof.getType());
        assertEquals("EOF", eof.getValue());
        assertNull(eof.getOptionsList());
    }

    @Test
    public void testStaticTokens_RightParenthesis() {
        Token rp = Token.RIGHT_PARENTHESIS_TOKEN;
        assertEquals(Token.RIGHT_PARENTHESIS, rp.getType());
        assertNull(rp.getValue());
    }

    @Test
    public void testStaticTokens_BareCompositeKeyword() {
        Token bare = Token.BARE_COMPOSITE_KEYWORD_TOKEN;
        assertEquals(Token.COMPOSITE_KEYWORD, bare.getType());
        assertEquals("BARE", bare.getValue());
    }

    @Test
    public void testStaticTokens_Percent() {
        Token pct = Token.PERCENT_TOKEN;
        assertEquals(Token.PERCENT, pct.getType());
        assertNull(pct.getValue());
    }

    @Test
    public void testStaticTokens_EqualityWithNewInstances() {
        Token newPercent = new Token(Token.PERCENT);
        assertEquals(Token.PERCENT_TOKEN, newPercent);
        assertEquals(Token.PERCENT_TOKEN.hashCode(), newPercent.hashCode());

        Token newEOF = new Token(Token.EOF, "EOF");
        assertEquals(Token.EOF_TOKEN, newEOF);
    }
}
