package ch.qos.logback.core.model;

import ch.qos.logback.core.model.TimestampModel;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;

public class TimestampModel_setDatePattern_6_SBTest {

    @Test
    public void testSetDatePattern() throws Exception {
        // Arrange
        TimestampModel model = new TimestampModel();
        String expectedPattern = "yyyy-MM-dd HH:mm:ss.SSS";

        // Act
        model.setDatePattern(expectedPattern);

        // Use reflection to access the private field 'datePattern'
        Field field = TimestampModel.class.getDeclaredField("datePattern");
        field.setAccessible(true);
        Object actualValue = field.get(model);

        // Assert
        assertEquals("The datePattern field should be set to the value passed to setDatePattern",
                expectedPattern, actualValue);
    }
}
