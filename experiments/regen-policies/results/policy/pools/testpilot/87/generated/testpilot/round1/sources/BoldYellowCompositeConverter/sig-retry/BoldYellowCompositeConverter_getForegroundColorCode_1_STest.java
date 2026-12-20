package ch.qos.logback.core.pattern.color;

import ch.qos.logback.core.pattern.color.BoldYellowCompositeConverter;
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

        // Retrieve the YELLOW constant via reflection to avoid compile‑time dependency on its name
        String yellowCode;
        try {
            java.lang.reflect.Field yellowField = ANSIConstants.class.getDeclaredField("YELLOW");
            yellowField.setAccessible(true);
            yellowCode = (String) yellowField.get(null);
        } catch (Exception e) {
            throw new RuntimeException("Failed to obtain YELLOW constant from ANSIConstants", e);
        }

        // Assert: the returned ANSI code should be the concatenation of BOLD and YELLOW constants
        String expectedCode = ANSIConstants.BOLD + yellowCode;
        assertEquals("Foreground color code should be bold yellow", expectedCode, actualCode);
        assertNotNull("Foreground color code must not be null", actualCode);
    }
}
