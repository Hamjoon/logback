package ch.qos.logback.core.rolling.helper;

import ch.qos.logback.core.rolling.helper.TokenConverter;
import org.junit.Test;
import java.lang.reflect.Field;
import static org.junit.Assert.*;

public class TokenConverter_setType_4_SBTest {

    @Test
    public void testSetType() throws Exception {
        // Create a fresh instance
        TokenConverter tokenConverter = new TokenConverter();

        // Access the private 'type' field via reflection
        Field typeField = TokenConverter.class.getDeclaredField("type");
        typeField.setAccessible(true);

        // Verify the default value (expected to be 0 for an int field)
        int defaultValue = (int) typeField.get(tokenConverter);
        assertEquals("Default type should be 0", 0, defaultValue);

        // Set a new type value
        int newType = 7;
        tokenConverter.setType(newType);

        // Verify that the field was updated correctly
        int updatedValue = (int) typeField.get(tokenConverter);
        assertEquals("Type should be updated to the value passed to setType()", newType, updatedValue);
    }
}
