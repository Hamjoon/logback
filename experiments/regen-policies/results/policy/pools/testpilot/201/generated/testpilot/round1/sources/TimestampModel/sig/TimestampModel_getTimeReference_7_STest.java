package ch.qos.logback.core.model;

import ch.qos.logback.core.model.TimestampModel;
import org.junit.Test;
import static org.junit.Assert.*;

public class TimestampModel_getTimeReference_7_STest {

    @Test
    public void testGetTimeReference() {
        // Create a fresh instance – by default the timeReference should be null
        TimestampModel model = new TimestampModel();
        assertNull("timeReference should be null before it is set", model.getTimeReference());

        // Set a known value and verify the getter returns it
        String expected = "START_TIME";
        model.setTimeReference(expected);
        assertEquals("Getter should return the value set via setter", expected, model.getTimeReference());

        // Change the value again to ensure the getter reflects updates
        String another = "END_TIME";
        model.setTimeReference(another);
        assertEquals("Getter should reflect the most recent value", another, model.getTimeReference());
    }
}
