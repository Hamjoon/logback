package ch.qos.logback.core.rolling.helper;

import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;

public class TokenConverter_setType_4_STest {

    @Test
    public void testSetType() throws Exception {
        // The TokenConverter constructor requires an initial type value.
        // Use a dummy value (e.g., 0) for construction.
        TokenConverter tokenConverter = new TokenConverter(0);

        // Choose a sample type value to set.
        int expectedType = 7;

        // Invoke the method under test.
        tokenConverter.setType(expectedType);

        // Use reflection to read the private 'type' field and verify it was set correctly.
        Field typeField = TokenConverter.class.getDeclaredField("type");
        typeField.setAccessible(true);
        int actualType = (int) typeField.get(tokenConverter);

        assertEquals("The type field should be updated by setType(int)", expectedType, actualType);
    }
}
