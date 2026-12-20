package ch.qos.logback.core.subst;

import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

public class TokenTest {

    /* -------------------------------------------------------------------- */
    /*  1. Basic functionality tests                                        */
    /* -------------------------------------------------------------------- */

    @Test
    public void constructorCreatesTokenWithGivenValues() {
        Token t = new Token(Token.Type.LITERAL, "abc");
        assertEquals(Token.Type.LITERAL, t.type);
        assertEquals("abc", t.payload);
    }

    @Test
    public void equalsReturnsTrueForSameObject() {
        Token t = new Token(Token.Type.START, null);
        assertTrue(t.equals(t));
    }

    @Test
    public void equalsReturnsFalseForNull() {
        Token t = new Token(Token.Type.DEFAULT, "x");
        assertFalse(t.equals(null));
    }

    @Test
    public void equalsReturnsFalseForDifferentClass() {
        Token t = new Token(Token.Type.CURLY_LEFT, null);
        assertFalse(t.equals("some string"));
    }

    @Test
    public void equalsConsidersBothTypeAndPayload() {
        Token a = new Token(Token.Type.LITERAL, "payload");
        Token b = new Token(Token.Type.LITERAL, "payload");
        Token c = new Token(Token.Type.LITERAL, "different");
        Token d = new Token(Token.Type.DEFAULT, "payload");

        assertTrue(a.equals(b));
        assertFalse(a.equals(c));
        assertFalse(a.equals(d));
    }

    @Test
    public void hashCodeIsConsistentWithEquals() {
        Token a = new Token(Token.Type.LITERAL, "same");
        Token b = new Token(Token.Type.LITERAL, "same");
        assertEquals(a.hashCode(), b.hashCode());
    }

    @Test
    public void toStringIncludesPayloadWhenNotNull() {
        Token t = new Token(Token.Type.LITERAL, "value");
        assertThat(t.toString(), Matchers.containsString("payload='value'"));
    }

    @Test
    public void toStringOmitsPayloadWhenNull() {
        Token t = new Token(Token.Type.CURLY_RIGHT, null);
        assertThat(t.toString(), Matchers.not(Matchers.containsString("payload=")));
    }

    @Test
    public void staticTokensAreEqualToNewInstancesWithSameValues() {
        assertEquals(Token.START_TOKEN, new Token(Token.Type.START, null));
        assertEquals(Token.CURLY_LEFT_TOKEN, new Token(Token.Type.CURLY_LEFT, null));
        assertEquals(Token.CURLY_RIGHT_TOKEN, new Token(Token.Type.CURLY_RIGHT, null));
        assertEquals(Token.DEFAULT_SEP_TOKEN, new Token(Token.Type.DEFAULT, null));
    }

    /* -------------------------------------------------------------------- */
    /*  2. Edge‑case & special‑scenario tests                               */
    /* -------------------------------------------------------------------- */

    @Test
    public void tokenWithNullTypeAndNullPayloadBehavesCorrectly() {
        Token t1 = new Token(null, null);
        Token t2 = new Token(null, null);

        // equals
        assertTrue(t1.equals(t2));
        assertTrue(t2.equals(t1));

        // hashCode (both should be 0 because both fields are null)
        assertEquals(0, t1.hashCode());
        assertEquals(0, t2.hashCode());

        // toString – should contain "type=null" and no payload part
        String s = t1.toString();
        assertThat(s, Matchers.containsString("type=null"));
        assertThat(s, Matchers.not(Matchers.containsString("payload=")));
    }

    @Test
    public void tokenWithEmptyPayloadIsHandledLikeNonNullPayload() {
        Token t = new Token(Token.Type.LITERAL, "");
        assertEquals("", t.payload);
        assertTrue(t.toString().contains("payload=''"));
    }

    @Test
    public void tokenWithLargePayloadHasConsistentHashCodeAndEquals() {
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < 10_000; i++) {
            sb.append('a');
        }
        String largePayload = sb.toString();

        Token a = new Token(Token.Type.LITERAL, largePayload);
        Token b = new Token(Token.Type.LITERAL, largePayload);

        assertTrue(a.equals(b));
        assertEquals(a.hashCode(), b.hashCode());
    }

    @Test
    public void toStringExactFormatWithPayload() {
        Token t = new Token(Token.Type.DEFAULT, "xyz");
        String expected = "Token{type=DEFAULT, payload='xyz'}";
        assertEquals(expected, t.toString());
    }

    @Test
    public void toStringExactFormatWithoutPayload() {
        Token t = new Token(Token.Type.CURLY_LEFT, null);
        String expected = "Token{type=CURLY_LEFT}";
        assertEquals(expected, t.toString());
    }
}
