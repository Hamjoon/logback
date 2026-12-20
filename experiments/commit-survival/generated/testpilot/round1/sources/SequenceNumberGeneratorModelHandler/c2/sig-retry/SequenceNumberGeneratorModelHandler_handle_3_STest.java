package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.model.Model;
import ch.qos.logback.core.model.SequenceNumberGeneratorModel;
import ch.qos.logback.core.spi.BasicSequenceNumberGenerator;
import ch.qos.logback.core.util.OptionHelper;
import org.junit.Test;
import org.mockito.ArgumentCaptor;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

import static org.mockito.Mockito.*;

import ch.qos.logback.core.model.processor.ModelInterpretationContext; // added import

public class SequenceNumberGeneratorModelHandler_handle_3_STest {

    @Test
    public void testHandle() throws Exception {
        // Arrange ------------------------------------------------------------
        // Mock the Logback Context that will receive the generated object
        Context mockContext = mock(Context.class);

        // Mock the ModelInterpretationContext to return the mocked Context
        ModelInterpretationContext mic = mock(ModelInterpretationContext.class);
        when(mic.getContext()).thenReturn(mockContext);

        // Create a model instance without a custom class attribute
        SequenceNumberGeneratorModel model = new SequenceNumberGeneratorModel();
        // (no need to set anything – the default path should be taken)

        // The handler under test – it requires a Context in its constructor
        SequenceNumberGeneratorModelHandler handler = new SequenceNumberGeneratorModelHandler(mockContext);

        // Act ----------------------------------------------------------------
        handler.handle(mic, model);

        // Assert -------------------------------------------------------------
        // Capture the arguments passed to Context.putObject
        ArgumentCaptor<String> keyCaptor = ArgumentCaptor.forClass(String.class);
        ArgumentCaptor<Object> valueCaptor = ArgumentCaptor.forClass(Object.class);
        verify(mockContext, times(1)).putObject(keyCaptor.capture(), valueCaptor.capture());

        // Verify the key used to store the generator
        assertEquals("sequenceNumberGenerator", keyCaptor.getValue());

        // Verify the value is a BasicSequenceNumberGenerator instance
        Object stored = valueCaptor.getValue();
        assertThat(stored, instanceOf(BasicSequenceNumberGenerator.class));

        // Additionally, ensure the stored generator is not null
        assertNotNull(stored);
    }
}
