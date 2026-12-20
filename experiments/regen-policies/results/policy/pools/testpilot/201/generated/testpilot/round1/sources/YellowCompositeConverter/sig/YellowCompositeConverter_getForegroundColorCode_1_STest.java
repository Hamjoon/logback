package ch.qos.logback.core.pattern.color;

import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Method;

public class YellowCompositeConverter_getForegroundColorCode_1_STest {

    @Test
    public void testGetForegroundColorCode() throws Exception {
        // Create an instance of the converter (generic type can be Object)
        YellowCompositeConverter<Object> converter = new YellowCompositeConverter<>();

        // Access the protected method via reflection
        Method getCodeMethod = YellowCompositeConverter.class.getDeclaredMethod("getForegroundColorCode", Object.class);
        getCodeMethod.setAccessible(true);

        // Invoke the method with a dummy event (null is also acceptable)
        String result = (String) getCodeMethod.invoke(converter, (Object) null);

        // The ANSI escape code for yellow foreground is "\u001b[33m"
        assertEquals("\u001b[33m", result);
    }
}
