package ch.qos.logback.core.model;

import ch.qos.logback.core.model.IncludeModel;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;

public class IncludeModel_getResource_7_SBTest {

    @Test
    public void testGetResource() throws Exception {
        // Arrange: create an IncludeModel instance and inject a resource value via reflection
        IncludeModel model = new IncludeModel();

        // The IncludeModel class stores the resource in a private field named "resource".
        // Use reflection to set this field to a known value.
        Field resourceField = IncludeModel.class.getDeclaredField("resource");
        resourceField.setAccessible(true);
        String expected = "classpath:my-config.xml";
        resourceField.set(model, expected);

        // Act: retrieve the resource using the public getter
        String actual = model.getResource();

        // Assert: the getter should return the value we injected
        assertEquals("The resource returned by getResource() should match the injected value.", expected, actual);
    }
}
