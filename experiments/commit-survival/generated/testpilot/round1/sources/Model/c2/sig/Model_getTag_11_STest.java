package ch.qos.logback.core.model;

import ch.qos.logback.core.model.Model;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;
import java.lang.reflect.Field;

public class Model_getTag_11_STest {

    @Test
    public void testGetTag() throws Exception {
        // Create a mock that calls real methods (Model may be abstract)
        Model model = Mockito.mock(Model.class, Mockito.CALLS_REAL_METHODS);

        // By default the tag should be null
        assertNull("Tag should be null before it is set", model.getTag());

        // Use reflection to set the private 'tag' field
        Field tagField = Model.class.getDeclaredField("tag");
        tagField.setAccessible(true);
        tagField.set(model, "myTestTag");

        // Verify that getTag() now returns the value we set
        assertEquals("myTestTag", model.getTag());
    }
}
