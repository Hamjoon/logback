package ch.qos.logback.core.model;

import ch.qos.logback.core.model.Model;
import org.junit.Test;
import static org.junit.Assert.*;

public class Model_setTag_12_STest {

    @Test
    public void testSetTag() {
        // Create a fresh Model instance
        Model model = new Model();

        // Verify the default tag is null (or empty, depending on implementation)
        assertNull("Initial tag should be null", model.getTag());

        // Set a non‑null tag and verify it is stored correctly
        String firstTag = "firstTag";
        model.setTag(firstTag);
        assertEquals("Tag should be set to the value provided", firstTag, model.getTag());

        // Change the tag to another value and verify the update
        String secondTag = "secondTag";
        model.setTag(secondTag);
        assertEquals("Tag should be updated to the new value", secondTag, model.getTag());

        // Set the tag to null and verify the field becomes null
        model.setTag(null);
        assertNull("Tag should be null after setting null", model.getTag());
    }
}
