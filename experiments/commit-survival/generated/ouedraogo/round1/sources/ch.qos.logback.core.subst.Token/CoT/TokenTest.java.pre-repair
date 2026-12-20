package ch.qos.logback.core.subst;

import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

public class TokenTest {

    /* ----------------------------------------------------------------------
     *  Public API extracted from Token
     * ----------------------------------------------------------------------
     *
     *  public Token(Token.Type type, String payload)
     *  public boolean equals(Object o)
     *  public int hashCode()
     *  public String toString()
     *
     */

    /*** BASIC FUNCTIONALITY TESTS ***/

    @Test
    public void testConstructorCreatesTokenWithGivenTypeAndPayload() {
        Token t = new Token(Token.Type.LITERAL, "sample");
        // toString reflects both type and payload
        assertThat(t.toString(), containsString("type=LITERAL"));
        assertThat(t.toString(), containsString("payload='sample'"));
    }

    @Test
    public void testEqualsSameInstance() {
        Token t = new Token(Token.Type.START, null);
        assertTrue(t.equals(t));
    }

    @Test
    public void testEqualsNull() {
        Token t = new Token(Token.Type.CURLY_LEFT, null);
        assertFalse(t.equals(null));
    }

    @Test
    public void testEqualsDifferentClass() {
        Token t = new Token(Token.Type.CURLY_RIGHT, "x");
        assertFalse(t.equals("not a token"));
    }

    @Test
    public void testEqualsSameValuesBothNullPayload() {
        Token a = new Token(Token.Type.DEFAULT, null);
        Token b = new Token(Token.Type.DEFAULT, null);
        assertTrue(a.equals(b));
        assertTrue(b.equals(a));
    }

    @Test
    public void testEqualsSameValuesWithPayload() {
        Token a = new Token(Token.Type.LITERAL, "payload");
        Token b = new Token(Token.Type.LITERAL, "payload");
        assertTrue(a.equals(b));
        assertTrue(b.equals(a));
    }

    @Test
    public void testEqualsDifferentTypeSamePayload() {
        Token a = new Token(Token.Type.LITERAL, "same");
        Token b = new Token(Token.Type.START, "same");
        assertFalse(a.equals(b));
    }

    @Test
    public void testEqualsDifferentPayloadSameType() {
        Token a = new Token(Token.Type.LITERAL, "one");
        Token b = new Token(Token.Type.LITERAL, "two");
        assertFalse(a.equals(b));
    }

    @Test
    public void testEqualsPayloadNullVsNonNull() {
        Token a = new Token(Token.Type.LITERAL, null);
        Token b = new Token(Token.Type.LITERAL, "notNull");
        assertFalse(a.equals(b));
    }

    @Test
    public void testHashCodeConsistencyWithEquals() {
        Token a = new Token(Token.Type.CURLY_LEFT, "hash");
        Token b = new Token(Token.Type.CURLY_LEFT, "hash");
        assertEquals(a, b);
        assertEquals(a.hashCode(), b.hashCode());
    }

    @Test
    public void testHashCodeDifferentObjectsMayDiffer() {
        Token a = new Token(Token.Type.CURLY_LEFT, "hash1");
        Token b = new Token(Token.Type.CURLY_LEFT, "hash2");
        // Not required to be different, but highly likely – we just ensure no exception
        assertNotEquals(a, b);
    }

    @Test
    public void testToStringWithoutPayload() {
        Token t = new Token(Token.Type.LITERAL, null);
        assertEquals("Token{type=LITERAL}", t.toString());
    }

    @Test
    public void testToStringWithPayload() {
        Token t = new Token(Token.Type.LITERAL, "value");
        assertEquals("Token{type=LITERAL, payload='value'}", t.toString());
    }

    @Test
    public void testToStringWithSpecialCharactersInPayload() {
        Token t = new Token(Token.Type.LITERAL, "a\"b\\c\nd");
        // The toString method does not escape characters; it simply inserts them.
        assertEquals("Token{type=LITERAL, payload='a\"b\\c\nd'}", t.toString());
    }

    @Test
    public void testStaticTokensEquality() {
        Token startFromField = Token.START_TOKEN;
        Token startCreated = new Token(Token.Type.START, null);
        assertEquals(startFromField, startCreated);
        assertEquals(startFromField.hashCode(), startCreated.hashCode());
    }

    /*** EDGE CASES & EXCEPTION‑LIKE SCENARIOS ***/

    @Test
    public void testConstructorWithNullType() {
        Token t = new Token(null, "payload");
        // toString should show type=null
        assertEquals("Token{type=null, payload='payload'}", t.toString());
        // equals should work when comparing with another token having null type
        Token same = new Token(null, "payload");
        assertEquals(t, same);
        assertEquals(t.hashCode(), same.hashCode());
    }

    @Test
    public void testEqualsWhenBothTypesAndPayloadsAreNull() {
        Token a = new Token(null, null);
        Token b = new Token(null, null);
        assertTrue(a.equals(b));
        assertEquals(a.hashCode(), b.hashCode());
        assertEquals("Token{type=null}", a.toString());
    }

    @Test
    public void testEqualsWhenOnlyTypeIsNull() {
        Token a = new Token(null, "x");
        Token b = new Token(Token.Type.LITERAL, "x");
        assertFalse(a.equals(b));
    }

    @Test
    public void testEqualsWhenOnlyPayloadIsNull() {
        Token a = new Token(Token.Type.LITERAL, null);
        Token b = new Token(Token.Type.LITERAL, "x");
        assertFalse(a.equals(b));
    }

    @Test
    public void testHashCodeWhenTypeIsNull() {
        Token t = new Token(null, "some");
        // Should not throw NPE
        int hash = t.hashCode();
        // Consistency check
        assertEquals(hash, t.hashCode());
    }

    @Test
    public void testHashCodeWhenPayloadIsNull() {
        Token t = new Token(Token.Type.DEFAULT, null);
        int hash = t.hashCode();
        assertEquals(hash, t.hashCode());
    }

    @Test
    public void testToStringWithEmptyPayload() {
        Token t = new Token(Token.Type.LITERAL, "");
        assertEquals("Token{type=LITERAL, payload=''}", t.toString());
    }

    @Test
    public void testToStringWithWhitespacePayload() {
        Token t = new Token(Token.Type.LITERAL, "   ");
        assertEquals("Token{type=LITERAL, payload='   '}", t.toString());
    }
}
