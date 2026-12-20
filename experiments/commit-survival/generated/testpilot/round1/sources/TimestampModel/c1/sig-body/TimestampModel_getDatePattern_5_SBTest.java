package ch.qos.logback.core.model;

import ch.qos.logback.core.model.TimestampModel;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;

public class TimestampModel_getDatePattern_5_SBTest {

    @Test
    public void testGetDatePattern() throws Exception {
        // Arrange: create a fresh instance
        TimestampModel model = new TimestampModel();

        // Assert default state (no pattern set yet)
        assertNull("Date pattern should be null before any assignment", model.getDatePattern());

        // Act: inject a known pattern via reflection (covers the private field)
        String expectedPattern = "yyyy-MM-dd HH:mm:ss";
        Field datePatternField = TimestampModel.class.getDeclaredField("datePattern");
        datePatternField.setAccessible(true);
        datePatternField.set(model, expectedPattern);

        // Assert: getDatePattern should now return the injected value
        assertEquals("getDatePattern should return the value assigned to datePattern",
                     expectedPattern, model.getDatePattern());
    }
}
