package ch.qos.logback.core.subst;

import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

public class TokenTest {

    /*** 1. List of public methods (including constructor) ***/
    // public Token(Token.Type type, String payload)
    // public boolean equals(Object o)
    // public int hashCode()
    // public String toString()

    /*** 2. Basic test cases for each method ***/

    @Test
    public void testConstructorAndFields() {
        Token t = new Token(Token.Type.LITERAL, "payload");
        assertEquals(Token.Type.LITERAL, t.type);
        assertEquals("payload", t.payload);
    }

    @Test
    public void testEqualsSameObject() {
        Token t = new Token(Token.Type.START, null);
        assertTrue(t.equals(t));
    }

    @Test
    public void testEqualsDifferentObjectSameValues() {
        Token t1 = new Token(Token.Type.CURLY_LEFT, "foo");
        Token t2 = new Token(Token.Type.CURLY_LEFT, "foo");
        assertTrue(t1.equals(t2));
        assertTrue(t2.equals(t1));
    }

    @Test
    public void testEqualsDifferentType() {
        Token t1 = new Token(Token.Type.LITERAL, "x");
        Token t2 = new Token(Token.Type.DEFAULT, "x");
        assertFalse(t1.equals(t2));
    }

    @Test
    public void testEqualsDifferentPayload() {
        Token t1 = new Token(Token.Type.LITERAL, "x");
        Token t2 = new Token(Token.Type.LITERAL, "y");
        assertFalse(t1.equals(t2));
    }

    @Test
    public void testEqualsNullPayloadBothNull() {
        Token t1 = new Token(Token.Type.START, null);
        Token t2 = new Token(Token.Type.START, null);
        assertTrue(t1.equals(t2));
    }

    @Test
    public void testEqualsPayloadNullVsNonNull() {
        Token t1 = new Token(Token.Type.START, null);
        Token t2 = new Token(Token.Type.START, "notNull");
        assertFalse(t1.equals(t2));
    }

    @Test
    public void testEqualsWithNullObject() {
        Token t = new Token(Token.Type.DEFAULT, "abc");
        assertFalse(t.equals(null));
    }

    @Test
    public void testEqualsWithDifferentClass() {
        Token t = new Token(Token.Type.DEFAULT, "abc");
        assertFalse(t.equals("some string"));
    }

    @Test
    public void testHashCodeConsistency() {
        Token t1 = new Token(Token.Type.LITERAL, "hash");
        Token t2 = new Token(Token.Type.LITERAL, "hash");
        assertEquals(t1.hashCode(), t2.hashCode());
    }

    @Test
    public void testHashCodeDifferentWhenDifferentPayload() {
        Token t1 = new Token(Token.Type.LITERAL, "a");
        Token t2 = new Token(Token.Type.LITERAL, "b");
        assertNotEquals(t1.hashCode(), t2.hashCode());
    }

    @Test
    public void testHashCodeWhenPayloadIsNull() {
        Token t = new Token(Token.Type.CURLY_RIGHT, null);
        // Ensure no NullPointerException and a deterministic value
        int hash = t.hashCode();
        assertThat(hash, notNullValue());
    }

    @Test
    public void testToStringWithPayload() {
        Token t = new Token(Token.Type.LITERAL, "value");
        String str = t.toString();
        assertThat(str, containsString("type=LITERAL"));
        assertThat(str, containsString("payload='value'"));
        assertThat(str, startsWith("Token{"));
        assertThat(str, endsWith("}"));
    }

    @Test
    public void testToStringWithoutPayload() {
        Token t = new Token(Token.Type.DEFAULT, null);
        String str = t.toString();
        assertThat(str, containsString("type=DEFAULT"));
        assertThat(str, not(containsString("payload=")));
    }

    /*** 3. Edge cases & exception handling ***/

    @Test
    public void testConstructorWithNullType() {
        // The class does not guard against null type, so we expect it to be allowed
        Token t = new Token(null, "payload");
        assertNull(t.type);
        assertEquals("payload", t.payload);
    }

    @Test
    public void testEqualsWhenThisHasNullType() {
        Token t1 = new Token(null, "x");
        Token t2 = new Token(null, "x");
        assertTrue(t1.equals(t2));
    }

    @Test
    public void testEqualsWhenOtherHasNullType() {
        Token t1 = new Token(null, "x");
        Token t2 = new Token(Token.Type.LITERAL, "x");
        assertFalse(t1.equals(t2));
    }

    @Test
    public void testHashCodeWhenTypeIsNull() {
        Token t = new Token(null, "y");
        int hash = t.hashCode(); // should not throw NPE
        assertThat(hash, notNullValue());
    }

    @Test
    public void testStaticTokens() {
        assertEquals(Token.Type.START, Token.START_TOKEN.type);
        assertNull(Token.START_TOKEN.payload);

        assertEquals(Token.Type.CURLY_LEFT, Token.CURLY_LEFT_TOKEN.type);
        assertNull(Token.CURLY_LEFT_TOKEN.payload);

        assertEquals(Token.Type.CURLY_RIGHT, Token.CURLY_RIGHT_TOKEN.type);
        assertNull(Token.CURLY_RIGHT_TOKEN.payload);

        assertEquals(Token.Type.DEFAULT, Token.DEFAULT_SEP_TOKEN.type);
        assertNull(Token.DEFAULT_SEP_TOKEN.payload);
    }

    @Test
    public void testEqualsIsReflexiveSymmetricTransitive() {
        Token a = new Token(Token.Type.LITERAL, "same");
        Token b = new Token(Token.Type.LITERAL, "same");
        Token c = new Token(Token.Type.LITERAL, "same");

        // Reflexive
        assertTrue(a.equals(a));

        // Symmetric
        assertTrue(a.equals(b));
        assertTrue(b.equals(a));

        // Transitive
        assertTrue(b.equals(c));
        assertTrue(a.equals(c));
    }

    @Test
    public void testEqualsConsistencyWithHashCode() {
        Token a = new Token(Token.Type.CURLY_LEFT, null);
        Token b = new Token(Token.Type.CURLY_LEFT, null);
        assertTrue(a.equals(b));
        assertEquals(a.hashCode(), b.hashCode());

        // Change payload, equality should break and hash likely change
        Token c = new Token(Token.Type.CURLY_LEFT, "notNull");
        assertFalse(a.equals(c));
        // Not a strict requirement but we verify they are not equal hashes in this implementation
        assertNotEquals(a.hashCode(), c.hashCode());
    }

    /*** 4. Comprehensive test file assembled ***/

}
