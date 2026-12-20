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
// public String getRef()
public class AppenderRefModel_getRef_3_STest {

    @Test
    public void testGetRef() {
        // Create a fresh instance – the ref should be null by default.
        AppenderRefModel model = new AppenderRefModel();
        assertNull("Initial ref should be null", model.getRef());

        // Define a sample reference name and set it.
        String expectedRef = "myAppender";
        model.setRef(expectedRef);

        // Verify that getRef returns the value that was set.
        assertEquals("getRef should return the value set via setRef", expectedRef, model.getRef());
    }
}
