package ch.qos.logback.core.model;

import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;

public class TimestampModel_setDatePattern_6_SBTest {

    @Test
    public void testSetDatePattern() throws Exception {
        TimestampModel model = new TimestampModel();

        // first, set a non‑null pattern and verify the internal field
        String pattern1 = "yyyy-MM-dd HH:mm:ss.SSS";
        model.setDatePattern(pattern1);

        Field field = TimestampModel.class.getDeclaredField("datePattern");
        field.setAccessible(true);
        Object value = field.get(model);
        assertEquals("The datePattern field should contain the value set via setDatePattern",
                     pattern1, value);

        // second, set a null pattern and verify the field becomes null
        model.setDatePattern(null);
        assertNull("The datePattern field should be null after setting a null pattern",
                   field.get(model));
    }
}
