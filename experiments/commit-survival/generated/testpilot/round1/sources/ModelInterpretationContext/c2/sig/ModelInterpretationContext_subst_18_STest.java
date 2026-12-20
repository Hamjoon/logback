package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.joran.spi.DefaultNestedComponentRegistry;
import org.junit.Test;
import static org.junit.Assert.*;

public class ModelInterpretationContext_subst_18_STest {

    @Test
    public void testSubst() {
        // Arrange: create a Context and put a property that will be substituted
        ContextBase context = new ContextBase();
        context.putProperty("myKey", "myValue");

        // ModelInterpretationContext needs a Context, a PropertyContainer (we reuse the Context),
        // a Model (not needed for this test, pass null) and a registry (can be empty)
        ModelInterpretationContext mic = new ModelInterpretationContext(
                context,               // Context
                context,               // PropertyContainer
                null,                  // Model (unused here)
                new DefaultNestedComponentRegistry() // Registry
        );

        // Act: perform substitution on a string containing the property placeholder
        String input = "The value is ${myKey}.";
        String result = mic.subst(input);

        // Assert: the placeholder should be replaced with the property value
        assertEquals("The value is myValue.", result);

        // Additional check: a string without placeholders should be returned unchanged
        String unchanged = mic.subst("No placeholders here");
        assertEquals("No placeholders here", unchanged);
    }
}
