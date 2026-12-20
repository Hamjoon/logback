package ch.qos.logback.core.subst;

import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

/**
 * Comprehensive unit tests for {@link Token}.
 */
public class TokenTest {

    // ----------------------------------------------------------------------
    // Equality tests
    // ----------------------------------------------------------------------
    @Test
    public void testEqualsReflexive() {
        Token t = new Token(Token.Type.LITERAL, "value");
        assertTrue("Token must be equal to itself", t.equals(t));
    }

    @Test
    public void testEqualsSymmetric() {
        Token a = new Token(Token.Type.LITERAL, "value");
        Token b = new Token(Token.Type.LITERAL, "value");
        assertTrue("a should equal b", a.equals(b));
        assertTrue("b should equal a", b.equals(a));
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
        assertFalse("Token must not be equal to null", t.equals(null));
    }

    @Test
    public void testEqualsDifferentClass() {
        Token t = new Token(Token.Type.LITERAL, "value");
        assertFalse("Token must not be equal to an object of another class", t.equals("some string"));
    }

    @Test
    public void testEqualsDifferentTypeSamePayload() {
        Token a = new Token(Token.Type.LITERAL, "payload");
        Token b = new Token(Token.Type.START, "payload");
        assertFalse("Tokens with different types should not be equal", a.equals(b));
    }

    @Test
    public void testEqualsSameTypeDifferentPayload() {
        Token a = new Token(Token.Type.LITERAL, "payload1");
        Token b = new Token(Token.Type.LITERAL, "payload2");
        assertFalse("Tokens with same type but different payloads should not be equal", a.equals(b));
    }

    @Test
    public void testEqualsBothPayloadNull() {
        Token a = new Token(Token.Type.CURLY_LEFT, null);
        Token b = new Token(Token.Type.CURLY_LEFT, null);
        assertTrue("Both payloads null and same type => equal", a.equals(b));
    }

    @Test
    public void testEqualsOnePayloadNull() {
        Token a = new Token(Token.Type.CURLY_RIGHT, null);
        Token b = new Token(Token.Type.CURLY_RIGHT, "not null");
        assertFalse("One payload null, other not => not equal", a.equals(b));
    }

    // ----------------------------------------------------------------------
    // hashCode consistency tests
    // ----------------------------------------------------------------------
    @Test
    public void testHashCodeConsistentWithEquals() {
        Token a = new Token(Token.Type.DEFAULT, "same");
        Token b = new Token(Token.Type.DEFAULT, "same");
        assertEquals("Equal objects must have same hashCode", a.hashCode(), b.hashCode());
    }

    @Test
    public void testHashCodeDifferentWhenNotEqual() {
        Token a = new Token(Token.Type.DEFAULT, "value1");
        Token b = new Token(Token.Type.DEFAULT, "value2");
        // Not a strict requirement, but highly likely for different payloads
        assertNotEquals("Different payloads should lead to different hashCodes", a.hashCode(), b.hashCode());
    }

    @Test
    public void testHashCodeWithNullPayload() {
        Token a = new Token(Token.Type.START, null);
        Token b = new Token(Token.Type.START, null);
        assertEquals("Both null payloads => same hashCode", a.hashCode(), b.hashCode());
    }

    // ----------------------------------------------------------------------
    // toString format tests
    // ----------------------------------------------------------------------
    @Test
    public void testToStringContainsTypeOnlyWhenPayloadNull() {
        Token t = new Token(Token.Type.CURLY_LEFT, null);
        String str = t.toString();
        assertThat(str, Matchers.allOf(
                Matchers.containsString("type=CURLY_LEFT"),
                Matchers.not(Matchers.containsString("payload="))
        ));
    }

    @Test
    public void testToStringContainsPayloadWhenNotNull() {
        Token t = new Token(Token.Type.LITERAL, "myPayload");
        String str = t.toString();
        assertThat(str, Matchers.allOf(
                Matchers.containsString("type=LITERAL"),
                Matchers.containsString("payload='myPayload'")
        ));
    }

    @Test
    public void testToStringFormatIsConsistent() {
        Token t = new Token(Token.Type.DEFAULT, "x");
        String expected = "Token{type=DEFAULT, payload='x'}";
        assertEquals("toString must match expected format", expected, t.toString());
    }

    // ----------------------------------------------------------------------
    // Static token instances tests
    // ----------------------------------------------------------------------
    @Test
    public void testStaticTokensAreSingletonsWithCorrectTypeAndNullPayload() {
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
    public void testStaticTokensEqualityWithNewInstances() {
        Token startCopy = new Token(Token.Type.START, null);
        Token curlyLeftCopy = new Token(Token.Type.CURLY_LEFT, null);
        Token curlyRightCopy = new Token(Token.Type.CURLY_RIGHT, null);
        Token defaultCopy = new Token(Token.Type.DEFAULT, null);

        assertEquals("START_TOKEN should equal a new Token with same type/payload", Token.START_TOKEN, startCopy);
        assertEquals("CURLY_LEFT_TOKEN should equal a new Token with same type/payload", Token.CURLY_LEFT_TOKEN, curlyLeftCopy);
        assertEquals("CURLY_RIGHT_TOKEN should equal a new Token with same type/payload", Token.CURLY_RIGHT_TOKEN, curlyRightCopy);
        assertEquals("DEFAULT_SEP_TOKEN should equal a new Token with same type/payload", Token.DEFAULT_SEP_TOKEN, defaultCopy);
    }

    @Test
    public void testStaticTokensAreDistinct() {
        assertNotEquals("START_TOKEN must differ from CURLY_LEFT_TOKEN", Token.START_TOKEN, Token.CURLY_LEFT_TOKEN);
        assertNotEquals("START_TOKEN must differ from CURLY_RIGHT_TOKEN", Token.START_TOKEN, Token.CURLY_RIGHT_TOKEN);
        assertNotEquals("START_TOKEN must differ from DEFAULT_SEP_TOKEN", Token.START_TOKEN, Token.DEFAULT_SEP_TOKEN);
        assertNotEquals("CURLY_LEFT_TOKEN must differ from CURLY_RIGHT_TOKEN", Token.CURLY_LEFT_TOKEN, Token.CURLY_RIGHT_TOKEN);
        assertNotEquals("CURLY_LEFT_TOKEN must differ from DEFAULT_SEP_TOKEN", Token.CURLY_LEFT_TOKEN, Token.DEFAULT_SEP_TOKEN);
        assertNotEquals("CURLY_RIGHT_TOKEN must differ from DEFAULT_SEP_TOKEN", Token.CURLY_RIGHT_TOKEN, Token.DEFAULT_SEP_TOKEN);
    }

    // ----------------------------------------------------------------------
    // Miscellaneous sanity checks
    // ----------------------------------------------------------------------
    @Test
    public void testTokenConstructorAssignsFieldsCorrectly() {
        Token t = new Token(Token.Type.LITERAL, "payload");
        assertEquals(Token.Type.LITERAL, t.type);
        assertEquals("payload", t.payload);
    }

    @Test
    public void testTokenWithEmptyPayloadString() {
        Token t = new Token(Token.Type.LITERAL, "");
        assertEquals("", t.payload);
        assertTrue(t.equals(new Token(Token.Type.LITERAL, "")));
        assertEquals(t.hashCode(), new Token(Token.Type.LITERAL, "").hashCode());
        assertThat(t.toString(), Matchers.containsString("payload=''"));
    }
}
