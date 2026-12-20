package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.model.processor.ModelInterpretationContext;
import org.junit.Test;

import java.lang.reflect.Constructor;
import java.lang.reflect.Field;

import static org.junit.Assert.*;

public class ModelInterpretationContext_setConfiguratorHint_16_SBTest {

    @Test
    public void testSetConfiguratorHint() throws Exception {
        // Arrange: create an instance of ModelInterpretationContext via reflection.
        // The class only provides package‑private constructors that require a Context.
        Constructor<ModelInterpretationContext> ctor =
                ModelInterpretationContext.class.getDeclaredConstructor(Context.class);
        ctor.setAccessible(true);
        Context context = new ContextBase();               // a simple concrete Context implementation
        ModelInterpretationContext mic = ctor.newInstance(context);

        // Act: set a configurator hint
        Object expectedHint = new Object();
        mic.setConfiguratorHint(expectedHint);

        // Assert: the private field 'configuratorHint' now holds the same reference
        Field hintField = ModelInterpretationContext.class.getDeclaredField("configuratorHint");
        hintField.setAccessible(true);
        Object actualHint = hintField.get(mic);
        assertSame("Configurator hint should be stored unchanged", expectedHint, actualHint);
    }
}
