package ch.qos.logback.core.model;

import ch.qos.logback.core.model.PropertyModel;
import org.junit.Test;
import static org.junit.Assert.*;

public class PropertyModel_setFile_8_STest {

    @Test
    public void testSetFile() {
        PropertyModel model = new PropertyModel();

        // normal non‑empty value
        String filePath = "src/main/resources/app.properties";
        model.setFile(filePath);
        assertEquals("The file path should be stored unchanged", filePath, model.getFile());

        // null value should be accepted and stored as null
        model.setFile(null);
        assertNull("Setting a null file should result in a null field", model.getFile());

        // empty string should be stored as‑is
        model.setFile("");
        assertEquals("An empty string should be stored unchanged", "", model.getFile());
    }
}
