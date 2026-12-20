package ch.qos.logback.core.rolling.helper;

import org.junit.Test;
import static org.junit.Assert.*;

// The class under test: ch.qos.logback.core.rolling.helper.TokenConverter
// public TokenConverter getNext()
public class TokenConverter_getNext_1_STest {

    /**
     * Verify that {@link TokenConverter#getNext()} returns the TokenConverter
     * that was previously linked via {@link TokenConverter#setNext(TokenConverter)}.
     */
    @Test
    public void testGetNext() {
        // Create two concrete instances of TokenConverter.
        // TokenConverter is not abstract; it only needs a Token which we can pass as null for this test.
        TokenConverter first = new TokenConverter(null);
        TokenConverter second = new TokenConverter(null);

        // Link the first converter to the second.
        first.setNext(second);

        // The getNext() method should return the exact instance we linked.
        assertSame("getNext() should return the linked TokenConverter", second, first.getNext());

        // Also verify that a converter with no next returns null.
        TokenConverter third = new TokenConverter(null);
        assertNull("A newly created TokenConverter should have no next element", third.getNext());
    }
}
