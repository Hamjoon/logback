package ch.qos.logback.core.pattern.color;

import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Method;

/**
 * Test for {@link BoldBlueCompositeConverter#getForegroundColorCode(Object)}.
 * The method is protected, so we access it via reflection.
 */
public class BoldBlueCompositeConverter_getForegroundColorCode_1_STest {

    @Test
    public void testGetForegroundColorCode() throws Exception {
        // Arrange: create an instance of the converter (generic type can be Object)
        BoldBlueCompositeConverter<Object> converter = new BoldBlueCompositeConverter<>();

        // Act: invoke the protected method via reflection
        Method method = BoldBlueCompositeConverter.class
                .getDeclaredMethod("getForegroundColorCode", Object.class);
        method.setAccessible(true);
        String colorCode = (String) method.invoke(converter, (Object) null);

        // Assert: the returned code must be the concatenation of BOLD and BLUE constants
        String expected = ANSIConstants.BOLD + ANSIConstants.BLUE;
        assertEquals("Foreground color code should be BOLD + BLUE", expected, colorCode);

        // Additional sanity checks
        assertTrue("Result should contain the BOLD escape sequence",
                colorCode.contains(ANSIConstants.BOLD));
        assertTrue("Result should contain the BLUE escape sequence",
                colorCode.contains(ANSIConstants.BLUE));
    }
}
