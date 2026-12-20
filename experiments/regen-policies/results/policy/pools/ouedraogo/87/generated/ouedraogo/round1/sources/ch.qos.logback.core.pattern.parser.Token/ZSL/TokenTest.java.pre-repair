package ch.qos.logback.core.pattern.parser;

import ch.qos.logback.core.pattern.parser.Token;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

public class TokenTest {

    // -------------------------------------------------------------------------
    // Constructors and getters
    // -------------------------------------------------------------------------
    @Test
    public void constructorWithOnlyTypeSetsFieldsCorrectly() {
        Token t = new Token(Token.PERCENT);
        assertEquals(Token.PERCENT, t.getType());
        assertNull(t.getValue());
        assertNull(t.getOptionsList());
    }

    @Test
    public void constructorWithTypeAndValueSetsFieldsCorrectly() {
        Token t = new Token(Token.SIMPLE_KEYWORD, "hello");
        assertEquals(Token.SIMPLE_KEYWORD, t.getType());
        assertEquals("hello", t.getValue());
        assertNull(t.getOptionsList());
    }

    @Test
    public void constructorWithTypeAndOptionsListSetsFieldsCorrectly() {
        List<String> opts = Arrays.asList("opt1", "opt2");
        Token t = new Token(Token.OPTION, opts);
        assertEquals(Token.OPTION, t.getType());
        assertNull(t.getValue());
        assertEquals(opts, t.getOptionsList());
    }

    @Test
    public void constructorWithAllParametersSetsAllFields() {
        List<String> opts = Collections.singletonList("only");
        Token t = new Token(Token.FORMAT_MODIFIER, "format", opts);
        assertEquals(Token.FORMAT_MODIFIER, t.getType());
        assertEquals("format", t.getValue());
        assertEquals(opts, t.getOptionsList());
    }

    // -------------------------------------------------------------------------
    // toString()
    // -------------------------------------------------------------------------
    @Test
    public void toStringHandlesPercentWithoutValue() {
        Token t = new Token(Token.PERCENT);
        assertEquals("Token(%)", t.toString());
    }

    @Test
    public void toStringHandlesPercentWithValue() {
        Token t = new Token(Token.PERCENT, "ignore");
        assertEquals("Token(%, \"ignore\")", t.toString());
    }

    @Test
    public void toStringHandlesFormatModifier() {
        Token t = new Token(Token.FORMAT_MODIFIER, "12");
        assertEquals("Token(FormatModifier, \"12\")", t.toString());
    }

    @Test
    public void toStringHandlesLiteral() {
        Token t = new Token(Token.LITERAL, "abc");
        assertEquals("Token(LITERAL, \"abc\")", t.toString());
    }

    @Test
    public void toStringHandlesOption() {
        Token t = new Token(Token.OPTION);
        assertEquals("Token(OPTION)", t.toString());
    }

    @Test
    public void toStringHandlesSimpleKeyword() {
        Token t = new Token(Token.SIMPLE_KEYWORD, "kw");
        assertEquals("Token(SIMPLE_KEYWORD, \"kw\")", t.toString());
    }

    @Test
    public void toStringHandlesCompositeKeyword() {
        Token t = new Token(Token.COMPOSITE_KEYWORD, "comp");
        assertEquals("Token(COMPOSITE_KEYWORD, \"comp\")", t.toString());
    }

    @Test
    public void toStringHandlesRightParenthesis() {
        Token t = new Token(Token.RIGHT_PARENTHESIS);
        assertEquals("Token(RIGHT_PARENTHESIS)", t.toString());
    }

    @Test
    public void toStringHandlesUnknownType() {
        // Use a type that is not covered by the switch, e.g., Token.EOF
        Token t = new Token(Token.EOF);
        assertEquals("Token(UNKNOWN)", t.toString());
    }

    // -------------------------------------------------------------------------
    // equals() and hashCode()
    // -------------------------------------------------------------------------
    @Test
    public void equalsIsReflexive() {
        Token t = new Token(Token.LITERAL, "x");
        assertTrue(t.equals(t));
    }

    @Test
    public void equalsHandlesNull() {
        Token t = new Token(Token.LITERAL, "x");
        assertFalse(t.equals(null));
    }

    @Test
    public void equalsHandlesDifferentClass() {
        Token t = new Token(Token.LITERAL, "x");
        assertFalse(t.equals("some string"));
    }

    @Test
    public void equalsTrueWhenTypeAndValueMatch() {
        Token a = new Token(Token.SIMPLE_KEYWORD, "kw");
        Token b = new Token(Token.SIMPLE_KEYWORD, "kw");
        assertTrue(a.equals(b));
        assertTrue(b.equals(a));
        assertEquals(a.hashCode(), b.hashCode());
    }

    @Test
    public void equalsFalseWhenTypeDiffers() {
        Token a = new Token(Token.SIMPLE_KEYWORD, "kw");
        Token b = new Token(Token.COMPOSITE_KEYWORD, "kw");
        assertFalse(a.equals(b));
    }

    @Test
    public void equalsFalseWhenValueDiffers() {
        Token a = new Token(Token.SIMPLE_KEYWORD, "kw1");
        Token b = new Token(Token.SIMPLE_KEYWORD, "kw2");
        assertFalse(a.equals(b));
    }

    @Test
    public void equalsTrueWhenBothValuesAreNullAndTypesMatch() {
        Token a = new Token(Token.PERCENT);
        Token b = new Token(Token.PERCENT);
        assertTrue(a.equals(b));
        assertEquals(a.hashCode(), b.hashCode());
    }

    @Test
    public void equalsFalseWhenOneValueIsNullAndOtherIsNot() {
        Token a = new Token(Token.PERCENT);
        Token b = new Token(Token.PERCENT, "nonNull");
        assertFalse(a.equals(b));
    }

    @Test
    public void hashCodeConsistentWithEquals() {
        Token a = new Token(Token.LITERAL, "same");
        Token b = new Token(Token.LITERAL, "same");
        assertEquals(a.hashCode(), b.hashCode());

        Token c = new Token(Token.LITERAL, "different");
        // Not required to be different, but highly likely; we assert inequality to catch bugs.
        assertNotEquals(a.hashCode(), c.hashCode());
    }

    // -------------------------------------------------------------------------
    // Static token instances
    // -------------------------------------------------------------------------
    @Test
    public void staticEofTokenHasCorrectProperties() {
        Token eof = Token.EOF_TOKEN;
        assertEquals(Token.EOF, eof.getType());
        assertEquals("EOF", eof.getValue());
        assertNull(eof.getOptionsList());
    }

    @Test
    public void staticRightParenthesisTokenHasCorrectProperties() {
        Token rp = Token.RIGHT_PARENTHESIS_TOKEN;
        assertEquals(Token.RIGHT_PARENTHESIS, rp.getType());
        assertNull(rp.getValue());
    }

    @Test
    public void staticBareCompositeKeywordTokenHasCorrectProperties() {
        Token bare = Token.BARE_COMPOSITE_KEYWORD_TOKEN;
        assertEquals(Token.COMPOSITE_KEYWORD, bare.getType());
        assertEquals("BARE", bare.getValue());
    }

    @Test
    public void staticPercentTokenHasCorrectProperties() {
        Token pct = Token.PERCENT_TOKEN;
        assertEquals(Token.PERCENT, pct.getType());
        assertNull(pct.getValue());
    }

    // -------------------------------------------------------------------------
    // Additional sanity checks for optionsList immutability (reference equality)
    // -------------------------------------------------------------------------
    @Test
    public void optionsListReferenceIsPreserved() {
        List<String> opts = Arrays.asList("a", "b");
        Token t = new Token(Token.OPTION, opts);
        assertSame(opts, t.getOptionsList());
    }

    @Test
    public void tokenToStringDoesNotThrowWhenOptionsListIsPresent() {
        List<String> opts = Collections.singletonList("opt");
        Token t = new Token(Token.FORMAT_MODIFIER, "val", opts);
        // toString should ignore optionsList; just verify it runs without exception
        assertEquals("Token(FormatModifier, \"val\")", t.toString());
    }
}
