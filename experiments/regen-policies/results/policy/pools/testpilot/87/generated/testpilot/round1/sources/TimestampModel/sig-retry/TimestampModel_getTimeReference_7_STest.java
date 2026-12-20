package ch.qos.logback.core.model;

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
        // Create a fresh instance – the default timeReference is null (no implicit default)
        TimestampModel model = new TimestampModel();
        assertThat("Default timeReference should be null",
                model.getTimeReference(), Matchers.nullValue());

        // Change the timeReference to an explicit value and verify the getter reflects it
        model.setTimeReference("absolute");
        assertThat("After setting, timeReference should be \"absolute\"",
                model.getTimeReference(), Matchers.equalTo("absolute"));

        // Setting the value to null should result in a null return
        model.setTimeReference(null);
        assertNull("When set to null, getTimeReference() should return null",
                model.getTimeReference());
    }
}
