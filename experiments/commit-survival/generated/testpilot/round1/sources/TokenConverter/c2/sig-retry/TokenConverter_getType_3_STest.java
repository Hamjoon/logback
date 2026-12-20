package ch.qos.logback.core.rolling.helper;

import org.junit.Test;
import static org.junit.Assert.*;

public class TokenConverter_getType_3_STest {

    @Test
    public void testGetType() {
        // Create concrete instances of the abstract TokenConverter using anonymous classes.
        TokenConverter converterA = new TokenConverter(7) {
            @Override
            public String convert(Object event) {
                // No conversion logic needed for this test.
                return null;
            }
        };

        TokenConverter converterB = new TokenConverter(-3) {
            @Override
            public String convert(Object event) {
                return null;
            }
        };

        // Verify that getType() returns the value supplied to the constructor.
        assertEquals("The type should be the value passed to the constructor (7).", 7, converterA.getType());
        assertEquals("The type should be the value passed to the constructor (-3).", -3, converterB.getType());
    }
}
