package ch.qos.logback.core.model;

import ch.qos.logback.core.model.AppenderRefModel;
import org.junit.Test;
import static org.junit.Assert.*;

public class AppenderRefModel_setRef_4_STest {

    @Test
    public void testSetRef() {
        // Arrange: create a fresh model instance
        AppenderRefModel model = new AppenderRefModel();

        // Pre‑condition: the reference should be null before any setter call
        assertNull("Initial ref should be null", model.getRef());

        // Act: set a non‑null reference
        String firstRef = "FILE_APPENDER";
        model.setRef(firstRef);

        // Assert: the getter must return the value that was set
        assertEquals("Ref should match the value set", firstRef, model.getRef());

        // Act: set the reference to null (edge case)
        model.setRef(null);

        // Assert: the getter should now return null again
        assertNull("Ref should be null after setting null", model.getRef());
    }
}
