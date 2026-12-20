package ch.qos.logback.core.model;

import org.junit.Test;
import static org.junit.Assert.*;

public class IncludeModel_getFile_3_SBTest {

    @Test
    public void testGetFile() {
        // Create a fresh IncludeModel instance.
        IncludeModel model = new IncludeModel();

        // By default the file property should be null.
        assertNull("The default file value should be null", model.getFile());

        // Set a concrete file name and verify the getter returns it.
        String expectedFile = "config/include.xml";
        model.setFile(expectedFile);
        assertEquals("The getter should return the value set via the setter",
                     expectedFile, model.getFile());
    }
}
