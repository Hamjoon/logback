package ch.qos.logback.core.subst;

import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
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
        Token a = new Token(Token.Type.LITERAL, "value");
        Token b = new Token(Token.Type.LITERAL, "value");
        assertTrue(a.equals(b));
        assertTrue(b.equals(a));
    }

    @Test
    public void testEqualsTransitive() {
        Token a = new Token(Token.Type.LITERAL, "value");
        Token b = new Token(Token.Type.LITERAL, "value");
        Token c = new Token(Token.Type.LITERAL, "value");
        assertTrue(a.equals(b));
        assertTrue(b.equals(c));
        assertTrue(a.equals(c));
    }

    @Test
    public void testEqualsNull() {
        Token t = new Token(Token.Type.LITERAL, "value");
        assertFalse(t.equals(null));
    }

    @Test
    public void testEqualsDifferentClass() {
        Token t = new Token(Token.Type.LITERAL, "value");
        assertFalse(t.equals("some string"));
    }

    @Test
    public void testEqualsDifferentType() {
        Token a = new Token(Token.Type.LITERAL, "value");
        Token b = new Token(Token.Type.START, "value");
        assertFalse(a.equals(b));
    }

    @Test
    public void testEqualsDifferentPayload() {
        Token a = new Token(Token.Type.LITERAL, "value1");
        Token b = new Token(Token.Type.LITERAL, "value2");
        assertFalse(a.equals(b));
    }

    @Test
    public void testEqualsBothPayloadNull() {
        Token a = new Token(Token.Type.LITERAL, null);
        Token b = new Token(Token.Type.LITERAL, null);
        assertTrue(a.equals(b));
    }

    @Test
    public void testEqualsOnePayloadNull() {
        Token a = new Token(Token.Type.LITERAL, null);
        Token b = new Token(Token.Type.LITERAL, "notNull");
        assertFalse(a.equals(b));
    }

    @Test
    public void testEqualsWithNullType() {
        Token a = new Token(null, "payload");
        Token b = new Token(null, "payload");
        Token c = new Token(Token.Type.LITERAL, "payload");
        assertTrue(a.equals(b));
        assertFalse(a.equals(c));
    }

    /* ---------- hashCode() tests ---------- */

    @Test
    public void testHashCodeConsistentWithEquals() {
        Token a = new Token(Token.Type.LITERAL, "same");
        Token b = new Token(Token.Type.LITERAL, "same");
        assertTrue(a.equals(b));
        assertEquals(a.hashCode(), b.hashCode());
    }

    @Test
    public void testHashCodeDifferentWhenNotEqual() {
        Token a = new Token(Token.Type.LITERAL, "value1");
        Token b = new Token(Token.Type.LITERAL, "value2");
        assertFalse(a.equals(b));
        // Not a strict requirement, but very unlikely to clash for these simple values
        assertNotEquals(a.hashCode(), b.hashCode());
    }

    @Test
    public void testHashCodeWithNullFields() {
        Token a = new Token(null, null);
        Token b = new Token(null, null);
        assertEquals(a.hashCode(), b.hashCode());
    }

    /* ---------- toString() tests ---------- */

    @Test
    public void testToStringWithPayload() {
        Token t = new Token(Token.Type.CURLY_LEFT, "myPayload");
        String s = t.toString();
        assertThat(s, startsWith("Token{type=CURLY_LEFT"));
        assertThat(s, containsString("payload='myPayload'"));
        assertThat(s, endsWith("}"));
    }

    @Test
    public void testToStringWithoutPayload() {
        Token t = new Token(Token.Type.CURLY_RIGHT, null);
        String s = t.toString();
        assertThat(s, is("Token{type=CURLY_RIGHT}"));
    }

    @Test
    public void testToStringWithNullTypeAndPayload() {
        Token t = new Token(null, null);
        String s = t.toString();
        assertThat(s, is("Token{type=null}"));
    }

    /* ---------- static token constants ---------- */

    @Test
    public void testStaticTokensAreSingletons() {
        Token start1 = Token.START_TOKEN;
        Token start2 = Token.START_TOKEN;
        assertSame(start1, start2);
        assertEquals(Token.Type.START, start1.type);
        assertNull(start1.payload);
    }

    @Test
    public void testStaticTokensEquality() {
        Token curlyLeft = Token.CURLY_LEFT_TOKEN;
        Token anotherCurlyLeft = new Token(Token.Type.CURLY_LEFT, null);
        assertTrue(curlyLeft.equals(anotherCurlyLeft));
        assertEquals(curlyLeft.hashCode(), anotherCurlyLeft.hashCode());
    }

    @Test
    public void testStaticTokensDoNotEqualOtherTypes() {
        Token defaultSep = Token.DEFAULT_SEP_TOKEN;
        Token different = new Token(Token.Type.LITERAL, null);
        assertFalse(defaultSep.equals(different));
    }

    /* ---------- additional edge cases ---------- */

    @Test
    public void testLargePayloadEquality() {
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < 10000; i++) {
            sb.append("a");
        }
        String large = sb.toString();
        Token a = new Token(Token.Type.LITERAL, large);
        Token b = new Token(Token.Type.LITERAL, large);
        assertTrue(a.equals(b));
        assertEquals(a.hashCode(), b.hashCode());
    }

    @Test
    public void testPayloadWithSpecialCharacters() {
        String special = "line1\nline2\t\"quote\"\\backslash";
        Token t = new Token(Token.Type.LITERAL, special);
        assertTrue(t.equals(new Token(Token.Type.LITERAL, special)));
        assertThat(t.toString(), containsString("payload='" + special + "'"));
    }
}
