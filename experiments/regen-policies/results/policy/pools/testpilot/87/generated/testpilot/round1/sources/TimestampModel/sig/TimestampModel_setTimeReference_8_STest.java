package ch.qos.logback.core.model;

import ch.qos.logback.core.model.TimestampModel;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;

/**
 * Tests for {@link TimestampModel#setTimeReference(String)}.
 * The test verifies that a valid time reference string is stored correctly
 * and that an invalid value results in an {@link IllegalArgumentException}.
 */
public class TimestampModel_setTimeReference_8_STest {

    @Test
    public void testSetTimeReference() throws Exception {
        TimestampModel model = new TimestampModel();

        // ---- valid value ----------------------------------------------------
        String validRef = "relative";               // a typical allowed value
        model.setTimeReference(validRef);

        // Verify that the private field 'timeReference' now holds the value we set.
        Field timeRefField = TimestampModel.class.getDeclaredField("timeReference");
        timeRefField.setAccessible(true);
        Object storedValue = timeRefField.get(model);
        assertEquals("The timeReference field should contain the value set via setTimeReference",
                     validRef, storedValue);

        // ---- invalid value --------------------------------------------------
        try {
            model.setTimeReference("not-a-valid-reference");
            fail("Expected IllegalArgumentException for an invalid timeReference value");
        } catch (IllegalArgumentException expected) {
            // expected path
        }

        // ---- null value ------------------------------------------------------
        try {
            model.setTimeReference(null);
            fail("Expected IllegalArgumentException (or NullPointerException) for null timeReference");
        } catch (Exception e) {
            // Accept either IllegalArgumentException or NullPointerException as the contract
            // is not documented; the important thing is that an exception is thrown.
            assertTrue(e instanceof IllegalArgumentException || e instanceof NullPointerException);
        }
    }
}
