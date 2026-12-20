package ch.qos.logback.core.rolling.helper;

import org.junit.Test;
import static org.junit.Assert.*;

public class TokenConverter_getType_3_STest {

    @Test
    public void testGetType() {
        // Create a concrete instance of the abstract TokenConverter using an anonymous class.
        TokenConverter converterA = new TokenConverter(7, "tokenA") {
            @Override
            public String convert(String s) {
                // No conversion logic needed for this test.
                return null;
            }
        };

        TokenConverter converterB = new TokenConverter(-3, "tokenB") {
            @Override
            public String convert(String s) {
                return null;
            }
        };

        // Verify that getType() returns the value supplied to the constructor.
        assertEquals("The type should be the value passed to the constructor (7).", 7, converterA.getType());
        assertEquals("The type should be the value passed to the constructor (-3).", -3, converterB.getType());
    }
}
