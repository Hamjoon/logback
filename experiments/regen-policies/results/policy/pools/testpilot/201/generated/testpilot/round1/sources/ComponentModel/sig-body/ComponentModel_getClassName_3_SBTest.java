package ch.qos.logback.core.model;

import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;

/**
 * Unit test for {@link ComponentModel#getClassName()}.
 * <p>
 * The test creates a {@code ComponentModel} instance, injects a known value
 * into its private {@code className} field via reflection and verifies that
 * {@code getClassName()} returns the injected value.
 * </p>
 */
public class ComponentModel_getClassName_3_SBTest {

    @Test
    public void testGetClassName() throws Exception {
        // Arrange: create the model and set a known class name via reflection
        ComponentModel model = new ComponentModel();
        String expectedClassName = "com.example.MyComponent";

        Field classNameField = ComponentModel.class.getDeclaredField("className");
        classNameField.setAccessible(true);
        classNameField.set(model, expectedClassName);

        // Act: retrieve the class name through the public getter
        String actualClassName = model.getClassName();

        // Assert: the getter should return the value we injected
        assertEquals("The class name returned by getClassName() should match the injected value.",
                     expectedClassName, actualClassName);
    }
}
