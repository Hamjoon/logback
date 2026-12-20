package ch.qos.logback.core.pattern.color;

import ch.qos.logback.core.pattern.color.BlackCompositeConverter;
import org.junit.Test;
import static org.junit.Assert.*;

public class BlackCompositeConverter_getForegroundColorCode_1_STest {

    @Test
    public void testGetForegroundColorCode() {
        // BlackCompositeConverter does not use the event argument for determining the color,
        // so we can safely pass null.
        BlackCompositeConverter<Object> converter = new BlackCompositeConverter<>();
        String colorCode = converter.getForegroundColorCode(null);
        // ANSI escape code for black foreground is ESC[30m (ESC = \u001b)
        assertEquals("\u001b[30m", colorCode);
    }
}
