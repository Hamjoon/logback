package ch.qos.logback.core.model;

import ch.qos.logback.core.model.ImportModel;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;

public class ImportModel_setClassName_4_SBTest {

    @Test
    public void testSetClassName() {
        // Arrange
        ImportModel model = new ImportModel();
        String expectedClassName = "com.example.MyClass";

        // Act
        model.setClassName(expectedClassName);

        // Assert – use reflection to verify the private field was set correctly
        try {
            Field classNameField = ImportModel.class.getDeclaredField("className");
            classNameField.setAccessible(true);
            Object actualValue = classNameField.get(model);
            assertEquals("The className field should be set to the provided value",
                         expectedClassName, actualValue);
        } catch (NoSuchFieldException | IllegalAccessException e) {
            fail("Failed to access className field via reflection: " + e.getMessage());
        }
    }
}
