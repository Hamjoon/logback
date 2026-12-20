package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.ContextBase;
import org.junit.Test;
import static org.junit.Assert.*;

public class ModelInterpretationContext_hasDependers_25_STest {

    @Test
    public void testHasDependers() {
        // Arrange: create a fresh interpretation context and register a depender relationship
        ModelInterpretationContext mic = new ModelInterpretationContext(new ContextBase());
        mic.addDepender("parent", "child1");
        mic.addDepender("parent", "child2");

        // Act & Assert: the dependee "parent" should report having dependers
        assertTrue("Expected 'parent' to have dependers", mic.hasDependers("parent"));

        // The registered dependers themselves should not have any dependers
        assertFalse("Expected 'child1' to have no dependers", mic.hasDependers("child1"));
        assertFalse("Expected 'child2' to have no dependers", mic.hasDependers("child2"));

        // A name that was never registered should also report no dependers
        assertFalse("Expected unknown name to have no dependers", mic.hasDependers("unknown"));
    }
}
