package ch.qos.logback.core.pattern.color;

import org.junit.Test;
import static org.junit.Assert.*;

public class CyanCompositeConverter_getForegroundColorCode_1_STest {

    @Test
    public void testGetForegroundColorCode() {
        // Arrange: create a converter instance (the event argument is not used)
        CyanCompositeConverter<Object> converter = new CyanCompositeConverter<>();

        // Act: invoke the protected method (accessible because the test is in the same package)
        String result = converter.getForegroundColorCode(null);

        // Assert: the method should return the ANSI color code for cyan (without the escape sequence)
        assertEquals("36", result);
    }
}
