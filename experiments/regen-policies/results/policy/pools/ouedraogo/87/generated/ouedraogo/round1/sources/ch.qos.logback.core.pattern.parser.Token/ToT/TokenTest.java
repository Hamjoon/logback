package ch.qos.logback.core.pattern.parser;

import org.junit.Test;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import static org.junit.Assert.*;

public class TokenTest {

    /* -------------------------------------------------
     *  Constructor and getter tests
     * ------------------------------------------------- */

    @Test
    public void testConstructorWithOnlyType() {
        Token t = new Token(Token.PERCENT);
        assertEquals(Token.PERCENT, t.getType());
        assertNull(t.getValue());
        assertNull(t.getOptionsList());
    }

    @Test
    public void testConstructorWithTypeAndValue() {
        Token t = new Token(Token.LITERAL, "hello");
        assertEquals(Token.LITERAL, t.getType());
        assertEquals("hello", t.getValue());
        assertNull(t.getOptionsList());
    }

    @Test
    public void testConstructorWithTypeAndOptionsList() {
        List<String> opts = new ArrayList<>();
        opts.add("opt1");
        opts.add("opt2");
        Token t = new Token(Token.OPTION, opts);
        assertEquals(Token.OPTION, t.getType());
        assertNull(t.getValue());
        assertSame(opts, t.getOptionsList());
    }

    @Test
    public void testFullConstructor() {
        List<String> opts = Collections.singletonList("only");
        Token t = new Token(Token.SIMPLE_KEYWORD, "kw", opts);
        assertEquals(Token.SIMPLE_KEYWORD, t.getType());
        assertEquals("kw", t.getValue());
        assertSame(opts, t.getOptionsList());
    }

    /* -------------------------------------------------
     *  toString() tests – one for each known type and an unknown type
     * ------------------------------------------------- */

    @Test
    public void testToStringPercent() {
        Token t = new Token(Token.PERCENT);
        assertEquals("Token(%)", t.toString());
    }

    @Test
    public void testToStringFormatModifier() {
        Token t = new Token(Token.FORMAT_MODIFIER, "5");
        assertEquals("Token(FormatModifier, \"5\")", t.toString());
    }

    @Test
    public void testToStringLiteral() {
        Token t = new Token(Token.LITERAL, "text");
        assertEquals("Token(LITERAL, \"text\")", t.toString());
    }

    @Test
    public void testToStringOption() {
        Token t = new Token(Token.OPTION);
        assertEquals("Token(OPTION)", t.toString());
    }

    @Test
    public void testToStringSimpleKeyword() {
        Token t = new Token(Token.SIMPLE_KEYWORD, "date");
        assertEquals("Token(SIMPLE_KEYWORD, \"date\")", t.toString());
    }

    @Test
    public void testToStringCompositeKeyword() {
        Token t = new Token(Token.COMPOSITE_KEYWORD);
        assertEquals("Token(COMPOSITE_KEYWORD)", t.toString());
    }

    @Test
    public void testToStringRightParenthesis() {
        Token t = new Token(Token.RIGHT_PARENTHESIS);
        assertEquals("Token(RIGHT_PARENTHESIS)", t.toString());
    }

    @Test
    public void testToStringUnknown() {
        Token t = new Token(Token.MINUS, "minus");
        assertEquals("Token(UNKNOWN, \"minus\")", t.toString());
    }

    /* -------------------------------------------------
     *  hashCode() consistency tests
     * ------------------------------------------------- */

    @Test
    public void testHashCodeSameForEqualTokens() {
        Token a = new Token(Token.LITERAL, "same");
        Token b = new Token(Token.LITERAL, "same");
        assertEquals(a, b);
        assertEquals(a.hashCode(), b.hashCode());
    }

    @Test
    public void testHashCodeDifferentWhenTypeDiffers() {
        Token a = new Token(Token.LITERAL, "value");
        Token b = new Token(Token.OPTION, "value");
        assertNotEquals(a, b);
        // hash codes may collide by chance, but we assert they are *likely* different
        assertNotEquals(a.hashCode(), b.hashCode());
    }

    @Test
    public void testHashCodeDifferentWhenValueDiffers() {
        Token a = new Token(Token.LITERAL, "first");
        Token b = new Token(Token.LITERAL, "second");
        assertNotEquals(a, b);
        assertNotEquals(a.hashCode(), b.hashCode());
    }

    @Test
    public void testHashCodeWithNullValue() {
        Token a = new Token(Token.PERCENT);
        Token b = new Token(Token.PERCENT);
        assertEquals(a, b);
        assertEquals(a.hashCode(), b.hashCode());
    }

    /* -------------------------------------------------
     *  equals() tests – covering contract and edge cases
     * ------------------------------------------------- */

    @Test
    public void testEqualsReflexive() {
        Token t = new Token(Token.COMPOSITE_KEYWORD, "test");
        assertTrue(t.equals(t));
    }

    @Test
    public void testEqualsSymmetric() {
        Token a = new Token(Token.SIMPLE_KEYWORD, "sym");
        Token b = new Token(Token.SIMPLE_KEYWORD, "sym");
        assertTrue(a.equals(b));
        assertTrue(b.equals(a));
    }

    @Test
    public void testEqualsTransitive() {
        Token a = new Token(Token.SIMPLE_KEYWORD, "tri");
        Token b = new Token(Token.SIMPLE_KEYWORD, "tri");
        Token c = new Token(Token.SIMPLE_KEYWORD, "tri");
        assertTrue(a.equals(b));
        assertTrue(b.equals(c));
        assertTrue(a.equals(c));
    }

    @Test
    public void testEqualsNull() {
        Token t = new Token(Token.LITERAL, "x");
        assertFalse(t.equals(null));
    }

    @Test
    public void testEqualsDifferentClass() {
        Token t = new Token(Token.LITERAL, "x");
        assertFalse(t.equals("not a token"));
    }

    @Test
    public void testEqualsDifferentType() {
        Token a = new Token(Token.LITERAL, "x");
        Token b = new Token(Token.OPTION, "x");
        assertFalse(a.equals(b));
    }

    @Test
    public void testEqualsDifferentValue() {
        Token a = new Token(Token.LITERAL, "a");
        Token b = new Token(Token.LITERAL, "b");
        assertFalse(a.equals(b));
    }

    @Test
    public void testEqualsBothValuesNull() {
        Token a = new Token(Token.PERCENT);
        Token b = new Token(Token.PERCENT);
        assertTrue(a.equals(b));
    }

    @Test
    public void testEqualsOneValueNullOtherNot() {
        Token a = new Token(Token.PERCENT);
        Token b = new Token(Token.PERCENT, "nonNull");
        assertFalse(a.equals(b));
    }

    /* -------------------------------------------------
     *  Static token constants – verify they behave as expected
     * ------------------------------------------------- */

    @Test
    public void testEofTokenConstant() {
        Token expected = new Token(Token.EOF, "EOF");
        assertEquals(expected, Token.EOF_TOKEN);
        assertEquals(expected.hashCode(), Token.EOF_TOKEN.hashCode());
        assertEquals("Token(UNKNOWN, \"EOF\")", Token.EOF_TOKEN.toString()); // EOF type falls into default case
    }

    @Test
    public void testRightParenthesisConstant() {
        Token expected = new Token(Token.RIGHT_PARENTHESIS);
        assertEquals(expected, Token.RIGHT_PARENTHESIS_TOKEN);
        assertEquals("Token(RIGHT_PARENTHESIS)", Token.RIGHT_PARENTHESIS_TOKEN.toString());
    }

    @Test
    public void testBareCompositeKeywordConstant() {
        Token expected = new Token(Token.COMPOSITE_KEYWORD, "BARE");
        assertEquals(expected, Token.BARE_COMPOSITE_KEYWORD_TOKEN);
        assertEquals("Token(COMPOSITE_KEYWORD, \"BARE\")", Token.BARE_COMPOSITE_KEYWORD_TOKEN.toString());
    }

    @Test
    public void testPercentTokenConstant() {
        Token expected = new Token(Token.PERCENT);
        assertEquals(expected, Token.PERCENT_TOKEN);
        assertEquals("Token(%)", Token.PERCENT_TOKEN.toString());
    }

    /* -------------------------------------------------
     *  Options list immutability – ensure the getter returns the exact list reference
     * ------------------------------------------------- */

    @Test
    public void testOptionsListReferenceIsPreserved() {
        List<String> list = new ArrayList<>();
        list.add("opt");
        Token t = new Token(Token.OPTION, list);
        assertSame(list, t.getOptionsList());

        // modify the original list and verify the token sees the change (since no defensive copy)
        list.add("second");
        assertEquals(2, t.getOptionsList().size());
    }
}
