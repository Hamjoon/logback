package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.ContextBase;
import org.junit.Test;
import static org.junit.Assert.*;

public class ModelInterpretationContext_subst_18_STest {

    @Test
    public void testSubst() {
        // Arrange: create a real Context and set a property that will be used for substitution
        Context context = new ContextBase();
        context.putProperty("name", "World");
        context.putProperty("greeting", "Hello ${name}!");

        // The ModelInterpretationContext under test
        ModelInterpretationContext mic = new ModelInterpretationContext(context);

        // Act & Assert: normal substitution
        String substituted = mic.subst("Message: ${greeting}");
        // Expected: the inner ${name} is also resolved because ModelInterpretationContext
        // performs recursive substitution.
        assertEquals("Message: Hello World!", substituted);

        // Act & Assert: unknown variable should be replaced with the default undefined marker
        String unknown = mic.subst("Value: ${unknown}");
        assertEquals("Value: unknown_IS_UNDEFINED", unknown);
    }
}
