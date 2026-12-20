package ch.qos.logback.core.rolling.helper;

import org.junit.Test;
import static org.junit.Assert.*;

import java.lang.reflect.Field;

/**
 * Tests for {@link TokenConverter#setType(int)}.
 */
public class TokenConverter_setType_4_STest {

    @Test
    public void testSetType() throws Exception {
        // Create a fresh instance of TokenConverter using the required constructor
        // The constructor expects an int (e.g., the initial type), so we pass a dummy value.
        TokenConverter tokenConverter = new TokenConverter(0);

        // Choose an arbitrary type value (the actual constant values are not important for this test)
        int expectedType = 7;

        // Invoke the method under test
        tokenConverter.setType(expectedType);

        // Use reflection to read the private 'type' field that setType should have modified
        Field typeField = TokenConverter.class.getDeclaredField("type");
        typeField.setAccessible(true);
        int actualType = (int) typeField.get(tokenConverter);

        // Verify that the internal state matches the value supplied to setType
        assertEquals("TokenConverter#setType should store the supplied type value", expectedType, actualType);
    }
}
