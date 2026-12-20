package ch.qos.logback.core.subst;

import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class TokenTest {

    /*** 1. List of public methods (including constructor) ***/
    // public Token(Token.Type type, String payload)
    // public boolean equals(Object o)
    // public int hashCode()
    // public String toString()

    /*** 2. Basic test cases for each method ***/

    @Test
    public void testConstructorCreatesObject() {
        Token t = new Token(Token.Type.LITERAL, "payload");
        // No getters – we rely on toString/equals for verification
        assertEquals(Token.Type.LITERAL, getField(t, "type"));
        assertEquals("payload", getField(t, "payload"));
    }

    @Test
    public void testEqualsSameInstance() {
        Token t = new Token(Token.Type.START, null);
        assertTrue(t.equals(t));
    }

    @Test
    public void testEqualsIdenticalValues() {
        Token t1 = new Token(Token.Type.CURLY_LEFT, "foo");
        Token t2 = new Token(Token.Type.CURLY_LEFT, "foo");
        assertEquals(t1, t2);
        assertEquals(t2, t1);
    }

    @Test
    public void testEqualsDifferentType() {
        Token t1 = new Token(Token.Type.CURLY_RIGHT, "bar");
        Token t2 = new Token(Token.Type.LITERAL, "bar");
        assertNotEquals(t1, t2);
    }

    @Test
    public void testEqualsDifferentPayload() {
        Token t1 = new Token(Token.Type.DEFAULT, "one");
        Token t2 = new Token(Token.Type.DEFAULT, "two");
        assertNotEquals(t1, t2);
    }

    @Test
    public void testEqualsNullPayloads() {
        Token t1 = new Token(Token.Type.START, null);
        Token t2 = new Token(Token.Type.START, null);
        assertEquals(t1, t2);
    }

    @Test
    public void testEqualsAgainstNull() {
        Token t = new Token(Token.Type.LITERAL, "x");
        assertFalse(t.equals(null));
    }

    @Test
    public void testEqualsAgainstDifferentClass() {
        Token t = new Token(Token.Type.LITERAL, "x");
        assertFalse(t.equals("some string"));
    }

    @Test
    public void testHashCodeConsistency() {
        Token t1 = new Token(Token.Type.CURLY_LEFT, "same");
        Token t2 = new Token(Token.Type.CURLY_LEFT, "same");
        assertEquals(t1.hashCode(), t2.hashCode());
    }

    @Test
    public void testHashCodeDifferentWhenNotEqual() {
        Token t1 = new Token(Token.Type.CURLY_LEFT, "a");
        Token t2 = new Token(Token.Type.CURLY_LEFT, "b");
        assertNotEquals(t1.hashCode(), t2.hashCode());
    }

    @Test
    public void testToStringWithPayload() {
        Token t = new Token(Token.Type.LITERAL, "hello");
        String expected = "Token{type=LITERAL, payload='hello'}";
        assertEquals(expected, t.toString());
    }

    @Test
    public void testToStringWithoutPayload() {
        Token t = new Token(Token.Type.DEFAULT, null);
        String expected = "Token{type=DEFAULT}";
        assertEquals(expected, t.toString());
    }

    /*** 3. Edge‑case and exception‑handling tests ***/

    @Test
    public void testEmptyStringPayload() {
        Token t = new Token(Token.Type.LITERAL, "");
        assertEquals("", getField(t, "payload"));
        assertEquals("Token{type=LITERAL, payload=''}", t.toString());
        // equals with another empty‑payload token
        Token same = new Token(Token.Type.LITERAL, "");
        assertEquals(t, same);
    }

    @Test
    public void testLongPayload() {
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < 10_000; i++) {
            sb.append("a");
        }
        String longStr = sb.toString();
        Token t = new Token(Token.Type.CURLY_RIGHT, longStr);
        assertEquals(longStr, getField(t, "payload"));
        assertTrue(t.toString().startsWith("Token{type=CURLY_RIGHT, payload='a"));
    }

    @Test
    public void testSpecialCharactersInPayload() {
        String special = "line1\nline2\r\t\"\\'`$%_";
        Token t = new Token(Token.Type.START, special);
        assertEquals(special, getField(t, "payload"));
        assertThat(t.toString(), containsString(special));
    }

    @Test
    public void testStaticTokenConstantsEquality() {
        assertEquals(Token.START_TOKEN, new Token(Token.Type.START, null));
        assertEquals(Token.CURLY_LEFT_TOKEN, new Token(Token.Type.CURLY_LEFT, null));
        assertEquals(Token.CURLY_RIGHT_TOKEN, new Token(Token.Type.CURLY_RIGHT, null));
        assertEquals(Token.DEFAULT_SEP_TOKEN, new Token(Token.Type.DEFAULT, null));
    }

    @Test
    public void testStaticTokenConstantsHashCode() {
        assertEquals(Token.START_TOKEN.hashCode(),
                new Token(Token.Type.START, null).hashCode());
    }

    /*** Helper method to access private fields for verification ***/
    private Object getField(Token token, String fieldName) {
        try {
            java.lang.reflect.Field f = Token.class.getDeclaredField(fieldName);
            f.setAccessible(true);
            return f.get(token);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }
}
