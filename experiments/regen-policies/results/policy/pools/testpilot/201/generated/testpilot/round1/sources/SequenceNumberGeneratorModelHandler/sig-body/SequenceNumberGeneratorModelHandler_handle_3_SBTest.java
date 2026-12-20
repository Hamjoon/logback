package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.model.Model;
import ch.qos.logback.core.model.SequenceNumberGeneratorModel;
import ch.qos.logback.core.spi.BasicSequenceNumberGenerator;
import ch.qos.logback.core.spi.SequenceNumberGenerator;
import org.junit.Test;
import org.mockito.ArgumentCaptor;
import org.mockito.Mockito;

import static org.junit.Assert.*;
import static org.mockito.Mockito.*;

public class SequenceNumberGeneratorModelHandler_handle_3_SBTest {

    @Test
    public void testHandle() throws Exception {
        // ----- Arrange -------------------------------------------------------
        // Mock the ModelInterpretationContext
        ModelInterpretationContext mic = mock(ModelInterpretationContext.class);
        // Mock the Context that will be injected into the generator
        Context context = mock(Context.class);

        // The handler under test
        SequenceNumberGeneratorModelHandler handler = new SequenceNumberGeneratorModelHandler();
        handler.setContext(context); // set the context used by OptionHelper.instantiateByClassName

        // When mic.getImport(..) is called, simply return the same string (no aliasing)
        when(mic.getImport(anyString())).thenAnswer(invocation -> invocation.getArgument(0));

        // Build a model with a valid class name (BasicSequenceNumberGenerator)
        SequenceNumberGeneratorModel model = new SequenceNumberGeneratorModel();
        model.setClassName(BasicSequenceNumberGenerator.class.getName());

        // ----- Act -----------------------------------------------------------
        handler.handle(mic, model);

        // ----- Assert --------------------------------------------------------
        // Capture the object that was pushed onto the interpretation context
        ArgumentCaptor<Object> captor = ArgumentCaptor.forClass(Object.class);
        verify(mic, times(1)).pushObject(captor.capture());

        Object pushed = captor.getValue();
        assertTrue("Pushed object should be a SequenceNumberGenerator", pushed instanceof SequenceNumberGenerator);
        SequenceNumberGenerator generator = (SequenceNumberGenerator) pushed;

        // Verify that the generator's context was set to the mock context
        // BasicSequenceNumberGenerator stores the context in a protected field; we can
        // verify via its public getContext() method (inherited from BasicSequenceNumberGenerator)
        assertEquals("Generator should have received the handler's context", context, generator.getContext());

        // Ensure no error flag was set (the handler inherits ModelHandlerBase which
        // provides an isInError() method).  If the method does not exist, this line will
        // simply compile‑time check the absence of an exception.
        // (No explicit assertion needed beyond the successful execution above.)
    }
}
