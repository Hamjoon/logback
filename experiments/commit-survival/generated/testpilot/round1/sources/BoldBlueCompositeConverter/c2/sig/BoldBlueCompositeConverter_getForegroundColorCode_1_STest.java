package ch.qos.logback.core.pattern.color;

import ch.qos.logback.core.pattern.color.BoldBlueCompositeConverter;
import ch.qos.logback.core.pattern.color.ANSIConstants;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Method;

public class BoldBlueCompositeConverter_getForegroundColorCode_1_STest {

    @Test
    public void testGetForegroundColorCode() throws Exception {
        // Create an instance of the converter (generic type can be Object)
        BoldBlueCompositeConverter<Object> converter = new BoldBlueCompositeConverter<>();

        // Use reflection to access the protected method getForegroundColorCode(E)
        Method method = BoldBlueCompositeConverter.class.getDeclaredMethod("getForegroundColorCode", Object.class);
        method.setAccessible(true);

        // Invoke the method with a null event (the implementation does not use the event)
        String result = (String) method.invoke(converter, new Object[]{null});

        // Expected ANSI code: bold + blue foreground
        String expected = ANSIConstants.BOLD + ANSIConstants.BLUE_FG;

        assertEquals("The foreground color code should be bold blue", expected, result);
    }
}
