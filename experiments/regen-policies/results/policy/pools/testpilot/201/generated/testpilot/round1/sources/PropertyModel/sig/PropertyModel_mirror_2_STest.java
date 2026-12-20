package ch.qos.logback.core.model;

import ch.qos.logback.core.model.PropertyModel;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Method;

/**
 * Tests for {@link PropertyModel#mirror(Model)}.
 */
public class PropertyModel_mirror_2_STest {

    @Test
    public void testMirror() throws Exception {
        // Arrange: create a source PropertyModel and populate it
        PropertyModel source = new PropertyModel();
        source.setName("testName");
        source.setValue("testValue");

        // Create a target PropertyModel that will receive the mirrored state
        PropertyModel target = new PropertyModel();

        // Act: invoke the protected mirror method via reflection
        Method mirrorMethod = PropertyModel.class.getDeclaredMethod("mirror", Model.class);
        mirrorMethod.setAccessible(true);
        mirrorMethod.invoke(target, source);

        // Assert: the target should now have the same name and value as the source
        assertEquals("The name should be mirrored from the source", source.getName(), target.getName());
        assertEquals("The value should be mirrored from the source", source.getValue(), target.getValue());
    }
}
