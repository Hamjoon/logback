package ch.qos.logback.core.pattern.parser;

import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;

/**
 * Comprehensive JUnit4 test suite for {@link Token}.
 *
 * The tests cover:
 * <ul>
 *   <li>All public constructors</li>
 *   <li>Getter methods</li>
 *   <li>{@code toString()} for every recognised token type and an unknown type</li>
 *   <li>{@code equals(Object)} contract (reflexive, symmetric, transitive, null handling, type safety)</li>
 *   <li>{@code hashCode()} consistency with {@code equals}</li>
 *   <li>Edge‑case scenarios such as {@code null} values and empty option lists</li>
 * </ul>
 */
public class TokenTest {

    /* ---------------------------------------------------------------------- */
    /* Helper methods                                                          */
    /* ---------------------------------------------------------------------- */

    /**
     * Creates a token of the given {@code type} with a non‑null value.
     */
    private Token tokenWithValue(int type, String value) {
        return new Token(type, value);
    }

    /**
     * Creates a token of the given {@code type} with a non‑null options list.
     */
    private Token tokenWithOptions(int type, List<String> options) {
        return new Token(type, options);
    }

    /* ---------------------------------------------------------------------- */
    /* Constructor tests                                                       */
    /* ---------------------------------------------------------------------- */

    @Test
    public void constructor_oneArg_setsTypeOnly() {
        Token t = new Token(Token.PERCENT);
        assertEquals(Token.PERCENT, t.getType());
        assertNull(t.getValue());
        assertNull(t.getOptionsList());
    }

    @Test
    public void constructor_twoArgs_typeAndValue() {
        Token t = new Token(Token.LITERAL, "hello");
        assertEquals(Token.LITERAL, t.getType());
        assertEquals("hello", t.getValue());
        assertNull(t.getOptionsList());
    }

    @Test
    public void constructor_twoArgs_typeAndOptions() {
        List<String> opts = Arrays.asList("opt1", "opt2");
        Token t = new Token(Token.OPTION, opts);
        assertEquals(Token.OPTION, t.getType());
        assertNull(t.getValue());
        assertEquals(opts, t.getOptionsList());
    }

    @Test
    public void constructor_threeArgs_allFields() {
        List<String> opts = Collections.singletonList("only");
        Token t = new Token(Token.SIMPLE_KEYWORD, "kw", opts);
        assertEquals(Token.SIMPLE_KEYWORD, t.getType());
        assertEquals("kw", t.getValue());
        assertEquals(opts, t.getOptionsList());
    }

    @Test
    public void constructors_acceptNullValuesGracefully() {
        Token t1 = new Token(Token.FORMAT_MODIFIER, (String) null);
        Token t2 = new Token(Token.FORMAT_MODIFIER, (List<String>) null);
        Token t3 = new Token(Token.FORMAT_MODIFIER, null, null);
        assertNull(t1.getValue());
        assertNull(t2.getOptionsList());
        assertNull(t3.getValue());
        assertNull(t3.getOptionsList());
    }

    /* ---------------------------------------------------------------------- */
    /* Getter tests                                                            */
    /* ---------------------------------------------------------------------- */

    @Test
    public void getType_returnsCorrectType() {
        Token t = new Token(Token.CURLY_LEFT);
        assertEquals(Token.CURLY_LEFT, t.getType());
    }

    @Test
    public void getValue_returnsSuppliedValueOrNull() {
        Token withVal = tokenWithValue(Token.LITERAL, "val");
        Token withoutVal = new Token(Token.LITERAL);
        assertEquals("val", withVal.getValue());
        assertNull(withoutVal.getValue());
    }

    @Test
    public void getOptionsList_returnsSuppliedListOrNull() {
        List<String> opts = Arrays.asList("a", "b");
        Token withOpts = tokenWithOptions(Token.OPTION, opts);
        Token withoutOpts = new Token(Token.OPTION);
        assertEquals(opts, withOpts.getOptionsList());
        assertNull(withoutOpts.getOptionsList());
    }

    /* ---------------------------------------------------------------------- */
    /* toString() tests                                                        */
    /* ---------------------------------------------------------------------- */

    @Test
    public void toString_percentWithoutValue() {
        Token t = new Token(Token.PERCENT);
        assertEquals("Token(%)", t.toString());
    }

    @Test
    public void toString_literalWithValue() {
        Token t = tokenWithValue(Token.LITERAL, "text");
        assertEquals("Token(LITERAL, \"text\")", t.toString());
    }

    @Test
    public void toString_optionWithoutValue() {
        Token t = new Token(Token.OPTION);
        assertEquals("Token(OPTION)", t.toString());
    }

    @Test
    public void toString_simpleKeywordWithValue() {
        Token t = tokenWithValue(Token.SIMPLE_KEYWORD, "kw");
        assertEquals("Token(SIMPLE_KEYWORD, \"kw\")", t.toString());
    }

    @Test
    public void toString_compositeKeywordWithoutValue() {
        Token t = new Token(Token.COMPOSITE_KEYWORD);
        assertEquals("Token(COMPOSITE_KEYWORD)", t.toString());
    }

    @Test
    public void toString_rightParenthesisWithoutValue() {
        Token t = new Token(Token.RIGHT_PARENTHESIS);
        assertEquals("Token(RIGHT_PARENTHESIS)", t.toString());
    }

    @Test
    public void toString_unknownTypeFallsBackToUNKNOWN() {
        // Use a type that is not covered by the switch (e.g., MINUS)
        Token t = new Token(Token.MINUS);
        assertEquals("Token(UNKNOWN)", t.toString());
    }

    @Test
    public void toString_nullValueProducesNoQuotes() {
        Token t = new Token(Token.FORMAT_MODIFIER);
        assertEquals("Token(FormatModifier)", t.toString());
    }

    /* ---------------------------------------------------------------------- */
    /* equals() tests                                                          */
    /* ---------------------------------------------------------------------- */

    @Test
    public void equals_reflexive() {
        Token t = tokenWithValue(Token.LITERAL, "x");
        assertTrue(t.equals(t));
    }

    @Test
    public void equals_symmetry() {
        Token a = tokenWithValue(Token.LITERAL, "x");
        Token b = tokenWithValue(Token.LITERAL, "x");
        assertTrue(a.equals(b));
        assertTrue(b.equals(a));
    }

    @Test
    public void equals_transitive() {
        Token a = tokenWithValue(Token.LITERAL, "x");
        Token b = tokenWithValue(Token.LITERAL, "x");
        Token c = tokenWithValue(Token.LITERAL, "x");
        assertTrue(a.equals(b));
        assertTrue(b.equals(c));
        assertTrue(a.equals(c));
    }

    @Test
    public void equals_nullReturnsFalse() {
        Token t = tokenWithValue(Token.LITERAL, "x");
        assertFalse(t.equals(null));
    }

    @Test
    public void equals_differentClassReturnsFalse() {
        Token t = tokenWithValue(Token.LITERAL, "x");
        assertFalse(t.equals("some string"));
    }

    @Test
    public void equals_differentTypeReturnsFalse() {
        Token a = tokenWithValue(Token.LITERAL, "x");
        Token b = tokenWithValue(Token.OPTION, "x");
        assertFalse(a.equals(b));
    }

    @Test
    public void equals_differentValueReturnsFalse() {
        Token a = tokenWithValue(Token.LITERAL, "x");
        Token b = tokenWithValue(Token.LITERAL, "y");
        assertFalse(a.equals(b));
    }

    @Test
    public void equals_bothValuesNullAndSameTypeReturnsTrue() {
        Token a = new Token(Token.LITERAL);
        Token b = new Token(Token.LITERAL);
        assertTrue(a.equals(b));
    }

    @Test
    public void equals_oneValueNullOtherNotNullReturnsFalse() {
        Token a = new Token(Token.LITERAL);
        Token b = tokenWithValue(Token.LITERAL, "z");
        assertFalse(a.equals(b));
        assertFalse(b.equals(a));
    }

    /* ---------------------------------------------------------------------- */
    /* hashCode() tests                                                        */
    /* ---------------------------------------------------------------------- */

    @Test
    public void hashCode_consistencyWithEquals_sameObjects() {
        Token a = tokenWithValue(Token.LITERAL, "same");
        Token b = tokenWithValue(Token.LITERAL, "same");
        assertEquals(a, b);
        assertEquals(a.hashCode(), b.hashCode());
    }

    @Test
    public void hashCode_differentValuesProduceDifferentHashes() {
        Token a = tokenWithValue(Token.LITERAL, "a");
        Token b = tokenWithValue(Token.LITERAL, "b");
        // Not a strict requirement, but highly likely
        assertNotEquals(a.hashCode(), b.hashCode());
    }

    @Test
    public void hashCode_nullValueHandledGracefully() {
        Token a = new Token(Token.LITERAL);
        // Should not throw NPE
        int hash = a.hashCode();
        // Consistency check
        assertEquals(a.hashCode(), hash);
    }

    /* ---------------------------------------------------------------------- */
    /* Additional edge‑case tests                                               */
    /* ---------------------------------------------------------------------- */

    @Test
    public void optionsList_canBeEmpty() {
        Token t = tokenWithOptions(Token.OPTION, Collections.emptyList());
        assertNotNull(t.getOptionsList());
        assertTrue(t.getOptionsList().isEmpty());
        // toString does not involve options list, just ensure no NPE
        assertEquals("Token(OPTION)", t.toString());
    }

    @Test
    public void optionsList_canContainNullElements() {
        List<String> opts = Arrays.asList("valid", null, "again");
        Token t = tokenWithOptions(Token.OPTION, opts);
        assertEquals(opts, t.getOptionsList());
    }

    @Test
    public void equalityIgnoresOptionsList() {
        // According to the implementation, optionsList is not part of equals/hashCode
        List<String> opts1 = Collections.singletonList("opt");
        List<String> opts2 = Collections.singletonList("different");
        Token a = new Token(Token.OPTION, "val", opts1);
        Token b = new Token(Token.OPTION, "val", opts2);
        assertEquals(a, b);
        assertEquals(a.hashCode(), b.hashCode());
    }

    @Test
    public void staticEOFTokenBehaviour() {
        Token eof = Token.EOF_TOKEN;
        assertEquals(Token.EOF, eof.getType());
        assertEquals("EOF", eof.getValue());
        assertEquals("Token(UNKNOWN, \"EOF\")", eof.toString()); // type not in switch -> UNKNOWN
    }

    @Test
    public void staticRightParenthesisTokenBehaviour() {
        Token rp = Token.RIGHT_PARENTHESIS_TOKEN;
        assertEquals(Token.RIGHT_PARENTHESIS, rp.getType());
        assertNull(rp.getValue());
        assertEquals("Token(RIGHT_PARENTHESIS)", rp.toString());
    }
}
