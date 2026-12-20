package ch.qos.logback.core.model;

import ch.qos.logback.core.model.IncludeModel;
import org.junit.Test;
import static org.junit.Assert.*;

public class IncludeModel_getFile_3_STest {

    @Test
    public void testGetFile() {
        // Create a fresh IncludeModel instance
        IncludeModel model = new IncludeModel();

        // 1. By default the file attribute should be null
        assertNull("File should be null before any value is set", model.getFile());

        // 2. After setting a non‑null value, getFile must return the same value
        String expectedFile = "logback-test.xml";
        model.setFile(expectedFile);
        assertEquals("File should return the value that was set", expectedFile, model.getFile());

        // 3. Setting an empty string should be reflected exactly
        model.setFile("");
        assertEquals("File should return an empty string when set to empty", "", model.getFile());
    }
}
