package ch.qos.logback.core.model;

import ch.qos.logback.core.model.TimestampModel;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;

/**
 * Tests for {@link TimestampModel#setTimeReference(String)}.
 */
public class TimestampModel_setTimeReference_8_STest {

    @Test
    public void testSetTimeReference() throws Exception {
        TimestampModel model = new TimestampModel();

        // First, set a non‑null value and verify it is stored correctly.
        String ref1 = "relative";
        model.setTimeReference(ref1);

        Field timeRefField = TimestampModel.class.getDeclaredField("timeReference");
        timeRefField.setAccessible(true);
        Object storedValue1 = timeRefField.get(model);
        assertEquals("The timeReference field should contain the value set via setTimeReference()", ref1, storedValue1);

        // Next, set a null value and verify the field becomes null.
        model.setTimeReference(null);
        Object storedValue2 = timeRefField.get(model);
        assertNull("The timeReference field should be null after setting null via setTimeReference()", storedValue2);
    }
}
