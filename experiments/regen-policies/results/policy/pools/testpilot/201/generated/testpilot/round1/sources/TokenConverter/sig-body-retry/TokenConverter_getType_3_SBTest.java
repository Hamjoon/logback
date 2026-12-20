package ch.qos.logback.core.rolling.helper;

import ch.qos.logback.core.rolling.helper.TokenConverter;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;

/**
 * Tests the {@link TokenConverter#getType()} method.
 *
 * The test creates a {@link TokenConverter} instance, injects a known value
 * into its private {@code type} field via reflection and verifies that
 * {@code getType()} returns the injected value.
 */
public class TokenConverter_getType_3_SBTest {

    @Test
    public void testGetType() throws Exception {
        // Arrange: create a TokenConverter instance using the required constructor
        TokenConverter tokenConverter = new TokenConverter(0);

        // Use reflection to set the private 'type' field to a known value
        Field typeField = TokenConverter.class.getDeclaredField("type");
        typeField.setAccessible(true);
        int expectedType = 12345;
        typeField.setInt(tokenConverter, expectedType);

        // Act: retrieve the type via the public getter
        int actualType = tokenConverter.getType();

        // Assert: the getter should return the value we set
        assertEquals(
                "TokenConverter#getType() should return the value stored in the 'type' field",
                expectedType,
                actualType);
    }
}
