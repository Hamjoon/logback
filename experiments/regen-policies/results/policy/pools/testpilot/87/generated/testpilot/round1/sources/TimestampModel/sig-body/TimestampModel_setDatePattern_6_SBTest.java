package ch.qos.logback.core.model;

import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;

/**
 * Tests for {@link TimestampModel#setDatePattern(String)}.
 */
public class TimestampModel_setDatePattern_6_SBTest {

    @Test
    public void testSetDatePattern() throws Exception {
        // Arrange
        TimestampModel model = new TimestampModel();
        String expectedPattern = "yyyy-MM-dd HH:mm:ss.SSS";

        // Act
        model.setDatePattern(expectedPattern);

        // Assert – use reflection to verify the private field was updated
        Field datePatternField = TimestampModel.class.getDeclaredField("datePattern");
        datePatternField.setAccessible(true);
        Object actualValue = datePatternField.get(model);

        assertEquals("The datePattern field should contain the value passed to setDatePattern",
                     expectedPattern, actualValue);
    }
}
