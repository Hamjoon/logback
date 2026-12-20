package ch.qos.logback.core.model;

import ch.qos.logback.core.model.TimestampModel;
import org.junit.Test;
import static org.junit.Assert.*;

import java.lang.reflect.Field;

public class TimestampModel_getDatePattern_5_SBTest {

    @Test
    public void testGetDatePattern() throws Exception {
        // Arrange: create a TimestampModel instance and inject a known pattern
        TimestampModel model = new TimestampModel();

        // The field 'datePattern' is package‑private or private; use reflection to set it.
        Field datePatternField = TimestampModel.class.getDeclaredField("datePattern");
        datePatternField.setAccessible(true);
        String expectedPattern = "yyyy-MM-dd HH:mm:ss.SSS";
        datePatternField.set(model, expectedPattern);

        // Act: retrieve the pattern via the getter
        String actualPattern = model.getDatePattern();

        // Assert: the getter should return the value we injected
        assertEquals("The date pattern returned by getDatePattern() should match the injected value",
                     expectedPattern, actualPattern);
    }
}
