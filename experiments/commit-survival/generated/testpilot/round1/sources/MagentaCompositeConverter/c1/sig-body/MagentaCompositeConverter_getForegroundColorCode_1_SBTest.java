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

        // Assert: the returned code must be the magenta foreground ANSI escape sequence
        assertEquals("The foreground color code should be the magenta ANSI constant",
                ANSIConstants.MAGENTA_FG, fgCode);
        assertNotNull("The returned color code must not be null", fgCode);
        // Optional sanity check: the code should start with the ESC character
        assertTrue("The color code should start with the ESC character",
                fgCode.startsWith("\u001b"));
    }
}
