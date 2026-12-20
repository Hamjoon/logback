package ch.qos.logback.core.subst;

import ch.qos.logback.core.subst.Token;
import org.junit.Test;
import static org.junit.Assert.*;

public class Token_hashCode_2_SBTest {

    @Test
    public void testHashCode() {
        // case 1: both type and payload are non‑null
        Token token1 = new Token("type1", "payload1");
        int expected1 = "type1".hashCode();
        expected1 = 31 * expected1 + "payload1".hashCode();
        assertEquals("Hash code with non‑null type and payload should match manual calculation",
                expected1, token1.hashCode());

        // case 2: type is null, payload is non‑null
        Token token2 = new Token(null, "payloadOnly");
        int expected2 = 0; // type is null -> 0
        expected2 = 31 * expected2 + "payloadOnly".hashCode();
        assertEquals("Hash code with null type should use 0 for type part",
                expected2, token2.hashCode());

        // case 3: type is non‑null, payload is null
        Token token3 = new Token("typeOnly", null);
        int expected3 = "typeOnly".hashCode();
        expected3 = 31 * expected3 + 0; // payload is null -> 0
        assertEquals("Hash code with null payload should use 0 for payload part",
                expected3, token3.hashCode());

        // case 4: both type and payload are null
        Token token4 = new Token(null, null);
        int expected4 = 0; // both null -> result stays 0
        assertEquals("Hash code with both fields null should be 0", expected4, token4.hashCode());

        // case 5: consistency – repeated calls return the same value
        Token token5 = new Token("consistent", "value");
        int first = token5.hashCode();
        int second = token5.hashCode();
        assertEquals("hashCode should be consistent across multiple invocations", first, second);
    }
}
