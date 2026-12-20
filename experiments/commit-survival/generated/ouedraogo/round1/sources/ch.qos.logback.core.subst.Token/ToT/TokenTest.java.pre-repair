package ch.qos.logback.core.subst;

import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class TokenTest {

    /* ==================== equals() tests ==================== */

    @Test
    public void equals_sameInstance_returnsTrue() {
        Token token = new Token(Token.Type.LITERAL, "payload");
        assertTrue(token.equals(token));
    }

    @Test
    public void equals_nullObject_returnsFalse() {
        Token token = new Token(Token.Type.LITERAL, "payload");
        assertFalse(token.equals(null));
    }

    @Test
    public void equals_differentClass_returnsFalse() {
        Token token = new Token(Token.Type.LITERAL, "payload");
        assertFalse(token.equals("not a token"));
    }

    @Test
    public void equals_sameTypeAndPayload_returnsTrue() {
        Token t1 = new Token(Token.Type.START, null);
        Token t2 = new Token(Token.Type.START, null);
        assertEquals(t1, t2);
    }

    @Test
    public void equals_differentType_returnsFalse() {
        Token t1 = new Token(Token.Type.CURLY_LEFT, null);
        Token t2 = new Token(Token.Type.CURLY_RIGHT, null);
        assertNotEquals(t1, t2);
    }

    @Test
    public void equals_sameTypeDifferentPayload_returnsFalse() {
        Token t1 = new Token(Token.Type.LITERAL, "foo");
        Token t2 = new Token(Token.Type.LITERAL, "bar");
        assertNotEquals(t1, t2);
    }

    @Test
    public void equals_nullPayloadVsNonNullPayload_returnsFalse() {
        Token t1 = new Token(Token.Type.LITERAL, null);
        Token t2 = new Token(Token.Type.LITERAL, "something");
        assertNotEquals(t1, t2);
    }

    @Test
    public void equals_bothPayloadNullAndSameType_returnsTrue() {
        Token t1 = new Token(Token.Type.LITERAL, null);
        Token t2 = new Token(Token.Type.LITERAL, null);
        assertEquals(t1, t2);
    }

    @Test
    public void equals_nullTypeBothNullPayload_returnsTrue() {
        Token t1 = new Token(null, null);
        Token t2 = new Token(null, null);
        assertEquals(t1, t2);
    }

    @Test
    public void equals_oneNullTypeOtherNonNull_returnsFalse() {
        Token t1 = new Token(null, null);
        Token t2 = new Token(Token.Type.DEFAULT, null);
        assertNotEquals(t1, t2);
    }

    /* ==================== hashCode() tests ==================== */

    @Test
    public void hashCode_consistency_multipleCalls_sameResult() {
        Token token = new Token(Token.Type.DEFAULT, "x");
        int first = token.hashCode();
        int second = token.hashCode();
        assertEquals(first, second);
    }

    @Test
    public void hashCode_equalObjects_sameHashCode() {
        Token t1 = new Token(Token.Type.LITERAL, "same");
        Token t2 = new Token(Token.Type.LITERAL, "same");
        assertEquals(t1, t2);
        assertEquals(t1.hashCode(), t2.hashCode());
    }

    @Test
    public void hashCode_differentObjects_differentHashCodePossibly() {
        Token t1 = new Token(Token.Type.LITERAL, "a");
        Token t2 = new Token(Token.Type.LITERAL, "b");
        // Not a strict requirement, but collisions are unlikely for these values
        assertNotEquals(t1.hashCode(), t2.hashCode());
    }

    @Test
    public void hashCode_nullFields_handlesGracefully() {
        Token token = new Token(null, null);
        // Should not throw NPE
        int hash = token.hashCode();
        // Hash of null type is 0, null payload is 0 => result 0
        assertEquals(0, hash);
    }

    /* ==================== toString() tests ==================== */

    @Test
    public void toString_withPayload_containsPayload() {
        Token token = new Token(Token.Type.CURLY_LEFT, "myPayload");
        String str = token.toString();
        assertThat(str, containsString("type=CURLY_LEFT"));
        assertThat(str, containsString("payload='myPayload'"));
        assertThat(str, startsWith("Token{"));
        assertThat(str, endsWith("}"));
    }

    @Test
    public void toString_withoutPayload_omitsPayloadSection() {
        Token token = new Token(Token.Type.CURLY_RIGHT, null);
        String str = token.toString();
        assertThat(str, containsString("type=CURLY_RIGHT"));
        assertThat(str, not(containsString("payload=")));
        assertThat(str, startsWith("Token{"));
        assertThat(str, endsWith("}"));
    }

    @Test
    public void toString_nullTypeHandlesGracefully() {
        Token token = new Token(null, "p");
        String str = token.toString();
        assertThat(str, containsString("type=null"));
        assertThat(str, containsString("payload='p'"));
    }

    @Test
    public void toString_nullTypeAndNullPayload() {
        Token token = new Token(null, null);
        String str = token.toString();
        assertThat(str, containsString("type=null"));
        assertThat(str, not(containsString("payload=")));
    }

    /* ==================== static token instances ==================== */

    @Test
    public void staticTokens_areSingletons_andEqualToNewInstances() {
        Token start1 = Token.START_TOKEN;
        Token start2 = new Token(Token.Type.START, null);
        assertSame(start1, Token.START_TOKEN); // identity
        assertEquals(start1, start2);
        assertEquals(start1.hashCode(), start2.hashCode());

        Token left1 = Token.CURLY_LEFT_TOKEN;
        Token left2 = new Token(Token.Type.CURLY_LEFT, null);
        assertSame(left1, Token.CURLY_LEFT_TOKEN);
        assertEquals(left1, left2);

        Token right1 = Token.CURLY_RIGHT_TOKEN;
        Token right2 = new Token(Token.Type.CURLY_RIGHT, null);
        assertSame(right1, Token.CURLY_RIGHT_TOKEN);
        assertEquals(right1, right2);

        Token def1 = Token.DEFAULT_SEP_TOKEN;
        Token def2 = new Token(Token.Type.DEFAULT, null);
        assertSame(def1, Token.DEFAULT_SEP_TOKEN);
        assertEquals(def1, def2);
    }
}
