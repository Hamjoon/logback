package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.model.Model;
import ch.qos.logback.core.model.SequenceNumberGeneratorModel;
import ch.qos.logback.core.spi.BasicSequenceNumberGenerator;
import ch.qos.logback.core.spi.SequenceNumberGenerator;
import ch.qos.logback.core.util.OptionHelper;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

/**
 * Tests for {@link SequenceNumberGeneratorModelHandler#postHandle(ModelInterpretationContext, Model)}.
 */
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
        // the name under which the generator will be stored in the context
        final String generatorName = "mySeqGen";
        // the fully‑qualified class name of the generator to instantiate
        final String generatorClass = BasicSequenceNumberGenerator.class.getName();

        model.setName(generatorName);
        model.setClass(generatorClass);

        // make the context behave like a simple map for getObject/putObject
        // (initially there is no object with the given name)
        Mockito.when(mockContext.getObject(generatorName)).thenReturn(null);

        // capture the object that the handler puts into the context
        Mockito.doAnswer(invocation -> {
            // just return null – we only care that putObject was called
            return null;
        }).when(mockContext).putObject(Mockito.eq(generatorName), Mockito.any());

        // ----- act -----------------------------------------------------------
        SequenceNumberGeneratorModelHandler handler = new SequenceNumberGeneratorModelHandler();
        handler.postHandle(mic, model);

        // ----- assert ---------------------------------------------------------
        // verify that the handler attempted to store an object under the expected name
        Mockito.verify(mockContext).putObject(Mockito.eq(generatorName), Mockito.any());

        // capture the actual object that was stored
        // (use an ArgumentCaptor for clarity)
        org.mockito.ArgumentCaptor<Object> captor = org.mockito.ArgumentCaptor.forClass(Object.class);
        Mockito.verify(mockContext).putObject(Mockito.eq(generatorName), captor.capture());

        Object stored = captor.getValue();
        assertNotNull("A generator should have been stored in the context", stored);
        assertTrue("Stored object should be a SequenceNumberGenerator",
                stored instanceof SequenceNumberGenerator);
        assertTrue("Stored object should be an instance of BasicSequenceNumberGenerator",
                stored instanceof BasicSequenceNumberGenerator);
    }
}
