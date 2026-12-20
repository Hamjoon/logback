package ch.qos.logback.core.model;

import ch.qos.logback.core.model.TimestampModel;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;

/**
 * Tests for {@link TimestampModel#setTimeReference(String)}.
 */
public class TimestampModel_setTimeReference_8_SBTest {

    @Test
    public void testSetTimeReference() throws Exception {
        // Arrange
        TimestampModel model = new TimestampModel();

        // Act & Assert 1: set a non‑null value and verify the internal field is updated.
        String ref1 = "myTimeRef";
        model.setTimeReference(ref1);
        Field timeRefField = TimestampModel.class.getDeclaredField("timeReference");
        timeRefField.setAccessible(true);
        Object actual1 = timeRefField.get(model);
        assertEquals("The timeReference field should contain the value set via setTimeReference()", ref1, actual1);

        // Act & Assert 2: set a null value and verify the internal field becomes null.
        model.setTimeReference(null);
        Object actual2 = timeRefField.get(model);
        assertNull("The timeReference field should be null after setting null via setTimeReference()", actual2);
    }
}
