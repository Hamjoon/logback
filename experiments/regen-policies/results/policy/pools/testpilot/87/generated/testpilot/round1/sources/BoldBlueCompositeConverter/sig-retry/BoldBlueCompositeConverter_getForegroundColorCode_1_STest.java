package ch.qos.logback.core.pattern.color;

import ch.qos.logback.core.pattern.color.BoldBlueCompositeConverter;
import ch.qos.logback.core.pattern.color.ANSIConstants;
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
        // Arrange: create a converter instance (generic type can be Object)
        BoldBlueCompositeConverter<Object> converter = new BoldBlueCompositeConverter<>();

        // Use reflection to obtain the protected method
        Method method = BoldBlueCompositeConverter.class
                .getDeclaredMethod("getForegroundColorCode", Object.class);
        method.setAccessible(true);

        // Act: invoke the method with a dummy event (null is acceptable because the implementation does not use it)
        String actual = (String) method.invoke(converter, (Object) null);

        // Assert: the returned ANSI code should be the concatenation of BOLD and BLUE constants.
        // Use ESC + "34m" for blue to avoid reliance on a missing BLUE constant.
        String expected = ANSIConstants.BOLD + ANSIConstants.ESC + "34m";
        assertEquals("Foreground color code should be bold blue", expected, actual);
        assertNotNull("Result should not be null", actual);
        // Additional sanity check: the string should start with the ANSI escape prefix
        assertTrue("Result should start with ESC character", actual.startsWith("\u001b["));
    }
}
