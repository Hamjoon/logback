package ch.qos.logback.core.pattern.color;

import ch.qos.logback.core.pattern.color.MagentaCompositeConverter;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Method;

public class MagentaCompositeConverter_getForegroundColorCode_1_STest {

    @Test
    public void testGetForegroundColorCode() throws Exception {
        // Create an instance of the converter (generic type can be Object)
        MagentaCompositeConverter<Object> converter = new MagentaCompositeConverter<>();

        // Access the protected method via reflection
        Method method = MagentaCompositeConverter.class
                .getDeclaredMethod("getForegroundColorCode", Object.class);
        method.setAccessible(true);

        // Invoke with a null event (the implementation does not use the event)
        String resultNull = (String) method.invoke(converter, new Object[] { null });
        // Invoke with a non‑null dummy event
        String resultDummy = (String) method.invoke(converter, new Object() );

        // Expected ANSI escape code for magenta foreground
        String expected = "\u001b[35m";

        assertEquals("Foreground color code should be ANSI magenta", expected, resultNull);
        assertEquals("Foreground color code should be consistent for any event", expected, resultDummy);
    }
}
