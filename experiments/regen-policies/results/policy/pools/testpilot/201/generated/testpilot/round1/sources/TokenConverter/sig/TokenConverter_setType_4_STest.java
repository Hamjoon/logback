package ch.qos.logback.core.rolling.helper;

import ch.qos.logback.core.rolling.helper.TokenConverter;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;

public class TokenConverter_setType_4_STest {

    @Test
    public void testSetType() throws Exception {
        // Create a fresh instance
        TokenConverter tokenConverter = new TokenConverter();

        // Choose a sample type value (the actual constants are not required for the test)
        int expectedType = 7;

        // Invoke the method under test
        tokenConverter.setType(expectedType);

        // Use reflection to read the private 'type' field and verify it was set correctly
        Field typeField = TokenConverter.class.getDeclaredField("type");
        typeField.setAccessible(true);
        int actualType = (int) typeField.get(tokenConverter);

        assertEquals("The type field should be updated by setType(int)", expectedType, actualType);
    }
}
