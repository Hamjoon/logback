package ch.qos.logback.core.model;

import ch.qos.logback.core.model.IncludeModel;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

/**
 * Tests for {@link IncludeModel#getOptional()}.
 */
public class IncludeModel_getOptional_1_STest {

    @Test
    public void testGetOptional() {
        // Create a fresh IncludeModel instance.
        IncludeModel model = new IncludeModel();

        // By default the optional attribute should be null.
        assertNull("Optional should be null when not set", model.getOptional());

        // Set the optional attribute to a non‑null value and verify the getter.
        String firstValue = "true";
        model.setOptional(firstValue);
        assertEquals("Getter should return the value set via setOptional", firstValue, model.getOptional());

        // Change the optional attribute to another value and verify again.
        String secondValue = "false";
        model.setOptional(secondValue);
        assertThat("Getter should reflect the most recent value", model.getOptional(), Matchers.is(secondValue));
    }
}
