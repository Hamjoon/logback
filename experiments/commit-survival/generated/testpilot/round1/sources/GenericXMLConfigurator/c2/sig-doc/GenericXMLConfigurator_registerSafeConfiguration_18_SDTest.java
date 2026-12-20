package ch.qos.logback.core.joran;

import ch.qos.logback.core.model.Model;
import ch.qos.logback.core.joran.spi.SaxEventInterpreter;
import ch.qos.logback.core.joran.spi.SaxEventInterpretationContext;
import ch.qos.logback.core.model.processor.ModelInterpretationContext;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Field;

import static org.mockito.Mockito.*;

public class GenericXMLConfigurator_registerSafeConfiguration_18_SDTest {

    @Test
    public void testRegisterSafeConfiguration() throws Exception {
        // --- arrange ---------------------------------------------------------
        // mock the deep chain: interpreter -> interpretationContext -> modelInterpretationContext
        ModelInterpretationContext mic = mock(ModelInterpretationContext.class);
        SaxEventInterpretationContext sic = mock(SaxEventInterpretationContext.class);
        when(sic.getModelInterpretationContext()).thenReturn(mic);

        SaxEventInterpreter interpreter = mock(SaxEventInterpreter.class);
        when(interpreter.getInterpretationContext()).thenReturn(sic);

        // create the configurator and inject the mocked interpreter via reflection
        GenericXMLConfigurator configurator = new GenericXMLConfigurator();
        Field interpreterField = GenericXMLConfigurator.class.getDeclaredField("interpreter");
        interpreterField.setAccessible(true);
        interpreterField.set(configurator, interpreter);

        // a simple (empty) model instance – the content is irrelevant for this test
        Model top = new Model();

        // --- act -------------------------------------------------------------
        configurator.registerSafeConfiguration(top);

        // --- assert ----------------------------------------------------------
        // verify that the model interpretation context received the registration call
        verify(mic, times(1)).registerSafeConfiguration(top);
        // no other interactions should have happened
        verifyNoMoreInteractions(mic, sic, interpreter);
    }
}
