package ch.qos.logback.core.pattern.color;

import ch.qos.logback.core.pattern.color.CyanCompositeConverter;
import org.junit.Test;
import static org.junit.Assert.*;

public class CyanCompositeConverter_getForegroundColorCode_1_STest {

    @Test
    public void testGetForegroundColorCode() {
        // Arrange: create a converter instance (event is not used by the method)
        CyanCompositeConverter<Object> converter = new CyanCompositeConverter<>();

        // Act: invoke the protected method (accessible because the test is in the same package)
        String result = converter.getForegroundColorCode(null);

        // Assert: the method should return the ANSI escape code for cyan foreground
        assertEquals("\u001b[36m", result);
    }
}
