package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.ContextBase;
import org.junit.Test;
import static org.junit.Assert.*;

public class ModelInterpretationContext_subst_18_SBTest {

    @Test
    public void testSubst() {
        // Arrange: create a context with a known property
        Context context = new ContextBase();
        context.putProperty("myVar", "myValue");

        // ModelInterpretationContext needs a Context and a (possibly null) configurator.
        // Passing null for the configurator is acceptable for this unit‑test scenario.
        ModelInterpretationContext mic = new ModelInterpretationContext(context, null);

        // Act & Assert: a string containing a variable reference should be substituted.
        String substituted = mic.subst("${myVar}");
        assertEquals("myValue", substituted);

        // Act & Assert: a string without any variable reference should be returned unchanged.
        String unchanged = mic.subst("plainString");
        assertEquals("plainString", unchanged);
    }
}
