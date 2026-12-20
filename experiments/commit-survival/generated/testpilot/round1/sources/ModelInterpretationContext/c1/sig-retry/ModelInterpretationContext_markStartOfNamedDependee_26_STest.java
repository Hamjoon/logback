package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.model.Model;
import org.junit.Test;
import org.mockito.Mockito;

import static org.junit.Assert.*;

public class ModelInterpretationContext_markStartOfNamedDependee_26_STest {

    @Test
    public void testMarkStartOfNamedDependee() {
        // Arrange: create a mock Context and a fresh ModelInterpretationContext
        Context mockContext = Mockito.mock(Context.class);
        ModelInterpretationContext mic = new ModelInterpretationContext(mockContext);

        // Act: mark the start of a named dependee
        String dependeeName = "myDependee";
        mic.markStartOfNamedDependee(dependeeName);

        // Assert: the value associated with the named dependee should be null until resolved
        Model beforeResolution = mic.getNamedDependee(dependeeName);
        assertNull("The value associated with the named dependee should be null until resolved",
                beforeResolution);

        // Act again: resolve the dependee
        Model mockModel = Mockito.mock(Model.class);
        mic.markEndOfNamedDependee(dependeeName, mockModel);

        // Assert: after resolution the stored model should be the one we supplied
        Model afterResolution = mic.getNamedDependee(dependeeName);
        assertSame("After resolution the stored model should be the one provided to markEndOfNamedDependee",
                mockModel, afterResolution);
    }
}
