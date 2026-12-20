package ch.qos.logback.core.model;

import ch.qos.logback.core.model.AppenderRefModel;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;

public class AppenderRefModel_setRef_4_SBTest {

    @Test
    public void testSetRef() throws Exception {
        // Arrange: create a fresh model instance
        AppenderRefModel model = new AppenderRefModel();

        // Act & Assert: set a non‑null reference and verify the internal state
        String firstRef = "myAppender";
        model.setRef(firstRef);
        Field refField = AppenderRefModel.class.getDeclaredField("ref");
        refField.setAccessible(true);
        assertEquals("The ref field should contain the value passed to setRef()", firstRef, refField.get(model));

        // Act & Assert: set a null reference and verify the internal state updates accordingly
        model.setRef(null);
        assertNull("The ref field should be null after setting a null value", refField.get(model));

        // Act & Assert: set an empty string and verify it is stored as‑is
        String emptyRef = "";
        model.setRef(emptyRef);
        assertEquals("The ref field should store an empty string unchanged", emptyRef, refField.get(model));
    }
}
