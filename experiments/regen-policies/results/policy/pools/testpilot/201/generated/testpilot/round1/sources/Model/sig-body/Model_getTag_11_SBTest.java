package ch.qos.logback.core.model;

import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;

/**
 * Tests for {@link Model#getTag()}.
 */
public class Model_getTag_11_SBTest {

    @Test
    public void testGetTag() throws Exception {
        // Create a fresh Model instance.
        Model model = new Model();

        // By default the tag should be null (or whatever the default is).
        assertNull("Tag should be null before it is set", model.getTag());

        // Use reflection to set the private 'tag' field to a known value.
        Field tagField = Model.class.getDeclaredField("tag");
        tagField.setAccessible(true);
        String expectedTag = "myTestTag";
        tagField.set(model, expectedTag);

        // Verify that getTag() returns the value we injected.
        assertEquals("getTag() should return the value set via reflection",
                     expectedTag, model.getTag());
    }
}
