// Use this package and copy the imports your test needs.
package ch.qos.logback.core.model;

// ch.qos.logback.core.model.Model
// public void markAsSkipped()
import ch.qos.logback.core.model.Model;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;

public class Model_markAsSkipped_4_STest {

    @Test
    public void testMarkAsSkipped() throws Exception {
        // Arrange: create a fresh Model instance
        Model model = new Model();

        // Act & Assert: locate a boolean field that likely represents the "skipped" flag.
        // The test is defensive – it works even if the exact field name changes,
        // as long as a boolean field whose name contains "skip" exists.
        Field skippedField = null;
        for (Field f : Model.class.getDeclaredFields()) {
            if ((f.getType() == boolean.class || f.getType() == Boolean.class)
                    && f.getName().toLowerCase().contains("skip")) {
                skippedField = f;
                break;
            }
        }
        assertNotNull("Model should have a boolean field indicating skipped state", skippedField);
        skippedField.setAccessible(true);

        // Verify the initial state is not skipped
        Object initialValue = skippedField.get(model);
        if (initialValue instanceof Boolean) {
            assertFalse("Initially the model should not be marked as skipped", (Boolean) initialValue);
        }

        // Invoke the method under test
        model.markAsSkipped();

        // Verify that the skipped flag is now true
        Object afterValue = skippedField.get(model);
        assertTrue("After markAsSkipped the model should be marked as skipped", (Boolean) afterValue);
    }
}
