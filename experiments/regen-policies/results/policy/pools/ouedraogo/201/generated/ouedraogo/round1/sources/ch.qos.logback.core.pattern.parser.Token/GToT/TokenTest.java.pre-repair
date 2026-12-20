package ch.qos.logback.core.pattern.parser;

import org.junit.Test;
import static org.junit.Assert.*;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

/**
 * Comprehensive JUnit‑4 test suite for {@link Token}.
 *
 * The test class is organised in three logical sections that mirror the
 * step‑by‑step requirements described in the task:
 *
 * 1. **Method extraction** – a comment block enumerates all public methods
 *    (including constructors) together with their signatures.
 *
 * 2. **Basic functionality tests** – one straightforward test per method
 *    that verifies the nominal behaviour.
 *
 * 3. **Edge‑case & exception tests** – tests that target special or
 *    borderline inputs (null values, unknown token types, options list
 *    handling, equality contracts, etc.).
 *
 * No external mocking frameworks are used; every object is created via
 * the public constructors defined in {@link Token}.
 */
public class TokenTest {

    /* -------------------------------------------------------------
     * 1. PUBLIC API OF Token (extracted)
     * -------------------------------------------------------------
     *
     * Constructors
     * -------------
     * Token(int type)
     * Token(int type, String value)
     * Token(int type, List<String> optionsList)
     * Token(int type, String value, List<String> optionsList)
     *
     * Instance methods
     * ----------------
     * int getType()
     * String getValue()
     * List<String> getOptionsList()
     * String toString()
     * int hashCode()
     * boolean equals(Object o)
     *
     * Static fields (used in tests)
     * -----------------------------
     * Token EOF_TOKEN
     * Token RIGHT_PARENTHESIS_TOKEN
     * Token BARE_COMPOSITE_KEYWORD_TOKEN
     * Token PERCENT_TOKEN
     */

    /* -------------------------------------------------------------
     * 2. BASIC FUNCTIONALITY TESTS
     * ------------------------------------------------------------- */

    @Test
    public void testConstructor_typeOnly() {
        Token t = new Token(Token.PERCENT);
        assertEquals(Token.PERCENT, t.getType());
        assertNull(t.getValue());
        assertNull(t.getOptionsList());
    }

    @Test
    public void testConstructor_typeAndValue() {
        Token t = new Token(Token.LITERAL, "hello");
        assertEquals(Token.LITERAL, t.getType());
        assertEquals("hello", t.getValue());
        assertNull(t.getOptionsList());
    }

    @Test
    public void testConstructor_typeAndOptions() {
        List<String> opts = Arrays.asList("opt1", "opt2");
        Token t = new Token(Token.OPTION, opts);
        assertEquals(Token.OPTION, t.getType());
        assertNull(t.getValue());
        assertEquals(opts, t.getOptionsList());
    }

    @Test
    public void testConstructor_allFields() {
        List<String> opts = Collections.singletonList("only");
        Token t = new Token(Token.SIMPLE_KEYWORD, "kw", opts);
        assertEquals(Token.SIMPLE_KEYWORD, t.getType());
        assertEquals("kw", t.getValue());
        assertEquals(opts, t.getOptionsList());
    }

    @Test
    public void testGetters() {
        List<String> opts = Collections.emptyList();
        Token t = new Token(Token.COMPOSITE_KEYWORD, "comp", opts);
        assertEquals(Token.COMPOSITE_KEYWORD, t.getType());
        assertEquals("comp", t.getValue());
        assertEquals(opts, t.getOptionsList());
    }

    @Test
    public void testToString_knownTypesWithoutValue() {
        Token percent = new Token(Token.PERCENT);
        assertEquals("Token(%)", percent.toString());

        Token format = new Token(Token.FORMAT_MODIFIER);
        assertEquals("Token(FormatModifier)", format.toString());

        Token literal = new Token(Token.LITERAL);
        assertEquals("Token(LITERAL)", literal.toString());

        Token option = new Token(Token.OPTION);
        assertEquals("Token(OPTION)", option.toString());

        Token simpleKw = new Token(Token.SIMPLE_KEYWORD);
        assertEquals("Token(SIMPLE_KEYWORD)", simpleKw.toString());

        Token compositeKw = new Token(Token.COMPOSITE_KEYWORD);
        assertEquals("Token(COMPOSITE_KEYWORD)", compositeKw.toString());

        Token rightParen = new Token(Token.RIGHT_PARENTHESIS);
        assertEquals("Token(RIGHT_PARENTHESIS)", rightParen.toString());
    }

    @Test
    public void testToString_knownTypesWithValue() {
        Token t = new Token(Token.LITERAL, "abc");
        assertEquals("Token(LITERAL, \"abc\")", t.toString());

        Token t2 = new Token(Token.SIMPLE_KEYWORD, "kw");
        assertEquals("Token(SIMPLE_KEYWORD, \"kw\")", t2.toString());
    }

    @Test
    public void testToString_unknownType() {
        int unknown = 9999;
        Token t = new Token(unknown);
        assertEquals("Token(UNKNOWN)", t.toString());

        Token t2 = new Token(unknown, "val");
        assertEquals("Token(UNKNOWN, \"val\")", t2.toString());
    }

    @Test
    public void testHashCodeConsistencyWithEquals() {
        Token a = new Token(Token.LITERAL, "x");
        Token b = new Token(Token.LITERAL, "x");
        Token c = new Token(Token.LITERAL, "y");
        Token d = new Token(Token.OPTION, "x");

        assertTrue(a.equals(b));
        assertEquals(a.hashCode(), b.hashCode());

        assertFalse(a.equals(c));
        assertFalse(a.equals(d));
    }

    @Test
    public void testEqualsContract() {
        Token t1 = new Token(Token.PERCENT);
        Token t2 = new Token(Token.PERCENT);
        Token t3 = new Token(Token.PERCENT, "different");

        // Reflexive
        assertTrue(t1.equals(t1));

        // Symmetric
        assertTrue(t1.equals(t2));
        assertTrue(t2.equals(t1));

        // Transitive
        Token t2Copy = new Token(Token.PERCENT);
        assertTrue(t1.equals(t2));
        assertTrue(t2.equals(t2Copy));
        assertTrue(t1.equals(t2Copy));

        // Consistency
        assertTrue(t1.equals(t2));
        assertTrue(t1.equals(t2));

        // Null comparison
        assertFalse(t1.equals(null));

        // Different class
        assertFalse(t1.equals("some string"));

        // Different value
        assertFalse(t1.equals(t3));
    }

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

    /* -------------------------------------------------------------
     * 3. EDGE‑CASE & EXCEPTION TESTS
     * ------------------------------------------------------------- */

    @Test
    public void testConstructor_nullValueAndNullOptions() {
        Token t = new Token(Token.LITERAL, null, null);
        assertEquals(Token.LITERAL, t.getType());
        assertNull(t.getValue());
        assertNull(t.getOptionsList());
    }

    @Test
    public void testOptionsListDoesNotAffectEqualityOrHashCode() {
        List<String> opts1 = Arrays.asList("a", "b");
        List<String> opts2 = Collections.singletonList("only");

        Token t1 = new Token(Token.OPTION, "val", opts1);
        Token t2 = new Token(Token.OPTION, "val", opts2);
        Token t3 = new Token(Token.OPTION, "val", null);

        // All three should be equal because only type and value are considered
        assertTrue(t1.equals(t2));
        assertTrue(t2.equals(t3));
        assertEquals(t1.hashCode(), t2.hashCode());
        assertEquals(t2.hashCode(), t3.hashCode());
    }

    @Test
    public void testToStringValueContainingQuotes() {
        Token t = new Token(Token.LITERAL, "He said \"Hello\"");
        // The value is printed inside double quotes, inner quotes stay unchanged
        assertEquals("Token(LITERAL, \"He said \\\"Hello\\\"\")", t.toString());
    }

    @Test
    public void testEqualityWithDifferentOptionsListsButSameValue() {
        Token a = new Token(Token.SIMPLE_KEYWORD, "kw", Arrays.asList("opt1"));
        Token b = new Token(Token.SIMPLE_KEYWORD, "kw", Arrays.asList("opt2", "opt3"));
        assertTrue(a.equals(b));
    }

    @Test
    public void testHashCodeWhenValueIsNull() {
        Token a = new Token(Token.PERCENT);
        Token b = new Token(Token.PERCENT, null);
        assertEquals(a.hashCode(), b.hashCode());
    }

    @Test
    public void testEqualsWhenBothValuesAreNull() {
        Token a = new Token(Token.PERCENT);
        Token b = new Token(Token.PERCENT, (String) null);
        assertTrue(a.equals(b));
    }

    @Test
    public void testToStringWithNegativeAndLargeTypeValues() {
        Token negative = new Token(-1);
        assertEquals("Token(UNKNOWN)", negative.toString());

        Token large = new Token(Integer.MAX_VALUE);
        assertEquals("Token(UNKNOWN)", large.toString());
    }
}
