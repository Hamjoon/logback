package ch.qos.logback.core.model;

import ch.qos.logback.core.model.NamedModel;
import org.junit.Test;
import static org.junit.Assert.*;

public class NamedModel_getName_3_STest {

    @Test
    public void testGetName() {
        // Create an anonymous concrete instance of the abstract NamedModel
        NamedModel model = new NamedModel() {};

        // By default the name should be null
        assertNull("Name should be null before it is set", model.getName());

        // Set a name and verify that getName returns the same value
        String expectedName = "myTestName";
        model.setName(expectedName);
        assertEquals("getName should return the name that was set", expectedName, model.getName());
    }
}
