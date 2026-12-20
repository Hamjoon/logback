package ch.qos.logback.core.rolling.helper;

import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;

/**
 * Tests for {@link TokenConverter#getNext()}.
 */
public class TokenConverter_getNext_1_STest {

    @Test
    public void testGetNext() throws Exception {
        // Create two TokenConverter instances using the appropriate constructor signature
        TokenConverter first = new TokenConverter(1);
        TokenConverter second = new TokenConverter(2);

        // By default the next reference should be null
        assertNull("Initial next should be null", first.getNext());

        // Use reflection to set the private 'next' field of the first instance
        Field nextField = TokenConverter.class.getDeclaredField("next");
        nextField.setAccessible(true);
        nextField.set(first, second);

        // Verify that getNext now returns the second instance
        assertSame("getNext should return the instance set via reflection", second, first.getNext());
    }
}
