package ch.qos.logback.core.model;

import ch.qos.logback.core.model.AppenderRefModel;
import org.junit.Test;
import static org.junit.Assert.*;

public class AppenderRefModel_getRef_3_SBTest {

    @Test
    public void testGetRef() {
        // Create a fresh instance
        AppenderRefModel model = new AppenderRefModel();

        // By default the ref property should be null
        assertNull("Initial ref should be null", model.getRef());

        // Set a known value
        String expectedRef = "FILE_APPENDER";
        model.setRef(expectedRef);

        // Verify that getRef returns the value we set
        assertEquals("getRef should return the value set via setRef", expectedRef, model.getRef());
    }
}
