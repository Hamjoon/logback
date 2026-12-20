package ch.qos.logback.core.model;

import ch.qos.logback.core.model.PropertyModel;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;

/**
 * Tests for {@link PropertyModel#setFile(String)}.
 */
public class PropertyModel_setFile_8_STest {

    @Test
    public void testSetFile() throws Exception {
        PropertyModel model = new PropertyModel();

        // 1. Normal non‑null value
        String filePath = "src/main/resources/logback-test.xml";
        model.setFile(filePath);

        Field fileField = PropertyModel.class.getDeclaredField("file");
        fileField.setAccessible(true);
        Object storedValue = fileField.get(model);
        assertEquals("The file field should contain the value passed to setFile()", filePath, storedValue);

        // 2. Null value – the field should be cleared
        model.setFile(null);
        Object clearedValue = fileField.get(model);
        assertNull("The file field should be null after setFile(null)", clearedValue);
    }
}
