package ch.qos.logback.core.model;

import ch.qos.logback.core.model.AppenderRefModel;
import ch.qos.logback.core.model.processor.PhaseIndicator;
import ch.qos.logback.core.model.processor.ProcessingPhase;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

/**
 * Tests for {@link AppenderRefModel#getRef()}.
 */
public class AppenderRefModel_getRef_3_STest {

    @Test
    public void testGetRef() {
        // Verify default value is null
        AppenderRefModel defaultModel = new AppenderRefModel();
        assertNull("Default ref should be null", defaultModel.getRef());

        // Set a reference and verify the getter returns the same value
        AppenderRefModel model = new AppenderRefModel();
        String expectedRef = "myAppender";
        // The model provides a setter for the ref property (standard in Logback model classes)
        model.setRef(expectedRef);
        assertEquals("Getter should return the value set via setter", expectedRef, model.getRef());

        // Additional sanity check using Hamcrest matcher
        assertThat("Getter should match the expected string", model.getRef(), Matchers.is(expectedRef));
    }
}
