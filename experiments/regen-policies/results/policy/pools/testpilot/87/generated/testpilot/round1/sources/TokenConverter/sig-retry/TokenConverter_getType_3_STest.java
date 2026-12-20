package ch.qos.logback.core.rolling.helper;

import org.junit.Test;
import static org.junit.Assert.*;

public class TokenConverter_getType_3_STest {

    @Test
    public void testGetType() {
        // Verify that the concrete implementation of getType() returns the value
        // supplied to the protected constructor for a variety of token types.
        // The actual token type constants are not required for this test; we
        // simply use a set of representative integer values.
        int[] tokenTypes = new int[] {0, 1, 2, 3};

        for (int expected : tokenTypes) {
            TokenConverter converter = new TokenConverter(expected) {
                // No additional behaviour needed for the test.
            };
            assertEquals("Token type should be " + expected, expected, converter.getType());
        }
    }
}
