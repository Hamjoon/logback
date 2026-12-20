package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.model.Model;
import ch.qos.logback.core.spi.SequenceNumberGenerator;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Field;

import static org.junit.Assert.*;
import static org.mockito.Mockito.*;

public class SequenceNumberGeneratorModelHandler_postHandle_4_SBTest {

    @Test
    public void testPostHandle() throws Exception {
        // Mock the Context that will receive the SequenceNumberGenerator
        Context mockContext = mock(Context.class);

        // Create the handler under test
        SequenceNumberGeneratorModelHandler handler = new SequenceNumberGeneratorModelHandler(mockContext);

        // Retrieve the private sequenceNumberGenerator field from the handler
        Field seqField = SequenceNumberGeneratorModelHandler.class.getDeclaredField("sequenceNumberGenerator");
        seqField.setAccessible(true);
        SequenceNumberGenerator seqGenerator = (SequenceNumberGenerator) seqField.get(handler);
        assertNotNull("Handler should have a non‑null sequenceNumberGenerator", seqGenerator);

        // Mock the ModelInterpretationContext and Model
        ModelInterpretationContext mic = mock(ModelInterpretationContext.class);
        Model model = mock(Model.class);

        // Simulate the stack containing the correct generator
        when(mic.peekObject()).thenReturn(seqGenerator);

        // Invoke the method under test
        handler.postHandle(mic, model);

        // Verify that the object was popped from the stack
        verify(mic, times(1)).popObject();

        // Verify that the context was registered with the generator
        verify(mockContext, times(1)).setSequenceNumberGenerator(seqGenerator);
    }
}
