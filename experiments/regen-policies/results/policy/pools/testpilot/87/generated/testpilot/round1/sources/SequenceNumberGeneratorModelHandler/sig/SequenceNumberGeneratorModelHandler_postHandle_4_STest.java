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
        // Arrange
        ModelInterpretationContext mic = Mockito.mock(ModelInterpretationContext.class);
        SequenceNumberGeneratorModel model = new SequenceNumberGeneratorModel();
        model.setName("myGenerator");
        // No class name – the handler should fall back to BasicSequenceNumberGenerator
        model.setClassName("");

        SequenceNumberGeneratorModelHandler handler = new SequenceNumberGeneratorModelHandler();

        // Act
        handler.postHandle(mic, model);

        // Assert – capture the object that the handler registers in the context
        ArgumentCaptor<Object> captor = ArgumentCaptor.forClass(Object.class);
        Mockito.verify(mic).addModelToContext(Mockito.eq("myGenerator"), captor.capture());

        Object registered = captor.getValue();
        assertThat("Registered object should be a SequenceNumberGenerator", registered, instanceOf(SequenceNumberGenerator.class));
        assertThat("It should be a BasicSequenceNumberGenerator", registered, instanceOf(BasicSequenceNumberGenerator.class));

        BasicSequenceNumberGenerator generator = (BasicSequenceNumberGenerator) registered;
        assertEquals("Generator name must be set from the model", "myGenerator", generator.getName());
    }
}
