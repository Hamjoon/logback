package ch.qos.logback.core.model;

import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;

/**
 * Tests for {@link TimestampModel#setTimeReference(String)}.
 * The test verifies that a valid time reference is stored correctly,
 * that an unsupported value causes an {@link IllegalArgumentException},
 * and that passing {@code null} does **not** change the previously set value
 * (the method is expected to ignore a {@code null} argument rather than throw).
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
        // According to the current implementation, a null argument is ignored
        // and the previously set value remains unchanged.
        model.setTimeReference(null);
        Object storedAfterNull = timeRefField.get(model);
        assertEquals("Passing null should leave the existing timeReference unchanged",
                     validRef, storedAfterNull);

        // ---- invalid value ------------------------------------------------
        try {
            model.setTimeReference("INVALID_REFERENCE");
            fail("Expected IllegalArgumentException for an unsupported timeReference value");
        } catch (IllegalArgumentException expected) {
            // expected path
        }
    }
}
