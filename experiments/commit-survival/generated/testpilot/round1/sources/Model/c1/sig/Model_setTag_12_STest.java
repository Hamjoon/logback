package ch.qos.logback.core.model;

import ch.qos.logback.core.model.Model;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;

/**
 * Test class for {@link Model#setTag(String)}.
 */
public class Model_setTag_12_STest {

    @Test
    public void testSetTag() throws Exception {
        // Arrange
        Model model = new Model();
        String expectedTag = "myTestTag";

        // Act: set a non‑null tag
        model.setTag(expectedTag);

        // Assert: the private field "tag" should contain the value we set
        Field tagField = Model.class.getDeclaredField("tag");
        tagField.setAccessible(true);
        Object actualTag = tagField.get(model);
        assertEquals("Tag should be set to the provided value", expectedTag, actualTag);

        // Act: set a null tag
        model.setTag(null);

        // Assert: the field should now be null
        assertNull("Tag should be null after setting null", tagField.get(model));
    }
}
