package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.ContextBase;
import org.junit.Test;
import static org.junit.Assert.*;

public class ModelInterpretationContext_subst_18_STest {

    @Test
    public void testSubst() {
        // Arrange: create a Context and put a property that will be substituted
        ContextBase context = new ContextBase();
        context.putProperty("myKey", "myValue");

        // ModelInterpretationContext has a constructor that accepts a Context and a
        // PropertyContainer (the latter can be the same Context instance).
        ModelInterpretationContext mic = new ModelInterpretationContext(context, context);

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
