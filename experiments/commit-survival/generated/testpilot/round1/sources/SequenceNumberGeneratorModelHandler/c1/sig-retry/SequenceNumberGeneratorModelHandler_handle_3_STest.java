package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.model.ModelInterpretationContext;
import ch.qos.logback.core.model.SequenceNumberGeneratorModel;
import ch.qos.logback.core.model.ModelHandlerException;
import ch.qos.logback.core.spi.BasicSequenceNumberGenerator;
import org.junit.Test;
import org.mockito.ArgumentCaptor;
import org.mockito.Mockito;

import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class SequenceNumberGeneratorModelHandler_handle_3_STest {

    @Test
    public void testHandle() throws ModelHandlerException {
        // Arrange ------------------------------------------------------------
        // Mock the Context that will receive the generated SequenceNumberGenerator
        Context mockContext = Mockito.mock(Context.class);

        // Mock the ModelInterpretationContext to return the mocked Context
        ModelInterpretationContext mic = Mockito.mock(ModelInterpretationContext.class);
        Mockito.when(mic.getContext()).thenReturn(mockContext);

        // Create a plain SequenceNumberGeneratorModel (no custom class attribute)
        SequenceNumberGeneratorModel model = new SequenceNumberGeneratorModel();

        // The handler under test – it requires a Context in its constructor
        SequenceNumberGeneratorModelHandler handler = new SequenceNumberGeneratorModelHandler(mockContext);

        // Act ----------------------------------------------------------------
        handler.handle(mic, model);

        // Assert -------------------------------------------------------------
        // Capture the arguments passed to Context.putObject(...)
        ArgumentCaptor<String> keyCaptor = ArgumentCaptor.forClass(String.class);
        ArgumentCaptor<Object> valueCaptor = ArgumentCaptor.forClass(Object.class);
        Mockito.verify(mockContext).putObject(keyCaptor.capture(), valueCaptor.capture());

        // The key used by the handler is defined by Logback as "sequenceNumberGenerator"
        assertThat(keyCaptor.getValue(), is("sequenceNumberGenerator"));

        // The value must be a BasicSequenceNumberGenerator (the default implementation)
        Object capturedValue = valueCaptor.getValue();
        assertThat(capturedValue, instanceOf(BasicSequenceNumberGenerator.class));

        // The generator must have the same Context that we supplied
        BasicSequenceNumberGenerator generator = (BasicSequenceNumberGenerator) capturedValue;
        assertSame(mockContext, generator.getContext());
    }
}
