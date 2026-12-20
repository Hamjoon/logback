package ch.qos.logback.core.model;

import ch.qos.logback.core.model.Model;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;

public class Model_setTag_12_SBTest {

    @Test
    public void testSetTag() throws Exception {
        Model model = new Model();

        // Verify normal (non‑null) tag assignment
        String expectedTag = "myTestTag";
        model.setTag(expectedTag);

        Field tagField = Model.class.getDeclaredField("tag");
        tagField.setAccessible(true);
        Object actualTag = tagField.get(model);
        assertEquals("Tag should be set to the provided value", expectedTag, actualTag);

        // Verify that setting a null tag works as expected
        model.setTag(null);
        Object nullTag = tagField.get(model);
        assertNull("Tag should be null after setting a null value", nullTag);
    }
}
