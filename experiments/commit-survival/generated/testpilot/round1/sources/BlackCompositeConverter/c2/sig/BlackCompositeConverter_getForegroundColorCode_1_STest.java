package ch.qos.logback.core.pattern.color;

import org.junit.Test;
import static org.junit.Assert.*;

public class BlackCompositeConverter_getForegroundColorCode_1_STest {

    @Test
    public void testGetForegroundColorCode() {
        // BlackCompositeConverter is generic; the type parameter is irrelevant for this test.
        BlackCompositeConverter<Object> converter = new BlackCompositeConverter<>();

        // The protected method is accessible because this test resides in the same package.
        String colorCode = converter.getForegroundColorCode(null);

        // According to ANSI color codes, black foreground is represented by "30".
        assertEquals("30", colorCode);
    }
}
