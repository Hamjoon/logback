package ch.qos.logback.core.subst;

import org.junit.Test;
import static org.junit.Assert.*;

public class Token_hashCode_2_SBTest {

    @Test
    public void testHashCode() {
        // case 1: both fields null
        Token tNullNull = new Token(null, null);
        int expectedNullNull = 0; // (type == null ? 0 : type.hashCode()) -> 0, then 31*0 + 0
        assertEquals("HashCode with both fields null should be 0", expectedNullNull, tNullNull.hashCode());

        // case 2: type non‑null, payload null
        Token tTypeNull = new Token(Token.Type.LITERAL, null);
        int expectedTypeNull = Token.Type.LITERAL.hashCode();
        expectedTypeNull = 31 * expectedTypeNull + 0;
        assertEquals("HashCode with non‑null type and null payload is incorrect",
                expectedTypeNull, tTypeNull.hashCode());

        // case 3: type null, payload non‑null
        Token tNullPayload = new Token(null, "payload");
        int expectedNullPayload = 0;
        expectedNullPayload = 31 * expectedNullPayload + "payload".hashCode();
        assertEquals("HashCode with null type and non‑null payload is incorrect",
                expectedNullPayload, tNullPayload.hashCode());

        // case 4: both fields non‑null
        Token tBoth = new Token(Token.Type.LITERAL, "payload");
        int expectedBoth = Token.Type.LITERAL.hashCode();
        expectedBoth = 31 * expectedBoth + "payload".hashCode();
        assertEquals("HashCode with both fields non‑null is incorrect",
                expectedBoth, tBoth.hashCode());

        // case 5: two equal tokens must have identical hash codes
        Token tBothCopy = new Token(Token.Type.LITERAL, "payload");
        assertEquals("Equal tokens must have identical hash codes",
                tBoth.hashCode(), tBothCopy.hashCode());
    }
}
