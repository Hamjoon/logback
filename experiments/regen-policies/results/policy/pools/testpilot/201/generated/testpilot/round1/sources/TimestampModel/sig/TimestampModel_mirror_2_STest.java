package ch.qos.logback.core.model;

import ch.qos.logback.core.model.TimestampModel;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;

public class TimestampModel_mirror_2_STest {

    @Test
    public void testMirror() throws Exception {
        // create source model and set its internal state via reflection
        TimestampModel source = new TimestampModel();
        setField(source, "pattern", "yyyy-MM-dd");
        setField(source, "timeZone", "UTC");

        // create target model (empty) and invoke the protected mirror method
        TimestampModel target = new TimestampModel();
        // mirror is protected but we are in the same package, so we can call it directly
        target.mirror(source);

        // verify that the target now contains the same values as the source
        String targetPattern = (String) getField(target, "pattern");
        String targetTimeZone = (String) getField(target, "timeZone");

        assertEquals("yyyy-MM-dd", targetPattern);
        assertEquals("UTC", targetTimeZone);
    }

    // Helper to set a private/protected field via reflection
    private static void setField(Object obj, String fieldName, Object value) throws Exception {
        Field f = obj.getClass().getDeclaredField(fieldName);
        f.setAccessible(true);
        f.set(obj, value);
    }

    // Helper to get a private/protected field via reflection
    private static Object getField(Object obj, String fieldName) throws Exception {
        Field f = obj.getClass().getDeclaredField(fieldName);
        f.setAccessible(true);
        return f.get(obj);
    }
}
