package ch.qos.logback.core.joran.spi;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.model.Model;
import org.junit.Test;
import static org.junit.Assert.*;

public class SaxEventInterpretationContext_getSaxEventInterpreter_1_STest {

    @Test
    public void testGetSaxEventInterpreter() {
        // The SaxEventInterpretationContext constructor accepts a Context and a Model.
        // Passing null for both is acceptable for this unit‑test because the method under
        // test does not depend on them.
        SaxEventInterpretationContext ctx = new SaxEventInterpretationContext((Context) null, (Model) null);

        // First call – should create a new interpreter instance.
        Object interpreter1 = ctx.getSaxEventInterpreter();
        assertNotNull("The interpreter should not be null on first call", interpreter1);
        assertEquals("The interpreter class name should be SaxEventInterpreter",
                "SaxEventInterpreter", interpreter1.getClass().getSimpleName());

        // Second call – should return the same instance (lazy‑initialisation cache).
        Object interpreter2 = ctx.getSaxEventInterpreter();
        assertSame("Subsequent calls must return the same interpreter instance", interpreter1, interpreter2);
    }
}
