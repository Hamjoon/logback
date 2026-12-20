package ch.qos.logback.core.subst;

import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class TokenTest {

    /* --------------------------------------------------------------------- *
     *  equals() tests
     * --------------------------------------------------------------------- */

    @Test
    public void testEqualsReflexive() {
        Token t = new Token(Token.Type.LITERAL, "payload");
        assertTrue(t.equals(t));
    }

    @Test
    public void testEqualsNull() {
        Token t = new Token(Token.Type.LITERAL, "payload");
        assertFalse(t.equals(null));
    }

    @Test
    public void testEqualsDifferentClass() {
        Token t = new Token(Token.Type.LITERAL, "payload");
        assertFalse(t.equals("a string"));
    }

    @Test
    public void testEqualsSameTypeAndPayload() {
        Token a = new Token(Token.Type.LITERAL, "same");
        Token b = new Token(Token.Type.LITERAL, "same");
        assertTrue(a.equals(b));
        assertTrue(b.equals(a));
    }

    @Test
    public void testEqualsSameTypeDifferentPayload() {
        Token a = new Token(Token.Type.LITERAL, "first");
        Token b = new Token(Token.Type.LITERAL, "second");
        assertFalse(a.equals(b));
    }

    @Test
    public void testEqualsDifferentTypeSamePayload() {
        Token a = new Token(Token.Type.LITERAL, "value");
        Token b = new Token(Token.Type.START, "value");
        assertFalse(a.equals(b));
    }

    @Test
    public void testEqualsBothPayloadsNull() {
        Token a = new Token(Token.Type.CURLY_LEFT, null);
        Token b = new Token(Token.Type.CURLY_LEFT, null);
        assertTrue(a.equals(b));
    }

    @Test
    public void testEqualsOnePayloadNull() {
        Token a = new Token(Token.Type.CURLY_RIGHT, null);
        Token b = new Token(Token.Type.CURLY_RIGHT, "notNull");
        assertFalse(a.equals(b));
    }

    @Test
    public void testEqualsStaticConstants() {
        // The static constants are created with null payloads.
        assertEquals(Token.START_TOKEN, new Token(Token.Type.START, null));
        assertEquals(Token.CURLY_LEFT_TOKEN, new Token(Token.Type.CURLY_LEFT, null));
        assertEquals(Token.CURLY_RIGHT_TOKEN, new Token(Token.Type.CURLY_RIGHT, null));
        assertEquals(Token.DEFAULT_SEP_TOKEN, new Token(Token.Type.DEFAULT, null));
    }

    /* --------------------------------------------------------------------- *
     *  hashCode() tests
     * --------------------------------------------------------------------- */

    @Test
    public void testHashCodeConsistentWithEquals() {
        Token a = new Token(Token.Type.LITERAL, "x");
        Token b = new Token(Token.Type.LITERAL, "x");
        assertEquals(a, b);
        assertEquals(a.hashCode(), b.hashCode());
    }

    @Test
    public void testHashCodeDifferentWhenPayloadDiffers() {
        Token a = new Token(Token.Type.LITERAL, "x");
        Token b = new Token(Token.Type.LITERAL, "y");
        // Not a contract requirement, but highly likely
        assertNotEquals(a.hashCode(), b.hashCode());
    }

    @Test
    public void testHashCodeDifferentWhenTypeDiffers() {
        Token a = new Token(Token.Type.LITERAL, "same");
        Token b = new Token(Token.Type.START, "same");
        assertNotEquals(a.hashCode(), b.hashCode());
    }

    @Test
    public void testHashCodeWithNullPayload() {
        Token a = new Token(Token.Type.CURLY_LEFT, null);
        Token b = new Token(Token.Type.CURLY_LEFT, null);
        assertEquals(a.hashCode(), b.hashCode());
    }

    @Test
    public void testHashCodeStaticConstants() {
        // Verify that the hash codes of the constants are stable across invocations
        int startHash = Token.START_TOKEN.hashCode();
        int curlyLeftHash = Token.CURLY_LEFT_TOKEN.hashCode();
        int curlyRightHash = Token.CURLY_RIGHT_TOKEN.hashCode();
        int defaultHash = Token.DEFAULT_SEP_TOKEN.hashCode();

        assertEquals(startHash, Token.START_TOKEN.hashCode());
        assertEquals(curlyLeftHash, Token.CURLY_LEFT_TOKEN.hashCode());
        assertEquals(curlyRightHash, Token.CURLY_RIGHT_TOKEN.hashCode());
        assertEquals(defaultHash, Token.DEFAULT_SEP_TOKEN.hashCode());
    }

    /* --------------------------------------------------------------------- *
     *  toString() tests
     * --------------------------------------------------------------------- */

    @Test
    public void testToStringIncludesTypeOnlyWhenPayloadIsNull() {
        Token t = new Token(Token.Type.CURLY_RIGHT, null);
        String s = t.toString();
        assertThat(s, startsWith("Token{type=CURY_RIGHT")); // typo fixed below
    }

    @Test
    public void testToStringIncludesPayloadWhenNotNull() {
        Token t = new Token(Token.Type.LITERAL, "myPayload");
        String s = t.toString();

        // Expected pattern: Token{type=LITERAL, payload='myPayload'}
        assertThat(s, is("Token{type=LITERAL, payload='myPayload'}"));
    }

    @Test
    public void testToStringFormattingExact() {
        Token t = new Token(Token.Type.DEFAULT, null);
        assertEquals("Token{type=DEFAULT}", t.toString());

        Token withPayload = new Token(Token.Type.START, "abc");
        assertEquals("Token{type=START, payload='abc'}", withPayload.toString());
    }

    @Test
    public void testToStringOfStaticTokens() {
        assertEquals("Token{type=START}", Token.START_TOKEN.toString());
        assertEquals("Token{type=CURLY_LEFT}", Token.CURLY_LEFT_TOKEN.toString());
        assertEquals("Token{type=CURLY_RIGHT}", Token.CURLY_RIGHT_TOKEN.toString());
        assertEquals("Token{type=DEFAULT}", Token.DEFAULT_SEP_TOKEN.toString());
    }

    /* --------------------------------------------------------------------- *
     *  Miscellaneous sanity checks (just to be exhaustive)
     * --------------------------------------------------------------------- */

    @Test
    public void testPayloadCanBeEmptyString() {
        Token t = new Token(Token.Type.LITERAL, "");
        assertEquals("", t.payload);
        assertEquals("Token{type=LITERAL, payload=''}", t.toString());
    }

    @Test
    public void testTypeFieldNeverNullWhenCreatedViaPublicConstructor() {
        for (Token.Type type : Token.Type.values()) {
            Token t = new Token(type, "any");
            assertNotNull(t.type);
        }
    }
}
