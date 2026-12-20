package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.ContextBase;
import org.junit.Test;

import java.lang.reflect.Method;

import static org.junit.Assert.*;

public class ModelInterpretationContext_hasDependers_23_STest {

    @Test
    public void testHasDependers() throws Exception {
        // Create a fresh interpretation context using a concrete Context implementation
        ContextBase context = new ContextBase();
        ModelInterpretationContext mic = new ModelInterpretationContext(context);

        // No dependers have been registered yet – the method should return false
        assertFalse("Expected no dependers for an unknown name", mic.hasDependers("unknown"));

        // Register a dependant relationship: "child" depends on "parent"
        // The addDepender method is package‑private in the production code, so we invoke it via reflection.
        Method addDepender = ModelInterpretationContext.class
                .getDeclaredMethod("addDepender", String.class, String.class);
        addDepender.setAccessible(true);
        addDepender.invoke(mic, "parent", "child");

        // Now the context should report that "parent" has dependers
        assertTrue("Expected dependers for 'parent' after registration", mic.hasDependers("parent"));

        // A different name that has not been used as a dependee should still return false
        assertFalse("Expected no dependers for 'another'", mic.hasDependers("another"));
    }
}
