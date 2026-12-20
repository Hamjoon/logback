package ch.qos.logback.core.pattern.parser;

import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

import java.util.List;
import java.util.ArrayList;
import java.util.Arrays;

public class TokenTest {

    // ----------------------------------------------------------------------
    // Constructor and getter tests
    // ----------------------------------------------------------------------
    @Test
    public void testConstructorWithOnlyType() {
        Token token = new Token(Token.PERCENT);
        assertEquals(Token.PERCENT, token.getType());
        assertNull(token.getValue());
        assertNull(token.getOptionsList());
    }

    @Test
    public void testConstructorWithTypeAndValue() {
        Token token = new Token(Token.LITERAL, "hello");
        assertEquals(Token.LITERAL, token.getType());
        assertEquals("hello", token.getValue());
        assertNull(token.getOptionsList());
    }

    @Test
    public void testConstructorWithTypeAndOptionsList() {
        List<String> opts = Arrays.asList("opt1", "opt2");
        Token token = new Token(Token.OPTION, opts);
        assertEquals(Token.OPTION, token.getType());
        assertNull(token.getValue());
        assertEquals(opts, token.getOptionsList());
    }

    @Test
    public void testFullConstructor() {
        List<String> opts = new ArrayList<>();
        opts.add("a");
        Token token = new Token(Token.SIMPLE_KEYWORD, "kw", opts);
        assertEquals(Token.SIMPLE_KEYWORD, token.getType());
        assertEquals("kw", token.getValue());
        assertEquals(opts, token.getOptionsList());
    }

    // ----------------------------------------------------------------------
    // toString() tests for each known type and unknown type
    // ----------------------------------------------------------------------
    @Test
    public void testToStringForPercentWithoutValue() {
        Token token = new Token(Token.PERCENT);
        assertEquals("Token(%)", token.toString());
    }

    @Test
    public void testToStringForLiteralWithValue() {
        Token token = new Token(Token.LITERAL, "text");
        assertEquals("Token(LITERAL, \"text\")", token.toString());
    }

    @Test
    public void testToStringForOptionWithoutValue() {
        Token token = new Token(Token.OPTION);
        assertEquals("Token(OPTION)", token.toString());
    }

    @Test
    public void testToStringForSimpleKeywordWithValue() {
        Token token = new Token(Token.SIMPLE_KEYWORD, "kw");
        assertEquals("Token(SIMPLE_KEYWORD, \"kw\")", token.toString());
    }

    @Test
    public void testToStringForCompositeKeywordWithoutValue() {
        Token token = new Token(Token.COMPOSITE_KEYWORD);
        assertEquals("Token(COMPOSITE_KEYWORD)", token.toString());
    }

    @Test
    public void testToStringForRightParenthesis() {
        Token token = new Token(Token.RIGHT_PARENTHESIS);
        assertEquals("Token(RIGHT_PARENTHESIS)", token.toString());
    }

    @Test
    public void testToStringForUnknownType() {
        int unknown = 9999;
        Token token = new Token(unknown, "val");
        assertEquals("Token(UNKNOWN, \"val\")", token.toString());
    }

    // ----------------------------------------------------------------------
    // equals() and hashCode() contract tests
    // ----------------------------------------------------------------------
    @Test
    public void testEqualsReflexive() {
        Token t = new Token(Token.LITERAL, "x");
        assertTrue(t.equals(t));
    }

    @Test
    public void testEqualsSymmetric() {
        Token a = new Token(Token.LITERAL, "x");
        Token b = new Token(Token.LITERAL, "x");
        assertTrue(a.equals(b));
        assertTrue(b.equals(a));
    }

    @Test
    public void testEqualsTransitive() {
        Token a = new Token(Token.LITERAL, "x");
        Token b = new Token(Token.LITERAL, "x");
        Token c = new Token(Token.LITERAL, "x");
        assertTrue(a.equals(b));
        assertTrue(b.equals(c));
        assertTrue(a.equals(c));
    }

    @Test
    public void testEqualsDifferentType() {
        Token a = new Token(Token.LITERAL, "x");
        Token b = new Token(Token.SIMPLE_KEYWORD, "x");
        assertFalse(a.equals(b));
    }

    @Test
    public void testEqualsDifferentValue() {
        Token a = new Token(Token.LITERAL, "x");
        Token b = new Token(Token.LITERAL, "y");
        assertFalse(a.equals(b));
    }

    @Test
    public void testEqualsNullValueVsNonNull() {
        Token a = new Token(Token.LITERAL);
        Token b = new Token(Token.LITERAL, "z");
        assertFalse(a.equals(b));
    }

    @Test
    public void testEqualsBothNullValues() {
        Token a = new Token(Token.LITERAL);
        Token b = new Token(Token.LITERAL);
        assertTrue(a.equals(b));
    }

    @Test
    public void testEqualsAgainstNonToken() {
        Token token = new Token(Token.LITERAL, "x");
        assertFalse(token.equals("not a token"));
    }

    @Test
    public void testHashCodeConsistency() {
        Token a = new Token(Token.LITERAL, "abc");
        Token b = new Token(Token.LITERAL, "abc");
        assertEquals(a.hashCode(), b.hashCode());
    }

    @Test
    public void testHashCodeDifferentWhenValueDiffers() {
        Token a = new Token(Token.LITERAL, "a");
        Token b = new Token(Token.LITERAL, "b");
        assertNotEquals(a.hashCode(), b.hashCode());
    }

    // ----------------------------------------------------------------------
    // Static token instances verification
    // ----------------------------------------------------------------------
    @Test
    public void testStaticEofToken() {
        Token eof = Token.EOF_TOKEN;
        assertEquals(Token.EOF, eof.getType());
        assertEquals("EOF", eof.getValue());
        // Equality with a freshly created token having same state
        Token another = new Token(Token.EOF, "EOF");
        assertEquals(eof, another);
        assertEquals(eof.hashCode(), another.hashCode());
    }

    @Test
    public void testStaticRightParenthesisToken() {
        Token rp = Token.RIGHT_PARENTHESIS_TOKEN;
        assertEquals(Token.RIGHT_PARENTHESIS, rp.getType());
        assertNull(rp.getValue());
        Token fresh = new Token(Token.RIGHT_PARENTHESIS);
        assertEquals(rp, fresh);
    }

    @Test
    public void testStaticBareCompositeKeywordToken() {
        Token bare = Token.BARE_COMPOSITE_KEYWORD_TOKEN;
        assertEquals(Token.COMPOSITE_KEYWORD, bare.getType());
        assertEquals("BARE", bare.getValue());
        Token fresh = new Token(Token.COMPOSITE_KEYWORD, "BARE");
        assertEquals(bare, fresh);
    }

    @Test
    public void testStaticPercentToken() {
        Token percent = Token.PERCENT_TOKEN;
        assertEquals(Token.PERCENT, percent.getType());
        assertNull(percent.getValue());
        Token fresh = new Token(Token.PERCENT);
        assertEquals(percent, fresh);
    }

    // ----------------------------------------------------------------------
    // Options list handling (non‑null case)
    // ----------------------------------------------------------------------
    @Test
    public void testOptionsListPreserved() {
        List<String> opts = Arrays.asList("optA", "optB", "optC");
        Token token = new Token(Token.FORMAT_MODIFIER, null, opts);
        assertEquals(opts, token.getOptionsList());
        // Ensure toString does not depend on options list
        assertEquals("Token(FormatModifier)", token.toString());
    }
}
