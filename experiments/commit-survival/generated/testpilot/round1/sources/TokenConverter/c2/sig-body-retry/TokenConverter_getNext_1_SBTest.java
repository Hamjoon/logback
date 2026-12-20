package ch.qos.logback.core.rolling.helper;

import org.junit.Test;
import static org.junit.Assert.*;

public class TokenConverter_getNext_1_SBTest {

    @Test
    public void testGetNext() {
        // Create two concrete TokenConverter instances via anonymous subclasses.
        // The TokenConverter constructor requires an int argument (type), so we pass 0.
        TokenConverter first = new TokenConverter(0) {
            @Override
            public String convert(String token) {
                // Simple identity conversion – sufficient for the test.
                return token;
            }
        };
        TokenConverter second = new TokenConverter(0) {
            @Override
            public String convert(String token) {
                return token;
            }
        };

        // By default the next reference should be null.
        assertNull("Initially, next should be null", first.getNext());

        // Link the first converter to the second.
        first.setNext(second);

        // Verify that getNext returns the linked instance.
        assertSame("getNext should return the instance set via setNext", second, first.getNext());
    }
}
