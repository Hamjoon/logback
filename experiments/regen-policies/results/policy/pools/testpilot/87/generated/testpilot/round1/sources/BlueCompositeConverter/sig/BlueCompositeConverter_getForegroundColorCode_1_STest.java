package ch.qos.logback.core.pattern.color;

import org.junit.Test;
import static org.junit.Assert.*;

public class BlueCompositeConverter_getForegroundColorCode_1_STest {

    @Test
    public void testGetForegroundColorCode() {
        // Create an instance of the converter (type parameter is irrelevant for this test)
        BlueCompositeConverter<Object> converter = new BlueCompositeConverter<>();

        // The method does not depend on the event, so we can pass null
        String result = converter.getForegroundColorCode(null);

        // Expected ANSI escape code for blue foreground (Logback's definition)
        String expected = "\u001b[34m";

        assertEquals("The foreground color code for blue should match the ANSI definition.", expected, result);
    }
}
