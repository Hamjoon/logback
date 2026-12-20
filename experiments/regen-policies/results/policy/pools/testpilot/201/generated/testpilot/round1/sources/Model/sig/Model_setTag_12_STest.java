package ch.qos.logback.core.model;

import ch.qos.logback.core.model.Model;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;

/**
 * Unit test for {@link Model#setTag(String)}.
 *
 * The test verifies that the {@code tag} field of a {@link Model}
 * instance is correctly updated when {@code setTag} is invoked.
 * It uses reflection to read the private field because the
 * public API does not expose a getter for the tag.
 */
public class Model_setTag_12_STest {

    @Test
    public void testSetTag() throws Exception {
        // Arrange: create a fresh Model instance
        Model model = new Model();

        // Act: set a tag value
        String expectedTag = "myTestTag";
        model.setTag(expectedTag);

        // Assert: the private 'tag' field now holds the expected value
        Field tagField = Model.class.getDeclaredField("tag");
        tagField.setAccessible(true);
        Object actualTag = tagField.get(model);
        assertEquals("The tag field should be set to the value passed to setTag()", expectedTag, actualTag);
    }
}
