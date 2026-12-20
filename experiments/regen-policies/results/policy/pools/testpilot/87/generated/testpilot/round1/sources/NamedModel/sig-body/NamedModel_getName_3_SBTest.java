package ch.qos.logback.core.model;

import ch.qos.logback.core.model.NamedModel;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;

/**
 * Test class for {@link NamedModel#getName()}.
 */
public class NamedModel_getName_3_SBTest {

    @Test
    public void testGetName() throws Exception {
        // Arrange: create a NamedModel instance and inject a name via reflection.
        NamedModel model = new NamedModel();
        Field nameField = NamedModel.class.getDeclaredField("name");
        nameField.setAccessible(true);
        String expectedName = "testName";
        nameField.set(model, expectedName);

        // Act: retrieve the name using the public getter.
        String actualName = model.getName();

        // Assert: the returned name must match the injected value.
        assertEquals("The getName() method should return the name that was set.", expectedName, actualName);
    }
}
