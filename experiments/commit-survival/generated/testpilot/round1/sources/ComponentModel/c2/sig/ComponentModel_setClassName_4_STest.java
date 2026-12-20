package ch.qos.logback.core.model;

import ch.qos.logback.core.model.ComponentModel;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;

public class ComponentModel_setClassName_4_STest {

    @Test
    public void testSetClassName() throws Exception {
        // Arrange: create a fresh ComponentModel instance
        ComponentModel model = new ComponentModel();

        // Act: set a class name
        String expectedClassName = "com.example.MyClass";
        model.setClassName(expectedClassName);

        // Assert: the internal field should now contain the expected value.
        // Use reflection to avoid depending on a getter that may not exist.
        Field classNameField = ComponentModel.class.getDeclaredField("className");
        classNameField.setAccessible(true);
        Object actualValue = classNameField.get(model);

        assertEquals("The className field should be set to the value passed to setClassName",
                     expectedClassName, actualValue);
    }
}
