package ch.qos.logback.core.model;

import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;

/**
 * Tests for {@link NamedModel#mirror(Model)}.
 */
public class NamedModel_mirror_2_SBTest {

    @Test
    public void testMirror() throws Exception {
        // Arrange: create two NamedModel instances with different names
        NamedModel source = new NamedModel();
        NamedModel target = new NamedModel();

        // Use reflection to set the protected 'name' field (in case there is no public setter)
        setName(source, "sourceName");
        setName(target, "targetName");

        // Act: mirror the source into the target
        target.mirror(source);

        // Assert: the target's name must now be equal to the source's name
        String mirroredName = getName(target);
        assertEquals("sourceName", mirroredName);
    }

    // Helper to set the protected 'name' field via reflection
    private static void setName(NamedModel model, String name) throws Exception {
        Field nameField = NamedModel.class.getDeclaredField("name");
        nameField.setAccessible(true);
        nameField.set(model, name);
    }

    // Helper to retrieve the protected 'name' field via reflection
    private static String getName(NamedModel model) throws Exception {
        Field nameField = NamedModel.class.getDeclaredField("name");
        nameField.setAccessible(true);
        return (String) nameField.get(model);
    }
}
