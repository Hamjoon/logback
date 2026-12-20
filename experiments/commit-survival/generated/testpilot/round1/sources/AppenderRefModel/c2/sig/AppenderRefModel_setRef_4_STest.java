package ch.qos.logback.core.model;

import ch.qos.logback.core.model.AppenderRefModel;
import org.junit.Test;
import static org.junit.Assert.*;

public class AppenderRefModel_setRef_4_STest {

    @Test
    public void testSetRef() {
        // Create a fresh model instance
        AppenderRefModel model = new AppenderRefModel();

        // Initially the reference should be null (default state)
        assertNull("Initial ref should be null", model.getRef());

        // Set a non‑null reference and verify it is stored correctly
        String firstRef = "FILE";
        model.setRef(firstRef);
        assertEquals("Ref should be set to the first value", firstRef, model.getRef());

        // Change the reference to a different value and verify the update
        String secondRef = "CONSOLE";
        model.setRef(secondRef);
        assertEquals("Ref should be updated to the second value", secondRef, model.getRef());

        // Setting the reference to null should clear the stored value
        model.setRef(null);
        assertNull("Ref should be null after setting to null", model.getRef());
    }
}
