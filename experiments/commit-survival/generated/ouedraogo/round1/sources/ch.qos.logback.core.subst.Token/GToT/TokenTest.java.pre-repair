package ch.qos.logback.core.subst;

import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class TokenTest {

    /* ----------------------------------------------------------------------
     *  Public methods of Token (including signatures)
     * ---------------------------------------------------------------------- */
    // public Token(Token.Type type, String payload)
    // public boolean equals(Object o)
    // public int hashCode()
    // public String toString()

    /* ----------------------------------------------------------------------
     *  Basic test cases – one per public method
     * ---------------------------------------------------------------------- */

    /** Constructor – verifies that the supplied type and payload are stored. */
    @Test
    public void testConstructorSetsFields() {
        Token t = new Token(Token.Type.LITERAL, "value");
        // fields are package‑private, so the test class can read them directly
        assertEquals(Token.Type.LITERAL, t.type);
        assertEquals("value", t.payload);
    }

    /** equals(Object) – same instance should be equal. */
    @Test
    public void testEqualsSameInstance() {
        Token t = new Token(Token.Type.START, null);
        assertTrue(t.equals(t));
    }

    /** equals(Object) – comparison with null must return false. */
    @Test
    public void testEqualsWithNull() {
        Token t = new Token(Token.Type.CURLY_LEFT, "x");
        assertFalse(t.equals(null));
    }

    /** equals(Object) – comparison with a different class must return false. */
    @Test
    public void testEqualsDifferentClass() {
        Token t = new Token(Token.Type.DEFAULT, "y");
        assertFalse(t.equals("not a token"));
    }

    /** equals(Object) – tokens with different type are not equal. */
    @Test
    public void testEqualsDifferentType() {
        Token t1 = new Token(Token.Type.LITERAL, "same");
        Token t2 = new Token(Token.Type.START, "same");
        assertFalse(t1.equals(t2));
    }

    /** equals(Object) – tokens with different payload are not equal. */
    @Test
    public void testEqualsDifferentPayload() {
        Token t1 = new Token(Token.Type.LITERAL, "a");
        Token t2 = new Token(Token.Type.LITERAL, "b");
        assertFalse(t1.equals(t2));
    }

    /** equals(Object) – tokens with both fields equal are equal. */
    @Test
    public void testEqualsIdenticalContent() {
        Token t1 = new Token(Token.Type.CURLY_RIGHT, null);
        Token t2 = new Token(Token.Type.CURLY_RIGHT, null);
        assertTrue(t1.equals(t2));
        assertTrue(t2.equals(t1)); // symmetry
    }

    /** hashCode() – same object returns the same hash code on repeated calls. */
    @Test
    public void testHashCodeConsistency() {
        Token t = new Token(Token.Type.DEFAULT, "payload");
        int first = t.hashCode();
        int second = t.hashCode();
        assertEquals(first, second);
    }

    /** hashCode() – equal tokens must have identical hash codes. */
    @Test
    public void testHashCodeEquality() {
        Token t1 = new Token(Token.Type.LITERAL, "x");
        Token t2 = new Token(Token.Type.LITERAL, "x");
        assertEquals(t1, t2);
        assertEquals(t1.hashCode(), t2.hashCode());
    }

    /** toString() – includes type and payload when payload is non‑null. */
    @Test
    public void testToStringWithPayload() {
        Token t = new Token(Token.Type.START, "myPayload");
        String s = t.toString();
        assertThat(s, containsString("type=START"));
        assertThat(s, containsString("payload='myPayload'"));
        assertThat(s, startsWith("Token{"));
        assertThat(s, endsWith("}"));
    }

    /** toString() – omits payload part when payload is null. */
    @Test
    public void testToStringWithoutPayload() {
        Token t = new Token(Token.Type.CURLY_LEFT, null);
        String s = t.toString();
        assertThat(s, containsString("type=CURLY_LEFT"));
        assertThat(s, not(containsString("payload=")));
    }

    /* ----------------------------------------------------------------------
     *  Edge‑case and exception handling tests
     * ---------------------------------------------------------------------- */

    /** Constructor with null type – fields should be set to null, equals works. */
    @Test
    public void testConstructorWithNullType() {
        Token t = new Token(null, "payload");
        assertNull(t.type);
        assertEquals("payload", t.payload);
        // equals should still work (compare null types)
        Token same = new Token(null, "payload");
        assertTrue(t.equals(same));
    }

    /** Constructor with both type and payload null – toString should throw NPE because it dereferences type. */
    @Test(expected = NullPointerException.class)
    public void testToStringWithNullTypeAndPayload() {
        Token t = new Token(null, null);
        // This call is expected to throw NullPointerException
        t.toString();
    }

    /** equals when one token has null payload and the other has non‑null payload – must be false. */
    @Test
    public void testEqualsNullVsNonNullPayload() {
        Token t1 = new Token(Token.Type.LITERAL, null);
        Token t2 = new Token(Token.Type.LITERAL, "notNull");
        assertFalse(t1.equals(t2));
    }

    /** Static token constants behave as expected (equality and hashCode). */
    @Test
    public void testStaticTokenConstants() {
        Token start1 = Token.START_TOKEN;
        Token start2 = new Token(Token.Type.START, null);
        assertEquals(start1, start2);
        assertEquals(start1.hashCode(), start2.hashCode());

        Token curlyLeft = Token.CURLY_LEFT_TOKEN;
        assertEquals(Token.Type.CURLY_LEFT, curlyLeft.type);
        assertNull(curlyLeft.payload);
    }

    /** hashCode when both fields are null – should be 0 (as per implementation). */
    @Test
    public void testHashCodeBothNull() {
        Token t = new Token(null, null);
        assertEquals(0, t.hashCode());
    }

    /** toString formatting – ensure exact format when payload is present. */
    @Test
    public void testToStringExactFormat() {
        Token t = new Token(Token.Type.DEFAULT, "abc");
        String expected = "Token{type=DEFAULT, payload='abc'}";
        assertEquals(expected, t.toString());
    }
}
