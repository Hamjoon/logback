package ch.qos.logback.core.pattern.parser;

import ch.qos.logback.core.pattern.parser.Token;
import org.junit.Test;
import static org.junit.Assert.*;

public class Token_getType_1_STest {

    @Test
    public void testGetType() {
        // Define a set of representative token types and corresponding dummy values.
        int[] types = {
                Token.LITERAL,
                Token.LEFT_PAREN,
                Token.RIGHT_PAREN,
                Token.COMPOSITE,
                Token.FORMAT_MODIFIER,
                Token.CONVERTER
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
