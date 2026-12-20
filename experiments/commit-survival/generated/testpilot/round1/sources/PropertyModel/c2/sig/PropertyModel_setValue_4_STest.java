package ch.qos.logback.core.model;

import ch.qos.logback.core.model.PropertyModel;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

/**
 * Tests for {@link PropertyModel#setValue(String)}.
 */
public class PropertyModel_setValue_4_STest {

    @Test
    public void testSetValue() {
        // Arrange: create a fresh PropertyModel instance
        PropertyModel model = new PropertyModel();

        // Act & Assert: set a non‑null value and verify it is stored correctly
        String firstValue = "firstValue";
        model.setValue(firstValue);
        assertEquals("The value should be set to the string provided", firstValue, model.getValue());

        // Act & Assert: set another value and verify the update
        String secondValue = "secondValue";
        model.setValue(secondValue);
        assertEquals("The value should be updated to the new string", secondValue, model.getValue());

        // Act & Assert: set a null value and verify that the getter returns null
        model.setValue(null);
        assertNull("The value should be null after setting null", model.getValue());

        // Additional sanity check using Hamcrest matcher
        model.setValue("hamcrest");
        assertThat("Hamcrest matcher should confirm the stored value",
                model.getValue(), Matchers.is("hamcrest"));
    }
}
