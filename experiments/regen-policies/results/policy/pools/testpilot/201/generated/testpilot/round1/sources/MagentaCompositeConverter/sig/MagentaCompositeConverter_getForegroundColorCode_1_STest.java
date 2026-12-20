package ch.qos.logback.core.pattern.color;

import org.junit.Test;
import static org.junit.Assert.*;

public class MagentaCompositeConverter_getForegroundColorCode_1_STest {

    @Test
    public void testGetForegroundColorCode() {
        // MagentaCompositeConverter is generic; the event argument is not used in the implementation.
        MagentaCompositeConverter<Object> converter = new MagentaCompositeConverter<>();
        String colorCode = converter.getForegroundColorCode(null);
        // According to ANSI color codes, magenta corresponds to 35.
        assertEquals("35", colorCode);
    }
}
