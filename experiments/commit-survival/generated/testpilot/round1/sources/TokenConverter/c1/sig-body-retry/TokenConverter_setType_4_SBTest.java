package ch.qos.logback.core.rolling.helper;

import org.junit.Test;
import java.lang.reflect.Field;
import static org.junit.Assert.*;

public class TokenConverter_setType_4_SBTest {

    @Test
    public void testSetType() throws Exception {
        // TokenConverter does not have a no‑arg constructor; it requires an int argument.
        // Passing 0 matches the expected default value for the 'type' field.
        TokenConverter tokenConverter = new TokenConverter(0);

        // Access the private 'type' field via reflection
        Field typeField = TokenConverter.class.getDeclaredField("type");
        typeField.setAccessible(true);

        // Verify the initial value (should be the value supplied to the constructor)
        int initialValue = (int) typeField.get(tokenConverter);
        assertEquals("Initial type should be the constructor argument (0)", 0, initialValue);

        // Set a new type value
        int newType = 7;
        tokenConverter.setType(newType);

        // Verify that the field was updated correctly
        int updatedValue = (int) typeField.get(tokenConverter);
        assertEquals("Type should be updated to the value passed to setType()", newType, updatedValue);
    }
}
