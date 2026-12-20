package ch.qos.logback.core.model;

import ch.qos.logback.core.model.AppenderRefModel;
import org.junit.Test;
import static org.junit.Assert.*;

public class AppenderRefModel_getRef_3_SBTest {

    @Test
    public void testGetRef() {
        // Create a fresh instance – the ref field should be null by default
        AppenderRefModel model = new AppenderRefModel();
        assertNull("Default ref should be null", model.getRef());

        // Set a concrete reference and verify the getter returns it
        String expectedRef = "myAppender";
        model.setRef(expectedRef);
        assertEquals("Getter should return the value set via setRef()", expectedRef, model.getRef());
    }
}
