package ch.qos.logback.core.pattern.color;

import ch.qos.logback.core.pattern.color.MagentaCompositeConverter;
import ch.qos.logback.core.pattern.color.ANSIConstants;
import org.junit.Test;
import static org.junit.Assert.*;

public class MagentaCompositeConverter_getForegroundColorCode_1_SBTest {

    @Test
    public void testGetForegroundColorCode() {
        // Arrange: create a converter instance (type parameter can be any Object)
        MagentaCompositeConverter<Object> converter = new MagentaCompositeConverter<>();

        // Act: invoke the protected method (accessible because the test class is in the same package)
        String fgCode = converter.getForegroundColorCode(new Object());

        // Assert: the returned code must be exactly the magenta foreground ANSI constant
        assertNotNull("The returned color code must not be null", fgCode);
        assertEquals("The foreground color code should be the magenta ANSI constant",
                ANSIConstants.MAGENTA_FG, fgCode);
        // Optional sanity check: the code should consist only of digits (as defined in ANSIConstants)
        assertTrue("The color code should consist only of digits",
                fgCode.matches("\\d+"));
    }
}
