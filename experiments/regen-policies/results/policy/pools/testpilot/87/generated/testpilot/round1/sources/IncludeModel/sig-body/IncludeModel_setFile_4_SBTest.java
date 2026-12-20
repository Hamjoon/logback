package ch.qos.logback.core.model;

import ch.qos.logback.core.model.IncludeModel;
import org.junit.Test;
import static org.junit.Assert.*;

public class IncludeModel_setFile_4_SBTest {

    @Test
    public void testSetFile() {
        IncludeModel model = new IncludeModel();

        // normal non‑null value
        String filePath = "config/include.xml";
        model.setFile(filePath);
        assertEquals("The file property should be set to the supplied value.", filePath, model.getFile());

        // null value
        model.setFile(null);
        assertNull("The file property should become null when setFile(null) is called.", model.getFile());

        // empty string
        model.setFile("");
        assertEquals("The file property should accept an empty string.", "", model.getFile());
    }
}
