package ch.qos.logback.core.subst;

import org.junit.Test;

import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class TokenTest {

    // -------------------------------------------------------------------------
    // equals() tests
    // -------------------------------------------------------------------------

    @Test
    public void testEqualsReflexive() {
        Token t = new Token(Token.Type.LITERAL, "value");
        assertTrue("Token should be equal to itself", t.equals(t));
    }

    @Test
    public void testEqualsNull() {
        Token t = new Token(Token.Type.LITERAL, "value");
        assertFalse("Token must not be equal to null", t.equals(null));
    }

    @Test
    public void testEqualsDifferentClass() {
        Token t = new Token(Token.Type.LITERAL, "value");
        assertFalse("Token must not be equal to an instance of another class", t.equals("some string"));
    }

    @Test
    public void testEqualsSameTypeAndPayload() {
        Token a = new Token(Token.Type.LITERAL, "payload");
        Token b = new Token(Token.Type.LITERAL, "payload");
        assertEquals("Tokens with same type and payload must be equal", a, b);
    }

    @Test
    public void testEqualsSameTypeDifferentPayload() {
        Token a = new Token(Token.Type.LITERAL, "payload1");
        Token b = new Token(Token.Type.LITERAL, "payload2");
        assertNotEquals("Tokens with same type but different payload must not be equal", a, b);
    }

    @Test
    public void testEqualsDifferentTypeSamePayload() {
        Token a = new Token(Token.Type.LITERAL, "payload");
        Token b = new Token(Token.Type.START, "payload");
        assertNotEquals("Tokens with different type but same payload must not be equal", a, b);
    }

    @Test
    public void testEqualsPayloadNullVsNonNull() {
        Token a = new Token(Token.Type.LITERAL, null);
        Token b = new Token(Token.Type.LITERAL, "notNull");
        assertNotEquals("Token with null payload must not equal token with non‑null payload", a, b);
    }

    @Test
    public void testEqualsBothPayloadNull() {
        Token a = new Token(Token.Type.LITERAL, null);
        Token b = new Token(Token.Type.LITERAL, null);
        assertEquals("Both payloads null and same type -> equal", a, b);
    }

    // -------------------------------------------------------------------------
    // hashCode() tests
    // -------------------------------------------------------------------------

    @Test
    public void testHashCodeConsistencyWithEquals() {
        Token a = new Token(Token.Type.CURLY_LEFT, "data");
        Token b = new Token(Token.Type.CURLY_LEFT, "data");
        assertEquals("Equal tokens must have same hashCode", a.hashCode(), b.hashCode());
    }

    @Test
    public void testHashCodeDifferentWhenTypeDiffers() {
        Token a = new Token(Token.Type.CURLY_LEFT, "data");
        Token b = new Token(Token.Type.CURLY_RIGHT, "data");
        assertNotEquals("Different type should lead to different hashCode (most likely)", a.hashCode(), b.hashCode());
    }

    @Test
    public void testHashCodeDifferentWhenPayloadDiffers() {
        Token a = new Token(Token.Type.LITERAL, "one");
        Token b = new Token(Token.Type.LITERAL, "two");
        assertNotEquals("Different payload should lead to different hashCode (most likely)", a.hashCode(), b.hashCode());
    }

    @Test
    public void testHashCodeWhenPayloadIsNull() {
        Token a = new Token(Token.Type.DEFAULT, null);
        Token b = new Token(Token.Type.DEFAULT, null);
        assertEquals("Both tokens have null payload; hashCodes must match", a.hashCode(), b.hashCode());
    }

    // -------------------------------------------------------------------------
    // toString() tests
    // -------------------------------------------------------------------------

    @Test
    public void testToStringIncludesTypeAndPayload() {
        Token t = new Token(Token.Type.LITERAL, "myPayload");
        String s = t.toString();
        assertThat(s, allOf(
                containsString("type=" + Token.Type.LITERAL),
                containsString("payload='myPayload'"),
                startsWith("Token{"),
                endsWith("}")
        ));
    }

    @Test
    public void testToStringOmitsPayloadWhenNull() {
        Token t = new Token(Token.Type.START, null);
        String s = t.toString();
        assertThat(s, allOf(
                containsString("type=" + Token.Type.START),
                not(containsString("payload=")),
                startsWith("Token{"),
                endsWith("}")
        ));
    }

    @Test
    public void testToStringWithEmptyPayload() {
        Token t = new Token(Token.Type.DEFAULT, "");
        String s = t.toString();
        assertThat(s, allOf(
                containsString("type=" + Token.Type.DEFAULT),
                containsString("payload=''"),
                startsWith("Token{"),
                endsWith("}")
        ));
    }

    // -------------------------------------------------------------------------
    // Static token constants tests
    // -------------------------------------------------------------------------

    @Test
    public void testStartTokenConstant() {
        Token expected = new Token(Token.Type.START, null);
        assertEquals("START_TOKEN must equal a freshly created START token", expected, Token.START_TOKEN);
        assertSame("START_TOKEN should be a singleton", Token.START_TOKEN, Token.START_TOKEN);
    }

    @Test
    public void testCurlyLeftTokenConstant() {
        Token expected = new Token(Token.Type.CURLY_LEFT, null);
        assertEquals("CURLY_LEFT_TOKEN must equal a freshly created CURLY_LEFT token", expected, Token.CURLY_LEFT_TOKEN);
    }

    @Test
    public void testCurlyRightTokenConstant() {
        Token expected = new Token(Token.Type.CURLY_RIGHT, null);
        assertEquals("CURLY_RIGHT_TOKEN must equal a freshly created CURLY_RIGHT token", expected, Token.CURLY_RIGHT_TOKEN);
    }

    @Test
    public void testDefaultSepTokenConstant() {
        Token expected = new Token(Token.Type.DEFAULT, null);
        assertEquals("DEFAULT_SEP_TOKEN must equal a freshly created DEFAULT token", expected, Token.DEFAULT_SEP_TOKEN);
    }

    @Test
    public void testStaticTokensAreDistinct() {
        assertNotSame("START_TOKEN must not be the same instance as CURLY_LEFT_TOKEN", Token.START_TOKEN, Token.CURLY_LEFT_TOKEN);
        assertNotSame("CURLY_LEFT_TOKEN must not be the same instance as CURLY_RIGHT_TOKEN", Token.CURLY_LEFT_TOKEN, Token.CURLY_RIGHT_TOKEN);
        assertNotSame("DEFAULT_SEP_TOKEN must not be the same instance as START_TOKEN", Token.DEFAULT_SEP_TOKEN, Token.START_TOKEN);
    }

    // -------------------------------------------------------------------------
    // Additional behavioural sanity checks
    // -------------------------------------------------------------------------

    @Test
    public void testEqualityIsSymmetric() {
        Token a = new Token(Token.Type.LITERAL, "sym");
        Token b = new Token(Token.Type.LITERAL, "sym");
        assertTrue(a.equals(b));
        assertTrue(b.equals(a));
    }

    @Test
    public void testEqualityIsTransitive() {
        Token a = new Token(Token.Type.LITERAL, "tri");
        Token b = new Token(Token.Type.LITERAL, "tri");
        Token c = new Token(Token.Type.LITERAL, "tri");
        assertTrue(a.equals(b));
        assertTrue(b.equals(c));
        assertTrue(a.equals(c));
    }

    @Test
    public void testHashCodeConsistentAcrossCalls() {
        Token t = new Token(Token.Type.DEFAULT, "consistent");
        int first = t.hashCode();
        int second = t.hashCode();
        assertEquals("hashCode must be consistent across multiple invocations", first, second);
    }
}
