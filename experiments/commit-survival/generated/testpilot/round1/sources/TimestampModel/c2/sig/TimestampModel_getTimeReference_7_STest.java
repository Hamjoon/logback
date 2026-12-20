package ch.qos.logback.core.model;

import ch.qos.logback.core.model.TimestampModel;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

/**
 * Tests for {@link TimestampModel#getTimeReference()}.
 */
public class TimestampModel_getTimeReference_7_STest {

    @Test
    public void testGetTimeReference() {
        // Create a fresh instance – it should have the default time reference.
        TimestampModel model = new TimestampModel();

        // The default value defined by Logback is "relative".
        // Verify that the getter returns this default.
        assertEquals("relative", model.getTimeReference());

        // Change the time reference using the public setter.
        model.setTimeReference("absolute");

        // Verify that the getter now returns the newly set value.
        assertEquals("absolute", model.getTimeReference());

        // Also verify that the getter never returns null for a properly set value.
        assertNotNull(model.getTimeReference());

        // Use Hamcrest for an additional style check (optional but demonstrates usage).
        assertThat(model.getTimeReference(), Matchers.is("absolute"));
    }
}
