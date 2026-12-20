package ch.qos.logback.core.model;

import ch.qos.logback.core.model.NamedModel;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;

public class NamedModel_mirror_2_SBTest {

    @Test
    public void testMirror() throws Exception {
        // Arrange: create two NamedModel instances with distinct names
        NamedModel target = new NamedModel();
        NamedModel source = new NamedModel();

        setName(target, "original");
        setName(source, "mirrored");

        // Sanity check before invoking mirror
        assertEquals("original", getName(target));
        assertEquals("mirrored", getName(source));

        // Act: mirror the source into the target
        target.mirror(source);

        // Assert: the target's name must now equal the source's name
        assertEquals("mirrored", getName(target));

        // The source must remain unchanged
        assertEquals("mirrored", getName(source));
    }

    // -----------------------------------------------------------------
    // Reflection helpers to access the private 'name' field of NamedModel
    // -----------------------------------------------------------------
    private static void setName(NamedModel model, String name) throws Exception {
        Field nameField = NamedModel.class.getDeclaredField("name");
        nameField.setAccessible(true);
        nameField.set(model, name);
    }

    private static String getName(NamedModel model) throws Exception {
        Field nameField = NamedModel.class.getDeclaredField("name");
        nameField.setAccessible(true);
        return (String) nameField.get(model);
    }
}
