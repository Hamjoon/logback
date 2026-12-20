package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.model.Model;
import org.junit.Test;
import org.mockito.Mockito;

import static org.junit.Assert.*;

public class ModelInterpretationContext_isNamedDependeeStarted_25_STest {

    @Test
    public void testIsNamedDependeeStarted() {
        // Arrange: create a mock Context and a ModelInterpretationContext instance.
        Context mockContext = Mockito.mock(Context.class);
        Model dummyModel = null; // the model is not needed for this test
        ModelInterpretationContext mic = new ModelInterpretationContext(mockContext, dummyModel);

        // Act & Assert: initially the named dependee should not be marked as started.
        assertFalse("Dependee should not be started before registration",
                mic.isNamedDependeeStarted("myAppender"));

        // Register the named dependee as started using the correct public API.
        mic.registerNamedDependeeStarted("myAppender");

        // Verify that the method now reports the dependee as started.
        assertTrue("Dependee should be reported as started after registration",
                mic.isNamedDependeeStarted("myAppender"));

        // A different name should still be reported as not started.
        assertFalse("Different dependee should still be reported as not started",
                mic.isNamedDependeeStarted("otherAppender"));
    }
}
