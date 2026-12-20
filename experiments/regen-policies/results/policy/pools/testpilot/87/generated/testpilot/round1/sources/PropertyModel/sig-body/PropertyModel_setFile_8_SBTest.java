package ch.qos.logback.core.model;

import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;

/**
 * Unit test for {@link PropertyModel#setFile(String)}.
 *
 * The test verifies that the private {@code file} field of {@link PropertyModel}
 * is correctly updated when {@code setFile} is invoked.  Reflection is used
 * because the field is not exposed via a public accessor.
 */
public class PropertyModel_setFile_8_SBTest {

    @Test
    public void testSetFile() throws Exception {
        // Arrange: create a fresh instance of PropertyModel
        PropertyModel model = new PropertyModel();

        // Act & Assert: set a non‑null value and verify the internal state
        String firstValue = "logs/app.log";
        model.setFile(firstValue);
        Field fileField = PropertyModel.class.getDeclaredField("file");
        fileField.setAccessible(true);
        assertEquals("The file field should contain the value passed to setFile",
                     firstValue, fileField.get(model));

        // Act & Assert: set a second value (including null) and verify again
        String secondValue = null;
        model.setFile(secondValue);
        assertNull("The file field should be null after setting null",
                   fileField.get(model));
    }
}
