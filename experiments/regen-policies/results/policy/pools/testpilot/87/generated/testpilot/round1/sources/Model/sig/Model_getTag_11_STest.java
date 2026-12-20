// Use this package and copy the imports your test needs.
package ch.qos.logback.core.model;

// ch.qos.logback.core.model.Model
// public String getTag()
import ch.qos.logback.core.model.Model;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;

public class Model_getTag_11_STest {

    @Test
    public void testGetTag() throws Exception {
        // create a fresh Model instance
        Model model = new Model();

        // By contract the tag should be null before any explicit assignment
        assertNull("The default tag should be null", model.getTag());

        // Use reflection to set the private 'tag' field to a known value
        Field tagField = Model.class.getDeclaredField("tag");
        tagField.setAccessible(true);
        String expectedTag = "myTestTag";
        tagField.set(model, expectedTag);

        // Verify that getTag() returns the value we injected
        assertEquals("getTag() should return the value set via reflection",
                     expectedTag, model.getTag());
    }
}
