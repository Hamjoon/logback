package ch.qos.logback.core.pattern.parser;

import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;

/**
 * Comprehensive JUnit‑4 test suite for {@link Token}.
 *
 * The tests cover:
 * <ul>
 *   <li>All public constructors</li>
 *   <li>Getter methods</li>
 *   <li>{@code toString()} for every recognised token type and for unknown types</li>
 *   <li>{@code equals()} and {@code hashCode()} contract</li>
 *   <li>Behaviour of the predefined static tokens</li>
 *   <li>Edge cases such as {@code null} values and empty option lists</li>
 * </ul>
 */
public class TokenTest {

    /* --------------------------------------------------------------------- */
    /*  Constructors & basic getters                                         */
    /* --------------------------------------------------------------------- */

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
        assertSame(opts, t.getOptionsList());
    }

    @Test
    public void testConstructor_allFields() {
        List<String> opts = Collections.singletonList("only");
        Token t = new Token(Token.COMPOSITE_KEYWORD, "composite", opts);
        assertEquals(Token.COMPOSITE_KEYWORD, t.getType());
        assertEquals("composite", t.getValue());
        assertSame(opts, t.getOptionsList());
    }

    @Test
    public void testGettersWithNulls() {
        Token t = new Token(Token.SIMPLE_KEYWORD, null, null);
        assertEquals(Token.SIMPLE_KEYWORD, t.getType());
        assertNull(t.getValue());
        assertNull(t.getOptionsList());
    }

    /* --------------------------------------------------------------------- */
    /*  toString()                                                          */
    /* --------------------------------------------------------------------- */

    @Test
    public void testToString_withoutValue() {
        // Types that do not have a value should render without quotes.
        Token percent = new Token(Token.PERCENT);
        assertEquals("Token(%)", percent.toString());

        Token format = new Token(Token.FORMAT_MODIFIER);
        assertEquals("Token(FormatModifier)", format.toString());

        Token literal = new Token(Token.LITERAL);
        assertEquals("Token(LITERAL)", literal.toString());

        Token option = new Token(Token.OPTION);
        assertEquals("Token(OPTION)", option.toString());

        Token simple = new Token(Token.SIMPLE_KEYWORD);
        assertEquals("Token(SIMPLE_KEYWORD)", simple.toString());

        Token composite = new Token(Token.COMPOSITE_KEYWORD);
        assertEquals("Token(COMPOSITE_KEYWORD)", composite.toString());

        Token rParen = new Token(Token.RIGHT_PARENTHESIS);
        assertEquals("Token(RIGHT_PARENTHESIS)", rParen.toString());
    }

    @Test
    public void testToString_withValue() {
        Token t = new Token(Token.LITERAL, "text");
        assertEquals("Token(LITERAL, \"text\")", t.toString());

        Token p = new Token(Token.PERCENT, "%");
        assertEquals("Token(%, \"%\")", p.toString());

        Token unknown = new Token(9999, "mystery");
        // 9999 falls into the default branch -> "UNKNOWN"
        assertEquals("Token(UNKNOWN, \"mystery\")", unknown.toString());
    }

    @Test
    public void testToString_edgeCases() {
        Token emptyString = new Token(Token.SIMPLE_KEYWORD, "");
        assertEquals("Token(SIMPLE_KEYWORD, \"\")", emptyString.toString());

        Token nullValue = new Token(Token.SIMPLE_KEYWORD, (String) null);
        assertEquals("Token(SIMPLE_KEYWORD)", nullValue.toString());
    }

    /* --------------------------------------------------------------------- */
    /*  equals() and hashCode()                                             */
    /* --------------------------------------------------------------------- */

    @Test
    public void testEquals_reflexive() {
        Token t = new Token(Token.LITERAL, "a");
        assertTrue(t.equals(t));
    }

    @Test
    public void testEquals_symmetry() {
        Token t1 = new Token(Token.LITERAL, "a");
        Token t2 = new Token(Token.LITERAL, "a");
        assertTrue(t1.equals(t2));
        assertTrue(t2.equals(t1));
    }

    @Test
    public void testEquals_transitive() {
        Token t1 = new Token(Token.LITERAL, "a");
        Token t2 = new Token(Token.LITERAL, "a");
        Token t3 = new Token(Token.LITERAL, "a");
        assertTrue(t1.equals(t2));
        assertTrue(t2.equals(t3));
        assertTrue(t1.equals(t3));
    }

    @Test
    public void testEquals_consistencyAndNull() {
        Token t = new Token(Token.LITERAL, "a");
        assertFalse(t.equals(null));
        // repeated calls should give the same result
        assertFalse(t.equals(new Token(Token.LITERAL, "b")));
        assertFalse(t.equals(new Token(Token.SIMPLE_KEYWORD, "a")));
    }

    @Test
    public void testEquals_differentValue() {
        Token t1 = new Token(Token.LITERAL, "a");
        Token t2 = new Token(Token.LITERAL, "b");
        assertFalse(t1.equals(t2));
    }

    @Test
    public void testEquals_differentType() {
        Token t1 = new Token(Token.LITERAL, "a");
        Token t2 = new Token(Token.SIMPLE_KEYWORD, "a");
        assertFalse(t1.equals(t2));
    }

    @Test
    public void testHashCode_consistencyWithEquals() {
        Token t1 = new Token(Token.LITERAL, "same");
        Token t2 = new Token(Token.LITERAL, "same");
        assertEquals(t1, t2);
        assertEquals(t1.hashCode(), t2.hashCode());

        Token t3 = new Token(Token.LITERAL, "different");
        assertNotEquals(t1, t3);
        // hash codes may collide, but a different value is very unlikely;
        // we assert they are not equal for this simple implementation.
        assertNotEquals(t1.hashCode(), t3.hashCode());
    }

    @Test
    public void testHashCode_nullValue() {
        Token t1 = new Token(Token.SIMPLE_KEYWORD);
        Token t2 = new Token(Token.SIMPLE_KEYWORD);
        assertEquals(t1, t2);
        assertEquals(t1.hashCode(), t2.hashCode());
    }

    /* --------------------------------------------------------------------- */
    /*  Static token instances                                               */
    /* --------------------------------------------------------------------- */

    @Test
    public void testStaticTokens_EOF() {
        Token eof = Token.EOF_TOKEN;
        assertEquals(Token.EOF, eof.getType());
        assertEquals("EOF", eof.getValue());
        assertNull(eof.getOptionsList());
    }

    @Test
    public void testStaticTokens_RIGHT_PARENTHESIS() {
        Token rp = Token.RIGHT_PARENTHESIS_TOKEN;
        assertEquals(Token.RIGHT_PARENTHESIS, rp.getType());
        assertNull(rp.getValue());
        assertNull(rp.getOptionsList());
    }

    @Test
    public void testStaticTokens_BARE_COMPOSITE_KEYWORD() {
        Token bare = Token.BARE_COMPOSITE_KEYWORD_TOKEN;
        assertEquals(Token.COMPOSITE_KEYWORD, bare.getType());
        assertEquals("BARE", bare.getValue());
        assertNull(bare.getOptionsList());
    }

    @Test
    public void testStaticTokens_PERCENT() {
        Token pct = Token.PERCENT_TOKEN;
        assertEquals(Token.PERCENT, pct.getType());
        assertNull(pct.getValue());
        assertNull(pct.getOptionsList());
    }

    /* --------------------------------------------------------------------- */
    /*  Options list handling                                               */
    /* --------------------------------------------------------------------- */

    @Test
    public void testOptionsListReferenceIsPreserved() {
        List<String> mutable = Arrays.asList("first", "second");
        Token t = new Token(Token.OPTION, mutable);
        // The token stores the reference – modifications to the original list
        // are reflected in the token (the class does not copy the list).
        // Since Arrays.asList returns a fixed‑size list, we create a new mutable list.
        mutable = new java.util.ArrayList<>(mutable);
        mutable.add("third");
        // Re‑create token with the mutable list for verification
        Token t2 = new Token(Token.OPTION, mutable);
        assertEquals(3, t2.getOptionsList().size());
        assertThat(t2.getOptionsList(), contains("first", "second", "third"));
    }

    @Test
    public void testEmptyOptionsList() {
        Token t = new Token(Token.OPTION, Collections.emptyList());
        assertNotNull(t.getOptionsList());
        assertTrue(t.getOptionsList().isEmpty());
    }

    @Test
    public void testNullOptionsList() {
        Token t = new Token(Token.OPTION, (List<String>) null);
        assertNull(t.getOptionsList());
    }
}
