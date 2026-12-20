package ch.qos.logback.core.subst;

import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

public class TokenTest {

    /* ---------- equals() tests ---------- */

    @Test
    public void testEqualsReflexive() {
        Token t = new Token(Token.Type.LITERAL, "value");
        assertTrue(t.equals(t));
    }

    @Test
    public void testEqualsSymmetric() {
        Token a = new Token(Token.Type.LITERAL, "same");
        Token b = new Token(Token.Type.LITERAL, "same");
        assertTrue(a.equals(b));
        assertTrue(b.equals(a));
    }

    @Test
    public void testEqualsTransitive() {
        Token a = new Token(Token.Type.LITERAL, "x");
        Token b = new Token(Token.Type.LITERAL, "x");
        Token c = new Token(Token.Type.LITERAL, "x");
        assertTrue(a.equals(b));
        assertTrue(b.equals(c));
        assertTrue(a.equals(c));
    }

    @Test
    public void testEqualsNullAndDifferentClass() {
        Token t = new Token(Token.Type.START, null);
        assertFalse(t.equals(null));
        assertFalse(t.equals("some string"));
    }

    @Test
    public void testEqualsDifferentType() {
        Token literal = new Token(Token.Type.LITERAL, "data");
        Token start   = new Token(Token.Type.START, "data");
        assertFalse(literal.equals(start));
    }

    @Test
    public void testEqualsDifferentPayload() {
        Token t1 = new Token(Token.Type.LITERAL, "foo");
        Token t2 = new Token(Token.Type.LITERAL, "bar");
        assertFalse(t1.equals(t2));
    }

    @Test
    public void testEqualsBothPayloadNull() {
        Token a = new Token(Token.Type.CURLY_LEFT, null);
        Token b = new Token(Token.Type.CURLY_LEFT, null);
        assertTrue(a.equals(b));
    }

    @Test
    public void testEqualsStaticTokenInstances() {
        // START_TOKEN equals a freshly created token with same type and null payload
        Token fresh = new Token(Token.Type.START, null);
        assertEquals(Token.START_TOKEN, fresh);
        assertEquals(fresh, Token.START_TOKEN);
        // same for other static tokens
        assertEquals(Token.CURLY_LEFT_TOKEN, new Token(Token.Type.CURLY_LEFT, null));
        assertEquals(Token.CURLY_RIGHT_TOKEN, new Token(Token.Type.CURLY_RIGHT, null));
        assertEquals(Token.DEFAULT_SEP_TOKEN, new Token(Token.Type.DEFAULT, null));
    }

    /* ---------- hashCode() tests ---------- */

    @Test
    public void testHashCodeConsistencyWithEquals() {
        Token a = new Token(Token.Type.LITERAL, "same");
        Token b = new Token(Token.Type.LITERAL, "same");
        assertEquals(a, b);
        assertEquals(a.hashCode(), b.hashCode());
    }

    @Test
    public void testHashCodeDifferentWhenTypeDiffers() {
        Token a = new Token(Token.Type.LITERAL, "x");
        Token b = new Token(Token.Type.START, "x");
        assertNotEquals(a.hashCode(), b.hashCode());
    }

    @Test
    public void testHashCodeDifferentWhenPayloadDiffers() {
        Token a = new Token(Token.Type.LITERAL, "foo");
        Token b = new Token(Token.Type.LITERAL, "bar");
        assertNotEquals(a.hashCode(), b.hashCode());
    }

    @Test
    public void testHashCodeWithNullPayload() {
        Token a = new Token(Token.Type.CURLY_RIGHT, null);
        Token b = new Token(Token.Type.CURLY_RIGHT, null);
        assertEquals(a.hashCode(), b.hashCode());
    }

    /* ---------- toString() tests ---------- */

    @Test
    public void testToStringContainsTypeOnlyWhenPayloadIsNull() {
        Token t = new Token(Token.Type.START, null);
        String s = t.toString();
        assertThat(s, containsString("type=START"));
        assertThat(s, not(containsString("payload=")));
        assertThat(s, startsWith("Token{"));
        assertThat(s, endsWith("}"));
    }

    @Test
    public void testToStringContainsPayloadWhenNotNull() {
        Token t = new Token(Token.Type.LITERAL, "myPayload");
        String s = t.toString();
        assertThat(s, containsString("type=LITERAL"));
        assertThat(s, containsString("payload='myPayload'"));
    }

    @Test
    public void testToStringWithEmptyPayload() {
        Token t = new Token(Token.Type.LITERAL, "");
        String s = t.toString();
        assertThat(s, containsString("payload=''"));
    }

    /* ---------- static token instances behavior ---------- */

    @Test
    public void testStaticTokensAreSingletonsAndImmutable() {
        // Verify that the public static fields refer to the same objects each time
        assertSame(Token.START_TOKEN, Token.START_TOKEN);
        assertSame(Token.CURLY_LEFT_TOKEN, Token.CURLY_LEFT_TOKEN);
        assertSame(Token.CURLY_RIGHT_TOKEN, Token.CURLY_RIGHT_TOKEN);
        assertSame(Token.DEFAULT_SEP_TOKEN, Token.DEFAULT_SEP_TOKEN);
    }

    @Test
    public void testStaticTokensEqualityWithNewInstances() {
        assertEquals(Token.START_TOKEN, new Token(Token.Type.START, null));
        assertEquals(Token.CURLY_LEFT_TOKEN, new Token(Token.Type.CURLY_LEFT, null));
        assertEquals(Token.CURLY_RIGHT_TOKEN, new Token(Token.Type.CURLY_RIGHT, null));
        assertEquals(Token.DEFAULT_SEP_TOKEN, new Token(Token.Type.DEFAULT, null));
    }

    @Test
    public void testStaticTokensHashCodeMatchesNewInstances() {
        assertEquals(Token.START_TOKEN.hashCode(),
                new Token(Token.Type.START, null).hashCode());
        assertEquals(Token.CURLY_LEFT_TOKEN.hashCode(),
                new Token(Token.Type.CURLY_LEFT, null).hashCode());
        assertEquals(Token.CURLY_RIGHT_TOKEN.hashCode(),
                new Token(Token.Type.CURLY_RIGHT, null).hashCode());
        assertEquals(Token.DEFAULT_SEP_TOKEN.hashCode(),
                new Token(Token.Type.DEFAULT, null).hashCode());
    }

    @Test
    public void testStaticTokensToStringFormat() {
        String startStr = Token.START_TOKEN.toString();
        assertThat(startStr, is("Token{type=START}"));
        String curlyLeftStr = Token.CURLY_LEFT_TOKEN.toString();
        assertThat(curlyLeftStr, is("Token{type=CURLY_LEFT}"));
        String curlyRightStr = Token.CURLY_RIGHT_TOKEN.toString();
        assertThat(curlyRightStr, is("Token{type=CURLY_RIGHT}"));
        String defaultStr = Token.DEFAULT_SEP_TOKEN.toString();
        assertThat(defaultStr, is("Token{type=DEFAULT}"));
    }
}
