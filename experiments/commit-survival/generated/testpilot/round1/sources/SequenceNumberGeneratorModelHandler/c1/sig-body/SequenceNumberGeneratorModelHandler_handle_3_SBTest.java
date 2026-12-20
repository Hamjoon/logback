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

public class SequenceNumberGeneratorModelHandler_handle_3_SBTest {

    @Test
    public void testHandle() throws Exception {
        // Mock the required collaborators
        Context mockContext = Mockito.mock(Context.class);
        ModelInterpretationContext mic = Mockito.mock(ModelInterpretationContext.class);
        SequenceNumberGeneratorModel model = Mockito.mock(SequenceNumberGeneratorModel.class);

        // Use a real SequenceNumberGenerator implementation that Logback provides
        String className = BasicSequenceNumberGenerator.class.getName();

        // Stub model to return the class name
        Mockito.when(model.getClassName()).thenReturn(className);
        // Stub mic.getImport to simply return the supplied class name (no import translation)
        Mockito.when(mic.getImport(className)).thenReturn(className);

        // Create the handler and inject the mock Context
        SequenceNumberGeneratorModelHandler handler = new SequenceNumberGeneratorModelHandler();
        // The handler inherits ContextAwareBase, which provides setContext()
        handler.setContext(mockContext);

        // Invoke the method under test
        handler.handle(mic, model);

        // Capture the object that was pushed onto the ModelInterpretationContext stack
        ArgumentCaptor<Object> pushCaptor = ArgumentCaptor.forClass(Object.class);
        Mockito.verify(mic).pushObject(pushCaptor.capture());

        Object pushed = pushCaptor.getValue();
        assertTrue("Pushed object should be a SequenceNumberGenerator", pushed instanceof SequenceNumberGenerator);

        SequenceNumberGenerator generator = (SequenceNumberGenerator) pushed;
        // Verify that the concrete type is the one we expected
        assertEquals("Generator should be an instance of BasicSequenceNumberGenerator",
                BasicSequenceNumberGenerator.class, generator.getClass());

        // Verify that the generator's context was set to the mock context
        // BasicSequenceNumberGenerator extends ContextAwareBase which provides getContext()
        Context generatorContext = ((BasicSequenceNumberGenerator) generator).getContext();
        assertSame("Generator's context should be the mock context", mockContext, generatorContext);
    }
}
