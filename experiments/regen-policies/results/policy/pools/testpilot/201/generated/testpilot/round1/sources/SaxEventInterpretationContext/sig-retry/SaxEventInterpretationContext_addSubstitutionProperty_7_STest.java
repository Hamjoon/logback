package ch.qos.logback.core.joran.spi;

import ch.qos.logback.core.ContextBase;
import org.junit.Test;

import static org.junit.Assert.*;

public class SaxEventInterpretationContext_addSubstitutionProperty_7_STest {

    @Test
    public void testAddSubstitutionProperty() {
        // Arrange: create a fresh interpretation context and assign a concrete Context
        // SaxEventInterpretationContext requires a Context and a SaxEventInterpreter in its constructor.
        // We provide a real ContextBase and a minimal SaxEventInterpreter instance.
        SaxEventInterpretationContext ctx = new SaxEventInterpretationContext(
                new ContextBase(),
                new SaxEventInterpreter()   // default (no‑arg) interpreter is sufficient for this test
        );

        // Act: add a substitution property
        ctx.addSubstitutionProperty("myKey", "firstValue");

        // Assert: the property can be retrieved via getProperty
        assertEquals("firstValue", ctx.getProperty("myKey"));

        // Act: add the same key with a different value (should replace the previous one)
        ctx.addSubstitutionProperty("myKey", "secondValue");

        // Assert: the new value is now returned
        assertEquals("secondValue", ctx.getProperty("myKey"));
    }
}
