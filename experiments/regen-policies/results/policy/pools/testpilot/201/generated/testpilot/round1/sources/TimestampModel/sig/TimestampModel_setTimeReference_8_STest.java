package ch.qos.logback.core.model;

import ch.qos.logback.core.model.TimestampModel;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;

/**
 * Tests for {@link TimestampModel#setTimeReference(String)}.
 * The test verifies that a valid time reference is stored correctly
 * and that invalid or null arguments cause an {@link IllegalArgumentException}.
 */
public class TimestampModel_setTimeReference_8_STest {

    @Test
    public void testSetTimeReference() throws Exception {
        TimestampModel model = new TimestampModel();

        // ---- valid value -------------------------------------------------
        String validRef = "CURRENT_TIME";
        model.setTimeReference(validRef);

        // Verify that the private field 'timeReference' now holds the value we set.
        Field timeRefField = TimestampModel.class.getDeclaredField("timeReference");
        timeRefField.setAccessible(true);
        Object storedValue = timeRefField.get(model);
        assertEquals("The timeReference field should contain the value set via setTimeReference",
                     validRef, storedValue);

        // ---- null value --------------------------------------------------
        try {
            model.setTimeReference(null);
            fail("Expected IllegalArgumentException when timeReference is null");
        } catch (IllegalArgumentException expected) {
            // expected path
        }

        // ---- invalid value ------------------------------------------------
        try {
            model.setTimeReference("INVALID_REFERENCE");
            fail("Expected IllegalArgumentException for an unsupported timeReference value");
        } catch (IllegalArgumentException expected) {
            // expected path
        }
    }
}
