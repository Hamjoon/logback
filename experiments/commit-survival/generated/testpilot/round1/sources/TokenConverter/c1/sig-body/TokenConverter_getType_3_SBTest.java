package ch.qos.logback.core.rolling.helper;

import org.junit.Test;
import static org.junit.Assert.*;

public class TokenConverter_getType_3_SBTest {

    @Test
    public void testGetType() {
        // All token type constants defined in TokenConverter
        int[] tokenTypes = new int[] {
                TokenConverter.LITERAL_TOKEN,
                TokenConverter.DATE_TOKEN,
                TokenConverter.INTEGER_TOKEN,
                TokenConverter.STRING_TOKEN,
                TokenConverter.FILE_NAME_TOKEN,
                TokenConverter.FILE_NAME_PATTERN_TOKEN,
                TokenConverter.COUNTER_TOKEN,
                TokenConverter.COMPOSITE_TOKEN,
                TokenConverter.MISSING_TOKEN
        };

        for (int expectedType : tokenTypes) {
            // TokenConverter may be abstract; an anonymous subclass works for both abstract and concrete cases
            TokenConverter tokenConverter = new TokenConverter(expectedType) {};
            assertEquals("TokenConverter#getType() should return the type supplied to the constructor",
                    expectedType, tokenConverter.getType());
        }
    }
}
