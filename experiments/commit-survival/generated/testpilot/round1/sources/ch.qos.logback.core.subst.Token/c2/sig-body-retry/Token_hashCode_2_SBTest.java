package ch.qos.logback.core.subst;

import org.junit.Test;
import static org.junit.Assert.*;

public class Token_hashCode_2_SBTest {

    @Test
    public void testHashCode() {
        // both fields null
        Token tokenBothNull = new Token(null, null);
        int expectedBothNull = 0;
        assertEquals("Hash code with both fields null should be 0",
                expectedBothNull, tokenBothNull.hashCode());

        // type non‑null, payload null
        Token.Type type = Token.Type.LITERAL;          // any valid enum constant
        Token tokenTypeOnly = new Token(type, null);
        int expectedTypeOnly = (type != null ? type.hashCode() : 0);
        expectedTypeOnly = 31 * expectedTypeOnly + 0;
        assertEquals("Hash code with only type set is incorrect",
                expectedTypeOnly, tokenTypeOnly.hashCode());

        // type null, payload non‑null
        String payload = "myPayload";
        Token tokenPayloadOnly = new Token(null, payload);
        int expectedPayloadOnly = 0;
        expectedPayloadOnly = 31 * expectedPayloadOnly + (payload != null ? payload.hashCode() : 0);
        assertEquals("Hash code with only payload set is incorrect",
                expectedPayloadOnly, tokenPayloadOnly.hashCode());

        // both fields non‑null
        Token tokenBoth = new Token(type, payload);
        int expectedBoth = (type != null ? type.hashCode() : 0);
        expectedBoth = 31 * expectedBoth + (payload != null ? payload.hashCode() : 0);
        assertEquals("Hash code with both fields set is incorrect",
                expectedBoth, tokenBoth.hashCode());

        // consistency: multiple invocations return the same value
        int first = tokenBoth.hashCode();
        int second = tokenBoth.hashCode();
        assertEquals("hashCode should be consistent across multiple calls", first, second);
    }
}
