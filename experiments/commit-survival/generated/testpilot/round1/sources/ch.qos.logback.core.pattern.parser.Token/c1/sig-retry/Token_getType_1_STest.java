package ch.qos.logback.core.pattern.parser;

import org.junit.Test;
import static org.junit.Assert.*;

public class Token_getType_1_STest {

    @Test
    public void testGetType() {
        // Use the numeric token type values directly. These correspond to the
        // internal constants defined in Token (LITERAL = 0, LEFT_PAREN = 1, etc.).
        int[] types = {
                0, // LITERAL
                1, // LEFT_PAREN
                2, // RIGHT_PAREN
                3, // COMPOSITE
                4, // FORMAT_MODIFIER
                5  // CONVERTER
        };
        String[] values = {
                "some literal",
                "(",
                ")",
                "composite",
                "%5p",
                "converter"
        };

        // Verify that getType() returns the exact type supplied to the constructor.
        for (int i = 0; i < types.length; i++) {
            Token token = new Token(types[i], values[i]);
            assertEquals("Unexpected token type for index " + i, types[i], token.getType());
        }
    }
}
