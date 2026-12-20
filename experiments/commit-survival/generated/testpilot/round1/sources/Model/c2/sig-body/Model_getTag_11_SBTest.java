package ch.qos.logback.core.model;

import ch.qos.logback.core.model.Model;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;

public class Model_getTag_11_SBTest {

    @Test
    public void testGetTag() throws Exception {
        // Arrange: create a Model instance and inject a tag value via reflection
        Model model = new Model();
        Field tagField = Model.class.getDeclaredField("tag");
        tagField.setAccessible(true);
        String expectedTag = "sampleTag";
        tagField.set(model, expectedTag);

        // Act: retrieve the tag using the getter
        String actualTag = model.getTag();

        // Assert: the getter should return the value we set
        assertEquals(expectedTag, actualTag);
    }
}
