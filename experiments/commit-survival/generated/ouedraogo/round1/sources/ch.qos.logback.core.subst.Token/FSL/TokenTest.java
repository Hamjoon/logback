package ch.qos.logback.core.subst;

import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class TokenTest {

    // -----------------------------------------------------------------
    // equals() contract tests
    // -----------------------------------------------------------------
    @Test
    public void testEqualsReflexive() {
        Token t = new Token(Token.Type.LITERAL, "payload");
        assertTrue(t.equals(t));
    }

    @Test
    public void testEqualsSymmetric() {
        Token a = new Token(Token.Type.CURLY_LEFT, null);
        Token b = new Token(Token.Type.CURLY_LEFT, null);
        assertTrue(a.equals(b));
        assertTrue(b.equals(a));
    }

    @Test
    public void testEqualsTransitive() {
        Token a = new Token(Token.Type.DEFAULT, "x");
        Token b = new Token(Token.Type.DEFAULT, "x");
        Token c = new Token(Token.Type.DEFAULT, "x");
        assertTrue(a.equals(b));
        assertTrue(b.equals(c));
        assertTrue(a.equals(c));
    }

    @Test
    public void testEqualsConsistentWithDifferentType() {
        Token a = new Token(Token.Type.LITERAL, "same");
        Token b = new Token(Token.Type.START, "same");
        assertFalse(a.equals(b));
    }

    @Test
    public void testEqualsConsistentWithDifferentPayload() {
        Token a = new Token(Token.Type.LITERAL, "foo");
        Token b = new Token(Token.Type.LITERAL, "bar");
        assertFalse(a.equals(b));
    }

    @Test
    public void testEqualsNull() {
        Token t = new Token(Token.Type.START, null);
        assertFalse(t.equals(null));
    }

    @Test
    public void testEqualsDifferentClass() {
        Token t = new Token(Token.Type.START, null);
        assertFalse(t.equals("not a token"));
    }

    @Test
    public void testEqualsWithNullPayloadVsEmptyPayload() {
        Token a = new Token(Token.Type.LITERAL, null);
        Token b = new Token(Token.Type.LITERAL, "");
        assertFalse(a.equals(b));
    }

    // -----------------------------------------------------------------
    // hashCode() contract tests
    // -----------------------------------------------------------------
    @Test
    public void testHashCodeEqualObjects() {
        Token a = new Token(Token.Type.CURLY_RIGHT, "payload");
        Token b = new Token(Token.Type.CURLY_RIGHT, "payload");
        assertEquals(a.hashCode(), b.hashCode());
    }

    @Test
    public void testHashCodeDifferentObjects() {
        Token a = new Token(Token.Type.CURLY_RIGHT, "payload1");
        Token b = new Token(Token.Type.CURLY_RIGHT, "payload2");
        assertNotEquals(a.hashCode(), b.hashCode());
    }

    @Test
    public void testHashCodeWithNullPayload() {
        Token a = new Token(Token.Type.START, null);
        Token b = new Token(Token.Type.START, null);
        assertEquals(a.hashCode(), b.hashCode());
    }

    // -----------------------------------------------------------------
    // toString() format tests
    // -----------------------------------------------------------------
    @Test
    public void testToStringContainsTypeOnlyWhenPayloadIsNull() {
        Token t = new Token(Token.Type.DEFAULT, null);
        String s = t.toString();
        assertThat(s, startsWith("Token{type=DEFAULT"));
        assertThat(s, not(containsString("payload=")));
        assertThat(s, endsWith("}"));
    }

    @Test
    public void testToStringContainsPayloadWhenNotNull() {
        Token t = new Token(Token.Type.LITERAL, "myPayload");
        String s = t.toString();
        assertThat(s, containsString("type=LITERAL"));
        assertThat(s, containsString("payload='myPayload'"));
        assertThat(s, startsWith("Token{"));
        assertThat(s, endsWith("}"));
    }

    @Test
    public void testToStringRoundTripViaEquals() {
        Token original = new Token(Token.Type.CURLY_LEFT, "value");
        Token copy = new Token(Token.Type.CURLY_LEFT, "value");
        assertEquals(original, copy);
        assertEquals(original.toString(), copy.toString());
    }

    // -----------------------------------------------------------------
    // Static token constants behaviour
    // -----------------------------------------------------------------
    @Test
    public void testStaticTokensEquality() {
        // START_TOKEN
        Token startFromConstant = Token.START_TOKEN;
        Token startNew = new Token(Token.Type.START, null);
        assertEquals(startFromConstant, startNew);
        assertEquals(startFromConstant.hashCode(), startNew.hashCode());

        // CURLY_LEFT_TOKEN
        Token leftFromConstant = Token.CURLY_LEFT_TOKEN;
        Token leftNew = new Token(Token.Type.CURLY_LEFT, null);
        assertEquals(leftFromConstant, leftNew);
        assertEquals(leftFromConstant.hashCode(), leftNew.hashCode());

        // CURLY_RIGHT_TOKEN
        Token rightFromConstant = Token.CURLY_RIGHT_TOKEN;
        Token rightNew = new Token(Token.Type.CURLY_RIGHT, null);
        assertEquals(rightFromConstant, rightNew);
        assertEquals(rightFromConstant.hashCode(), rightNew.hashCode());

        // DEFAULT_SEP_TOKEN
        Token defFromConstant = Token.DEFAULT_SEP_TOKEN;
        Token defNew = new Token(Token.Type.DEFAULT, null);
        assertEquals(defFromConstant, defNew);
        assertEquals(defFromConstant.hashCode(), defNew.hashCode());
    }

    @Test
    public void testStaticTokensAreDistinct() {
        assertNotEquals(Token.START_TOKEN, Token.CURLY_LEFT_TOKEN);
        assertNotEquals(Token.CURLY_LEFT_TOKEN, Token.CURLY_RIGHT_TOKEN);
        assertNotEquals(Token.CURLY_RIGHT_TOKEN, Token.DEFAULT_SEP_TOKEN);
        assertNotEquals(Token.DEFAULT_SEP_TOKEN, Token.START_TOKEN);
    }

    @Test
    public void testStaticTokensToString() {
        assertThat(Token.START_TOKEN.toString(), containsString("type=START"));
        assertThat(Token.CURLY_LEFT_TOKEN.toString(), containsString("type=CURLY_LEFT"));
        assertThat(Token.CURLY_RIGHT_TOKEN.toString(), containsString("type=CURLY_RIGHT"));
        assertThat(Token.DEFAULT_SEP_TOKEN.toString(), containsString("type=DEFAULT"));
        // payload is null for all static tokens, so no payload fragment should appear
        assertThat(Token.START_TOKEN.toString(), not(containsString("payload=")));
    }
}
