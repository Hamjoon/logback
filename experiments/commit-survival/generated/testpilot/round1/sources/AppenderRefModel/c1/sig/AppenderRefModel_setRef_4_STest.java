package ch.qos.logback.core.model;

import ch.qos.logback.core.model.AppenderRefModel;
import ch.qos.logback.core.model.processor.PhaseIndicator;
import ch.qos.logback.core.model.processor.ProcessingPhase;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

// ch.qos.logback.core.model.AppenderRefModel
// public void setRef(String ref)
public class AppenderRefModel_setRef_4_STest {

    @Test
    public void testSetRef() {
        // Create a fresh model instance
        AppenderRefModel model = new AppenderRefModel();

        // Verify that the default ref is null
        assertNull("Initial ref should be null", model.getRef());

        // Set a non‑null reference and verify it is stored correctly
        String firstRef = "myAppender";
        model.setRef(firstRef);
        assertEquals("Ref should be set to the provided value", firstRef, model.getRef());

        // Change the reference to another value and verify the update
        String secondRef = "anotherAppender";
        model.setRef(secondRef);
        assertEquals("Ref should be updated to the new value", secondRef, model.getRef());

        // Set the reference to null and verify that the model reflects this
        model.setRef(null);
        assertNull("Ref should be null after setting null", model.getRef());
    }
}
