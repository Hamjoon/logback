package ch.qos.logback.core.model;

import ch.qos.logback.core.model.Model;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;

public class Model_setTag_12_SBTest {

    @Test
    public void testSetTag() throws Exception {
        // Arrange: create a Model instance
        Model model = new Model();

        // Act: set a non‑null tag
        String expectedTag = "myTag";
        model.setTag(expectedTag);

        // Assert: the private field 'tag' should contain the expected value
        Field tagField = Model.class.getDeclaredField("tag");
        tagField.setAccessible(true);
        Object actualTag = tagField.get(model);
        assertEquals("The tag field should be set to the value passed to setTag()", expectedTag, actualTag);

        // Act: set a null tag
        model.setTag(null);

        // Assert: the field should now be null
        Object nullTag = tagField.get(model);
        assertNull("The tag field should be null after setting a null value", nullTag);
    }
}
