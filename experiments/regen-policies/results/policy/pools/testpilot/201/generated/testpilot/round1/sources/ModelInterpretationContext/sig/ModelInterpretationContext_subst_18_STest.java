package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.ContextBase;
import org.junit.Test;
import static org.junit.Assert.*;

public class ModelInterpretationContext_subst_18_STest {

    @Test
    public void testSubst() {
        // Arrange: create a Context and define a property for substitution
        ContextBase context = new ContextBase();
        context.putProperty("myVar", "myValue");

        // ModelInterpretationContext can be instantiated with a default constructor
        // and the context is injected via the inherited setContext method.
        ModelInterpretationContext mic = new ModelInterpretationContext();
        mic.setContext(context);

        // Act & Assert: a string containing a known variable reference should be substituted
        String withVar = "The variable is ${myVar}.";
        String substituted = mic.subst(withVar);
        assertEquals("The variable is myValue.", substituted);

        // Act & Assert: a string without any variable reference should be returned unchanged
        String withoutVar = "No variables here.";
        assertEquals(withoutVar, mic.subst(withoutVar));

        // Act & Assert: an unknown variable reference should remain unchanged (Logback's default behaviour)
        String unknownVar = "Unknown ${unknown}.";
        assertEquals(unknownVar, mic.subst(unknownVar));
    }
}
