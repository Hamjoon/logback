package ch.qos.logback.core.model;

import ch.qos.logback.core.model.NamedModel;
import org.junit.Test;
import static org.junit.Assert.*;

public class NamedModel_setName_4_STest {

    @Test
    public void testSetName() {
        // Create a concrete instance of NamedModel (it may be abstract, so we use an anonymous subclass)
        NamedModel model = new NamedModel() {};

        // Verify that a normal, non‑null name is stored correctly
        String expectedName = "myTestName";
        model.setName(expectedName);
        assertEquals("The name should be set to the value provided", expectedName, model.getName());

        // Verify that setting the name to null does not throw and results in a null value
        model.setName(null);
        assertNull("The name should be null after setting it to null", model.getName());
    }
}
