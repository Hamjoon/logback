package ch.qos.logback.core.pattern.parser;

import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

import java.util.Arrays;
import java.util.List;

/**
 * Comprehensive JUnit4 test suite for {@link Token}.
 * Covers constructors, getters, {@code toString}, {@code hashCode},
 * {@code equals} and the predefined static token instances.
 */
public class TokenTest {

    // ------------------------------------------------------------------------
    // Constructor & Getter tests
    // ------------------------------------------------------------------------

    @Test
    public void testSimpleConstructorSetsTypeOnly() {
        Token t = new Token(Token.PERCENT);
        assertEquals(Token.PERCENT, t.getType());
        assertNull(t.getValue());
        assertNull(t.getOptionsList());
    }

    @Test
    public void testConstructorWithValue() {
        Token t = new Token(Token.LITERAL, "hello");
        assertEquals(Token.LITERAL, t.getType());
        assertEquals("hello", t.getValue());
        assertNull(t.getOptionsList());
    }

    @Test
    public void testConstructorWithOptionsList() {
        List<String> opts = Arrays.asList("opt1", "opt2");
        Token t = new Token(Token.OPTION, opts);
        assertEquals(Token.OPTION, t.getType());
        assertNull(t.getValue());
        assertSame(opts, t.getOptionsList());
    }

    @Test
    public void testFullConstructorAllFields() {
        List<String> opts = Arrays.asList("a", "b");
        Token t = new Token(Token.COMPOSITE_KEYWORD, "COMPOSITE", opts);
        assertEquals(Token.COMPOSITE_KEYWORD, t.getType());
        assertEquals("COMPOSITE", t.getValue());
        assertSame(opts, t.getOptionsList());
    }

    // ------------------------------------------------------------------------
    // toString() tests – cover every branch of the switch
    // ------------------------------------------------------------------------

    @Test
    public void testToStringPercentWithoutValue() {
        Token t = new Token(Token.PERCENT);
        assertEquals("Token(%)", t.toString());
    }

    @Test
    public void testToStringFormatModifierWithValue() {
        Token t = new Token(Token.FORMAT_MODIFIER, "10");
        assertEquals("Token(FormatModifier, \"10\")", t.toString());
    }

    @Test
    public void testToStringLiteralWithoutValue() {
        Token t = new Token(Token.LITERAL);
        assertEquals("Token(LITERAL)", t.toString());
    }

    @Test
    public void testToStringOptionWithValue() {
        Token t = new Token(Token.OPTION, "optVal");
        assertEquals("Token(OPTION, \"optVal\")", t.toString());
    }

    @Test
    public void testToStringSimpleKeywordWithoutValue() {
        Token t = new Token(Token.SIMPLE_KEYWORD);
        assertEquals("Token(SIMPLE_KEYWORD)", t.toString());
    }

    @Test
    public void testToStringCompositeKeywordWithValue() {
        Token t = new Token(Token.COMPOSITE_KEYWORD, "comp");
        assertEquals("Token(COMPOSITE_KEYWORD, \"comp\")", t.toString());
    }

    @Test
    public void testToStringRightParenthesisWithoutValue() {
        Token t = new Token(Token.RIGHT_PARENTHESIS);
        assertEquals("Token(RIGHT_PARENTHESIS)", t.toString());
    }

    @Test
    public void testToStringUnknownType() {
        // Choose a type that is not listed in the switch
        int unknownType = 9999;
        Token t = new Token(unknownType, "xyz");
        assertEquals("Token(UNKNOWN, \"xyz\")", t.toString());

        Token tNoValue = new Token(unknownType);
        assertEquals("Token(UNKNOWN)", tNoValue.toString());
    }

    // ------------------------------------------------------------------------
    // equals() tests
    // ------------------------------------------------------------------------

    @Test
    public void testEqualsSameInstance() {
        Token t = new Token(Token.LITERAL, "same");
        assertTrue(t.equals(t));
    }

    @Test
    public void testEqualsIdenticalContent() {
        Token t1 = new Token(Token.SIMPLE_KEYWORD, "kw");
        Token t2 = new Token(Token.SIMPLE_KEYWORD, "kw");
        assertEquals(t1, t2);
        assertEquals(t1.hashCode(), t2.hashCode());
    }

    @Test
    public void testEqualsDifferentType() {
        Token t1 = new Token(Token.LITERAL, "val");
        Token t2 = new Token(Token.OPTION, "val");
        assertFalse(t1.equals(t2));
    }

    @Test
    public void testEqualsDifferentValue() {
        Token t1 = new Token(Token.LITERAL, "val1");
        Token t2 = new Token(Token.LITERAL, "val2");
        assertFalse(t1.equals(t2));
    }

    @Test
    public void testEqualsNullValueVersusNonNull() {
        Token t1 = new Token(Token.LITERAL);
        Token t2 = new Token(Token.LITERAL, "notNull");
        assertFalse(t1.equals(t2));
        assertFalse(t2.equals(t1));
    }

    @Test
    public void testEqualsBothNullValues() {
        Token t1 = new Token(Token.LITERAL);
        Token t2 = new Token(Token.LITERAL);
        assertTrue(t1.equals(t2));
        assertEquals(t1.hashCode(), t2.hashCode());
    }

    @Test
    public void testEqualsAgainstNonTokenObject() {
        Token t = new Token(Token.PERCENT);
        assertFalse(t.equals("someString"));
        assertFalse(t.equals(null));
    }

    // ------------------------------------------------------------------------
    // hashCode() consistency tests
    // ------------------------------------------------------------------------

    @Test
    public void testHashCodeConsistency() {
        Token t = new Token(Token.COMPOSITE_KEYWORD, "hash");
        int first = t.hashCode();
        int second = t.hashCode();
        assertEquals(first, second);
    }

    @Test
    public void testHashCodeDifferentWhenValueDiffers() {
        Token t1 = new Token(Token.LITERAL, "a");
        Token t2 = new Token(Token.LITERAL, "b");
        assertNotEquals(t1.hashCode(), t2.hashCode());
    }

    // ------------------------------------------------------------------------
    // Static token instances verification
    // ------------------------------------------------------------------------

    @Test
    public void testEofToken() {
        Token eof = Token.EOF_TOKEN;
        assertEquals(Token.EOF, eof.getType());
        assertEquals("EOF", eof.getValue());
        assertEquals("Token(UNKNOWN, \"EOF\")", eof.toString()); // type not in switch → UNKNOWN
    }

    @Test
    public void testRightParenthesisToken() {
        Token rp = Token.RIGHT_PARENTHESIS_TOKEN;
        assertEquals(Token.RIGHT_PARENTHESIS, rp.getType());
        assertNull(rp.getValue());
        assertEquals("Token(RIGHT_PARENTHESIS)", rp.toString());
    }

    @Test
    public void testBareCompositeKeywordToken() {
        Token bare = Token.BARE_COMPOSITE_KEYWORD_TOKEN;
        assertEquals(Token.COMPOSITE_KEYWORD, bare.getType());
        assertEquals("BARE", bare.getValue());
        assertEquals("Token(COMPOSITE_KEYWORD, \"BARE\")", bare.toString());
    }

    @Test
    public void testPercentToken() {
        Token pct = Token.PERCENT_TOKEN;
        assertEquals(Token.PERCENT, pct.getType());
        assertNull(pct.getValue());
        assertEquals("Token(%)", pct.toString());
    }

    // ------------------------------------------------------------------------
    // Options list immutability check (the class does not copy the list)
    // ------------------------------------------------------------------------

    @Test
    public void testOptionsListReferenceIsPreserved() {
        List<String> original = Arrays.asList("one", "two");
        Token t = new Token(Token.OPTION, original);
        // The same list instance should be returned
        assertSame(original, t.getOptionsList());
    }

    // ------------------------------------------------------------------------
    // Additional sanity test for toString formatting with special characters
    // ------------------------------------------------------------------------

    @Test
    public void testToStringEscapesQuotesCorrectly() {
        Token t = new Token(Token.LITERAL, "He said \"hi\"");
        // The toString method does not escape internal quotes; it just wraps the whole string in quotes.
        // Verify the exact output matches the implementation contract.
        assertEquals("Token(LITERAL, \"He said \"hi\"\")", t.toString());
    }
}
