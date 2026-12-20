package ch.qos.logback.core.pattern.color;

import ch.qos.logback.core.pattern.color.BoldWhiteCompositeConverter;
import ch.qos.logback.core.pattern.color.ANSIConstants;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Method;

public class BoldWhiteCompositeConverter_getForegroundColorCode_1_STest {

    @Test
    public void testGetForegroundColorCode() throws Exception {
        // Create an instance of the converter (generic type can be Object)
        BoldWhiteCompositeConverter<Object> converter = new BoldWhiteCompositeConverter<>();

        // Access the protected method via reflection
        Method getForegroundColorCodeMethod = BoldWhiteCompositeConverter.class
                .getDeclaredMethod("getForegroundColorCode", Object.class);
        getForegroundColorCodeMethod.setAccessible(true);

        // Invoke the method with a dummy event (null or any object works)
        String result = (String) getForegroundColorCodeMethod.invoke(converter, new Object());

        // Verify that the returned ANSI code matches the expected bold white code
        assertEquals(ANSIConstants.BOLD + ANSIConstants.WHITE_FG, result);
    }
}
