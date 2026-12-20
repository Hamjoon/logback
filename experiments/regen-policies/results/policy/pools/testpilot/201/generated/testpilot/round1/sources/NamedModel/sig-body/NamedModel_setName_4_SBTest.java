package ch.qos.logback.core.model;

import ch.qos.logback.core.model.NamedModel;
import org.junit.Test;
import static org.junit.Assert.*;

public class NamedModel_setName_4_SBTest {

    @Test
    public void testSetName() {
        // Arrange: create a fresh NamedModel instance
        NamedModel model = new NamedModel();

        // Act & Assert: set a non‑null name and verify it is stored correctly
        String firstName = "firstName";
        model.setName(firstName);
        assertEquals("The name should be set to the value provided", firstName, model.getName());

        // Act & Assert: set a different non‑null name and verify the update
        String secondName = "secondName";
        model.setName(secondName);
        assertEquals("The name should be updated to the new value", secondName, model.getName());

        // Act & Assert: set the name to null and verify that the internal state reflects null
        model.setName(null);
        assertNull("The name should be null after setting null", model.getName());
    }
}
