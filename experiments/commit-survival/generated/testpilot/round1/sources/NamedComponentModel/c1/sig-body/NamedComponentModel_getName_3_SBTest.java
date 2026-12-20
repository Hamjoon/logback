package ch.qos.logback.core.model;

import ch.qos.logback.core.model.NamedComponentModel;
import org.junit.Test;
import static org.junit.Assert.*;

public class NamedComponentModel_getName_3_SBTest {

    @Test
    public void testGetName() throws Exception {
        // Arrange: create an instance and inject a name via reflection
        NamedComponentModel model = new NamedComponentModel();
        java.lang.reflect.Field nameField = NamedComponentModel.class.getDeclaredField("name");
        nameField.setAccessible(true);
        String expectedName = "myComponent";
        nameField.set(model, expectedName);

        // Act: retrieve the name
        String actualName = model.getName();

        // Assert: the retrieved name matches the injected value
        assertEquals(expectedName, actualName);
    }
}
