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

public class SequenceNumberGeneratorModelHandler_postHandle_4_STest {

    @Test
    public void testPostHandle() throws Exception {
        // ----- arrange -------------------------------------------------------
        // mock the Logback Context
        Context mockContext = Mockito.mock(Context.class);
        // mock the ModelInterpretationContext to return the mocked Context
        ModelInterpretationContext mic = Mockito.mock(ModelInterpretationContext.class);
        Mockito.when(mic.getContext()).thenReturn(mockContext);

        // create a real SequenceNumberGeneratorModel and configure it
        SequenceNumberGeneratorModel model = new SequenceNumberGeneratorModel();
        final String generatorName = "mySeqGen";
        final String generatorClass = BasicSequenceNumberGenerator.class.getName();

        // the model uses the property name "clazz" for the class name
        model.setName(generatorName);
        model.setClazz(generatorClass);

        // make the context behave like a simple map for getObject/putObject
        Mockito.when(mockContext.getObject(generatorName)).thenReturn(null);
        Mockito.doAnswer(invocation -> null)
               .when(mockContext)
               .putObject(Mockito.eq(generatorName), Mockito.any());

        // ----- act -----------------------------------------------------------
        // the handler needs the Context in its constructor
        SequenceNumberGeneratorModelHandler handler = new SequenceNumberGeneratorModelHandler(mockContext);
        handler.postHandle(mic, model);

        // ----- assert ---------------------------------------------------------
        // verify that the handler attempted to store an object under the expected name
        Mockito.verify(mockContext).putObject(Mockito.eq(generatorName), Mockito.any());

        // capture the actual object that was stored
        ArgumentCaptor<Object> captor = ArgumentCaptor.forClass(Object.class);
        Mockito.verify(mockContext).putObject(Mockito.eq(generatorName), captor.capture());

        Object stored = captor.getValue();
        assertNotNull("A generator should have been stored in the context", stored);
        assertTrue("Stored object should be a SequenceNumberGenerator",
                stored instanceof SequenceNumberGenerator);
        assertTrue("Stored object should be an instance of BasicSequenceNumberGenerator",
                stored instanceof BasicSequenceNumberGenerator);
    }
}
