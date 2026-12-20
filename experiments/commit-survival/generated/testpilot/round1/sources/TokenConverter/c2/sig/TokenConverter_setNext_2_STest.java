package ch.qos.logback.core.rolling.helper;

import ch.qos.logback.core.rolling.helper.TokenConverter;
import org.junit.Test;
import static org.junit.Assert.*;

public class TokenConverter_setNext_2_STest {

    @Test
    public void testSetNext() {
        // Create a simple concrete TokenConverter instance (first)
        TokenConverter first = new TokenConverter() {
            @Override
            public String convert(String token) {
                // No conversion, just return null to keep it simple
                return null;
            }
        };

        // Create another concrete TokenConverter instance (second)
        TokenConverter second = new TokenConverter() {
            @Override
            public String convert(String token) {
                // Simple conversion that returns a constant string
                return "second";
            }
        };

        // Set the next converter and verify the linkage
        first.setNext(second);
        assertSame("The next TokenConverter should be set correctly", second, first.getNext());
    }
}
