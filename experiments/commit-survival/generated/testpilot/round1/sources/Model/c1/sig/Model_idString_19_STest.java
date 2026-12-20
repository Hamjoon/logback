package ch.qos.logback.core.model;

import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;

/**
 * Tests for {@link Model#idString()}.
 */
public class Model_idString_19_STest {

    @Test
    public void testIdString() throws Exception {
        // Create a Model instance.  Model is a concrete class in Logback,
        // but if it ever becomes abstract this can be changed to an anonymous
        // subclass without affecting the test logic.
        Model model = new Model();

        // -----------------------------------------------------------------
        // Scenario 1: the internal id field is null.
        // -----------------------------------------------------------------
        Field idField = Model.class.getDeclaredField("id");
        idField.setAccessible(true);
        idField.set(model, null);

        // According to Logback's implementation, a null id should be reported
        // as an empty string (not as the literal "null").
        assertEquals("When id is null, idString() should return an empty string",
                     "", model.idString());

        // -----------------------------------------------------------------
        // Scenario 2: the internal id field has a non‑null value.
        // -----------------------------------------------------------------
        String expectedId = "myTestId-123";
        idField.set(model, expectedId);

        assertEquals("When id is set, idString() should return the same value",
                     expectedId, model.idString());
    }
}
