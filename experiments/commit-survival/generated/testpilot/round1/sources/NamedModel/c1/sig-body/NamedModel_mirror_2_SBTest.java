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

        // Use reflection to set the protected 'name' field (the API does not expose a setter)
        Field nameField = NamedModel.class.getDeclaredField("name");
        nameField.setAccessible(true);
        nameField.set(source, "sourceName");
        nameField.set(target, "targetName");

        // Act: mirror the source into the target
        target.mirror(source);

        // Assert: the target's name must now be equal to the source's name
        String mirroredName = (String) nameField.get(target);
        assertEquals("sourceName", mirroredName);

        // Also verify that the source's name has not been altered
        String sourceName = (String) nameField.get(source);
        assertEquals("sourceName", sourceName);
    }
}
