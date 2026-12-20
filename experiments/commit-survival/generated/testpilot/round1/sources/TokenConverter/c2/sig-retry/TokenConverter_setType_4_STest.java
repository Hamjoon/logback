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
        // Arrange: create a fresh TokenConverter instance using the required constructor.
        // The constructor of TokenConverter expects an int (the initial type), so we provide a dummy value.
        TokenConverter tokenConverter = new TokenConverter(0);

        // Act: set a specific type value.
        int expectedType = 42;
        tokenConverter.setType(expectedType);

        // Assert: the private 'type' field should now contain the value we set.
        Field typeField = TokenConverter.class.getDeclaredField("type");
        typeField.setAccessible(true);
        int actualType = typeField.getInt(tokenConverter);
        assertEquals("TokenConverter#setType should store the supplied value in the 'type' field",
                     expectedType, actualType);
    }
}
