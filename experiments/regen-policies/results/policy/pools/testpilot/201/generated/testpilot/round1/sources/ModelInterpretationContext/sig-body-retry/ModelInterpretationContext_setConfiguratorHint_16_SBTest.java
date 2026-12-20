package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.Context;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Field;

import static org.junit.Assert.*;

public class ModelInterpretationContext_setConfiguratorHint_16_SBTest {

    @Test
    public void testSetConfiguratorHint() throws Exception {
        // Arrange: create a mock Context – this is the only argument required by the
        // available constructor of ModelInterpretationContext.
        Context mockContext = Mockito.mock(Context.class);

        // Use the constructor that accepts only a Context.
        ModelInterpretationContext mic = new ModelInterpretationContext(mockContext);

        // Act: set a configurator hint.
        Object hint = "my-configurator-hint";
        mic.setConfiguratorHint(hint);

        // Assert: the private field 'configuratorHint' now holds the supplied hint.
        Field hintField = ModelInterpretationContext.class.getDeclaredField("configuratorHint");
        hintField.setAccessible(true);
        Object actualHint = hintField.get(mic);
        assertSame("Configurator hint should be stored unchanged", hint, actualHint);
    }
}
