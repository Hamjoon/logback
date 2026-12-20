package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.model.Model;
import ch.qos.logback.core.spi.BasicSequenceNumberGenerator;
import ch.qos.logback.core.spi.SequenceNumberGenerator;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Field;

import static org.junit.Assert.*;
import static org.mockito.Mockito.*;

public class SequenceNumberGeneratorModelHandler_postHandle_4_SBTest {

    @Test
    public void testPostHandle() throws Exception {
        // ----- Arrange -------------------------------------------------------
        // Mock the ModelInterpretationContext
        ModelInterpretationContext mic = mock(ModelInterpretationContext.class);
        // Mock a generic Model (its content is irrelevant for this test)
        Model model = mock(Model.class);
        // Create a real SequenceNumberGenerator instance
        SequenceNumberGenerator generator = new BasicSequenceNumberGenerator();
        // Mock the Context that will receive the generator registration
        Context context = mock(Context.class);

        // Configure the mic to return the generator when peekObject() is called
        when(mic.peekObject()).thenReturn(generator);

        // Create the handler under test
        SequenceNumberGeneratorModelHandler handler = new SequenceNumberGeneratorModelHandler();

        // Use reflection to inject the required fields (they are package‑private in the source)
        Field seqField = SequenceNumberGeneratorModelHandler.class.getDeclaredField("sequenceNumberGenerator");
        seqField.setAccessible(true);
        seqField.set(handler, generator);

        Field ctxField = SequenceNumberGeneratorModelHandler.class.getDeclaredField("context");
        ctxField.setAccessible(true);
        ctxField.set(handler, context);

        Field errorField = SequenceNumberGeneratorModelHandler.class.getDeclaredField("inError");
        errorField.setAccessible(true);
        errorField.setBoolean(handler, false);

        // ----- Act -----------------------------------------------------------
        handler.postHandle(mic, model);

        // ----- Assert ---------------------------------------------------------
        // Verify that the object was popped from the stack
        verify(mic, times(1)).popObject();

        // Verify that the context received the generator registration
        verify(context, times(1)).setSequenceNumberGenerator(generator);
    }
}
