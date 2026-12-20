package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.model.processor.ModelInterpretationContext;
import org.junit.Test;
import static org.junit.Assert.*;

public class ModelInterpretationContext_hasDependers_23_STest {

    @Test
    public void testHasDependers() {
        // Create a fresh interpretation context
        ModelInterpretationContext mic = new ModelInterpretationContext();

        // No dependers have been registered yet – the method should return false
        assertFalse("Expected no dependers for an unknown name", mic.hasDependers("unknown"));

        // Register a dependant relationship: "child" depends on "parent"
        mic.addDepender("parent", "child");

        // Now the context should report that "parent" has dependers
        assertTrue("Expected dependers for 'parent' after registration", mic.hasDependers("parent"));

        // A different name that has not been used as a dependee should still return false
        assertFalse("Expected no dependers for 'another'", mic.hasDependers("another"));
    }
}
