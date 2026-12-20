package ch.qos.logback.core.pattern.parser;

import org.junit.Test;
import static org.junit.Assert.*;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

/**
 * Comprehensive JUnit‑4 test suite for {@link Token}.
 *
 * The test class follows the requested steps:
 * <ol>
 *   <li>List of public methods (including constructors) is documented in the Javadoc of this class.</li>
 *   <li>Basic functional tests for each method are provided.</li>
 *   <li>Edge‑case and special‑scenario tests are added (null values, unknown types, options list handling, equals/hashCode contract, etc.).</li>
 * </ol>
 */
public class TokenTest {

    /**
     * Public API of {@link Token}.
     *
     * <pre>
     * Constructors:
     *   Token(int type)
     *   Token(int type, String value)
     *   Token(int type, List<String> optionsList)
     *   Token(int type, String value, List<String> optionsList)
     *
     * Methods:
     *   int getType()
     *   String getValue()
     *   List<String> getOptionsList()
     *   String toString()
     *   int hashCode()
     *   boolean equals(Object o)
     * </pre>
     */

    // -----------------------------------------------------------------------
    // Basic functional tests
    // -----------------------------------------------------------------------

    @Test
    public void testConstructorAndGetters_TypeOnly() {
        Token token = new Token(Token.PERCENT);
        assertEquals(Token.PERCENT, token.getType());
        assertNull(token.getValue());
        assertNull(token.getOptionsList());
    }

    @Test
    public void testConstructorAndGetters_TypeAndValue() {
        Token token = new Token(Token.LITERAL, "some literal");
        assertEquals(Token.LITERAL, token.getType());
        assertEquals("some literal", token.getValue());
        assertNull(token.getOptionsList());
    }

    @Test
    public void testConstructorAndGetters_TypeAndOptions() {
        List<String> opts = Arrays.asList("opt1", "opt2");
        Token token = new Token(Token.OPTION, opts);
        assertEquals(Token.OPTION, token.getType());
        assertNull(token.getValue());
        assertEquals(opts, token.getOptionsList());
    }

    @Test
    public void testConstructorAndGetters_AllFields() {
        List<String> opts = Collections.singletonList("only");
        Token token = new Token(Token.SIMPLE_KEYWORD, "kw", opts);
        assertEquals(Token.SIMPLE_KEYWORD, token.getType());
        assertEquals("kw", token.getValue());
        assertEquals(opts, token.getOptionsList());
    }

    @Test
    public void testToStringWithoutValue() {
        Token percent = new Token(Token.PERCENT);
        assertEquals("Token(%)", percent.toString());

        Token rightParen = new Token(Token.RIGHT_PARENTHESIS);
        assertEquals("Token(RIGHT_PARENTHESIS)", rightParen.toString());

        Token unknown = new Token(999);
        assertEquals("Token(UNKNOWN)", unknown.toString());
    }

    @Test
    public void testToStringWithValue() {
        Token literal = new Token(Token.LITERAL, "abc");
        assertEquals("Token(LITERAL, \"abc\")", literal.toString());

        Token composite = new Token(Token.COMPOSITE_KEYWORD, "COMPOSITE");
        assertEquals("Token(COMPOSITE_KEYWORD, \"COMPOSITE\")", composite.toString());

        Token format = new Token(Token.FORMAT_MODIFIER, "-5");
        assertEquals("Token(FormatModifier, \"-5\")", format.toString());
    }

    @Test
    public void testEqualsAndHashCode_SameInstance() {
        Token t = new Token(Token.PERCENT);
        assertTrue(t.equals(t));
        assertEquals(t.hashCode(), t.hashCode());
    }

    @Test
    public void testEqualsAndHashCode_EqualObjects() {
        Token a = new Token(Token.LITERAL, "value");
        Token b = new Token(Token.LITERAL, "value");
        assertTrue(a.equals(b));
        assertTrue(b.equals(a));
        assertEquals(a.hashCode(), b.hashCode());
    }

    @Test
    public void testEquals_DifferentType() {
        Token a = new Token(Token.LITERAL, "value");
        Token b = new Token(Token.SIMPLE_KEYWORD, "value");
        assertFalse(a.equals(b));
    }

    @Test
    public void testEquals_DifferentValue() {
        Token a = new Token(Token.LITERAL, "value1");
        Token b = new Token(Token.LITERAL, "value2");
        assertFalse(a.equals(b));
    }

    @Test
    public void testEquals_NullValueEquality() {
        Token a = new Token(Token.PERCENT);
        Token b = new Token(Token.PERCENT);
        assertTrue(a.equals(b));
    }

    @Test
    public void testEquals_NullVsNonNullValue() {
        Token a = new Token(Token.PERCENT);
        Token b = new Token(Token.PERCENT, "notNull");
        assertFalse(a.equals(b));
    }

    @Test
    public void testEquals_IgnoresOptionsList() {
        List<String> opts1 = Arrays.asList("opt1");
        List<String> opts2 = Arrays.asList("opt2", "opt3");
        Token a = new Token(Token.OPTION, "val", opts1);
        Token b = new Token(Token.OPTION, "val", opts2);
        // equals only checks type and value, not optionsList
        assertTrue(a.equals(b));
        assertEquals(a.hashCode(), b.hashCode());
    }

    @Test
    public void testEquals_WithDifferentClass() {
        Token token = new Token(Token.PERCENT);
        assertFalse(token.equals("a string"));
        assertFalse(token.equals(null));
    }

    // -----------------------------------------------------------------------
    // Edge‑case tests
    // -----------------------------------------------------------------------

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

    @Test
    public void testToString_UnknownTypeWithValue() {
        Token t = new Token(12345, "mystery");
        assertEquals("Token(UNKNOWN, \"mystery\")", t.toString());
    }

    @Test
    public void testHashCode_ConsistencyAcrossCalls() {
        Token t = new Token(Token.SIMPLE_KEYWORD, "kw");
        int first = t.hashCode();
        int second = t.hashCode();
        assertEquals(first, second);
    }

    @Test
    public void testConstructor_NullOptionsListHandledGracefully() {
        Token t = new Token(Token.OPTION, (List<String>) null);
        assertNull(t.getOptionsList());
        // equals should still work with null options
        Token same = new Token(Token.OPTION, (List<String>) null);
        assertTrue(t.equals(same));
    }

    @Test
    public void testConstructor_NullValueAndOptions() {
        Token t = new Token(Token.COMPOSITE_KEYWORD, null, null);
        assertEquals(Token.COMPOSITE_KEYWORD, t.getType());
        assertNull(t.getValue());
        assertNull(t.getOptionsList());
        assertEquals("Token(COMPOSITE_KEYWORD)", t.toString());
    }

    @Test
    public void testEquals_SymmetricAndTransitive() {
        Token a = new Token(Token.LITERAL, "x");
        Token b = new Token(Token.LITERAL, "x");
        Token c = new Token(Token.LITERAL, "x");

        // symmetric
        assertTrue(a.equals(b));
        assertTrue(b.equals(a));

        // transitive
        assertTrue(a.equals(b));
        assertTrue(b.equals(c));
        assertTrue(a.equals(c));
    }

    @Test
    public void testEquals_ReflexiveWithNullValue() {
        Token a = new Token(Token.PERCENT);
        Token b = new Token(Token.PERCENT);
        assertTrue(a.equals(b));
        assertTrue(b.equals(a));
    }

    @Test
    public void testEquals_DifferentTypesSameValue() {
        Token a = new Token(Token.LITERAL, "same");
        Token b = new Token(Token.SIMPLE_KEYWORD, "same");
        assertFalse(a.equals(b));
    }

    @Test
    public void testToString_AllKnownTypesWithoutValue() {
        int[] knownTypes = {
            Token.PERCENT,
            Token.FORMAT_MODIFIER,
            Token.LITERAL,
            Token.OPTION,
            Token.SIMPLE_KEYWORD,
            Token.COMPOSITE_KEYWORD,
            Token.RIGHT_PARENTHESIS
        };
        String[] expected = {
            "Token(%)",
            "Token(FormatModifier)",
            "Token(LITERAL)",
            "Token(OPTION)",
            "Token(SIMPLE_KEYWORD)",
            "Token(COMPOSITE_KEYWORD)",
            "Token(RIGHT_PARENTHESIS)"
        };
        for (int i = 0; i < knownTypes.length; i++) {
            Token t = new Token(knownTypes[i]);
            assertEquals(expected[i], t.toString());
        }
    }

    @Test
    public void testToString_AllKnownTypesWithValue() {
        int[] knownTypes = {
            Token.PERCENT,
            Token.FORMAT_MODIFIER,
            Token.LITERAL,
            Token.OPTION,
            Token.SIMPLE_KEYWORD,
            Token.COMPOSITE_KEYWORD,
            Token.RIGHT_PARENTHESIS
        };
        String[] expected = {
            "Token(%, \"%\")",
            "Token(FormatModifier, \"fmt\")",
            "Token(LITERAL, \"lit\")",
            "Token(OPTION, \"opt\")",
            "Token(SIMPLE_KEYWORD, \"sk\")",
            "Token(COMPOSITE_KEYWORD, \"ck\")",
            "Token(RIGHT_PARENTHESIS, \")\")"
        };
        String[] sampleValues = {"%", "fmt", "lit", "opt", "sk", "ck", ")"};

        for (int i = 0; i < knownTypes.length; i++) {
            Token t = new Token(knownTypes[i], sampleValues[i]);
            assertEquals(expected[i], t.toString());
        }
    }

    // -----------------------------------------------------------------------
    // No exception‑throwing behaviour in Token, but we verify that
    // creating objects with null arguments never results in NPEs.
    // -----------------------------------------------------------------------

    @Test
    public void testNoExceptionWhenAllArgumentsNull() {
        // value null, optionsList null – constructor should accept it.
        Token t = new Token(Token.LITERAL, null, null);
        assertEquals(Token.LITERAL, t.getType());
        assertNull(t.getValue());
        assertNull(t.getOptionsList());
    }
}
