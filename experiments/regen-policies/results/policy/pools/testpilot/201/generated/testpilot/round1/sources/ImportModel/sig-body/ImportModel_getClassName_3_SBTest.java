package ch.qos.logback.core.model;

import ch.qos.logback.core.model.ImportModel;
import org.junit.Test;
import static org.junit.Assert.*;

public class ImportModel_getClassName_3_SBTest {

    @Test
    public void testGetClassName() throws Exception {
        // Arrange: create an ImportModel and inject a class name via reflection
        ImportModel model = new ImportModel();
        java.lang.reflect.Field classNameField = ImportModel.class.getDeclaredField("className");
        classNameField.setAccessible(true);
        String expectedName = "com.example.MyClass";
        classNameField.set(model, expectedName);

        // Act & Assert: verify that getClassName returns the injected value
        assertEquals(expectedName, model.getClassName());

        // Arrange: create another instance with a null class name
        ImportModel nullModel = new ImportModel();
        java.lang.reflect.Field nullField = ImportModel.class.getDeclaredField("className");
        nullField.setAccessible(true);
        nullField.set(nullModel, null);

        // Act & Assert: verify that getClassName returns null when the field is null
        assertNull(nullModel.getClassName());
    }
}
