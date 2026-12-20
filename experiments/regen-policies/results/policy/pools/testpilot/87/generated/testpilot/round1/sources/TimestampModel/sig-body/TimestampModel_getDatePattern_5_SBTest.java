package ch.qos.logback.core.model;

import ch.qos.logback.core.model.TimestampModel;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;

public class TimestampModel_getDatePattern_5_SBTest {

    @Test
    public void testGetDatePattern() throws Exception {
        // Verify default state (no pattern set)
        TimestampModel defaultModel = new TimestampModel();
        assertNull("Date pattern should be null when not initialized", defaultModel.getDatePattern());

        // Inject a specific pattern via reflection (simulating a configured value)
        TimestampModel model = new TimestampModel();
        Field datePatternField = TimestampModel.class.getDeclaredField("datePattern");
        datePatternField.setAccessible(true);
        String expectedPattern = "yyyy-MM-dd HH:mm:ss.SSS";
        datePatternField.set(model, expectedPattern);

        // Verify that the getter returns the injected value
        assertEquals("Getter should return the pattern that was set", expectedPattern, model.getDatePattern());
    }
}
