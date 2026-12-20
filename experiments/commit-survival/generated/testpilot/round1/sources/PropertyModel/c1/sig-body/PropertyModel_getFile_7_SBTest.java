package ch.qos.logback.core.model;

import ch.qos.logback.core.model.PropertyModel;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

public class PropertyModel_getFile_7_SBTest {

    @Test
    public void testGetFile() throws Exception {
        // Instance with a non‑null file value
        PropertyModel modelWithFile = new PropertyModel();
        java.lang.reflect.Field fileField = PropertyModel.class.getDeclaredField("file");
        fileField.setAccessible(true);
        fileField.set(modelWithFile, "myLogFile.log");

        assertEquals("myLogFile.log", modelWithFile.getFile());

        // Instance with the default (null) file value
        PropertyModel modelWithoutFile = new PropertyModel();
        assertNull("Expected default file to be null", modelWithoutFile.getFile());
    }
}
