package ch.qos.logback.core.rolling.helper;

import org.junit.Test;
import static org.junit.Assert.*;

public class TokenConverter_getNext_1_SBTest {

    @Test
    public void testGetNext() {
        // Create a concrete TokenConverter instance via an anonymous subclass
        TokenConverter first = new TokenConverter("first") {
            @Override
            public String convert(String input) {
                // simple pass‑through implementation for testing purposes
                return input;
            }
        };

        // By default the next reference should be null
        assertNull("Initially, next should be null", first.getNext());

        // Create a second TokenConverter instance
        TokenConverter second = new TokenConverter("second") {
            @Override
            public String convert(String input) {
                return input;
            }
        };

        // Link the first converter to the second
        first.setNext(second);

        // Verify that getNext returns the instance that was set
        assertSame("getNext should return the TokenConverter set via setNext", second, first.getNext());
    }
}
