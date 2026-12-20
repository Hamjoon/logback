package ch.qos.logback.core.model;

import org.junit.Test;
import static org.junit.Assert.*;

public class NamedModel_getName_3_STest {

    @Test
    public void testGetName() throws Exception {
        // Create an anonymous concrete instance of the (likely abstract) NamedModel
        NamedModel model = new NamedModel() {};

        // By default the name should be null
        assertNull("Name should be null before it is set", model.getName());

        // Use reflection to set the private/protected 'name' field
        java.lang.reflect.Field nameField = NamedModel.class.getDeclaredField("name");
        nameField.setAccessible(true);
        nameField.set(model, "expectedName");

        // Verify that getName() returns the value we set
        assertEquals("expectedName", model.getName());
    }
}
