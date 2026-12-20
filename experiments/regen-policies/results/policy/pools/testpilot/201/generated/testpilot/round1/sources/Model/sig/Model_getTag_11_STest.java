package ch.qos.logback.core.model;

import ch.qos.logback.core.model.Model;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;

public class Model_getTag_11_STest {

    @Test
    public void testGetTag() throws Exception {
        // Create a fresh Model instance
        Model model = new Model();

        // By default the tag should be null
        assertNull("Default tag should be null", model.getTag());

        // Use reflection to set the private 'tag' field
        Field tagField = Model.class.getDeclaredField("tag");
        tagField.setAccessible(true);
        tagField.set(model, "myTag");

        // Verify that getTag returns the value we set
        assertEquals("myTag", model.getTag());

        // Change the tag to an empty string and verify again
        tagField.set(model, "");
        assertEquals("", model.getTag());
    }
}
