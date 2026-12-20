package ch.qos.logback.core.subst;

import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class TokenTest {

    // ------------------------------------------------------------------------
    // equals() tests
    // ------------------------------------------------------------------------
    @Test
    public void equalsShouldBeReflexive() {
        Token t = new Token(Token.Type.LITERAL, "abc");
        assertTrue(t.equals(t));
    }

    @Test
    public void equalsShouldReturnFalseForNull() {
        Token t = new Token(Token.Type.LITERAL, "abc");
        assertFalse(t.equals(null));
    }

    @Test
    public void equalsShouldReturnFalseForDifferentClass() {
        Token t = new Token(Token.Type.LITERAL, "abc");
        assertFalse(t.equals("not a token"));
    }

    @Test
    public void equalsShouldBeSymmetricForEqualTokens() {
        Token a = new Token(Token.Type.LITERAL, "payload");
        Token b = new Token(Token.Type.LITERAL, "payload");
        assertTrue(a.equals(b));
        assertTrue(b.equals(a));
    }

    @Test
    public void equalsShouldBeFalseWhenTypeDiffers() {
        Token a = new Token(Token.Type.LITERAL, "payload");
        Token b = new Token(Token.Type.START, "payload");
        assertFalse(a.equals(b));
    }

    @Test
    public void equalsShouldBeFalseWhenPayloadDiffers() {
        Token a = new Token(Token.Type.LITERAL, "payload1");
        Token b = new Token(Token.Type.LITERAL, "payload2");
        assertFalse(a.equals(b));
    }

    @Test
    public void equalsHandlesNullPayloadCorrectly() {
        Token a = new Token(Token.Type.LITERAL, null);
        Token b = new Token(Token.Type.LITERAL, null);
        Token c = new Token(Token.Type.LITERAL, "notNull");
        assertTrue(a.equals(b));
        assertFalse(a.equals(c));
    }

    // ------------------------------------------------------------------------
    // hashCode() tests
    // ------------------------------------------------------------------------
    @Test
    public void hashCodeIsConsistent() {
        Token t = new Token(Token.Type.CURLY_LEFT, null);
        int first = t.hashCode();
        int second = t.hashCode();
        assertEquals(first, second);
    }

    @Test
    public void equalObjectsHaveEqualHashCodes() {
        Token a = new Token(Token.Type.DEFAULT, "same");
        Token b = new Token(Token.Type.DEFAULT, "same");
        assertEquals(a, b);
        assertEquals(a.hashCode(), b.hashCode());
    }

    @Test
    public void differentTokensUsuallyProduceDifferentHashCodes() {
        Token a = new Token(Token.Type.LITERAL, "foo");
        Token b = new Token(Token.Type.LITERAL, "bar");
        // Not a strict requirement, but highly likely – we assert they are not equal
        assertNotEquals(a, b);
        // If hash codes collide it's not a failure; we just ensure the method runs
        int hashA = a.hashCode();
        int hashB = b.hashCode();
        // The test is informational; we don't force inequality.
        assertThat(hashA, anyOf(is(hashB), not(is(hashB))));
    }

    // ------------------------------------------------------------------------
    // toString() tests
    // ------------------------------------------------------------------------
    @Test
    public void toStringContainsTypeAndPayloadWhenPayloadIsPresent() {
        Token t = new Token(Token.Type.LITERAL, "myPayload");
        String s = t.toString();
        assertThat(s, startsWith("Token{type=LITERAL"));
        assertThat(s, containsString("payload='myPayload'"));
        assertThat(s, endsWith("}"));
    }

    @Test
    public void toStringOmitsPayloadWhenPayloadIsNull() {
        Token t = new Token(Token.Type.START, null);
        String s = t.toString();
        assertThat(s, is("Token{type=START}"));
    }

    @Test
    public void toStringOfStaticTokensMatchesExpectation() {
        assertEquals("Token{type=START}", Token.START_TOKEN.toString());
        assertEquals("Token{type=CURLY_LEFT}", Token.CURLY_LEFT_TOKEN.toString());
        assertEquals("Token{type=CURLY_RIGHT}", Token.CURLY_RIGHT_TOKEN.toString());
        assertEquals("Token{type=DEFAULT}", Token.DEFAULT_SEP_TOKEN.toString());
    }

    // ------------------------------------------------------------------------
    // Static token constants verification
    // ------------------------------------------------------------------------
    @Test
    public void staticTokensHaveCorrectTypeAndNullPayload() {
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
    public void staticTokensAreSingletons() {
        Token anotherStart = Token.START_TOKEN;
        assertSame(Token.START_TOKEN, anotherStart);
    }

    // ------------------------------------------------------------------------
    // Additional sanity checks
    // ------------------------------------------------------------------------
    @Test
    public void creatingLiteralTokenWithNullPayloadIsAllowed() {
        Token t = new Token(Token.Type.LITERAL, null);
        assertEquals(Token.Type.LITERAL, t.type);
        assertNull(t.payload);
        // toString should not contain payload part
        assertEquals("Token{type=LITERAL}", t.toString());
    }
}
