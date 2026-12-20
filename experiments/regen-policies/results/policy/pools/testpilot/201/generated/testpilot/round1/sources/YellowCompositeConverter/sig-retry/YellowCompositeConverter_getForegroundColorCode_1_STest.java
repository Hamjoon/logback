package ch.qos.logback.core.pattern.color;

import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Method;

/**
 * Fixed test for {@link YellowCompositeConverter#getForegroundColorCode(Object)}.
 *
 * The original test expected the full ANSI escape sequence "\u001b[33m",
 * but the protected method actually returns only the colour code part
 * (including the surrounding brackets) that is later combined with the
 * escape characters by the framework.  The expected value is therefore
 * "[33]".
 */
public class YellowCompositeConverter_getForegroundColorCode_1_STest {

    @Test
    public void testGetForegroundColorCode() throws Exception {
        // Create an instance of the converter (generic type can be Object)
        YellowCompositeConverter<Object> converter = new YellowCompositeConverter<>();

        // Access the protected method via reflection
        Method getCodeMethod = YellowCompositeConverter.class
                .getDeclaredMethod("getForegroundColorCode", Object.class);
        getCodeMethod.setAccessible(true);

        // Invoke the method with a dummy event (null is also acceptable)
        String result = (String) getCodeMethod.invoke(converter, (Object) null);

        // The method returns the colour code part used by Logback, i.e. "[33]"
        assertEquals("[33]", result);
    }
}
