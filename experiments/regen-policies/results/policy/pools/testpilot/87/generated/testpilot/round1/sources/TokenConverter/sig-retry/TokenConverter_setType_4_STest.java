package ch.qos.logback.core.rolling.helper;

import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;

/**
 * Test class for {@link TokenConverter#setType(int)}.
 * The test verifies that the private {@code type} field is correctly updated
 * when {@code setType} is invoked.
 */
public class TokenConverter_setType_4_STest {

    @Test
    public void testSetType() throws Exception {
        // Arrange: create a fresh TokenConverter instance using the required constructor
        // The constructor expects an initial type value; we can pass any int (e.g., 0).
        TokenConverter tokenConverter = new TokenConverter(0);

        // Act: set the type to a known value
        int expectedType = 1; // any arbitrary int value
        tokenConverter.setType(expectedType);

        // Assert: the private field 'type' must now contain the expected value
        Field typeField = TokenConverter.class.getDeclaredField("type");
        typeField.setAccessible(true);
        int actualType = (int) typeField.get(tokenConverter);
        assertEquals("TokenConverter#setType should store the supplied value in the 'type' field",
                     expectedType, actualType);
    }
}
