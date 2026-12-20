package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.model.ModelInterpretationContext;
import org.junit.Test;
import org.mockito.Mockito;

import static org.junit.Assert.*;

public class NOPModelHandler_makeInstance_1_STest {

    @Test
    public void testMakeInstance() {
        // Arrange: create mock collaborators
        Context mockContext = Mockito.mock(Context.class);
        ModelInterpretationContext mockMic = Mockito.mock(ModelInterpretationContext.class);

        // Act: invoke the static factory method
        NOPModelHandler handler = NOPModelHandler.makeInstance(mockContext, mockMic);

        // Assert: a non‑null instance of the correct type is returned
        assertNotNull("makeInstance should not return null", handler);
        assertTrue("Returned object should be an instance of NOPModelHandler",
                handler instanceof NOPModelHandler);
    }
}
