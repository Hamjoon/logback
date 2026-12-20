package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.joran.JoranConfiguratorBase;
import ch.qos.logback.core.model.Model;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Field;

import static org.junit.Assert.*;

public class ModelInterpretationContext_setConfiguratorHint_16_SBTest {

    @Test
    public void testSetConfiguratorHint() throws Exception {
        // Arrange: create mocks for the constructor dependencies
        Model mockModel = Mockito.mock(Model.class);
        Context mockContext = Mockito.mock(Context.class);
        JoranConfiguratorBase mockConfigurator = Mockito.mock(JoranConfiguratorBase.class);

        // The concrete constructor used by Logback is:
        // ModelInterpretationContext(Model model, Context context, JoranConfiguratorBase configurator)
        ModelInterpretationContext mic = new ModelInterpretationContext(mockModel, mockContext, mockConfigurator);

        // Act: set a configurator hint
        Object hint = "my-configurator-hint";
        mic.setConfiguratorHint(hint);

        // Assert: the private field 'configuratorHint' now holds the supplied hint
        Field hintField = ModelInterpretationContext.class.getDeclaredField("configuratorHint");
        hintField.setAccessible(true);
        Object actualHint = hintField.get(mic);
        assertSame("Configurator hint should be stored unchanged", hint, actualHint);
    }
}
