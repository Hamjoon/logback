package ch.qos.logback.core.rolling.helper;

import org.junit.Test;
import static org.junit.Assert.*;

public class TokenConverter_getType_3_STest {

    @Test
    public void testGetType() {
        // Arrange: create a TokenConverter with a known type value.
        // The constructor (String token, int type) is public in Logback's source.
        int expectedType = 42;
        TokenConverter converter = new TokenConverter("sample-token", expectedType);

        // Act: retrieve the type via the getter.
        int actualType = converter.getType();

        // Assert: the returned type must match the one supplied to the constructor.
        assertEquals("TokenConverter#getType() should return the type passed to the constructor",
                     expectedType, actualType);
    }
}
