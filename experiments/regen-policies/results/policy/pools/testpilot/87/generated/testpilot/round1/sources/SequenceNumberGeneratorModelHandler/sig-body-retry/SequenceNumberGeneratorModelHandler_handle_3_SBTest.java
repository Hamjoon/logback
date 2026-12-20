package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.model.SequenceNumberGeneratorModel;
import ch.qos.logback.core.spi.BasicSequenceNumberGenerator;
import ch.qos.logback.core.spi.SequenceNumberGenerator;
import org.junit.Test;
import org.mockito.ArgumentCaptor;
import org.mockito.Mockito;

import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class SequenceNumberGeneratorModelHandler_handle_3_SBTest {

    @Test
    public void testHandle() throws Exception {
        // Arrange ------------------------------------------------------------
        // a real Context implementation
        Context context = new ContextBase();

        // the handler under test – it requires a Context in its constructor
        SequenceNumberGeneratorModelHandler handler = new SequenceNumberGeneratorModelHandler(context);
        // (the call to setContext is optional because the constructor already set it,
        // but it does no harm and keeps the original test intent)
        handler.setContext(context);

        // mock ModelInterpretationContext
        ModelInterpretationContext mic = Mockito.mock(ModelInterpretationContext.class);

        // mock SequenceNumberGeneratorModel with a valid class name
        SequenceNumberGeneratorModel model = Mockito.mock(SequenceNumberGeneratorModel.class);
        String className = BasicSequenceNumberGenerator.class.getName();
        Mockito.when(model.getClassName()).thenReturn(className);
        // mic.getImport should return the same class name (no aliasing)
        Mockito.when(mic.getImport(className)).thenReturn(className);

        // Act ----------------------------------------------------------------
        handler.handle(mic, model);

        // Assert -------------------------------------------------------------
        // capture the object that was pushed onto the mic
        ArgumentCaptor<Object> captor = ArgumentCaptor.forClass(Object.class);
        Mockito.verify(mic).pushObject(captor.capture());

        Object pushed = captor.getValue();
        assertThat(pushed, instanceOf(SequenceNumberGenerator.class));

        // the concrete type should be BasicSequenceNumberGenerator
        assertEquals(BasicSequenceNumberGenerator.class, pushed.getClass());

        // the context of the created generator must be the one we supplied
        BasicSequenceNumberGenerator generator = (BasicSequenceNumberGenerator) pushed;
        assertSame(context, generator.getContext());
    }
}
