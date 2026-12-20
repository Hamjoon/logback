package ch.qos.logback.core.pattern.parser;

import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

import java.util.Arrays;
import java.util.List;

/**
 * Comprehensive JUnit 4 tests for {@link Token}.
 */
public class TokenTest {

    // ----------------------------------------------------------------------
    // Constructor and getter tests
    // ----------------------------------------------------------------------
    @Test
    public void testConstructorWithOnlyType() {
        Token t = new Token(Token.PERCENT);
        assertEquals(Token.PERCENT, t.getType());
        assertNull(t.getValue());
        assertNull(t.getOptionsList());
    }

    @Test
    public void testConstructorWithTypeAndValue() {
        String val = "myValue";
        Token t = new Token(Token.SIMPLE_KEYWORD, val);
        assertEquals(Token.SIMPLE_KEYWORD, t.getType());
        assertEquals(val, t.getValue());
        assertNull(t.getOptionsList());
    }

    @Test
    public void testConstructorWithTypeAndOptionsList() {
        List<String> opts = Arrays.asList("opt1", "opt2");
        Token t = new Token(Token.OPTION, opts);
        assertEquals(Token.OPTION, t.getType());
        assertNull(t.getValue());
        assertEquals(opts, t.getOptionsList());
    }

    @Test
    public void testFullConstructor() {
        List<String> opts = Arrays.asList("a", "b");
        Token t = new Token(Token.COMPOSITE_KEYWORD, "kw", opts);
        assertEquals(Token.COMPOSITE_KEYWORD, t.getType());
        assertEquals("kw", t.getValue());
        assertEquals(opts, t.getOptionsList());
    }

    // ----------------------------------------------------------------------
    // toString() tests
    // ----------------------------------------------------------------------
    @Test
    public void testToStringForPercent() {
        Token t = new Token(Token.PERCENT);
        assertEquals("Token(%)", t.toString());
    }

    @Test
    public void testToStringForFormatModifier() {
        Token t = new Token(Token.FORMAT_MODIFIER, "10");
        assertEquals("Token(FormatModifier, \"10\")", t.toString());
    }

    @Test
    public void testToStringForLiteral() {
        Token t = new Token(Token.LITERAL, "abc");
        assertEquals("Token(LITERAL, \"abc\")", t.toString());
    }

    @Test
    public void testToStringForOptionWithoutValue() {
        Token t = new Token(Token.OPTION);
        assertEquals("Token(OPTION)", t.toString());
    }

    @Test
    public void testToStringForSimpleKeyword() {
        Token t = new Token(Token.SIMPLE_KEYWORD, "date");
        assertEquals("Token(SIMPLE_KEYWORD, \"date\")", t.toString());
    }

    @Test
    public void testToStringForCompositeKeyword() {
        Token t = new Token(Token.COMPOSITE_KEYWORD);
        assertEquals("Token(COMPOSITE_KEYWORD)", t.toString());
    }

    @Test
    public void testToStringForRightParenthesis() {
        Token t = new Token(Token.RIGHT_PARENTHESIS);
        assertEquals("Token(RIGHT_PARENTHESIS)", t.toString());
    }

    @Test
    public void testToStringForUnknownType() {
        // Use a type that is not covered by the switch statement
        int unknownType = 9999;
        Token t = new Token(unknownType, "xyz");
        assertEquals("Token(UNKNOWN, \"xyz\")", t.toString());
    }

    // ----------------------------------------------------------------------
    // equals() and hashCode() tests
    // ----------------------------------------------------------------------
    @Test
    public void testEqualsSameInstance() {
        Token t = new Token(Token.LITERAL, "same");
        assertTrue(t.equals(t));
    }

    @Test
    public void testEqualsDifferentClass() {
        Token t = new Token(Token.LITERAL, "same");
        assertFalse(t.equals("not a token"));
    }

    @Test
    public void testEqualsDifferentType() {
        Token t1 = new Token(Token.LITERAL, "value");
        Token t2 = new Token(Token.SIMPLE_KEYWORD, "value");
        assertFalse(t1.equals(t2));
    }

    @Test
    public void testEqualsSameTypeDifferentValue() {
        Token t1 = new Token(Token.LITERAL, "value1");
        Token t2 = new Token(Token.LITERAL, "value2");
        assertFalse(t1.equals(t2));
    }

    @Test
    public void testEqualsBothNullValues() {
        Token t1 = new Token(Token.PERCENT);
        Token t2 = new Token(Token.PERCENT);
        assertTrue(t1.equals(t2));
        assertEquals(t1.hashCode(), t2.hashCode());
    }

    @Test
    public void testEqualsOneNullValue() {
        Token t1 = new Token(Token.PERCENT);
        Token t2 = new Token(Token.PERCENT, "nonNull");
        assertFalse(t1.equals(t2));
    }

    @Test
    public void testHashCodeConsistency() {
        Token t1 = new Token(Token.SIMPLE_KEYWORD, "hash");
        Token t2 = new Token(Token.SIMPLE_KEYWORD, "hash");
        assertEquals(t1.hashCode(), t2.hashCode());
    }

    @Test
    public void testHashCodeDifferentValues() {
        Token t1 = new Token(Token.SIMPLE_KEYWORD, "a");
        Token t2 = new Token(Token.SIMPLE_KEYWORD, "b");
        assertNotEquals(t1.hashCode(), t2.hashCode());
    }

    // ----------------------------------------------------------------------
    // Static token constants tests
    // ----------------------------------------------------------------------
    @Test
    public void testEofToken() {
        Token eof = Token.EOF_TOKEN;
        assertEquals(Token.EOF, eof.getType());
        assertEquals("EOF", eof.getValue());
        assertNull(eof.getOptionsList());
        assertEquals("Token(UNKNOWN, \"EOF\")", eof.toString()); // EOF type not in switch, falls to UNKNOWN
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

    // ----------------------------------------------------------------------
    // Additional behavior checks
    // ----------------------------------------------------------------------
    @Test
    public void testOptionsListIsImmutableReference() {
        List<String> original = Arrays.asList("one", "two");
        Token t = new Token(Token.OPTION, original);
        // The token should keep the reference; modifications to the original list (if possible) affect it.
        // Since Arrays.asList returns a fixed-size list, we just verify the reference equality.
        assertSame(original, t.getOptionsList());
    }

    @Test
    public void testEqualsIgnoresOptionsList() {
        // Equality is defined only on type and value; optionsList is not considered.
        List<String> opts1 = Arrays.asList("a");
        List<String> opts2 = Arrays.asList("b", "c");
        Token t1 = new Token(Token.OPTION, "val", opts1);
        Token t2 = new Token(Token.OPTION, "val", opts2);
        assertTrue(t1.equals(t2));
        assertEquals(t1.hashCode(), t2.hashCode());
    }
}
