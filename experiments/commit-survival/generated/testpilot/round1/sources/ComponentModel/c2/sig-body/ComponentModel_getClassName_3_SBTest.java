package ch.qos.logback.core.model;

import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;

public class ComponentModel_getClassName_3_SBTest {

    @Test
    public void testGetClassName() throws Exception {
        // Arrange: create a ComponentModel instance and inject a class name via reflection
        ComponentModel model = new ComponentModel();
        String expectedClassName = "com.example.MyComponent";

        Field classNameField = ComponentModel.class.getDeclaredField("className");
        classNameField.setAccessible(true);
        classNameField.set(model, expectedClassName);

        // Act: retrieve the class name using the getter
        String actualClassName = model.getClassName();

        // Assert: the getter should return the value we injected
        assertEquals("The getClassName() method should return the injected class name",
                     expectedClassName, actualClassName);
    }
}
