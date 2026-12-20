package ch.qos.logback.core.model;

import org.junit.Test;
import static org.junit.Assert.*;

import java.lang.reflect.Field;

/**
 * Test for {@link Model#idString()}.
 */
public class Model_idString_19_SBTest {

    @Test
    public void testIdString() throws Exception {
        // Arrange: create a Model instance and inject test values for the
        // internal fields used by idString().
        Model model = new Model();

        Field tagField = Model.class.getDeclaredField("tag");
        tagField.setAccessible(true);
        tagField.set(model, "testTag");

        Field lineField = Model.class.getDeclaredField("lineNumber");
        lineField.setAccessible(true);
        lineField.setInt(model, 123);

        // Act: call the method under test.
        String id = model.idString();

        // Assert: verify the format matches the expected string.
        assertEquals("<testTag> at line 123", id);
    }
}
