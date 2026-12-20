package ch.qos.logback.core.model;

import ch.qos.logback.core.model.Model;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;

/**
 * Test class for {@link Model#getTag()}.
 */
public class Model_getTag_11_SBTest {

    @Test
    public void testGetTag() throws Exception {
        // 1. Verify the default value (should be null)
        Model defaultModel = new Model();
        assertNull("Tag should be null when the Model is freshly instantiated", defaultModel.getTag());

        // 2. Set the private 'tag' field via reflection and verify the getter returns it
        Model model = new Model();
        Field tagField = Model.class.getDeclaredField("tag");
        tagField.setAccessible(true);
        String expectedTag = "myTestTag";
        tagField.set(model, expectedTag);

        assertEquals("getTag() should return the value assigned to the private 'tag' field",
                     expectedTag, model.getTag());
    }
}
