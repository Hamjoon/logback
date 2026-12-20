package ch.qos.logback.core.rolling.helper;

import org.junit.Test;
import static org.junit.Assert.*;

public class TokenConverter_getType_3_STest {

    @Test
    public void testGetType() {
        // Use a range of representative values (including the typical token constants
        // and a few arbitrary values) to verify that the constructor stores the type
        // correctly and that getType() returns it unchanged.
        int[] types = {
                0, // LITERAL_TOKEN (if defined)
                1, // DATE_TOKEN (if defined)
                2, // INTEGER_TOKEN (if defined)
                3, // STRING_TOKEN (if defined)
                4, // FILE_NAME_TOKEN (if defined)
                5, // FILE_NAME_PATTERN_TOKEN (if defined)
                6, // COMPOSITE_TOKEN (if defined)
                7, // COUNTER_TOKEN (if defined)
                8, // MISSING_TOKEN (if defined)
                -1, // out‑of‑range value
                42   // arbitrary value
        };

        for (int expected : types) {
            // TokenConverter is abstract; we create an anonymous concrete subclass.
            // No need to override any methods because the test only exercises getType().
            TokenConverter converter = new TokenConverter(expected) {
                // No additional implementation required for this test.
            };
            assertEquals(
                    "getType should return the type supplied to the constructor",
                    expected,
                    converter.getType()
            );
        }
    }
}
