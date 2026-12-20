package ch.qos.logback.core.pattern.color;

import ch.qos.logback.core.pattern.color.WhiteCompositeConverter;
import ch.qos.logback.core.pattern.color.ANSIConstants;
import org.junit.Test;
import static org.junit.Assert.*;

import java.lang.reflect.Method;

/**
 * Tests for {@link WhiteCompositeConverter#getForegroundColorCode(Object)}.
 */
public class WhiteCompositeConverter_getForegroundColorCode_1_SBTest {

    @Test
    public void testGetForegroundColorCode() throws Exception {
        // Create an instance of the converter (generic type is irrelevant for this test)
        WhiteCompositeConverter<Object> converter = new WhiteCompositeConverter<>();

        // Use reflection to access the protected method
        Method method = WhiteCompositeConverter.class.getDeclaredMethod("getForegroundColorCode", Object.class);
        method.setAccessible(true);

        // The method does not depend on the event, so we can pass null or any object
        String result = (String) method.invoke(converter, (Object) null);

        // Verify that the returned ANSI code matches the constant for white foreground
        assertEquals("The foreground color code should be the white ANSI constant",
                ANSIConstants.WHITE_FG, result);
    }
}
