package ch.qos.logback.core.rolling.helper;

import ch.qos.logback.core.rolling.helper.TokenConverter;
import org.junit.Test;
import static org.junit.Assert.*;

public class TokenConverter_getType_3_STest {

    @Test
    public void testGetType() {
        // Verify that the concrete implementation of getType() returns the value
        // stored in the protected 'type' field for a variety of token types.
        int[] tokenTypes = new int[] {
                TokenConverter.LITERAL_TOKEN,
                TokenConverter.DATE_TOKEN,
                TokenConverter.INTEGER_TOKEN,
                TokenConverter.STRING_TOKEN
        };

        for (int expected : tokenTypes) {
            TokenConverter converter = new TokenConverter() {
                {
                    // Directly set the protected field defined in TokenConverter.
                    this.type = expected;
                }
            };
            assertEquals("Token type should be " + expected, expected, converter.getType());
        }
    }
}
