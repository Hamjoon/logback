package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.ContextBase;
import org.junit.Test;
import static org.junit.Assert.*;

public class ModelInterpretationContext_subst_18_STest {

    @Test
    public void testSubst() {
        // Arrange: create a real Context and populate it with properties
        ContextBase context = new ContextBase();
        context.putProperty("inner", "world");
        // The value of 'greeting' itself contains a variable reference
        context.putProperty("greeting", "Hello ${inner}");

        // ModelInterpretationContext does not have a no‑arg constructor.
        // Use the constructor that accepts a Context instance.
        ModelInterpretationContext mic = new ModelInterpretationContext(context);

        // Act: perform substitution on a string that references a property whose value also contains a variable
        String result = mic.subst("${greeting}");

        // Assert: the substitution should be recursive, yielding the fully resolved string
        assertEquals("Hello world", result);
    }
}
