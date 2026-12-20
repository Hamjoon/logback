package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.ContextBase;
import org.junit.Test;

import static org.junit.Assert.*;

public class ModelInterpretationContext_hasDependers_23_STest {

    @Test
    public void testHasDependers() {
        // Create a fresh interpretation context using a minimal Logback Context implementation
        Context context = new ContextBase();
        ModelInterpretationContext mic = new ModelInterpretationContext(context);

        // No dependers have been registered yet – should return false
        assertFalse("Expected no dependers for an unknown name",
                mic.hasDependers("unknownComponent"));

        // Register a dependant for a component
        mic.addDepender("myComponent", "myDepender");

        // The component now has at least one dependant – should return true
        assertTrue("Expected dependers after adding one",
                mic.hasDependers("myComponent"));

        // A different component is still without dependers – should return false
        assertFalse("Other component should still have no dependers",
                mic.hasDependers("otherComponent"));

        // Add a second dependant for the same component
        mic.addDepender("myComponent", "anotherDepender");

        // The component still reports having dependers
        assertTrue("Should still have dependers after adding a second one",
                mic.hasDependers("myComponent"));
    }
}
