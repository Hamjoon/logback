package ch.qos.logback.core.rolling.helper;

import org.junit.Test;
import static org.junit.Assert.*;

public class TokenConverter_getNext_1_STest {

    @Test
    public void testGetNext() throws Exception {
        // TokenConverter requires an int argument (e.g., token type). Use a dummy value.
        TokenConverter first = new TokenConverter(0);
        assertNull("Initially, getNext() should return null", first.getNext());

        TokenConverter second = new TokenConverter(0);

        // Use reflection to set the private 'next' field of the first instance
        java.lang.reflect.Field nextField = TokenConverter.class.getDeclaredField("next");
        nextField.setAccessible(true);
        nextField.set(first, second);

        // Verify that getNext() now returns the second instance
        assertSame("After setting, getNext() should return the assigned TokenConverter", second, first.getNext());
    }
}
