package ch.qos.logback.core.model;

import ch.qos.logback.core.model.SerializeModelModel;
import org.junit.Test;
import static org.junit.Assert.*;

/**
 * Tests for {@link SerializeModelModel#setFile(String)}.
 */
public class SerializeModelModel_setFile_3_STest {

    @Test
    public void testSetFile() {
        // Arrange: create a fresh model instance
        SerializeModelModel model = new SerializeModelModel();

        // Act & Assert: setting a normal file name should be reflected by the getter
        String fileName = "logs/app.log";
        model.setFile(fileName);
        // The model is expected to expose the value via a getter named getFile()
        // (this is the standard naming convention used in Logback model classes)
        assertEquals("The file name should be stored unchanged", fileName, model.getFile());

        // Act & Assert: setting an empty string should be stored as‑is
        String empty = "";
        model.setFile(empty);
        assertEquals("Empty string should be stored unchanged", empty, model.getFile());

        // Act & Assert: setting null should result in a null value (no NPE should be thrown)
        model.setFile(null);
        assertNull("Null value should be stored as null", model.getFile());
    }
}
