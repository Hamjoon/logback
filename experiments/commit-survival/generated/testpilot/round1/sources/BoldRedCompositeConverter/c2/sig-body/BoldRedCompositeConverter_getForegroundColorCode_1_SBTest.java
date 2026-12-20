package ch.qos.logback.core.pattern.color;

import ch.qos.logback.core.pattern.color.BoldRedCompositeConverter;
import ch.qos.logback.core.pattern.color.ANSIConstants;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Method;

public class BoldRedCompositeConverter_getForegroundColorCode_1_SBTest {

    @Test
    public void testGetForegroundColorCode() throws Exception {
        // Create a concrete instance of the abstract class (convert method not used here)
        BoldRedCompositeConverter<Object> converter = new BoldRedCompositeConverter<Object>() {
            @Override
            public String convert(Object event) {
                return null; // not relevant for this test
            }
        };

        // Access the protected method via reflection
        Method method = BoldRedCompositeConverter.class.getDeclaredMethod("getForegroundColorCode", Object.class);
        method.setAccessible(true);
        String result = (String) method.invoke(converter, (Object) null);

        // Expected ANSI code: bold + red foreground
        String expected = ANSIConstants.BOLD + ANSIConstants.RED_FG;
        assertEquals("The foreground color code should be bold red", expected, result);
    }
}
