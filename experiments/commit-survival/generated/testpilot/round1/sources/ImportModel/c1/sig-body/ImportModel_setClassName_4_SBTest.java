package ch.qos.logback.core.model;

import ch.qos.logback.core.model.ImportModel;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;

public class ImportModel_setClassName_4_SBTest {

    @Test
    public void testSetClassName() throws Exception {
        // Arrange
        ImportModel model = new ImportModel();
        String expectedClassName = "com.example.MyClass";

        // Act: set a non‑null class name
        model.setClassName(expectedClassName);

        // Assert: the private field should contain the value we set
        Field classNameField = ImportModel.class.getDeclaredField("className");
        classNameField.setAccessible(true);
        assertEquals(expectedClassName, classNameField.get(model));

        // Act: set a null class name
        model.setClassName(null);

        // Assert: the field should now be null
        assertNull(classNameField.get(model));
    }
}
