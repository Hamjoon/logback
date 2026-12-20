package ch.qos.logback.core.pattern;

import ch.qos.logback.core.pattern.FormatInfo;
import org.junit.Test;
import static org.junit.Assert.*;

public class FormatInfo_setMin_7_STest {

    @Test
    public void testSetMin() {
        // Arrange
        FormatInfo formatInfo = new FormatInfo();
        int expectedMin = 12;

        // Act
        formatInfo.setMin(expectedMin);

        // Assert – use reflection to read the private 'min' field
        try {
            java.lang.reflect.Field minField = FormatInfo.class.getDeclaredField("min");
            minField.setAccessible(true);
            int actualMin = (int) minField.get(formatInfo);
            assertEquals("The min field should be set to the value passed to setMin()", expectedMin, actualMin);
        } catch (NoSuchFieldException | IllegalAccessException e) {
            fail("Unable to access the 'min' field via reflection: " + e.getMessage());
        }
    }
}
