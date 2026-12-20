package ch.qos.logback.core.rolling.helper;

import ch.qos.logback.core.rolling.helper.TokenConverter;
import org.junit.Test;
import static org.junit.Assert.*;

public class TokenConverter_getNext_1_STest {

    @Test
    public void testGetNext() {
        // TokenConverter without a next should return null
        TokenConverter solo = new TokenConverter("solo");
        assertNull("Expected getNext() to return null when no next token is set", solo.getNext());

        // Link two TokenConverter instances and verify getNext() returns the linked instance
        TokenConverter first = new TokenConverter("first");
        TokenConverter second = new TokenConverter("second");
        first.setNext(second);

        assertSame("Expected getNext() to return the token set via setNext()", second, first.getNext());

        // Ensure that the second token's next is still null (no further linking)
        assertNull("Expected second token's getNext() to be null when not set", second.getNext());
    }
}
