package ch.qos.logback.core.model;

import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;

/**
 * Test class for {@link Model#idString()}.
 */
public class Model_idString_19_STest {

    @Test
    public void testIdString() throws Exception {
        // Create a concrete instance of Model (Model is abstract in Logback)
        class TestModel extends Model {
            // No additional behaviour needed for this test
        }

        TestModel model = new TestModel();

        // 1. When the internal id field has never been set, idString() should return the placeholder "<<null>>".
        assertEquals("idString() should return placeholder when id is not set",
                     "<<null>>", model.idString());

        // 2. Set the private 'id' field via reflection and verify idString() returns the value.
        Field idField = Model.class.getDeclaredField("id");
        idField.setAccessible(true);
        idField.set(model, "test-id-123");

        assertEquals("idString() should return the value set in the private id field",
                     "test-id-123", model.idString());
    }
}
