package ch.qos.logback.core.pattern.color;

import org.junit.Test;
import static org.junit.Assert.*;

public class BlackCompositeConverter_getForegroundColorCode_1_STest {

    @Test
    public void testGetForegroundColorCode() {
        // BlackCompositeConverter does not use the event argument for determining the color,
        // so we can safely pass null.
        BlackCompositeConverter<Object> converter = new BlackCompositeConverter<>();
        String colorCode = converter.getForegroundColorCode(null);
        // The converter returns only the numeric ANSI code (without ESC and 'm').
        assertEquals("30", colorCode);
    }
}
