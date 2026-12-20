package ch.qos.logback.core.model;

import ch.qos.logback.core.model.NamedComponentModel;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;

public class NamedComponentModel_getName_3_SBTest {

    @Test
    public void testGetName() throws Exception {
        // Arrange: create the model and inject a name via reflection
        NamedComponentModel model = new NamedComponentModel();
        Field nameField = NamedComponentModel.class.getDeclaredField("name");
        nameField.setAccessible(true);
        String expectedName = "myComponent";
        nameField.set(model, expectedName);

        // Act: retrieve the name
        String actualName = model.getName();

        // Assert: the retrieved name matches the injected value
        assertEquals("The getName() method should return the name that was set", expectedName, actualName);
    }
}
