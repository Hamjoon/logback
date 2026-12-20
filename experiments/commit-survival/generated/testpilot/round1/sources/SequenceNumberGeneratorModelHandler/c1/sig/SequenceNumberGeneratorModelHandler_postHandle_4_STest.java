package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.model.Model;
import ch.qos.logback.core.model.SequenceNumberGeneratorModel;
import ch.qos.logback.core.spi.BasicSequenceNumberGenerator;
import ch.qos.logback.core.spi.SequenceNumberGenerator;
import ch.qos.logback.core.util.OptionHelper;
import org.junit.Test;
import org.mockito.ArgumentCaptor;
import org.mockito.Mockito;

import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class SequenceNumberGeneratorModelHandler_postHandle_4_STest {

    @Test
    public void testPostHandle() throws Exception {
        // Arrange ------------------------------------------------------------
        // Create a model without a class attribute (default behaviour)
        SequenceNumberGeneratorModel model = new SequenceNumberGeneratorModel();

        // Mock the ModelInterpretationContext and its Context
        ModelInterpretationContext mic = Mockito.mock(ModelInterpretationContext.class);
        Context context = Mockito.mock(Context.class);
        Mockito.when(mic.getContext()).thenReturn(context);

        // The handler under test
        SequenceNumberGeneratorModelHandler handler = new SequenceNumberGeneratorModelHandler();

        // Act ----------------------------------------------------------------
        handler.postHandle(mic, model);

        // Assert -------------------------------------------------------------
        // Capture the arguments passed to Context.putObject(...)
        ArgumentCaptor<String> keyCaptor = ArgumentCaptor.forClass(String.class);
        ArgumentCaptor<Object> valueCaptor = ArgumentCaptor.forClass(Object.class);
        Mockito.verify(context).putObject(keyCaptor.capture(), valueCaptor.capture());

        // Verify the key used to store the generator
        assertThat(keyCaptor.getValue(), is("sequenceNumberGenerator"));

        // Verify the value is a BasicSequenceNumberGenerator (default)
        Object stored = valueCaptor.getValue();
        assertThat(stored, instanceOf(BasicSequenceNumberGenerator.class));

        // Additionally, ensure the stored object implements SequenceNumberGenerator
        assertTrue(stored instanceof SequenceNumberGenerator);
    }
}
