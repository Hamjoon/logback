package ch.qos.logback.core.rolling.helper;

import ch.qos.logback.core.rolling.helper.TokenConverter;
import org.junit.Test;
import static org.junit.Assert.*;

public class TokenConverter_getNext_1_STest {

    @Test
    public void testGetNext() throws Exception {
        // Create a TokenConverter instance and verify that its next reference is initially null
        TokenConverter first = new TokenConverter();
        assertNull("Initially, getNext() should return null", first.getNext());

        // Create a second TokenConverter instance
        TokenConverter second = new TokenConverter();

        // Use reflection to set the private 'next' field of the first instance
        java.lang.reflect.Field nextField = TokenConverter.class.getDeclaredField("next");
        nextField.setAccessible(true);
        nextField.set(first, second);

        // Verify that getNext() now returns the second instance
        assertSame("After setting, getNext() should return the assigned TokenConverter", second, first.getNext());
    }
}
