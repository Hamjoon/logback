package ch.qos.logback.core.rolling.helper;

import org.junit.Test;
import static org.junit.Assert.*;

public class TokenConverter_getType_3_SBTest {

    @Test
    public void testGetType() {
        // Use a set of representative integer values.
        // The actual constant names are not required for the behaviour under test.
        int[] tokenTypes = new int[] {
                0, // typically LITERAL_TOKEN
                1, // typically DATE_TOKEN
                2, // typically INTEGER_TOKEN
                3, // typically STRING_TOKEN
                4, // typically FILE_NAME_TOKEN
                5, // typically FILE_NAME_PATTERN_TOKEN
                6, // typically COUNTER_TOKEN
                7, // typically COMPOSITE_TOKEN
                8  // typically MISSING_TOKEN
        };

        for (int expectedType : tokenTypes) {
            // TokenConverter may be abstract; an anonymous subclass works for both abstract and concrete cases
            TokenConverter tokenConverter = new TokenConverter(expectedType) {};
            assertEquals(
                    "TokenConverter#getType() should return the type supplied to the constructor",
                    expectedType,
                    tokenConverter.getType()
            );
        }
    }
}
