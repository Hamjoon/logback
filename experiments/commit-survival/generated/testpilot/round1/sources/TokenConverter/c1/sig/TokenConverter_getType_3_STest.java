package ch.qos.logback.core.rolling.helper;

import ch.qos.logback.core.rolling.helper.TokenConverter;
import org.junit.Test;
import static org.junit.Assert.*;

public class TokenConverter_getType_3_STest {

    @Test
    public void testGetType() {
        // All token type constants defined in TokenConverter
        int[] types = {
                TokenConverter.LITERAL_TOKEN,
                TokenConverter.DATE_TOKEN,
                TokenConverter.INTEGER_TOKEN,
                TokenConverter.STRING_TOKEN,
                TokenConverter.FILE_NAME_TOKEN,
                TokenConverter.FILE_NAME_PATTERN_TOKEN,
                TokenConverter.COMPOSITE_TOKEN,
                TokenConverter.COUNTER_TOKEN,
                TokenConverter.MISSING_TOKEN
        };

        for (int expected : types) {
            // Create a minimal concrete subclass of the abstract TokenConverter
            TokenConverter converter = new TokenConverter(expected) {
                @Override
                public String convert(String token) {
                    // Simple pass‑through implementation; not relevant for getType()
                    return token;
                }
            };
            // Verify that getType() returns the value supplied to the constructor
            assertEquals("getType should return the type supplied to the constructor", expected, converter.getType());
        }
    }
}
