package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.model.Model;
import ch.qos.logback.core.spi.SequenceNumberGenerator;
import org.junit.Test;

import static org.mockito.Mockito.*;

public class SequenceNumberGeneratorModelHandler_postHandle_4_SBTest {

    @Test
    public void testPostHandle() throws Exception {
        // Mock the Context that will receive the SequenceNumberGenerator
        Context mockContext = mock(Context.class);

        // Create the handler under test
        SequenceNumberGeneratorModelHandler handler = new SequenceNumberGeneratorModelHandler(mockContext);

        // Mock the ModelInterpretationContext and Model
        ModelInterpretationContext mic = mock(ModelInterpretationContext.class);
        Model model = mock(Model.class);

        // Create a mock SequenceNumberGenerator that will be on the stack
        SequenceNumberGenerator mockGenerator = mock(SequenceNumberGenerator.class);

        // Simulate the stack containing the generator
        when(mic.peekObject()).thenReturn(mockGenerator);

        // Invoke the method under test
        handler.postHandle(mic, model);

        // Verify that the object was popped from the stack
        verify(mic, times(1)).popObject();

        // Verify that the context was registered with the generator from the stack
        verify(mockContext, times(1)).setSequenceNumberGenerator(mockGenerator);
    }
}
