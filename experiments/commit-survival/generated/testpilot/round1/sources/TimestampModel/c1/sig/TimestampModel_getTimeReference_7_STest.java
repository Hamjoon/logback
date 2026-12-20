package ch.qos.logback.core.model;

import ch.qos.logback.core.model.TimestampModel;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

/**
 * Tests for {@link TimestampModel#getTimeReference()}.
 */
public class TimestampModel_getTimeReference_7_STest {

    @Test
    public void testGetTimeReference() {
        // Create a fresh instance – the default value should be null (or empty)
        TimestampModel model = new TimestampModel();

        // Verify the initial state
        assertNull("Initial timeReference should be null", model.getTimeReference());

        // Define a sample reference and set it via the public setter (if present)
        // The TimestampModel class in Logback provides a setTimeReference(String) method.
        String sampleReference = "relative";
        model.setTimeReference(sampleReference);

        // Now the getter must return the value we just set
        assertEquals("Getter should return the value set by the setter", sampleReference, model.getTimeReference());

        // Additionally, verify that the returned string matches the expected pattern
        // (e.g., it should be one of the known literals: "relative", "absolute", etc.)
        assertThat("Returned reference should be a non‑empty string",
                model.getTimeReference(), Matchers.not(Matchers.isEmptyOrNullString()));
    }
}
