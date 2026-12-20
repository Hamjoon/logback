package ch.qos.logback.core.pattern.color;

import ch.qos.logback.core.pattern.color.WhiteCompositeConverter;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Method;

public class WhiteCompositeConverter_getForegroundColorCode_1_STest {

    @Test
    public void testGetForegroundColorCode() throws Exception {
        // Create an instance of the converter (generic type can be Object)
        WhiteCompositeConverter<Object> converter = new WhiteCompositeConverter<>();

        // Use reflection to access the protected method
        Method method = WhiteCompositeConverter.class
                .getDeclaredMethod("getForegroundColorCode", Object.class);
        method.setAccessible(true);

        // Invoke the method with a null event (the implementation does not use the event)
        String result = (String) method.invoke(converter, (Object) null);

        // Verify that the returned ANSI color code for white is "37"
        assertEquals("37", result);
    }
}
