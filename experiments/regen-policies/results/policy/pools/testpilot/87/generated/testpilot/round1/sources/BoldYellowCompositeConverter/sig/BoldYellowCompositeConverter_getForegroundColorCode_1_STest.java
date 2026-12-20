package ch.qos.logback.core.pattern.color;

import ch.qos.logback.core.pattern.color.BoldYellowCompositeConverter;
import ch.qos.logback.core.pattern.color.ANSIConstants;
import org.junit.Test;
import static org.junit.Assert.*;

public class BoldYellowCompositeConverter_getForegroundColorCode_1_STest {

    @Test
    public void testGetForegroundColorCode() {
        // Arrange: create an instance of the converter (generic type can be Object)
        BoldYellowCompositeConverter<Object> converter = new BoldYellowCompositeConverter<>();

        // Act: invoke the protected method via reflection (since it's protected)
        String actualCode;
        try {
            java.lang.reflect.Method method = BoldYellowCompositeConverter.class
                    .getDeclaredMethod("getForegroundColorCode", Object.class);
            method.setAccessible(true);
            actualCode = (String) method.invoke(converter, (Object) null);
        } catch (Exception e) {
            throw new RuntimeException("Failed to invoke getForegroundColorCode", e);
        }

        // Assert: the returned ANSI code should be the concatenation of BOLD and YELLOW constants
        String expectedCode = ANSIConstants.BOLD + ANSIConstants.YELLOW;
        assertEquals("Foreground color code should be bold yellow", expectedCode, actualCode);
        assertNotNull("Foreground color code must not be null", actualCode);
    }
}
