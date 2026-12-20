package ch.qos.logback.core.model;

import ch.qos.logback.core.model.AppenderRefModel;
import org.junit.Test;
import static org.junit.Assert.*;

public class AppenderRefModel_getRef_3_STest {

    @Test
    public void testGetRef() {
        // Create a fresh instance – the ref should be null by default.
        AppenderRefModel model = new AppenderRefModel();
        assertNull("The default ref value must be null", model.getRef());

        // Assign a concrete reference and verify that the getter returns it.
        String expectedRef = "FILE_APPENDER";
        model.setRef(expectedRef);
        assertEquals("The getter should return the value set via setRef()", expectedRef, model.getRef());
    }
}
