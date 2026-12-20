package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.ContextBase;
import org.junit.Test;

import java.lang.reflect.Method;

import static org.junit.Assert.*;

public class ModelInterpretationContext_hasDependers_25_STest {

    /**
     * Uses reflection to register depender relationships because the {@code addDepender}
     * method is not part of the public API of {@link ModelInterpretationContext}.
     */
    @Test
    public void testHasDependers() throws Exception {
        // Arrange: create a fresh interpretation context
        ModelInterpretationContext mic = new ModelInterpretationContext(new ContextBase());

        // Use reflection to invoke the (package‑private / private) addDepender method
        Method addDepender = ModelInterpretationContext.class
                .getDeclaredMethod("addDepender", String.class, String.class);
        addDepender.setAccessible(true);
        addDepender.invoke(mic, "parent", "child1");
        addDepender.invoke(mic, "parent", "child2");

        // Act & Assert: the dependee "parent" should report having dependers
        assertTrue("Expected 'parent' to have dependers", mic.hasDependers("parent"));

        // The registered dependers themselves should not have any dependers
        assertFalse("Expected 'child1' to have no dependers", mic.hasDependers("child1"));
        assertFalse("Expected 'child2' to have no dependers", mic.hasDependers("child2"));

        // A name that was never registered should also report no dependers
        assertFalse("Expected unknown name to have no dependers", mic.hasDependers("unknown"));
    }
}
