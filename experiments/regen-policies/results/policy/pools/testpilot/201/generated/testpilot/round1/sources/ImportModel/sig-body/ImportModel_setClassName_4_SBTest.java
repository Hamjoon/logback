package ch.qos.logback.core.model;

import ch.qos.logback.core.model.ImportModel;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;

/**
 * Tests for {@link ImportModel#setClassName(String)}.
 */
public class ImportModel_setClassName_4_SBTest {

    @Test
    public void testSetClassName() throws Exception {
        // Arrange
        ImportModel model = new ImportModel();
        String expected = "com.example.MyClass";

        // Act
        model.setClassName(expected);

        // Assert – use reflection to verify the private field was updated
        Field classNameField = ImportModel.class.getDeclaredField("className");
        classNameField.setAccessible(true);
        Object actual = classNameField.get(model);

        assertEquals("The className field should be set to the provided value", expected, actual);
    }
}
