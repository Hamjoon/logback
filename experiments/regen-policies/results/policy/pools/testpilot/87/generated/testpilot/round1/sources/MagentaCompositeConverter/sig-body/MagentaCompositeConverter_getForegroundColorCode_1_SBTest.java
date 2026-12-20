package ch.qos.logback.core.pattern.color;

import ch.qos.logback.core.pattern.color.MagentaCompositeConverter;
import ch.qos.logback.core.pattern.color.ANSIConstants;
import org.junit.Test;
import static org.junit.Assert.*;

public class MagentaCompositeConverter_getForegroundColorCode_1_SBTest {

    @Test
    public void testGetForegroundColorCode() {
        // Arrange: create a converter instance (generic type can be Object)
        MagentaCompositeConverter<Object> converter = new MagentaCompositeConverter<>();

        // Act: invoke the protected method (accessible because the test is in the same package)
        String result = converter.getForegroundColorCode(new Object());

        // Assert: the returned ANSI code must be the magenta foreground constant
        assertEquals(ANSIConstants.MAGENTA_FG, result);
    }
}
