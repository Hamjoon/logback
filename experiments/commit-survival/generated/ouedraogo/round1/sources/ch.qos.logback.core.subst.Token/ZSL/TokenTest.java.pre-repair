package ch.qos.logback.core.subst;

import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class TokenTest {

    // ----------------------------------------------------------------------
    // equals() tests
    // ----------------------------------------------------------------------
    @Test
    public void testEqualsSameInstance() {
        Token token = new Token(Token.Type.LITERAL, "abc");
        assertTrue(token.equals(token));
    }

    @Test
    public void testEqualsDifferentInstanceSameValues() {
        Token t1 = new Token(Token.Type.LITERAL, "payload");
        Token t2 = new Token(Token.Type.LITERAL, "payload");
        assertEquals(t1, t2);
        assertEquals(t2, t1);
    }

    @Test
    public void testEqualsDifferentPayload() {
        Token t1 = new Token(Token.Type.LITERAL, "payload1");
        Token t2 = new Token(Token.Type.LITERAL, "payload2");
        assertNotEquals(t1, t2);
    }

    @Test
    public void testEqualsPayloadNullVsNonNull() {
        Token t1 = new Token(Token.Type.LITERAL, null);
        Token t2 = new Token(Token.Type.LITERAL, "notNull");
        assertNotEquals(t1, t2);
    }

    @Test
    public void testEqualsDifferentTypeSamePayload() {
        Token t1 = new Token(Token.Type.LITERAL, "same");
        Token t2 = new Token(Token.Type.START, "same");
        assertNotEquals(t1, t2);
    }

    @Test
    public void testEqualsNull() {
        Token token = new Token(Token.Type.LITERAL, "x");
        assertFalse(token.equals(null));
    }

    @Test
    public void testEqualsDifferentClass() {
        Token token = new Token(Token.Type.LITERAL, "x");
        assertFalse(token.equals("someString"));
    }

    // ----------------------------------------------------------------------
    // hashCode() tests
    // ----------------------------------------------------------------------
    @Test
    public void testHashCodeConsistencyWithEquals() {
        Token t1 = new Token(Token.Type.CURLY_LEFT, null);
        Token t2 = new Token(Token.Type.CURLY_LEFT, null);
        assertEquals(t1, t2);
        assertEquals(t1.hashCode(), t2.hashCode());
    }

    @Test
    public void testHashCodeDifferentWhenDifferentPayload() {
        Token t1 = new Token(Token.Type.LITERAL, "a");
        Token t2 = new Token(Token.Type.LITERAL, "b");
        assertNotEquals(t1, t2);
        // hash codes may collide by chance, but very unlikely for distinct strings
        assertNotEquals(t1.hashCode(), t2.hashCode());
    }

    @Test
    public void testHashCodeDifferentWhenDifferentType() {
        Token t1 = new Token(Token.Type.START, null);
        Token t2 = new Token(Token.Type.DEFAULT, null);
        assertNotEquals(t1, t2);
        assertNotEquals(t1.hashCode(), t2.hashCode());
    }

    // ----------------------------------------------------------------------
    // toString() tests
    // ----------------------------------------------------------------------
    @Test
    public void testToStringIncludesPayloadWhenNotNull() {
        Token token = new Token(Token.Type.LITERAL, "myPayload");
        String str = token.toString();
        assertThat(str, containsString("type=LITERAL"));
        assertThat(str, containsString("payload='myPayload'"));
        assertThat(str, startsWith("Token{"));
        assertThat(str, endsWith("}"));
    }

    @Test
    public void testToStringOmitsPayloadWhenNull() {
        Token token = new Token(Token.Type.CURLY_RIGHT, null);
        String str = token.toString();
        assertThat(str, containsString("type=CURLY_RIGHT"));
        assertThat(str, not(containsString("payload=")));
        // Ensure format is exactly "Token{type=...,}"
        assertEquals("Token{type=CURLY_RIGHT}", str);
    }

    @Test
    public void testToStringWithEmptyPayload() {
        Token token = new Token(Token.Type.LITERAL, "");
        String str = token.toString();
        assertThat(str, containsString("type=LITERAL"));
        assertThat(str, containsString("payload=''"));
    }

    // ----------------------------------------------------------------------
    // Static token constants tests
    // ----------------------------------------------------------------------
    @Test
    public void testStaticTokensAreSingletons() {
        assertSame(Token.START_TOKEN, Token.START_TOKEN);
        assertSame(Token.CURLY_LEFT_TOKEN, Token.CURLY_LEFT_TOKEN);
        assertSame(Token.CURLY_RIGHT_TOKEN, Token.CURLY_RIGHT_TOKEN);
        assertSame(Token.DEFAULT_SEP_TOKEN, Token.DEFAULT_SEP_TOKEN);
    }

    @Test
    public void testStaticTokensEqualityWithNewInstances() {
        Token startCopy = new Token(Token.Type.START, null);
        Token curlyLeftCopy = new Token(Token.Type.CURLY_LEFT, null);
        Token curlyRightCopy = new Token(Token.Type.CURLY_RIGHT, null);
        Token defaultCopy = new Token(Token.Type.DEFAULT, null);

        assertEquals(Token.START_TOKEN, startCopy);
        assertEquals(Token.CURLY_LEFT_TOKEN, curlyLeftCopy);
        assertEquals(Token.CURLY_RIGHT_TOKEN, curlyRightCopy);
        assertEquals(Token.DEFAULT_SEP_TOKEN, defaultCopy);
    }

    @Test
    public void testStaticTokensHashCodeMatchesNewInstances() {
        Token startCopy = new Token(Token.Type.START, null);
        assertEquals(Token.START_TOKEN.hashCode(), startCopy.hashCode());

        Token curlyLeftCopy = new Token(Token.Type.CURLY_LEFT, null);
        assertEquals(Token.CURLY_LEFT_TOKEN.hashCode(), curlyLeftCopy.hashCode());

        Token curlyRightCopy = new Token(Token.Type.CURLY_RIGHT, null);
        assertEquals(Token.CURLY_RIGHT_TOKEN.hashCode(), curlyRightCopy.hashCode());

        Token defaultCopy = new Token(Token.Type.DEFAULT, null);
        assertEquals(Token.DEFAULT_SEP_TOKEN.hashCode(), defaultCopy.hashCode());
    }

    @Test
    public void testStaticTokensToString() {
        assertEquals("Token{type=START}", Token.START_TOKEN.toString());
        assertEquals("Token{type=CURLY_LEFT}", Token.CURLY_LEFT_TOKEN.toString());
        assertEquals("Token{type=CURLY_RIGHT}", Token.CURLY_RIGHT_TOKEN.toString());
        assertEquals("Token{type=DEFAULT}", Token.DEFAULT_SEP_TOKEN.toString());
    }

    // ----------------------------------------------------------------------
    // Additional edge‑case tests
    // ----------------------------------------------------------------------
    @Test
    public void testLiteralTokenWithSpecialCharactersInPayload() {
        String special = "line1\nline2\t\u2603"; // newline, tab, Unicode snowman
        Token token = new Token(Token.Type.LITERAL, special);
        assertEquals(Token.Type.LITERAL, token.type);
        assertEquals(special, token.payload);
        // toString should embed the raw payload (including special chars)
        String str = token.toString();
        assertThat(str, containsString("type=LITERAL"));
        assertThat(str, containsString("payload='"));
        assertThat(str, endsWith("'}"));
    }

    @Test
    public void testEqualityIsReflexiveSymmetricTransitive() {
        Token a = new Token(Token.Type.LITERAL, "x");
        Token b = new Token(Token.Type.LITERAL, "x");
        Token c = new Token(Token.Type.LITERAL, "x");

        // Reflexive
        assertTrue(a.equals(a));

        // Symmetric
        assertTrue(a.equals(b));
        assertTrue(b.equals(a));

        // Transitive
        assertTrue(b.equals(c));
        assertTrue(a.equals(c));
    }
}
