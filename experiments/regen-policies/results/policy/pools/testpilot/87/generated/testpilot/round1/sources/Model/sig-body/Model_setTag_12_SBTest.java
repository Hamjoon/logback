package ch.qos.logback.core.model;

import ch.qos.logback.core.model.Model;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;

public class Model_setTag_12_SBTest {

    @Test
    public void testSetTag() throws Exception {
        // Arrange
        Model model = new Model();
        String expectedTag = "testTag";

        // Act
        model.setTag(expectedTag);

        // Assert – verify that the private field 'tag' was set correctly
        Field tagField = Model.class.getDeclaredField("tag");
        tagField.setAccessible(true);
        Object actualTag = tagField.get(model);
        assertEquals("The tag should be set to the provided value", expectedTag, actualTag);

        // Act – set the tag to null
        model.setTag(null);

        // Assert – verify that the field now holds null
        Object actualNullTag = tagField.get(model);
        assertNull("The tag should be null after setting a null value", actualNullTag);
    }
}
