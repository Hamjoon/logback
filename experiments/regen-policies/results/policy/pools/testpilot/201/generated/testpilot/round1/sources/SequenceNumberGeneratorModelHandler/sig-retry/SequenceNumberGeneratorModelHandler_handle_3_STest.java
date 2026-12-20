package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.model.ModelInterpretationContext;
import ch.qos.logback.core.model.SequenceNumberGeneratorModel;
import ch.qos.logback.core.spi.BasicSequenceNumberGenerator;
import ch.qos.logback.core.spi.SequenceNumberGenerator;
import org.junit.Test;
import org.mockito.ArgumentCaptor;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.instanceOf;
import static org.junit.Assert.assertEquals;
import static org.mockito.Mockito.*;

public class SequenceNumberGeneratorModelHandler_handle_3_STest {

    @Test
    public void testHandle() throws Exception {
        // Mock the ModelInterpretationContext and its Context
        ModelInterpretationContext mic = mock(ModelInterpretationContext.class);
        Context context = mock(Context.class);
        when(mic.getContext()).thenReturn(context);

        // Mock the model and make it return the fully‑qualified name of BasicSequenceNumberGenerator
        SequenceNumberGeneratorModel model = mock(SequenceNumberGeneratorModel.class);
        when(model.getClassName()).thenReturn(BasicSequenceNumberGenerator.class.getName());

        // Create the handler under test – it requires a Context in its constructor
        SequenceNumberGeneratorModelHandler handler = new SequenceNumberGeneratorModelHandler(context);

        // Invoke the method
        handler.handle(mic, model);

        // Capture the arguments passed to Context.putObject(...)
        ArgumentCaptor<String> keyCaptor = ArgumentCaptor.forClass(String.class);
        ArgumentCaptor<Object> valueCaptor = ArgumentCaptor.forClass(Object.class);
        verify(context, times(1)).putObject(keyCaptor.capture(), valueCaptor.capture());

        // Verify the key used is the standard one for the sequence number generator
        assertEquals("SEQ_NUM_GENERATOR", keyCaptor.getValue());

        // Verify the value is a SequenceNumberGenerator (specifically a BasicSequenceNumberGenerator)
        Object stored = valueCaptor.getValue();
        assertThat(stored, instanceOf(SequenceNumberGenerator.class));
        assertThat(stored, instanceOf(BasicSequenceNumberGenerator.class));
    }
}
