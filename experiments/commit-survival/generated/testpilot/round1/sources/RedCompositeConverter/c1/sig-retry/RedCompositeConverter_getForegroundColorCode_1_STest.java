package ch.qos.logback.core.pattern.color;

import ch.qos.logback.core.pattern.color.RedCompositeConverter;
import org.junit.Test;
import static org.junit.Assert.*;

public class RedCompositeConverter_getForegroundColorCode_1_STest {

    @Test
    public void testGetForegroundColorCode() {
        // Arrange: create a converter instance (event type can be Object)
        RedCompositeConverter<Object> converter = new RedCompositeConverter<>();

        // Act: invoke the protected method (accessible because the test is in the same package)
        String colorCode = converter.getForegroundColorCode(new Object());

        // Assert: the returned code should be the ANSI red foreground code without the ESC sequence
        assertEquals("31", colorCode);
    }
}
