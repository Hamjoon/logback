package ch.qos.logback.core.pattern.parser;

import org.junit.Test;
import static org.junit.Assert.*;
import java.util.Arrays;
import java.util.List;

/**
 * Comprehensive unit tests for {@link Token}.
 */
public class TokenTest {

    // ----------------------------------------------------------------------
    // Constructor / Getter tests
    // ----------------------------------------------------------------------

    @Test
    public void testConstructor_NoValueNoOptions() {
        Token t = new Token(Token.PERCENT);
        assertEquals(Token.PERCENT, t.getType());
        assertNull(t.getValue());
        assertNull(t.getOptionsList());
    }

    @Test
    public void testConstructor_WithValue() {
        String val = "myValue";
        Token t = new Token(Token.SIMPLE_KEYWORD, val);
        assertEquals(Token.SIMPLE_KEYWORD, t.getType());
        assertEquals(val, t.getValue());
        assertNull(t.getOptionsList());
    }

    @Test
    public void testConstructor_WithOptions() {
        List<String> opts = Arrays.asList("opt1", "opt2");
        Token t = new Token(Token.OPTION, opts);
        assertEquals(Token.OPTION, t.getType());
        assertNull(t.getValue());
        assertEquals(opts, t.getOptionsList());
    }

    @Test
    public void testConstructor_Full() {
        List<String> opts = Arrays.asList("a", "b");
        Token t = new Token(Token.COMPOSITE_KEYWORD, "comp", opts);
        assertEquals(Token.COMPOSITE_KEYWORD, t.getType());
        assertEquals("comp", t.getValue());
        assertEquals(opts, t.getOptionsList());
    }

    // ----------------------------------------------------------------------
    // toString() tests – all known types and the default (UNKNOWN) branch
    // ----------------------------------------------------------------------

    @Test
    public void testToString_KnownTypesWithoutValue() {
        assertEquals("Token(%)", Token.PERCENT_TOKEN.toString());
        assertEquals("Token(RIGHT_PARENTHESIS)", Token.RIGHT_PARENTHESIS_TOKEN.toString());
        assertEquals("Token(EOF)", Token.EOF_TOKEN.toString());

        Token literal = new Token(Token.LITERAL);
        assertEquals("Token(LITERAL)", literal.toString());

        Token format = new Token(Token.FORMAT_MODIFIER);
        assertEquals("Token(FormatModifier)", format.toString());

        Token simple = new Token(Token.SIMPLE_KEYWORD);
        assertEquals("Token(SIMPLE_KEYWORD)", simple.toString());

        Token composite = new Token(Token.COMPOSITE_KEYWORD);
        assertEquals("Token(COMPOSITE_KEYWORD)", composite.toString());

        Token option = new Token(Token.OPTION);
        assertEquals("Token(OPTION)", option.toString());
    }

    @Test
    public void testToString_KnownTypesWithValue() {
        Token t = new Token(Token.LITERAL, "abc");
        assertEquals("Token(LITERAL, \"abc\")", t.toString());

        t = new Token(Token.FORMAT_MODIFIER, "123");
        assertEquals("Token(FormatModifier, \"123\")", t.toString());

        t = new Token(Token.SIMPLE_KEYWORD, "kw");
        assertEquals("Token(SIMPLE_KEYWORD, \"kw\")", t.toString());

        t = new Token(Token.COMPOSITE_KEYWORD, "comp");
        assertEquals("Token(COMPOSITE_KEYWORD, \"comp\")", t.toString());

        t = new Token(Token.OPTION, "opt");
        assertEquals("Token(OPTION, \"opt\")", t.toString());
    }

    @Test
    public void testToString_UnknownType() {
        // Use a type that is not covered by the switch (e.g., MINUS)
        Token unknown = new Token(Token.MINUS, "minus");
        assertEquals("Token(UNKNOWN, \"minus\")", unknown.toString());

        // Also test without a value
        unknown = new Token(Token.DOT);
        assertEquals("Token(UNKNOWN)", unknown.toString());
    }

    // ----------------------------------------------------------------------
    // equals() and hashCode() tests
    // ----------------------------------------------------------------------

    @Test
    public void testEquals_ReflexiveAndSymmetric() {
        Token a = new Token(Token.LITERAL, "x");
        Token b = new Token(Token.LITERAL, "x");

        // Reflexive
        assertTrue(a.equals(a));

        // Symmetric
        assertTrue(a.equals(b));
        assertTrue(b.equals(a));

        // Consistent hashCode
        assertEquals(a.hashCode(), b.hashCode());
    }

    @Test
    public void testEquals_DifferentTypeOrValue() {
        Token t1 = new Token(Token.LITERAL, "v1");
        Token t2 = new Token(Token.SIMPLE_KEYWORD, "v1"); // different type
        Token t3 = new Token(Token.LITERAL, "v2");        // same type, different value
        Token t4 = new Token(Token.LITERAL);             // same type, null value

        assertFalse(t1.equals(t2));
        assertFalse(t1.equals(t3));
        assertFalse(t1.equals(t4));

        // Comparison with null and other class
        assertFalse(t1.equals(null));
        assertFalse(t1.equals("some string"));
    }

    @Test
    public void testEquals_BothValuesNull() {
        Token t1 = new Token(Token.DOT);
        Token t2 = new Token(Token.DOT);
        assertTrue(t1.equals(t2));
        assertEquals(t1.hashCode(), t2.hashCode());
    }

    @Test
    public void testHashCode_Consistency() {
        Token t = new Token(Token.COMPOSITE_KEYWORD, "abc");
        int first = t.hashCode();
        int second = t.hashCode();
        assertEquals(first, second);
    }

    // ----------------------------------------------------------------------
    // Static token constants sanity checks
    // ----------------------------------------------------------------------

    @Test
    public void testStaticTokens() {
        assertEquals(Token.EOF, Token.EOF_TOKEN.getType());
        assertEquals("EOF", Token.EOF_TOKEN.getValue());

        assertEquals(Token.RIGHT_PARENTHESIS, Token.RIGHT_PARENTHESIS_TOKEN.getType());
        assertNull(Token.RIGHT_PARENTHESIS_TOKEN.getValue());

        assertEquals(Token.COMPOSITE_KEYWORD, Token.BARE_COMPOSITE_KEYWORD_TOKEN.getType());
        assertEquals("BARE", Token.BARE_COMPOSITE_KEYWORD_TOKEN.getValue());

        assertEquals(Token.PERCENT, Token.PERCENT_TOKEN.getType());
        assertNull(Token.PERCENT_TOKEN.getValue());
    }
}
