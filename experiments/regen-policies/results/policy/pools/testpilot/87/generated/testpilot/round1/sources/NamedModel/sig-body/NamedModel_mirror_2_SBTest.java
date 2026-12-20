package ch.qos.logback.core.model;

import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;

/**
 * Tests for {@link NamedModel#mirror(Model)}.
 */
public class NamedModel_mirror_2_SBTest {

    /**
     * Verifies that {@code mirror} copies the {@code name} property from the source
     * {@link NamedModel} to the target instance.
     */
    @Test
    public void testMirror() throws Exception {
        // Arrange: create a source NamedModel and give it a distinct name
        NamedModel source = new NamedModel();
        setNameViaReflection(source, "sourceName");

        // Create a target NamedModel with a different initial name
        NamedModel target = new NamedModel();
        setNameViaReflection(target, "initialTargetName");

        // Act: mirror the source into the target
        target.mirror(source);

        // Assert: the target's name must now equal the source's name
        String mirroredName = (String) getNameViaReflection(target);
        assertEquals("sourceName", mirroredName);
    }

    /**
     * Helper that sets the {@code name} field of a {@link NamedModel} via reflection.
     */
    private static void setNameViaReflection(NamedModel model, String name) throws Exception {
        Field nameField = NamedModel.class.getDeclaredField("name");
        nameField.setAccessible(true);
        nameField.set(model, name);
    }

    /**
     * Helper that retrieves the {@code name} field of a {@link NamedModel} via reflection.
     */
    private static Object getNameViaReflection(NamedModel model) throws Exception {
        Field nameField = NamedModel.class.getDeclaredField("name");
        nameField.setAccessible(true);
        return nameField.get(model);
    }
}
