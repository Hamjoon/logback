package ch.qos.logback.core.model.processor;

// Use this package and copy the imports your test needs.
import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.model.processor.ModelInterpretationContext;
import org.junit.Test;
import static org.junit.Assert.*;

public class ModelInterpretationContext_isObjectStackEmpty_10_SBTest {

    @Test
    public void testIsObjectStackEmpty() {
        // Create a fresh interpretation context with a minimal Context implementation
        ContextBase context = new ContextBase();
        ModelInterpretationContext mic = new ModelInterpretationContext(context);

        // Initially the object stack must be empty
        assertTrue("The object stack should be empty right after construction",
                mic.isObjectStackEmpty());

        // Push a dummy object onto the stack
        Object dummy = new Object();
        mic.pushObject(dummy);

        // After pushing, the stack must no longer be empty
        assertFalse("The object stack should not be empty after a push",
                mic.isObjectStackEmpty());

        // Pop the object back off
        mic.popObject();

        // The stack should be empty again
        assertTrue("The object stack should be empty after the corresponding pop",
                mic.isObjectStackEmpty());
    }
}
