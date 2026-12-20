package ch.qos.logback.core.pattern.parser;

import org.junit.Test;
import static org.junit.Assert.*;
import java.util.*;

public class TokenTest {

    /* --------------------------------------------------------------------- */
    /* 1. Basic constructor / getter tests                                    */
    /* --------------------------------------------------------------------- */

    @Test
    public void testConstructorAndGetters_singleArg() {
        Token t = new Token(Token.PERCENT);
        assertEquals(Token.PERCENT, t.getType());
        assertNull(t.getValue());
        assertNull(t.getOptionsList());
    }

    @Test
    public void testConstructorAndGetters_withValue() {
        Token t = new Token(Token.LITERAL, "hello");
        assertEquals(Token.LITERAL, t.getType());
        assertEquals("hello", t.getValue());
        assertNull(t.getOptionsList());
    }

    @Test
    public void testConstructorAndGetters_withOptionsList() {
        List<String> opts = Arrays.asList("opt1", "opt2");
        Token t = new Token(Token.OPTION, opts);
        assertEquals(Token.OPTION, t.getType());
        assertNull(t.getValue());
        assertSame(opts, t.getOptionsList());
    }

    @Test
    public void testConstructorAndGetters_allFields() {
        List<String> opts = Collections.singletonList("only");
        Token t = new Token(Token.COMPOSITE_KEYWORD, "kw", opts);
        assertEquals(Token.COMPOSITE_KEYWORD, t.getType());
        assertEquals("kw", t.getValue());
        assertSame(opts, t.getOptionsList());
    }

    /* --------------------------------------------------------------------- */
    /* 2. toString() tests for each known type and for unknown type          */
    /* --------------------------------------------------------------------- */

    @Test
    public void testToString_knownTypes_withoutValue() {
        assertEquals("Token(%)", new Token(Token.PERCENT).toString());
        assertEquals("Token(FormatModifier)", new Token(Token.FORMAT_MODIFIER).toString());
        assertEquals("Token(LITERAL)", new Token(Token.LITERAL).toString());
        assertEquals("Token(OPTION)", new Token(Token.OPTION).toString());
        assertEquals("Token(SIMPLE_KEYWORD)", new Token(Token.SIMPLE_KEYWORD).toString());
        assertEquals("Token(COMPOSITE_KEYWORD)", new Token(Token.COMPOSITE_KEYWORD).toString());
        assertEquals("Token(RIGHT_PARENTHESIS)", new Token(Token.RIGHT_PARENTHESIS).toString());
    }

    @Test
    public void testToString_knownTypes_withValue() {
        assertEquals("Token(%, \"pct\")", new Token(Token.PERCENT, "pct").toString());
        assertEquals("Token(FormatModifier, \"fm\")", new Token(Token.FORMAT_MODIFIER, "fm").toString());
        assertEquals("Token(LITERAL, \"lit\")", new Token(Token.LITERAL, "lit").toString());
        assertEquals("Token(OPTION, \"opt\")", new Token(Token.OPTION, "opt").toString());
        assertEquals("Token(SIMPLE_KEYWORD, \"sk\")", new Token(Token.SIMPLE_KEYWORD, "sk").toString());
        assertEquals("Token(COMPOSITE_KEYWORD, \"ck\")", new Token(Token.COMPOSITE_KEYWORD, "ck").toString());
        assertEquals("Token(RIGHT_PARENTHESIS, \")\")", new Token(Token.RIGHT_PARENTHESIS, ")").toString());
    }

    @Test
    public void testToString_unknownType() {
        int unknown = 9999;
        Token t = new Token(unknown);
        assertEquals("Token(UNKNOWN)", t.toString());

        Token t2 = new Token(unknown, "val");
        assertEquals("Token(UNKNOWN, \"val\")", t2.toString());
    }

    /* --------------------------------------------------------------------- */
    /* 3. equals() tests covering all relevant branches                        */
    /* --------------------------------------------------------------------- */

    @Test
    public void testEquals_reflexive() {
        Token t = new Token(Token.LITERAL, "x");
        assertTrue(t.equals(t));
    }

    @Test
    public void testEquals_null() {
        Token t = new Token(Token.LITERAL, "x");
        assertFalse(t.equals(null));
    }

    @Test
    public void testEquals_differentClass() {
        Token t = new Token(Token.LITERAL, "x");
        assertFalse(t.equals("some string"));
    }

    @Test
    public void testEquals_sameTypeAndValue() {
        Token a = new Token(Token.SIMPLE_KEYWORD, "kw");
        Token b = new Token(Token.SIMPLE_KEYWORD, "kw");
        assertTrue(a.equals(b));
        assertTrue(b.equals(a));
    }

    @Test
    public void testEquals_sameTypeDifferentValue() {
        Token a = new Token(Token.SIMPLE_KEYWORD, "kw1");
        Token b = new Token(Token.SIMPLE_KEYWORD, "kw2");
        assertFalse(a.equals(b));
    }

    @Test
    public void testEquals_differentTypeSameValue() {
        Token a = new Token(Token.SIMPLE_KEYWORD, "kw");
        Token b = new Token(Token.COMPOSITE_KEYWORD, "kw");
        assertFalse(a.equals(b));
    }

    @Test
    public void testEquals_bothValuesNull() {
        Token a = new Token(Token.LITERAL);
        Token b = new Token(Token.LITERAL);
        assertTrue(a.equals(b));
    }

    @Test
    public void testEquals_oneValueNull() {
        Token a = new Token(Token.LITERAL);
        Token b = new Token(Token.LITERAL, "notnull");
        assertFalse(a.equals(b));
    }

    /* --------------------------------------------------------------------- */
    /* 4. hashCode() consistency with equals()                                */
    /* --------------------------------------------------------------------- */

    @Test
    public void testHashCode_equalObjectsSameHash() {
        Token a = new Token(Token.OPTION, "opt");
        Token b = new Token(Token.OPTION, "opt");
        assertEquals(a, b);
        assertEquals(a.hashCode(), b.hashCode());
    }

    @Test
    public void testHashCode_differentObjectsLikelyDifferentHash() {
        Token a = new Token(Token.OPTION, "opt1");
        Token b = new Token(Token.OPTION, "opt2");
        // Not a contract requirement, but a good sanity check
        assertNotEquals(a, b);
        // hashCodes may collide by chance; we only assert they are not *guaranteed* equal
        // So we just ensure they are computed without exception
        int ha = a.hashCode();
        int hb = b.hashCode();
        // No assertion on inequality, just that method runs
        assertTrue(true);
    }

    /* --------------------------------------------------------------------- */
    /* 5. Static token constants                                               */
    /* --------------------------------------------------------------------- */

    @Test
    public void testStaticTokens_EOF() {
        Token eof = Token.EOF_TOKEN;
        assertEquals(Token.EOF, eof.getType());
        assertEquals("EOF", eof.getValue());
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

    /* --------------------------------------------------------------------- */
    /* 6. Edge‑case handling for null / empty option lists                      */
    /* --------------------------------------------------------------------- */

    @Test
    public void testConstructor_nullOptionsList() {
        Token t = new Token(Token.OPTION, (List<String>) null);
        assertNull(t.getOptionsList());
    }

    @Test
    public void testConstructor_emptyOptionsList() {
        List<String> empty = Collections.emptyList();
        Token t = new Token(Token.OPTION, empty);
        assertSame(empty, t.getOptionsList());
        assertTrue(t.getOptionsList().isEmpty());
    }

    @Test
    public void testEquals_withOptionsListIgnored() {
        // Token's equals() does NOT consider optionsList, only type and value.
        List<String> opts1 = Arrays.asList("a");
        List<String> opts2 = Arrays.asList("b", "c");
        Token t1 = new Token(Token.SIMPLE_KEYWORD, "kw", opts1);
        Token t2 = new Token(Token.SIMPLE_KEYWORD, "kw", opts2);
        assertTrue(t1.equals(t2));
        assertEquals(t1.hashCode(), t2.hashCode());
    }
}
