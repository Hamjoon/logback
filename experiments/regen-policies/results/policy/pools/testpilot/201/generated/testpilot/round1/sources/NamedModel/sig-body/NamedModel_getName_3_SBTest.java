package ch.qos.logback.core.model;

import ch.qos.logback.core.model.NamedModel;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;

public class NamedModel_getName_3_SBTest {

    @Test
    public void testGetName() throws Exception {
        // Create a fresh instance of NamedModel
        NamedModel model = new NamedModel();

        // By default the name should be null
        assertNull("Name should be null before it is set", model.getName());

        // Use reflection to set the private 'name' field to a known value
        Field nameField = NamedModel.class.getDeclaredField("name");
        nameField.setAccessible(true);
        String expectedName = "testName";
        nameField.set(model, expectedName);

        // Verify that getName() returns the value we injected
        assertEquals("getName() should return the value set in the 'name' field",
                     expectedName, model.getName());
    }
}
