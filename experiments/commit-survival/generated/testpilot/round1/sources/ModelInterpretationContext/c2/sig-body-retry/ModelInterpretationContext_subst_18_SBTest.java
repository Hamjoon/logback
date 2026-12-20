package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.model.Model;
import org.junit.Test;

import static org.junit.Assert.*;

public class ModelInterpretationContext_subst_18_SBTest {

    @Test
    public void testSubst() {
        // Arrange: create a real Context and a ModelInterpretationContext instance.
        ContextBase context = new ContextBase();
        // The constructor of ModelInterpretationContext expects a Context and a Model.
        // Passing null for the Model is acceptable for this test because we only use
        // the property substitution facilities.
        ModelInterpretationContext mic = new ModelInterpretationContext(context, (Model) null);

        // Put a property that will be substituted.  The property map lives in the
        // Context, not directly in ModelInterpretationContext.
        context.putProperty("myVar", "myValue");

        // Act & Assert: normal substitution.
        String result = mic.subst("${myVar}");
        assertEquals("myValue", result);

        // Act & Assert: null input should return null.
        assertNull(mic.subst(null));

        // Act & Assert: unknown variable should be left unchanged.
        String unknown = mic.subst("${unknown}");
        assertEquals("${unknown}", unknown);
    }
}
