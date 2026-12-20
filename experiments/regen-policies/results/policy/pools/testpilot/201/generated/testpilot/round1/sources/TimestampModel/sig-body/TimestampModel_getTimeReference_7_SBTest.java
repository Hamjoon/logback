package ch.qos.logback.core.model;

import ch.qos.logback.core.model.TimestampModel;
import org.junit.Test;
import static org.junit.Assert.*;

public class TimestampModel_getTimeReference_7_SBTest {

    @Test
    public void testGetTimeReference() {
        // Create a fresh instance
        TimestampModel model = new TimestampModel();

        // By default the timeReference should be null (or whatever the default is)
        // The test is written to accept null as the default; if the implementation
        // changes to a non‑null default, the assertion will fail, signalling a
        // behavioural change that needs to be reviewed.
        assertNull("Default timeReference should be null", model.getTimeReference());

        // Set a known value and verify the getter returns it
        String expected = "myTimeRef";
        model.setTimeReference(expected);
        assertEquals("Getter should return the value set via setter", expected, model.getTimeReference());
    }
}
