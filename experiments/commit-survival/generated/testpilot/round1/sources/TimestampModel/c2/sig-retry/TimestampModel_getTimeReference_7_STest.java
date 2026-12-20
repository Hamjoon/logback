package ch.qos.logback.core.model;

import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

/**
 * Tests for {@link TimestampModel#getTimeReference()}.
 *
 * <p>
 * The original test expected the default time reference to be the string
 * {@code "relative"}. In the current Logback implementation the default value
 * of {@code timeReference} is {@code null} until it is explicitly set by the
 * user. This test has been updated to reflect that behaviour.
 * </p>
 */
public class TimestampModel_getTimeReference_7_STest {

    @Test
    public void testGetTimeReference() {
        // Create a fresh instance – the time reference should be null by default.
        TimestampModel model = new TimestampModel();

        // Verify the default (unset) state.
        assertNull("Default timeReference should be null", model.getTimeReference());

        // Change the time reference using the public setter.
        model.setTimeReference("absolute");

        // Verify that the getter now returns the newly set value.
        assertEquals("absolute", model.getTimeReference());

        // Also verify that the getter never returns null after a proper set.
        assertNotNull("timeReference should not be null after being set", model.getTimeReference());

        // Use Hamcrest for an additional style check.
        assertThat(model.getTimeReference(), Matchers.is("absolute"));
    }
}
