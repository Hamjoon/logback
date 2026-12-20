package ch.qos.logback.core.model;

import ch.qos.logback.core.model.IncludeModel;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;

/**
 * Tests for {@link IncludeModel#setFile(String)}.
 */
public class IncludeModel_setFile_4_SBTest {

    @Test
    public void testSetFile() throws Exception {
        IncludeModel model = new IncludeModel();

        // first, set a non‑null value and verify the private field is updated
        String expectedPath = "config/include.xml";
        model.setFile(expectedPath);

        Field fileField = IncludeModel.class.getDeclaredField("file");
        fileField.setAccessible(true);
        Object actual = fileField.get(model);
        assertEquals("The file field should contain the value passed to setFile()", expectedPath, actual);

        // second, set a null value and verify the field becomes null
        model.setFile(null);
        Object afterNull = fileField.get(model);
        assertNull("The file field should be null after calling setFile(null)", afterNull);
    }
}
