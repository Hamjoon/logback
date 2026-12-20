package ch.qos.logback.core.rolling.helper;

import ch.qos.logback.core.rolling.helper.TokenConverter;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;

/**
 * Tests for {@link TokenConverter#setType(int)}.
 */
public class TokenConverter_setType_4_SBTest {

    @Test
    public void testSetType() throws Exception {
        // Arrange: create a fresh TokenConverter instance using the required constructor.
        // The actual initial value does not matter for this test, so we pass 0.
        TokenConverter converter = new TokenConverter(0);

        // Act: set the internal type field to a known value.
        int expectedType = 42;
        converter.setType(expectedType);

        // Assert: use reflection to read the private 'type' field and verify it was set.
        Field typeField = TokenConverter.class.getDeclaredField("type");
        typeField.setAccessible(true);
        int actualType = (int) typeField.get(converter);
        assertEquals("The type field should be set to the value passed to setType()", expectedType, actualType);
    }
}
