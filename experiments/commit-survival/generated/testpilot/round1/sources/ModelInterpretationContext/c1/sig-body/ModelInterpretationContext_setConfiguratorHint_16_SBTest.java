package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.model.processor.ModelInterpretationContext;
import org.junit.Test;
import java.lang.reflect.Field;
import static org.junit.Assert.*;

public class ModelInterpretationCache_setConfiguratorHint_16_SBTest {

    @Test
    public void testSetConfiguratorHint() throws Exception {
        // Arrange: create an instance of ModelInterpretationContext.
        // The class does not expose a public no‑arg constructor in all Logback versions,
        // therefore we obtain one via reflection and make it accessible.
        ModelInterpretationContext mic;
        try {
            mic = new ModelInterpretationContext(); // try the public constructor first
        } catch (NoSuchMethodError | NoSuchMethodException | IllegalAccessError e) {
            // Fallback: use the default (possibly package‑private) constructor via reflection
            java.lang.reflect.Constructor<ModelInterpretationContext> ctor =
                    ModelInterpretationContext.class.getDeclaredConstructor();
            ctor.setAccessible(true);
            mic = ctor.newInstance();
        }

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
